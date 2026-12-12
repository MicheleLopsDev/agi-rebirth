package io.github.michelelopsdev.agirebirth.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import io.github.michelelopsdev.agirebirth.content.AgiGame
import io.github.michelelopsdev.agirebirth.content.AvailablePack
import io.github.michelelopsdev.agirebirth.content.GameInstaller
import io.github.michelelopsdev.agirebirth.content.SaveStore
import io.github.michelelopsdev.agirebirth.content.SupportedGame
import io.github.michelelopsdev.agirebirth.content.TranslationStore
import io.github.michelelopsdev.agirebirth.content.VerificationResult
import io.github.michelelopsdev.agirebirth.content.downloadFile
import io.github.michelelopsdev.agirebirth.content.loadAgiGames
import io.github.michelelopsdev.agirebirth.content.loadGameFont
import io.github.michelelopsdev.agirebirth.content.loadHelp
import io.github.michelelopsdev.agirebirth.content.loadQuickCommands
import io.github.michelelopsdev.agirebirth.content.loadRoomKeys
import io.github.michelelopsdev.agirebirth.content.loadSupportedGames
import io.github.michelelopsdev.agirebirth.content.parseTranslationIndex
import io.github.michelelopsdev.agirebirth.content.translationIndexUrl
import io.github.michelelopsdev.agirebirth.engine.GameFiles
import io.github.michelelopsdev.agirebirth.engine.resources.AgiResources
import io.github.michelelopsdev.agirebirth.engine.save.SavedGame
import io.github.michelelopsdev.agirebirth.engine.sound.SoundOutput
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

// La piattaforma passa la sua cartella dei dati e il modo di scegliere la cartella del gioco;
// il resto è uguale su PC e Android. Senza soundOutput il gioco è muto. pickGameFolder riceve la funzione da chiamare con i file letti.
@Composable
fun App(
    dataFolder: String,
    pickGameFolder: ((onPicked: (GameFiles) -> Unit) -> Unit)?,
    soundOutput: SoundOutput? = null,
    // Fa scegliere il file di una traduzione e ne passa il contenuto; null dove non si può ancora.
    pickTranslation: ((onPicked: (ByteArray) -> Unit) -> Unit)? = null,
    // Si gioca con le dita, su uno schermo orizzontale.
    touch: Boolean = false,
    // Dove l'app può finire in secondo piano, come sul telefono, la partita si salva anche da sola.
    visibility: AppVisibility? = null,
    // Quella mostrata in Informazioni.
    version: String = "",
    // Nei test non si usa la rete.
    download: (url: String) -> ByteArray? = ::downloadFile,
) {
    val supportedGames = remember { loadSupportedGames() }
    val installer = remember { GameInstaller(dataFolder, supportedGames) }
    val games = remember { loadAgiGames() }
    var playing: SupportedGame? by remember { mutableStateOf(null) }
    var showLibrary by remember { mutableStateOf(true) }
    var showAbout by remember { mutableStateOf(false) }
    var message: String? by remember { mutableStateOf(null) }

    fun play(game: SupportedGame) {
        playing = game
        showLibrary = false
        message = null
    }

    fun supported(game: AgiGame) = supportedGames.firstOrNull { it.id == game.id }

    fun statusOf(game: AgiGame): GameStatus {
        val supported = supported(game) ?: return GameStatus.UNSUPPORTED
        return when {
            supported == playing -> GameStatus.PLAYING
            visibility != null && installer.isInstalled(supported) && SaveStore(dataFolder, supported).hasAutomatic -> GameStatus.PLAYING
            installer.isInstalled(supported) -> GameStatus.INSTALLED
            else -> GameStatus.TO_INSTALL
        }
    }

    fun choose(game: AgiGame) {
        val supported = supported(game)
        when {
            supported == null -> message = "${game.title}: gioco ancora non supportato."
            installer.isInstalled(supported) -> play(supported)
            else -> pickGameFolder?.invoke { files ->
                val result = installer.install(files)
                message = importProblem(result)
                // Se la cartella è di un altro gioco supportato, si apre quello.
                if (result is VerificationResult.Recognized) play(result.game)
            }
        }
    }

    Box {
        // La partita resta viva sotto l'elenco, in pausa: tornando si riprende dallo stesso punto.
        playing?.let { game ->
            key(game.id) {
                InstalledGame(
                    supportedGame = game,
                    files = remember { installer.installedFiles(game) },
                    soundOutput = soundOutput,
                    translations = remember { TranslationStore(dataFolder, game) },
                    pickTranslation = pickTranslation,
                    saves = remember { SaveStore(dataFolder, game) },
                    touch = touch,
                    settingsPath = "$dataFolder/settings.properties",
                    covered = showLibrary,
                    onShowLibrary = { showLibrary = true },
                    visibility = visibility,
                    download = download,
                )
            }
        }
        if (showLibrary) LibraryScreen(games, ::statusOf, message, onAbout = { showAbout = true }, onChoose = ::choose)
        if (showAbout) AboutScreen(version, onClose = { showAbout = false })
    }
}

// Il gioco parte dal titolo. Dalle stanze si può entrare in quella che si sta guardando, per provarla.
@Composable
private fun InstalledGame(
    supportedGame: SupportedGame,
    files: GameFiles,
    soundOutput: SoundOutput?,
    translations: TranslationStore,
    pickTranslation: ((onPicked: (ByteArray) -> Unit) -> Unit)?,
    saves: SaveStore,
    touch: Boolean,
    settingsPath: String,
    covered: Boolean,
    onShowLibrary: () -> Unit,
    visibility: AppVisibility?,
    download: (url: String) -> ByteArray?,
) {
    val font = remember { loadGameFont() }
    fun newGame(room: Int? = null, resumeFrom: SavedGame? = null) =
        RunningGame(
            files, font, room, soundOutput, translations.load(), saves, resumeFrom,
            onAutoSave = if (visibility != null) saves::saveAutomatic else null,
        )
    // Se la partita si era salvata da sola si riparte da lì.
    var game: RunningGame? by remember { mutableStateOf(newGame(resumeFrom = if (visibility != null) saves.loadAutomatic() else null)) }
    var language by remember { mutableStateOf(translations.chosen) }
    var message: String? by remember { mutableStateOf(null) }

    var changing by remember { mutableStateOf(false) }

    // La partita continua dallo stesso punto, con i testi nell'altra lingua. Se il gioco aspetta una
    // risposta, il cambio avviene appena l'ha avuta.
    LaunchedEffect(changing) {
        while (changing) {
            val saved = game?.snapshot()
            if (saved != null) {
                game = newGame(resumeFrom = saved)
                message = null
                changing = false
            } else {
                message = "Cambio lingua appena rispondi al gioco."
                delay(LANGUAGE_CHECK_MILLISECONDS)
            }
        }
    }

    // Una partita nuova nasce già nella lingua scelta.
    fun start(room: Int?) {
        changing = false
        message = null
        game = newGame(room)
    }

    fun changeLanguage() {
        language = translations.chosen
        changing = true
    }

    // Le traduzioni pubblicate per questo gioco; null finché non si è riusciti a leggere l'indice.
    var packs: List<AvailablePack>? by remember { mutableStateOf(null) }
    var searching by remember { mutableStateOf(false) }
    var downloading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    // La rete sta su un altro thread, così il gioco non si blocca.
    suspend fun downloadInBackground(url: String) = withContext(Dispatchers.IO) { download(url) }

    fun lookForTranslations() {
        if (packs != null || searching) return
        searching = true
        message = "Cerco le traduzioni…"
        scope.launch {
            val index = downloadInBackground(translationIndexUrl())
            packs = index?.let { parseTranslationIndex(it.decodeToString()).packsFor(supportedGame) }
            message = if (index == null) "Non riesco a leggere le traduzioni pubblicate: c'è la rete?" else null
            searching = false
        }
    }

    fun chooseInstalled(language: String?) {
        translations.useTranslation(language != null)
        changeLanguage()
    }

    // Si scarica solo quello che non c'è già o che è stato corretto. Se non ci si riesce va bene anche la versione di prima.
    fun chooseLanguage(wanted: String?) {
        if (downloading) return
        val pack = packs?.firstOrNull { it.language == wanted }
        val isInstalled = wanted == translations.installed
        if (pack == null || isInstalled && !translations.isOlderThan(pack)) return chooseInstalled(wanted)
        downloading = true
        message = "Scarico: ${pack.languageName}…"
        scope.launch {
            val file = downloadInBackground(pack.url)
            downloading = false
            when {
                file != null && translations.installPack(pack, file) -> changeLanguage()
                isInstalled -> chooseInstalled(wanted)
                else -> message = "Non riesco a scaricare la traduzione. Riprova più tardi."
            }
        }
    }

    val running = game
    DisposableEffect(visibility, running) {
        visibility?.onChange = { hidden -> running?.hidden = hidden }
        onDispose { visibility?.onChange = null }
    }
    val help = remember(language) { loadHelp(supportedGame.id, language) }
    val languages = LanguageMenu(
        current = language,
        languages = listOfNotNull(translations.installed).associateWith(::languageName) +
            packs.orEmpty().associate { it.language to it.languageName },
        message = message,
        onChoose = ::chooseLanguage,
        onOpen = ::lookForTranslations,
        onImport = pickTranslation?.let { pick ->
            {
                pick { content ->
                    if (translations.install(content)) changeLanguage()
                    else message = "Questo file non è una traduzione di questo gioco."
                }
            }
        },
    )
    if (running != null && touch) {
        PhoneScreen(
            running,
            settingsPath,
            onStart = ::start,
            covered = covered,
            onShowLibrary = onShowLibrary,
            languages = languages,
            help = help,
            roomKeys = remember { loadRoomKeys(supportedGame.id) },
            quickCommands = remember(language) { loadQuickCommands(language) },
        )
    } else if (running != null) {
        GameWindow(
            running,
            onStart = ::start,
            onShowPictures = { game = null },
            languages = languages,
            covered = covered,
            onShowLibrary = onShowLibrary,
            help = help,
        )
    } else {
        PictureViewer(
            resources = remember { AgiResources(files) },
            font = font,
            onEnterRoom = ::start,
        )
    }
}

private const val LANGUAGE_CHECK_MILLISECONDS = 50L

package io.github.michelelopsdev.agirebirth.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import io.github.michelelopsdev.agirebirth.content.GameInstaller
import io.github.michelelopsdev.agirebirth.content.SaveStore
import io.github.michelelopsdev.agirebirth.content.TranslationStore
import io.github.michelelopsdev.agirebirth.content.loadGameFont
import io.github.michelelopsdev.agirebirth.content.loadSupportedGames
import io.github.michelelopsdev.agirebirth.engine.GameFiles
import io.github.michelelopsdev.agirebirth.engine.resources.AgiResources
import io.github.michelelopsdev.agirebirth.engine.save.SaveSlots
import io.github.michelelopsdev.agirebirth.engine.save.SavedGame
import io.github.michelelopsdev.agirebirth.engine.sound.SoundOutput
import kotlinx.coroutines.delay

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
) {
    val installer = remember { GameInstaller(dataFolder, loadSupportedGames()) }
    var state by remember {
        val installed = installer.installedGames().firstOrNull()
        mutableStateOf(if (installed != null) ImportState.Installed(installed.title) else ImportState.NoGame)
    }
    val installed = installer.installedGames().firstOrNull()
    if (state is ImportState.Installed && installed != null) {
        InstalledGame(
            files = remember(installed) { installer.installedFiles(installed) },
            soundOutput = soundOutput,
            translations = remember(installed) { TranslationStore(dataFolder, installed) },
            pickTranslation = pickTranslation,
            saveSlots = remember(installed) { SaveStore(dataFolder, installed) },
            touch = touch,
            settingsPath = "$dataFolder/settings.properties",
        )
        return
    }
    ImportScreen(
        state = state,
        onPickFolder = pickGameFolder?.let { pick ->
            { pick { files -> state = importStateFor(installer.install(files)) } }
        },
    )
}

// Il gioco parte dal titolo. Dalle stanze si può entrare in quella che si sta guardando, per provarla.
@Composable
private fun InstalledGame(
    files: GameFiles,
    soundOutput: SoundOutput?,
    translations: TranslationStore,
    pickTranslation: ((onPicked: (ByteArray) -> Unit) -> Unit)?,
    saveSlots: SaveSlots,
    touch: Boolean,
    settingsPath: String,
) {
    val font = remember { loadGameFont() }
    fun newGame(room: Int? = null, resumeFrom: SavedGame? = null) =
        RunningGame(files, font, room, soundOutput, translations.load(), saveSlots, resumeFrom)
    var game: RunningGame? by remember { mutableStateOf(newGame()) }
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

    val running = game
    if (running != null && touch) {
        PhoneScreen(running, settingsPath, onStart = ::start)
    } else if (running != null) {
        GameWindow(
            running,
            onStart = ::start,
            onShowPictures = { game = null },
            languages = LanguageMenu(
                current = language,
                installed = translations.installed,
                message = message,
                onChoose = { chosen ->
                    translations.useTranslation(chosen != null)
                    changeLanguage()
                },
                onImport = pickTranslation?.let { pick ->
                    {
                        pick { content ->
                            if (translations.install(content)) changeLanguage()
                            else message = "Questo file non è una traduzione di questo gioco."
                        }
                    }
                },
            ),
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

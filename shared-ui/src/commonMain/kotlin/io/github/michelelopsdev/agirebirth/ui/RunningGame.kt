package io.github.michelelopsdev.agirebirth.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.ImageBitmap
import io.github.michelelopsdev.agirebirth.engine.GameFiles
import io.github.michelelopsdev.agirebirth.engine.logic.AgiKey
import io.github.michelelopsdev.agirebirth.engine.logic.GameHost
import io.github.michelelopsdev.agirebirth.engine.logic.GameState
import io.github.michelelopsdev.agirebirth.engine.logic.LogicException
import io.github.michelelopsdev.agirebirth.engine.logic.Question
import io.github.michelelopsdev.agirebirth.engine.logic.Writing
import io.github.michelelopsdev.agirebirth.engine.logic.newGame
import io.github.michelelopsdev.agirebirth.engine.save.MemorySaveSlots
import io.github.michelelopsdev.agirebirth.engine.save.SaveSlots
import io.github.michelelopsdev.agirebirth.engine.save.SavedGame
import io.github.michelelopsdev.agirebirth.engine.screen.EgaPalette
import io.github.michelelopsdev.agirebirth.engine.screen.Font8x8
import io.github.michelelopsdev.agirebirth.engine.screen.ScreenPainter
import io.github.michelelopsdev.agirebirth.engine.sound.SoundOutput
import io.github.michelelopsdev.agirebirth.engine.sound.SoundResource
import io.github.michelelopsdev.agirebirth.engine.text.Translation
import io.github.michelelopsdev.agirebirth.engine.view.GameScreen
import kotlin.time.TimeSource
import kotlinx.coroutines.delay

// Una partita che gira nella finestra. Gioco e disegno stanno sullo stesso thread: un ciclo dura
// pochissimo, e così i tasti non arrivano mai mentre una logica sta lavorando.
// Senza soundOutput il gioco è muto.
class RunningGame(
    files: GameFiles,
    font: Font8x8,
    startRoom: Int?,
    private val soundOutput: SoundOutput? = null,
    translation: Translation = Translation(),
    saveSlots: SaveSlots = MemorySaveSlots(),
    // Una partita da continuare invece di cominciare dal titolo.
    private var resumeFrom: SavedGame? = null,
    // Riceve la partita ogni pochi secondi e quando l'app va in secondo piano; null se non si salva da sola.
    private val onAutoSave: ((SavedGame) -> Unit)? = null,
) : GameHost {
    private val interpreter = newGame(files, host = this, startRoom = startRoom, translation = translation, saveSlots = saveSlots)

    private val painter = ScreenPainter(font)

    var image: ImageBitmap by mutableStateOf(screenImage(interpreter.paint(painter)))
        private set
    var room by mutableStateOf(0)
        private set

    // Perché il gioco si è fermato; null finché gira.
    var ended: String? by mutableStateOf(null)
        private set

    private var lastStop = TimeSource.Monotonic.markNow()
    private var late = 0L

    // Il gioco resta fermo dov'è, suono compreso, finché non torna false.
    var paused = false
        set(value) {
            field = value
            updateSound()
        }

    // L'app è in secondo piano: il gioco è fermo anche se nessun pannello lo copre.
    var hidden = false
        set(value) {
            field = value
            updateSound()
            if (value) {
                // Come alzare il dito dalla croce: al ritorno Larry è fermo.
                press(AgiKey.RELEASED)
                autoSave()
            }
        }

    private val stopped get() = paused || hidden

    private fun updateSound() = if (stopped) soundOutput?.pause() else soundOutput?.resume()

    private var playedSinceSave = 0

    // Solo quando il gioco aspetta un comando: il titolo, il quiz e le scene che vanno da sole non si salvano.
    private fun autoSave() {
        if (onAutoSave == null || interpreter.writing != Writing.COMMAND) return
        snapshot()?.let(onAutoSave)
        playedSinceSave = 0
    }

    // La domanda a cui il gioco aspetta la risposta.
    var question: Question? by mutableStateOf(null)
        private set
    val asking: Boolean get() = interpreter.question != null

    // Cosa succede scrivendo adesso.
    var writing by mutableStateOf(Writing.NOTHING)
        private set

    // A metà di un ciclo una logica è ferma ad aspettare: da lì non si può riprendere.
    private var inCycle = false

    // La partita com'è adesso, o null se prima bisogna rispondere al gioco.
    fun snapshot(): SavedGame? = if (inCycle) null else interpreter.snapshot()

    // In pausa i tasti non contano, ma il dito che si alza dalla croce sì: Larry non deve ripartire da solo.
    fun press(key: AgiKey) {
        if (!stopped || key == AgiKey.RELEASED) interpreter.pressKey(key)
    }

    // Un tocco sullo schermo, in punti del gioco; null fuori dall'immagine. Larry va lì. Se non può camminare
    // il tocco vale Invio: chiude i messaggi e sceglie dai menu.
    fun touch(place: Pair<Int, Int>?) {
        if (stopped) return
        if (!interpreter.canWalk) press(AgiKey.ENTER)
        else place?.let { (x, y) -> interpreter.walkTo(x, y) }
    }

    // Scrive al posto della tastiera: una frase o una risposta con Invio, oppure un tasto solo.
    fun write(text: String) {
        val letters = text.map { if (it in CURLY_APOSTROPHES) '\'' else it }.filter { it.code in 32..255 }
        if (interpreter.writing == Writing.SINGLE_KEY) {
            letters.firstOrNull()?.let { press(AgiKey(it.code)) }
            return
        }
        // Può esserci già qualcosa, scritto da una tastiera collegata o proposto dal gioco.
        repeat(LONGEST_LINE) { press(AgiKey.BACKSPACE) }
        letters.forEach { press(AgiKey(it.code)) }
        press(AgiKey.ENTER)
    }

    // Dove sono i piedi di Larry, in punti del gioco.
    val egoPlace: Pair<Int, Int> get() = interpreter.screen.objects[GameScreen.EGO].let { it.x to it.y }

    suspend fun run() {
        lastStop = TimeSource.Monotonic.markNow()
        try {
            while (ended == null) {
                try {
                    inCycle = true
                    interpreter.cycle()
                    resumeFrom?.let(interpreter::resume)
                    resumeFrom = null
                    inCycle = false
                } catch (error: LogicException) {
                    ended = "Il gioco si è fermato: ${error.message}"
                }
                if (interpreter.quit) ended = "Il gioco è finito."
                showScreen()
                playedSinceSave += interpreter.cycleMilliseconds
                if (playedSinceSave >= AUTO_SAVE_EVERY) autoSave()
                sleep(interpreter.cycleMilliseconds)
            }
        } finally {
            // Anche quando si passa a un'altra partita o alle stanze.
            soundOutput?.stop()
        }
    }

    // Aspetta che siano passati questi millesimi dall'ultima volta. delay si sveglia sempre un po' tardi:
    // il ritardo si toglie dall'attesa dopo, altrimenti la musica finirebbe prima di quanto crede il gioco.
    private suspend fun sleep(milliseconds: Int) {
        val wanted = milliseconds - late
        // Almeno 1 millesimo: la finestra deve poter disegnare e leggere i tasti.
        delay(maxOf(1, wanted - lastStop.elapsedNow().inWholeMilliseconds))
        while (stopped) delay(PAUSE_CHECK)
        late = (lastStop.elapsedNow().inWholeMilliseconds - wanted).coerceIn(0, MOST_LATE)
        lastStop = TimeSource.Monotonic.markNow()
    }

    override suspend fun waitingForKey() {
        showScreen()
        sleep(GameHost.KEY_WAIT_MILLISECONDS)
    }

    override suspend fun pause(milliseconds: Int) {
        showScreen()
        sleep(milliseconds)
    }

    override fun playSound(sound: SoundResource) {
        soundOutput?.play(sound)
    }

    override fun stopSound() {
        soundOutput?.stop()
    }

    private fun showScreen() {
        room = interpreter.state.variable(GameState.ROOM)
        question = interpreter.question
        writing = interpreter.writing
        image = screenImage(interpreter.paint(painter))
    }

    private companion object {
        // Se il PC si blocca più a lungo, il gioco non corre per recuperare.
        const val MOST_LATE = 200L
        const val PAUSE_CHECK = 50L
        const val AUTO_SAVE_EVERY = 5_000
        const val LONGEST_LINE = 40

        // Quelli che mettono le tastiere dei telefoni.
        const val CURLY_APOSTROPHES = "’‘"
    }
}

internal fun screenImage(colors: ByteArray): ImageBitmap = imageBitmapOf(
    IntArray(colors.size) { EgaPalette.argb(colors[it].toInt()) },
    ScreenPainter.WIDTH,
    ScreenPainter.HEIGHT,
)

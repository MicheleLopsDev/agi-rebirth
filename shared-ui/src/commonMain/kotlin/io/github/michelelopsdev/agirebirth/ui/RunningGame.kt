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
import io.github.michelelopsdev.agirebirth.engine.logic.newGame
import io.github.michelelopsdev.agirebirth.engine.screen.EgaPalette
import io.github.michelelopsdev.agirebirth.engine.screen.Font8x8
import io.github.michelelopsdev.agirebirth.engine.screen.ScreenPainter
import kotlin.time.TimeSource
import kotlinx.coroutines.delay

// Una partita che gira nella finestra. Gioco e disegno stanno sullo stesso thread: un ciclo dura
// pochissimo, e così i tasti non arrivano mai mentre una logica sta lavorando.
class RunningGame(files: GameFiles, font: Font8x8, startRoom: Int?) : GameHost {
    private val interpreter = newGame(files, host = this, startRoom = startRoom)

    private val painter = ScreenPainter(font)

    var image: ImageBitmap by mutableStateOf(screenImage(interpreter.paint(painter)))
        private set
    var room by mutableStateOf(0)
        private set

    // Perché il gioco si è fermato; null finché gira.
    var ended: String? by mutableStateOf(null)
        private set

    // Il gioco aspetta la risposta a una domanda.
    val asking: Boolean get() = interpreter.inputs.asking

    fun press(key: AgiKey) = interpreter.pressKey(key)

    suspend fun run() {
        while (ended == null) {
            val start = TimeSource.Monotonic.markNow()
            try {
                interpreter.cycle()
            } catch (error: LogicException) {
                ended = "Il gioco si è fermato: ${error.message}"
            }
            if (interpreter.quit) ended = "Il gioco è finito."
            showScreen()
            val left = interpreter.cycleMilliseconds - start.elapsedNow().inWholeMilliseconds
            // Almeno 1 millesimo: la finestra deve poter disegnare e leggere i tasti.
            delay(maxOf(1, left))
        }
    }

    override suspend fun waitingForKey() {
        showScreen()
        delay(GameHost.KEY_WAIT_MILLISECONDS.toLong())
    }

    override suspend fun pause(milliseconds: Int) {
        showScreen()
        delay(milliseconds.toLong())
    }

    private fun showScreen() {
        room = interpreter.state.variable(GameState.ROOM)
        image = screenImage(interpreter.paint(painter))
    }
}

internal fun screenImage(colors: ByteArray): ImageBitmap = imageBitmapOf(
    IntArray(colors.size) { EgaPalette.argb(colors[it].toInt()) },
    ScreenPainter.WIDTH,
    ScreenPainter.HEIGHT,
)

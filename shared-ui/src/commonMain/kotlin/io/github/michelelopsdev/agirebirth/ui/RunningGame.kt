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
import io.github.michelelopsdev.agirebirth.engine.picture.PicturePlanes
import io.github.michelelopsdev.agirebirth.engine.screen.EgaPalette
import kotlin.time.TimeSource
import kotlinx.coroutines.delay

// Una partita che gira nella finestra. Gioco e disegno stanno sullo stesso thread: un ciclo dura
// pochissimo, e così i tasti non arrivano mai mentre una logica sta lavorando.
class RunningGame(files: GameFiles, startRoom: Int?) : GameHost {
    private val interpreter = newGame(files, host = this, startRoom = startRoom)

    var image: ImageBitmap by mutableStateOf(screenImage(interpreter.screen.visible))
        private set
    var room by mutableStateOf(0)
        private set

    // Perché il gioco si è fermato; null finché gira.
    var ended: String? by mutableStateOf(null)
        private set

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
        delay(50)
    }

    private fun showScreen() {
        room = interpreter.state.variable(GameState.ROOM)
        image = screenImage(interpreter.screen.visible)
    }
}

private const val SCREEN_HEIGHT = 200

// Sopra la stanza c'è la riga di stato, sotto le righe del testo: per ora sono vuote.
private const val PICTURE_TOP = 8

// Lo schermo intero del gioco, 320x200. Ogni punto della stanza è largo il doppio.
internal fun screenImage(planes: PicturePlanes): ImageBitmap {
    val width = PicturePlanes.WIDTH * 2
    val argb = IntArray(width * SCREEN_HEIGHT) { EgaPalette.argb(0) }
    for (y in 0 until PicturePlanes.HEIGHT) {
        for (x in 0 until PicturePlanes.WIDTH) {
            val color = EgaPalette.argb(planes.colorAt(x, y))
            val index = (y + PICTURE_TOP) * width + x * 2
            argb[index] = color
            argb[index + 1] = color
        }
    }
    return imageBitmapOf(argb, width, SCREEN_HEIGHT)
}

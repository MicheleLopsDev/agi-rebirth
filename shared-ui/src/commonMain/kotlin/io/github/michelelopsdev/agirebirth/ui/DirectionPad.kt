package io.github.michelelopsdev.agirebirth.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import io.github.michelelopsdev.agirebirth.engine.logic.AgiKey
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.hypot
import kotlin.math.roundToInt

// La croce a 8 direzioni. Larry cammina finché il dito resta giù; facendolo scorrere cambia direzione
// senza staccarlo, e al centro si ferma. Con enabled = false si vede soltanto.
@Composable
fun DirectionPad(onPress: (AgiKey) -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    val press by rememberUpdatedState(onPress)
    var pressed: AgiKey? by remember { mutableStateOf(null) }
    fun change(direction: AgiKey?) {
        if (direction == pressed) return
        pressed = direction
        press(direction ?: AgiKey.RELEASED)
    }
    Canvas(
        modifier
            .semantics { contentDescription = "Croce per camminare" }
            .pointerInput(enabled) {
                if (!enabled) return@pointerInput
                awaitEachGesture {
                    val finger = awaitFirstDown()
                    finger.consume()
                    try {
                        change(directionAt(finger.position, size.width.toFloat()))
                        while (true) {
                            val change = awaitPointerEvent().changes.firstOrNull { it.id == finger.id } ?: break
                            if (!change.pressed) break
                            change.consume()
                            change(directionAt(change.position, size.width.toFloat()))
                        }
                    } finally {
                        // Anche se il gesto si interrompe, per esempio per una telefonata.
                        change(null)
                    }
                }
            },
    ) {
        drawCircle(Color(0xFF222222))
        val arrow = Path().apply {
            moveTo(center.x, size.height * 0.05f)
            lineTo(center.x + size.width * 0.07f, size.height * 0.18f)
            lineTo(center.x - size.width * 0.07f, size.height * 0.18f)
            close()
        }
        DIRECTIONS.forEachIndexed { index, direction ->
            rotate(degrees = index * 45f) {
                drawPath(arrow, if (direction == pressed) Color.White else Color(0xFF55FFFF))
            }
        }
        drawCircle(Color(0xFF444444), radius = size.width * CENTER)
    }
}

// La direzione toccata su una croce larga size, o null al centro. Fuori dal cerchio vale lo stesso:
// il pollice scivola senza che si guardi.
internal fun directionAt(position: Offset, size: Float): AgiKey? {
    val x = position.x - size / 2
    val y = position.y - size / 2
    if (hypot(x, y) < size * CENTER) return null
    // Gli ottavi di giro in senso orario, a partire dall'alto.
    val eighth = (atan2(x, -y) / (PI / 4)).roundToInt()
    return DIRECTIONS[eighth.mod(DIRECTIONS.size)]
}

// Quanta parte della larghezza è il raggio del centro.
private const val CENTER = 0.13f

private val DIRECTIONS = listOf(
    AgiKey.UP, AgiKey.UP_RIGHT, AgiKey.RIGHT, AgiKey.DOWN_RIGHT,
    AgiKey.DOWN, AgiKey.DOWN_LEFT, AgiKey.LEFT, AgiKey.UP_LEFT,
)

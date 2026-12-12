package io.github.michelelopsdev.agirebirth.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.dp
import io.github.michelelopsdev.agirebirth.engine.logic.AgiKey
import io.github.michelelopsdev.agirebirth.engine.screen.ScreenPainter
import kotlin.math.roundToInt

// I controlli sopra il gioco. "Tasti" apre la barra in basso, con la trasparenza e "Sposta": allora ogni
// controllo si trascina dove si vuole, finché "Blocca" non salva le posizioni.
@Composable
fun TouchControls(
    settings: TouchSettings,
    onSettings: (TouchSettings) -> Unit,
    open: Boolean,
    onOpen: (Boolean) -> Unit,
    onPress: (AgiKey) -> Unit,
    onWrite: () -> Unit,
    onHelp: () -> Unit,
    // Altri comandi nella barra: il testo del pulsante e cosa fa.
    moreCommands: List<Pair<String, () -> Unit>> = emptyList(),
) {
    var moving by remember { mutableStateOf(false) }
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val sideWidth = sideOfGame(maxWidth, maxHeight)
        val defaults = TouchLayout.defaults(sideWidth / maxWidth)
        var positions by remember(settings.positions, defaults) { mutableStateOf(defaults + settings.positions) }

        for (control in TouchControl.entries) {
            val size = if (control == TouchControl.PAD) (sideWidth * 0.95f).coerceIn(control.size, TouchLayout.LARGEST_PAD) else control.size
            MovableControl(
                position = positions.getValue(control),
                screenWidth = maxWidth,
                screenHeight = maxHeight,
                size = size,
                moving = moving,
                onMove = { positions = positions + (control to it) },
            ) {
                val visible = Modifier.fillMaxSize().alpha(1 - settings.transparency / 100f)
                when (control) {
                    TouchControl.PAD -> DirectionPad(onPress, visible, enabled = !open)
                    TouchControl.KEYS -> RoundButton("Tasti", visible, enabled = !moving) { onOpen(!open) }
                    TouchControl.MENU -> RoundButton("Menu", visible, enabled = !open) { onPress(AgiKey.ESCAPE) }
                    TouchControl.OBJECTS -> RoundButton("Oggetti", visible, enabled = !open) { onPress(AgiKey.TAB) }
                    TouchControl.WRITE -> RoundButton("Scrivi", visible, enabled = !open, onClick = onWrite)
                    TouchControl.HELP -> RoundButton("Aiuto", visible, enabled = !open, onClick = onHelp)
                }
            }
        }

        if (!open) return@BoxWithConstraints
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(8.dp)
                .background(Color(0xEE202020), RoundedCornerShape(12.dp))
                .padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            if (moving) {
                BarRow {
                    BasicText("Trascina i controlli", style = LABEL)
                    BarButton("Ripristina") { positions = defaults }
                    BarButton("Blocca") {
                        moving = false
                        // Quelli rimasti al loro posto non si salvano: su un altro schermo il loro posto cambia.
                        onSettings(settings.copy(positions = positions.filter { (control, position) -> position != defaults[control] }))
                    }
                }
            } else {
                BarRow { for (number in 1..10) BarButton("F$number") { onPress(AgiKey.function(number)) } }
                BarRow { for ((label, action) in moreCommands) BarButton(label, action) }
                BarRow {
                    BarButton("Sposta") { moving = true }
                    BarButton("−") { onSettings(settings.withTransparency(settings.transparency - TRANSPARENCY_STEP)) }
                    BasicText("Trasparenza ${settings.transparency}%", style = LABEL)
                    BarButton("+") { onSettings(settings.withTransparency(settings.transparency + TRANSPARENCY_STEP)) }
                    BarButton("Chiudi") { onOpen(false) }
                }
            }
        }
    }
}

// Quanto è larga la banda nera accanto al gioco, su uno schermo di queste misure.
@Composable
private fun sideOfGame(screenWidth: Dp, screenHeight: Dp): Dp = with(LocalDensity.current) {
    val width = screenWidth.roundToPx()
    val scale = TouchLayout.scale(width, screenHeight.roundToPx(), ScreenPainter.WIDTH, ScreenPainter.HEIGHT, TouchLayout.MIN_SIDE.roundToPx())
    (maxOf(0, width - ScreenPainter.WIDTH * scale) / 2).toDp()
}

// Mette un controllo al suo posto. Mentre si sposta, il dito lo trascina.
@Composable
private fun MovableControl(
    position: TouchPosition,
    screenWidth: Dp,
    screenHeight: Dp,
    size: Dp,
    moving: Boolean,
    onMove: (TouchPosition) -> Unit,
    content: @Composable () -> Unit,
) {
    val current by rememberUpdatedState(position)
    val move by rememberUpdatedState(onMove)
    val dragging = if (!moving) Modifier else Modifier
        .border(2.dp, Color(0xFFFFD54F), CircleShape)
        .pointerInput(screenWidth, screenHeight) {
            detectDragGestures { change, drag ->
                change.consume()
                move(current.moved(drag.x / screenWidth.toPx(), drag.y / screenHeight.toPx()))
            }
        }
    Box(
        Modifier
            .offset {
                IntOffset(
                    (position.x * screenWidth.toPx() - size.toPx() / 2).roundToInt(),
                    (position.y * screenHeight.toPx() - size.toPx() / 2).roundToInt(),
                )
            }
            .size(size)
            .then(dragging),
    ) { content() }
}

// I pulsanti non prendono mai il fuoco, così una tastiera collegata continua a comandare il gioco.
@Composable
private fun RoundButton(label: String, modifier: Modifier, enabled: Boolean, onClick: () -> Unit) {
    Box(
        modifier
            .focusProperties { canFocus = false }
            .background(Color(0xFF333333), CircleShape)
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) { BasicText(label, style = LABEL) }
}

@Composable
private fun BarRow(content: @Composable () -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) { content() }
}

@Composable
internal fun BarButton(label: String, onClick: () -> Unit) {
    BasicText(
        label,
        style = LABEL,
        modifier = Modifier
            .focusProperties { canFocus = false }
            .background(Color(0xFF444444), RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 12.dp),
    )
}

private val LABEL = TextStyle(color = Color.White, fontSize = 13.sp)
private const val TRANSPARENCY_STEP = 10

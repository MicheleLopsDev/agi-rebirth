package io.github.michelelopsdev.agirebirth.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import io.github.michelelopsdev.agirebirth.engine.picture.PicturePlanes
import io.github.michelelopsdev.agirebirth.engine.picture.renderPicture
import io.github.michelelopsdev.agirebirth.engine.resources.AgiResources
import io.github.michelelopsdev.agirebirth.engine.resources.ResourceType
import io.github.michelelopsdev.agirebirth.engine.screen.Font8x8
import io.github.michelelopsdev.agirebirth.engine.screen.ScreenPainter
import io.github.michelelopsdev.agirebirth.engine.screen.TextScreen

// Schermata di prova: le stanze del gioco una alla volta.
// Frecce sinistra e destra per cambiare immagine, P per vedere il piano delle priorità, Invio per
// entrare a giocare nella stanza con lo stesso numero, se esiste.
// Sotto la stanza, una riga scritta con il carattere 8x8 del gioco.
@Composable
fun PictureViewer(resources: AgiResources, font: Font8x8, onEnterRoom: (Int) -> Unit = {}) {
    val numbers = remember { resources.numbers(ResourceType.PICTURE) }
    var index by remember { mutableIntStateOf(0) }
    var showPriorities by remember { mutableStateOf(false) }
    val planes = remember(index) { renderPicture(resources.picture(numbers[index])) }
    val painter = remember { ScreenPainter(font) }
    val image = remember(planes, showPriorities) { pictureImage(planes, showPriorities, painter) }
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { focus.requestFocus() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .focusRequester(focus)
            .focusable()
            .onKeyEvent { event ->
                if (event.type != KeyEventType.KeyDown) return@onKeyEvent false
                when (event.key) {
                    Key.DirectionRight -> index = (index + 1) % numbers.size
                    Key.DirectionLeft -> index = (index - 1 + numbers.size) % numbers.size
                    Key.Enter -> if (resources.has(ResourceType.LOGIC, numbers[index])) onEnterRoom(numbers[index])
                    Key.P -> showPriorities = !showPriorities
                    else -> return@onKeyEvent false
                }
                true
            },
    ) {
        val plane = if (showPriorities) "delle priorità" else "dei colori"
        BasicText(
            text = "Immagine ${numbers[index]} (${index + 1} di ${numbers.size}), piano $plane.   ← → cambia, P piano, Invio entra",
            style = TextStyle(color = Color.White),
            modifier = Modifier.fillMaxWidth().padding(8.dp),
        )
        PixelImage(image, Modifier.fillMaxSize())
    }
}

private const val SAMPLE_ROW = 23
private const val SAMPLE_TEXT = "Larry è qui: à è é ì ò ù, perché no?"

// La stanza con la riga di testo sotto, al posto della riga dei comandi.
private fun pictureImage(planes: PicturePlanes, showPriorities: Boolean, painter: ScreenPainter): ImageBitmap {
    val text = TextScreen()
    text.write(SAMPLE_TEXT, column = 0, row = SAMPLE_ROW, foreground = 15, background = 0)
    // Le priorità si guardano come se fossero colori.
    val shown = if (showPriorities) planes.copy().also { planes.priorities.copyInto(it.colors) } else planes
    return screenImage(painter.paint(shown, roomRow = 1, text, window = null))
}

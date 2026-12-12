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
import io.github.michelelopsdev.agirebirth.engine.screen.EgaPalette

// Schermata di prova della fase 2: le stanze del gioco una alla volta.
// Frecce sinistra e destra per cambiare immagine, P per vedere il piano delle priorità.
@Composable
fun PictureViewer(resources: AgiResources) {
    val numbers = remember { resources.numbers(ResourceType.PICTURE) }
    var index by remember { mutableIntStateOf(0) }
    var showPriorities by remember { mutableStateOf(false) }
    val planes = remember(index) { renderPicture(resources.picture(numbers[index])) }
    val image = remember(planes, showPriorities) { pictureImage(planes, showPriorities) }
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
                    Key.P -> showPriorities = !showPriorities
                    else -> return@onKeyEvent false
                }
                true
            },
    ) {
        val plane = if (showPriorities) "delle priorità" else "dei colori"
        BasicText(
            text = "Immagine ${numbers[index]} (${index + 1} di ${numbers.size}), piano $plane.   ← → cambia, P piano",
            style = TextStyle(color = Color.White),
            modifier = Modifier.fillMaxWidth().padding(8.dp),
        )
        PixelImage(image, Modifier.fillMaxSize())
    }
}

// Ogni punto della PIC è largo il doppio, come sullo schermo: 320x168.
private fun pictureImage(planes: PicturePlanes, showPriorities: Boolean): ImageBitmap {
    val width = PicturePlanes.WIDTH * 2
    val argb = IntArray(width * PicturePlanes.HEIGHT)
    for (y in 0 until PicturePlanes.HEIGHT) {
        for (x in 0 until PicturePlanes.WIDTH) {
            val value = if (showPriorities) planes.priorityAt(x, y) else planes.colorAt(x, y)
            val color = EgaPalette.argb(value)
            argb[y * width + x * 2] = color
            argb[y * width + x * 2 + 1] = color
        }
    }
    return imageBitmapOf(argb, width, PicturePlanes.HEIGHT)
}

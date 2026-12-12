package io.github.michelelopsdev.agirebirth.ui

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp

// Un'immagine fatta di colori 0xAARRGGBB, riga per riga. Ogni piattaforma ha il suo tipo di bitmap.
expect fun imageBitmapOf(argb: IntArray, width: Int, height: Int): ImageBitmap

// L'immagine ingrandita della scala intera più grande che ci sta, al centro, senza filtri: pixel nitidi.
// Con side resta libero almeno quello spazio a destra e a sinistra.
@Composable
fun PixelImage(image: ImageBitmap, modifier: Modifier = Modifier, side: Dp = 0.dp) {
    Canvas(modifier = modifier) {
        val scale = TouchLayout.scale(size.width.toInt(), size.height.toInt(), image.width, image.height, side.roundToPx())
        val width = image.width * scale
        val height = image.height * scale
        drawImage(
            image = image,
            dstOffset = IntOffset((size.width.toInt() - width) / 2, (size.height.toInt() - height) / 2),
            dstSize = IntSize(width, height),
            filterQuality = FilterQuality.None,
        )
    }
}

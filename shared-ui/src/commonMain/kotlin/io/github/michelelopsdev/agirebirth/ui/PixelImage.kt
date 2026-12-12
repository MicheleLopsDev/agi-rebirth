package io.github.michelelopsdev.agirebirth.ui

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize

// Un'immagine fatta di colori 0xAARRGGBB, riga per riga. Ogni piattaforma ha il suo tipo di bitmap.
expect fun imageBitmapOf(argb: IntArray, width: Int, height: Int): ImageBitmap

// L'immagine ingrandita della scala intera più grande che ci sta, al centro, senza filtri: pixel nitidi.
@Composable
fun PixelImage(image: ImageBitmap, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val scale = maxOf(1, minOf(size.width.toInt() / image.width, size.height.toInt() / image.height))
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

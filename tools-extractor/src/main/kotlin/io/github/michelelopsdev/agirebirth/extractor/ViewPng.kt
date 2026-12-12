package io.github.michelelopsdev.agirebirth.extractor

import io.github.michelelopsdev.agirebirth.engine.screen.EgaPalette
import io.github.michelelopsdev.agirebirth.engine.view.ViewResource
import java.awt.image.BufferedImage

// Un colore che non c'è nella palette EGA, per vedere dove i cel sono trasparenti.
private const val BACKGROUND = 0xFF406080.toInt()
private const val GAP = 4

// Tutti i cel di una VIEW: un loop per riga, i cel uno accanto all'altro, con i punti larghi il doppio
// come sullo schermo.
fun viewImage(view: ViewResource): BufferedImage {
    val rowHeights = view.loops.map { loop -> loop.cels.maxOfOrNull { it.height } ?: 0 }
    val rowWidths = view.loops.map { loop -> loop.cels.sumOf { it.width * 2 + GAP } }
    val width = (rowWidths.maxOrNull() ?: 0) + GAP
    val height = rowHeights.sumOf { it + GAP } + GAP
    val image = BufferedImage(maxOf(width, 1), maxOf(height, 1), BufferedImage.TYPE_INT_RGB)
    for (y in 0 until image.height) for (x in 0 until image.width) image.setRGB(x, y, BACKGROUND)

    var top = GAP
    view.loops.forEachIndexed { loopNumber, loop ->
        var left = GAP
        for (cel in loop.cels) {
            for (y in 0 until cel.height) {
                for (x in 0 until cel.width) {
                    if (cel.isTransparent(x, y)) continue
                    val color = EgaPalette.argb(cel.colorAt(x, y))
                    image.setRGB(left + x * 2, top + y, color)
                    image.setRGB(left + x * 2 + 1, top + y, color)
                }
            }
            left += cel.width * 2 + GAP
        }
        top += rowHeights[loopNumber] + GAP
    }
    return image
}

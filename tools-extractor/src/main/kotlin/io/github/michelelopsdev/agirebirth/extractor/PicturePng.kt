package io.github.michelelopsdev.agirebirth.extractor

import io.github.michelelopsdev.agirebirth.engine.picture.PicturePlanes
import io.github.michelelopsdev.agirebirth.engine.screen.EgaPalette
import java.awt.image.BufferedImage

// Il piano dei colori a sinistra e quello delle priorità a destra, con i punti larghi il doppio
// come sullo schermo: due immagini da 320x168 affiancate.
fun picturePlanesImage(planes: PicturePlanes): BufferedImage {
    val planeWidth = PicturePlanes.WIDTH * 2
    val image = BufferedImage(planeWidth * 2, PicturePlanes.HEIGHT, BufferedImage.TYPE_INT_RGB)
    for (y in 0 until PicturePlanes.HEIGHT) {
        for (x in 0 until PicturePlanes.WIDTH) {
            val color = EgaPalette.argb(planes.colorAt(x, y))
            val priority = EgaPalette.argb(planes.priorityAt(x, y))
            image.setRGB(x * 2, y, color)
            image.setRGB(x * 2 + 1, y, color)
            image.setRGB(planeWidth + x * 2, y, priority)
            image.setRGB(planeWidth + x * 2 + 1, y, priority)
        }
    }
    return image
}

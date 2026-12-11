package io.github.michelelopsdev.agirebirth.extractor

import io.github.michelelopsdev.agirebirth.content.readGameFolder
import io.github.michelelopsdev.agirebirth.engine.picture.PicturePlanes
import io.github.michelelopsdev.agirebirth.engine.picture.renderPicture
import io.github.michelelopsdev.agirebirth.engine.resources.AgiResources
import io.github.michelelopsdev.agirebirth.engine.resources.ResourceType
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

// Senza agi.game.dir in local.properties il test non controlla nulla.
class LarryPicturesTest {
    @Test
    fun `tutte le 43 immagini si disegnano senza errori`() {
        val path = System.getProperty("agi.game.dir")
        if (path == null) {
            println("LarryPicturesTest saltato: manca agi.game.dir in local.properties")
            return
        }
        val resources = AgiResources(readGameFolder(File(path)))
        val numbers = resources.numbers(ResourceType.PICTURE)
        assertEquals(43, numbers.size)
        // Il controllo "nessuna immagine vuota" arriva con il riempimento (blocco 3b):
        // l'immagine 7, per esempio, è solo un riempimento nero.
        val drawn = numbers.count { number ->
            renderPicture(resources.picture(number)).colors.any { it.toInt() != PicturePlanes.EMPTY_COLOR }
        }
        assertTrue(drawn >= 40, "solo $drawn immagini hanno qualcosa sul piano dei colori")
    }
}

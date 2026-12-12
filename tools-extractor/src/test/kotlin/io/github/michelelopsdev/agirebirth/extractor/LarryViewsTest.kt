package io.github.michelelopsdev.agirebirth.extractor

import io.github.michelelopsdev.agirebirth.content.readGameFolder
import io.github.michelelopsdev.agirebirth.engine.resources.AgiResources
import io.github.michelelopsdev.agirebirth.engine.resources.ResourceType
import io.github.michelelopsdev.agirebirth.engine.view.readView
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals

// Senza agi.game.dir in local.properties il test non controlla nulla.
class LarryViewsTest {
    @Test
    fun `tutte le 151 VIEW si leggono, con 1121 cel`() {
        val path = System.getProperty("agi.game.dir")
        if (path == null) {
            println("LarryViewsTest saltato: manca agi.game.dir in local.properties")
            return
        }
        val resources = AgiResources(readGameFolder(File(path)))
        val views = resources.numbers(ResourceType.VIEW).map { readView(it, resources.view(it)) }
        assertEquals(151, views.size)
        assertEquals(274, views.sumOf { it.loops.size })
        assertEquals(1121, views.sumOf { view -> view.loops.sumOf { it.cels.size } })
        // 254 cel hanno il bit dello specchio, ma ognuno compare due volte: dritto nel suo loop
        // e girato nell'altro. Quindi i cel da disegnare girati sono la metà.
        assertEquals(127, views.sumOf { view -> view.loops.sumOf { loop -> loop.cels.count { it.mirrored } } })
    }
}

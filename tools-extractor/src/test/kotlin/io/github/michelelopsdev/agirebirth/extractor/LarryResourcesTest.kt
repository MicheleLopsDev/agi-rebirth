package io.github.michelelopsdev.agirebirth.extractor

import io.github.michelelopsdev.agirebirth.content.readGameFolder
import io.github.michelelopsdev.agirebirth.engine.resources.AgiResources
import io.github.michelelopsdev.agirebirth.engine.resources.ResourceType
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

// Come LarryCopyTest: senza agi.game.dir in local.properties il test non controlla nulla.
class LarryResourcesTest {
    @Test
    fun `tutte le risorse dei quattro indici si leggono`() {
        val path = System.getProperty("agi.game.dir")
        if (path == null) {
            println("LarryResourcesTest saltato: manca agi.game.dir in local.properties")
            return
        }
        val resources = AgiResources(readGameFolder(File(path)))
        val expected = mapOf(
            ResourceType.LOGIC to 46,
            ResourceType.PICTURE to 43,
            ResourceType.VIEW to 151,
            ResourceType.SOUND to 28,
        )
        for ((type, count) in expected) {
            val numbers = resources.numbers(type)
            assertEquals(count, numbers.size, "numero di risorse di tipo ${type.label}")
            for (number in numbers) assertTrue(resources.load(type, number).isNotEmpty())
        }
    }
}

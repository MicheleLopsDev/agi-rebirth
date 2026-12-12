package io.github.michelelopsdev.agirebirth.extractor

import io.github.michelelopsdev.agirebirth.content.readGameFolder
import io.github.michelelopsdev.agirebirth.engine.logic.disassembleLogic
import io.github.michelelopsdev.agirebirth.engine.logic.readLogicCode
import io.github.michelelopsdev.agirebirth.engine.resources.AgiResources
import io.github.michelelopsdev.agirebirth.engine.resources.ResourceType
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

// Senza agi.game.dir in local.properties il test non controlla nulla.
class LarryLogicTest {
    @Test
    fun `tutte le 46 logiche si leggono senza byte sconosciuti`() {
        val path = System.getProperty("agi.game.dir")
        if (path == null) {
            println("LarryLogicTest saltato: manca agi.game.dir in local.properties")
            return
        }
        val resources = AgiResources(readGameFolder(File(path)))
        val numbers = resources.numbers(ResourceType.LOGIC)
        assertEquals(46, numbers.size)
        val roomChanges = numbers.sumOf { number ->
            disassembleLogic(readLogicCode(number, resources.logic(number))).count { "new.room" in it }
        }
        assertTrue(roomChanges > 0)
    }
}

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

    @Test
    fun `la logica 0 porta il gioco nella prima stanza`() {
        val path = System.getProperty("agi.game.dir") ?: return println("LarryLogicTest saltato: manca agi.game.dir")
        val (lines, interpreter) = runInConsole(readGameFolder(File(path)), 20)
        assertEquals(1, interpreter.state.variable(0))
        assertTrue(lines.any { it.endsWith("immagine 1") })
    }

    @Test
    fun `nella stanza 11 Larry si vede sulla strada`() {
        val path = System.getProperty("agi.game.dir") ?: return println("LarryLogicTest saltato: manca agi.game.dir")
        val (_, interpreter) = runInConsole(readGameFolder(File(path)), 5, startRoom = 11)
        assertEquals(11, interpreter.state.variable(0))
        val ego = interpreter.screen.objects[0]
        assertTrue(ego.drawn)
        assertEquals(0, ego.view?.number)
    }
}

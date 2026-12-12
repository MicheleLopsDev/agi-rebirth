package io.github.michelelopsdev.agirebirth.extractor

import io.github.michelelopsdev.agirebirth.content.readGameFolder
import io.github.michelelopsdev.agirebirth.engine.logic.AgiKey
import io.github.michelelopsdev.agirebirth.engine.logic.disassembleLogic
import io.github.michelelopsdev.agirebirth.engine.logic.readLogicCode
import io.github.michelelopsdev.agirebirth.engine.resources.AgiResources
import io.github.michelelopsdev.agirebirth.engine.resources.ResourceType
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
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

    @Test
    fun `nel titolo gli oggetti entrano dopo qualche secondo`() {
        val path = System.getProperty("agi.game.dir") ?: return println("LarryLogicTest saltato: manca agi.game.dir")
        val (_, interpreter) = runInConsole(readGameFolder(File(path)), 100)
        val item = interpreter.screen.objects[1]
        assertTrue(item.drawn)
        assertTrue(item.x > 0)
    }

    @Test
    fun `nella stanza 11 la freccia a destra fa camminare Larry`() {
        val path = System.getProperty("agi.game.dir") ?: return println("LarryLogicTest saltato: manca agi.game.dir")
        val files = readGameFolder(File(path))
        val (_, still) = runInConsole(files, 5, startRoom = 11)
        val (_, walking) = runInConsole(files, 25, startRoom = 11, keys = listOf(6 to AgiKey.RIGHT))
        assertTrue(walking.screen.objects[0].x > still.screen.objects[0].x)
    }

    @Test
    fun `i tasti di prova si leggono o si rifiutano`() {
        assertEquals(listOf(10 to AgiKey.RIGHT, 30 to AgiKey.ENTER, 31 to AgiKey('a'.code)), parseKeys("10:destra,30:invio,31:a"))
        assertNull(parseKeys("destra"))
        assertNull(parseKeys("10:boh"))
    }

    @Test
    fun `l'aiuto di F1 aspetta un tasto per pagina e poi il gioco riprende`() {
        val path = System.getProperty("agi.game.dir") ?: return println("LarryLogicTest saltato: manca agi.game.dir")
        val files = readGameFolder(File(path))
        // Alt-X accende i tasti funzione, che il gioco tiene spenti fino alla fine del quiz.
        val keys = parseKeys("5:alt-x,10:f1,20:spazio,21:spazio")!!
        val (lines, interpreter) = runInConsole(files, 30, startRoom = 11, keys = keys)
        assertEquals(2, lines.count { it.endsWith("il gioco aspetta un tasto") })
        assertEquals(30, interpreter.cycles)
    }
}

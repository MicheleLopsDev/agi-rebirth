package io.github.michelelopsdev.agirebirth.extractor

import io.github.michelelopsdev.agirebirth.content.readGameFolder
import io.github.michelelopsdev.agirebirth.engine.logic.AgiKey
import io.github.michelelopsdev.agirebirth.engine.logic.GameHost
import io.github.michelelopsdev.agirebirth.engine.logic.Interpreter
import io.github.michelelopsdev.agirebirth.engine.logic.disassembleLogic
import io.github.michelelopsdev.agirebirth.engine.logic.newGame
import io.github.michelelopsdev.agirebirth.engine.logic.readLogicCode
import io.github.michelelopsdev.agirebirth.engine.resources.AgiResources
import io.github.michelelopsdev.agirebirth.engine.resources.ResourceType
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.runBlocking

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

    @Test
    fun `sulla strada look descrive il posto e una parola sconosciuta si dice`() {
        val path = System.getProperty("agi.game.dir") ?: return println("LarryLogicTest saltato: manca agi.game.dir")
        val keys = parseSentences("10:look;20:look at the xyzzy")!!
        val (lines, interpreter) = runInConsole(readGameFolder(File(path)), 30, startRoom = 11, keys = keys)
        assertEquals(11, interpreter.state.variable(0))
        assertTrue(lines.any { it.startsWith("Ciclo 10: messaggio") && "Lefty's" in it })
        assertTrue(lines.any { it.startsWith("Ciclo 20: messaggio") && "xyzzy" in it }, lines.joinToString("\n"))
    }

    @Test
    fun `chi risponde bene al quiz arriva sulla strada`() {
        val path = System.getProperty("agi.game.dir") ?: return println("LarryLogicTest saltato: manca agi.game.dir")
        val age = ArrayDeque(listOf(AgiKey('4'.code), AgiKey('0'.code), AgiKey.ENTER))
        lateinit var game: Interpreter
        val host = object : GameHost {
            override val skipsMessages = true
            override suspend fun waitingForKey() = game.pressKey(age.removeFirst())
        }
        game = newGame(readGameFolder(File(path)), host)
        game.pressKey(AgiKey.ENTER)
        runBlocking {
            repeat(3000) {
                if (game.state.variable(0) == 11) return@repeat
                // v93 è la risposta giusta, da 1 a 4; 0 vuol dire che vanno bene tutte.
                game.pressKey(AgiKey('a'.code + maxOf(0, game.state.variable(93) - 1)))
                game.cycle()
            }
        }
        assertEquals(11, game.state.variable(0))
    }

    @Test
    fun `si ricomincia dal menu e il gioco risponde ancora`() {
        val path = System.getProperty("agi.game.dir") ?: return println("LarryLogicTest saltato: manca agi.game.dir")
        // Esc apre il menu Sierra; a destra c'è File, e Restart è la quarta voce.
        val keys = parseKeys("10:alt-x,12:esc,14:destra,14:giu,14:giu,14:giu,14:invio")!! + parseSentences("30:look")!!
        val (lines, interpreter) = runInConsole(readGameFolder(File(path)), 40, startRoom = 11, keys = keys)
        assertTrue(lines.any { "Press ENTER to restart" in it }, lines.joinToString("\n"))
        assertEquals(11, interpreter.state.variable(0))
        assertTrue(lines.any { it.startsWith("Ciclo 30: messaggio") && "Lefty's" in it }, lines.joinToString("\n"))
        assertEquals(" Score:0 of 222               Sound:on", interpreter.texts.screen.rowText(0))
    }
}

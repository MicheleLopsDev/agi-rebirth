package io.github.michelelopsdev.agirebirth.engine.logic

import io.github.michelelopsdev.agirebirth.engine.view.GameScreen
import io.github.michelelopsdev.agirebirth.engine.view.ObjectPlacement
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlinx.coroutines.runBlocking

class TextCommandsTest {
    private val state = GameState()
    private val room = GameScreen()
    private val keyboard = Keyboard(state, room, Motion(state, room, ObjectPlacement(room)))
    private val logic = LogicCode(1, ByteArray(0), mapOf(1 to "Ciao Larry", 2 to "Punti %v3"))
    private var waits = 0
    private var onWait: (Int) -> Unit = {}
    private val host = object : GameHost {
        override suspend fun waitingForKey() {
            waits++
            check(waits < 1000) { "La finestra non si chiude" }
            onWait(waits)
        }
    }
    private val texts = TextCommands(state, keyboard, host, { logic }, emptyList())

    private fun run(name: String, vararg arguments: Int) = runBlocking { texts.execute(name, arguments, logic) }

    @Test
    fun `print aspetta Invio e poi toglie la finestra`() {
        onWait = { wait ->
            assertNotNull(texts.window)
            // Gli altri tasti non la chiudono.
            if (wait == 2) keyboard.press(AgiKey('a'.code))
            if (wait == 5) keyboard.press(AgiKey.ENTER)
        }
        run("print", 1)
        assertEquals(5, waits)
        assertNull(texts.window)
    }

    @Test
    fun `con il flag 15 la finestra resta e il gioco continua`() {
        state.setFlag(15, true)
        run("print", 1)
        assertEquals(0, waits)
        assertEquals(listOf("Ciao Larry"), texts.window?.lines)
        assertEquals(false, state.flag(15))
        run("close.window")
        assertNull(texts.window)
    }

    @Test
    fun `con v21 la finestra si chiude da sola`() {
        state.setVariable(21, 4)
        run("print", 1)
        // 4 mezzi secondi, 50 millesimi alla volta.
        assertEquals(40, waits)
        assertEquals(0, state.variable(21))
    }

    @Test
    fun `display completa il testo e lo scrive al suo posto`() {
        state.setVariable(3, 42)
        run("display", 23, 4, 2)
        assertEquals("    Punti 42", texts.screen.rowText(23))
        run("clear.lines", 23, 23, 0)
        assertEquals("", texts.screen.rowText(23))
    }

    @Test
    fun `sopra la stanza uno sfondo colorato diventa nero su bianco`() {
        run("set.text.attribute", 6, 7)
        run("display", 23, 0, 1)
        assertEquals(0 to 15, texts.screen.cellAt(0, 23)!!.let { it.foreground to it.background })
        run("text.screen")
        run("display", 23, 0, 1)
        assertEquals(6 to 7, texts.screen.cellAt(0, 23)!!.let { it.foreground to it.background })
        run("graphics")
        assertNull(texts.screen.cellAt(0, 23))
    }
}

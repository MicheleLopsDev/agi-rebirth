package io.github.michelelopsdev.agirebirth.engine.logic

import io.github.michelelopsdev.agirebirth.engine.text.Vocabulary
import io.github.michelelopsdev.agirebirth.engine.text.VocabularyWord
import io.github.michelelopsdev.agirebirth.engine.view.GameScreen
import io.github.michelelopsdev.agirebirth.engine.view.ObjectPlacement
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.runBlocking

class InputCommandsTest {
    private val state = GameState().apply {
        setVariable(GameState.MAX_INPUT, 41)
        strings[0] = "]"
    }
    private val room = GameScreen()
    private val keyboard = Keyboard(state, room, Motion(state, room, ObjectPlacement(room)))
    private val logic = LogicCode(1, ByteArray(0), mapOf(1 to "_", 2 to "How old? "))
    private val host = object : GameHost {
        override suspend fun waitingForKey() = error("Manca un tasto")
    }
    private val texts = TextCommands(state, keyboard, host, { logic }, emptyList())
    private val inputs = InputCommands(state, keyboard, host, texts, Vocabulary(listOf(VocabularyWord("look", 2))))

    private fun run(name: String, vararg arguments: Int) = runBlocking { inputs.execute(name, arguments, logic) }
    private fun type(text: String) = text.forEach { inputs.type(AgiKey(it.code)) }
    private fun press(text: String) = text.forEach { keyboard.press(AgiKey(it.code)) }
    private fun line() = texts.screen.rowText(23)

    @Test
    fun `si scrive, si corregge e si manda con Invio`() {
        run("set.cursor.char", 1)
        run("accept.input")
        assertEquals("]_", line())
        type("lookk")
        inputs.type(AgiKey.BACKSPACE)
        assertEquals("]look_", line())
        inputs.type(AgiKey.ENTER)
        assertEquals("]_", line())
        assertTrue(state.flag(GameState.PLAYER_COMMAND_FLAG))
        assertEquals(listOf(2), state.playerWords.map { it.group })
        run("echo.line")
        assertEquals("]look_", line())
    }

    @Test
    fun `con prevent input la riga sparisce e non si scrive`() {
        run("accept.input")
        type("lo")
        run("prevent.input")
        type("ok")
        assertEquals("", line())
        run("accept.input")
        assertEquals("]lo", line())
        run("cancel.line")
        assertEquals("]", line())
    }

    @Test
    fun `il comando non esce dalla riga`() {
        run("accept.input")
        type("x".repeat(60))
        assertEquals(39, line().length)
        assertEquals("", texts.screen.rowText(24))
    }

    @Test
    fun `get num accetta solo cifre e get string anche le lettere`() {
        press("4a2")
        keyboard.press(AgiKey.ENTER)
        run("get.num", 2, 60)
        assertEquals(42, state.variable(60))
        press("Larry Laffer")
        keyboard.press(AgiKey.ENTER)
        run("get.string", 5, 2, 10, 0, 8)
        assertEquals("Larry La", state.strings[5])
        assertNull(inputs.question)
    }

    @Test
    fun `una parola sconosciuta finisce in v9`() {
        run("accept.input")
        type("look xyzzy")
        inputs.type(AgiKey.ENTER)
        assertEquals(2, state.variable(GameState.UNKNOWN_WORD))
    }
}

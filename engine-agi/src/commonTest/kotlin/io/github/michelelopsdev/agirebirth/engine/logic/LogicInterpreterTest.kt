package io.github.michelelopsdev.agirebirth.engine.logic

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.coroutines.runBlocking

class LogicInterpreterTest {
    private fun logic(number: Int, vararg code: Int, messages: Map<Int, String> = emptyMap()) =
        LogicCode(number, ByteArray(code.size) { code[it].toByte() }, messages)

    private fun interpreter(state: GameState, vararg logics: LogicCode): LogicInterpreter {
        val byNumber = logics.associateBy { it.number }
        return LogicInterpreter(state, { byNumber.getValue(it) })
    }

    // Valuta una condizione da sola: i test, poi il FF che la chiude.
    private fun condition(state: GameState, vararg code: Int): Boolean =
        runBlocking { ConditionEvaluator(state).evaluate(CodeReader(logic(0, *code, 0xFF))) }

    @Test
    fun `i test numerici e i flag`() {
        val state = GameState()
        state.setVariable(1, 5)
        state.setFlag(3, true)
        assertTrue(condition(state, 0x01, 1, 5))
        assertTrue(condition(state, 0x03, 1, 6))
        assertFalse(condition(state, 0x05, 1, 5))
        assertTrue(condition(state, 0x07, 3))
        assertFalse(condition(state, 0xFD, 0x07, 3))
    }

    @Test
    fun `e e oppure`() {
        val state = GameState()
        state.setFlag(1, true)
        // isset(f1) && (isset(f2) || isset(f1))
        assertTrue(condition(state, 0x07, 1, 0xFC, 0x07, 2, 0x07, 1, 0xFC))
        // isset(f1) && (isset(f2) || isset(f3))
        assertFalse(condition(state, 0x07, 1, 0xFC, 0x07, 2, 0x07, 3, 0xFC))
    }

    @Test
    fun `has guarda se l'oggetto è nelle mani del giocatore`() {
        val state = GameState(listOf(0, GameState.CARRIED, 7))
        assertTrue(condition(state, 0x09, 1))
        assertFalse(condition(state, 0x09, 2))
        state.setVariable(4, 7)
        assertTrue(condition(state, 0x0A, 2, 4))
    }

    @Test
    fun `said per ora è sempre falso e legge le sue parole`() {
        assertFalse(condition(GameState(), 0x0E, 2, 1, 0, 2, 0))
    }

    @Test
    fun `if falso salta il blocco e else esegue l'altro`() {
        val state = GameState()
        // if (isset(f1)) { assignn(v1, 1) } else { assignn(v1, 2) }
        val code = intArrayOf(0xFF, 0x07, 1, 0xFF, 6, 0, 0x03, 1, 1, 0xFE, 3, 0, 0x03, 1, 2, 0x00)
        runBlocking { interpreter(state, logic(0, *code)).run(0) }
        assertEquals(2, state.variable(1))
        state.setFlag(1, true)
        runBlocking { interpreter(state, logic(0, *code)).run(0) }
        assertEquals(1, state.variable(1))
    }

    @Test
    fun `call esegue un'altra logica e torna`() {
        val state = GameState()
        val main = logic(0, 0x16, 5, 0x01, 1, 0x00)
        val called = logic(5, 0x03, 2, 9, 0x00, 0x03, 2, 99)
        runBlocking { interpreter(state, main, called).run(0) }
        assertEquals(9, state.variable(2))
        assertEquals(1, state.variable(1))
    }

    @Test
    fun `new room ferma anche la logica che aveva chiamato`() {
        val state = GameState()
        val main = logic(0, 0x16, 5, 0x01, 1, 0x00)
        val called = logic(5, 0x12, 12)
        assertEquals(RunResult.NewRoom(12), runBlocking { interpreter(state, main, called).run(0) })
        assertEquals(0, state.variable(1))
    }

    @Test
    fun `increment si ferma a 255 mentre addn gira`() {
        val state = GameState()
        state.setVariable(1, 255)
        state.setVariable(2, 255)
        runBlocking { interpreter(state, logic(0, 0x01, 1, 0x05, 2, 1)).run(0) }
        assertEquals(255, state.variable(1))
        assertEquals(0, state.variable(2))
    }

    @Test
    fun `i comandi non ancora supportati si saltano e si contano`() {
        val state = GameState()
        // draw.pic(v1), show.pic(), show.pic(), assignn(v3, 4)
        val interpreter = interpreter(state, logic(0, 0x19, 1, 0x1A, 0x1A, 0x03, 3, 4))
        runBlocking { interpreter.run(0) }
        assertEquals(mapOf("draw.pic" to 1, "show.pic" to 2), interpreter.skipped)
        assertEquals(4, state.variable(3))
    }

    @Test
    fun `set string copia il messaggio`() {
        val state = GameState()
        runBlocking { interpreter(state, logic(0, 0x72, 2, 1, messages = mapOf(1 to "Larry"))).run(0) }
        assertEquals("Larry", state.strings[2])
    }
}

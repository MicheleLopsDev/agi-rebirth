package io.github.michelelopsdev.agirebirth.engine.logic

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.coroutines.runBlocking

class InterpreterTest {
    // Logica 0: if (equaln(v0, 0)) { new.room(4); } increment(v30);
    private val logicZero = intArrayOf(0xFF, 0x01, 0, 0, 0xFF, 2, 0, 0x12, 4, 0x01, 30)

    private fun interpreter(state: GameState) =
        Interpreter(state, { LogicCode(0, ByteArray(logicZero.size) { logicZero[it].toByte() }, emptyMap()) })

    @Test
    fun `new room imposta v0 e v1 e la logica 0 riparte nello stesso ciclo`() {
        val state = GameState()
        state.setVariable(GameState.EGO_EDGE, 3)
        runBlocking { interpreter(state).cycle() }
        assertEquals(4, state.variable(GameState.ROOM))
        assertEquals(0, state.variable(GameState.PREVIOUS_ROOM))
        assertEquals(0, state.variable(GameState.EGO_EDGE))
        assertEquals(1, state.variable(30))
    }

    @Test
    fun `dopo un ciclo normale il flag 5 si spegne`() {
        val state = GameState()
        val interpreter = interpreter(state)
        assertTrue(state.flag(GameState.NEW_ROOM_FLAG))
        runBlocking { repeat(2) { interpreter.cycle() } }
        assertEquals(2, state.variable(30))
        assertFalse(state.flag(GameState.NEW_ROOM_FLAG))
        assertEquals(2, interpreter.cycles)
    }

    // Logica 0: L: if (!have.key()) { goto(L); } increment(v30);
    private val waitingLogic = intArrayOf(0xFF, 0xFD, 0x0D, 0xFF, 3, 0, 0xFE, 0xF7, 0xFF, 0x01, 30)

    @Test
    fun `una logica che gira su have key aspetta il tasto a metà ciclo`() {
        val state = GameState()
        var waits = 0
        lateinit var interpreter: Interpreter
        val host = object : GameHost {
            override suspend fun waitingForKey() {
                waits++
                if (waits == 3) interpreter.pressKey(AgiKey.UP)
            }
        }
        interpreter = Interpreter(state, { LogicCode(0, ByteArray(waitingLogic.size) { waitingLogic[it].toByte() }, emptyMap()) }, host)
        runBlocking { interpreter.cycle() }
        assertEquals(3, waits)
        assertEquals(1, state.variable(30))
        assertEquals(0, state.variable(GameState.KEY_PRESSED))
    }
}

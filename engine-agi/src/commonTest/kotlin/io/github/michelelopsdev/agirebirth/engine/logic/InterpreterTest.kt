package io.github.michelelopsdev.agirebirth.engine.logic

import io.github.michelelopsdev.agirebirth.engine.sound.SoundNote
import io.github.michelelopsdev.agirebirth.engine.sound.SoundResource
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

    // Logica 0: if (isset(f6)) { increment(v31); return(); } assignn(v30, 9); get(1); restart.game();
    private fun restartingGame(state: GameState, answer: AgiKey): Interpreter {
        val restart = CommandTable.commands.single { it.name == "restart.game" }.code
        val get = CommandTable.commands.single { it.name == "get" }.code
        val code = intArrayOf(0xFF, 0x07, 6, 0xFF, 3, 0, 0x01, 31, 0x00, 0x03, 30, 9, get, 1, restart)
        lateinit var interpreter: Interpreter
        val host = object : GameHost {
            override suspend fun waitingForKey() = interpreter.pressKey(answer)
        }
        interpreter = Interpreter(state, { LogicCode(0, ByteArray(code.size) { code[it].toByte() }, emptyMap()) }, host)
        return interpreter
    }

    @Test
    fun `restart game rimette tutto a posto e accende il flag 6`() {
        val state = GameState(listOf(0, 7))
        state.keyControllers[AgiKey.TAB] = 11
        val interpreter = restartingGame(state, AgiKey.ENTER)
        runBlocking { interpreter.cycle() }
        assertTrue(state.flag(GameState.RESTART_FLAG))
        assertEquals(0, state.variable(30))
        assertEquals(7, state.inventoryRoom(1))
        assertEquals(11, state.keyControllers[AgiKey.TAB])
        runBlocking { interpreter.cycle() }
        assertEquals(1, state.variable(31))
        assertFalse(state.flag(GameState.RESTART_FLAG))
    }

    @Test
    fun `con Esc la partita continua`() {
        val state = GameState(listOf(0, 7))
        runBlocking { restartingGame(state, AgiKey.ESCAPE).cycle() }
        assertEquals(9, state.variable(30))
        assertEquals(GameState.CARRIED, state.inventoryRoom(1))
    }

    // Logica 0: if (isset(f5)) { sound(7, f40); } L: if (!have.key()) { goto(L); }
    @Test
    fun `la musica va avanti mentre si aspetta un tasto`() {
        val sound = CommandTable.commands.single { it.name == "sound" }.code
        val code = intArrayOf(0xFF, 0x07, 5, 0xFF, 3, 0, sound, 7, 40) + waitingLogic.dropLast(2)
        val state = GameState()
        var waits = 0
        lateinit var interpreter: Interpreter
        val host = object : GameHost {
            override suspend fun waitingForKey() {
                // Un secondo di suono sono 20 attese da 50 millesimi.
                assertEquals(waits >= 20, state.flag(40), "attesa $waits")
                if (waits++ == 20) interpreter.pressKey(AgiKey.ENTER)
            }
        }
        val voices = listOf(listOf(SoundNote(60, 254, 0)), emptyList(), emptyList(), emptyList())
        interpreter = Interpreter(
            state,
            { LogicCode(0, ByteArray(code.size) { code[it].toByte() }, emptyMap()) },
            host,
            loadSound = { SoundResource(it, voices) },
        )
        runBlocking { interpreter.cycle() }
        assertEquals(21, waits)
    }

    // Logica 0: if (equaln(v0, 0)) { sound(7, f40); new.room(4); }
    @Test
    fun `cambiare stanza ferma il suono e accende il suo flag`() {
        val sound = CommandTable.commands.single { it.name == "sound" }.code
        val code = intArrayOf(0xFF, 0x01, 0, 0, 0xFF, 5, 0, sound, 7, 40, 0x12, 4, 0x00)
        val state = GameState()
        var stops = 0
        val host = object : GameHost {
            override fun stopSound() {
                stops++
            }
        }
        val voices = listOf(listOf(SoundNote(60, 254, 0)), emptyList(), emptyList(), emptyList())
        val interpreter = Interpreter(
            state,
            { LogicCode(0, ByteArray(code.size) { code[it].toByte() }, emptyMap()) },
            host,
            loadSound = { SoundResource(it, voices) },
        )
        runBlocking { interpreter.cycle() }
        assertEquals(4, state.variable(GameState.ROOM))
        assertEquals(1, stops)
        assertTrue(state.flag(40))
    }
}

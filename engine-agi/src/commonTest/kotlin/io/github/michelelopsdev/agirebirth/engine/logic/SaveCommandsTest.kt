package io.github.michelelopsdev.agirebirth.engine.logic

import io.github.michelelopsdev.agirebirth.engine.save.MemorySaveSlots
import io.github.michelelopsdev.agirebirth.engine.save.SaveSlots
import io.github.michelelopsdev.agirebirth.engine.save.SavedGame
import io.github.michelelopsdev.agirebirth.engine.screen.MessageWindow
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.runBlocking

class SaveCommandsTest {
    // Logica 0: if (isset(f12)) { increment(v31); return(); }
    // if (isset(f40)) { reset(f40); save.game(); } if (isset(f41)) { reset(f41); restore.game(); }
    private fun code(name: String) = CommandTable.commands.single { it.name == name }.code
    private val logic = intArrayOf(
        0xFF, 0x07, 12, 0xFF, 3, 0, code("increment"), 31, 0x00,
        0xFF, 0x07, 40, 0xFF, 3, 0, code("reset"), 40, code("save.game"),
        0xFF, 0x07, 41, 0xFF, 3, 0, code("reset"), 41, code("restore.game"),
    )
    private val slots = MemorySaveSlots()
    private val state = GameState(listOf(0, 7))
    private val seen = mutableListOf<MessageWindow>()
    private val keys = ArrayDeque<AgiKey>()
    private val game = game(state, slots)

    private fun game(state: GameState, slots: SaveSlots): Interpreter {
        lateinit var interpreter: Interpreter
        val host = object : GameHost {
            override suspend fun waitingForKey() {
                interpreter.texts.window?.let(seen::add)
                interpreter.pressKey(keys.removeFirstOrNull() ?: error("Manca un tasto"))
            }
        }
        interpreter = Interpreter(
            state, { LogicCode(0, ByteArray(logic.size) { logic[it].toByte() }, emptyMap()) }, host,
            loadPicture = { byteArrayOf(0xFF.toByte()) }, saveSlots = slots,
        )
        return interpreter
    }

    private fun cycleWith(flag: Int, vararg pressed: AgiKey, on: Interpreter = game) {
        keys.addAll(pressed)
        on.state.setFlag(flag, true)
        runBlocking { on.cycle() }
        assertTrue(keys.isEmpty(), "Tasti avanzati: $keys")
    }

    private fun letters(text: String) = text.map { AgiKey(it.code) }.toTypedArray()

    @Test
    fun `si sceglie il posto, si descrive e si riprende in una partita nuova`() {
        state.setVariable(30, 9)
        state.setInventoryRoom(1, GameState.CARRIED)
        cycleWith(40, AgiKey.DOWN, AgiKey.DOWN, AgiKey.ENTER, *letters("Bar"), AgiKey.ENTER)
        assertEquals("Bar", slots.descriptions()[2])
        assertEquals("> 3. -", seen[2].lines[4].trimEnd())
        assertNull(game.texts.window)

        val freshState = GameState(listOf(0, 7))
        val fresh = game(freshState, slots)
        cycleWith(41, AgiKey.ENTER, on = fresh)
        assertEquals(9, freshState.variable(30))
        assertEquals(GameState.CARRIED, freshState.inventoryRoom(1))
        // La logica 0 è ripartita subito con il flag 12, che dopo il ciclo si spegne.
        assertEquals(1, freshState.variable(31))
        assertFalse(freshState.flag(GameState.RESTORE_FLAG))
    }

    @Test
    fun `chi riprende trova Larry fermo, anche se camminava`() {
        state.setVariable(GameState.EGO_DIRECTION, 3)
        val saved = game.snapshot()!!
        assertEquals(3, saved.variables[GameState.EGO_DIRECTION])
        game.resume(saved)
        assertEquals(0, state.variable(GameState.EGO_DIRECTION))
    }

    @Test
    fun `con Esc non si salva`() {
        cycleWith(40, AgiKey.ESCAPE)
        cycleWith(40, AgiKey.ENTER, *letters("Bar"), AgiKey.ESCAPE)
        assertEquals(List(SaveSlots.COUNT) { null }, slots.descriptions())
    }

    @Test
    fun `senza descrizione ci sono i punti`() {
        state.setVariable(GameState.SCORE, 20)
        cycleWith(40, AgiKey.ENTER, AgiKey.ENTER)
        assertEquals("Score:20", slots.descriptions().first())
    }

    @Test
    fun `prima di sostituire una partita lo chiede`() {
        cycleWith(40, AgiKey.ENTER, *letters("Bar"), AgiKey.ENTER)
        state.setVariable(30, 5)
        cycleWith(40, AgiKey.ENTER, AgiKey.ENTER, AgiKey.ESCAPE)
        assertEquals(0, slots.load(0)!!.variables[30])
        cycleWith(40, AgiKey.ENTER, *letters("!"), AgiKey.ENTER, AgiKey.ENTER)
        assertEquals(5, slots.load(0)!!.variables[30])
        assertEquals("Bar!", slots.descriptions().first())
    }

    @Test
    fun `senza partite salvate la partita continua`() {
        state.setVariable(30, 5)
        cycleWith(41, AgiKey.ENTER)
        assertEquals("There are no saved games yet.", seen.single().lines.joinToString(" "))
        assertEquals(5, state.variable(30))
    }

    @Test
    fun `una partita che non si legge lascia tutto com'è`() {
        val broken = object : SaveSlots {
            override fun descriptions() = List(SaveSlots.COUNT) { if (it == 0) "???" else null }
            override fun save(slot: Int, description: String, game: SavedGame) = false
            override fun load(slot: Int): SavedGame? = null
        }
        val other = game(GameState(), broken)
        other.state.setVariable(30, 5)
        cycleWith(41, AgiKey.ENTER, AgiKey.ENTER, on = other)
        assertEquals(5, other.state.variable(30))
        assertEquals(0, other.state.variable(31))
    }
}

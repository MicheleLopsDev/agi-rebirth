package io.github.michelelopsdev.agirebirth.engine.logic

import io.github.michelelopsdev.agirebirth.engine.view.GameScreen
import io.github.michelelopsdev.agirebirth.engine.view.ObjectPlacement
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlinx.coroutines.runBlocking

class GameMenuTest {
    private val state = GameState().apply { setFlag(GameState.MENU_ALLOWED_FLAG, true) }
    private val room = GameScreen()
    private val keyboard = Keyboard(state, room, Motion(state, room, ObjectPlacement(room)))
    private val logic = LogicCode(0, ByteArray(0), mapOf(1 to "File ", 2 to "Save", 3 to "----", 4 to "Quit", 5 to "Speed ", 6 to "Fast"))
    private var onWait: () -> Unit = { error("Manca un tasto") }
    private val host = object : GameHost {
        override suspend fun waitingForKey() = onWait()
    }
    private val menu = GameMenu(state, keyboard, host)

    init {
        run("set.menu", 1)
        run("set.menu.item", 2, 10)
        run("set.menu.item", 3, 11)
        run("set.menu.item", 4, 12)
        run("set.menu", 5)
        run("set.menu.item", 6, 13)
        run("submit.menu")
        run("disable.item", 11)
    }

    private fun run(name: String, vararg arguments: Int) = runBlocking { menu.execute(name, arguments, logic) }

    private fun open(vararg keys: AgiKey) {
        keys.forEach(keyboard::press)
        run("menu.input")
        runBlocking { menu.openIfRequested() }
    }

    private fun chosen() = state.controllers.indices.filter { state.controllers[it] }

    @Test
    fun `Invio accende il controller della voce scelta`() {
        open(AgiKey.RIGHT, AgiKey.ENTER)
        assertEquals(listOf(13), chosen())
        assertNull(menu.picture)
    }

    @Test
    fun `una voce spenta non si può scegliere`() {
        open(AgiKey.DOWN, AgiKey.ENTER, AgiKey.DOWN, AgiKey.ENTER)
        assertEquals(listOf(12), chosen())
    }

    @Test
    fun `le frecce fanno il giro e la scelta si ricorda`() {
        open(AgiKey.UP, AgiKey.ESCAPE)
        assertEquals(emptyList(), chosen())
        open(AgiKey.LEFT, AgiKey.RIGHT, AgiKey.ENTER)
        assertEquals(listOf(12), chosen())
    }

    @Test
    fun `si apre solo se il gioco lo permette`() {
        state.setFlag(GameState.MENU_ALLOWED_FLAG, false)
        open()
        assertEquals(emptyList(), chosen())
    }

    @Test
    fun `il disegno mostra nomi, voci e voce spenta`() {
        // Dopo submit.menu non si aggiunge più nulla.
        run("set.menu", 1)
        onWait = {
            val picture = menu.picture!!
            assertEquals(listOf(1, 7), picture.names.map { it.column })
            assertEquals(listOf("Save", "----", "Quit"), picture.items.map { it.text })
            assertEquals(listOf(true, false, false), picture.items.map { it.selected })
            assertEquals(listOf(true, false, true), picture.items.map { it.enabled })
            keyboard.press(AgiKey.ESCAPE)
        }
        open()
        assertNull(menu.picture)
    }
}

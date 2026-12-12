package io.github.michelelopsdev.agirebirth.engine.logic

import io.github.michelelopsdev.agirebirth.engine.view.Cel
import io.github.michelelopsdev.agirebirth.engine.view.GameScreen
import io.github.michelelopsdev.agirebirth.engine.view.ObjectPlacement
import io.github.michelelopsdev.agirebirth.engine.view.ViewLoop
import io.github.michelelopsdev.agirebirth.engine.view.ViewResource
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlinx.coroutines.runBlocking

class InventoryScreenTest {
    private val state = GameState(listOf(0, GameState.CARRIED, 7, GameState.CARRIED, GameState.CARRIED))
    private val room = GameScreen()
    private val keyboard = Keyboard(state, room, Motion(state, room, ObjectPlacement(room)))
    private val seen = mutableListOf<String>()
    private var onWait: () -> Unit = { error("Manca un tasto") }
    private val host = object : GameHost {
        override suspend fun waitingForKey() = onWait()
        override fun messageShown(text: String) {
            seen.add(text)
        }
    }
    private val logic = LogicCode(0, ByteArray(0), emptyMap())
    private val texts = TextCommands(state, keyboard, host, { logic }, emptyList())
    private val cel = Cel(width = 2, height = 1, transparent = 0, mirrored = false, byteArrayOf(4, 4))
    private val inventory = InventoryScreen(
        state, keyboard, host, texts, room, listOf("?", "Wallet", "Rose", "Ring", "Knife"),
        loadView = { ViewResource(it, listOf(ViewLoop(listOf(cel))), "Contiene \$%v90") },
    )

    private fun run(name: String, vararg arguments: Int) = runBlocking { inventory.execute(name, arguments, logic) }

    @Test
    fun `l'elenco mostra solo quello che si ha, due per riga`() {
        onWait = {
            val screen = inventory.shown!!
            assertEquals(" Wallet".padEnd(35) + "Ring", screen.rowText(2))
            assertEquals(" Knife", screen.rowText(3))
            keyboard.press(AgiKey.ENTER)
        }
        run("status")
        assertNull(inventory.shown)
    }

    @Test
    fun `senza niente in tasca lo dice`() {
        (1..4).forEach { state.setInventoryRoom(it, 0) }
        onWait = {
            assertEquals("nothing", inventory.shown!!.rowText(2).trim())
            keyboard.press(AgiKey.ENTER)
        }
        run("status")
    }

    @Test
    fun `con il flag 13 si sceglie un oggetto`() {
        state.setFlag(GameState.CHOOSE_OBJECT_FLAG, true)
        listOf(AgiKey.DOWN, AgiKey.DOWN, AgiKey.LEFT, AgiKey.ENTER).forEach(keyboard::press)
        run("status")
        assertEquals(3, state.variable(GameState.CHOSEN_OBJECT))
        keyboard.press(AgiKey.ESCAPE)
        run("status")
        assertEquals(255, state.variable(GameState.CHOSEN_OBJECT))
    }

    @Test
    fun `un oggetto da vicino si vede in basso al centro con la sua descrizione`() {
        state.setVariable(90, 94)
        room.showPicture()
        val before = room.visible.colorAt(79, 167)
        onWait = {
            assertEquals(4, room.visible.colorAt(79, 167))
            keyboard.press(AgiKey.ENTER)
        }
        run("show.obj", 101)
        assertEquals(listOf("Contiene \$94"), seen)
        assertEquals(before, room.visible.colorAt(79, 167))
    }
}

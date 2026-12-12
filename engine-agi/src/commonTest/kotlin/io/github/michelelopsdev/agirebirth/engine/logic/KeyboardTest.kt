package io.github.michelelopsdev.agirebirth.engine.logic

import io.github.michelelopsdev.agirebirth.engine.view.GameScreen
import io.github.michelelopsdev.agirebirth.engine.view.ObjectPlacement
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class KeyboardTest {
    private val state = GameState()
    private val screen = GameScreen()
    private val motion = Motion(state, screen, ObjectPlacement(screen))
    private val keyboard = Keyboard(state, screen, motion)

    private fun press(key: AgiKey) {
        keyboard.press(key)
        keyboard.readNext()
        motion.syncEgoDirection()
    }

    @Test
    fun `una freccia fa partire Larry e la stessa freccia lo ferma`() {
        press(AgiKey.RIGHT)
        assertEquals(3, screen.objects[0].direction)
        press(AgiKey.UP)
        assertEquals(1, screen.objects[0].direction)
        press(AgiKey.UP)
        assertEquals(0, screen.objects[0].direction)
    }

    @Test
    fun `un tasto di set key accende il suo controller`() {
        state.keyControllers[AgiKey.function(1)] = 1
        press(AgiKey.function(1))
        assertTrue(state.controllers[1])
        assertEquals(0, state.variable(GameState.KEY_PRESSED))
    }

    @Test
    fun `gli altri tasti vanno in v19, uno per ciclo`() {
        keyboard.press(AgiKey('a'.code))
        keyboard.press(AgiKey.ENTER)
        keyboard.readNext()
        assertEquals('a'.code, state.variable(GameState.KEY_PRESSED))
        keyboard.readNext()
        assertEquals(13, state.variable(GameState.KEY_PRESSED))
    }

    @Test
    fun `alzando il dito dalla croce Larry si ferma, ma solo dopo un passo`() {
        keyboard.press(AgiKey.RIGHT)
        keyboard.press(AgiKey.RELEASED)
        keyboard.readNext()
        motion.syncEgoDirection()
        assertEquals(3, screen.objects[0].direction)
        keyboard.readNext()
        motion.syncEgoDirection()
        assertEquals(0, screen.objects[0].direction)
    }

    @Test
    fun `il dito che si alza durante un messaggio ferma Larry e non chiude il messaggio`() {
        press(AgiKey.RIGHT)
        keyboard.press(AgiKey.RELEASED)
        assertEquals(null, keyboard.take())
        motion.syncEgoDirection()
        assertEquals(0, screen.objects[0].direction)
    }
}

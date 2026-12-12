package io.github.michelelopsdev.agirebirth.engine.logic

import kotlin.test.Test
import kotlin.test.assertEquals

class GameStateTest {
    @Test
    fun `le variabili girano a 8 bit come nell'originale`() {
        val state = GameState()
        state.setVariable(3, 256)
        assertEquals(0, state.variable(3))
        state.setVariable(3, -1)
        assertEquals(255, state.variable(3))
    }

    @Test
    fun `la tabella ha 183 comandi e 20 test`() {
        assertEquals(183, CommandTable.commands.size)
        assertEquals(20, CommandTable.conditions.size)
        assertEquals("new.room", CommandTable.command(0x12)?.name)
    }
}

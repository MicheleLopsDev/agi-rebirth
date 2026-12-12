package io.github.michelelopsdev.agirebirth.engine.logic

import kotlin.test.Test
import kotlin.test.assertEquals

class GameClockTest {
    private val state = GameState()
    private val clock = GameClock(state)

    private fun time() = (11..14).map(state::variable)

    @Test
    fun `dopo venti cicli da 50 millesimi passa un secondo`() {
        repeat(19) { clock.advance(50) }
        assertEquals(listOf(0, 0, 0, 0), time())
        clock.advance(50)
        assertEquals(listOf(1, 0, 0, 0), time())
    }

    @Test
    fun `i secondi diventano minuti, ore e giorni`() {
        listOf(59, 59, 23, 0).forEachIndexed { index, value -> state.setVariable(11 + index, value) }
        clock.advance(1000)
        assertEquals(listOf(0, 0, 0, 1), time())
    }
}

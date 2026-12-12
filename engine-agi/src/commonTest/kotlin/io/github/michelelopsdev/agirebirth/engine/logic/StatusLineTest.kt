package io.github.michelelopsdev.agirebirth.engine.logic

import io.github.michelelopsdev.agirebirth.engine.screen.TextScreen
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.runBlocking

class StatusLineTest {
    private val state = GameState().apply { setVariable(GameState.MAX_SCORE, 222) }
    private val screen = TextScreen()
    private val status = StatusLine(state, screen)

    private fun run(name: String) = runBlocking { status.execute(name, IntArray(0), LogicCode(0, ByteArray(0), emptyMap())) }

    @Test
    fun `mostra punti e suono`() {
        run("status.line.on")
        assertEquals(" Score:0 of 222               Sound:off", screen.rowText(0))
        run("status.line.off")
        assertEquals("", screen.rowText(0))
    }

    @Test
    fun `si riscrive solo quando cambia qualcosa`() {
        run("status.line.on")
        screen.write("10:00", column = 20, row = 0, foreground = 0, background = 15)
        status.refresh()
        assertEquals("10:00", screen.rowText(0).substring(20, 25))
        state.setVariable(GameState.SCORE, 5)
        status.refresh()
        assertEquals(" Score:5 of 222               Sound:off", screen.rowText(0))
    }
}

package io.github.michelelopsdev.agirebirth.engine.logic

import io.github.michelelopsdev.agirebirth.engine.view.Cel
import io.github.michelelopsdev.agirebirth.engine.view.GameScreen
import io.github.michelelopsdev.agirebirth.engine.view.ObjectPlacement
import io.github.michelelopsdev.agirebirth.engine.view.ViewLoop
import io.github.michelelopsdev.agirebirth.engine.view.ViewResource
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ObjectCommandsTest {
    private val state = GameState()
    private val screen = GameScreen()

    // Due loop, di 3 e di 1 cel, tutti di 6x5.
    private val view = ViewResource(7, listOf(loop(3), loop(1)), null)
    private val placement = ObjectPlacement(screen)
    private val commands = ObjectCommands(state, screen, placement, Motion(state, screen, placement), Animation(state, placement), { byteArrayOf(0xFF.toByte()) }, { view })

    private fun loop(cels: Int) = ViewLoop(List(cels) { Cel(6, 5, 15, false, ByteArray(30)) })

    private fun run(name: String, vararg arguments: Int) = assertTrue(commands.execute(name, arguments), name)

    private fun showEgo(x: Int, y: Int) {
        run("animate.obj", 0)
        run("set.view", 0, 7)
        run("position", 0, x, y)
        run("draw", 0)
    }

    @Test
    fun `cambiare loop tiene il cel solo se esiste`() {
        run("set.view", 0, 7)
        run("set.cel", 0, 2)
        run("set.loop", 0, 1)
        run("current.cel", 0, 50)
        run("current.loop", 0, 51)
        run("current.view", 0, 52)
        assertEquals(listOf(0, 1, 7), listOf(50, 51, 52).map(state::variable))
    }

    @Test
    fun `last cel e numero di loop`() {
        run("set.view", 0, 7)
        run("last.cel", 0, 50)
        run("number.of.loops", 0, 51)
        assertEquals(2, state.variable(50))
        assertEquals(2, state.variable(51))
    }

    @Test
    fun `draw porta Larry sotto l'orizzonte e calcola la priorità`() {
        showEgo(10, 20)
        val ego = screen.objects[0]
        assertEquals(37, ego.y)
        assertEquals(4, ego.priority)
        assertTrue(ego.drawn)
        run("erase", 0)
        assertFalse(ego.drawn)
    }

    @Test
    fun `una priorità fissata resta finché non si libera`() {
        run("set.priority", 0, 12)
        showEgo(10, 100)
        // animate.obj azzera le opzioni: la priorità torna a dipendere dalla riga.
        assertEquals(9, screen.objects[0].priority)
        run("set.priority", 0, 12)
        run("reposition.to", 0, 10, 160)
        assertEquals(12, screen.objects[0].priority)
        run("release.priority", 0)
        run("reposition.to", 0, 10, 160)
        assertEquals(14, screen.objects[0].priority)
    }

    @Test
    fun `reposition legge numeri con il segno`() {
        showEgo(50, 100)
        state.setVariable(60, 256 - 10)
        state.setVariable(61, 5)
        run("reposition", 0, 60, 61)
        assertEquals(40 to 105, screen.objects[0].let { it.x to it.y })
    }

    @Test
    fun `i test di posizione guardano punti diversi dei piedi`() {
        showEgo(10, 100)
        fun test(name: String, left: Int, right: Int) = commands.test(name, intArrayOf(0, left, 90, right, 110))
        assertTrue(test("posn", 10, 10))
        assertTrue(test("obj.in.box", 10, 15))
        assertFalse(test("obj.in.box", 10, 14))
        assertTrue(test("center.posn", 13, 13))
        assertTrue(test("right.posn", 15, 15))
        assertFalse(commands.test("posn", intArrayOf(0, 0, 0, 159, 99)))
    }

    @Test
    fun `la distanza è 255 se un oggetto non si vede`() {
        showEgo(10, 100)
        run("distance", 0, 1, 50)
        assertEquals(255, state.variable(50))
        run("animate.obj", 1)
        run("set.view", 1, 7)
        run("position", 1, 30, 110)
        run("draw", 1)
        run("distance", 0, 1, 50)
        assertEquals(30, state.variable(50))
    }

    @Test
    fun `un comando sconosciuto non è nostro`() {
        assertFalse(commands.execute("sound", intArrayOf(1, 2)))
    }
}

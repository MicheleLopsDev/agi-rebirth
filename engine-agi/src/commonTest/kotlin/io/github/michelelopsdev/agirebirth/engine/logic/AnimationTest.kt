package io.github.michelelopsdev.agirebirth.engine.logic

import io.github.michelelopsdev.agirebirth.engine.view.AnimatedObject
import io.github.michelelopsdev.agirebirth.engine.view.Cel
import io.github.michelelopsdev.agirebirth.engine.view.CycleKind
import io.github.michelelopsdev.agirebirth.engine.view.GameScreen
import io.github.michelelopsdev.agirebirth.engine.view.ObjectPlacement
import io.github.michelelopsdev.agirebirth.engine.view.ViewLoop
import io.github.michelelopsdev.agirebirth.engine.view.ViewResource
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class AnimationTest {
    private val state = GameState()
    private val animation = Animation(state, ObjectPlacement(GameScreen()))

    private fun item(loops: Int, cels: Int = 3) = AnimatedObject(1).apply {
        startAnimating()
        changeView(ViewResource(7, List(loops) { ViewLoop(List(cels) { Cel(6, 5, 15, false, ByteArray(30)) }) }, null))
        placeAt(50, 100)
    }

    private fun cels(item: AnimatedObject, cycles: Int) = List(cycles) {
        animation.advance(item)
        item.celNumber
    }

    @Test
    fun `i cel girano in avanti e all'indietro`() {
        val item = item(loops = 1)
        assertEquals(listOf(1, 2, 0, 1), cels(item, 4))
        item.cycleKind = CycleKind.BACKWARD
        assertEquals(listOf(0, 2, 1), cels(item, 3))
    }

    @Test
    fun `cycle time rallenta l'animazione e con zero la ferma`() {
        val item = item(loops = 1)
        item.cycleTime = 2
        item.cycleCountdown = 2
        assertEquals(listOf(0, 1, 1, 2), cels(item, 4))
        item.cycleCountdown = 0
        assertEquals(listOf(2, 2), cels(item, 2))
    }

    @Test
    fun `end of loop accende il flag all'ultimo cel e si ferma`() {
        val item = item(loops = 1)
        state.setFlag(70, true)
        animation.playOnce(item, CycleKind.TO_LAST, flag = 70)
        assertFalse(state.flag(70))
        // Il primo cambio si salta: il cel di partenza si deve vedere.
        assertEquals(listOf(0, 1), cels(item, 2))
        assertFalse(state.flag(70))
        assertEquals(listOf(2, 2), cels(item, 2))
        assertTrue(state.flag(70))
        assertFalse(item.cycling)
    }

    @Test
    fun `il loop segue la direzione`() {
        fun loopsFor(loops: Int) = (1..8).map { direction ->
            item(loops).apply { this.direction = direction }.also(animation::advance).loopNumber
        }
        assertEquals(listOf(3, 0, 0, 0, 2, 1, 1, 1), loopsFor(4))
        assertEquals(listOf(0, 0, 0, 0, 0, 1, 1, 1), loopsFor(2))
        assertEquals(List(8) { 0 }, loopsFor(5))
    }

    @Test
    fun `un loop fissato non cambia`() {
        val item = item(loops = 4)
        item.fixedLoop = true
        item.direction = 7
        animation.advance(item)
        assertEquals(0, item.loopNumber)
    }
}

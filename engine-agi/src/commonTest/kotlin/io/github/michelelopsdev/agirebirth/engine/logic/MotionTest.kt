package io.github.michelelopsdev.agirebirth.engine.logic

import io.github.michelelopsdev.agirebirth.engine.picture.PicturePlanes
import io.github.michelelopsdev.agirebirth.engine.view.AnimatedObject
import io.github.michelelopsdev.agirebirth.engine.view.Cel
import io.github.michelelopsdev.agirebirth.engine.view.GameScreen
import io.github.michelelopsdev.agirebirth.engine.view.MotionKind
import io.github.michelelopsdev.agirebirth.engine.view.ObjectPlacement
import io.github.michelelopsdev.agirebirth.engine.view.ViewLoop
import io.github.michelelopsdev.agirebirth.engine.view.ViewResource
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class MotionTest {
    private val state = GameState()
    private val screen = GameScreen()
    private val motion = Motion(state, screen, ObjectPlacement(screen), Random(1))
    private val smallView = ViewResource(7, listOf(ViewLoop(listOf(Cel(6, 5, 15, false, ByteArray(30))))), null)

    private fun show(number: Int, x: Int, y: Int): AnimatedObject = screen.objects[number].apply {
        startAnimating()
        changeView(smallView)
        placeAt(x, y)
        drawn = true
    }

    private fun cycles(count: Int) = repeat(count) {
        motion.syncEgoDirection()
        motion.chooseDirections()
        motion.moveAll()
    }

    private fun walkEgo(direction: Int) = state.setVariable(GameState.EGO_DIRECTION, direction)

    @Test
    fun `Larry va dove dice v6`() {
        val ego = show(0, 50, 100)
        walkEgo(4)
        cycles(3)
        assertEquals(53 to 103, ego.x to ego.y)
    }

    @Test
    fun `con un tocco Larry porta i piedi in quel punto e si ferma`() {
        val ego = show(0, 50, 100)
        motion.walkTo(70, 110)
        cycles(50)
        assertEquals(70 to 110, ego.x + ego.width / 2 to ego.y)
        assertEquals(0, state.variable(GameState.EGO_DIRECTION))
    }

    @Test
    fun `una freccia o il gioco che lo ferma valgono più del tocco`() {
        val ego = show(0, 50, 100)
        motion.walkTo(150, 100)
        cycles(3)
        walkEgo(0)
        cycles(5)
        assertEquals(53, ego.x)
    }

    @Test
    fun `davanti a un ostacolo Larry si ferma, e non riparte da solo`() {
        val ego = show(0, 50, 100)
        val obstacle = show(1, 60, 100)
        motion.walkTo(100, 100)
        cycles(20)
        assertEquals(0, state.variable(GameState.EGO_DIRECTION))
        val stopped = ego.x
        obstacle.placeAt(60, 150)
        cycles(20)
        assertEquals(stopped, ego.x)
    }

    @Test
    fun `un tocco oltre il bordo fa uscire Larry`() {
        show(0, 5, 100)
        motion.walkTo(0, 100)
        var edge = 0
        repeat(10) {
            cycles(1)
            edge = maxOf(edge, state.variable(GameState.EGO_EDGE))
        }
        assertEquals(ScreenEdge.LEFT, edge)
    }

    @Test
    fun `se lo guida il gioco il tocco non conta`() {
        val ego = show(0, 50, 100)
        motion.playerControl = false
        motion.walkTo(100, 100)
        motion.playerControl = true
        cycles(5)
        assertEquals(50, ego.x)
    }

    @Test
    fun `con step time 3 si muove un ciclo su tre`() {
        val ego = show(0, 50, 100)
        ego.stepTime = 3
        ego.stepCountdown = 3
        ego.stepSize = 2
        walkEgo(3)
        cycles(6)
        assertEquals(54, ego.x)
    }

    @Test
    fun `Larry che tocca il bordo destro mette 2 in v2`() {
        val ego = show(0, 153, 100)
        walkEgo(3)
        cycles(1)
        assertEquals(0, state.variable(GameState.EGO_EDGE))
        cycles(1)
        assertEquals(2, state.variable(GameState.EGO_EDGE))
        assertEquals(154, ego.x)
    }

    @Test
    fun `l'orizzonte vale come il bordo in alto`() {
        val ego = show(0, 50, 37)
        walkEgo(1)
        cycles(1)
        assertEquals(1, state.variable(GameState.EGO_EDGE))
        assertEquals(37, ego.y)
    }

    @Test
    fun `un altro oggetto al bordo va in v4 e v5`() {
        show(3, 0, 100).direction = 7
        cycles(1)
        assertEquals(3, state.variable(GameState.OBJECT_EDGE_NUMBER))
        assertEquals(4, state.variable(GameState.OBJECT_EDGE))
    }

    @Test
    fun `un muro ferma Larry`() {
        for (y in 0 until PicturePlanes.HEIGHT) screen.background.priorities[y * PicturePlanes.WIDTH + 60] = 0
        val ego = show(0, 50, 100)
        walkEgo(3)
        cycles(10)
        assertEquals(54, ego.x)
    }

    @Test
    fun `move obj arriva, accende il flag e rimette il passo di prima`() {
        val item = show(1, 20, 100)
        motion.moveTo(item, 41, 110, step = 3, flag = 80)
        cycles(5)
        assertFalse(state.flag(80))
        cycles(10)
        assertTrue(state.flag(80))
        // Si ferma a meno di un passo dal punto.
        assertEquals(41 to 109, item.x to item.y)
        assertEquals(1, item.stepSize)
        assertEquals(0, item.direction)
    }

    @Test
    fun `mentre il gioco muove Larry le frecce non contano`() {
        val ego = show(0, 50, 100)
        motion.moveTo(ego, 60, 100, step = 0, flag = 80)
        walkEgo(7)
        cycles(3)
        assertEquals(53, ego.x)
        cycles(10)
        assertEquals(60, ego.x)
        assertTrue(motion.playerControl)
        assertEquals(0, state.variable(GameState.EGO_DIRECTION))
    }

    @Test
    fun `follow ego raggiunge Larry e accende il flag`() {
        show(0, 100, 120)
        val dog = show(1, 20, 60)
        dog.ignoresObjects = true
        motion.startFollowing(dog, step = 8, flag = 90)
        cycles(1)
        assertEquals(21 to 61, dog.x to dog.y)
        cycles(100)
        assertTrue(state.flag(90))
        assertEquals(MotionKind.NORMAL, dog.motionKind)
        assertTrue(100 - dog.x < 8 && 120 - dog.y < 8)
    }

    @Test
    fun `chi vaga si muove e resta nello schermo`() {
        val item = show(1, 80, 100)
        motion.startWandering(item)
        val places = List(200) {
            cycles(1)
            item.x to item.y
        }
        assertTrue(places.toSet().size > 20)
        assertTrue(places.all { (x, y) -> x in 0..154 && y in 37..167 })
    }

    @Test
    fun `non si entra nel rettangolo di block se non lo si ignora`() {
        val ego = show(0, 50, 100)
        motion.block = Block(55, 90, 80, 110)
        walkEgo(3)
        cycles(20)
        assertEquals(55, ego.x)
        ego.ignoresBlocks = true
        walkEgo(3)
        cycles(5)
        assertEquals(60, ego.x)
    }

    @Test
    fun `la direzione verso un punto ha otto valori e zero vicino`() {
        assertEquals(1, directionTowards(0, -10, 2))
        assertEquals(2, directionTowards(10, -10, 2))
        assertEquals(6, directionTowards(-10, 10, 2))
        assertEquals(7, directionTowards(-10, 1, 2))
        assertEquals(0, directionTowards(1, -1, 2))
    }
}

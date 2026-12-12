package io.github.michelelopsdev.agirebirth.engine.view

import io.github.michelelopsdev.agirebirth.engine.picture.PicturePlanes
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class GameScreenTest {
    private val emptyPicture = byteArrayOf(0xFF.toByte())

    // Una VIEW con un solo cel pieno di un colore; il trasparente è il 15, che non compare mai.
    private fun block(color: Int, width: Int = 4, height: Int = 3): ViewResource {
        val cel = Cel(width, height, 15, false, ByteArray(width * height) { color.toByte() })
        return ViewResource(1, listOf(ViewLoop(listOf(cel))), null)
    }

    private fun screen() = GameScreen().apply { drawPicture(emptyPicture) }

    private fun GameScreen.show(number: Int, color: Int, x: Int, y: Int): AnimatedObject {
        val item = objects[number]
        item.startAnimating()
        item.changeView(block(color))
        item.placeAt(x, y)
        item.priority = PriorityBands.priorityOf(y)
        item.drawn = true
        return item
    }

    private fun PicturePlanes.fillPriority(priority: Int) = priorities.fill(priority.toByte())

    @Test
    fun `la posizione è il punto in basso a sinistra`() {
        val screen = screen()
        screen.show(1, color = 2, x = 10, y = 100)
        screen.showPicture()
        assertEquals(2, screen.visible.colorAt(10, 100))
        assertEquals(2, screen.visible.colorAt(13, 98))
        assertEquals(15, screen.visible.colorAt(10, 97))
        assertEquals(15, screen.visible.colorAt(14, 100))
    }

    @Test
    fun `una parte di stanza più vicina copre l'oggetto`() {
        val screen = screen()
        screen.background.fillPriority(14)
        screen.show(1, color = 2, x = 10, y = 100)
        screen.showPicture()
        assertEquals(15, screen.visible.colorAt(10, 100))
    }

    @Test
    fun `sopra una linea di controllo decide la priorità che c'è sotto`() {
        val screen = screen()
        screen.background.fillPriority(14)
        for (x in 0 until PicturePlanes.WIDTH) screen.background.priorities[100 * PicturePlanes.WIDTH + x] = 0
        screen.show(1, color = 2, x = 10, y = 100)
        screen.showPicture()
        assertEquals(15, screen.visible.colorAt(10, 100))
    }

    @Test
    fun `chi ha i piedi più in basso sta davanti`() {
        val screen = screen()
        screen.show(1, color = 2, x = 10, y = 101)
        screen.show(2, color = 3, x = 10, y = 100)
        screen.showPicture()
        assertEquals(2, screen.visible.colorAt(10, 100))
    }

    @Test
    fun `la stanza nuova si vede solo dopo show pic`() {
        val screen = screen()
        screen.show(1, color = 2, x = 10, y = 100)
        screen.refresh()
        assertEquals(15, screen.visible.colorAt(10, 100))
        screen.showPicture()
        assertEquals(2, screen.visible.colorAt(10, 100))
    }

    @Test
    fun `add to pic resta nella stanza e disegna il muro intorno ai piedi`() {
        val screen = screen()
        screen.addToPicture(block(5), 0, 0, x = 20, y = 100, priority = 9, margin = 0)
        assertEquals(5, screen.background.colorAt(20, 100))
        assertEquals(0, screen.background.priorityAt(20, 100))
        assertEquals(0, screen.background.priorityAt(23, 99))
        assertEquals(9, screen.background.priorityAt(21, 99))
    }

    @Test
    fun `un oggetto su un muro si sposta nel posto libero più vicino`() {
        val screen = screen()
        for (x in 0 until PicturePlanes.WIDTH) screen.background.priorities[100 * PicturePlanes.WIDTH + x] = 0
        val item = screen.show(1, color = 2, x = 10, y = 100)
        val placement = ObjectPlacement(screen)
        assertFalse(placement.canStay(item))
        placement.findFreePlace(item)
        assertEquals(9 to 101, item.x to item.y)
    }

    @Test
    fun `chi ignora i blocchi passa sulla linea 1 ma non sul muro`() {
        val screen = screen()
        val item = screen.show(1, color = 2, x = 10, y = 100)
        screen.background.fillPriority(1)
        val placement = ObjectPlacement(screen)
        assertFalse(placement.canStay(item))
        item.ignoresBlocks = true
        assertTrue(placement.canStay(item))
        screen.background.fillPriority(0)
        assertFalse(placement.canStay(item))
    }

    @Test
    fun `se non c'è posto l'oggetto resta dov'era`() {
        val screen = screen()
        screen.background.fillPriority(0)
        val item = screen.show(1, color = 2, x = 10, y = 100)
        ObjectPlacement(screen).findFreePlace(item)
        assertEquals(10 to 100, item.x to item.y)
    }

    @Test
    fun `due oggetti non stanno sulla stessa riga uno sopra l'altro`() {
        val screen = screen()
        screen.show(1, color = 2, x = 10, y = 100)
        val second = screen.show(2, color = 3, x = 12, y = 100)
        val placement = ObjectPlacement(screen)
        assertTrue(placement.touchesAnother(second))
        second.ignoresObjects = true
        assertFalse(placement.touchesAnother(second))
    }
}

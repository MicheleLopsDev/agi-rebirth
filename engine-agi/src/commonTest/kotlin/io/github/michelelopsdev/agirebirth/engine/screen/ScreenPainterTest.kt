package io.github.michelelopsdev.agirebirth.engine.screen

import io.github.michelelopsdev.agirebirth.engine.picture.PicturePlanes
import kotlin.test.Test
import kotlin.test.assertEquals

class ScreenPainterTest {
    private val painter = ScreenPainter(Font8x8(emptyMap()))

    private fun ByteArray.colorAt(x: Int, y: Int) = this[y * ScreenPainter.WIDTH + x].toInt()

    @Test
    fun `quando trema lo schermo si sposta di 8 punti a destra e 4 in basso`() {
        val text = TextScreen().apply { fill(0, 0, 0, 0, color = 4) }
        val colors = painter.paint(PicturePlanes(), roomRow = 1, text, window = null, moved = true)
        assertEquals(0, colors.colorAt(7, 4))
        assertEquals(0, colors.colorAt(8, 3))
        assertEquals(4, colors.colorAt(8, 4))
        assertEquals(4, colors.colorAt(15, 11))
        assertEquals(0, colors.colorAt(16, 11))
    }

    @Test
    fun `il menu ha la riga bianca e il riquadro con la linea nera`() {
        val items = listOf(MenuLabel("Save", row = 2, column = 1), MenuLabel("Quit", row = 3, column = 1))
        val menu = MenuPicture(listOf(MenuLabel("File", row = 0, column = 1)), items)
        val colors = painter.paint(PicturePlanes(), roomRow = 1, TextScreen(), window = null, menu = menu)
        assertEquals(15, colors.colorAt(319, 7))
        assertEquals(15, colors.colorAt(0, 8))
        assertEquals(0, colors.colorAt(2, 10))
        assertEquals(15, colors.colorAt(3, 11))
        // 6 lettere per 4 righe: il riquadro finisce a 48, 40.
        assertEquals(15, colors.colorAt(47, 39))
    }
}

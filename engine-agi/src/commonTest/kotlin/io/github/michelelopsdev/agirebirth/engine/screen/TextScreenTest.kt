package io.github.michelelopsdev.agirebirth.engine.screen

import io.github.michelelopsdev.agirebirth.engine.picture.PicturePlanes
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class TextScreenTest {
    // La "A" di font8x8: la prima riga è 0x0C, cioè i punti 2 e 3 accesi.
    private val font = parseFont8x8("# prova\n0041 0C1E33333F333300\n003F 1E3330180C000C00\n")
    private val painter = ScreenPainter(font)

    private fun ByteArray.colorAt(x: Int, y: Int) = this[y * ScreenPainter.WIDTH + x].toInt()

    @Test
    fun `il bit 0 di ogni riga è il punto più a sinistra`() {
        assertFalse(font.isLit('A', 1, 0))
        assertTrue(font.isLit('A', 2, 0))
        assertTrue(font.isLit('A', 3, 0))
        assertFalse(font.isLit('A', 4, 0))
    }

    @Test
    fun `una lettera che manca si disegna come punto interrogativo`() {
        assertFalse(font.has('Z'))
        assertTrue(font.isLit('Z', 1, 0))
    }

    @Test
    fun `il testo copre la stanza solo dove è scritto`() {
        val text = TextScreen()
        text.write("A", column = 2, row = 1, foreground = 14, background = 1)
        val colors = painter.paint(PicturePlanes(), roomRow = 1, text, window = null)
        assertEquals(14, colors.colorAt(2 * 8 + 2, 8))
        assertEquals(1, colors.colorAt(2 * 8, 8))
        assertEquals(PicturePlanes.EMPTY_COLOR, colors.colorAt(0, 8))
        assertEquals(0, colors.colorAt(0, 0))
    }

    @Test
    fun `il testo oltre la quarantesima colonna continua sotto`() {
        val text = TextScreen()
        text.write("AB\nC", column = 39, row = 3, foreground = 15, background = 0)
        assertEquals('A', text.cellAt(39, 3)?.letter)
        assertEquals("B", text.rowText(4))
        assertEquals("C", text.rowText(5))
    }

    @Test
    fun `fill copre ed erase fa tornare la stanza`() {
        val text = TextScreen()
        text.fill(22, 0, 24, 39, color = 0)
        assertEquals(0, text.cellAt(5, 23)?.background)
        text.erase(22, 23)
        assertNull(text.cellAt(5, 23))
        assertEquals(0, text.cellAt(5, 24)?.background)
    }

    @Test
    fun `la finestra sta al centro con il bordo rosso`() {
        val window = messageWindow(listOf("AAAA", "AA"))
        assertEquals(18, window.column)
        assertEquals(9, window.row)
        val colors = painter.paint(PicturePlanes(), roomRow = 1, TextScreen(), window)
        val left = 18 * 8 - 10
        val top = 10 * 8 - 5
        assertEquals(listOf(15, 4, 15), listOf(0, 1, 2).map { colors.colorAt(left + 40, top + it) })
        assertEquals(listOf(15, 4, 15), listOf(0, 2, 4).map { colors.colorAt(left + it, top + 10) })
        assertEquals(0, colors.colorAt(18 * 8 + 2, 80))
    }
}

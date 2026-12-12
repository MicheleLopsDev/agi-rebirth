package io.github.michelelopsdev.agirebirth.engine.screen

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class TextScreenTest {
    // La "A" di font8x8: la prima riga è 0x0C, cioè i punti 2 e 3 accesi.
    private val font = parseFont8x8("# prova\n0041 0C1E33333F333300\n003F 1E3330180C000C00\n")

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
    fun `write scrive la lettera nella cella giusta con i due colori`() {
        val screen = TextScreen(font)
        screen.write("A", column = 2, row = 1, foreground = 14, background = 1)
        assertEquals(14, screen.colorAt(2 * 8 + 2, 8))
        assertEquals(1, screen.colorAt(2 * 8, 8))
        assertEquals(0, screen.colorAt(0, 0))
    }

    @Test
    fun `il testo oltre la quarantesima colonna si tronca`() {
        val screen = TextScreen(font)
        screen.write("AA", column = 39, row = 0, foreground = 15, background = 15)
        assertEquals(15, screen.colorAt(319, 0))
    }
}

package io.github.michelelopsdev.agirebirth.engine.view

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ViewResourceTest {
    private fun bytes(vararg values: Int) = ByteArray(values.size) { values[it].toByte() }

    private fun row(cel: Cel, y: Int): List<Int> = (0 until cel.width).map { cel.colorAt(it, y) }

    // Un loop con un cel di 3x2, trasparente 0. Prima riga: un 4 e due 2; seconda: un 5, poi lo zero
    // che chiude la riga lascia trasparenti gli ultimi due punti.
    private val oneCel = bytes(
        0, 0, 1, 0, 0, 7, 0,
        1, 3, 0,
        3, 2, 0x00, 0x41, 0x22, 0x00, 0x51, 0x00,
    )

    @Test
    fun `un cel si decomprime riga per riga`() {
        val view = readView(1, oneCel)
        val cel = view.loops.single().cels.single()
        assertEquals(3, cel.width)
        assertEquals(2, cel.height)
        assertEquals(listOf(4, 2, 2), row(cel, 0))
        assertEquals(listOf(5, 0, 0), row(cel, 1))
        assertTrue(cel.isTransparent(2, 1))
        assertFalse(cel.mirrored)
        assertNull(view.description)
    }

    // Due loop che usano lo stesso cel: è del loop 0 (bit 4-6 a zero) e ha il bit dello specchio.
    private val sharedCel = bytes(
        0, 0, 2, 0, 0, 9, 0, 12, 0,
        1, 6, 0,
        1, 3, 0,
        3, 2, 0x80, 0x41, 0x22, 0x00, 0x41, 0x00,
    )

    @Test
    fun `nel suo loop il cel condiviso resta dritto`() {
        val cel = readView(1, sharedCel).loops[0].cels.single()
        assertFalse(cel.mirrored)
        assertEquals(listOf(4, 2, 2), row(cel, 0))
    }

    @Test
    fun `negli altri loop il cel condiviso si gira compresi i punti trasparenti`() {
        val cel = readView(1, sharedCel).loops[1].cels.single()
        assertTrue(cel.mirrored)
        assertEquals(listOf(2, 2, 4), row(cel, 0))
        assertEquals(listOf(0, 0, 4), row(cel, 1))
    }

    @Test
    fun `la descrizione degli oggetti dell'inventario`() {
        val view = readView(2, bytes(0, 0, 0, 5, 0, 'M'.code, 'e'.code, 'l'.code, 'a'.code, 0))
        assertEquals("Mela", view.description)
        assertTrue(view.loops.isEmpty())
    }

    @Test
    fun `una riga più larga del cel è un errore con il numero della VIEW`() {
        val wrong = bytes(0, 0, 1, 0, 0, 7, 0, 1, 3, 0, 2, 1, 0, 0x43, 0x00)
        val error = assertFailsWith<ViewException> { readView(9, wrong) }
        assertTrue(error.message!!.startsWith("La VIEW 9"))
    }

    @Test
    fun `una VIEW tagliata è un errore, non un crash`() {
        assertFailsWith<ViewException> { readView(3, oneCel.copyOf(15)) }
    }

    @Test
    fun `le bande di priorità`() {
        assertEquals(4, PriorityBands.priorityOf(0))
        assertEquals(4, PriorityBands.priorityOf(47))
        assertEquals(5, PriorityBands.priorityOf(48))
        assertEquals(5, PriorityBands.priorityOf(59))
        assertEquals(6, PriorityBands.priorityOf(60))
        assertEquals(14, PriorityBands.priorityOf(167))
        assertEquals(48, PriorityBands.firstRowOf(5))
        assertEquals(156, PriorityBands.firstRowOf(14))
    }
}

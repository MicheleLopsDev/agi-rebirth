package io.github.michelelopsdev.agirebirth.engine.picture

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class PictureRendererTest {
    private fun bytes(vararg values: Int) = ByteArray(values.size) { values[it].toByte() }

    // I punti del piano dei colori che non sono più bianchi, come coppie (x, y).
    private fun coloredPoints(planes: PicturePlanes): Set<Pair<Int, Int>> {
        val points = mutableSetOf<Pair<Int, Int>>()
        for (y in 0 until PicturePlanes.HEIGHT) {
            for (x in 0 until PicturePlanes.WIDTH) {
                if (planes.colorAt(x, y) != PicturePlanes.EMPTY_COLOR) points.add(x to y)
            }
        }
        return points
    }

    @Test
    fun `i piani iniziano bianco e rosso`() {
        val planes = PicturePlanes()
        assertEquals(15, planes.colorAt(0, 0))
        assertEquals(4, planes.priorityAt(159, 167))
    }

    @Test
    fun `una linea orizzontale accende tutti i punti tra i due estremi`() {
        val planes = renderPicture(bytes(0xF0, 1, 0xF6, 10, 5, 13, 5, 0xFF))
        assertEquals(setOf(10 to 5, 11 to 5, 12 to 5, 13 to 5), coloredPoints(planes))
        assertEquals(1, planes.colorAt(10, 5))
    }

    @Test
    fun `una diagonale con l'arrotondamento di Sierra`() {
        // Da (0,0) a (4,2): l'errore in y, l'asse più corto, parte da metà di 4.
        val planes = renderPicture(bytes(0xF0, 0, 0xF6, 0, 0, 4, 2, 0xFF))
        assertEquals(setOf(0 to 0, 1 to 1, 2 to 1, 3 to 2, 4 to 2), coloredPoints(planes))
    }

    @Test
    fun `le linee a scalino F4 partono in verticale`() {
        val planes = renderPicture(bytes(0xF0, 0, 0xF4, 2, 2, 4, 3, 0xFF))
        assertEquals(setOf(2 to 2, 2 to 3, 2 to 4, 3 to 4), coloredPoints(planes))
    }

    @Test
    fun `le linee a scalino F5 partono in orizzontale`() {
        val planes = renderPicture(bytes(0xF0, 0, 0xF5, 2, 2, 4, 3, 0xFF))
        assertEquals(setOf(2 to 2, 3 to 2, 4 to 2, 4 to 3), coloredPoints(planes))
    }

    @Test
    fun `le linee relative usano segno e spostamento in un byte`() {
        // 0x21: due a destra, uno in basso. 0xA9: due a sinistra, uno in alto.
        val planes = renderPicture(bytes(0xF0, 0, 0xF7, 5, 5, 0x21, 0xA9, 0xFF))
        assertEquals(setOf(5 to 5, 6 to 5, 7 to 6, 6 to 6), coloredPoints(planes))
    }

    @Test
    fun `con il piano dei colori spento si disegna solo la priorità`() {
        val planes = renderPicture(bytes(0xF2, 9, 0xF6, 0, 0, 0, 0, 0xFF))
        assertEquals(15, planes.colorAt(0, 0))
        assertEquals(9, planes.priorityAt(0, 0))
    }

    @Test
    fun `un byte sconosciuto si salta`() {
        val planes = renderPicture(bytes(0xFB, 0xF0, 2, 0xF6, 1, 1, 0xFF))
        assertEquals(2, planes.colorAt(1, 1))
    }

    @Test
    fun `i punti fuori dal piano si ignorano`() {
        val planes = renderPicture(bytes(0xF0, 0, 0xF6, 200, 200, 0xFF))
        assertEquals(emptySet(), coloredPoints(planes))
    }

    // Un quadrato chiuso di lato 5, da (10,10) a (14,14), disegnato in nero.
    private val box = intArrayOf(0xF0, 0, 0xF6, 10, 10, 14, 10, 14, 14, 10, 14, 10, 10)

    @Test
    fun `il riempimento colora l'interno e si ferma ai bordi`() {
        val planes = renderPicture(bytes(*box, 0xF0, 2, 0xF8, 12, 12, 0xFF))
        assertEquals(2, planes.colorAt(11, 11))
        assertEquals(2, planes.colorAt(13, 13))
        assertEquals(0, planes.colorAt(10, 12))
        assertEquals(15, planes.colorAt(9, 12))
    }

    @Test
    fun `il riempimento fuori dal quadrato colora tutto il resto`() {
        val planes = renderPicture(bytes(*box, 0xF0, 1, 0xF8, 0, 0, 0xFF))
        assertEquals(1, planes.colorAt(159, 167))
        assertEquals(15, planes.colorAt(12, 12))
    }

    @Test
    fun `il riempimento con i piani spenti non fa nulla`() {
        val planes = renderPicture(bytes(0xF0, 1, 0xF1, 0xF8, 0, 0, 0xFF))
        assertEquals(emptySet(), coloredPoints(planes))
    }

    @Test
    fun `il riempimento del solo piano delle priorità`() {
        val planes = renderPicture(bytes(0xF2, 7, 0xF8, 50, 50, 0xFF))
        assertEquals(7, planes.priorityAt(0, 0))
        assertEquals(15, planes.colorAt(0, 0))
    }

    @Test
    fun `il pennello quadrato di dimensione 1 copre due punti per tre righe`() {
        val planes = renderPicture(bytes(0xF0, 0, 0xF9, 0x11, 0xFA, 10, 10, 0xFF))
        val expected = setOf(9 to 9, 10 to 9, 9 to 10, 10 to 10, 9 to 11, 10 to 11)
        assertEquals(expected, coloredPoints(planes))
    }

    @Test
    fun `il pennello a cerchio di dimensione 1 copre solo la riga di mezzo`() {
        val planes = renderPicture(bytes(0xF0, 0, 0xF9, 0x01, 0xFA, 10, 10, 0xFF))
        assertEquals(setOf(9 to 10, 10 to 10), coloredPoints(planes))
    }

    @Test
    fun `lo spruzzo legge un numero prima di ogni punto e accende solo alcuni punti`() {
        // Dimensione 7 in (40,20): otto colonne da 36 e quindici righe da 13.
        val planes = renderPicture(bytes(0xF0, 0, 0xF9, 0x37, 0xFA, 40, 40, 20, 0xFF))
        val points = coloredPoints(planes)
        assertTrue(points.isNotEmpty() && points.size < 15 * 16)
        assertTrue(points.all { (x, y) -> x in 36..43 && y in 13..27 })
    }
}

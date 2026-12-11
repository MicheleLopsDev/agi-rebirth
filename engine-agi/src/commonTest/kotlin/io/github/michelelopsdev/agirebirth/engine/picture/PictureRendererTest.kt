package io.github.michelelopsdev.agirebirth.engine.picture

import kotlin.test.Test
import kotlin.test.assertEquals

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
        // Da (0,0) a (4,2): l'errore in y parte da 0 e quello in x da metà di 4.
        val planes = renderPicture(bytes(0xF0, 0, 0xF6, 0, 0, 4, 2, 0xFF))
        assertEquals(setOf(0 to 0, 1 to 0, 2 to 1, 3 to 1, 4 to 2), coloredPoints(planes))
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
}

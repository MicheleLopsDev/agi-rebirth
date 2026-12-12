package io.github.michelelopsdev.agirebirth.ui

import androidx.compose.ui.geometry.Offset
import io.github.michelelopsdev.agirebirth.engine.logic.AgiKey
import kotlin.test.Test
import kotlin.test.assertEquals

class DirectionPadTest {
    private fun at(x: Float, y: Float) = directionAt(Offset(x, y), size = 100f)

    @Test
    fun ogniPuntoDellaCroceHaLaSuaDirezione() {
        assertEquals(AgiKey.UP, at(50f, 5f))
        assertEquals(AgiKey.UP_RIGHT, at(85f, 15f))
        assertEquals(AgiKey.RIGHT, at(95f, 50f))
        assertEquals(AgiKey.DOWN_RIGHT, at(85f, 85f))
        assertEquals(AgiKey.DOWN, at(50f, 95f))
        assertEquals(AgiKey.DOWN_LEFT, at(15f, 85f))
        assertEquals(AgiKey.LEFT, at(5f, 50f))
        assertEquals(AgiKey.UP_LEFT, at(15f, 15f))
    }

    @Test
    fun alCentroNonCeDirezione() = assertEquals(null, at(52f, 47f))

    @Test
    fun ilPollicePuoUscireDallaCroce() = assertEquals(AgiKey.RIGHT, at(180f, 60f))
}

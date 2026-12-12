package io.github.michelelopsdev.agirebirth.ui

import kotlin.test.Test
import kotlin.test.assertEquals

class TouchSettingsTest {
    @Test
    fun leScelteTornanoUgualiDopoEssereStateScritte() {
        val settings = TouchSettings(transparency = 70, positions = mapOf(TouchControl.PAD to TouchPosition(0.2f, 0.5f)))
        assertEquals(settings, TouchSettings.fromMap(settings.toMap()))
    }

    @Test
    fun iValoriMancantiOSbagliatiPrendonoQuelliDiPartenza() {
        assertEquals(TouchSettings(), TouchSettings.fromMap(emptyMap()))
        assertEquals(TouchSettings(), TouchSettings.fromMap(mapOf("touchTransparency" to "tanta", "touch.croce" to "mezzo")))
    }

    @Test
    fun iControlliNonSpariscono() {
        assertEquals(80, TouchSettings().withTransparency(95).transparency)
        assertEquals(0, TouchSettings().withTransparency(-10).transparency)
        assertEquals(TouchPosition(1f, 0f), TouchPosition(0.9f, 0.1f).moved(0.5f, -0.5f))
    }

    // Il razr in orizzontale, 2992 x 1224 pixel: 120 dp sono 393 pixel.
    @Test
    fun ilGiocoSiIngrandisceQuantoPuoLasciandoPostoAiLati() {
        assertEquals(6, TouchLayout.scale(2992, 1224, 320, 200, side = 393))
        assertEquals(2, TouchLayout.scale(1280, 720, 320, 200, side = 200))
        assertEquals(1, TouchLayout.scale(100, 100, 320, 200, side = 400))
    }
}

package io.github.michelelopsdev.agirebirth.ui

import io.github.michelelopsdev.agirebirth.content.loadRoomKeys
import io.github.michelelopsdev.agirebirth.engine.logic.AgiKey
import io.github.michelelopsdev.agirebirth.engine.logic.Writing
import kotlin.test.Test
import kotlin.test.assertEquals

class RoomKeysTest {
    private val keys = loadRoomKeys("lsl1")

    @Test
    fun `al blackjack ci sono i tasti F, e y e n solo quando servono`() {
        assertEquals(setOf("F4", "F6", "F8"), buttonsFor(keys, room = 38, Writing.COMMAND).keys)
        assertEquals(setOf("y", "n"), buttonsFor(keys, room = 38, Writing.SINGLE_KEY).keys)
        assertEquals(emptyMap(), buttonsFor(keys, room = 38, Writing.NOTHING))
        assertEquals(emptyMap(), buttonsFor(keys, room = 11, Writing.COMMAND))
    }

    @Test
    fun `i nomi dei tasti`() {
        assertEquals(AgiKey.function(10), agiKeyNamed("F10"))
        assertEquals(AgiKey('a'.code), agiKeyNamed("a"))
        assertEquals(AgiKey(0, 45), agiKeyNamed("Alt-X"))
    }
}

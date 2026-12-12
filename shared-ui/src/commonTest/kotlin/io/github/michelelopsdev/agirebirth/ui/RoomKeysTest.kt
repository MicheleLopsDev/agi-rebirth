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
        assertEquals(listOf("F4", "F6", "F8"), keysFor(keys, room = 38, Writing.COMMAND))
        assertEquals(listOf("y", "n"), keysFor(keys, room = 38, Writing.SINGLE_KEY))
        assertEquals(emptyList(), keysFor(keys, room = 38, Writing.NOTHING))
        assertEquals(emptyList(), keysFor(keys, room = 11, Writing.COMMAND))
    }

    @Test
    fun `i nomi dei tasti`() {
        assertEquals(AgiKey.function(10), agiKeyNamed("F10"))
        assertEquals(AgiKey('a'.code), agiKeyNamed("a"))
    }
}

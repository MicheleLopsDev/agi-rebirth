package io.github.michelelopsdev.agirebirth.engine.sound

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class SoundResourceTest {
    private fun bytes(vararg values: Int) = ByteArray(values.size) { values[it].toByte() }

    // La prima voce ha due note, la quarta un rumore; la seconda e la terza sono vuote.
    private val data = bytes(
        8, 0, 18, 0, 18, 0, 20, 0,
        60, 0, 0x0F, 0x8E, 0x90, 1, 1, 0x3F, 0x8F, 0x9F,
        0xFF, 0xFF,
        30, 0, 0, 0xE6, 0xF2, 0xFF, 0xFF,
    )

    @Test
    fun `legge durata, divisore e volume di ogni nota`() {
        val sound = readSound(1, data)
        assertEquals(listOf(SoundNote(60, 254, 0), SoundNote(257, 1023, 15)), sound.voices[0])
        assertEquals(emptyList(), sound.voices[1])
        assertEquals(listOf(SoundNote(30, 6, 2)), sound.voices[3])
        assertEquals(317, sound.ticks)
    }

    @Test
    fun `un suono troncato dice cosa manca`() {
        assertFailsWith<SoundException> { readSound(1, bytes(8, 0)) }
        assertEquals("Nel suono 7 la voce 1 finisce a metà di una nota", assertFailsWith<SoundException> { readSound(7, data.copyOf(11)) }.message)
        assertEquals("Nel suono 7 la voce 1 non ha una fine", assertFailsWith<SoundException> { readSound(7, data.copyOf(18)) }.message)
    }
}

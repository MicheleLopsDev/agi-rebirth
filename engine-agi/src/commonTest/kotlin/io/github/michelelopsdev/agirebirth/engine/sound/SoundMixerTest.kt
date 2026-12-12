package io.github.michelelopsdev.agirebirth.engine.sound

import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SoundMixerTest {
    private fun samples(vararg voices: List<SoundNote>): ShortArray {
        val mixer = SoundMixer(SoundResource(1, voices.toList() + List(VOICE_COUNT - voices.size) { emptyList() }))
        return ShortArray(mixer.sampleCount).also { assertEquals(it.size, mixer.read(it)) }
    }

    // Quante volte l'onda passa da sotto a sopra.
    private fun waves(samples: ShortArray) = samples.toList().zipWithNext().count { (before, after) -> before <= 0 && after > 0 }

    @Test
    fun `una nota dura il giusto e ha la sua altezza`() {
        // 111860 / 254 fa 440 Hz, il la.
        val second = samples(listOf(SoundNote(60, 254, 0)))
        assertEquals(SoundMixer.SAMPLE_RATE, second.size)
        assertTrue(waves(second) in 439..441, "${waves(second)} onde")
    }

    @Test
    fun `il volume 15 è silenzio e gli altri scendono`() {
        fun loudest(attenuation: Int) = samples(listOf(SoundNote(6, 254, attenuation))).maxOf { abs(it.toInt()) }
        assertEquals(0, loudest(15))
        assertTrue(loudest(0) > loudest(4))
        assertTrue(loudest(4) > loudest(12))
        assertTrue(loudest(14) > 0)
    }

    @Test
    fun `le note si seguono e la voce più lunga decide la fine`() {
        val result = samples(listOf(SoundNote(2, 254, 15), SoundNote(1, 254, 0)), listOf(SoundNote(5, 254, 15)))
        val tick = SoundMixer.SAMPLE_RATE / SoundMixer.TICKS_PER_SECOND
        assertEquals(5 * tick, result.size)
        assertTrue(result.take(2 * tick).all { it.toInt() == 0 })
        assertTrue(result.slice(2 * tick until 3 * tick).any { it.toInt() != 0 })
        assertTrue(result.drop(3 * tick).all { it.toInt() == 0 })
    }

    @Test
    fun `quattro voci al massimo non escono dai 16 bit`() {
        val tone = listOf(SoundNote(60, 254, 0))
        val one = samples(tone).maxOf { it.toInt() }
        val all = samples(tone, tone, tone, listOf(SoundNote(60, 4, 0))).maxOf { it.toInt() }
        assertEquals(4 * one, all)
    }

    @Test
    fun `il rumore è sempre uguale e cambia con il tipo`() {
        fun noise(type: Int) = samples(emptyList(), emptyList(), emptyList(), listOf(SoundNote(10, type, 0)))
        assertContentEquals(noise(4), noise(4))
        assertTrue(waves(noise(4)) > waves(noise(5)))
        assertTrue(waves(noise(5)) > waves(noise(6)))
    }

    @Test
    fun `a pezzi o tutto insieme i campioni sono gli stessi`() {
        val notes = listOf(SoundNote(3, 300, 2), SoundNote(2, 200, 4))
        val mixer = SoundMixer(SoundResource(1, listOf(notes, emptyList(), emptyList(), emptyList())))
        val pieces = mutableListOf<Short>()
        val buffer = ShortArray(1000)
        while (true) {
            val count = mixer.read(buffer)
            if (count == 0) break
            pieces.addAll(buffer.take(count))
        }
        assertContentEquals(samples(notes), pieces.toShortArray())
    }
}

package io.github.michelelopsdev.agirebirth.extractor

import io.github.michelelopsdev.agirebirth.content.readGameFolder
import io.github.michelelopsdev.agirebirth.engine.resources.AgiResources
import io.github.michelelopsdev.agirebirth.engine.resources.ResourceType
import io.github.michelelopsdev.agirebirth.engine.sound.SoundMixer
import io.github.michelelopsdev.agirebirth.engine.sound.readSound
import java.io.File
import javax.sound.sampled.AudioSystem
import kotlin.test.Test
import kotlin.test.assertEquals

// Senza agi.game.dir in local.properties il test non controlla nulla.
class LarrySoundsTest {
    @Test
    fun `i 28 suoni si leggono e il tema dura 58 secondi`() {
        val path = System.getProperty("agi.game.dir") ?: return println("LarrySoundsTest saltato: manca agi.game.dir")
        val resources = AgiResources(readGameFolder(File(path)))
        val sounds = resources.numbers(ResourceType.SOUND).associateWith { readSound(it, resources.sound(it)) }
        assertEquals(28, sounds.size)
        assertEquals(58, sounds.getValue(21).ticks / SoundMixer.TICKS_PER_SECOND)

        val file = File.createTempFile("suono", ".wav")
        try {
            saveWav(sounds.getValue(12), file)
            val saved = AudioSystem.getAudioFileFormat(file)
            assertEquals(SoundMixer(sounds.getValue(12)).sampleCount, saved.frameLength)
            assertEquals(44_100f, saved.format.sampleRate)
        } finally {
            file.delete()
        }
    }
}

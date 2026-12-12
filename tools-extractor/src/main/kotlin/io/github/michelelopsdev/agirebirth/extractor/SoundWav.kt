package io.github.michelelopsdev.agirebirth.extractor

import io.github.michelelopsdev.agirebirth.engine.sound.SoundMixer
import io.github.michelelopsdev.agirebirth.engine.sound.SoundResource
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import javax.sound.sampled.AudioFileFormat
import javax.sound.sampled.AudioFormat
import javax.sound.sampled.AudioInputStream
import javax.sound.sampled.AudioSystem

// Salva un suono in un file WAV, a 16 bit e un canale solo.
fun saveWav(sound: SoundResource, output: File) {
    val mixer = SoundMixer(sound)
    val samples = ShortArray(mixer.sampleCount)
    mixer.read(samples)
    val bytes = ByteBuffer.allocate(samples.size * 2).order(ByteOrder.LITTLE_ENDIAN)
    samples.forEach { bytes.putShort(it) }
    val format = AudioFormat(SoundMixer.SAMPLE_RATE.toFloat(), 16, 1, true, false)
    AudioInputStream(bytes.array().inputStream(), format, samples.size.toLong()).use {
        AudioSystem.write(it, AudioFileFormat.Type.WAVE, output)
    }
}

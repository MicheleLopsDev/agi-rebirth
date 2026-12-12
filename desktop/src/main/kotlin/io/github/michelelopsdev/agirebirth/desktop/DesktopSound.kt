package io.github.michelelopsdev.agirebirth.desktop

import io.github.michelelopsdev.agirebirth.engine.sound.SoundMixer
import io.github.michelelopsdev.agirebirth.engine.sound.SoundOutput
import io.github.michelelopsdev.agirebirth.engine.sound.SoundResource
import java.nio.ByteBuffer
import java.nio.ByteOrder
import javax.sound.sampled.AudioFormat
import javax.sound.sampled.AudioSystem
import javax.sound.sampled.LineUnavailableException
import javax.sound.sampled.SourceDataLine
import kotlin.concurrent.thread

// Le casse del PC. Ogni suono ha il suo thread, così il gioco non aspetta mai l'audio.
class DesktopSound : SoundOutput {
    private var current: Playback? = null

    override fun play(sound: SoundResource) {
        stop()
        val playback = Playback(sound)
        current = playback
        thread(isDaemon = true, name = "suono ${sound.number}") { playback.run() }
    }

    override fun stop() {
        current?.stopped = true
        current = null
    }

    override fun pause() {
        current?.paused = true
    }

    override fun resume() {
        current?.paused = false
    }

    private class Playback(sound: SoundResource) {
        private val mixer = SoundMixer(sound)

        @Volatile
        var stopped = false

        @Volatile
        var paused = false

        fun run() {
            try {
                AudioSystem.getSourceDataLine(FORMAT).use { line ->
                    line.open(FORMAT, LINE_BYTES)
                    line.start()
                    val samples = ShortArray(CHUNK_SAMPLES)
                    val bytes = ByteBuffer.allocate(CHUNK_SAMPLES * 2).order(ByteOrder.LITTLE_ENDIAN)
                    while (!stopped) {
                        if (paused) waitWhilePaused(line)
                        val count = mixer.read(samples)
                        if (count == 0) break
                        bytes.clear()
                        for (index in 0 until count) bytes.putShort(samples[index])
                        line.write(bytes.array(), 0, count * 2)
                    }
                    // Fermato: si butta quello che le casse non hanno ancora suonato. Finito: si aspetta che lo suonino.
                    if (stopped) line.flush() else line.drain()
                }
            } catch (_: LineUnavailableException) {
                // Casse occupate: il gioco continua muto.
            } catch (_: IllegalArgumentException) {
                // Un PC senza scheda audio.
            }
        }

        private fun waitWhilePaused(line: SourceDataLine) {
            line.stop()
            while (paused && !stopped) Thread.sleep(PAUSE_CHECK_MILLISECONDS)
            line.start()
        }
    }

    private companion object {
        val FORMAT = AudioFormat(SoundMixer.SAMPLE_RATE.toFloat(), 16, 1, true, false)

        // Un decimo di secondo pronto nelle casse, riempito a pezzi di un sessantesimo.
        const val CHUNK_SAMPLES = SoundMixer.SAMPLE_RATE / 60
        const val LINE_BYTES = SoundMixer.SAMPLE_RATE / 10 * 2
        const val PAUSE_CHECK_MILLISECONDS = 20L
    }
}

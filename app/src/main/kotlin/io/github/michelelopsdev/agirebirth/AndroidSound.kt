package io.github.michelelopsdev.agirebirth

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import io.github.michelelopsdev.agirebirth.engine.sound.SoundMixer
import io.github.michelelopsdev.agirebirth.engine.sound.SoundOutput
import io.github.michelelopsdev.agirebirth.engine.sound.SoundResource
import kotlin.concurrent.thread

// Le casse del telefono, fatte come quelle del PC (DesktopSound): ogni suono ha il suo thread.
class AndroidSound : SoundOutput {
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
            val track = try {
                newTrack()
            } catch (_: UnsupportedOperationException) {
                // Un telefono che non sa suonare così: il gioco continua muto.
                return
            }
            try {
                playAll(track)
            } catch (_: IllegalStateException) {
                // Le casse non sono pronte: anche qui il gioco continua muto.
            } finally {
                track.release()
            }
        }

        private fun playAll(track: AudioTrack) {
            track.play()
            val samples = ShortArray(CHUNK_SAMPLES)
            var written = 0
            while (!stopped) {
                if (paused) waitWhilePaused(track)
                val count = mixer.read(samples)
                if (count == 0) break
                // write aspetta che nelle casse ci sia posto.
                if (track.write(samples, 0, count) < 0) return
                written += count
            }
            if (stopped) {
                // Si butta quello che le casse non hanno ancora suonato.
                track.pause()
                track.flush()
            } else {
                track.stop()
                waitForLastSamples(track, written)
            }
        }

        private fun waitWhilePaused(track: AudioTrack) {
            track.pause()
            while (paused && !stopped) Thread.sleep(CHECK_MILLISECONDS)
            track.play()
        }

        // Con release la fine del suono si perderebbe. Il limite serve se il telefono smette di contare.
        private fun waitForLastSamples(track: AudioTrack, written: Int) {
            repeat(LONGEST_WAIT_CHECKS) {
                if (stopped || track.playbackHeadPosition >= written) return
                Thread.sleep(CHECK_MILLISECONDS)
            }
        }

        private fun newTrack(): AudioTrack {
            val smallest = AudioTrack.getMinBufferSize(
                SoundMixer.SAMPLE_RATE, AudioFormat.CHANNEL_OUT_MONO, AudioFormat.ENCODING_PCM_16BIT,
            )
            return AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build(),
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setSampleRate(SoundMixer.SAMPLE_RATE)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .build(),
                )
                .setBufferSizeInBytes(maxOf(smallest, TENTH_OF_SECOND_BYTES))
                .build()
        }
    }

    private companion object {
        // Un decimo di secondo pronto nelle casse, riempito a pezzi di un sessantesimo.
        const val CHUNK_SAMPLES = SoundMixer.SAMPLE_RATE / 60
        const val TENTH_OF_SECOND_BYTES = SoundMixer.SAMPLE_RATE / 10 * 2
        const val CHECK_MILLISECONDS = 20L
        const val LONGEST_WAIT_CHECKS = 50
    }
}

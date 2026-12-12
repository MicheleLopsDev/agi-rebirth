package io.github.michelelopsdev.agirebirth.engine.sound

import kotlin.math.pow

// Trasforma un suono in campioni, un pezzo alla volta: chi lo suona chiede i prossimi quando gli servono.
class SoundMixer(private val sound: SoundResource) {
    private val tones = List(NOISE_VOICE) { ToneGenerator(SAMPLE_RATE * STEPS_PER_SAMPLE) }
    private val noise = NoiseGenerator(SAMPLE_RATE * STEPS_PER_SAMPLE)
    private val players = sound.voices.map { VoicePlayer(it) }
    private val loudness = IntArray(VOICE_COUNT)
    private var position = 0

    val sampleCount: Int get() = sound.ticks * SAMPLES_PER_TICK

    // Riempie il buffer e dice quanti campioni ha scritto; 0 quando il suono è finito.
    fun read(buffer: ShortArray): Int {
        for (index in buffer.indices) {
            if (position == sampleCount) return index
            if (position % SAMPLES_PER_TICK == 0) startTick()
            buffer[index] = nextSample()
            position++
        }
        return buffer.size
    }

    private fun startTick() {
        for ((voice, player) in players.withIndex()) {
            val note = player.nextTick()
            loudness[voice] = if (note == null) 0 else LOUDNESS[note.attenuation]
            if (note == null) continue
            if (voice == NOISE_VOICE) noise.change(note.pitch, tones.last().divisor) else tones[voice].divisor = note.pitch
        }
    }

    // Un'onda quadra scatta quasi sempre in mezzo a un campione: la media di più passi toglie i fischi
    // che si sentirebbero nelle note alte.
    private fun nextSample(): Short {
        var sum = 0
        repeat(STEPS_PER_SAMPLE) {
            for ((voice, tone) in tones.withIndex()) sum += step(tone, loudness[voice])
            sum += step(noise, loudness[NOISE_VOICE])
        }
        return (sum / STEPS_PER_SAMPLE).toShort()
    }

    private fun step(wave: WaveGenerator, loudness: Int): Int = when {
        loudness == 0 || wave.divisor == 0 -> 0
        wave.next() -> loudness
        else -> -loudness
    }

    // Scorre le note di una voce, un sessantesimo di secondo alla volta.
    private class VoicePlayer(private val notes: List<SoundNote>) {
        private var index = -1
        private var ticksLeft = 0

        // La nota di questo momento; null se la voce è finita.
        fun nextTick(): SoundNote? {
            while (ticksLeft == 0) {
                index++
                ticksLeft = notes.getOrNull(index)?.ticks ?: return null
            }
            ticksLeft--
            return notes[index]
        }
    }

    companion object {
        const val SAMPLE_RATE = 44_100
        const val TICKS_PER_SECOND = 60
        private const val SAMPLES_PER_TICK = SAMPLE_RATE / TICKS_PER_SECOND
        private const val STEPS_PER_SAMPLE = 4

        // Quattro voci al massimo non devono uscire dai 16 bit.
        private const val LOUDEST = Short.MAX_VALUE / VOICE_COUNT

        // Ogni grado toglie 2 decibel. Come nell'originale, quelli sotto l'8 si abbassano di altri due.
        private val LOUDNESS = IntArray(SILENCE + 1) { attenuation ->
            val degrees = if (attenuation < 8) attenuation + 2 else attenuation
            if (attenuation == SILENCE) 0 else (LOUDEST * 10.0.pow(-degrees / 10.0)).toInt()
        }
    }
}

package io.github.michelelopsdev.agirebirth.engine.sound

import io.github.michelelopsdev.agirebirth.engine.text.readWord
import io.github.michelelopsdev.agirebirth.engine.toUnsigned

class SoundException(message: String) : Exception(message)

// Una nota. ticks è la durata in sessantesimi di secondo; attenuation va da 0, il volume massimo,
// a 15, il silenzio. Per le tre voci di note pitch è il divisore che dà l'altezza, per il rumore è il tipo.
data class SoundNote(val ticks: Int, val pitch: Int, val attenuation: Int)

// Un suono ha quattro voci: tre di note e, ultima, quella del rumore.
class SoundResource(val number: Int, val voices: List<List<SoundNote>>) {
    val ticks: Int = voices.maxOf { notes -> notes.sumOf { it.ticks } }
}

// All'inizio ci sono le posizioni delle quattro voci, due byte l'una. Ogni nota è di 5 byte e la voce
// finisce con una durata FFFF.
fun readSound(number: Int, data: ByteArray): SoundResource {
    if (data.size < VOICE_COUNT * 2) throw SoundException("Il suono $number finisce prima delle posizioni delle voci")
    return SoundResource(number, List(VOICE_COUNT) { voice -> readVoice(number, data, voice) })
}

private fun readVoice(number: Int, data: ByteArray, voice: Int): List<SoundNote> {
    val notes = mutableListOf<SoundNote>()
    var position = data.readWord(voice * 2)
    while (true) {
        if (position + 2 > data.size) throw SoundException("Nel suono $number la voce ${voice + 1} non ha una fine")
        val ticks = data.readWord(position)
        if (ticks == END_OF_VOICE) return notes
        if (position + NOTE_SIZE > data.size) throw SoundException("Nel suono $number la voce ${voice + 1} finisce a metà di una nota")
        val high = data[position + 2].toUnsigned()
        val low = data[position + 3].toUnsigned()
        notes.add(
            SoundNote(
                ticks,
                // 6 bit alti e 4 bassi per le note; per il rumore contano solo i 3 più bassi.
                pitch = if (voice == NOISE_VOICE) low and 0x07 else (high and 0x3F shl 4) or (low and 0x0F),
                attenuation = data[position + 4].toUnsigned() and 0x0F,
            ),
        )
        position += NOTE_SIZE
    }
}

const val VOICE_COUNT = 4
const val NOISE_VOICE = 3
const val SILENCE = 15
private const val NOTE_SIZE = 5
private const val END_OF_VOICE = 0xFFFF

package io.github.michelelopsdev.agirebirth.engine.text

import io.github.michelelopsdev.agirebirth.engine.toUnsigned

// Una parola che il parser capisce. Le parole con lo stesso gruppo sono sinonimi per il gioco.
data class VocabularyWord(val text: String, val group: Int)

// Il vocabolario di words.tok. All'inizio ci sono 26 posizioni di 2 byte (big endian), una per lettera;
// poi le parole in ordine alfabetico. Ogni parola dice quante lettere riusa dall'inizio della precedente,
// poi aggiunge le sue: ogni lettera è in XOR con 7F e l'ultima ha il bit alto acceso. Dopo la parola,
// il gruppo su 2 byte (big endian).
class Vocabulary(val words: List<VocabularyWord>) {
    private val groupByWord = words.associate { it.text to it.group }

    // Quante parole ha la voce più lunga, come "son of a".
    val longestEntry: Int = words.maxOfOrNull { word -> word.text.count { it == ' ' } + 1 } ?: 0

    fun groupOf(word: String): Int? = groupByWord[word.lowercase()]

    fun wordsOf(group: Int): List<String> = words.filter { it.group == group }.map { it.text }

    fun groups(): List<Int> = words.map { it.group }.distinct().sorted()

    companion object {
        // Gruppi speciali del parser: 0 sono le parole ignorate (come "the"), 1 vale per qualunque parola,
        // 9999 vuol dire "il resto della riga".
        const val IGNORED_GROUP = 0
        const val ANY_WORD_GROUP = 1
        const val REST_OF_LINE_GROUP = 9999
    }
}

fun readVocabulary(bytes: ByteArray): Vocabulary {
    val letterOffsets = (0 until 26).map { letter -> readBigEndianWord(bytes, letter * 2) }.filter { it != 0 }
    var position = letterOffsets.minOrNull() ?: return Vocabulary(emptyList())

    val words = mutableListOf<VocabularyWord>()
    var previous = ""
    while (position < bytes.size) {
        val kept = bytes[position].toUnsigned()
        position++
        val word = StringBuilder(previous.take(kept))
        var finished = false
        while (position < bytes.size && !finished) {
            val letter = bytes[position].toUnsigned()
            position++
            word.append(((letter and 0x7F) xor 0x7F).toChar())
            finished = letter and 0x80 != 0
        }
        // Il file finisce con un byte in più dopo l'ultima parola: una parola senza gruppo non c'è.
        if (!finished || position + 2 > bytes.size) break
        val group = readBigEndianWord(bytes, position)
        position += 2
        words.add(VocabularyWord(word.toString(), group))
        previous = word.toString()
    }
    return Vocabulary(words)
}

// words.tok è l'unico file AGI con i numeri a 2 byte col byte alto per primo (big endian).
private fun readBigEndianWord(bytes: ByteArray, position: Int): Int =
    (bytes[position].toUnsigned() shl 8) or bytes[position + 1].toUnsigned()

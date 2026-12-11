package io.github.michelelopsdev.agirebirth.engine.text

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class VocabularyTest {
    // Codifica una parola come in words.tok: lettere in XOR con 7F, l'ultima con il bit alto acceso.
    private fun encode(kept: Int, letters: String, group: Int): ByteArray {
        val bytes = mutableListOf(kept.toByte())
        letters.forEachIndexed { index, letter ->
            val code = letter.code xor 0x7F
            bytes.add((if (index == letters.lastIndex) code or 0x80 else code).toByte())
        }
        bytes.add((group shr 8).toByte())
        bytes.add(group.toByte())
        return bytes.toByteArray()
    }

    private fun testVocabulary(): Vocabulary {
        val header = ByteArray(52)
        header[1] = 52 // la lettera "a" inizia subito dopo le 26 posizioni
        val words = encode(0, "look", 20) + encode(3, "p", 21) + encode(2, "ok", 20) + encode(0, "the", 0)
        return readVocabulary(header + words + byteArrayOf(0))
    }

    @Test
    fun `ricostruisce le parole che riusano l'inizio della precedente`() {
        assertEquals(listOf("look", "loop", "look", "the"), testVocabulary().words.map { it.text })
    }

    @Test
    fun `trova il gruppo di una parola senza badare alle maiuscole`() {
        assertEquals(21, testVocabulary().groupOf("LOOP"))
        assertNull(testVocabulary().groupOf("jump"))
    }

    @Test
    fun `elenca le parole di un gruppo e i gruppi`() {
        assertEquals(listOf("look", "look"), testVocabulary().wordsOf(20))
        assertEquals(listOf(0, 20, 21), testVocabulary().groups())
    }
}

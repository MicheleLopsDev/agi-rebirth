package io.github.michelelopsdev.agirebirth.engine.text

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ParserTest {
    private val vocabulary = Vocabulary(
        listOf("the" to 0, "look" to 2, "look in" to 3, "door" to 20, "dont" to 30, "son of a" to 40)
            .map { (text, group) -> VocabularyWord(text, group) },
    )

    private fun groups(sentence: String) = parseSentence(sentence, vocabulary).words.map { it.group }

    @Test
    fun `gli articoli e la punteggiatura non contano`() {
        assertEquals(listOf(2, 20), groups("Look, at... the door!".replace("at", "a")))
        assertEquals(listOf(30, 20), groups("  don't   door "))
    }

    @Test
    fun `vince la voce con più parole`() {
        assertEquals(listOf(3, 20), groups("look in the door"))
        assertEquals(listOf(2, 20), groups("look door"))
        assertEquals(listOf(40), groups("son of a"))
    }

    @Test
    fun `alla prima parola sconosciuta ci si ferma`() {
        val parsed = parseSentence("look the Window door", vocabulary)
        assertEquals(listOf("look", "Window"), parsed.words.map { it.text })
        assertEquals(2, parsed.unknownWord)
        assertNull(parseSentence("look", vocabulary).unknownWord)
    }

    @Test
    fun `una frase vuota non ha parole`() {
        assertEquals(emptyList(), groups(" , the "))
    }
}

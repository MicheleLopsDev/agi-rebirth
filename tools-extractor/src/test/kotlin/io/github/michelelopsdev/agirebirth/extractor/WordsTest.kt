package io.github.michelelopsdev.agirebirth.extractor

import io.github.michelelopsdev.agirebirth.engine.text.Vocabulary
import io.github.michelelopsdev.agirebirth.engine.text.VocabularyWord
import kotlin.test.Test
import kotlin.test.assertEquals

class WordsTest {
    @Test
    fun `una riga per gruppo con le note sui gruppi speciali`() {
        val vocabulary = Vocabulary(
            listOf(
                VocabularyWord("look", 20),
                VocabularyWord("the", 0),
                VocabularyWord("examine", 20),
                VocabularyWord("anyword", 1),
            ),
        )
        assertEquals(
            "0: the  (parole ignorate dal parser)\n1: anyword  (vale per qualunque parola)\n20: look, examine",
            formatVocabulary(vocabulary),
        )
    }
}

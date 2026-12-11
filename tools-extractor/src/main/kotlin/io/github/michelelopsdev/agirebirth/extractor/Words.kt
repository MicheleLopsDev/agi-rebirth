package io.github.michelelopsdev.agirebirth.extractor

import io.github.michelelopsdev.agirebirth.engine.text.Vocabulary

// Il vocabolario per gruppi, una riga per gruppo: serve per scrivere input_<lingua>.json,
// dove ogni parola italiana diventa una parola qualunque del gruppo giusto.
fun formatVocabulary(vocabulary: Vocabulary): String = vocabulary.groups().joinToString("\n") { group ->
    val note = when (group) {
        Vocabulary.IGNORED_GROUP -> "  (parole ignorate dal parser)"
        Vocabulary.ANY_WORD_GROUP -> "  (vale per qualunque parola)"
        Vocabulary.REST_OF_LINE_GROUP -> "  (il resto della riga)"
        else -> ""
    }
    "$group: ${vocabulary.wordsOf(group).joinToString(", ")}$note"
}

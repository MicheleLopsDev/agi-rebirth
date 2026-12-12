package io.github.michelelopsdev.agirebirth.engine.text

// Una parola della frase: com'è stata scritta e il suo gruppo di sinonimi. Una voce del vocabolario
// può avere più parole, come "look in".
data class PlayerWord(val text: String, val group: Int)

// unknownWord è il posto, contando da 1, della parola che il gioco non conosce; null se le conosce tutte.
class ParsedSentence(val words: List<PlayerWord>, val unknownWord: Int? = null)

// Dalla frase del giocatore alle parole del vocabolario. Quelle che non contano (the, a, please…)
// si scartano; alla prima parola sconosciuta ci si ferma, come nell'originale.
fun parseSentence(sentence: String, vocabulary: Vocabulary): ParsedSentence {
    val written = splitWords(sentence)
    val words = mutableListOf<PlayerWord>()
    var position = 0
    while (position < written.size) {
        val found = longestEntry(written.drop(position), vocabulary)
        if (found == null) {
            val word = written[position]
            if (word.lowercase() !in ALWAYS_IGNORED) {
                words.add(PlayerWord(word, UNKNOWN_GROUP))
                return ParsedSentence(words, unknownWord = words.size)
            }
            position++
            continue
        }
        val (length, group) = found
        if (group != Vocabulary.IGNORED_GROUP) {
            words.add(PlayerWord(written.subList(position, position + length).joinToString(" "), group))
        }
        position += length
    }
    return ParsedSentence(words)
}

// Tra "look" e "look in" vince la voce più lunga. Restituisce quante parole prende e il suo gruppo.
private fun longestEntry(words: List<String>, vocabulary: Vocabulary): Pair<Int, Int>? {
    for (length in minOf(words.size, vocabulary.longestEntry) downTo 1) {
        val group = vocabulary.groupOf(words.take(length).joinToString(" "))
        if (group != null) return length to group
    }
    return null
}

// La punteggiatura separa le parole; apostrofi e trattini spariscono: "don't" diventa "dont".
private fun splitWords(sentence: String): List<String> =
    sentence.filterNot { it in DROPPED }.split(*SEPARATORS).filter { it.isNotEmpty() }

private const val DROPPED = "'`-\\\""
private val SEPARATORS = " ,.?!();:[]{}".toCharArray()
private val ALWAYS_IGNORED = setOf("a", "i")
private const val UNKNOWN_GROUP = 0

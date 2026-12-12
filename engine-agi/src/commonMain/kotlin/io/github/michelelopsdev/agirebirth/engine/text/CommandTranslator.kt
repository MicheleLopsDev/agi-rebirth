package io.github.michelelopsdev.agirebirth.engine.text

// Il comando nelle parole del gioco. written ricorda come il giocatore ha scritto ogni pezzo,
// perché certi messaggi ripetono le sue parole.
class TranslatedCommand(val english: String, val written: Map<String, String>)

// Traduce il comando del giocatore in inglese prima che arrivi al parser: "apri la porta" diventa
// "open door". Le parole sconosciute passano così come sono, quindi l'inglese funziona sempre.
class CommandTranslator(
    // Parole da togliere, come gli articoli.
    private val ignored: Set<String> = emptySet(),
    // Forme diverse della stessa parola: "aprire" e "apro" valgono "apri", "dalla" vale "da".
    private val forms: Map<String, String> = emptyMap(),
    // Parole che in fondo al comando hanno un altro senso: "sali su" e "su" da sola.
    atEnd: Map<String, String> = emptyMap(),
    // Una o più parole, come "anello di diamanti". Vince la chiave più lunga.
    words: Map<String, String> = emptyMap(),
) {
    // Le chiavi si cercano come i comandi: senza articoli e nella forma base.
    private val atEnd = atEnd.mapKeys { (key, _) -> baseForm(key) }
    private val words = words.mapKeys { (key, _) -> key.split(" ").map(::baseForm).filter { it !in ignored }.joinToString(" ") }
    private val longestKey = this.words.keys.maxOfOrNull { it.split(" ").size } ?: 1

    // Tutto l'inglese che può uscire da qui, per controllare che il gioco lo conosca.
    val englishWords: Set<String> get() = (words.values + atEnd.values).toSet()

    // Una parola come l'ha scritta il giocatore e come la si cerca.
    private class Word(val written: String, val key: String)

    fun toEnglish(sentence: String): TranslatedCommand {
        val all = splitWords(sentence).map { Word(it, baseForm(it)) }
        val input = all.filterIndexed { index, word -> word.key !in ignored || (index == all.lastIndex && word.key in atEnd) }
        val english = mutableListOf<String>()
        val written = mutableMapOf<String, String>()
        var position = 0
        while (position < input.size) {
            val (length, translated) = translateAt(input, position)
            english.add(translated)
            written[translated] = input.subList(position, position + length).joinToString(" ") { it.written }
            position += length
        }
        return TranslatedCommand(english.joinToString(" "), written)
    }

    // Quante parole prende la voce trovata e la sua traduzione.
    private fun translateAt(input: List<Word>, position: Int): Pair<Int, String> {
        for (length in minOf(longestKey, input.size - position) downTo 1) {
            val key = input.subList(position, position + length).joinToString(" ") { it.key }
            if (position + length == input.size) atEnd[key]?.let { return length to it }
            words[key]?.let { return length to it }
        }
        return 1 to input[position].written
    }

    private fun baseForm(word: String): String {
        val plain = word.lowercase().map { ACCENTS[it] ?: it }.joinToString("")
        return forms[plain] ?: plain
    }

    // L'apostrofo separa: "l'anello" sono due parole. Nell'inglese invece sta dentro: "don't", "i'm".
    private fun splitWords(sentence: String): List<String> =
        sentence.split(*SEPARATORS).flatMap { word ->
            val start = word.substringBefore("'").lowercase()
            if ("'" in word && word.lowercase() !in words && (start in ignored || start in forms)) word.split("'") else listOf(word)
        }.filter { it.isNotEmpty() }

    private companion object {
        val SEPARATORS = " ,.?!;:".toCharArray()
        val ACCENTS = mapOf('à' to 'a', 'è' to 'e', 'é' to 'e', 'ì' to 'i', 'ò' to 'o', 'ù' to 'u')
    }
}

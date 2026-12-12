package io.github.michelelopsdev.agirebirth.engine.text

// Manda a capo un testo tra una parola e l'altra. Gli a capo già scritti e gli spazi in più restano,
// perché il gioco li usa per centrare i testi e fare le tabelle.
fun wrapText(text: String, width: Int): List<String> =
    if (text.isEmpty()) emptyList() else text.split("\n").flatMap { wrapLine(it, width) }

private fun wrapLine(text: String, width: Int): List<String> {
    val lines = mutableListOf<String>()
    var line = ""
    for (word in wordsWithSpace(text)) {
        var rest = word
        // Come nell'originale, una riga con più parole non arriva mai a riempire l'ultima colonna.
        if (line.isNotEmpty() && line.length + rest.length >= width) {
            lines.add(line)
            line = ""
            rest = rest.removePrefix(" ")
        }
        while (rest.length > width) {
            lines.add(rest.take(width))
            rest = rest.drop(width)
        }
        line += rest
    }
    lines.add(line)
    return lines
}

// "Ciao  Larry" diventa "Ciao", " ", " Larry": ogni parola porta con sé lo spazio che ha davanti.
private fun wordsWithSpace(text: String): List<String> {
    val words = mutableListOf<String>()
    var start = 0
    for (index in 1..text.length) {
        if (index == text.length || text[index] == ' ') {
            words.add(text.substring(start, index))
            start = index
        }
    }
    return if (text.isEmpty()) emptyList() else words
}

package io.github.michelelopsdev.agirebirth.engine.text

// Quello che serve per completare un messaggio. I numeri sono quelli scritti nel testo.
interface MessageValues {
    fun variable(number: Int): Int
    fun string(number: Int): String
    fun message(number: Int): String?
    fun globalMessage(number: Int): String?
    fun playerWord(number: Int): String?
    fun objectName(number: Int): String?
}

// Sostituisce i codici: %v12 una variabile (%v12|2 con almeno due cifre), %m5 un messaggio della stessa
// logica, %g5 uno della logica 0, %s1 una stringa, %w2 una parola del giocatore, %01 il nome di un oggetto.
// Una barra rovesciata scrive il carattere che segue così com'è.
fun completeMessage(text: String, values: MessageValues, depth: Int = 0): String {
    val result = StringBuilder()
    var position = 0

    fun nextNumber(): Int? {
        val digits = text.substring(position).takeWhile { it in '0'..'9' }
        position += digits.length
        return digits.toIntOrNull()
    }

    while (position < text.length) {
        val letter = text[position++]
        if (letter != '%' && letter != '\\') {
            result.append(letter)
            continue
        }
        if (position == text.length) break
        val code = text[position++]
        if (letter == '\\') {
            result.append(code)
            continue
        }
        val number = nextNumber() ?: continue
        val value = when (code) {
            'v' -> {
                var digits = 1
                if (text.getOrNull(position) == '|') {
                    position++
                    digits = nextNumber() ?: 1
                }
                values.variable(number).toString().padStart(digits, '0')
            }
            'm' -> values.message(number)?.let { completeNested(it, values, depth) }
            's' -> completeNested(values.string(number), values, depth)
            'g' -> values.globalMessage(number)
            'w' -> values.playerWord(number)
            '0' -> values.objectName(number)
            else -> null
        }
        result.append(value.orEmpty())
    }
    return result.toString()
}

// Due messaggi che si richiamano a vicenda non devono bloccare il gioco.
private fun completeNested(text: String, values: MessageValues, depth: Int): String =
    if (depth >= MAX_DEPTH) "" else completeMessage(text, values, depth + 1)

private const val MAX_DEPTH = 10

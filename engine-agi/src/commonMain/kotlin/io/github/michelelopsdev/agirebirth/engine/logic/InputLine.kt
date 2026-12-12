package io.github.michelelopsdev.agirebirth.engine.logic

// Un testo che si sta scrivendo: la riga dei comandi o la risposta a una domanda.
class InputLine {
    var text = ""
        private set

    // Una lettera in più o, con Backspace, una in meno. Gli altri tasti non fanno nulla.
    fun type(key: AgiKey, maxLength: Int, digitsOnly: Boolean = false) {
        val letter = key.character.toChar()
        when {
            key == AgiKey.BACKSPACE -> text = text.dropLast(1)
            letter !in FIRST_LETTER..LAST_LETTER || letter in NOT_LETTERS -> return
            digitsOnly && letter !in '0'..'9' -> return
            text.length < maxLength -> text += letter
        }
    }

    fun replace(newText: String) {
        text = newText
    }

    // Svuota la riga e dice cosa c'era scritto.
    fun take(): String = text.also { text = "" }

    private companion object {
        const val FIRST_LETTER = ' '
        const val LAST_LETTER = '\u00FF'

        // Canc e i codici di controllo tra l'ASCII e le lettere accentate.
        val NOT_LETTERS = '\u007F'..'\u009F'
    }
}

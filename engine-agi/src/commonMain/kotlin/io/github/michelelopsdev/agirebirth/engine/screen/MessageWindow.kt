package io.github.michelelopsdev.agirebirth.engine.screen

// Una finestra con un messaggio. row e column dicono dove comincia il testo, contando dalla prima
// riga della stanza; il riquadro è un po' più grande.
class MessageWindow(val lines: List<String>, val row: Int, val column: Int) {
    val width: Int = lines.maxOfOrNull { it.length } ?: 0

    companion object {
        const val DEFAULT_WIDTH = 30
        const val MAX_LINES = 20
    }
}

// Senza una posizione chiesta dal gioco la finestra va al centro della stanza.
fun messageWindow(lines: List<String>, row: Int? = null, column: Int? = null): MessageWindow {
    val shown = lines.take(MessageWindow.MAX_LINES)
    val width = shown.maxOfOrNull { it.length } ?: 0
    return MessageWindow(
        shown,
        row ?: ((MessageWindow.MAX_LINES - shown.size - 1) / 2 + 1),
        column ?: ((TextScreen.COLUMNS - width) / 2),
    )
}

package io.github.michelelopsdev.agirebirth.engine.screen

// Una lettera sullo schermo con i suoi colori EGA (0-15).
data class TextCell(val letter: Char, val foreground: Int, val background: Int)

// Il testo sopra la stanza: una griglia di 40 colonne per 25 righe, come nell'originale.
// Dove non c'è una cella si vede la stanza.
class TextScreen {
    private val cells = arrayOfNulls<TextCell>(COLUMNS * ROWS)

    fun cellAt(column: Int, row: Int): TextCell? = cells[row * COLUMNS + column]

    // In fondo alla riga il testo continua su quella dopo, dalla prima colonna; non scorre mai.
    fun write(text: String, column: Int, row: Int, foreground: Int, background: Int) {
        var currentColumn = column
        var currentRow = row
        for (letter in text) {
            if (letter != '\n') {
                setCell(currentColumn, currentRow, TextCell(letter, foreground, background))
                currentColumn++
            }
            if (letter == '\n' || currentColumn == COLUMNS) {
                currentColumn = 0
                currentRow = minOf(currentRow + 1, ROWS - 1)
            }
        }
    }

    // Riempie un rettangolo di un colore: copre anche la stanza.
    fun fill(firstRow: Int, firstColumn: Int, lastRow: Int, lastColumn: Int, color: Int) {
        for (row in firstRow..lastRow) {
            for (column in firstColumn..lastColumn) setCell(column, row, TextCell(' ', color, color))
        }
    }

    // Toglie il testo: si torna a vedere quello che c'è sotto.
    fun erase(firstRow: Int = 0, lastRow: Int = ROWS - 1) {
        for (row in firstRow..lastRow) {
            for (column in 0 until COLUMNS) setCell(column, row, null)
        }
    }

    fun rowText(row: Int): String =
        (0 until COLUMNS).joinToString("") { (cellAt(it, row)?.letter ?: ' ').toString() }.trimEnd()

    private fun setCell(column: Int, row: Int, cell: TextCell?) {
        if (column in 0 until COLUMNS && row in 0 until ROWS) cells[row * COLUMNS + column] = cell
    }

    companion object {
        const val COLUMNS = 40
        const val ROWS = 25
    }
}

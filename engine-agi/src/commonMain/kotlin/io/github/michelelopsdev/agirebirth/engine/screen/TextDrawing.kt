package io.github.michelelopsdev.agirebirth.engine.screen

// Lo schermo del gioco come colori EGA (0-15), 320x200, su cui si scrive il testo:
// una griglia di 40 colonne per 25 righe, come nell'originale.
class TextScreen(private val font: Font8x8) {
    val colors = ByteArray(WIDTH * HEIGHT)

    fun colorAt(x: Int, y: Int): Int = colors[y * WIDTH + x].toInt()

    // Il testo che esce dalla riga si tronca: andare a capo è compito di chi scrive.
    fun write(text: String, column: Int, row: Int, foreground: Int, background: Int) {
        for ((offset, letter) in text.withIndex()) {
            val cell = column + offset
            if (cell !in 0 until COLUMNS || row !in 0 until ROWS) continue
            for (y in 0 until Font8x8.SIZE) {
                for (x in 0 until Font8x8.SIZE) {
                    val color = if (font.isLit(letter, x, y)) foreground else background
                    colors[(row * Font8x8.SIZE + y) * WIDTH + cell * Font8x8.SIZE + x] = color.toByte()
                }
            }
        }
    }

    companion object {
        const val WIDTH = 320
        const val HEIGHT = 200
        const val COLUMNS = 40
        const val ROWS = 25
    }
}

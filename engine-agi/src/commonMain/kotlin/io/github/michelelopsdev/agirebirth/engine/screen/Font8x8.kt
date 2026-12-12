package io.github.michelelopsdev.agirebirth.engine.screen

// Il carattere 8x8 dei testi del gioco. Ogni lettera è 8 byte, uno per riga dall'alto;
// in ogni byte il bit 0 è il punto più a sinistra.
class Font8x8(private val glyphs: Map<Char, ByteArray>) {
    fun has(letter: Char): Boolean = letter in glyphs

    // Le lettere che il carattere non ha si disegnano come "?".
    fun isLit(letter: Char, column: Int, row: Int): Boolean {
        val glyph = glyphs[letter] ?: glyphs['?'] ?: return false
        return (glyph[row].toInt() shr column) and 1 != 0
    }

    companion object {
        const val SIZE = 8
    }
}

// Legge il formato di font8x8.txt: righe "0041 0C1E33333F333300", le righe con # sono commenti.
fun parseFont8x8(text: String): Font8x8 {
    val glyphs = mutableMapOf<Char, ByteArray>()
    for (line in text.lines()) {
        if (line.isBlank() || line.startsWith("#")) continue
        val (code, rows) = line.trim().split(" ")
        require(rows.length == 16) { "Riga del carattere non valida: $line" }
        glyphs[code.toInt(16).toChar()] = ByteArray(8) { rows.substring(it * 2, it * 2 + 2).toInt(16).toByte() }
    }
    return Font8x8(glyphs)
}

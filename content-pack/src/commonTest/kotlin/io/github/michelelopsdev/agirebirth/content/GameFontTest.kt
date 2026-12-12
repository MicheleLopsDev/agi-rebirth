package io.github.michelelopsdev.agirebirth.content

import kotlin.test.Test
import kotlin.test.assertTrue

class GameFontTest {
    @Test
    fun `il carattere del gioco ha l'ASCII e le lettere accentate italiane`() {
        val font = loadGameFont()
        for (letter in " AZaz09?!àèéìòùÈ") assertTrue(font.has(letter), "manca '$letter'")
    }
}

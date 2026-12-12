package io.github.michelelopsdev.agirebirth.engine.text

import kotlin.test.Test
import kotlin.test.assertEquals

class WrapTextTest {
    @Test
    fun `si va a capo tra le parole senza lasciare lo spazio in testa`() {
        assertEquals(listOf("Larry beve", "un whisky"), wrapText("Larry beve un whisky", 12))
    }

    @Test
    fun `gli a capo e gli spazi del gioco restano`() {
        assertEquals(listOf("", "  Titolo", ""), wrapText("\n  Titolo\n", 30))
    }

    @Test
    fun `una parola più lunga della riga si spezza`() {
        assertEquals(listOf("a", "bcdef", "gh i"), wrapText("a bcdefgh i", 5))
    }

    @Test
    fun `un testo vuoto non ha righe`() {
        assertEquals(emptyList(), wrapText("", 30))
    }
}

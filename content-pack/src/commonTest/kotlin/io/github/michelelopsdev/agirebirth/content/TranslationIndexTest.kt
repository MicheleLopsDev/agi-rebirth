package io.github.michelelopsdev.agirebirth.content

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class TranslationIndexTest {
    private val pack = AvailablePack("prova", "2.440", "it", "Italiano", 1, "https://example.com/prova-it-1.zip", "00")

    @Test
    fun `si vedono solo i pacchetti per la versione del gioco`() {
        val index = TranslationIndex(listOf(pack, pack.copy(interpreter = "2.917"), pack.copy(game = "altro")))
        assertEquals(listOf(pack), parseTranslationIndex(translationIndexToJson(index)).packsFor(testGame))
    }

    @Test
    fun `un indice rovinato non ha pacchetti`() = assertTrue(parseTranslationIndex("<html>").packs.isEmpty())

    @Test
    fun `l'indice si legge solo con https`() = assertTrue(translationIndexUrl().startsWith("https://"))
}

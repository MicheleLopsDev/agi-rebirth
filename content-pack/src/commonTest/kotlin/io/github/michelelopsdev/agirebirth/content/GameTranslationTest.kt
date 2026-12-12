package io.github.michelelopsdev.agirebirth.content

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class GameTranslationTest {
    private val catalog = StringCatalog("prova", "2.440", "it", listOf(CatalogString("0.1", "message", "Ciao")))

    @Test
    fun `la traduzione porta i testi del gioco e le frasi dell'interprete`() {
        val translation = assertNotNull(translationFor(testGame, catalog))
        assertEquals("Ciao", translation.message(0, 1, "Hello"))
        assertEquals("niente", translation.interpreterText("nothing"))
    }

    @Test
    fun `una lingua senza frasi dell'interprete le lascia in inglese`() {
        val translation = assertNotNull(translationFor(testGame, catalog.copy(language = "fr")))
        assertEquals("nothing", translation.interpreterText("nothing"))
    }

    @Test
    fun `la traduzione di un altro gioco o di un'altra versione si rifiuta`() {
        assertNull(translationFor(testGame, catalog.copy(game = "altro")))
        assertNull(translationFor(testGame, catalog.copy(interpreter = "2.917")))
    }
}

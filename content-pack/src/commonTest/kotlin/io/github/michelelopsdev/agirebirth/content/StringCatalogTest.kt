package io.github.michelelopsdev.agirebirth.content

import io.github.michelelopsdev.agirebirth.engine.text.GameString
import io.github.michelelopsdev.agirebirth.engine.text.StringKind
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class StringCatalogTest {
    private val catalog = buildCatalog(
        testGame,
        listOf(
            GameString("0.1", StringKind.MESSAGE, "Hi\nthere \"you\"", "logica 0"),
            GameString("object.1", StringKind.OBJECT, "Rose", "oggetto dell'inventario"),
        ),
    )

    @Test
    fun `scrive e rilegge lo stesso catalogo`() {
        assertEquals(catalog, parseCatalog(catalogToJson(catalog)))
    }

    @Test
    fun `l'intestazione dice gioco, interprete e lingua`() {
        val json = catalogToJson(catalog)
        assertTrue(json.contains("\"game\": \"prova\""))
        assertTrue(json.contains("\"interpreter\": \"2.440\""))
        assertTrue(json.contains("\"kind\": \"message\""))
    }

    @Test
    fun `una traduzione senza contesto non scrive il campo`() {
        val translated = catalog.copy(strings = listOf(CatalogString("0.1", "message", "Ciao")))
        assertFalse(catalogToJson(translated).contains("context"))
    }
}

package io.github.michelelopsdev.agirebirth.extractor

import io.github.michelelopsdev.agirebirth.content.CatalogString
import io.github.michelelopsdev.agirebirth.content.StringCatalog
import java.io.StringWriter
import kotlin.test.Test
import kotlin.test.assertEquals

class TranslationSheetTest {
    private val catalog = StringCatalog(
        game = "lsl1", interpreter = "2.440", language = "en",
        strings = listOf(
            CatalogString("0.1", "message", "%m10%w1?", context = "logica 0"),
            CatalogString("2.21", "message", "Who said \"hello\"?\n\n  a. Larry"),
            CatalogString("object.9", "object", "Rose"),
        ),
    )

    private fun sheet(): String = StringWriter().also { writeSheet(catalog, it) }.toString()

    @Test
    fun `il foglio ha intestazione e una riga per testo`() {
        val lines = sheet().lines()
        assertEquals("indirizzo,tipo,oggetto,inglese,contesto,bozza,traduzione", lines[0])
        // Il "#" all'inizio fa mettere l'indirizzo tra virgolette.
        assertEquals("\"#0.1\",message,,%m10%w1?,logica 0,,", lines[1])
    }

    @Test
    fun `i nomi degli oggetti hanno il numero nella colonna oggetto`() {
        assertEquals("\"#object.9\",object,9,Rose,,,", sheet().lines()[5])
    }

    @Test
    fun `virgolette e a capo tornano uguali`() {
        val result = readSheet(catalog, sheet().reader(), "en")
        assertEquals(catalog.strings, result.catalog.strings)
        assertEquals(3, result.missing)
    }

    @Test
    fun `vale la traduzione, poi la bozza, poi l'inglese`() {
        val filled = """
            indirizzo,tipo,oggetto,inglese,contesto,bozza,traduzione
            #0.1,message,,%m10%w1?,,%m10%w1 ?,
            #object.9,object,9,Rose,,Rosa,Una rosa
        """.trimIndent()
        val result = readSheet(catalog, filled.reader(), "it")
        assertEquals("it", result.catalog.language)
        assertEquals("%m10%w1 ?", result.catalog.strings[0].text)
        assertEquals(catalog.strings[1].text, result.catalog.strings[1].text)
        assertEquals("Una rosa", result.catalog.strings[2].text)
        assertEquals(1, result.translated)
        assertEquals(1, result.fromDraft)
        assertEquals(1, result.missing)
    }

    @Test
    fun `spazi e a capo all'inizio e alla fine restano`() {
        assertEquals(" è aperta.", keepSpaces(" is open.", "è aperta."))
        assertEquals("\nCiao\n", keepSpaces("\nHello\n", "Ciao"))
        assertEquals("    ", keepSpaces("    ", ""))
    }
}

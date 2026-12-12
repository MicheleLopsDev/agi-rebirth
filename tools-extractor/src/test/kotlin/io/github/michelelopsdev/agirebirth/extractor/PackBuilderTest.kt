package io.github.michelelopsdev.agirebirth.extractor

import io.github.michelelopsdev.agirebirth.content.CatalogString
import io.github.michelelopsdev.agirebirth.content.StringCatalog
import io.github.michelelopsdev.agirebirth.content.readTranslationFile
import io.github.michelelopsdev.agirebirth.content.readZipEntry
import java.io.File
import kotlin.io.path.createTempDirectory
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class PackBuilderTest {
    private val folder = createTempDirectory("agi-pack").toFile()
    private val catalog = StringCatalog("lsl1", "2.440", "it", listOf(CatalogString("15.3", "message", "Così è.", context = "logica 15")))
    private val zip by lazy {
        val output = File(folder, "nuova/lsl1-it-1.zip")
        buildPack(catalog, 1, listOf("Anna", "Bruno"), "prova@example.com", output)
        output.readBytes()
    }

    @AfterTest
    fun deleteFolder() {
        folder.deleteRecursively()
    }

    @Test
    fun `il pacchetto creato si rilegge, senza il contesto`() {
        val read = readTranslationFile(zip)!!
        assertEquals("it", read.language)
        assertEquals(listOf(CatalogString("15.3", "message", "Così è.")), read.strings)
    }

    @Test
    fun `LEGGIMI e licenza hanno autori, contatto e versione`() {
        val readme = readZipEntry(zip, "LEGGIMI.txt")!!.decodeToString()
        assertTrue("amatoriale" in readme && "Anna, Bruno" in readme && "prova@example.com" in readme && "AGI 2.440" in readme)
        val license = readZipEntry(zip, "LICENSE.txt")!!.decodeToString()
        assertTrue("commerciali" in license && "Anna, Bruno" in license)
        assertFalse("{" in readme + license)
    }
}

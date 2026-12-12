package io.github.michelelopsdev.agirebirth.content

import java.io.ByteArrayOutputStream
import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import kotlin.io.path.createTempDirectory
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class TranslationStoreTest {
    private val dataFolder = createTempDirectory("agi-test").toFile()
    private val store = TranslationStore(dataFolder.path, testGame)
    private val info = PackInfo("prova", "2.440", "it", 1, "Prova (it)", listOf("Qualcuno"))
    private val strings = catalogToJson(StringCatalog("prova", "2.440", "it", listOf(CatalogString("0.1", "message", "Città"))))

    @AfterTest
    fun deleteDataFolder() {
        dataFolder.deleteRecursively()
    }

    private fun zip(vararg files: Pair<String, String>): ByteArray {
        val bytes = ByteArrayOutputStream()
        ZipOutputStream(bytes).use { zip ->
            for ((name, content) in files) {
                zip.putNextEntry(ZipEntry(name))
                zip.write(content.encodeToByteArray())
                zip.closeEntry()
            }
        }
        return bytes.toByteArray()
    }

    private fun text() = store.load().message(0, 1, "City")

    @Test
    fun `all'inizio si gioca in inglese`() {
        assertNull(store.installed)
        assertEquals("City", text())
    }

    @Test
    fun `un pacchetto buono si installa e si usa subito`() {
        assertTrue(store.install(zip(PACK_INFO_FILE to packInfoToJson(info), "strings_it.json" to strings)))
        assertEquals("it", store.chosen)
        assertEquals("Città", text())
    }

    @Test
    fun `va bene anche il solo file dei testi`() {
        assertTrue(store.install(strings.encodeToByteArray()))
        assertEquals("Città", text())
    }

    @Test
    fun `un pacchetto scaricato si installa solo con l'impronta dell'indice`() {
        val file = zip(PACK_INFO_FILE to packInfoToJson(info), "strings_it.json" to strings)
        val pack = AvailablePack("prova", "2.440", "it", "Italiano", 1, "https://example.com/prova.zip", sha256Hex(file))
        assertFalse(store.installPack(pack.copy(sha256 = "ab"), file))
        assertNull(store.installed)
        assertTrue(store.installPack(pack, file))
        store.useTranslation(false)
        assertEquals(1, store.installedVersion)
        assertFalse(store.isOlderThan(pack))
        assertTrue(store.isOlderThan(pack.copy(version = 2)))
    }

    @Test
    fun `i testi fatti da sé non si sostituiscono con un pacchetto pubblicato`() {
        store.install(strings.encodeToByteArray())
        assertFalse(store.isOlderThan(AvailablePack("prova", "2.440", "it", "Italiano", 9, "https://example.com/prova.zip", "00")))
    }

    @Test
    fun `tornando all'inglese la traduzione resta per dopo`() {
        store.install(strings.encodeToByteArray())
        store.useTranslation(false)
        assertNull(store.chosen)
        assertEquals("it", store.installed)
        assertEquals("City", text())
        TranslationStore(dataFolder.path, testGame).useTranslation(true)
        assertEquals("Città", text())
    }

    @Test
    fun `i file sbagliati si rifiutano e quella di prima resta`() {
        store.install(strings.encodeToByteArray())
        val wrongFiles = mapOf(
            "altro gioco" to strings.replace("prova", "altro").encodeToByteArray(),
            "altra versione" to strings.replace("2.440", "2.917").encodeToByteArray(),
            "zip senza pack.json" to zip("strings_it.json" to strings),
            "zip senza testi" to zip(PACK_INFO_FILE to packInfoToJson(info)),
            "pack.json di un'altra versione" to zip(PACK_INFO_FILE to packInfoToJson(info.copy(interpreter = "2.917")), "strings_it.json" to strings),
            "zip rovinato" to zip(PACK_INFO_FILE to packInfoToJson(info), "strings_it.json" to strings).copyOf(60),
            "non è una traduzione" to "ciao".encodeToByteArray(),
            "vuoto" to ByteArray(0),
        )
        for ((name, content) in wrongFiles) assertFalse(store.install(content), name)
        assertEquals("Città", text())
    }

    @Test
    fun `se il file installato si rovina si gioca in inglese`() {
        store.install(strings.encodeToByteArray())
        File(dataFolder, "translations/prova/strings.json").writeText("{")
        assertEquals("City", text())
    }
}

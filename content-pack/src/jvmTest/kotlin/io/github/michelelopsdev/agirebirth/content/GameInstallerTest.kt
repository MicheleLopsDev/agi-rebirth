package io.github.michelelopsdev.agirebirth.content

import java.io.File
import kotlin.io.path.createTempDirectory
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue

class GameInstallerTest {
    private val dataFolder = createTempDirectory("agi-test").toFile()
    private val installer = GameInstaller(dataFolder.path, listOf(testGame))

    @AfterTest
    fun deleteDataFolder() {
        dataFolder.deleteRecursively()
    }

    @Test
    fun `all'inizio nessun gioco è installato`() {
        assertFalse(installer.isInstalled(testGame))
        assertEquals(emptyList(), installer.installedGames())
    }

    @Test
    fun `copia solo i file dei dati e scrive game properties`() {
        val files = testGameFiles()
        files.write("agi", byteArrayOf(0))
        files.write("lllllsg.1", byteArrayOf(0))

        assertEquals(VerificationResult.Recognized(testGame), installer.install(files))

        assertTrue(installer.isInstalled(testGame))
        assertEquals(listOf(testGame), installer.installedGames())
        val gameFolder = File(installer.gameFolder(testGame))
        assertEquals(listOf("game.properties", "logdir", "vol.0", "words.tok"), gameFolder.list()!!.sorted())
        assertContentEquals(byteArrayOf(1, 2, 3), File(gameFolder, "logdir").readBytes())
        val properties = readSettings("${gameFolder.path}/game.properties")
        assertEquals("prova", properties["id"])
        assertEquals("2.440", properties["interpreter"])
        assertEquals(today(), properties["installedOn"])
    }

    @Test
    fun `non copia nulla se la verifica fallisce`() {
        val files = testGameFiles()
        files.write("vol.0", byteArrayOf(9, 9))

        assertIs<VerificationResult.DifferentFiles>(installer.install(files))

        assertFalse(installer.isInstalled(testGame))
        assertFalse(File(installer.gameFolder(testGame)).exists())
    }

    @Test
    fun `una nuova importazione sbagliata non tocca il gioco già installato`() {
        installer.install(testGameFiles())
        val broken = testGameFiles()
        broken.remove("vol.0")

        assertIs<VerificationResult.MissingFiles>(installer.install(broken))

        assertTrue(installer.isInstalled(testGame))
        assertContentEquals(byteArrayOf(4, 5), File(installer.gameFolder(testGame), "vol.0").readBytes())
    }

    @Test
    fun `installedFiles rilegge i file del gioco installato`() {
        installer.install(testGameFiles())

        val files = installer.installedFiles(testGame)

        assertEquals(listOf("LOGDIR", "VOL.0", "WORDS.TOK"), files.names())
        assertContentEquals(byteArrayOf(1, 2, 3), files.read("logdir"))
    }

    @Test
    fun `readFile restituisce null se il file non c'è`() {
        assertEquals(null, readFile("${dataFolder.path}/manca.bin"))
    }
}

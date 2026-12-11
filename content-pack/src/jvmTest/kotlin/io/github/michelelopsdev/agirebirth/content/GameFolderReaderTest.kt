package io.github.michelelopsdev.agirebirth.content

import java.io.File
import kotlin.io.path.createTempDirectory
import kotlin.test.Test
import kotlin.test.assertEquals

class GameFolderReaderTest {
    @Test
    fun `legge i file della cartella e ignora le sottocartelle`() {
        val folder = createTempDirectory("agi-test").toFile()
        try {
            File(folder, "logdir").writeBytes(byteArrayOf(1))
            File(folder, "VOL.0").writeBytes(byteArrayOf(2))
            File(folder, "SALVATAGGI").mkdirs()
            File(folder, "SALVATAGGI/lllllsg.1").writeBytes(byteArrayOf(3))

            assertEquals(listOf("LOGDIR", "VOL.0"), readGameFolder(folder).names())
        } finally {
            folder.deleteRecursively()
        }
    }

    @Test
    fun `una cartella che non esiste dà nessun file`() {
        assertEquals(emptyList(), readGameFolder(File("non-esiste-davvero")).names())
    }
}

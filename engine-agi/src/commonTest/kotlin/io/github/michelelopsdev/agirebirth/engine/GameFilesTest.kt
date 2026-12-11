package io.github.michelelopsdev.agirebirth.engine

import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class GameFilesTest {
    @Test
    fun `LOGDIR si trova anche se il file si chiama logdir`() {
        val files = GameFiles()
        files.write("logdir", byteArrayOf(1, 2, 3))
        assertContentEquals(byteArrayOf(1, 2, 3), files.read("LOGDIR"))
        assertTrue(files.has("LogDir"))
    }

    @Test
    fun `i nomi sono in maiuscolo e in ordine alfabetico`() {
        val files = GameFiles()
        files.write("words.tok", byteArrayOf())
        files.write("LOGDIR", byteArrayOf())
        assertEquals(listOf("LOGDIR", "WORDS.TOK"), files.names())
    }

    @Test
    fun `un file che non esiste si legge come null`() {
        assertNull(GameFiles().read("LOGDIR"))
    }

    @Test
    fun `remove toglie il file`() {
        val files = GameFiles()
        files.write("OBJECT", byteArrayOf(9))
        files.remove("object")
        assertFalse(files.has("OBJECT"))
    }

    @Test
    fun `la copia non condivide i byte con l'originale`() {
        val original = GameFiles()
        original.write("VOL.0", byteArrayOf(1, 2, 3))
        val copy = original.copy()
        copy.read("VOL.0")!![0] = 99
        copy.write("VOL.1", byteArrayOf())
        assertEquals(1, original.read("VOL.0")!![0])
        assertFalse(original.has("VOL.1"))
    }

    @Test
    fun `cambiare l'array scritto non cambia il file`() {
        val content = byteArrayOf(1, 2, 3)
        val files = GameFiles()
        files.write("VOL.0", content)
        content[0] = 99
        assertEquals(1, files.read("VOL.0")!![0])
    }
}

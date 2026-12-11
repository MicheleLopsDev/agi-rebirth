package io.github.michelelopsdev.agirebirth.engine.resources

import io.github.michelelopsdev.agirebirth.engine.GameFiles
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class AgiResourcesTest {
    // Un volume finto: due byte qualunque, poi la logica 1 di 3 byte a partire dalla posizione 2.
    private fun testFiles(): GameFiles {
        val files = GameFiles()
        val ff = 0xFF.toByte()
        files.write("logdir", byteArrayOf(ff, ff, ff, 0x00, 0x00, 0x02))
        files.write("vol.0", byteArrayOf(9, 9, 0x12, 0x34, 0x00, 0x03, 0x00, 7, 8, 9, 9))
        return files
    }

    @Test
    fun `legge una logica da un volume`() {
        val resources = AgiResources(testFiles())
        assertContentEquals(byteArrayOf(7, 8, 9), resources.logic(1))
        assertEquals(listOf(1), resources.numbers(ResourceType.LOGIC))
        assertTrue(resources.has(ResourceType.LOGIC, 1))
        assertFalse(resources.has(ResourceType.LOGIC, 0))
    }

    @Test
    fun `un indice che manca vuol dire nessuna risorsa di quel tipo`() {
        assertEquals(emptyList(), AgiResources(testFiles()).numbers(ResourceType.PICTURE))
    }

    @Test
    fun `una risorsa che non esiste dà ResourceException`() {
        val error = assertFailsWith<ResourceException> { AgiResources(testFiles()).logic(0) }
        assertEquals("La risorsa logica 0 non esiste", error.message)
    }

    @Test
    fun `senza 12 34 dà ResourceException`() {
        val files = testFiles()
        files.write("vol.0", byteArrayOf(9, 9, 0x12, 0x35, 0x00, 0x03, 0x00, 7, 8, 9))
        assertFailsWith<ResourceException> { AgiResources(files).logic(1) }
    }

    @Test
    fun `un volume che manca dà ResourceException`() {
        val files = testFiles()
        files.write("logdir", byteArrayOf(0x30, 0x00, 0x00))
        val error = assertFailsWith<ResourceException> { AgiResources(files).logic(0) }
        assertEquals("Manca il file vol.3, che contiene la risorsa logica 0", error.message)
    }

    @Test
    fun `una lunghezza oltre la fine del volume dà ResourceException`() {
        val files = testFiles()
        files.write("vol.0", byteArrayOf(9, 9, 0x12, 0x34, 0x00, 0x50, 0x00, 7))
        assertFailsWith<ResourceException> { AgiResources(files).logic(1) }
    }
}

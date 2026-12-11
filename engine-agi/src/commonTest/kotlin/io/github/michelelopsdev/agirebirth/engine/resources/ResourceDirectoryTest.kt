package io.github.michelelopsdev.agirebirth.engine.resources

import kotlin.test.Test
import kotlin.test.assertEquals

class ResourceDirectoryTest {
    @Test
    fun `volume e posizione si leggono da tre byte`() {
        // 2A BC DE: volume 2, posizione 0x0ABCDE. 34 34 56: volume 3, posizione 0x043456.
        val bytes = byteArrayOf(0x2A, 0xBC.toByte(), 0xDE.toByte(), 0x34, 0x34, 0x56)
        val directory = readResourceDirectory(bytes)
        assertEquals(ResourceLocation(volume = 2, offset = 0x0ABCDE), directory[0])
        assertEquals(ResourceLocation(volume = 3, offset = 0x043456), directory[1])
    }

    @Test
    fun `le risorse FF FF FF non esistono`() {
        val ff = 0xFF.toByte()
        val bytes = byteArrayOf(ff, ff, ff, 0x00, 0x00, 0x10)
        val directory = readResourceDirectory(bytes)
        assertEquals(setOf(1), directory.keys)
        assertEquals(ResourceLocation(volume = 0, offset = 0x10), directory[1])
    }

    @Test
    fun `un pezzo finale di meno di tre byte si ignora`() {
        assertEquals(1, readResourceDirectory(byteArrayOf(0, 0, 0, 0x10, 0x20)).size)
    }
}

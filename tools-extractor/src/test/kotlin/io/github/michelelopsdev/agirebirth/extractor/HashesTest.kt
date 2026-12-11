package io.github.michelelopsdev.agirebirth.extractor

import io.github.michelelopsdev.agirebirth.engine.GameFiles
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class HashesTest {
    @Test
    fun `elenca solo i file dei dati, con i volumi in ordine di numero`() {
        val files = GameFiles()
        files.write("LOGDIR", byteArrayOf(1))
        files.write("vol.10", byteArrayOf(2))
        files.write("vol.2", byteArrayOf(3))
        files.write("agi", byteArrayOf(4))

        val json = hashesJson(files)

        assertTrue(json.indexOf("\"logdir\"") < json.indexOf("\"vol.2\""))
        assertTrue(json.indexOf("\"vol.2\"") < json.indexOf("\"vol.10\""))
        assertFalse(json.contains("\"agi\""))
    }

    @Test
    fun `scrive dimensione e impronta`() {
        val files = GameFiles()
        files.write("logdir", "abc".encodeToByteArray())

        val json = hashesJson(files)

        assertTrue(json.contains("\"size\": 3"))
        assertTrue(json.contains("ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad"))
        assertEquals(1, json.lines().count { it.contains("\"name\"") })
    }
}

package io.github.michelelopsdev.agirebirth.engine.text

import kotlin.test.Test
import kotlin.test.assertEquals

class InventoryObjectsTest {
    @Test
    fun `legge nome e stanza iniziale di ogni oggetto`() {
        // Due oggetti: la tabella occupa 6 byte, i nomi iniziano lì (posizioni contate dal terzo byte).
        val names = "?\u0000Rose\u0000".encodeToByteArray()
        val plain = byteArrayOf(6, 0, 16, 6, 0, 0, 8, 0, CARRIED_BY_PLAYER.toByte()) + names
        val objects = readInventoryObjects(decryptAvisDurgan(plain))
        assertEquals(
            listOf(InventoryObject(0, "?", 0), InventoryObject(1, "Rose", CARRIED_BY_PLAYER)),
            objects,
        )
    }

    @Test
    fun `un file troppo corto dà un elenco vuoto`() {
        assertEquals(emptyList(), readInventoryObjects(byteArrayOf(1)))
    }
}

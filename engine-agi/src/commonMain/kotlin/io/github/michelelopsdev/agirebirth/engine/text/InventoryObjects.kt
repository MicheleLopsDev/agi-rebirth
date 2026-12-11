package io.github.michelelopsdev.agirebirth.engine.text

import io.github.michelelopsdev.agirebirth.engine.toUnsigned

data class InventoryObject(val number: Int, val name: String, val startRoom: Int)

// Gli oggetti dell'inventario, dal file object. Nella versione 2 il file è cifrato con Avis Durgan.
// Dopo la decifratura: la posizione dei nomi (2 byte), il numero massimo di oggetti animati (1 byte),
// poi 3 byte per oggetto: posizione del nome (2 byte, contata dal terzo byte del file) e stanza iniziale.
// L'oggetto 0 è un segnaposto del gioco, con il nome "?".
fun readInventoryObjects(encrypted: ByteArray): List<InventoryObject> {
    val bytes = decryptAvisDurgan(encrypted)
    if (bytes.size < HEADER_SIZE) return emptyList()
    val count = bytes.readWord(0) / ENTRY_SIZE
    return (0 until count).mapNotNull { number ->
        val entry = HEADER_SIZE + number * ENTRY_SIZE
        if (entry + ENTRY_SIZE > bytes.size) return@mapNotNull null
        val nameStart = HEADER_SIZE + bytes.readWord(entry)
        InventoryObject(number, bytes.readZeroTerminated(nameStart), startRoom = bytes[entry + 2].toUnsigned())
    }
}

// La stanza 255 vuol dire che l'oggetto è in tasca a Larry.
const val CARRIED_BY_PLAYER = 255

private const val HEADER_SIZE = 3
private const val ENTRY_SIZE = 3

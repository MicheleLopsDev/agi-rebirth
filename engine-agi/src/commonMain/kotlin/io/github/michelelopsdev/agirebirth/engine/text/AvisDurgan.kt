package io.github.michelelopsdev.agirebirth.engine.text

// Sierra cifrava i messaggi delle logiche e il file object con uno XOR con questa chiave, ripetuta.
// Lo XOR fatto due volte con la stessa chiave rimette i byte com'erano.
private val key = "Avis Durgan".encodeToByteArray()

fun decryptAvisDurgan(bytes: ByteArray): ByteArray =
    ByteArray(bytes.size) { index -> (bytes[index].toInt() xor key[index % key.size].toInt()).toByte() }

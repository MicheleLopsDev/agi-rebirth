package io.github.michelelopsdev.agirebirth.engine.text

import io.github.michelelopsdev.agirebirth.engine.toUnsigned

data class LogicMessage(val number: Int, val text: String)

// I messaggi di una logica. La logica inizia con la lunghezza del bytecode (2 byte); dopo il bytecode
// ci sono il numero dei messaggi (1 byte), la fine del testo (2 byte) e un puntatore di 2 byte per messaggio.
// I puntatori contano dal byte subito dopo il numero dei messaggi; 0 vuol dire "nessun messaggio".
// Il testo dopo i puntatori è cifrato con Avis Durgan e ogni messaggio finisce con uno zero.
fun readLogicMessages(logic: ByteArray): List<LogicMessage> {
    if (logic.size < 2) return emptyList()
    val section = 2 + logic.readWord(0)
    if (section >= logic.size) return emptyList()

    val count = logic[section].toUnsigned()
    val pointerBase = section + 1
    val textStart = section + 3 + 2 * count
    if (textStart > logic.size) return emptyList()
    val text = decryptAvisDurgan(logic.copyOfRange(textStart, logic.size))

    val messages = mutableListOf<LogicMessage>()
    for (index in 0 until count) {
        val pointer = logic.readWord(section + 3 + 2 * index)
        if (pointer == 0) continue
        val start = pointerBase + pointer - textStart
        if (start !in text.indices) continue
        messages.add(LogicMessage(number = index + 1, text = text.readZeroTerminated(start)))
    }
    return messages
}

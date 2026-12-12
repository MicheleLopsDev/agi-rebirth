package io.github.michelelopsdev.agirebirth.engine.logic

import io.github.michelelopsdev.agirebirth.engine.text.readLogicMessages
import io.github.michelelopsdev.agirebirth.engine.text.readWord

// Una risorsa logica divisa in due: il codice, che comincia dopo i primi 2 byte con la sua lunghezza,
// e i messaggi, per numero (il primo è 1).
class LogicCode(val number: Int, val code: ByteArray, val messages: Map<Int, String>)

class LogicException(message: String) : Exception(message)

fun readLogicCode(number: Int, logic: ByteArray): LogicCode {
    if (logic.size < 2) throw LogicException("La logica $number è vuota")
    val length = logic.readWord(0)
    if (2 + length > logic.size) throw LogicException("La logica $number è più corta di quanto dice")
    val messages = readLogicMessages(logic).associate { it.number to it.text }
    return LogicCode(number, logic.copyOfRange(2, 2 + length), messages)
}

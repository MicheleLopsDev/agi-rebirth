package io.github.michelelopsdev.agirebirth.engine.logic

import io.github.michelelopsdev.agirebirth.engine.toUnsigned

// Legge il codice di una logica byte per byte, tenendo il segno di dove è arrivato.
class CodeReader(val logic: LogicCode, var position: Int = 0) {
    val atEnd: Boolean get() = position >= logic.code.size

    fun nextByte(): Int {
        if (atEnd) throw LogicException("La logica ${logic.number} finisce a metà di un comando")
        return logic.code[position++].toUnsigned()
    }

    fun nextWord(): Int = nextByte() or (nextByte() shl 8)

    fun nextSignedWord(): Int = nextWord().toShort().toInt()

    fun nextBytes(count: Int): IntArray = IntArray(count) { nextByte() }
}

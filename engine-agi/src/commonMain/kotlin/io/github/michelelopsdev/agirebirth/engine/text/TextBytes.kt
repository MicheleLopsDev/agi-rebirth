package io.github.michelelopsdev.agirebirth.engine.text

import io.github.michelelopsdev.agirebirth.engine.toUnsigned

// Un numero di due byte con il byte basso per primo (little endian), come in quasi tutti i file AGI.
internal fun ByteArray.readWord(position: Int): Int = this[position].toUnsigned() or (this[position + 1].toUnsigned() shl 8)

// Il testo da position fino al primo zero. I testi di Larry sono tutti ASCII: un byte è un carattere.
// Se un giorno servirà, i byte oltre il 127 andranno letti come code page 437.
internal fun ByteArray.readZeroTerminated(position: Int): String {
    val text = StringBuilder()
    var index = position
    while (index < size && this[index] != 0.toByte()) {
        text.append(this[index].toUnsigned().toChar())
        index++
    }
    return text.toString()
}

package io.github.michelelopsdev.agirebirth.engine.view

import io.github.michelelopsdev.agirebirth.engine.text.readWord
import io.github.michelelopsdev.agirebirth.engine.text.readZeroTerminated
import io.github.michelelopsdev.agirebirth.engine.toUnsigned

class ViewException(message: String) : Exception(message)

// Un'immagine di un personaggio o di un oggetto. I punti hanno il colore `transparent` dove non si disegna.
// Un cel specchiato è già girato: chi lo disegna non deve fare altro.
class Cel(val width: Int, val height: Int, val transparent: Int, val mirrored: Boolean, private val pixels: ByteArray) {
    fun colorAt(x: Int, y: Int): Int = pixels[y * width + x].toInt()

    fun isTransparent(x: Int, y: Int): Boolean = colorAt(x, y) == transparent
}

// Di solito una direzione: le pose di Larry che cammina verso destra, verso sinistra…
class ViewLoop(val cels: List<Cel>)

// La descrizione c'è solo nelle VIEW degli oggetti dell'inventario.
class ViewResource(val number: Int, val loops: List<ViewLoop>, val description: String?)

// Le posizioni dei loop sono contate dall'inizio della risorsa, quelle dei cel dall'inizio del loop.
fun readView(number: Int, data: ByteArray): ViewResource {
    val reader = ViewReader(number, data)
    return reader.read()
}

private class ViewReader(private val number: Int, private val data: ByteArray) {
    fun read(): ViewResource {
        need(HEADER_SIZE, "intestazione")
        val loopCount = data[2].toUnsigned()
        val descriptionPosition = data.readWord(3)
        val description = if (descriptionPosition == 0) null else data.readZeroTerminated(descriptionPosition)
        val loops = (0 until loopCount).map { loopNumber ->
            need(HEADER_SIZE + loopNumber * 2 + 2, "loop $loopNumber")
            readLoop(loopNumber, data.readWord(HEADER_SIZE + loopNumber * 2))
        }
        return ViewResource(number, loops, description)
    }

    private fun readLoop(loopNumber: Int, position: Int): ViewLoop {
        need(position + 1, "loop $loopNumber")
        val celCount = data[position].toUnsigned()
        val cels = (0 until celCount).map { celNumber ->
            need(position + 3 + celNumber * 2, "cel $celNumber del loop $loopNumber")
            readCel(loopNumber, position + data.readWord(position + 1 + celNumber * 2))
        }
        return ViewLoop(cels)
    }

    // Il terzo byte: colore trasparente nei 4 bit bassi; il bit alto dice che il cel è condiviso con lo
    // specchio, e i 3 bit in mezzo dicono di quale loop è davvero. Negli altri loop si disegna girato.
    private fun readCel(loopNumber: Int, position: Int): Cel {
        need(position + 3, "cel del loop $loopNumber")
        val width = data[position].toUnsigned()
        val height = data[position + 1].toUnsigned()
        val flags = data[position + 2].toUnsigned()
        val transparent = flags and 0x0F
        val mirrored = flags and 0x80 != 0 && (flags shr 4) and 0x07 != loopNumber
        val pixels = ByteArray(width * height) { transparent.toByte() }
        var reading = position + 3
        for (row in 0 until height) {
            var column = 0
            while (true) {
                need(reading + 1, "righe di un cel del loop $loopNumber")
                val value = data[reading++].toUnsigned()
                if (value == 0) break
                val color = value shr 4
                val length = value and 0x0F
                if (column + length > width) fail("una riga di un cel del loop $loopNumber è più larga del cel")
                repeat(length) {
                    val x = if (mirrored) width - 1 - column else column
                    pixels[row * width + x] = color.toByte()
                    column++
                }
            }
        }
        return Cel(width, height, transparent, mirrored, pixels)
    }

    private fun need(size: Int, what: String) {
        if (size > data.size) fail("finisce prima di $what")
    }

    private fun fail(problem: String): Nothing = throw ViewException("La VIEW $number $problem")

    companion object {
        const val HEADER_SIZE = 5
    }
}

package io.github.michelelopsdev.agirebirth.engine.picture

import io.github.michelelopsdev.agirebirth.engine.toUnsigned

// Disegna una PIC: una lista di comandi da F0 a FA, ognuno seguito dai suoi numeri, chiusa da FF.
// Un comando legge numeri finché non trova un byte da F0 in su, che è il comando successivo.
fun renderPicture(picture: ByteArray, planes: PicturePlanes = PicturePlanes()): PicturePlanes {
    val lines = PictureLines(planes)
    PictureReader(picture, lines, PicturePen(lines)).run()
    return planes
}

private class PictureReader(
    private val bytes: ByteArray,
    private val pen: PictureLines,
    private val brush: PicturePen,
) {
    private var position = 0

    fun run() {
        while (position < bytes.size) {
            when (bytes[position++].toUnsigned()) {
                0xF0 -> { pen.color = nextNumber() ?: return; pen.colorOn = true }
                0xF1 -> pen.colorOn = false
                0xF2 -> { pen.priority = nextNumber() ?: return; pen.priorityOn = true }
                0xF3 -> pen.priorityOn = false
                0xF4 -> corners(verticalFirst = true)
                0xF5 -> corners(verticalFirst = false)
                0xF6 -> absoluteLines()
                0xF7 -> relativeLines()
                0xF8 -> fills()
                // La forma del pennello si legge sempre, anche se è un byte da F0 in su.
                0xF9 -> { if (position < bytes.size) brush.shape = bytes[position++].toUnsigned() }
                0xFA -> brushPoints()
                0xFF -> return
                // Un byte sconosciuto si salta, come fa l'interprete originale.
                else -> Unit
            }
        }
    }

    // Il prossimo numero del comando, o null se il comando è finito (byte da F0 in su o fine dei dati).
    private fun nextNumber(): Int? {
        if (position >= bytes.size) return null
        val value = bytes[position].toUnsigned()
        if (value >= 0xF0) return null
        position++
        return value
    }

    private fun fills() {
        while (true) {
            val x = nextNumber() ?: return
            val y = nextNumber() ?: return
            fill(pen, x, y)
        }
    }

    // Con lo spruzzo, prima di ogni punto c'è il numero che fa partire il generatore pseudo-casuale.
    private fun brushPoints() {
        while (true) {
            if (brush.spray) brush.sprayStart = nextNumber() ?: return
            val x = nextNumber() ?: return
            val y = nextNumber() ?: return
            brush.paint(x, y)
        }
    }

    // F4 e F5: linee a scalino. Dopo il primo punto i numeri sono, a turno, una nuova y e una nuova x.
    private fun corners(verticalFirst: Boolean) {
        var x = nextNumber() ?: return
        var y = nextNumber() ?: return
        pen.plot(x, y)
        var vertical = verticalFirst
        while (true) {
            val next = nextNumber() ?: return
            if (vertical) {
                pen.line(x, y, x, next)
                y = next
            } else {
                pen.line(x, y, next, y)
                x = next
            }
            vertical = !vertical
        }
    }

    private fun absoluteLines() {
        var x = nextNumber() ?: return
        var y = nextNumber() ?: return
        pen.plot(x, y)
        while (true) {
            val nextX = nextNumber() ?: return
            val nextY = nextNumber() ?: return
            pen.line(x, y, nextX, nextY)
            x = nextX
            y = nextY
        }
    }

    // F7: dopo il primo punto ogni byte è uno spostamento breve. I bit 4-6 sono lo spostamento in x
    // e il bit 7 il suo segno; i bit 0-2 lo spostamento in y e il bit 3 il suo segno.
    private fun relativeLines() {
        var x = nextNumber() ?: return
        var y = nextNumber() ?: return
        pen.plot(x, y)
        while (true) {
            val step = nextNumber() ?: return
            val deltaX = (step shr 4) and 0x07
            val deltaY = step and 0x07
            val nextX = x + if (step and 0x80 != 0) -deltaX else deltaX
            val nextY = y + if (step and 0x08 != 0) -deltaY else deltaY
            pen.line(x, y, nextX, nextY)
            x = nextX
            y = nextY
        }
    }
}

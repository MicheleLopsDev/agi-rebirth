package io.github.michelelopsdev.agirebirth.engine.picture

// I due piani su cui si disegna una PIC, di 160x168 punti. Ogni punto è largo il doppio sullo schermo.
// Il piano dei colori dice cosa si vede; quello delle priorità dice cosa sta davanti e dove non si cammina.
class PicturePlanes {
    val colors = ByteArray(WIDTH * HEIGHT) { EMPTY_COLOR.toByte() }
    val priorities = ByteArray(WIDTH * HEIGHT) { EMPTY_PRIORITY.toByte() }

    fun colorAt(x: Int, y: Int): Int = colors[y * WIDTH + x].toInt()

    fun priorityAt(x: Int, y: Int): Int = priorities[y * WIDTH + x].toInt()

    fun copy(): PicturePlanes {
        val copy = PicturePlanes()
        colors.copyInto(copy.colors)
        priorities.copyInto(copy.priorities)
        return copy
    }

    companion object {
        const val WIDTH = 160
        const val HEIGHT = 168

        // All'inizio il piano dei colori è bianco e quello delle priorità rosso: sono anche i valori
        // "vuoti" che il riempimento può colorare.
        const val EMPTY_COLOR = 15
        const val EMPTY_PRIORITY = 4
    }
}

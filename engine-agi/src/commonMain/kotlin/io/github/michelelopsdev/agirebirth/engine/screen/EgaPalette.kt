package io.github.michelelopsdev.agirebirth.engine.screen

// I 16 colori EGA usati da AGI, come numeri ARGB (alfa sempre pieno), per i PNG e per la finestra.
object EgaPalette {
    val colors: IntArray = intArrayOf(
        0xFF000000.toInt(), // 0 nero
        0xFF0000AA.toInt(), // 1 blu
        0xFF00AA00.toInt(), // 2 verde
        0xFF00AAAA.toInt(), // 3 ciano
        0xFFAA0000.toInt(), // 4 rosso
        0xFFAA00AA.toInt(), // 5 magenta
        0xFFAA5500.toInt(), // 6 marrone
        0xFFAAAAAA.toInt(), // 7 grigio chiaro
        0xFF555555.toInt(), // 8 grigio scuro
        0xFF5555FF.toInt(), // 9 blu chiaro
        0xFF55FF55.toInt(), // 10 verde chiaro
        0xFF55FFFF.toInt(), // 11 ciano chiaro
        0xFFFF5555.toInt(), // 12 rosso chiaro
        0xFFFF55FF.toInt(), // 13 magenta chiaro
        0xFFFFFF55.toInt(), // 14 giallo
        0xFFFFFFFF.toInt(), // 15 bianco
    )

    fun argb(color: Int): Int = colors[color and 0x0F]
}

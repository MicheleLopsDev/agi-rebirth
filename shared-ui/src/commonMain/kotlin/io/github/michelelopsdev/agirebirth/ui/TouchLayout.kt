package io.github.michelelopsdev.agirebirth.ui

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.floor

// I controlli sopra il gioco. id è il nome nelle impostazioni salvate: non va cambiato.
enum class TouchControl(val id: String, val size: Dp) {
    // La croce si allarga quanto la banda nera accanto al gioco.
    PAD("croce", 120.dp),
    KEYS("tasti", 56.dp),
    MENU("menu", 64.dp),
    OBJECTS("oggetti", 64.dp),
    WRITE("scrivi", 72.dp),
    HELP("aiuto", 56.dp),
}

// Dove stanno il gioco e i controlli, se il giocatore non li ha spostati.
object TouchLayout {
    // Quanto spazio si cerca di lasciare a ogni lato del gioco, per la croce e i pulsanti.
    val MIN_SIDE = 120.dp
    val LARGEST_PAD = 180.dp

    // La scala intera più grande per un'immagine che lasci side pixel a ogni lato; mai sotto 1.
    fun scale(width: Int, height: Int, imageWidth: Int, imageHeight: Int, side: Int = 0): Int =
        maxOf(1, minOf((width - 2 * side) / imageWidth, height / imageHeight))

    // Quale punto dell'immagine è stato toccato; null se il tocco è nel nero intorno.
    fun touchedPoint(touchX: Float, touchY: Float, width: Int, height: Int, imageWidth: Int, imageHeight: Int, side: Int = 0): Pair<Int, Int>? {
        val scale = scale(width, height, imageWidth, imageHeight, side)
        val x = floor((touchX - (width - imageWidth * scale) / 2) / scale).toInt()
        val y = floor((touchY - (height - imageHeight * scale) / 2) / scale).toInt()
        return if (x in 0 until imageWidth && y in 0 until imageHeight) x to y else null
    }

    // La croce in mezzo alla banda di sinistra, i pulsanti in colonna in quella di destra.
    // sideFraction è la larghezza di una banda rispetto allo schermo.
    fun defaults(sideFraction: Float): Map<TouchControl, TouchPosition> {
        val left = sideFraction / 2
        val right = 1 - left
        return mapOf(
            TouchControl.PAD to TouchPosition(left, 0.62f),
            TouchControl.HELP to TouchPosition(left, 0.12f),
            TouchControl.KEYS to TouchPosition(right, 0.12f),
            TouchControl.MENU to TouchPosition(right, 0.34f),
            TouchControl.OBJECTS to TouchPosition(right, 0.56f),
            TouchControl.WRITE to TouchPosition(right, 0.82f),
        )
    }
}

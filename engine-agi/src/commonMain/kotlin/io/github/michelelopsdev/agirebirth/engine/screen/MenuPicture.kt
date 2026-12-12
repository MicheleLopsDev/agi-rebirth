package io.github.michelelopsdev.agirebirth.engine.screen

// Una scritta del menu. Quella scelta è bianca su nero, quella spenta è disegnata a puntini.
data class MenuLabel(
    val text: String,
    val row: Int,
    val column: Int,
    val selected: Boolean = false,
    val enabled: Boolean = true,
)

// Il menu com'è adesso: i nomi nella riga in alto e le voci di quello aperto, nel loro riquadro.
// Misure e posizioni sono in lettere.
class MenuPicture(val names: List<MenuLabel>, val items: List<MenuLabel>) {
    val boxColumn = items.first().column - 1
    val boxRow = items.first().row - 1
    val boxWidth = items.maxOf { it.text.length } + 2
    val boxHeight = items.size + 2
}

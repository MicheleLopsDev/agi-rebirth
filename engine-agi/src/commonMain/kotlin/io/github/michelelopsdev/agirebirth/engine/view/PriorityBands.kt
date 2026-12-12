package io.github.michelelopsdev.agirebirth.engine.view

// La priorità di un oggetto che non l'ha fissata dipende dalla riga dei suoi piedi: più in basso
// sullo schermo vuol dire più vicino, quindi davanti. Le prime 48 righe valgono 4, poi una banda
// ogni 12 righe fino alla 14. È la tabella che AGI usa se il gioco non ne imposta un'altra.
object PriorityBands {
    const val FIRST_BAND_ROW = 48
    const val ROWS_PER_BAND = 12
    const val LOWEST_PRIORITY = 4

    fun priorityOf(row: Int): Int =
        if (row < FIRST_BAND_ROW) LOWEST_PRIORITY else (row - FIRST_BAND_ROW) / ROWS_PER_BAND + 5

    // La prima riga di una banda: serve per mettere in ordine gli oggetti con la priorità fissata.
    fun firstRowOf(priority: Int): Int = (priority - 5) * ROWS_PER_BAND + FIRST_BAND_ROW
}

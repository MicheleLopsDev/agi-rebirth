package io.github.michelelopsdev.agirebirth.engine.save

import io.github.michelelopsdev.agirebirth.engine.logic.GameState
import io.github.michelelopsdev.agirebirth.engine.view.GameScreen

// Una partita salvata: solo numeri e testi semplici, così chi la scrive su file sceglie il formato.
// Le logiche, i disegni e i menu non ci sono, perché stanno già nei file del gioco.
class SavedGame(
    val variables: List<Int>,
    // I numeri dei flag accesi.
    val flags: List<Int>,
    val strings: List<String>,
    val inventoryRooms: List<Int>,
    // I comandi che hanno disegnato la stanza (PictureHistory).
    val pictures: List<List<Int>>,
    // Gli oggetti animati per numero, con le loro proprietà per nome (SavedObject.kt).
    val objects: Map<Int, Map<String, Int>>,
    // I quattro bordi di block; null se non c'è.
    val block: List<Int>?,
    // Dove ricominciano le logiche che hanno usato set.scan.start.
    val startPositions: Map<Int, Int>,
    // Il resto, per nome: orizzonte, colori del testo, righe dello schermo…
    val settings: Map<String, Int>,
) {
    // Un file rovinato si ferma qui, prima di toccare la partita in corso.
    init {
        require(variables.size == GameState.COUNT) { "Variabili: ${variables.size}" }
        require(flags.all { it in 0 until GameState.COUNT }) { "Flag sconosciuto" }
        require(strings.size == GameState.STRING_COUNT) { "Stringhe: ${strings.size}" }
        require(objects.keys.all { it in 0 until GameScreen.OBJECT_COUNT }) { "Oggetto sconosciuto" }
        require(block == null || block.size == 4) { "Il blocco ha quattro bordi" }
    }
}

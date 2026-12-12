package io.github.michelelopsdev.agirebirth.engine.save

// I dodici posti per salvare, come nell'originale. Si contano da 0.
interface SaveSlots {
    // Una descrizione per posto; null se il posto è vuoto.
    fun descriptions(): List<String?>

    // false se non si riesce a scrivere.
    fun save(slot: Int, description: String, game: SavedGame): Boolean

    // null se il posto è vuoto o il file non si legge.
    fun load(slot: Int): SavedGame?

    companion object {
        const val COUNT = 12
    }
}

// Salvataggi che durano quanto il programma: per le prove.
class MemorySaveSlots : SaveSlots {
    private val saved = arrayOfNulls<Pair<String, SavedGame>>(SaveSlots.COUNT)

    override fun descriptions() = saved.map { it?.first }

    override fun save(slot: Int, description: String, game: SavedGame): Boolean {
        saved[slot] = description to game
        return true
    }

    override fun load(slot: Int) = saved[slot]?.second
}

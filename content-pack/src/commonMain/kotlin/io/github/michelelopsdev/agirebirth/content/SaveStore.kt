package io.github.michelelopsdev.agirebirth.content

import io.github.michelelopsdev.agirebirth.engine.save.SaveSlots
import io.github.michelelopsdev.agirebirth.engine.save.SavedGame
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

// I salvataggi di un gioco in <cartella dei dati>/saves/<gioco>/, un file JSON per posto: 1.json, 2.json…
// Stanno fuori dalla cartella del gioco, così reimportarlo non li cancella.
// La partita che si salva da sola è in auto.json, a parte dai dodici posti.
class SaveStore(dataFolder: String, private val game: SupportedGame) : SaveSlots {
    private val folder = "$dataFolder/saves/${game.id}"

    private fun path(slot: Int) = "$folder/${slot + 1}.json"

    override fun descriptions(): List<String?> = List(SaveSlots.COUNT) { slot ->
        // Un file che non si legge occupa comunque il suo posto: sopra ci si può salvare.
        if (fileExists(path(slot))) read(path(slot))?.description ?: UNREADABLE else null
    }

    override fun save(slot: Int, description: String, game: SavedGame) = write(path(slot), description, game)

    override fun load(slot: Int): SavedGame? = loadFrom(path(slot))

    private val automaticPath = "$folder/auto.json"

    val hasAutomatic: Boolean get() = fileExists(automaticPath)

    fun saveAutomatic(game: SavedGame) {
        write(automaticPath, description = "", game)
    }

    fun loadAutomatic(): SavedGame? = loadFrom(automaticPath)

    private fun write(path: String, description: String, game: SavedGame): Boolean {
        val file = SaveFile(
            this.game.id, this.game.interpreter, description, today(),
            game.variables, game.flags, game.strings, game.inventoryRooms, game.pictures,
            game.objects, game.block, game.startPositions, game.settings,
        )
        return runCatching { writeFile(path, Json.encodeToString(file).encodeToByteArray()) }.isSuccess
    }

    private fun loadFrom(path: String): SavedGame? = runCatching {
        read(path)?.let {
            SavedGame(
                it.variables, it.flags, it.strings, it.inventoryRooms, it.pictures,
                it.objects, it.block, it.startPositions, it.settings,
            )
        }
    }.getOrNull()

    // null se il file è rovinato o è di un altro gioco o di un'altra versione.
    private fun read(path: String): SaveFile? = runCatching {
        readFile(path)?.let { Json.decodeFromString<SaveFile>(it.decodeToString()) }
    }.getOrNull()?.takeIf { it.game == game.id && it.interpreter == game.interpreter }

    private companion object {
        const val UNREADABLE = "???"
    }
}

// Com'è fatto il file. Ripete SavedGame perché il motore non dipende da nessuna libreria.
@Serializable
private class SaveFile(
    val game: String,
    val interpreter: String,
    val description: String,
    val savedOn: String,
    val variables: List<Int>,
    val flags: List<Int>,
    val strings: List<String>,
    val inventoryRooms: List<Int>,
    val pictures: List<List<Int>>,
    val objects: Map<Int, Map<String, Int>>,
    val block: List<Int>?,
    val startPositions: Map<Int, Int>,
    val settings: Map<String, Int>,
)

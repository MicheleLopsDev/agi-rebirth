package io.github.michelelopsdev.agirebirth.engine.logic

import io.github.michelelopsdev.agirebirth.engine.screen.TextScreen
import io.github.michelelopsdev.agirebirth.engine.view.GameScreen
import io.github.michelelopsdev.agirebirth.engine.view.ViewResource

// Le cose che si hanno in tasca: l'elenco a schermo intero (status) e un oggetto visto da vicino
// con la sua descrizione (show.obj).
class InventoryScreen(
    private val state: GameState,
    private val keyboard: Keyboard,
    private val host: GameHost,
    private val texts: TextCommands,
    private val room: GameScreen,
    private val objectNames: List<String>,
    private val loadView: (Int) -> ViewResource,
    private val interpreterText: (String) -> String = { it },
) : CommandGroup {
    private class Entry(val number: Int, val name: String, val row: Int, val column: Int)

    // L'elenco, mentre si vede al posto della stanza; null quando è chiuso.
    var shown: TextScreen? = null
        private set

    override suspend fun execute(name: String, arguments: IntArray, logic: LogicCode): Boolean {
        when (name) {
            "status" -> showList()
            "show.obj" -> showCloseUp(arguments[0], logic)
            "show.obj.v" -> showCloseUp(state.variable(arguments[0]), logic)
            else -> return false
        }
        return true
    }

    private suspend fun showList() {
        val entries = carriedObjects()
        try {
            if (state.flag(GameState.CHOOSE_OBJECT_FLAG)) {
                state.setVariable(GameState.CHOSEN_OBJECT, choose(entries) ?: NO_OBJECT)
            } else {
                shown = draw(entries, selected = null)
                keyboard.waitForKey(host)
            }
        } finally {
            shown = null
        }
    }

    // Il numero dell'oggetto scelto, null con Esc. Si parte dall'ultimo scelto, se c'è ancora.
    private suspend fun choose(entries: List<Entry>): Int? {
        var selected = maxOf(0, entries.indexOfFirst { it.number == state.variable(GameState.CHOSEN_OBJECT) })
        while (true) {
            shown = draw(entries, selected)
            val step = when (keyboard.waitForKey(host)) {
                AgiKey.ENTER -> return entries[selected].number
                AgiKey.ESCAPE -> return null
                AgiKey.LEFT -> -1
                AgiKey.RIGHT -> 1
                AgiKey.UP -> -2
                AgiKey.DOWN -> 2
                else -> 0
            }
            if (selected + step in entries.indices) selected += step
        }
    }

    // Due oggetti per riga: uno a sinistra, l'altro allineato a destra.
    private fun carriedObjects(): List<Entry> {
        val carried = state.inventoryRooms.indices.filter { state.inventoryRoom(it) == GameState.CARRIED }
        if (carried.isEmpty()) {
            val nothing = interpreterText("nothing")
            return listOf(Entry(0, nothing, FIRST_ROW, centered(nothing)))
        }
        return carried.mapIndexed { index, number ->
            val name = objectNames.getOrElse(number) { "" }
            val column = if (index % 2 == 0) 1 else TextScreen.COLUMNS - 1 - name.length
            Entry(number, name, FIRST_ROW + index / 2, column)
        }
    }

    private fun draw(entries: List<Entry>, selected: Int?): TextScreen {
        val screen = TextScreen()
        screen.fill(0, 0, TextScreen.ROWS - 1, TextScreen.COLUMNS - 1, WHITE)
        writeCentered(screen, "You are carrying:", row = 0)
        for ((index, entry) in entries.withIndex()) {
            val inverted = index == selected
            screen.write(entry.name, entry.column, entry.row, if (inverted) WHITE else BLACK, if (inverted) BLACK else WHITE)
        }
        writeCentered(screen, if (selected == null) "Press a key to return to the game" else "Press ENTER to select, ESC to cancel", LAST_ROW)
        return screen
    }

    private fun writeCentered(screen: TextScreen, english: String, row: Int) {
        val text = interpreterText(english)
        screen.write(text, centered(text), row, BLACK, WHITE)
    }

    private fun centered(text: String) = (TextScreen.COLUMNS - text.length) / 2

    // Le immagini degli oggetti sono VIEW normali, con la descrizione dentro.
    private suspend fun showCloseUp(number: Int, logic: LogicCode) {
        val view = loadView(number)
        room.showCloseUp(view.loops.first().cels.first())
        texts.showMessage(texts.complete(logic, view.description.orEmpty()))
        room.refresh()
    }

    private companion object {
        const val NO_OBJECT = 255
        const val FIRST_ROW = 2
        const val LAST_ROW = 24
        const val BLACK = 0
        const val WHITE = 15
    }
}

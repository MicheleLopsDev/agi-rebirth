package io.github.michelelopsdev.agirebirth.engine.logic

import io.github.michelelopsdev.agirebirth.engine.save.SaveSlots

// save.game e restore.game, con la finestra per scegliere uno dei dodici posti.
class SaveCommands(
    private val state: GameState,
    private val keyboard: Keyboard,
    private val host: GameHost,
    private val texts: TextCommands,
    private val saver: GameSaver,
    private val slots: SaveSlots,
    private val interpreterText: (String) -> String = { it },
) : CommandGroup {
    // Si sta scrivendo la descrizione.
    var question: Question? = null
        private set
    private var lastSlot = 0

    override suspend fun execute(name: String, arguments: IntArray, logic: LogicCode): Boolean {
        if (name != "save.game") return false
        try {
            save()
        } finally {
            texts.closeWindow()
        }
        return true
    }

    private suspend fun save() {
        val descriptions = slots.descriptions()
        val slot = chooseSlot("Choose where to save your game.", "ENTER to save, ESC to cancel", descriptions) ?: return
        val description = askDescription(descriptions[slot].orEmpty()) ?: return
        val overwrites = descriptions[slot] != null
        if (overwrites && !confirm("Press ENTER to replace\nthe game saved there.\n\nPress ESC to keep it.")) return
        if (!slots.save(slot, description, saver.take())) say("The game could not be saved.")
    }

    // Dice se la partita è cambiata.
    suspend fun restore(): Boolean {
        val descriptions = slots.descriptions()
        if (descriptions.all { it == null }) {
            say("There are no saved games yet.")
            return false
        }
        try {
            val slot = chooseSlot("Choose the game to restore.", "ENTER to restore, ESC to cancel", descriptions, onlyUsed = true)
                ?: return false
            val saved = slots.load(slot)
            if (saved == null) {
                say("This saved game cannot be read.")
                return false
            }
            saver.putBack(saved)
            return true
        } finally {
            texts.closeWindow()
        }
    }

    // null con Esc. Si parte dall'ultimo posto usato, oppure dal primo che va bene.
    private suspend fun chooseSlot(title: String, help: String, descriptions: List<String?>, onlyUsed: Boolean = false): Int? {
        val allowed = descriptions.indices.filter { !onlyUsed || descriptions[it] != null }
        var position = maxOf(0, allowed.indexOf(lastSlot))
        while (true) {
            texts.showWindow(slotLines(interpreterText(title), interpreterText(help), descriptions, selected = allowed[position]))
            when (keyboard.waitForKey(host)) {
                AgiKey.ENTER -> return allowed[position].also { lastSlot = it }
                AgiKey.ESCAPE -> return null
                AgiKey.UP -> position = (position - 1).mod(allowed.size)
                AgiKey.DOWN -> position = (position + 1).mod(allowed.size)
                else -> Unit
            }
        }
    }

    private fun slotLines(title: String, help: String, descriptions: List<String?>, selected: Int): List<String> {
        val rows = descriptions.mapIndexed { index, description ->
            val arrow = if (index == selected) ">" else " "
            "$arrow${(index + 1).toString().padStart(2)}. ${description ?: "-"}".padEnd(WINDOW_WIDTH)
        }
        return listOf(title, "") + rows + listOf("", help)
    }

    // null con Esc. Chi non scrive niente trova i punti.
    private suspend fun askDescription(previous: String): String? {
        val line = InputLine().apply { replace(previous) }
        question = Question(interpreterText("Describe this game:"), proposed = previous)
        try {
            while (true) {
                texts.showWindow(listOf(interpreterText("Describe this game:"), "", (line.text + "_").padEnd(WINDOW_WIDTH)))
                when (val key = keyboard.waitForKey(host)) {
                    AgiKey.ENTER -> return line.text.trim().ifEmpty { interpreterText("Score:") + state.variable(GameState.SCORE) }
                    AgiKey.ESCAPE -> return null
                    else -> line.type(key, LONGEST_DESCRIPTION)
                }
            }
        } finally {
            question = null
        }
    }

    private suspend fun confirm(text: String) = texts.showMessage(interpreterText(text))

    private suspend fun say(text: String) {
        texts.showMessage(interpreterText(text))
    }

    private companion object {
        const val WINDOW_WIDTH = 35
        const val LONGEST_DESCRIPTION = 30
    }
}

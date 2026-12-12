package io.github.michelelopsdev.agirebirth.engine.logic

import io.github.michelelopsdev.agirebirth.engine.picture.PicturePlanes
import io.github.michelelopsdev.agirebirth.engine.screen.MessageWindow
import io.github.michelelopsdev.agirebirth.engine.screen.TextScreen
import io.github.michelelopsdev.agirebirth.engine.screen.messageWindow
import io.github.michelelopsdev.agirebirth.engine.text.MessageValues
import io.github.michelelopsdev.agirebirth.engine.text.completeMessage
import io.github.michelelopsdev.agirebirth.engine.text.wrapText

// I comandi che scrivono sullo schermo. print ferma il gioco finché chi gioca non ha letto.
class TextCommands(
    private val state: GameState,
    private val keyboard: Keyboard,
    private val host: GameHost,
    private val loadLogic: (Int) -> LogicCode,
    private val objectNames: List<String>,
    private val interpreterText: (String) -> String = { it },
) : CommandGroup {
    val screen = TextScreen()
    var window: MessageWindow? = null
        private set

    // La riga dello schermo da cui comincia la stanza: la decide configure.screen.
    var roomRow = 1
        private set
    // La riga in cui si scrivono i comandi.
    var inputRow = 23
        private set

    // Chiamata quando si torna alla stanza dal modo testo.
    var onGraphics: () -> Unit = {}
    private var foreground = WHITE
    private var background = BLACK
    private var textOnly = false

    override suspend fun execute(name: String, arguments: IntArray, logic: LogicCode): Boolean {
        fun a(index: Int) = arguments[index]
        fun v(index: Int) = state.variable(arguments[index])
        when (name) {
            "print" -> print(logic, a(0))
            "print.v" -> print(logic, v(0))
            "print.at" -> print(logic, a(0), row = a(1), column = a(2), width = a(3))
            "print.at.v" -> print(logic, v(0), row = a(1), column = a(2), width = a(3))
            "close.window" -> closeWindow()
            "display" -> display(logic, row = a(0), column = a(1), message = a(2))
            "display.v" -> display(logic, row = v(0), column = v(1), message = v(2))
            "clear.lines" -> clear(a(0), 0, maxOf(a(0), a(1)), TextScreen.COLUMNS - 1, a(2))
            "clear.text.rect" -> clear(a(0), a(1), a(2), a(3), a(4))
            "set.text.attribute" -> {
                foreground = a(0)
                background = a(1)
            }
            "text.screen" -> {
                textOnly = true
                screen.fill(0, 0, TextScreen.ROWS - 1, TextScreen.COLUMNS - 1, background)
            }
            "graphics" -> {
                textOnly = false
                screen.erase()
                onGraphics()
            }
            "configure.screen" -> {
                roomRow = a(0)
                inputRow = a(1)
            }
            "pause" -> showMessage(interpreterText("      Game paused.\nPress Enter to continue."))
            // Il gioco qui mostra la versione dell'interprete: la nostra si comporta come la 2.440.
            "version" -> showMessage(interpreterText("AGI Rebirth\nCompatible with AGI 2.440"))
            else -> return false
        }
        return true
    }

    // Mostra un messaggio dell'interprete e aspetta. Dice se chi gioca ha risposto con Invio e non con Esc.
    suspend fun showMessage(text: String): Boolean {
        window = messageWindow(wrapText(text, MessageWindow.DEFAULT_WIDTH))
        host.messageShown(text)
        val accepted = host.skipsMessages || keyboard.whileBlocked { waitUntilRead() }
        window = null
        return accepted
    }

    // Una finestra con righe già pronte. Non aspetta: ai tasti pensa chi la apre.
    fun showWindow(lines: List<String>) {
        window = messageWindow(lines)
    }

    fun closeWindow() {
        window = null
    }

    fun settings() = mapOf("roomRow" to roomRow, "inputRow" to inputRow, "foreground" to foreground, "background" to background)

    // Quello che era scritto sullo schermo non si salva: lo riscrive il gioco.
    fun restore(settings: Map<String, Int>) {
        roomRow = settings.getValue("roomRow")
        inputRow = settings.getValue("inputRow")
        foreground = settings.getValue("foreground")
        background = settings.getValue("background")
        textOnly = false
        screen.erase()
        closeWindow()
    }

    // La stanza nuova copre tutto quello che era scritto al suo posto.
    fun pictureShown() {
        closeWindow()
        state.setFlag(GameState.WINDOW_STAYS_OPEN_FLAG, false)
        screen.erase(roomRow, roomRow + PicturePlanes.HEIGHT / LETTER_HEIGHT - 1)
    }

    private suspend fun print(logic: LogicCode, message: Int, row: Int? = null, column: Int? = null, width: Int = 0) {
        val text = complete(logic, message) ?: return
        val lines = wrapText(text, if (width == 0) MessageWindow.DEFAULT_WIDTH else width)
        window = messageWindow(lines, row, column)
        host.messageShown(text)
        if (state.flag(GameState.WINDOW_STAYS_OPEN_FLAG)) {
            // La finestra resta aperta e il gioco va avanti: vale per un messaggio solo.
            state.setFlag(GameState.WINDOW_STAYS_OPEN_FLAG, false)
            return
        }
        // v21 conta i mezzi secondi dopo i quali la finestra si chiude da sola; 0 vuol dire mai.
        if (!host.skipsMessages) keyboard.whileBlocked { waitUntilRead(limit = state.variable(GameState.WINDOW_SECONDS) * 500) }
        window = null
        state.setVariable(GameState.WINDOW_SECONDS, 0)
    }

    // limit è in millesimi di secondo. Restituisce true con Invio, false con Esc o a tempo scaduto.
    private suspend fun waitUntilRead(limit: Int = 0): Boolean {
        var waited = 0
        while (limit == 0 || waited < limit) {
            val key = keyboard.take()
            if (key == AgiKey.ENTER) return true
            if (key == AgiKey.ESCAPE) return false
            if (key == null) {
                host.waitingForKey()
                waited += GameHost.KEY_WAIT_MILLISECONDS
            }
        }
        return false
    }

    private fun display(logic: LogicCode, row: Int, column: Int, message: Int) {
        val text = complete(logic, message) ?: return
        write(wrapText(text, TextScreen.COLUMNS).joinToString("\n"), row, column)
    }

    // Scrive con i colori scelti dal gioco. Con la stanza sullo schermo uno sfondo diverso dal nero
    // vuol dire sempre nero su bianco.
    fun write(text: String, row: Int, column: Int) {
        val inverted = !textOnly && background != BLACK
        screen.write(text, column, row, if (inverted) BLACK else foreground, if (inverted) WHITE else background)
    }

    fun clearRow(row: Int) = clear(row, 0, row, TextScreen.COLUMNS - 1, background)

    private fun clear(firstRow: Int, firstColumn: Int, lastRow: Int, lastColumn: Int, color: Int) =
        screen.fill(firstRow, firstColumn, lastRow, lastColumn, if (textOnly || color == BLACK) color else WHITE)

    fun complete(logic: LogicCode, message: Int): String? =
        logic.messages[message]?.let { complete(logic, it) }

    // Per i testi che non stanno tra i messaggi della logica, come le descrizioni degli oggetti.
    fun complete(logic: LogicCode, text: String): String = completeMessage(text, valuesFor(logic))

    private fun valuesFor(logic: LogicCode) = object : MessageValues {
        override fun variable(number: Int) = state.variable(number)
        override fun string(number: Int) = state.strings.getOrElse(number) { "" }
        override fun message(number: Int) = logic.messages[number]
        override fun globalMessage(number: Int) = loadLogic(0).messages[number]
        override fun playerWord(number: Int) = state.playerWords.getOrNull(number - 1)?.text
        override fun objectName(number: Int) = objectNames.getOrNull(number - 1)
    }

    private companion object {
        const val BLACK = 0
        const val WHITE = 15
        const val LETTER_HEIGHT = 8
    }
}

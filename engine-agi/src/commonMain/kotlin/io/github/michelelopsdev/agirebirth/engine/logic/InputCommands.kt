package io.github.michelelopsdev.agirebirth.engine.logic

import io.github.michelelopsdev.agirebirth.engine.screen.TextScreen
import io.github.michelelopsdev.agirebirth.engine.text.CommandTranslator
import io.github.michelelopsdev.agirebirth.engine.text.Vocabulary
import io.github.michelelopsdev.agirebirth.engine.text.parseSentence

// La riga dei comandi e le domande del gioco. Mentre si scrive un comando il gioco va avanti;
// con get.string e get.num invece si ferma ad aspettare la risposta.
class InputCommands(
    private val state: GameState,
    private val keyboard: Keyboard,
    private val host: GameHost,
    private val texts: TextCommands,
    private val vocabulary: Vocabulary,
    private val translator: CommandTranslator = CommandTranslator(),
) : CommandGroup {
    // Il giocatore può scrivere comandi: il gioco lo decide con accept.input e prevent.input.
    var enabled = false
        private set

    // La domanda a cui il gioco aspetta la risposta.
    var question: Question? = null
        private set

    private val line = InputLine()
    private var lastCommand = ""
    private var cursor = ""

    override suspend fun execute(name: String, arguments: IntArray, logic: LogicCode): Boolean {
        fun a(index: Int) = arguments[index]
        when (name) {
            "accept.input" -> {
                enabled = true
                redraw()
            }
            "prevent.input" -> {
                enabled = false
                texts.clearRow(texts.inputRow)
            }
            "cancel.line" -> {
                line.take()
                redraw()
            }
            // Riscrive quello che manca dell'ultimo comando, per correggerlo o ripeterlo.
            "echo.line" -> {
                if (line.text.length < lastCommand.length) line.replace(line.text + lastCommand.drop(line.text.length))
                redraw()
            }
            "set.cursor.char" -> cursor = logic.messages[a(0)].orEmpty().take(1)
            "get.string" -> {
                val question = texts.complete(logic, a(1)).orEmpty()
                state.strings[a(0)] = ask(question, row = a(2), column = a(3), maxLength = a(4))
            }
            "get.num" -> {
                val question = texts.complete(logic, a(0)).orEmpty()
                val answer = ask(question, texts.inputRow, column = 0, maxLength = LONGEST_NUMBER, digitsOnly = true)
                state.setVariable(a(1), answer.toIntOrNull() ?: 0)
                redraw()
            }
            "parse" -> submit(state.strings[a(0)])
            else -> return false
        }
        return true
    }

    // Un tasto per la riga dei comandi; Invio manda la frase al gioco.
    fun type(key: AgiKey) {
        if (!enabled) return
        if (key == AgiKey.ENTER) {
            if (line.text.isEmpty()) return
            lastCommand = line.take()
            submit(lastCommand)
        } else {
            line.type(key, maxLength = minOf(state.variable(GameState.MAX_INPUT), TextScreen.COLUMNS - prompt.length - 1))
        }
        redraw()
    }

    // Per ricominciare la partita.
    fun restart() {
        line.take()
        lastCommand = ""
    }

    fun restore(wasEnabled: Boolean) {
        restart()
        enabled = wasEnabled
        redraw()
    }

    fun redraw() {
        if (!enabled) return
        texts.clearRow(texts.inputRow)
        texts.write(prompt + line.text + cursor, texts.inputRow, column = 0)
    }

    // Il segno davanti al comando è la stringa 0.
    private val prompt get() = state.strings[0]

    private fun submit(sentence: String) {
        val command = translator.toEnglish(sentence)
        val parsed = parseSentence(command.english, vocabulary)
        state.playerWords = parsed.words.map { it.copy(text = command.written[it.text] ?: it.text) }
        parsed.unknownWord?.let { state.setVariable(GameState.UNKNOWN_WORD, it) }
        state.setFlag(GameState.PLAYER_COMMAND_FLAG, parsed.words.isNotEmpty())
        state.setFlag(GameState.SAID_ACCEPTED_FLAG, false)
    }

    // Invio conferma; con Esc la risposta è vuota.
    private suspend fun ask(question: String, row: Int, column: Int, maxLength: Int, digitsOnly: Boolean = false): String {
        val answer = InputLine()
        val room = maxOf(1, TextScreen.COLUMNS - column - question.length - 1)
        this.question = Question(question, digitsOnly)
        try {
            while (true) {
                texts.write(question + (answer.text + cursor).padEnd(minOf(maxLength, room) + 1), row, column)
                when (val key = keyboard.waitForKey(host)) {
                    AgiKey.ENTER -> return answer.text
                    AgiKey.ESCAPE -> return ""
                    else -> answer.type(key, minOf(maxLength, room), digitsOnly)
                }
            }
        } finally {
            this.question = null
        }
    }

    private companion object {
        const val LONGEST_NUMBER = 3
    }
}

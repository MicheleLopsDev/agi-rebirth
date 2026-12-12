package io.github.michelelopsdev.agirebirth.extractor

import io.github.michelelopsdev.agirebirth.engine.GameFiles
import io.github.michelelopsdev.agirebirth.engine.logic.AgiKey
import io.github.michelelopsdev.agirebirth.engine.logic.GameHost
import io.github.michelelopsdev.agirebirth.engine.logic.GameState
import io.github.michelelopsdev.agirebirth.engine.logic.Interpreter
import io.github.michelelopsdev.agirebirth.engine.logic.LogicCode
import io.github.michelelopsdev.agirebirth.engine.logic.newGame
import kotlinx.coroutines.runBlocking

// Fa girare il gioco senza finestra per un certo numero di cicli e racconta cosa succede:
// i cambi di stanza, le immagini disegnate e i messaggi. Restituisce le righe e l'interprete.
// keys sono i tasti da premere, con il ciclo in cui premerli.
fun runInConsole(
    files: GameFiles,
    cycles: Int,
    startRoom: Int? = null,
    keys: List<Pair<Int, AgiKey>> = emptyList(),
): Pair<List<String>, Interpreter> {
    val lines = mutableListOf<String>()
    var interpreter: Interpreter? = null
    val keysLeft = ArrayDeque(keys.sortedBy { it.first })
    fun cycle() = interpreter?.cycles ?: 0

    val host = object : GameHost {
        override fun command(name: String, arguments: IntArray, logic: LogicCode, state: GameState): Boolean {
            when (name) {
                "print", "print.at" -> lines.add("Ciclo ${cycle()}: messaggio \"${logic.messages[arguments[0]].orEmpty().replace("\n", " ")}\"")
                "print.v", "print.at.v" -> {
                    val number = state.variable(arguments[0])
                    lines.add("Ciclo ${cycle()}: messaggio \"${logic.messages[number].orEmpty().replace("\n", " ")}\"")
                }
                else -> return false
            }
            return true
        }

        // Senza finestra nessuno premerà un tasto: si usa il prossimo della lista, anche in anticipo.
        override suspend fun waitingForKey() {
            val next = keysLeft.removeFirstOrNull() ?: throw WaitingForKeyException()
            lines.add("Ciclo ${cycle()}: il gioco aspetta un tasto")
            interpreter?.pressKey(next.second)
        }

        override fun pictureLoaded(number: Int) {
            lines.add("Ciclo ${cycle()}: immagine $number")
        }

        override fun roomChanged(previous: Int, room: Int) {
            lines.add("Ciclo ${cycle()}: stanza $previous -> $room")
        }
    }
    interpreter = newGame(files, host, startRoom)
    runBlocking {
        for (cycle in 1..cycles) {
            while (keysLeft.firstOrNull()?.let { it.first <= cycle } == true) interpreter.pressKey(keysLeft.removeFirst().second)
            try {
                interpreter.cycle()
            } catch (_: WaitingForKeyException) {
                lines.add("Ciclo $cycle: il gioco aspetta un tasto e non ce ne sono altri")
                break
            }
        }
    }
    return lines to interpreter
}

private class WaitingForKeyException : Exception()

// "10:destra,30:invio,31:a" sono tre tasti nei cicli 10, 30 e 31. null se qualcosa non si capisce.
fun parseKeys(text: String): List<Pair<Int, AgiKey>>? = text.split(",").map { part ->
    val cycle = part.substringBefore(":").trim().toIntOrNull() ?: return null
    val name = part.substringAfter(":", "").trim().lowercase()
    val key = KEY_NAMES[name] ?: altKey(name) ?: name.singleOrNull()?.let { AgiKey(it.code) } ?: return null
    cycle to key
}

// "alt-x" e simili.
private fun altKey(name: String): AgiKey? =
    name.removePrefix("alt-").takeIf { it != name }?.singleOrNull()?.let { AgiKey.alt(it) }

private val KEY_NAMES = mapOf(
    "su" to AgiKey.UP,
    "destra" to AgiKey.RIGHT,
    "giu" to AgiKey.DOWN,
    "sinistra" to AgiKey.LEFT,
    "fermo" to AgiKey.STOP,
    "invio" to AgiKey.ENTER,
    "esc" to AgiKey.ESCAPE,
    "tab" to AgiKey.TAB,
    "spazio" to AgiKey(32),
) + (1..10).associate { "f$it" to AgiKey.function(it) }

package io.github.michelelopsdev.agirebirth.extractor

import io.github.michelelopsdev.agirebirth.engine.GameFiles
import io.github.michelelopsdev.agirebirth.engine.logic.AgiKey
import io.github.michelelopsdev.agirebirth.engine.logic.GameHost
import io.github.michelelopsdev.agirebirth.engine.logic.GameState
import io.github.michelelopsdev.agirebirth.engine.logic.Interpreter
import io.github.michelelopsdev.agirebirth.engine.logic.LogicCode
import io.github.michelelopsdev.agirebirth.engine.logic.readLogicCode
import io.github.michelelopsdev.agirebirth.engine.resources.AgiResources
import io.github.michelelopsdev.agirebirth.engine.text.readInventoryObjects
import io.github.michelelopsdev.agirebirth.engine.view.ViewResource
import io.github.michelelopsdev.agirebirth.engine.view.readView

// Fa girare il gioco senza finestra per un certo numero di cicli e racconta cosa succede:
// i cambi di stanza, le immagini disegnate e i messaggi. Restituisce le righe e l'interprete.
// keys sono i tasti da premere, con il ciclo in cui premerli.
fun runInConsole(
    files: GameFiles,
    cycles: Int,
    startRoom: Int? = null,
    keys: List<Pair<Int, AgiKey>> = emptyList(),
): Pair<List<String>, Interpreter> {
    val resources = AgiResources(files)
    val inventory = files.read("OBJECT")?.let { readInventoryObjects(it) }.orEmpty()
    val state = GameState(inventory.map { it.startRoom })
    val logics = mutableMapOf<Int, LogicCode>()
    val views = mutableMapOf<Int, ViewResource>()
    val lines = mutableListOf<String>()
    var interpreter: Interpreter? = null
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

        override fun roomChanged(previous: Int, room: Int) {
            lines.add("Ciclo ${cycle()}: stanza $previous -> $room")
        }
    }
    interpreter = Interpreter(
        state,
        loadLogic = { number -> logics.getOrPut(number) { readLogicCode(number, resources.logic(number)) } },
        host = host,
        loadPicture = { number ->
            lines.add("Ciclo ${cycle()}: immagine $number")
            resources.picture(number)
        },
        loadView = { number -> views.getOrPut(number) { readView(number, resources.view(number)) } },
        startRoom = startRoom,
    )
    for (cycle in 1..cycles) {
        keys.filter { it.first == cycle }.forEach { interpreter.pressKey(it.second) }
        interpreter.cycle()
    }
    return lines to interpreter
}

// "10:destra,30:invio,31:a" sono tre tasti nei cicli 10, 30 e 31. null se qualcosa non si capisce.
fun parseKeys(text: String): List<Pair<Int, AgiKey>>? = text.split(",").map { part ->
    val cycle = part.substringBefore(":").trim().toIntOrNull() ?: return null
    val name = part.substringAfter(":", "").trim().lowercase()
    val key = KEY_NAMES[name] ?: name.singleOrNull()?.let { AgiKey(it.code) } ?: return null
    cycle to key
}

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

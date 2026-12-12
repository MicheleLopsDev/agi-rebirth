package io.github.michelelopsdev.agirebirth.extractor

import io.github.michelelopsdev.agirebirth.engine.GameFiles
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
fun runInConsole(files: GameFiles, cycles: Int, startRoom: Int? = null): Pair<List<String>, Interpreter> {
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
    repeat(cycles) { interpreter.cycle() }
    return lines to interpreter
}

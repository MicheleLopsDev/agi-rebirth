package io.github.michelelopsdev.agirebirth.engine.logic

import kotlin.random.Random

// I comandi che cambiano solo lo stato del gioco: variabili, conti, flag, stringhe, inventario.
// I comandi che guidano l'esecuzione (call, new.room, return…) li fa LogicInterpreter.
class Commands(private val state: GameState, private val random: Random = Random.Default) {
    // Esegue il comando e dice se lo conosce. Quelli che non conosce ancora (grafica, suono, menu)
    // si saltano: i loro argomenti sono già stati letti.
    fun execute(name: String, arguments: IntArray, logic: LogicCode): Boolean {
        fun a(index: Int) = arguments[index]
        fun v(index: Int) = state.variable(arguments[index])
        fun setV(index: Int, value: Int) = state.setVariable(arguments[index], value)
        when (name) {
            // increment e decrement si fermano a 255 e a 0; gli altri conti girano a 8 bit.
            "increment" -> if (v(0) < 255) setV(0, v(0) + 1)
            "decrement" -> if (v(0) > 0) setV(0, v(0) - 1)
            "assignn" -> setV(0, a(1))
            "assignv" -> setV(0, v(1))
            "addn" -> setV(0, v(0) + a(1))
            "addv" -> setV(0, v(0) + v(1))
            "subn" -> setV(0, v(0) - a(1))
            "subv" -> setV(0, v(0) - v(1))
            "mul.n" -> setV(0, v(0) * a(1))
            "mul.v" -> setV(0, v(0) * v(1))
            // Dividere per zero nell'originale blocca il gioco: qui la variabile resta com'è.
            "div.n" -> if (a(1) != 0) setV(0, v(0) / a(1))
            "div.v" -> if (v(1) != 0) setV(0, v(0) / v(1))
            "lindirectv" -> state.setVariable(v(0), v(1))
            "lindirect" -> setV(0, state.variable(v(1)))
            "lindirectn" -> state.setVariable(v(0), a(1))
            "random" -> setV(2, a(0) + random.nextInt(maxOf(1, a(1) - a(0) + 1)))

            "set" -> state.setFlag(a(0), true)
            "reset" -> state.setFlag(a(0), false)
            "toggle" -> state.setFlag(a(0), !state.flag(a(0)))
            "set.v" -> state.setFlag(v(0), true)
            "reset.v" -> state.setFlag(v(0), false)
            "toggle.v" -> state.setFlag(v(0), !state.flag(v(0)))

            "set.string" -> state.strings[a(0)] = logic.messages[a(1)].orEmpty()

            // Il suono arriva alla fase 6: per ora finisce subito, così chi lo aspetta va avanti.
            "sound" -> state.setFlag(a(1), true)
            "stop.sound" -> Unit

            "set.key" -> state.keyControllers[AgiKey(a(0), a(1))] = a(2)

            "get" -> state.setInventoryRoom(a(0), GameState.CARRIED)
            "get.v" -> state.setInventoryRoom(v(0), GameState.CARRIED)
            "drop" -> state.setInventoryRoom(a(0), 0)
            "put" -> state.setInventoryRoom(a(0), v(1))
            "put.v" -> state.setInventoryRoom(v(0), v(1))
            "get.room.v" -> setV(1, state.inventoryRoom(v(0)))

            // Tutte le risorse sono già in memoria: caricarle o scaricarle non serve.
            "load.logics", "load.logics.v", "load.pic", "discard.pic", "load.view", "load.view.v",
            "discard.view", "discard.view.v", "load.sound", "discard.sound", "script.size",
            -> Unit

            else -> return false
        }
        return true
    }
}

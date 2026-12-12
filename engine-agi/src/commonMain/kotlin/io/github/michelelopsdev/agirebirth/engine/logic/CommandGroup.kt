package io.github.michelelopsdev.agirebirth.engine.logic

// Un gruppo di comandi che LogicInterpreter prova in ordine: execute dice se il comando era suo.
fun interface CommandGroup {
    suspend fun execute(name: String, arguments: IntArray, logic: LogicCode): Boolean
}

package io.github.michelelopsdev.agirebirth.engine.logic

import io.github.michelelopsdev.agirebirth.engine.toUnsigned

// I nomi da mostrare al posto dei numeri, se ci sono: le parole di ogni gruppo e gli oggetti dell'inventario.
class DisassemblyNames(
    val wordOfGroup: (Int) -> String? = { null },
    val inventoryName: (Int) -> String? = { null },
)

// Trasforma il codice di una logica in righe leggibili, con if, else e le parentesi graffe.
// Serve a capire il gioco e a controllare la tabella dei comandi: un numero di argomenti sbagliato
// rende illeggibile tutto quello che viene dopo, e prima o poi si trova un byte sconosciuto.
fun disassembleLogic(logic: LogicCode, names: DisassemblyNames = DisassemblyNames()): List<String> {
    val instructions = LogicDecoder(logic, names).decode()
    val elses = findElses(instructions)
    val labels = instructions.filterIsInstance<Instruction.Goto>()
        .filter { it.position !in elses }
        .map { it.target }
        .toSet()

    val lines = mutableListOf<String>()
    val blockEnds = ArrayDeque<Int>()
    fun indent() = "  ".repeat(blockEnds.size)
    for (instruction in instructions) {
        while (blockEnds.isNotEmpty() && blockEnds.last() <= instruction.position) {
            blockEnds.removeLast()
            lines.add(indent() + "}")
        }
        if (instruction.position in labels) lines.add("Etichetta${instruction.position}:")
        when (instruction) {
            is Instruction.If -> {
                lines.add(indent() + "if (${instruction.condition}) {")
                blockEnds.addLast(instruction.end)
            }
            is Instruction.Goto -> if (instruction.position in elses) {
                blockEnds.removeLast()
                lines.add(indent() + "} else {")
                blockEnds.addLast(instruction.target)
            } else {
                lines.add(indent() + "goto(Etichetta${instruction.target});")
            }
            is Instruction.Command -> lines.add(indent() + instruction.text + ";")
        }
    }
    while (blockEnds.isNotEmpty()) {
        blockEnds.removeLast()
        lines.add("  ".repeat(blockEnds.size) + "}")
    }
    return lines
}

private sealed interface Instruction {
    // La posizione nel codice: il primo byte dopo i 2 della lunghezza è 0.
    val position: Int

    class Command(override val position: Int, val text: String) : Instruction

    class If(override val position: Int, val condition: String, val end: Int) : Instruction

    class Goto(override val position: Int, val next: Int, val target: Int) : Instruction
}

// Un salto in avanti che sta proprio alla fine di un blocco if è il suo else.
private fun findElses(instructions: List<Instruction>): Set<Int> {
    val elses = mutableSetOf<Int>()
    val blockEnds = ArrayDeque<Int>()
    for (instruction in instructions) {
        while (blockEnds.isNotEmpty() && blockEnds.last() <= instruction.position) blockEnds.removeLast()
        when (instruction) {
            is Instruction.If -> blockEnds.addLast(instruction.end)
            is Instruction.Goto ->
                if (blockEnds.isNotEmpty() && instruction.next == blockEnds.last() &&
                    instruction.target > instruction.next
                ) {
                    elses.add(instruction.position)
                    blockEnds.removeLast()
                    blockEnds.addLast(instruction.target)
                }
            is Instruction.Command -> Unit
        }
    }
    return elses
}

private class LogicDecoder(private val logic: LogicCode, private val names: DisassemblyNames) {
    private val code = logic.code
    private var position = 0

    fun decode(): List<Instruction> {
        val instructions = mutableListOf<Instruction>()
        while (position < code.size) {
            val start = position
            val opcode = nextByte()
            instructions.add(
                when (opcode) {
                    0xFF -> readIf(start)
                    0xFE -> {
                        val offset = nextSignedWord()
                        Instruction.Goto(start, position, position + offset)
                    }
                    else -> {
                        val command = CommandTable.command(opcode) ?: unknown("comando", opcode, start)
                        Instruction.Command(start, command.name + "(" + readArguments(command.arguments) + ")")
                    }
                },
            )
        }
        return instructions
    }

    private fun readIf(start: Int): Instruction.If {
        val tests = mutableListOf<String>()
        var orGroup: MutableList<String>? = null
        var negate = false
        while (true) {
            val byte = nextByte()
            when (byte) {
                0xFF -> break
                0xFD -> negate = !negate
                0xFC -> if (orGroup == null) {
                    orGroup = mutableListOf()
                } else {
                    tests.add("(" + orGroup.joinToString(" || ") + ")")
                    orGroup = null
                }
                else -> {
                    val test = (if (negate) "!" else "") + readTest(byte, position - 1)
                    negate = false
                    if (orGroup != null) orGroup.add(test) else tests.add(test)
                }
            }
        }
        val skip = nextWord()
        return Instruction.If(start, tests.joinToString(" && "), position + skip)
    }

    private fun readTest(code: Int, start: Int): String {
        if (code == CommandTable.SAID) {
            val count = nextByte()
            val words = List(count) {
                val group = nextWord()
                names.wordOfGroup(group)?.let { "\"$it\"" } ?: group.toString()
            }
            return "said(" + words.joinToString(", ") + ")"
        }
        val test = CommandTable.condition(code) ?: unknown("test", code, start)
        return test.name + "(" + readArguments(test.arguments) + ")"
    }

    private fun readArguments(types: String): String = types.map { type ->
        val value = nextByte()
        when (type) {
            'v' -> "v$value"
            'f' -> "f$value"
            'o' -> "o$value"
            's' -> "s$value"
            'i' -> names.inventoryName(value)?.let { "\"$it\"" } ?: "i$value"
            'm' -> logic.messages[value]?.let { quote(it) } ?: "m$value"
            else -> value.toString()
        }
    }.joinToString(", ")

    private fun quote(text: String) = "\"" + text.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n") + "\""

    private fun nextByte(): Int {
        if (position >= code.size) throw LogicException("La logica ${logic.number} finisce a metà di un comando")
        return code[position++].toUnsigned()
    }

    private fun nextWord(): Int = nextByte() or (nextByte() shl 8)

    private fun nextSignedWord(): Int = nextWord().toShort().toInt()

    private fun unknown(kind: String, code: Int, start: Int): Nothing =
        throw LogicException("Nella logica ${logic.number}, posizione $start: $kind sconosciuto 0x${code.toString(16).uppercase()}")
}

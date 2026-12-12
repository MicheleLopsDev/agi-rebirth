package io.github.michelelopsdev.agirebirth.engine.logic

// Valuta i test di un if, dal byte dopo il primo FF fino al secondo FF compreso.
// FD nega il test che segue; FC apre e chiude un gruppo "oppure"; fuori dai gruppi i test valgono
// tutti insieme. Si leggono sempre tutti i test, anche quando il risultato è già deciso, così il
// lettore arriva comunque alla fine della condizione.
class ConditionEvaluator(
    private val state: GameState,
    // Il parser arriva nella fase 5: fino ad allora nessuna frase è stata detta.
    private val said: (words: List<Int>) -> Boolean = { false },
    // have.key può aspettare: chi gioca deve avere il tempo di premere un tasto.
    private val hasKey: suspend () -> Boolean = { state.variable(GameState.KEY_PRESSED) != 0 },
    // I test sugli oggetti animati (posn, obj.in.box…) li fa ObjectCommands.
    private val objectTest: (name: String, arguments: IntArray) -> Boolean = { _, _ -> false },
) {
    suspend fun evaluate(reader: CodeReader): Boolean {
        var result = true
        var orGroup: Boolean? = null
        var negate = false
        while (true) {
            when (val byte = reader.nextByte()) {
                0xFF -> return result
                0xFD -> negate = !negate
                0xFC -> if (orGroup == null) {
                    orGroup = false
                } else {
                    result = result && orGroup
                    orGroup = null
                }
                else -> {
                    val value = test(byte, reader) != negate
                    negate = false
                    if (orGroup != null) orGroup = orGroup || value else result = result && value
                }
            }
        }
    }

    private suspend fun test(code: Int, reader: CodeReader): Boolean {
        if (code == CommandTable.SAID) {
            val count = reader.nextByte()
            return said(List(count) { reader.nextWord() })
        }
        val test = CommandTable.condition(code)
            ?: throw LogicException("Nella logica ${reader.logic.number}, posizione ${reader.position - 1}: test sconosciuto 0x${code.toString(16).uppercase()}")
        val arguments = reader.nextBytes(test.arguments.length)
        fun v(index: Int) = state.variable(arguments[index])
        return when (test.name) {
            "equaln" -> v(0) == arguments[1]
            "equalv" -> v(0) == v(1)
            "lessn" -> v(0) < arguments[1]
            "lessv" -> v(0) < v(1)
            "greatern" -> v(0) > arguments[1]
            "greaterv" -> v(0) > v(1)
            "isset" -> state.flag(arguments[0])
            "issetv" -> state.flag(v(0))
            "has" -> state.inventoryRoom(arguments[0]) == GameState.CARRIED
            "obj.in.room" -> state.inventoryRoom(arguments[0]) == v(1)
            "controller" -> state.controllers[arguments[0]]
            "have.key" -> hasKey()
            "compare.strings" -> sameText(state.strings[arguments[0]], state.strings[arguments[1]])
            else -> objectTest(test.name, arguments)
        }
    }
}

// Come l'interprete originale, compare.strings non guarda maiuscole, spazi e punteggiatura.
private fun sameText(first: String, second: String): Boolean {
    fun clean(text: String) = text.filterNot { it in " \t.,;:'!-" }.lowercase()
    return clean(first) == clean(second)
}

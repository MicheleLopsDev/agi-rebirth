package io.github.michelelopsdev.agirebirth.engine.logic

// Come finisce l'esecuzione di una logica.
sealed interface RunResult {
    data object Finished : RunResult

    data class NewRoom(val room: Int) : RunResult

    data object Quit : RunResult

    data object Restart : RunResult

    data object Restored : RunResult
}

// Esegue una logica e quelle che chiama. Si ferma alla fine, a return, a new.room, a quit, a
// restart.game o a una partita ripresa: gli ultimi quattro fermano anche tutte le logiche che stavano aspettando.
class LogicInterpreter(
    private val state: GameState,
    private val loadLogic: (Int) -> LogicCode,
    private val commands: Commands = Commands(state),
    private val conditions: ConditionEvaluator = ConditionEvaluator(state),
    private val host: GameHost = object : GameHost {},
    private val moreCommands: List<CommandGroup> = emptyList(),
    // Fa una domanda a chi gioca e dice se ha risposto con Invio.
    private val confirm: suspend (String) -> Boolean = { true },
    // restore.game: dice se la partita è cambiata.
    private val restoreGame: suspend () -> Boolean = { false },
) {
    // I comandi saltati perché non ancora supportati, con quante volte.
    val skipped = mutableMapOf<String, Int>()

    // Dove ricomincia una logica che ha chiesto di non ripartire dall'inizio con set.scan.start.
    val startPositions = mutableMapOf<Int, Int>()

    fun forgetStartPositions() = startPositions.clear()

    suspend fun run(number: Int, depth: Int = 0): RunResult {
        if (depth > MAX_DEPTH) throw LogicException("Troppe logiche una dentro l'altra (logica $number)")
        val reader = CodeReader(loadLogic(number))
        reader.position = startPositions[number] ?: 0
        while (!reader.atEnd) {
            val start = reader.position
            when (val opcode = reader.nextByte()) {
                0xFF -> {
                    val condition = conditions.evaluate(reader)
                    val skip = reader.nextWord()
                    if (!condition) reader.position += skip
                }
                0xFE -> {
                    val offset = reader.nextSignedWord()
                    reader.position += offset
                }
                else -> {
                    val command = CommandTable.command(opcode)
                        ?: throw LogicException("Nella logica $number, posizione $start: comando sconosciuto 0x${opcode.toString(16).uppercase()}")
                    val arguments = reader.nextBytes(command.arguments.length)
                    if (command.name == "set.scan.start") startPositions[number] = reader.position
                    if (command.name == "reset.scan.start") startPositions.remove(number)
                    val result = flow(command.name, arguments, reader.logic, depth)
                    if (result != null) return result
                }
            }
        }
        return RunResult.Finished
    }

    // I comandi che cambiano il percorso dell'esecuzione. null vuol dire "si continua".
    private suspend fun flow(name: String, arguments: IntArray, logic: LogicCode, depth: Int): RunResult? {
        when (name) {
            "set.scan.start", "reset.scan.start" -> return null
            "return" -> return RunResult.Finished
            "new.room" -> return RunResult.NewRoom(arguments[0])
            "new.room.v" -> return RunResult.NewRoom(state.variable(arguments[0]))
            // quit(1) esce senza chiedere.
            "quit" -> {
                val sure = arguments[0] == 1 || confirm("Press ENTER to quit.\nPress ESC to keep playing.")
                return if (sure) RunResult.Quit else null
            }
            "restart.game" -> {
                val sure = state.flag(GameState.RESTART_WITHOUT_ASKING_FLAG) ||
                    confirm("Press ENTER to restart\nthe game.\n\nPress ESC to continue\nthis game.")
                return if (sure) RunResult.Restart else null
            }
            "restore.game" -> return if (restoreGame()) RunResult.Restored else null
            "call", "call.v" -> {
                val number = if (name == "call") arguments[0] else state.variable(arguments[0])
                val result = run(number, depth + 1)
                return if (result == RunResult.Finished) null else result
            }
        }
        val done = commands.execute(name, arguments, logic) ||
            moreCommands.any { it.execute(name, arguments, logic) } ||
            host.command(name, arguments, logic, state)
        if (!done) {
            skipped[name] = (skipped[name] ?: 0) + 1
        }
        return null
    }

    private companion object {
        // L'originale non ha un limite, ma una logica che chiama sé stessa per sempre è un errore.
        const val MAX_DEPTH = 64
    }
}

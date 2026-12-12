package io.github.michelelopsdev.agirebirth.engine.logic

// Il ciclo del gioco, per ora senza grafica né tastiera: a ogni ciclo esegue la logica 0, che chiama
// le altre. Quando una logica cambia stanza, prepara la stanza nuova e il ciclo dopo riparte da capo.
class Interpreter(
    val state: GameState,
    loadLogic: (Int) -> LogicCode,
    private val host: GameHost = object : GameHost {},
) {
    private val logics = LogicInterpreter(state, loadLogic, host = host)
    var cycles = 0
        private set
    var quit = false
        private set

    val skipped: Map<String, Int> get() = logics.skipped

    init {
        // I valori che l'interprete originale mette all'avvio: un PC con scheda EGA, il suono acceso,
        // 41 caratteri per la riga dei comandi. Si comincia come se si entrasse nella stanza 0.
        state.setVariable(GameState.COMPUTER, 0)
        state.setVariable(GameState.MONITOR, MONITOR_EGA)
        state.setVariable(GameState.MAX_INPUT, 41)
        state.setFlag(GameState.SOUND_ON_FLAG, true)
        state.setFlag(GameState.NEW_ROOM_FLAG, true)
    }

    fun cycle() {
        if (quit) return
        cycles++
        when (val result = logics.run(0)) {
            is RunResult.NewRoom -> enterRoom(result.room)
            RunResult.Quit -> quit = true
            RunResult.Finished -> {
                // Questi valori valgono un ciclo solo: dopo la logica 0 si azzerano.
                state.setFlag(GameState.NEW_ROOM_FLAG, false)
                state.setFlag(GameState.PLAYER_COMMAND_FLAG, false)
                state.setFlag(GameState.SAID_ACCEPTED_FLAG, false)
                state.setVariable(GameState.KEY_PRESSED, 0)
                state.setVariable(GameState.UNKNOWN_WORD, 0)
            }
        }
    }

    // Come l'originale: la stanza di prima va in v1, quella nuova in v0, si azzerano i bordi toccati
    // e la parola sconosciuta, e il flag 5 dice alle logiche che la stanza è appena cominciata.
    private fun enterRoom(room: Int) {
        val previous = state.variable(GameState.ROOM)
        state.setVariable(GameState.PREVIOUS_ROOM, previous)
        state.setVariable(GameState.ROOM, room)
        state.setVariable(GameState.OBJECT_EDGE_NUMBER, 0)
        state.setVariable(GameState.OBJECT_EDGE, 0)
        state.setVariable(GameState.UNKNOWN_WORD, 0)
        state.setVariable(GameState.EGO_EDGE, 0)
        state.setFlag(GameState.NEW_ROOM_FLAG, true)
        host.roomChanged(previous, room)
    }

    private companion object {
        const val MONITOR_EGA = 3
    }
}

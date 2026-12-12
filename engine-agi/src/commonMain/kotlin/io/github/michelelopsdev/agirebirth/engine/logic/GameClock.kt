package io.github.michelelopsdev.agirebirth.engine.logic

// L'orologio del gioco: secondi, minuti, ore e giorni nelle variabili da 11 a 14.
// Il tempo lo fa passare il ciclo, così in prova il gioco può correre senza perdere colpi.
class GameClock(private val state: GameState) {
    private var milliseconds = 0

    fun advance(elapsed: Int) {
        milliseconds += elapsed
        while (milliseconds >= 1000) {
            milliseconds -= 1000
            addSecond()
        }
    }

    private fun addSecond() {
        if (!increase(GameState.CLOCK_SECONDS, 60)) return
        if (!increase(GameState.CLOCK_MINUTES, 60)) return
        if (!increase(GameState.CLOCK_HOURS, 24)) return
        state.setVariable(GameState.CLOCK_DAYS, state.variable(GameState.CLOCK_DAYS) + 1)
    }

    // Dice se il valore è arrivato al limite ed è ripartito da 0.
    private fun increase(variable: Int, limit: Int): Boolean {
        val next = state.variable(variable) + 1
        state.setVariable(variable, if (next >= limit) 0 else next)
        return next >= limit
    }
}

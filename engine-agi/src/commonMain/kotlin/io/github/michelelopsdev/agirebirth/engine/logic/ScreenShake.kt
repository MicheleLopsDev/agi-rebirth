package io.github.michelelopsdev.agirebirth.engine.logic

// shake.screen: lo schermo si sposta in basso a destra e torna indietro, 4 volte per ogni scossa.
// Intanto il gioco resta fermo.
class ScreenShake(private val host: GameHost) : CommandGroup {
    // Lo schermo in questo momento si vede spostato.
    var moved = false
        private set

    override suspend fun execute(name: String, arguments: IntArray, logic: LogicCode): Boolean {
        if (name != "shake.screen") return false
        try {
            repeat(arguments[0] * 4) {
                moved = true
                host.pause(STEP_MILLISECONDS)
                moved = false
                host.pause(STEP_MILLISECONDS)
            }
        } finally {
            moved = false
        }
        return true
    }

    private companion object {
        const val STEP_MILLISECONDS = 66
    }
}

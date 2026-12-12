package io.github.michelelopsdev.agirebirth.engine.logic

import io.github.michelelopsdev.agirebirth.engine.view.GameScreen
import io.github.michelelopsdev.agirebirth.engine.view.MotionKind

// Un tasto come lo vede un PC del 1987: il carattere oppure, per i tasti senza carattere, il codice.
data class AgiKey(val character: Int, val code: Int = 0) {
    companion object {
        val ENTER = AgiKey(13)
        val ESCAPE = AgiKey(27)
        val TAB = AgiKey(9)
        val BACKSPACE = AgiKey(8)
        val UP = AgiKey(0, 72)
        val UP_RIGHT = AgiKey(0, 73)
        val RIGHT = AgiKey(0, 77)
        val DOWN_RIGHT = AgiKey(0, 81)
        val DOWN = AgiKey(0, 80)
        val DOWN_LEFT = AgiKey(0, 79)
        val LEFT = AgiKey(0, 75)
        val UP_LEFT = AgiKey(0, 71)
        val STOP = AgiKey(0, 76)

        // Sul telefono: il dito si è alzato dalla croce e Larry si ferma. Non è un tasto vero:
        // chi aspetta un tasto qualsiasi continua ad aspettare.
        val RELEASED = AgiKey(0, -1)

        // Nei menu gli stessi tasti delle direzioni in diagonale hanno il loro nome.
        val PAGE_UP = UP_RIGHT
        val PAGE_DOWN = DOWN_RIGHT
        val HOME = UP_LEFT
        val END = DOWN_LEFT

        // F1 è il 59, F10 il 68.
        fun function(number: Int) = AgiKey(0, 58 + number)

        // Alt e una lettera: il codice è il posto del tasto sulla tastiera americana. null se non è una lettera.
        fun alt(letter: Char): AgiKey? {
            for ((firstCode, row) in LETTER_ROWS) {
                val place = row.indexOf(letter.lowercaseChar())
                if (place >= 0) return AgiKey(0, firstCode + place)
            }
            return null
        }

        private val LETTER_ROWS = listOf(16 to "qwertyuiop", 30 to "asdfghjkl", 44 to "zxcvbnm")
    }
}

// Tiene i tasti premuti e ne dà uno per ciclo al gioco: prima ai comandi di set.key,
// poi alle direzioni di Larry; gli altri finiscono in v19 e nella riga dei comandi.
class Keyboard(private val state: GameState, private val screen: GameScreen, private val motion: Motion) {
    private val waiting = ArrayDeque<AgiKey>()

    fun press(key: AgiKey) = waiting.addLast(key)

    // Le prove di have.key senza tasto, dall'inizio del ciclo o dall'ultimo tasto: dalla seconda in poi è un giro di attesa.
    private var emptyChecks = 0

    // have.key. Molte logiche lo chiedono una volta per ciclo e vanno avanti; altre girano finché non
    // arriva un tasto, e allora si prende qualsiasi tasto, anche una freccia.
    suspend fun hasKey(wait: suspend () -> Unit): Boolean {
        if (state.variable(GameState.KEY_PRESSED) != 0) return true
        emptyChecks++
        if (emptyChecks == 1) return false
        val key = take()
        if (key == null) {
            wait()
            return false
        }
        emptyChecks = 0
        state.setVariable(GameState.KEY_PRESSED, if (key.character != 0) key.character else key.code)
        return true
    }

    // Il prossimo tasto, qualunque sia; null se non ce ne sono.
    fun take(): AgiKey? {
        while (waiting.firstOrNull() == AgiKey.RELEASED) {
            waiting.removeFirst()
            turnEgo(0)
        }
        return waiting.removeFirstOrNull()
    }

    // Il gioco è fermo ad aspettare che si chiuda un messaggio, un menu o un elenco.
    var blocked = false
        private set

    suspend fun <T> whileBlocked(wait: suspend () -> T): T {
        blocked = true
        try {
            return wait()
        } finally {
            blocked = false
        }
    }

    // Ferma il gioco finché non arriva un tasto.
    suspend fun waitForKey(host: GameHost): AgiKey = whileBlocked {
        var key = take()
        while (key == null) {
            host.waitingForKey()
            key = take()
        }
        key
    }

    fun startCycle() {
        emptyChecks = 0
    }

    // Restituisce il tasto se è finito in v19; null se non c'era o se il gioco l'ha già usato.
    fun readNext(): AgiKey? {
        val key = waiting.removeFirstOrNull() ?: return null
        val controller = state.keyControllers[key]
        val direction = DIRECTIONS[key]
        when {
            controller != null -> state.controllers[controller] = true
            direction != null -> turnEgo(direction)
            else -> {
                state.setVariable(GameState.KEY_PRESSED, key.character)
                return key
            }
        }
        return null
    }

    // Premere di nuovo la direzione in cui Larry sta andando lo ferma.
    private fun turnEgo(direction: Int) {
        val ego = screen.objects[GameScreen.EGO]
        state.setVariable(GameState.EGO_DIRECTION, if (direction == ego.direction) 0 else direction)
        if (motion.playerControl) ego.motionKind = MotionKind.NORMAL
    }

    private companion object {
        val DIRECTIONS = mapOf(
            AgiKey.STOP to 0, AgiKey.RELEASED to 0, AgiKey.UP to 1, AgiKey.UP_RIGHT to 2, AgiKey.RIGHT to 3, AgiKey.DOWN_RIGHT to 4,
            AgiKey.DOWN to 5, AgiKey.DOWN_LEFT to 6, AgiKey.LEFT to 7, AgiKey.UP_LEFT to 8,
        )
    }
}

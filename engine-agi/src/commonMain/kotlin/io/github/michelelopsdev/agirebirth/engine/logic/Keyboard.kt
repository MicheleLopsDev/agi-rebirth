package io.github.michelelopsdev.agirebirth.engine.logic

import io.github.michelelopsdev.agirebirth.engine.view.GameScreen
import io.github.michelelopsdev.agirebirth.engine.view.MotionKind

// Un tasto come lo vede un PC del 1987: il carattere oppure, per i tasti senza carattere, il codice.
data class AgiKey(val character: Int, val code: Int = 0) {
    companion object {
        val ENTER = AgiKey(13)
        val ESCAPE = AgiKey(27)
        val TAB = AgiKey(9)
        val UP = AgiKey(0, 72)
        val UP_RIGHT = AgiKey(0, 73)
        val RIGHT = AgiKey(0, 77)
        val DOWN_RIGHT = AgiKey(0, 81)
        val DOWN = AgiKey(0, 80)
        val DOWN_LEFT = AgiKey(0, 79)
        val LEFT = AgiKey(0, 75)
        val UP_LEFT = AgiKey(0, 71)
        val STOP = AgiKey(0, 76)

        // F1 è il 59, F10 il 68.
        fun function(number: Int) = AgiKey(0, 58 + number)
    }
}

// Tiene i tasti premuti e ne dà uno per ciclo al gioco: prima ai comandi di set.key,
// poi alle direzioni di Larry; gli altri finiscono in v19.
class Keyboard(private val state: GameState, private val screen: GameScreen, private val motion: Motion) {
    private val waiting = ArrayDeque<AgiKey>()

    fun press(key: AgiKey) = waiting.addLast(key)

    fun readNext() {
        val key = waiting.removeFirstOrNull() ?: return
        val controller = state.keyControllers[key]
        val direction = DIRECTIONS[key]
        when {
            controller != null -> state.controllers[controller] = true
            direction != null -> turnEgo(direction)
            else -> state.setVariable(GameState.KEY_PRESSED, key.character)
        }
    }

    // Premere di nuovo la direzione in cui Larry sta andando lo ferma.
    private fun turnEgo(direction: Int) {
        val ego = screen.objects[GameScreen.EGO]
        state.setVariable(GameState.EGO_DIRECTION, if (direction == ego.direction) 0 else direction)
        if (motion.playerControl) ego.motionKind = MotionKind.NORMAL
    }

    private companion object {
        val DIRECTIONS = mapOf(
            AgiKey.STOP to 0, AgiKey.UP to 1, AgiKey.UP_RIGHT to 2, AgiKey.RIGHT to 3, AgiKey.DOWN_RIGHT to 4,
            AgiKey.DOWN to 5, AgiKey.DOWN_LEFT to 6, AgiKey.LEFT to 7, AgiKey.UP_LEFT to 8,
        )
    }
}

package io.github.michelelopsdev.agirebirth.engine.logic

import io.github.michelelopsdev.agirebirth.engine.screen.TextScreen

// La riga in alto: punti e suono, nero su bianco. Si riscrive solo quando cambia qualcosa, perché
// il gioco può scriverci sopra: l'orologio di Larry sta lì.
class StatusLine(
    private val state: GameState,
    private val screen: TextScreen,
    private val interpreterText: (String) -> String = { it },
) : CommandGroup {
    var visible = false
        private set
    private var shown = ""

    override suspend fun execute(name: String, arguments: IntArray, logic: LogicCode): Boolean {
        when (name) {
            "status.line.on" -> visible = true
            "status.line.off" -> visible = false
            else -> return false
        }
        redraw()
        return true
    }

    fun restore(wasVisible: Boolean) {
        visible = wasVisible
        redraw()
    }

    fun refresh() {
        if (visible && text() != shown) redraw()
    }

    fun redraw() {
        val color = if (visible) WHITE else BLACK
        screen.fill(ROW, 0, ROW, TextScreen.COLUMNS - 1, color)
        if (!visible) return
        shown = text()
        screen.write(shown, column = 0, row = ROW, foreground = BLACK, background = WHITE)
    }

    private fun text(): String {
        val points = "${state.variable(GameState.SCORE)} ${interpreterText("of")} ${state.variable(GameState.MAX_SCORE)}"
        val sound = interpreterText(if (state.flag(GameState.SOUND_ON_FLAG)) "on" else "off")
        return " ${interpreterText("Score:")}$points".padEnd(SOUND_COLUMN) + interpreterText("Sound:") + sound
    }

    private companion object {
        const val ROW = 0
        const val SOUND_COLUMN = 30
        const val BLACK = 0
        const val WHITE = 15
    }
}

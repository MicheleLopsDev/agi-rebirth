package io.github.michelelopsdev.agirebirth.engine.logic

// Quello che l'interprete chiede fuori dalle logiche: disegnare, scrivere, suonare.
// Riceve i comandi che Commands e ObjectCommands non conoscono e dice se li ha fatti; quelli che restano
// si saltano e si contano. Ci sono la versione da console di --run e quella della finestra.
interface GameHost {
    fun command(name: String, arguments: IntArray, logic: LogicCode, state: GameState): Boolean = false

    // Il gioco gira a vuoto aspettando un tasto: qui si lascia passare un attimo.
    suspend fun waitingForKey() = Unit

    fun pictureLoaded(number: Int) = Unit

    // Chiamata a ogni cambio di stanza, dopo che v0 e v1 sono già cambiate.
    fun roomChanged(previous: Int, room: Int) = Unit
}

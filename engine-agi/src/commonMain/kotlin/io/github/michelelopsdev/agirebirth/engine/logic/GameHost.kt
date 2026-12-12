package io.github.michelelopsdev.agirebirth.engine.logic

import io.github.michelelopsdev.agirebirth.engine.sound.SoundResource

// Quello che l'interprete chiede fuori dalle logiche: disegnare, scrivere, suonare.
// Riceve i comandi che nessuno conosce e dice se li ha fatti; quelli che restano
// si saltano e si contano. Ci sono la versione da console di --run e quella della finestra.
interface GameHost {
    fun command(name: String, arguments: IntArray, logic: LogicCode, state: GameState): Boolean = false

    // Il gioco aspetta un tasto: qui si lascia passare un attimo, lungo KEY_WAIT_MILLISECONDS.
    suspend fun waitingForKey() = Unit

    // Il gioco resta fermo per un po' con lo schermo com'è adesso.
    suspend fun pause(milliseconds: Int) = Unit

    // Un messaggio è comparso, con i codici già sostituiti.
    fun messageShown(text: String) = Unit

    // Per far girare il gioco senza nessuno davanti: i messaggi si chiudono da soli.
    val skipsMessages: Boolean get() = false

    fun pictureLoaded(number: Int) = Unit

    // Chiamata a ogni cambio di stanza, dopo che v0 e v1 sono già cambiate.
    fun roomChanged(previous: Int, room: Int) = Unit

    // Fa partire un suono e torna subito. Quando finisce lo sa già l'interprete.
    fun playSound(sound: SoundResource) = Unit

    fun stopSound() = Unit

    companion object {
        const val KEY_WAIT_MILLISECONDS = 50
    }
}

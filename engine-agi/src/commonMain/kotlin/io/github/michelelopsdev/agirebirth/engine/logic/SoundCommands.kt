package io.github.michelelopsdev.agirebirth.engine.logic

import io.github.michelelopsdev.agirebirth.engine.sound.SoundMixer
import io.github.michelelopsdev.agirebirth.engine.sound.SoundResource

// sound e stop.sound: un suono alla volta, con un flag che si accende quando finisce o viene fermato.
// La durata la conta l'interprete e non le casse: così il gioco va avanti uguale anche dove è muto.
class SoundCommands(
    private val state: GameState,
    private val host: GameHost,
    private val loadSound: (Int) -> SoundResource,
) : CommandGroup {
    // null quando non suona niente.
    var endFlag: Int? = null
        private set
    private var millisecondsLeft = 0

    override suspend fun execute(name: String, arguments: IntArray, logic: LogicCode): Boolean {
        when (name) {
            "sound" -> start(arguments[0], arguments[1])
            "stop.sound" -> stop()
            else -> return false
        }
        return true
    }

    private fun start(number: Int, flag: Int) {
        stop()
        // Con il suono spento è come se fosse già finito.
        if (!state.flag(GameState.SOUND_ON_FLAG)) {
            state.setFlag(flag, true)
            return
        }
        val sound = loadSound(number)
        state.setFlag(flag, false)
        endFlag = flag
        millisecondsLeft = sound.ticks * 1000 / SoundMixer.TICKS_PER_SECOND
        host.playSound(sound)
    }

    fun stop() {
        if (endFlag == null) return
        host.stopSound()
        finish()
    }

    // Il tempo passa anche mentre il gioco aspetta un tasto: la musica continua sotto i messaggi.
    fun advance(milliseconds: Int) {
        if (endFlag == null) return
        if (!state.flag(GameState.SOUND_ON_FLAG)) return stop()
        millisecondsLeft -= milliseconds
        if (millisecondsLeft <= 0) finish()
    }

    private fun finish() {
        endFlag?.let { state.setFlag(it, true) }
        endFlag = null
    }
}

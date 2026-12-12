package io.github.michelelopsdev.agirebirth.engine.sound

// Le casse: ogni piattaforma ha le sue. Si sente un suono alla volta e play non aspetta la fine.
interface SoundOutput {
    fun play(sound: SoundResource)

    fun stop()
}

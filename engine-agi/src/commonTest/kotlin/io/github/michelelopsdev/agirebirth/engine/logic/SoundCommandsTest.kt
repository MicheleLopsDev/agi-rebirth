package io.github.michelelopsdev.agirebirth.engine.logic

import io.github.michelelopsdev.agirebirth.engine.sound.SoundNote
import io.github.michelelopsdev.agirebirth.engine.sound.SoundResource
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.coroutines.runBlocking

class SoundCommandsTest {
    private val state = GameState().apply { setFlag(GameState.SOUND_ON_FLAG, true) }
    private val heard = mutableListOf<String>()
    private val host = object : GameHost {
        override fun playSound(sound: SoundResource) {
            heard.add("suona ${sound.number}")
        }

        override fun stopSound() {
            heard.add("fermo")
        }
    }

    // Ogni suono dura un secondo.
    private fun oneSecond(number: Int) =
        SoundResource(number, listOf(listOf(SoundNote(60, 254, 0)), emptyList(), emptyList(), emptyList()))

    private val sounds = SoundCommands(state, host, ::oneSecond)

    private fun execute(name: String, vararg arguments: Int) =
        runBlocking { sounds.execute(name, arguments, LogicCode(0, ByteArray(0), emptyMap())) }

    @Test
    fun `il flag si spegne all'inizio e si accende alla fine`() {
        state.setFlag(40, true)
        assertTrue(execute("sound", 7, 40))
        assertFalse(state.flag(40))
        sounds.advance(999)
        assertFalse(state.flag(40))
        sounds.advance(1)
        assertTrue(state.flag(40))
        assertEquals(listOf("suona 7"), heard)
    }

    @Test
    fun `un suono nuovo ferma quello di prima e accende il suo flag`() {
        execute("sound", 7, 40)
        execute("sound", 8, 52)
        assertTrue(state.flag(40))
        assertFalse(state.flag(52))
        assertEquals(listOf("suona 7", "fermo", "suona 8"), heard)
    }

    @Test
    fun `stop sound accende il flag, e senza suoni non fa nulla`() {
        assertTrue(execute("stop.sound"))
        assertEquals(emptyList(), heard)
        execute("sound", 7, 40)
        execute("stop.sound")
        assertTrue(state.flag(40))
        assertEquals(listOf("suona 7", "fermo"), heard)
    }

    @Test
    fun `con il suono spento finisce subito in silenzio`() {
        state.setFlag(GameState.SOUND_ON_FLAG, false)
        execute("sound", 7, 40)
        assertTrue(state.flag(40))
        assertEquals(emptyList(), heard)
    }

    @Test
    fun `spegnere il suono ferma quello che sta suonando`() {
        execute("sound", 7, 40)
        state.setFlag(GameState.SOUND_ON_FLAG, false)
        sounds.advance(50)
        assertTrue(state.flag(40))
        assertEquals(listOf("suona 7", "fermo"), heard)
    }
}

package io.github.michelelopsdev.agirebirth.content

import kotlin.test.Test
import kotlin.test.assertEquals

class SupportedGameTest {
    @Test
    fun `supported-games json ha Larry con 9 file`() {
        val larry = loadSupportedGames().single { it.id == "lsl1" }
        assertEquals("2.440", larry.interpreter)
        assertEquals(
            listOf("logdir", "picdir", "viewdir", "snddir", "object", "words.tok", "vol.0", "vol.1", "vol.2"),
            larry.checkedFiles.map { it.name },
        )
    }

    @Test
    fun `legge un gioco scritto in JSON`() {
        val json = """
            {"games": [{"id": "prova", "title": "Prova", "interpreter": "2.440", "language": "en",
             "checkedFiles": [{"name": "logdir", "size": 3, "sha256": "aa"}]}]}
        """
        val game = parseSupportedGames(json).single()
        assertEquals("prova", game.id)
        assertEquals(3, game.checkedFiles.single().size)
    }
}

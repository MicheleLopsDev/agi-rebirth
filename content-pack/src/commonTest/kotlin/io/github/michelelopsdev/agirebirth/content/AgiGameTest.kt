package io.github.michelelopsdev.agirebirth.content

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class AgiGameTest {
    private val games = loadAgiGames()

    @Test
    fun `ci sono i 14 giochi AGI, in ordine di uscita`() {
        assertEquals(14, games.map { it.id }.toSet().size)
        assertEquals(games.map { it.year }.sorted(), games.map { it.year })
    }

    @Test
    fun `ogni gioco supportato è nell'elenco con lo stesso titolo`() {
        for (game in loadSupportedGames()) assertTrue(games.any { it.id == game.id && it.title == game.title }, game.id)
    }
}

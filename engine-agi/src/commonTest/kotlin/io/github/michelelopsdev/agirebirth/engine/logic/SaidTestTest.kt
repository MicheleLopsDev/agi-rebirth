package io.github.michelelopsdev.agirebirth.engine.logic

import io.github.michelelopsdev.agirebirth.engine.text.PlayerWord
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class SaidTestTest {
    @Test
    fun `le parole devono essere tutte e sole quelle attese`() {
        assertTrue(sameWords(listOf(2, 20), listOf(2, 20)))
        assertFalse(sameWords(listOf(2), listOf(2, 20)))
        assertFalse(sameWords(listOf(2, 20), listOf(2)))
        assertFalse(sameWords(listOf(2, 21), listOf(2, 20)))
    }

    @Test
    fun `1 vale per qualsiasi parola e 9999 per il resto, anche vuoto`() {
        assertTrue(sameWords(listOf(2, 1), listOf(2, 20)))
        assertFalse(sameWords(listOf(2, 1), listOf(2)))
        assertTrue(sameWords(listOf(2, 9999), listOf(2)))
        assertTrue(sameWords(listOf(2, 9999), listOf(2, 20, 30)))
    }

    @Test
    fun `risponde una logica sola per frase`() {
        val state = GameState()
        val said = SaidTest(state)
        state.playerWords = listOf(PlayerWord("look", 2))
        assertFalse(said.matches(listOf(2)))
        state.setFlag(GameState.PLAYER_COMMAND_FLAG, true)
        assertTrue(said.matches(listOf(2)))
        assertFalse(said.matches(listOf(2)))
    }
}

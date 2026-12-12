package io.github.michelelopsdev.agirebirth.engine.logic

import io.github.michelelopsdev.agirebirth.engine.text.Vocabulary

// Il test said: la frase del giocatore è quella che la logica si aspetta? Risponde di sì una volta sola
// per frase: il flag 4 dice alle altre logiche che qualcuno ha già risposto.
class SaidTest(private val state: GameState) {
    fun matches(expected: List<Int>): Boolean {
        if (!state.flag(GameState.PLAYER_COMMAND_FLAG) || state.flag(GameState.SAID_ACCEPTED_FLAG)) return false
        val accepted = sameWords(expected, state.playerWords.map { it.group })
        if (accepted) state.setFlag(GameState.SAID_ACCEPTED_FLAG, true)
        return accepted
    }
}

internal fun sameWords(expected: List<Int>, written: List<Int>): Boolean {
    for ((index, group) in expected.withIndex()) {
        if (group == Vocabulary.REST_OF_LINE_GROUP) return true
        if (index >= written.size) return false
        if (group != Vocabulary.ANY_WORD_GROUP && group != written[index]) return false
    }
    return written.size == expected.size
}

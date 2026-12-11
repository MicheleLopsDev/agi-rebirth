package io.github.michelelopsdev.agirebirth.content

import io.github.michelelopsdev.agirebirth.engine.GameFiles

sealed interface VerificationResult {
    data class Recognized(val game: SupportedGame) : VerificationResult

    data class MissingFiles(val game: SupportedGame, val names: List<String>) : VerificationResult

    data class DifferentFiles(val game: SupportedGame, val names: List<String>) : VerificationResult

    // C'è logdir ma nessun file coincide con un gioco supportato: è un altro gioco AGI.
    data object UnsupportedGame : VerificationResult

    // Manca logdir: la cartella scelta non è quella di un gioco AGI.
    data object NotAnAgiGame : VerificationResult
}

// Controlla che i file scelti dall'utente siano un gioco supportato.
// I file in più (l'interprete originale, i .ovl, i salvataggi) si ignorano.
class GameVerifier(private val games: List<SupportedGame>) {
    fun verify(files: GameFiles): VerificationResult {
        if (!files.has("logdir")) return VerificationResult.NotAnAgiGame

        // Per dire cosa manca o cosa è diverso si sceglie il gioco con più file uguali.
        val closest = games.maxByOrNull { game -> game.checkedFiles.count { isSame(it, files) } }
        if (closest == null || closest.checkedFiles.none { isSame(it, files) }) {
            return VerificationResult.UnsupportedGame
        }

        val missing = closest.checkedFiles.map { it.name }.filterNot { files.has(it) }
        if (missing.isNotEmpty()) return VerificationResult.MissingFiles(closest, missing)

        val different = closest.checkedFiles.filterNot { isSame(it, files) }.map { it.name }
        if (different.isNotEmpty()) return VerificationResult.DifferentFiles(closest, different)

        return VerificationResult.Recognized(closest)
    }

    private fun isSame(expected: CheckedFile, files: GameFiles): Boolean {
        val content = files.read(expected.name) ?: return false
        return content.size == expected.size && sha256Hex(content) == expected.sha256
    }
}

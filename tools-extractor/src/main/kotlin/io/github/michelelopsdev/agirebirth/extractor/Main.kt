package io.github.michelelopsdev.agirebirth.extractor

import io.github.michelelopsdev.agirebirth.content.GameVerifier
import io.github.michelelopsdev.agirebirth.content.VerificationResult
import io.github.michelelopsdev.agirebirth.content.loadSupportedGames
import io.github.michelelopsdev.agirebirth.content.readGameFolder
import java.io.File
import kotlin.system.exitProcess

fun main(arguments: Array<String>) {
    val command = arguments.getOrNull(0)
    val folder = arguments.getOrNull(1)?.let { File(it) }
    when {
        command == "--verify" && folder != null -> verify(folder)
        command == "--hashes" && folder != null -> println(hashesJson(readGameFolder(folder)))
        else -> {
            println("AGI Rebirth, strumenti per il PC.")
            println("  --verify <cartella>   dice se la cartella contiene un gioco supportato")
            println("  --hashes <cartella>   stampa i file dei dati AGI nel formato di supported-games.json")
            exitProcess(1)
        }
    }
}

private fun verify(folder: File) {
    val result = GameVerifier(loadSupportedGames()).verify(readGameFolder(folder))
    println(
        when (result) {
            is VerificationResult.Recognized -> "Riconosciuto: ${result.game.title} (AGI ${result.game.interpreter})"
            VerificationResult.NotAnAgiGame -> "Non è un gioco AGI: manca logdir"
            VerificationResult.UnsupportedGame -> "Gioco AGI non ancora supportato: usa --hashes per aggiungerlo"
            is VerificationResult.MissingFiles -> "Mancano: ${result.names.joinToString(", ")}"
            is VerificationResult.DifferentFiles -> "Diversi da ${result.game.title}: ${result.names.joinToString(", ")}"
        },
    )
    if (result !is VerificationResult.Recognized) exitProcess(2)
}

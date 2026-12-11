package io.github.michelelopsdev.agirebirth.extractor

import io.github.michelelopsdev.agirebirth.content.GameVerifier
import io.github.michelelopsdev.agirebirth.content.VerificationResult
import io.github.michelelopsdev.agirebirth.content.buildCatalog
import io.github.michelelopsdev.agirebirth.content.catalogToJson
import io.github.michelelopsdev.agirebirth.content.loadSupportedGames
import io.github.michelelopsdev.agirebirth.content.readGameFolder
import io.github.michelelopsdev.agirebirth.engine.text.StringKind
import io.github.michelelopsdev.agirebirth.engine.text.extractGameStrings
import io.github.michelelopsdev.agirebirth.engine.text.readVocabulary
import java.io.File
import kotlin.system.exitProcess

fun main(arguments: Array<String>) {
    val command = arguments.getOrNull(0)
    val folder = arguments.getOrNull(1)?.let { File(it) }
    when {
        command == "--verify" && folder != null -> verify(folder)
        command == "--hashes" && folder != null -> println(hashesJson(readGameFolder(folder)))
        command == "--strings" && folder != null && arguments.size == 3 -> extractStrings(folder, File(arguments[2]))
        command == "--words" && folder != null -> printWords(folder)
        else -> {
            println("AGI Rebirth, strumenti per il PC.")
            println("  --verify <cartella>   dice se la cartella contiene un gioco supportato")
            println("  --hashes <cartella>   stampa i file dei dati AGI nel formato di supported-games.json")
            println("  --strings <cartella> <strings_en.json>   estrae tutti i testi del gioco")
            println("  --words <cartella>    stampa il vocabolario per gruppi di sinonimi")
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

private fun extractStrings(folder: File, output: File) {
    val files = readGameFolder(folder)
    val result = GameVerifier(loadSupportedGames()).verify(files)
    if (result !is VerificationResult.Recognized) {
        println("La cartella non contiene un gioco supportato: prova --verify")
        exitProcess(2)
    }
    val strings = extractGameStrings(files)
    output.absoluteFile.parentFile.mkdirs()
    output.writeText(catalogToJson(buildCatalog(result.game, strings)) + "\n", Charsets.UTF_8)
    val messages = strings.count { it.kind == StringKind.MESSAGE }
    val objects = strings.count { it.kind == StringKind.OBJECT }
    println("Scritti ${strings.size} testi in ${output.path}: $messages messaggi e $objects nomi di oggetti")
}

private fun printWords(folder: File) {
    val words = readGameFolder(folder).read("words.tok")
    if (words == null) {
        println("Non trovo words.tok in questa cartella")
        exitProcess(2)
    }
    println(formatVocabulary(readVocabulary(words)))
}

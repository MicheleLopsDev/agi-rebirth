package io.github.michelelopsdev.agirebirth.extractor

import io.github.michelelopsdev.agirebirth.content.GameVerifier
import io.github.michelelopsdev.agirebirth.content.VerificationResult
import io.github.michelelopsdev.agirebirth.content.buildCatalog
import io.github.michelelopsdev.agirebirth.content.catalogToJson
import io.github.michelelopsdev.agirebirth.content.loadSupportedGames
import io.github.michelelopsdev.agirebirth.content.parseCatalog
import io.github.michelelopsdev.agirebirth.content.readGameFolder
import io.github.michelelopsdev.agirebirth.engine.picture.renderPicture
import io.github.michelelopsdev.agirebirth.engine.resources.AgiResources
import io.github.michelelopsdev.agirebirth.engine.resources.ResourceType
import io.github.michelelopsdev.agirebirth.engine.text.StringKind
import io.github.michelelopsdev.agirebirth.engine.text.extractGameStrings
import io.github.michelelopsdev.agirebirth.engine.text.readVocabulary
import java.io.File
import javax.imageio.ImageIO
import kotlin.system.exitProcess

fun main(arguments: Array<String>) {
    val command = arguments.getOrNull(0)
    val folder = arguments.getOrNull(1)?.let { File(it) }
    when {
        command == "--verify" && folder != null -> verify(folder)
        command == "--hashes" && folder != null -> println(hashesJson(readGameFolder(folder)))
        command == "--strings" && folder != null && arguments.size == 3 -> extractStrings(folder, File(arguments[2]))
        command == "--words" && folder != null -> printWords(folder)
        command == "--picture" && folder != null && arguments.size == 4 -> savePicture(folder, arguments[2], File(arguments[3]))
        command == "--export-csv" && arguments.size == 3 -> exportSheet(File(arguments[1]), File(arguments[2]))
        command == "--import-csv" && arguments.size == 5 ->
            importSheet(File(arguments[1]), File(arguments[2]), arguments[3], File(arguments[4]))
        else -> {
            println("AGI Rebirth, strumenti per il PC.")
            println("  --verify <cartella>   dice se la cartella contiene un gioco supportato")
            println("  --hashes <cartella>   stampa i file dei dati AGI nel formato di supported-games.json")
            println("  --strings <cartella> <strings_en.json>   estrae tutti i testi del gioco")
            println("  --words <cartella>    stampa il vocabolario per gruppi di sinonimi")
            println("  --picture <cartella> <numero|tutte> <png o cartella>   disegna un'immagine PIC in PNG")
            println("  --export-csv <strings_en.json> <foglio.csv>   crea il foglio di traduzione")
            println("  --import-csv <strings_en.json> <foglio.csv> <lingua> <strings_xx.json>   rilegge il foglio tradotto")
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

private fun exportSheet(catalogFile: File, output: File) {
    val catalog = parseCatalog(readExisting(catalogFile))
    output.absoluteFile.parentFile.mkdirs()
    output.bufferedWriter(Charsets.UTF_8).use { writeSheet(catalog, it) }
    println("Foglio con ${catalog.strings.size} testi: ${output.path}")
}

private fun importSheet(catalogFile: File, sheet: File, language: String, output: File) {
    val original = parseCatalog(readExisting(catalogFile))
    // Excel salva il CSV con un segno di codifica (BOM) all'inizio, che rovinerebbe il nome della prima colonna.
    val text = readExisting(sheet).removePrefix("\uFEFF")
    val result = readSheet(original, text.reader(), language)
    output.absoluteFile.parentFile.mkdirs()
    output.writeText(catalogToJson(result.catalog) + "\n", Charsets.UTF_8)
    println("Tradotti e rivisti: ${result.translated}")
    println("Solo bozza:         ${result.fromDraft}")
    println("Ancora in inglese:  ${result.missing}")
    println("Scritto ${output.path}")
}

private fun readExisting(file: File): String {
    if (!file.isFile) {
        println("File non trovato: ${file.path}")
        exitProcess(1)
    }
    return file.readText(Charsets.UTF_8)
}

// "tutte" salva ogni immagine nella cartella data, con il nome pic-<numero>.png.
private fun savePicture(folder: File, which: String, output: File) {
    val resources = AgiResources(readGameFolder(folder))
    if (which == "tutte") {
        output.mkdirs()
        val numbers = resources.numbers(ResourceType.PICTURE)
        for (number in numbers) {
            val image = picturePlanesImage(renderPicture(resources.picture(number)))
            ImageIO.write(image, "png", File(output, "pic-%03d.png".format(number)))
        }
        println("Salvate ${numbers.size} immagini in ${output.path}")
        return
    }
    val number = which.toIntOrNull()
    if (number == null || !resources.has(ResourceType.PICTURE, number)) {
        println("Non c'è l'immagine $which. Le immagini sono: ${resources.numbers(ResourceType.PICTURE).joinToString(", ")}")
        exitProcess(2)
    }
    output.absoluteFile.parentFile.mkdirs()
    ImageIO.write(picturePlanesImage(renderPicture(resources.picture(number))), "png", output)
    println("Salvata l'immagine $number in ${output.path}")
}

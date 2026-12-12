package io.github.michelelopsdev.agirebirth.extractor

import io.github.michelelopsdev.agirebirth.content.GameVerifier
import io.github.michelelopsdev.agirebirth.content.TranslationIndex
import io.github.michelelopsdev.agirebirth.content.VerificationResult
import io.github.michelelopsdev.agirebirth.content.buildCatalog
import io.github.michelelopsdev.agirebirth.content.catalogToJson
import io.github.michelelopsdev.agirebirth.content.loadSupportedGames
import io.github.michelelopsdev.agirebirth.content.parseCatalog
import io.github.michelelopsdev.agirebirth.content.parseTranslationIndex
import io.github.michelelopsdev.agirebirth.content.readGameFolder
import io.github.michelelopsdev.agirebirth.content.translationFor
import io.github.michelelopsdev.agirebirth.content.translationIndexToJson
import io.github.michelelopsdev.agirebirth.engine.GameFiles
import io.github.michelelopsdev.agirebirth.engine.logic.DisassemblyNames
import io.github.michelelopsdev.agirebirth.engine.logic.disassembleLogic
import io.github.michelelopsdev.agirebirth.engine.logic.readLogicCode
import io.github.michelelopsdev.agirebirth.engine.picture.renderPicture
import io.github.michelelopsdev.agirebirth.engine.resources.AgiResources
import io.github.michelelopsdev.agirebirth.engine.resources.ResourceType
import io.github.michelelopsdev.agirebirth.engine.screen.TextScreen
import io.github.michelelopsdev.agirebirth.engine.sound.readSound
import io.github.michelelopsdev.agirebirth.engine.text.StringKind
import io.github.michelelopsdev.agirebirth.engine.text.Translation
import io.github.michelelopsdev.agirebirth.engine.text.extractGameStrings
import io.github.michelelopsdev.agirebirth.engine.text.readInventoryObjects
import io.github.michelelopsdev.agirebirth.engine.text.readVocabulary
import io.github.michelelopsdev.agirebirth.engine.view.readView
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
        command == "--logic" && folder != null && arguments.size in 3..4 ->
            saveLogic(folder, arguments[2], arguments.getOrNull(3)?.let { File(it) })
        command == "--run" && folder != null && arguments.size >= 3 ->
            runGame(folder, arguments[2], arguments.drop(3))
        command == "--picture" && folder != null && arguments.size == 4 -> savePicture(folder, arguments[2], File(arguments[3]))
        command == "--view" && folder != null && arguments.size == 4 -> saveView(folder, arguments[2], File(arguments[3]))
        command == "--sound" && folder != null && arguments.size == 4 -> saveSound(folder, arguments[2], File(arguments[3]))
        command == "--export-csv" && arguments.size == 3 -> exportSheet(File(arguments[1]), File(arguments[2]))
        command == "--import-csv" && arguments.size == 5 ->
            importSheet(File(arguments[1]), File(arguments[2]), arguments[3], File(arguments[4]))
        command == "--pack" && arguments.size == 6 ->
            createPack(File(arguments[1]), arguments[2], arguments[3], contact = arguments[4], output = File(arguments[5]))
        command == "--index" && arguments.size == 5 ->
            updateIndex(File(arguments[1]), File(arguments[2]), url = arguments[3], languageName = arguments[4])
        else -> {
            println("AGI Rebirth, strumenti per il PC.")
            println("  --verify <cartella>   dice se la cartella contiene un gioco supportato")
            println("  --hashes <cartella>   stampa i file dei dati AGI nel formato di supported-games.json")
            println("  --strings <cartella> <strings_en.json>   estrae tutti i testi del gioco")
            println("  --words <cartella>    stampa il vocabolario per gruppi di sinonimi")
            println("  --logic <cartella> <numero|tutte> [<file o cartella>]   la logica in forma leggibile")
            println("  --run <cartella> <cicli> [<png>] [--stanza <numero>] [--tasti <ciclo:tasto,…>] [--scrivi \"<ciclo:frase;…>\"] [--traduzione <strings_xx.json>]   fa girare il gioco senza finestra, racconta cosa succede e salva lo schermo finale")
            println("  --picture <cartella> <numero|tutte> <png o cartella>   disegna un'immagine PIC in PNG")
            println("  --view <cartella> <numero|tutte> <png o cartella>   tutti i cel di una VIEW in PNG, un loop per riga")
            println("  --sound <cartella> <numero|tutti> <wav o cartella>   un suono in WAV, da ascoltare")
            println("  --export-csv <strings_en.json> <foglio.csv>   crea il foglio di traduzione")
            println("  --import-csv <strings_en.json> <foglio.csv> <lingua> <strings_xx.json>   rilegge il foglio tradotto")
            println("  --pack <strings_xx.json> <versione> <autori> <email> <zip>   crea il pacchetto di una traduzione; gli autori si separano con la virgola")
            println("  --index <index.json> <zip> <indirizzo dello zip> <nome della lingua>   aggiunge il pacchetto all'indice da pubblicare")
            exitProcess(1)
        }
    }
}

private fun updateIndex(indexFile: File, pack: File, url: String, languageName: String) {
    val old = if (indexFile.isFile) parseTranslationIndex(indexFile.readText(Charsets.UTF_8)) else TranslationIndex(emptyList())
    val index = addToIndex(old, pack.readBytes(), url, languageName)
    if (index == null) {
        println("Non è un pacchetto di traduzione: ${pack.path}")
        exitProcess(2)
    }
    indexFile.writeText(translationIndexToJson(index) + "\n", Charsets.UTF_8)
    println("Indice aggiornato: ${indexFile.path}")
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
    val descriptions = strings.count { it.kind == StringKind.VIEW }
    println("Scritti ${strings.size} testi in ${output.path}: $messages messaggi, $objects nomi di oggetti e $descriptions descrizioni")
}

private fun readTranslation(files: GameFiles, file: File): Translation {
    val result = GameVerifier(loadSupportedGames()).verify(files)
    val game = (result as? VerificationResult.Recognized)?.game
    val translation = game?.let { translationFor(it, parseCatalog(readExisting(file))) }
    if (translation == null) {
        println("La traduzione non è per questo gioco: ${file.path}")
        exitProcess(2)
    }
    return translation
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

private fun createPack(stringsFile: File, version: String, authors: String, contact: String, output: File) {
    val catalog = parseCatalog(readExisting(stringsFile))
    val number = version.toIntOrNull()
    if (number == null || number < 1) {
        println("La versione deve essere un numero intero da 1 in su, non $version")
        exitProcess(2)
    }
    buildPack(catalog, number, authors.split(",").map { it.trim() }, contact, output)
    println("Creato ${output.path}: ${catalog.strings.size} testi, lingua ${catalog.language}, versione $number")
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

// "tutte" salva ogni VIEW nella cartella data, con il nome view-<numero>.png.
private fun saveView(folder: File, which: String, output: File) {
    val resources = AgiResources(readGameFolder(folder))
    fun image(number: Int) = viewImage(readView(number, resources.view(number)))
    if (which == "tutte") {
        output.mkdirs()
        val numbers = resources.numbers(ResourceType.VIEW)
        for (number in numbers) ImageIO.write(image(number), "png", File(output, "view-%03d.png".format(number)))
        println("Salvate ${numbers.size} VIEW in ${output.path}")
        return
    }
    val number = which.toIntOrNull()
    if (number == null || !resources.has(ResourceType.VIEW, number)) {
        println("Non c'è la VIEW $which. Le VIEW sono: ${resources.numbers(ResourceType.VIEW).joinToString(", ")}")
        exitProcess(2)
    }
    output.absoluteFile.parentFile.mkdirs()
    ImageIO.write(image(number), "png", output)
    println("Salvata la VIEW $number in ${output.path}")
}

// "tutti" salva ogni suono nella cartella data, con il nome sound-<numero>.wav.
private fun saveSound(folder: File, which: String, output: File) {
    val resources = AgiResources(readGameFolder(folder))
    if (which == "tutti") {
        output.mkdirs()
        val numbers = resources.numbers(ResourceType.SOUND)
        for (number in numbers) saveWav(readSound(number, resources.sound(number)), File(output, "sound-%03d.wav".format(number)))
        println("Salvati ${numbers.size} suoni in ${output.path}")
        return
    }
    val number = which.toIntOrNull()
    if (number == null || !resources.has(ResourceType.SOUND, number)) {
        println("Non c'è il suono $which. I suoni sono: ${resources.numbers(ResourceType.SOUND).joinToString(", ")}")
        exitProcess(2)
    }
    output.absoluteFile.parentFile.mkdirs()
    saveWav(readSound(number, resources.sound(number)), output)
    println("Salvato il suono $number in ${output.path}")
}

// Con un numero scrive la logica sullo schermo o nel file dato; con "tutte" un file per logica nella cartella.
private fun saveLogic(folder: File, which: String, output: File?) {
    val files = readGameFolder(folder)
    val resources = AgiResources(files)
    val vocabulary = files.read("WORDS.TOK")?.let { readVocabulary(it) }
    val inventory = files.read("OBJECT")?.let { readInventoryObjects(it) }.orEmpty()
    val names = DisassemblyNames(
        wordOfGroup = { group -> vocabulary?.wordsOf(group)?.firstOrNull() },
        inventoryName = { number -> inventory.getOrNull(number)?.name },
    )
    fun text(number: Int) = disassembleLogic(readLogicCode(number, resources.logic(number)), names).joinToString("\n", postfix = "\n")

    if (which == "tutte") {
        val target = output ?: File("logic")
        target.mkdirs()
        val numbers = resources.numbers(ResourceType.LOGIC)
        for (number in numbers) File(target, "logic-%03d.txt".format(number)).writeText(text(number))
        println("Scritte ${numbers.size} logiche in ${target.path}")
        return
    }
    val number = which.toIntOrNull()
    if (number == null || !resources.has(ResourceType.LOGIC, number)) {
        println("Non c'è la logica $which. Le logiche sono: ${resources.numbers(ResourceType.LOGIC).joinToString(", ")}")
        exitProcess(2)
    }
    if (output == null) print(text(number)) else output.writeText(text(number))
}

private fun runGame(folder: File, cycles: String, options: List<String>) {
    fun option(name: String): String? = options.indexOf(name).takeIf { it >= 0 }?.let { options.getOrElse(it + 1) { "" } }
    val startRoom = option("--stanza")?.let { it.toIntOrNull() ?: 0 }
    if (startRoom != null && startRoom !in 1..255) {
        println("Dopo --stanza ci vuole il numero della stanza, da 1 a 255")
        exitProcess(2)
    }
    val keyText = option("--tasti")
    val keys = if (keyText == null) emptyList() else parseKeys(keyText)
    if (keys == null) {
        println("Non capisco i tasti \"$keyText\". Un esempio: 10:destra,30:invio,31:a")
        exitProcess(2)
    }
    val sentenceText = option("--scrivi")
    val sentences = if (sentenceText == null) emptyList() else parseSentences(sentenceText)
    if (sentences == null) {
        println("Non capisco le frasi \"$sentenceText\". Un esempio: \"20:look;40:open door\"")
        exitProcess(2)
    }
    val output = options.firstOrNull()?.takeIf { !it.startsWith("--") }?.let { File(it) }
    val count = cycles.toIntOrNull()
    if (count == null || count <= 0) {
        println("Il numero di cicli deve essere un numero positivo, non $cycles")
        exitProcess(2)
    }
    val files = readGameFolder(folder)
    val translation = option("--traduzione")?.let { readTranslation(files, File(it)) } ?: Translation()
    val (lines, interpreter) = runInConsole(files, count, startRoom, keys + sentences, translation)
    lines.forEach(::println)
    println("Dopo ${interpreter.cycles} cicli: stanza ${interpreter.state.variable(0)}" + if (interpreter.quit) ", gioco finito" else "")
    val written = (0 until TextScreen.ROWS).map { interpreter.texts.screen.rowText(it) }
    if (written.any { it.isNotBlank() }) {
        println("Testo sullo schermo:")
        written.forEachIndexed { row, text -> if (text.isNotBlank()) println("  %2d %s".format(row, text)) }
    }
    if (interpreter.skipped.isNotEmpty()) {
        println("Comandi saltati perché non ancora supportati:")
        interpreter.skipped.entries.sortedByDescending { it.value }.forEach { println("  ${it.key}: ${it.value}") }
    }
    if (output != null) {
        output.absoluteFile.parentFile.mkdirs()
        ImageIO.write(picturePlanesImage(interpreter.screen.visible), "png", output)
        println("Salvato lo schermo in ${output.path}")
    }
}

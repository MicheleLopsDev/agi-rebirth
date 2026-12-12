package io.github.michelelopsdev.agirebirth.content

import io.github.michelelopsdev.agirebirth.engine.text.CommandTranslator
import io.github.michelelopsdev.agirebirth.engine.text.Translation
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

// Prepara la traduzione per l'interprete; null se è di un altro gioco o di un'altra versione,
// perché gli indirizzi dei testi non combacerebbero.
fun translationFor(game: SupportedGame, catalog: StringCatalog): Translation? {
    if (catalog.game != game.id || catalog.interpreter != game.interpreter) return null
    return Translation(
        texts = catalog.strings.associate { it.address to it.text },
        interpreterTexts = loadInterpreterTexts(catalog.language),
        commands = loadCommandTranslator(game.id, catalog.language),
    )
}

// input_<lingua>.json: le parole del giocatore e quelle inglesi che il gioco conosce.
@Serializable
private class InputWords(
    val ignored: Set<String>,
    val forms: Map<String, String>,
    val atEnd: Map<String, String>,
    val words: Map<String, String>,
)

// Per un gioco o una lingua che non c'è ancora i comandi si scrivono in inglese.
private fun loadCommandTranslator(game: String, language: String): CommandTranslator {
    if ("$game $language" !in GAMES_WITH_INPUT) return CommandTranslator()
    val input = Json.decodeFromString<InputWords>(readResourceText("translations/$game/input_$language.json"))
    return CommandTranslator(input.ignored, input.forms, input.atEnd, input.words)
}

private val GAMES_WITH_INPUT = setOf("lsl1 it")

// Le frasi dell'interprete sono nostre e stanno nell'app: inglese → traduzione.
// Per una lingua che non c'è ancora restano in inglese.
private fun loadInterpreterTexts(language: String): Map<String, String> =
    if (language in LANGUAGES_WITH_TEXTS) Json.decodeFromString(readResourceText("interpreter_$language.json")) else emptyMap()

private val LANGUAGES_WITH_TEXTS = setOf("it")

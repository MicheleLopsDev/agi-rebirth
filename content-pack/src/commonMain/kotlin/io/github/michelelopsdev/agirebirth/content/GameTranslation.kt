package io.github.michelelopsdev.agirebirth.content

import io.github.michelelopsdev.agirebirth.engine.text.Translation
import kotlinx.serialization.json.Json

// Prepara la traduzione per l'interprete; null se è di un altro gioco o di un'altra versione,
// perché gli indirizzi dei testi non combacerebbero.
fun translationFor(game: SupportedGame, catalog: StringCatalog): Translation? {
    if (catalog.game != game.id || catalog.interpreter != game.interpreter) return null
    return Translation(
        texts = catalog.strings.associate { it.address to it.text },
        interpreterTexts = loadInterpreterTexts(catalog.language),
    )
}

// Le frasi dell'interprete sono nostre e stanno nell'app: inglese → traduzione.
// Per una lingua che non c'è ancora restano in inglese.
private fun loadInterpreterTexts(language: String): Map<String, String> =
    if (language in LANGUAGES_WITH_TEXTS) Json.decodeFromString(readResourceText("interpreter_$language.json")) else emptyMap()

private val LANGUAGES_WITH_TEXTS = setOf("it")

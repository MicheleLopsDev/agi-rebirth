package io.github.michelelopsdev.agirebirth.content

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

// I pacchetti di traduzione pubblicati (docs/19-traduzioni-da-scaricare.md), come in Z-Machine Rebirth.
@Serializable
data class AvailablePack(
    val game: String,
    val interpreter: String,
    val language: String,
    val languageName: String,
    val version: Int,
    val url: String,
    val sha256: String,
)

@Serializable
data class TranslationIndex(val packs: List<AvailablePack>) {
    // Solo quelli per questa versione del gioco: gli altri l'app li rifiuterebbe.
    fun packsFor(game: SupportedGame) = packs.filter { it.game == game.id && it.interpreter == game.interpreter }
}

@Serializable
private class TranslationSource(val indexUrl: String)

private val indexJson = Json {
    ignoreUnknownKeys = true
    prettyPrint = true
}

fun translationIndexUrl(): String = Json.decodeFromString<TranslationSource>(readResourceText("translation-source.json")).indexUrl

// Un indice rovinato vale come nessun pacchetto.
fun parseTranslationIndex(json: String): TranslationIndex =
    runCatching { indexJson.decodeFromString<TranslationIndex>(json) }.getOrDefault(TranslationIndex(emptyList()))

fun translationIndexToJson(index: TranslationIndex): String = indexJson.encodeToString(index)

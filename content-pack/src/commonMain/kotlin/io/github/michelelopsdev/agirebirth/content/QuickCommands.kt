package io.github.michelelopsdev.agirebirth.content

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

// Le parole pronte del pannello "+": i comandi interi partono subito, quelli da finire aspettano il resto.
// Sono le stesse per tutti i giochi, e non suggeriscono mai una soluzione.
@Serializable
data class QuickCommands(val whole: List<String>, val toFinish: List<String>)

// Nella lingua in cui si gioca; senza traduzione in inglese.
fun loadQuickCommands(language: String?): QuickCommands {
    val file = if (language in QUICK_COMMAND_LANGUAGES) language else "en"
    return Json.decodeFromString(readResourceText("quick-commands-$file.json"))
}

private val QUICK_COMMAND_LANGUAGES = setOf("it")

package io.github.michelelopsdev.agirebirth.content

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

// Una parte della schermata di aiuto. device è "phone" o "pc" se vale solo lì.
@Serializable
data class HelpSection(val title: String, val lines: List<String>, val device: String? = null)

@Serializable
private class HelpFile(val sections: List<HelpSection>)

// L'aiuto è nella lingua in cui si gioca, perché insegna i comandi da scrivere; senza traduzione è in inglese.
fun loadHelp(game: String, language: String?): List<HelpSection> {
    if (game !in GAMES_WITH_HELP) return emptyList()
    val file = if (language in HELP_LANGUAGES) language else "en"
    return Json.decodeFromString<HelpFile>(readResourceText("translations/$game/help_$file.json")).sections
}

private val GAMES_WITH_HELP = setOf("lsl1")
private val HELP_LANGUAGES = setOf("it")

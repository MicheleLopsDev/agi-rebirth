package io.github.michelelopsdev.agirebirth.content

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

// Un file controllato: il gioco è quello giusto solo se nome, dimensione e impronta coincidono.
@Serializable
data class CheckedFile(
    val name: String,
    val size: Int,
    val sha256: String,
)

// Un gioco supportato (docs/05-analisi-formato-e-larry.md). Si riconosce dai singoli file dei dati,
// mai dall'archivio che li contiene, perché lo stesso gioco circola in archivi diversi.
@Serializable
data class SupportedGame(
    val id: String,
    val title: String,
    val interpreter: String,
    val language: String,
    val checkedFiles: List<CheckedFile>,
)

@Serializable
private data class SupportedGamesFile(val games: List<SupportedGame>)

fun loadSupportedGames(): List<SupportedGame> = parseSupportedGames(readResourceText("supported-games.json"))

fun parseSupportedGames(json: String): List<SupportedGame> = Json.decodeFromString<SupportedGamesFile>(json).games

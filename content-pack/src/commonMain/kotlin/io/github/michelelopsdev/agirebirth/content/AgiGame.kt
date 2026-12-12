package io.github.michelelopsdev.agirebirth.content

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

// Un'avventura uscita con l'interprete AGI. Si può giocare solo se in supported-games.json c'è un gioco
// con lo stesso id: per aggiungerne uno basta scriverlo là.
@Serializable
data class AgiGame(val id: String, val title: String, val year: Int)

@Serializable
private data class AgiGamesFile(val games: List<AgiGame>)

fun loadAgiGames(): List<AgiGame> = Json.decodeFromString<AgiGamesFile>(readResourceText("agi-games.json")).games

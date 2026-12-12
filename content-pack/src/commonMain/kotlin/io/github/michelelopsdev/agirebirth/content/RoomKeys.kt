package io.github.michelelopsdev.agirebirth.content

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

// I pulsanti da mostrare sul telefono in certe stanze. A ogni scritta corrispondono i tasti da premere,
// uno dopo l'altro: "F4", "Alt-X", "Enter", oppure una lettera come "a".
@Serializable
data class RoomKeys(val rooms: Set<Int>, val buttons: Map<String, List<String>>)

// Per un gioco che non c'è la lista è vuota: si usano i tasti F della barra e la tastiera.
fun loadRoomKeys(game: String): List<RoomKeys> =
    Json.decodeFromString<Map<String, List<RoomKeys>>>(readResourceText("room-keys.json"))[game].orEmpty()

package io.github.michelelopsdev.agirebirth.content

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

// I tasti che servono in certe stanze, da mostrare sul telefono: "F4", oppure una lettera come "a".
@Serializable
data class RoomKeys(val rooms: Set<Int>, val keys: List<String>)

// Per un gioco che non c'è la lista è vuota: si usano i tasti F della barra e la tastiera.
fun loadRoomKeys(game: String): List<RoomKeys> =
    Json.decodeFromString<Map<String, List<RoomKeys>>>(readResourceText("room-keys.json"))[game].orEmpty()

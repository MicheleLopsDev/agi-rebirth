package io.github.michelelopsdev.agirebirth.content

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

// Librerie, caratteri e immagini di altri: chi ne aggiunge uno aggiunge una voce in credits.json.
@Serializable
data class Credit(val name: String, val author: String, val license: String, val licenseFile: String, val source: String)

fun loadCredits(): List<Credit> = Json.decodeFromString(readResourceText("credits.json"))

const val APP_LICENSE_FILE = "licenses/GPL-3.0.txt"

fun loadLicense(file: String): String = readResourceText(file)

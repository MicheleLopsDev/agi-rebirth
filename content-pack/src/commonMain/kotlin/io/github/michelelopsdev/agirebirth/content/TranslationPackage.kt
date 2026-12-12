package io.github.michelelopsdev.agirebirth.content

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

// Un pacchetto di traduzione è uno zip separato dall'app, come in Z-Machine Rebirth: pack.json dice
// per quale gioco e lingua è, strings_<lingua>.json contiene i testi.
const val PACK_INFO_FILE = "pack.json"

@Serializable
data class PackInfo(
    val game: String,
    val interpreter: String,
    val language: String,
    val version: Int,
    val title: String,
    val authors: List<String>,
)

private val packJson = Json {
    // Un pacchetto futuro può avere campi in più: le app di oggi lo leggono lo stesso.
    ignoreUnknownKeys = true
    prettyPrint = true
}

fun packInfoToJson(info: PackInfo): String = packJson.encodeToString(info)

// null se nello zip non c'è.
fun readPackInfo(zip: ByteArray): PackInfo? =
    readZipEntry(zip, PACK_INFO_FILE)?.let { packJson.decodeFromString<PackInfo>(it.decodeToString()) }

fun stringsFileName(language: String) = "strings_$language.json"

// I testi di un pacchetto zip o di un file strings_<lingua>.json fatto da sé. null se il file non è
// una traduzione o se pack.json dice un gioco, una versione o una lingua diversi da quelli dei testi.
fun readTranslationFile(content: ByteArray): StringCatalog? = runCatching {
    if (!isZip(content)) return@runCatching parseCatalog(content.decodeToString())
    val info = readPackInfo(content)
    val catalog = info?.let { readZipEntry(content, stringsFileName(it.language)) }?.let { parseCatalog(it.decodeToString()) }
    catalog?.takeIf { it.game == info.game && it.interpreter == info.interpreter && it.language == info.language }
}.getOrNull()

// Ogni zip comincia con "PK".
private fun isZip(content: ByteArray) =
    content.size > 1 && content[0] == 'P'.code.toByte() && content[1] == 'K'.code.toByte()

package io.github.michelelopsdev.agirebirth.content

import io.github.michelelopsdev.agirebirth.engine.text.GameString
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

// strings_<lingua>.json: lo stesso formato di Z-Machine Rebirth, con l'indirizzo "logica.messaggio".
@Serializable
data class StringCatalog(
    val game: String,
    val interpreter: String,
    val language: String,
    val strings: List<CatalogString>,
)

@Serializable
data class CatalogString(
    val address: String,
    val kind: String,
    val text: String,
    val context: String? = null,
)

fun buildCatalog(game: SupportedGame, strings: List<GameString>): StringCatalog = StringCatalog(
    game = game.id,
    interpreter = game.interpreter,
    language = game.language,
    strings = strings.map { CatalogString(it.address, it.kind.label, it.text, it.context) },
)

private val catalogJson = Json {
    prettyPrint = true
    // Le traduzioni non hanno bisogno del contesto: se manca, il campo non si scrive.
    explicitNulls = false
}

fun catalogToJson(catalog: StringCatalog): String = catalogJson.encodeToString(catalog)

fun parseCatalog(json: String): StringCatalog = catalogJson.decodeFromString(json)

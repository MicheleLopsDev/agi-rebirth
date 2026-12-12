package io.github.michelelopsdev.agirebirth.content

import io.github.michelelopsdev.agirebirth.engine.text.Translation

// La traduzione di un gioco in <cartella dei dati>/translations/<gioco>/: una lingua per gioco, come in
// Z-Machine Rebirth. Tornando all'inglese i testi restano lì, pronti per dopo.
class TranslationStore(dataFolder: String, private val game: SupportedGame) {
    private val folder = "$dataFolder/translations/${game.id}"
    private val textsPath = "$folder/strings.json"
    private val settingsPath = "$folder/language.properties"

    // La lingua importata; null se non c'è.
    val installed: String? get() = readSettings(settingsPath)[INSTALLED]?.takeIf { fileExists(textsPath) }

    // La lingua in cui si gioca; null per l'inglese originale.
    val chosen: String? get() = installed?.takeIf { readSettings(settingsPath)[IN_USE] == "true" }

    // La versione del pacchetto; null se è stato importato il solo file dei testi.
    val installedVersion: Int? get() = readSettings(settingsPath)[VERSION]?.toIntOrNull()

    // Chi importa i suoi testi li tiene: un pacchetto pubblicato non li sostituisce.
    fun isOlderThan(pack: AvailablePack): Boolean = installedVersion?.let { it < pack.version } ?: false

    // Il pacchetto scaricato si installa solo se è proprio quello dell'indice.
    fun installPack(pack: AvailablePack, content: ByteArray): Boolean =
        sha256Hex(content).equals(pack.sha256, ignoreCase = true) && install(content)

    // Importa e sceglie la lingua. false se il file non è una traduzione di questo gioco o non si può scrivere.
    fun install(content: ByteArray): Boolean {
        val catalog = readTranslationFile(content) ?: return false
        if (translationFor(game, catalog) == null) return false
        return runCatching {
            writeFile(textsPath, catalogToJson(catalog).encodeToByteArray())
            writeSettings(
                settingsPath,
                mapOf(INSTALLED to catalog.language, IN_USE to "true") + listOfNotNull(readPackInfo(content)?.let { VERSION to it.version.toString() }),
            )
        }.isSuccess
    }

    fun useTranslation(use: Boolean) {
        if (installed != null) writeSettings(settingsPath, readSettings(settingsPath) + (IN_USE to use.toString()))
    }

    // Quella scelta; vuota, cioè in inglese, se non c'è o se il file si è rovinato.
    fun load(): Translation {
        if (chosen == null) return Translation()
        val catalog = readFile(textsPath)?.let { readTranslationFile(it) }
        return catalog?.let { translationFor(game, it) } ?: Translation()
    }

    private companion object {
        const val INSTALLED = "language"
        const val IN_USE = "inUse"
        const val VERSION = "version"
    }
}

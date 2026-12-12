package io.github.michelelopsdev.agirebirth.extractor

import io.github.michelelopsdev.agirebirth.content.PACK_INFO_FILE
import io.github.michelelopsdev.agirebirth.content.PackInfo
import io.github.michelelopsdev.agirebirth.content.StringCatalog
import io.github.michelelopsdev.agirebirth.content.catalogToJson
import io.github.michelelopsdev.agirebirth.content.loadSupportedGames
import io.github.michelelopsdev.agirebirth.content.packInfoToJson
import io.github.michelelopsdev.agirebirth.content.stringsFileName
import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

// Crea il pacchetto zip di una traduzione: pack.json, i testi, il LEGGIMI e la licenza.
// I due testi fissi stanno in resources/pack/.
fun buildPack(catalog: StringCatalog, version: Int, authors: List<String>, contact: String, output: File) {
    val game = loadSupportedGames().single { it.id == catalog.game }
    val info = PackInfo(catalog.game, catalog.interpreter, catalog.language, version, "${game.title} (${catalog.language})", authors)
    fun text(name: String) = packText(name)
        .replace("{title}", info.title)
        .replace("{interpreter}", info.interpreter)
        .replace("{version}", version.toString())
        .replace("{authors}", authors.joinToString(", "))
        .replace("{contact}", contact)
    // Il contesto serve a chi traduce e contiene pezzi del testo inglese: nel pacchetto non ci va.
    val strings = catalog.copy(strings = catalog.strings.map { it.copy(context = null) })
    val files = mapOf(
        PACK_INFO_FILE to packInfoToJson(info),
        stringsFileName(catalog.language) to catalogToJson(strings),
        "LEGGIMI.txt" to text("LEGGIMI.txt"),
        "LICENSE.txt" to text("LICENSE.txt"),
    )
    output.absoluteFile.parentFile.mkdirs()
    ZipOutputStream(output.outputStream()).use { zip ->
        for ((name, content) in files) {
            zip.putNextEntry(ZipEntry(name))
            zip.write(content.encodeToByteArray())
            zip.closeEntry()
        }
    }
}

private fun packText(name: String): String =
    PackInfo::class.java.getResource("/pack/$name")?.readText(Charsets.UTF_8) ?: error("Manca la risorsa pack/$name")

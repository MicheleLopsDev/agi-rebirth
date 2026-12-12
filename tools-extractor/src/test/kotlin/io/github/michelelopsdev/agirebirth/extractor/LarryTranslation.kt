package io.github.michelelopsdev.agirebirth.extractor

import io.github.michelelopsdev.agirebirth.content.loadSupportedGames
import io.github.michelelopsdev.agirebirth.content.parseCatalog
import io.github.michelelopsdev.agirebirth.content.translationFor
import io.github.michelelopsdev.agirebirth.engine.text.Translation
import java.io.File

// La traduzione di Larry che sta sul PC del maintainer: agi.translation in local.properties.
fun larryTranslation(): Translation? {
    val path = System.getProperty("agi.translation")
    if (path == null) println("Test saltato: manca agi.translation in local.properties")
    return path?.let { translationFor(loadSupportedGames().single { it.id == "lsl1" }, parseCatalog(File(it).readText())) }
}

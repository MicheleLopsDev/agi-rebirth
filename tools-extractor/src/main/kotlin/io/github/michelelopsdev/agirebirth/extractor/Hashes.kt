package io.github.michelelopsdev.agirebirth.extractor

import io.github.michelelopsdev.agirebirth.content.sha256Hex
import io.github.michelelopsdev.agirebirth.engine.GameFiles

// I file dei dati di un gioco AGI versione 2. I volumi sono numerati: vol.0, vol.1 e così via.
private val dataFileNames = listOf("logdir", "picdir", "viewdir", "snddir", "object", "words.tok")
private val volumeName = Regex("VOL\\.\\d+")

// L'elenco "checkedFiles" da incollare in supported-games.json, con i nomi in minuscolo.
fun hashesJson(files: GameFiles): String {
    val volumes = files.names().filter { volumeName.matches(it) }.sortedBy { it.substringAfter('.').toInt() }
    val names = dataFileNames.filter { files.has(it) } + volumes.map { it.lowercase() }
    val lines = names.map { name ->
        val content = files.read(name)!!
        """      {"name": "$name", "size": ${content.size}, "sha256": "${sha256Hex(content)}"}"""
    }
    return "    \"checkedFiles\": [\n" + lines.joinToString(",\n") + "\n    ]"
}

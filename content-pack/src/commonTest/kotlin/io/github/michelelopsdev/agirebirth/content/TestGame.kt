package io.github.michelelopsdev.agirebirth.content

import io.github.michelelopsdev.agirebirth.engine.GameFiles

// Un gioco finto con tre file, per provare verifica e installazione senza i file veri.
private val directory = byteArrayOf(1, 2, 3)
private val volume = byteArrayOf(4, 5)
private val words = byteArrayOf(6)

val testGame = SupportedGame(
    id = "prova",
    title = "Prova",
    interpreter = "2.440",
    language = "en",
    checkedFiles = listOf(
        CheckedFile("logdir", directory.size, sha256Hex(directory)),
        CheckedFile("vol.0", volume.size, sha256Hex(volume)),
        CheckedFile("words.tok", words.size, sha256Hex(words)),
    ),
)

fun testGameFiles(): GameFiles {
    val files = GameFiles()
    files.write("logdir", directory)
    files.write("vol.0", volume)
    files.write("words.tok", words)
    return files
}

package io.github.michelelopsdev.agirebirth.content

actual fun readResourceText(name: String): String {
    val stream = SupportedGame::class.java.getResourceAsStream("/$name")
        ?: error("Risorsa mancante: $name")
    return stream.use { it.readBytes().decodeToString() }
}

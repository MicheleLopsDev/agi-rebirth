package io.github.michelelopsdev.agirebirth.content

import io.github.michelelopsdev.agirebirth.engine.GameFiles

// Copia un gioco nella cartella dei dati dell'app, ma solo se è uno dei giochi supportati.
// Si copiano solo i file dei dati: l'interprete originale e gli altri file restano dove sono.
class GameInstaller(private val dataFolder: String, private val games: List<SupportedGame>) {
    fun gameFolder(game: SupportedGame): String = "$dataFolder/games/${game.id}"

    private fun propertiesPath(game: SupportedGame) = "${gameFolder(game)}/game.properties"

    // game.properties si scrive per ultimo: se manca, l'installazione non è finita.
    fun isInstalled(game: SupportedGame): Boolean = fileExists(propertiesPath(game))

    fun installedGames(): List<SupportedGame> = games.filter { isInstalled(it) }

    fun install(files: GameFiles): VerificationResult {
        val result = GameVerifier(games).verify(files)
        if (result !is VerificationResult.Recognized) return result

        val game = result.game
        for (file in game.checkedFiles) {
            writeFile("${gameFolder(game)}/${file.name}", files.read(file.name)!!)
        }
        writeSettings(
            propertiesPath(game),
            mapOf("id" to game.id, "interpreter" to game.interpreter, "installedOn" to today()),
        )
        return result
    }

    fun installedFiles(game: SupportedGame): GameFiles {
        val files = GameFiles()
        for (file in game.checkedFiles) {
            val content = readFile("${gameFolder(game)}/${file.name}") ?: error("Manca il file ${file.name} del gioco installato")
            files.write(file.name, content)
        }
        return files
    }
}

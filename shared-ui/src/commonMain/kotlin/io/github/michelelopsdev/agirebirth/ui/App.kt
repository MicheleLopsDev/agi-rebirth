package io.github.michelelopsdev.agirebirth.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import io.github.michelelopsdev.agirebirth.content.GameInstaller
import io.github.michelelopsdev.agirebirth.content.loadGameFont
import io.github.michelelopsdev.agirebirth.content.loadSupportedGames
import io.github.michelelopsdev.agirebirth.engine.GameFiles
import io.github.michelelopsdev.agirebirth.engine.resources.AgiResources

// La piattaforma passa la sua cartella dei dati e il modo di scegliere la cartella del gioco;
// il resto è uguale su PC e Android. pickGameFolder riceve la funzione da chiamare con i file letti.
@Composable
fun App(
    dataFolder: String,
    pickGameFolder: ((onPicked: (GameFiles) -> Unit) -> Unit)?,
) {
    val installer = remember { GameInstaller(dataFolder, loadSupportedGames()) }
    var state by remember {
        val installed = installer.installedGames().firstOrNull()
        mutableStateOf(if (installed != null) ImportState.Installed(installed.title) else ImportState.NoGame)
    }
    val installed = installer.installedGames().firstOrNull()
    if (state is ImportState.Installed && installed != null) {
        InstalledGame(remember(installed) { installer.installedFiles(installed) })
        return
    }
    ImportScreen(
        state = state,
        onPickFolder = pickGameFolder?.let { pick ->
            { pick { files -> state = importStateFor(installer.install(files)) } }
        },
    )
}

// Il gioco parte dal titolo. Dalle stanze si può entrare in quella che si sta guardando, per provarla.
@Composable
private fun InstalledGame(files: GameFiles) {
    val font = remember { loadGameFont() }
    var game: RunningGame? by remember { mutableStateOf(RunningGame(files, font, startRoom = null)) }
    val running = game
    if (running != null) {
        GameWindow(running, onStart = { room -> game = RunningGame(files, font, room) }, onShowPictures = { game = null })
    } else {
        PictureViewer(
            resources = remember { AgiResources(files) },
            font = font,
            onEnterRoom = { room -> game = RunningGame(files, font, room) },
        )
    }
}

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
import io.github.michelelopsdev.agirebirth.engine.sound.SoundOutput

// La piattaforma passa la sua cartella dei dati e il modo di scegliere la cartella del gioco;
// il resto è uguale su PC e Android. Senza soundOutput il gioco è muto. pickGameFolder riceve la funzione da chiamare con i file letti.
@Composable
fun App(
    dataFolder: String,
    pickGameFolder: ((onPicked: (GameFiles) -> Unit) -> Unit)?,
    soundOutput: SoundOutput? = null,
) {
    val installer = remember { GameInstaller(dataFolder, loadSupportedGames()) }
    var state by remember {
        val installed = installer.installedGames().firstOrNull()
        mutableStateOf(if (installed != null) ImportState.Installed(installed.title) else ImportState.NoGame)
    }
    val installed = installer.installedGames().firstOrNull()
    if (state is ImportState.Installed && installed != null) {
        InstalledGame(remember(installed) { installer.installedFiles(installed) }, soundOutput)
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
private fun InstalledGame(files: GameFiles, soundOutput: SoundOutput?) {
    val font = remember { loadGameFont() }
    var game: RunningGame? by remember { mutableStateOf(RunningGame(files, font, startRoom = null, soundOutput)) }
    val running = game
    if (running != null) {
        GameWindow(running, onStart = { room -> game = RunningGame(files, font, room, soundOutput) }, onShowPictures = { game = null })
    } else {
        PictureViewer(
            resources = remember { AgiResources(files) },
            font = font,
            onEnterRoom = { room -> game = RunningGame(files, font, room, soundOutput) },
        )
    }
}

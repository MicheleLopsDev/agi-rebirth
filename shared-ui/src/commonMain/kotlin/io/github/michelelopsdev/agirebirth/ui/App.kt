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
    // Per ora, a gioco installato, si vedono le stanze: l'interprete vero arriva dalla fase 3.
    val installed = installer.installedGames().firstOrNull()
    if (state is ImportState.Installed && installed != null) {
        val resources = remember(installed) { AgiResources(installer.installedFiles(installed)) }
        PictureViewer(resources, remember { loadGameFont() })
        return
    }
    ImportScreen(
        state = state,
        onPickFolder = pickGameFolder?.let { pick ->
            { pick { files -> state = importStateFor(installer.install(files)) } }
        },
    )
}

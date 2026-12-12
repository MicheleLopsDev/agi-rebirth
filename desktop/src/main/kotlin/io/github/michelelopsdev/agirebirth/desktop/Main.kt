package io.github.michelelopsdev.agirebirth.desktop

import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import io.github.michelelopsdev.agirebirth.content.readGameFolder
import io.github.michelelopsdev.agirebirth.ui.App
import javax.swing.UIManager

fun main() {
    // La finestra "Scegli cartella" con l'aspetto del sistema e non quello di Java.
    UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName())
    val sound = DesktopSound()
    application {
        Window(
            onCloseRequest = ::exitApplication,
            title = "AGI Rebirth",
            icon = painterResource("icon.png"),
            // Il doppio dello schermo originale (320 x 200), più la barra del titolo e la riga dei comandi.
            state = rememberWindowState(width = 680.dp, height = 490.dp),
        ) {
            App(
                dataFolder = dataFolder(),
                pickGameFolder = { onPicked -> pickFolder(window)?.let { onPicked(readGameFolder(it)) } },
                soundOutput = sound,
                version = System.getProperty("agi.version").orEmpty(),
                pickTranslation = { onPicked -> pickTranslationFile(window)?.let { onPicked(it.readBytes()) } },
            )
        }
    }
}

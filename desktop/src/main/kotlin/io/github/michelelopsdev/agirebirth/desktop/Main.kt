package io.github.michelelopsdev.agirebirth.desktop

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
    application {
        Window(
            onCloseRequest = ::exitApplication,
            title = "AGI Rebirth",
            // Il doppio dello schermo originale, 320 x 200.
            state = rememberWindowState(width = 640.dp, height = 400.dp),
        ) {
            App(
                dataFolder = dataFolder(),
                pickGameFolder = { onPicked -> pickFolder(window)?.let { onPicked(readGameFolder(it)) } },
            )
        }
    }
}

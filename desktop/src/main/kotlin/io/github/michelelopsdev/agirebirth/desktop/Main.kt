package io.github.michelelopsdev.agirebirth.desktop

import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import io.github.michelelopsdev.agirebirth.ui.App

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "AGI Rebirth",
        // Il doppio dello schermo originale, 320 x 200.
        state = rememberWindowState(width = 640.dp, height = 400.dp),
    ) {
        App()
    }
}

package io.github.michelelopsdev.agirebirth

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import io.github.michelelopsdev.agirebirth.ui.App

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // La scelta della cartella con lo Storage Access Framework arriva alla fase 8.
        setContent { App(dataFolder = filesDir.path, pickGameFolder = null) }
    }
}

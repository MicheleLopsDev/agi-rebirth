package io.github.michelelopsdev.agirebirth

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import io.github.michelelopsdev.agirebirth.engine.GameFiles
import io.github.michelelopsdev.agirebirth.ui.App

class MainActivity : ComponentActivity() {
    private var onFolderPicked: ((GameFiles) -> Unit)? = null
    private var onTranslationPicked: ((ByteArray) -> Unit)? = null

    // Il selettore di sistema (Storage Access Framework): memoria interna o SD, senza chiedere permessi.
    private val openFolder = registerForActivityResult(ActivityResultContracts.OpenDocumentTree()) { folder ->
        if (folder != null) onFolderPicked?.invoke(readGameFolder(contentResolver, folder))
    }

    private val openTranslation = registerForActivityResult(ActivityResultContracts.OpenDocument()) { file ->
        val content = file?.let { contentResolver.openInputStream(it)?.use { stream -> stream.readBytes() } }
        if (content != null) onTranslationPicked?.invoke(content)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // Si guarda un messaggio o una scena senza toccare niente: lo schermo non deve spegnersi.
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        setContent {
            App(
                dataFolder = filesDir.path,
                pickGameFolder = { onPicked ->
                    onFolderPicked = onPicked
                    openFolder.launch(null)
                },
                pickTranslation = { onPicked ->
                    onTranslationPicked = onPicked
                    // Gli zip non hanno lo stesso tipo su tutti i telefoni: si può scegliere qualunque file.
                    openTranslation.launch(arrayOf("*/*"))
                },
                touch = true,
            )
        }
    }

    // Le barre di sistema ruberebbero spazio al gioco: tornano strisciando da un bordo.
    // Si nascondono di nuovo anche quando si torna da un'altra app.
    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (!hasFocus) return
        val bars = WindowCompat.getInsetsController(window, window.decorView)
        bars.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        bars.hide(WindowInsetsCompat.Type.systemBars())
    }
}

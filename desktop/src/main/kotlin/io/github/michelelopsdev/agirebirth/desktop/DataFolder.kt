package io.github.michelelopsdev.agirebirth.desktop

import java.io.File

// I dati stanno nella cartella dell'utente e non accanto al programma:
// aggiornando la versione, i giochi installati e i salvataggi restano.
fun dataFolder(): String {
    val os = System.getProperty("os.name").lowercase()
    val home = System.getProperty("user.home")
    val folder = when {
        os.contains("win") -> File(System.getenv("APPDATA") ?: home, "AgiRebirth")
        os.contains("mac") -> File(home, "Library/Application Support/AgiRebirth")
        else -> File(System.getenv("XDG_DATA_HOME") ?: "$home/.local/share", "agi-rebirth")
    }
    folder.mkdirs()
    // Il resto del codice usa "/" anche su Windows, come negli altri progetti.
    return folder.path.replace('\\', '/')
}

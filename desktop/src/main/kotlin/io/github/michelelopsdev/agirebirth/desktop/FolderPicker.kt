package io.github.michelelopsdev.agirebirth.desktop

import java.awt.Component
import java.io.File
import javax.swing.JFileChooser

// La finestra "Scegli cartella". Si usa JFileChooser perché FileDialog su Windows sceglie solo file.
fun pickFolder(owner: Component): File? {
    val chooser = JFileChooser()
    chooser.dialogTitle = "Scegli la cartella del gioco (quella con logdir)"
    chooser.fileSelectionMode = JFileChooser.DIRECTORIES_ONLY
    chooser.isAcceptAllFileFilterUsed = false
    val answer = chooser.showOpenDialog(owner)
    return if (answer == JFileChooser.APPROVE_OPTION) chooser.selectedFile else null
}

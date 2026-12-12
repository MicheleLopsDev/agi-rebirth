package io.github.michelelopsdev.agirebirth.desktop

import java.awt.Component
import java.io.File
import javax.swing.JFileChooser
import javax.swing.filechooser.FileNameExtensionFilter

// La finestra "Scegli file" per le traduzioni: il pacchetto zip o un file strings_<lingua>.json.
fun pickTranslationFile(owner: Component): File? {
    val chooser = JFileChooser()
    chooser.dialogTitle = "Scegli la traduzione"
    chooser.fileFilter = FileNameExtensionFilter("Traduzioni (*.zip, *.json)", "zip", "json")
    val answer = chooser.showOpenDialog(owner)
    return if (answer == JFileChooser.APPROVE_OPTION) chooser.selectedFile else null
}

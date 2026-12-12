package io.github.michelelopsdev.agirebirth.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp

// Cosa si può scegliere sotto "Lingua". Le lingue sono codici come "it"; null è l'inglese originale.
class LanguageMenu(
    val current: String?,
    val installed: String?,
    // Com'è andata l'ultima scelta, se c'è qualcosa da dire.
    val message: String?,
    val onChoose: (language: String?) -> Unit,
    // null dove non si può ancora scegliere un file (Android, fino alla fase 8).
    val onImport: (() -> Unit)?,
)

fun languageName(language: String?): String = when (language) {
    null -> "Inglese"
    "it" -> "Italiano"
    else -> language
}

@Composable
internal fun LanguageRow(menu: LanguageMenu) {
    Row(Modifier.fillMaxWidth().background(Color.Black).padding(start = 8.dp, end = 8.dp, bottom = 8.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        for (language in listOfNotNull(menu.installed) + null) {
            val mark = if (language == menu.current) "• " else ""
            TopCommand(mark + languageName(language)) { menu.onChoose(language) }
        }
        menu.onImport?.let { TopCommand("Importa una traduzione", it) }
        menu.message?.let { BasicText(it, style = TextStyle(color = Color(0xFFFFFF55))) }
    }
}

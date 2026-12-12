package io.github.michelelopsdev.agirebirth.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp

// Cosa si può scegliere sotto "Lingua". Le lingue sono codici come "it"; null è l'inglese originale.
class LanguageMenu(
    val current: String?,
    // Codice e nome delle lingue già sul dispositivo e di quelle da scaricare, senza l'inglese.
    val languages: Map<String, String>,
    // Com'è andata l'ultima scelta, se c'è qualcosa da dire.
    val message: String?,
    val onChoose: (language: String?) -> Unit,
    // null dove non si può scegliere un file, come nei test.
    val onImport: (() -> Unit)?,
    // Chi gioca guarda le lingue: è il momento di cercare quelle pubblicate.
    val onOpen: () -> Unit = {},
)

fun languageName(language: String?): String = when (language) {
    null -> "Inglese"
    "it" -> "Italiano"
    else -> language
}

// Con onClose, sul telefono, i comandi sono pulsanti grandi abbastanza per il dito.
@Composable
internal fun LanguageRow(menu: LanguageMenu, onClose: (() -> Unit)? = null) {
    @Composable
    fun Choice(label: String, onClick: () -> Unit) = if (onClose != null) BarButton(label, onClick) else TopCommand(label, onClick)

    LaunchedEffect(Unit) { menu.onOpen() }
    Row(Modifier.fillMaxWidth().background(Color.Black).padding(start = 8.dp, end = 8.dp, bottom = 8.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        for ((language, name) in listOf(null to languageName(null)) + menu.languages.toList()) {
            val mark = if (language == menu.current) "• " else ""
            Choice(mark + name) { menu.onChoose(language) }
        }
        menu.onImport?.let { Choice("Importa una traduzione", it) }
        if (onClose != null) Choice("Chiudi", onClose)
        menu.message?.let { BasicText(it, style = TextStyle(color = Color(0xFFFFFF55))) }
    }
}

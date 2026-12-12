package io.github.michelelopsdev.agirebirth.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.michelelopsdev.agirebirth.content.APP_LICENSE_FILE
import io.github.michelelopsdev.agirebirth.content.loadCredits
import io.github.michelelopsdev.agirebirth.content.loadLicense

private val about = listOf(
    "AGI Rebirth è software libero con licenza GNU GPL versione 3: puoi usarlo, studiarlo, modificarlo e " +
        "ridistribuirlo alle stesse condizioni. È distribuito senza alcuna garanzia.",
    "Codice sorgente: https://github.com/MicheleLopsDev/agi-rebirth",
    "\"Sierra\", \"Leisure Suit Larry\" e i titoli degli altri giochi sono marchi dei rispettivi proprietari. AGI Rebirth " +
        "è un progetto amatoriale e indipendente, non affiliato né approvato da loro. I giochi non sono inclusi: serve " +
        "la propria copia originale.",
    "Le traduzioni sono lavori amatoriali separati, che si scaricano da " +
        "https://github.com/MicheleLopsDev/agi-rebirth-translations. Internet si usa solo per quelle.",
)

// Versione, licenza, marchi e crediti. Toccando una licenza se ne legge il testo.
@Composable
fun AboutScreen(version: String, onClose: () -> Unit) {
    val credits = remember { loadCredits() }
    var license: String? by remember { mutableStateOf(null) }
    Column(
        Modifier
            .fillMaxSize()
            .background(Color.Black)
            .pointerInput(Unit) { detectTapGestures { } }
            .safeDrawingPadding()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            BasicText("AGI Rebirth $version", style = TextStyle(color = Color.White, fontSize = 24.sp))
            BarButton("Indietro") { if (license != null) license = null else onClose() }
        }
        val file = license
        if (file != null) {
            // Riga per riga: la GPL è lunga e disegnarla tutta insieme sarebbe lento.
            val lines = remember(file) { loadLicense(file).lines() }
            LazyColumn {
                items(lines) { BasicText(it, style = TextStyle(color = Color.White, fontSize = 12.sp, fontFamily = FontFamily.Monospace)) }
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(about) { BasicText(it, style = TextStyle(color = Color.White, fontSize = 15.sp)) }
                item { BarButton("Leggi la GPL") { license = APP_LICENSE_FILE } }
                item { BasicText("Crediti", style = TextStyle(color = Color(0xFFFFFF55), fontSize = 18.sp)) }
                items(credits) { credit ->
                    Column(Modifier.fillMaxWidth().clickable { license = credit.licenseFile }.padding(vertical = 4.dp)) {
                        BasicText("${credit.name} · ${credit.author}", style = TextStyle(color = Color.White, fontSize = 15.sp))
                        BasicText("${credit.license} · ${credit.source}", style = TextStyle(color = Color(0xFFAAAAAA), fontSize = 12.sp))
                    }
                }
            }
        }
    }
}

package io.github.michelelopsdev.agirebirth.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.michelelopsdev.agirebirth.content.VerificationResult

// Cosa mostra la schermata di importazione. La verifica dura una frazione di secondo,
// quindi non serve uno stato "verifica in corso".
sealed interface ImportState {
    data object NoGame : ImportState

    data class Installed(val title: String) : ImportState

    data class Failed(val message: String) : ImportState
}

// onPickFolder è null dove la scelta della cartella non c'è ancora (Android, fino alla fase 8).
@Composable
fun ImportScreen(state: ImportState, onPickFolder: (() -> Unit)?) {
    val centered = TextStyle(color = Color.White, textAlign = TextAlign.Center)
    Column(
        modifier = Modifier.fillMaxSize().background(Color.Black).padding(32.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        BasicText("AGI Rebirth", style = centered.copy(fontSize = 28.sp))
        BasicText(
            text = when (state) {
                ImportState.NoGame -> "Per giocare serve la tua copia di Leisure Suit Larry in the Land of the Lounge Lizards (AGI)."
                is ImportState.Installed -> "Gioco installato: ${state.title}."
                is ImportState.Failed -> state.message
            },
            style = if (state is ImportState.Failed) centered.copy(color = Color(0xFFFF8A80)) else centered,
        )
        when {
            state is ImportState.Installed -> Unit
            onPickFolder == null -> BasicText("Su Android la scelta della cartella arriva più avanti.", style = centered)
            else -> Box(
                modifier = Modifier
                    .background(Color(0xFF2E7D32))
                    .clickable(onClick = onPickFolder)
                    .padding(horizontal = 24.dp, vertical = 12.dp),
            ) {
                BasicText("Scegli la cartella del gioco", style = centered)
            }
        }
    }
}

fun importStateFor(result: VerificationResult): ImportState = when (result) {
    is VerificationResult.Recognized -> ImportState.Installed(result.game.title)
    VerificationResult.NotAnAgiGame ->
        ImportState.Failed("Non trovo logdir in questa cartella. Scegli la cartella con i file del gioco.")
    VerificationResult.UnsupportedGame ->
        ImportState.Failed("È un gioco AGI, ma non ancora supportato.")
    is VerificationResult.MissingFiles ->
        ImportState.Failed("Mancano questi file: ${result.names.joinToString(", ")}.")
    is VerificationResult.DifferentFiles ->
        ImportState.Failed(
            "Questi file sono diversi da quelli della versione supportata: ${result.names.joinToString(", ")}. " +
                "Non ho copiato nulla.",
        )
}

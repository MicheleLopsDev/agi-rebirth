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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.michelelopsdev.agirebirth.content.AgiGame
import io.github.michelelopsdev.agirebirth.content.VerificationResult

// Cosa succede toccando un gioco dell'elenco.
enum class GameStatus(val label: String) {
    PLAYING("Riprendi la partita"),
    INSTALLED("Gioca"),
    TO_INSTALL("Scegli la cartella del gioco"),
    UNSUPPORTED("Non ancora supportato"),
}

// Tutte le avventure AGI, prima quelle che si possono giocare. Le altre si toccano lo stesso: il messaggio
// in alto dice che non sono ancora supportate.
@Composable
fun LibraryScreen(
    games: List<AgiGame>,
    statusOf: (AgiGame) -> GameStatus,
    message: String?,
    onAbout: () -> Unit,
    onChoose: (AgiGame) -> Unit,
) {
    Column(
        Modifier
            .fillMaxSize()
            .background(Color.Black)
            // Sotto può esserci una partita in pausa: i tocchi non devono arrivarle.
            .pointerInput(Unit) { detectTapGestures { } }
            .safeDrawingPadding()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            BasicText("AGI Rebirth", style = TextStyle(color = Color.White, fontSize = 24.sp))
            BarButton("Informazioni", onAbout)
        }
        BasicText(
            message ?: "Per giocare serve la tua copia originale del gioco.",
            style = TextStyle(color = if (message == null) Color(0xFFBBBBBB) else Color(0xFFFFFF55)),
        )
        LazyVerticalGrid(
            columns = GridCells.Adaptive(300.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(games.sortedBy { statusOf(it) == GameStatus.UNSUPPORTED }, key = { it.id }) { game ->
                GameEntry(game, statusOf(game)) { onChoose(game) }
            }
        }
    }
}

@Composable
private fun GameEntry(game: AgiGame, status: GameStatus, onClick: () -> Unit) {
    val supported = status != GameStatus.UNSUPPORTED
    Column(
        Modifier
            .fillMaxWidth()
            // Il fuoco resta alla partita in pausa, così dopo i tasti funzionano subito.
            .focusProperties { canFocus = false }
            .background(if (supported) Color(0xFF1B5E20) else Color(0xFF222222))
            .clickable(onClick = onClick)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        BasicText(
            game.title,
            style = TextStyle(color = if (supported) Color.White else Color(0xFFAAAAAA)),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        BasicText("${game.year} · ${status.label}", style = TextStyle(color = Color(0xFFAAAAAA), fontSize = 12.sp))
    }
}

// Com'è andata l'importazione; null se il gioco è stato copiato e si può giocare.
fun importProblem(result: VerificationResult): String? = when (result) {
    is VerificationResult.Recognized -> null
    VerificationResult.NotAnAgiGame -> "Non trovo logdir in questa cartella. Scegli la cartella con i file del gioco."
    VerificationResult.UnsupportedGame -> "È un gioco AGI, ma non ancora supportato."
    is VerificationResult.MissingFiles -> "Mancano questi file: ${result.names.joinToString(", ")}."
    is VerificationResult.DifferentFiles ->
        "Questi file sono diversi da quelli della versione supportata: ${result.names.joinToString(", ")}. Non ho copiato nulla."
}

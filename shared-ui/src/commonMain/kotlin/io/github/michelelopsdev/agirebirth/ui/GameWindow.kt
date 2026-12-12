package io.github.michelelopsdev.agirebirth.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import io.github.michelelopsdev.agirebirth.content.HelpSection

// Il gioco che gira: in alto i comandi per le prove, sotto lo schermo. Le frecce e il tastierino
// muovono Larry; la stessa freccia premuta di nuovo lo ferma, come nell'originale.
@Composable
fun GameWindow(
    game: RunningGame,
    onStart: (room: Int?) -> Unit,
    onShowPictures: () -> Unit,
    languages: LanguageMenu? = null,
    // L'elenco dei giochi copre la finestra: il gioco aspetta.
    covered: Boolean = false,
    onShowLibrary: (() -> Unit)? = null,
    help: List<HelpSection> = emptyList(),
) {
    var showHelp by remember { mutableStateOf(false) }
    var showLanguages by remember { mutableStateOf(false) }
    LaunchedEffect(game) { game.run() }
    LaunchedEffect(game, covered, showHelp) { game.paused = covered || showHelp }

    Column(Modifier.fillMaxSize().background(Color.Black).keyboardFor(game)) {
        Row(Modifier.fillMaxWidth().padding(8.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            if (onShowLibrary != null) TopCommand("Giochi", onShowLibrary)
            TopCommand("Dal titolo") { onStart(null) }
            TopCommand("Dalla strada") { onStart(STREET) }
            TopCommand("Stanze", onShowPictures)
            if (languages != null) TopCommand("Lingua: ${languageName(languages.current)}") { showLanguages = !showLanguages }
            if (help.isNotEmpty()) TopCommand("Aiuto") { showHelp = !showHelp }
            BasicText(game.ended ?: "Stanza ${game.room}", style = TextStyle(color = Color.White))
        }
        // Il gioco va avanti sotto: fermarlo a metà di una logica lo romperebbe.
        Box {
            PixelImage(game.image, Modifier.fillMaxSize())
            if (languages != null && showLanguages) LanguageRow(languages)
            if (showHelp) HelpScreen(help.filter { it.device != "phone" }) { showHelp = false }
        }
    }
}

// La stanza davanti a Lefty's, per provare il gioco senza rifare ogni volta il quiz sull'età.
internal const val STREET = 11

// Non prende mai il fuoco, così i tasti restano al gioco.
@Composable
internal fun TopCommand(label: String, onClick: () -> Unit) {
    BasicText(
        text = label,
        style = TextStyle(color = Color(0xFF55FFFF)),
        modifier = Modifier.focusProperties { canFocus = false }.clickable(onClick = onClick),
    )
}

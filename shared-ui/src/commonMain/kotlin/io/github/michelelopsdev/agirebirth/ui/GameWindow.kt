package io.github.michelelopsdev.agirebirth.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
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
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import io.github.michelelopsdev.agirebirth.engine.logic.AgiKey

// Il gioco che gira: in alto i comandi per le prove, sotto lo schermo. Le frecce e il tastierino
// muovono Larry; la stessa freccia premuta di nuovo lo ferma, come nell'originale.
@Composable
fun GameWindow(game: RunningGame, onStart: (room: Int?) -> Unit, onShowPictures: () -> Unit, languages: LanguageMenu? = null) {
    var showLanguages by remember { mutableStateOf(false) }
    val focus = remember { FocusRequester() }
    // Tenendo premuto un tasto il sistema lo ripete: senza questo elenco Larry partirebbe e si
    // fermerebbe di continuo.
    val held = remember { mutableSetOf<Key>() }
    LaunchedEffect(game) {
        focus.requestFocus()
        game.run()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .onFocusChanged { if (!it.hasFocus) held.clear() }
            .focusRequester(focus)
            .onKeyEvent { event ->
                if (event.type == KeyEventType.KeyUp) {
                    held.remove(event.key)
                    return@onKeyEvent false
                }
                if (event.type != KeyEventType.KeyDown) return@onKeyEvent false
                val key = agiKeyFor(event, game.asking) ?: return@onKeyEvent false
                // Backspace tenuto premuto deve continuare a cancellare.
                if (held.add(event.key) || key == AgiKey.BACKSPACE) game.press(key)
                true
            }
            .focusable(),
    ) {
        Row(Modifier.fillMaxWidth().padding(8.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            TopCommand("Dal titolo") { onStart(null) }
            TopCommand("Dalla strada") { onStart(STREET) }
            TopCommand("Stanze", onShowPictures)
            if (languages != null) TopCommand("Lingua: ${languageName(languages.current)}") { showLanguages = !showLanguages }
            BasicText(game.ended ?: "Stanza ${game.room}", style = TextStyle(color = Color.White))
        }
        // Il gioco va avanti sotto: fermarlo a metà di una logica lo romperebbe.
        Box {
            PixelImage(game.image, Modifier.fillMaxSize())
            if (languages != null && showLanguages) LanguageRow(languages)
        }
    }
}

// La stanza davanti a Lefty's, per provare il gioco senza rifare ogni volta il quiz sull'età.
private const val STREET = 11

// Non prende mai il fuoco, così i tasti restano al gioco.
@Composable
internal fun TopCommand(label: String, onClick: () -> Unit) {
    BasicText(
        text = label,
        style = TextStyle(color = Color(0xFF55FFFF)),
        modifier = Modifier.focusProperties { canFocus = false }.clickable(onClick = onClick),
    )
}

package io.github.michelelopsdev.agirebirth.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import io.github.michelelopsdev.agirebirth.engine.logic.AgiKey

// Il gioco sul telefono, in orizzontale, con i controlli sopra. Le scelte sui controlli stanno in settingsPath.
@Composable
fun PhoneScreen(
    game: RunningGame,
    settingsPath: String,
    onStart: (room: Int?) -> Unit,
    // L'elenco dei giochi copre lo schermo: il gioco aspetta.
    covered: Boolean = false,
    onShowLibrary: () -> Unit = {},
) {
    var settings by remember { mutableStateOf(TouchSettings.load(settingsPath)) }
    var controlsOpen by remember { mutableStateOf(false) }
    LaunchedEffect(game) { game.run() }
    // Mentre si sistemano i controlli Larry non deve correre pericoli.
    LaunchedEffect(game, controlsOpen, covered) {
        game.paused = controlsOpen || covered
        if (covered) game.silence()
    }

    fun start(room: Int?) {
        controlsOpen = false
        onStart(room)
    }

    fun showLibrary() {
        controlsOpen = false
        onShowLibrary()
    }

    Box(Modifier.fillMaxSize().background(Color.Black).keyboardFor(game).safeDrawingPadding()) {
        PixelImage(
            image = game.image,
            side = TouchLayout.MIN_SIDE,
            modifier = Modifier
                .fillMaxSize()
                .semantics { contentDescription = "Schermo di gioco" }
                // Un tocco chiude i messaggi. Mentre il gioco fa una domanda manderebbe una risposta vuota.
                .pointerInput(game) { detectTapGestures { if (!game.asking) game.press(AgiKey.ENTER) } },
        )
        game.ended?.let {
            BasicText(it, style = TextStyle(color = Color.White), modifier = Modifier.align(Alignment.TopCenter).background(Color.Black).padding(8.dp))
        }
        TouchControls(
            settings = settings,
            onSettings = {
                settings = it
                it.save(settingsPath)
            },
            open = controlsOpen,
            onOpen = { controlsOpen = it },
            onPress = game::press,
            // Gli ultimi due sono per le prove, finché non si possono scrivere le risposte al quiz.
            moreCommands = listOf("Giochi" to ::showLibrary, "Dal titolo" to { start(null) }, "Dalla strada" to { start(STREET) }),
        )
    }
}

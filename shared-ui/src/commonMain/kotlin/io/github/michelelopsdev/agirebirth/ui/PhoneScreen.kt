package io.github.michelelopsdev.agirebirth.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import io.github.michelelopsdev.agirebirth.engine.logic.AgiKey

// Il gioco sul telefono, in orizzontale: la croce sotto il pollice sinistro, i pulsanti a destra.
@Composable
fun PhoneScreen(game: RunningGame, onStart: (room: Int?) -> Unit) {
    LaunchedEffect(game) { game.run() }
    Row(
        modifier = Modifier.fillMaxSize().background(Color.Black).keyboardFor(game).safeDrawingPadding(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        DirectionPad(onPress = game::press, modifier = Modifier.size(PAD_WIDTH))
        PixelImage(
            image = game.image,
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .semantics { contentDescription = "Schermo di gioco" }
                // Un tocco chiude i messaggi. Mentre il gioco fa una domanda manderebbe una risposta vuota.
                .pointerInput(game) { detectTapGestures { if (!game.asking) game.press(AgiKey.ENTER) } },
        )
        Column(Modifier.width(BUTTONS_WIDTH).padding(horizontal = 4.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            // Per le prove, finché non si possono scrivere le risposte al quiz.
            PhoneButton("Dal titolo") { onStart(null) }
            PhoneButton("Dalla strada") { onStart(STREET) }
            game.ended?.let { BasicText(it, style = TextStyle(color = Color.White)) }
        }
    }
}

// Non prende mai il fuoco, così una tastiera collegata continua a comandare il gioco.
@Composable
internal fun PhoneButton(label: String, onClick: () -> Unit) {
    BasicText(
        text = label,
        style = TextStyle(color = Color(0xFF55FFFF), textAlign = TextAlign.Center),
        modifier = Modifier
            .fillMaxWidth()
            .focusProperties { canFocus = false }
            .background(Color(0xFF222222))
            .clickable(onClick = onClick)
            .padding(vertical = 14.dp),
    )
}

// I lati sono stretti apposta: su uno schermo alto 1080 pixel il gioco ci sta ingrandito 5 volte e non 4.
private val PAD_WIDTH = 136.dp
private val BUTTONS_WIDTH = 100.dp

package io.github.michelelopsdev.agirebirth.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.michelelopsdev.agirebirth.content.HelpSection

// Come si gioca. Copre il gioco, che intanto aspetta.
@Composable
fun HelpScreen(sections: List<HelpSection>, onClose: () -> Unit) {
    Column(
        Modifier
            .fillMaxSize()
            .background(Color.Black)
            .pointerInput(Unit) { detectTapGestures { } }
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        // Fuori dalla parte che scorre, così si trova sempre.
        Column(Modifier.align(Alignment.End)) { BarButton("Torna al gioco", onClose) }
        Column(
            Modifier.fillMaxWidth().weight(1f).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            for (section in sections) {
                BasicText(
                    section.title,
                    style = TextStyle(color = Color(0xFFFFFF55), fontSize = 18.sp),
                    modifier = Modifier.padding(top = 8.dp),
                )
                for (line in section.lines) {
                    BasicText(line, style = TextStyle(color = Color.White, fontSize = 15.sp))
                }
            }
        }
    }
}

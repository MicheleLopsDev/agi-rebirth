package io.github.michelelopsdev.agirebirth.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.michelelopsdev.agirebirth.content.QuickCommands
import io.github.michelelopsdev.agirebirth.engine.logic.Question

// Dove si scrive sul telefono: un comando, la risposta a una domanda oppure, con singleKey, un tasto solo,
// che parte appena lo si tocca.
// "+" chiude la tastiera e mostra le parole pronte.
@Composable
fun CommandField(
    question: Question?,
    singleKey: Boolean,
    onWrite: (String) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    quickCommands: QuickCommands? = null,
) {
    val proposed = question?.proposed.orEmpty()
    var value by remember(question) { mutableStateOf(TextFieldValue(proposed, TextRange(0, proposed.length))) }
    var showQuick by remember { mutableStateOf(false) }
    val focus = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current
    LaunchedEffect(question, showQuick) {
        if (showQuick) {
            focusManager.clearFocus()
        } else {
            // Il testo appena cambiato va prima disegnato, altrimenti il campo cerca il cursore dove non c'è.
            withFrameNanos { }
            focus.requestFocus()
        }
    }
    fun send() = if (value.text.isBlank() && question == null) onClose() else onWrite(value.text.trim())

    Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        BasicText(
            text = when {
                singleKey -> "Premi un tasto"
                // Al telefono il gioco mette solo un segno davanti alla risposta.
                question != null -> question.text.trim().takeIf { text -> text.any { it.isLetter() } } ?: "Rispondi"
                else -> "Che cosa fa Larry?"
            },
            style = TextStyle(color = Color.White, fontSize = 16.sp),
        )
        BasicTextField(
            value = value,
            onValueChange = {
                if (singleKey && it.text.isNotEmpty()) onWrite(it.text.takeLast(1))
                else value = it.copy(text = it.text.take(LONGEST_COMMAND))
            },
            singleLine = true,
            textStyle = TextStyle(color = Color.White, fontSize = 18.sp),
            cursorBrush = SolidColor(Color.White),
            // Le correzioni automatiche cambierebbero le parole che il gioco conosce.
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.None,
                autoCorrectEnabled = false,
                keyboardType = if (question?.digitsOnly == true) KeyboardType.Number else KeyboardType.Text,
                imeAction = ImeAction.Send,
            ),
            keyboardActions = KeyboardActions(onSend = { send() }),
            modifier = Modifier
                .fillMaxWidth()
                .focusRequester(focus)
                // Chi tocca il campo vuole la tastiera.
                .onFocusChanged { if (it.isFocused) showQuick = false }
                .semantics { contentDescription = "Comando" }
                .background(Color(0xFF333333), RoundedCornerShape(8.dp))
                .padding(12.dp),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (!singleKey) BarButton("Invia") { send() }
            BarButton("Chiudi", onClose)
            if (quickCommands != null && question == null && !singleKey) {
                BarButton(if (showQuick) "Tastiera" else "+ Parole") { showQuick = !showQuick }
            }
        }
        if (showQuick && quickCommands != null) {
            QuickCommandPanel(quickCommands, onWrite, onBegin = {
                value = TextFieldValue("$it ", TextRange(it.length + 1))
                showQuick = false
            })
        }
    }
}

// I comandi da finire hanno i puntini.
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun QuickCommandPanel(commands: QuickCommands, onWrite: (String) -> Unit, onBegin: (String) -> Unit) {
    FlowRow(
        Modifier.verticalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        for (command in commands.whole) BarButton(command) { onWrite(command) }
        for (command in commands.toFinish) BarButton("$command …") { onBegin(command) }
    }
}

// Quanto ci sta nella riga dei comandi del gioco.
private const val LONGEST_COMMAND = 38

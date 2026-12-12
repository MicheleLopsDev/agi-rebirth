package io.github.michelelopsdev.agirebirth.ui

import androidx.compose.foundation.focusable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import io.github.michelelopsdev.agirebirth.engine.logic.AgiKey

// I tasti premuti arrivano al gioco: la tastiera del PC, o quella collegata al telefono.
@Composable
internal fun Modifier.keyboardFor(game: RunningGame, active: Boolean = true): Modifier {
    val focus = remember { FocusRequester() }
    // Tenendo premuto un tasto il sistema lo ripete: senza questo elenco Larry partirebbe e si
    // fermerebbe di continuo.
    val held = remember { mutableSetOf<Key>() }
    // Con active = false scrive qualcun altro, come il campo dei comandi.
    LaunchedEffect(game, active) { if (active) focus.requestFocus() }
    return this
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
        .focusable()
}

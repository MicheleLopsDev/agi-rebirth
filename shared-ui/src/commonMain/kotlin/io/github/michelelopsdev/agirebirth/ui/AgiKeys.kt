package io.github.michelelopsdev.agirebirth.ui

import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.isAltPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.utf16CodePoint
import io.github.michelelopsdev.agirebirth.engine.logic.AgiKey

// Da un tasto della finestra al tasto come lo conosce il gioco; null se il gioco non lo userebbe.
fun agiKeyFor(event: KeyEvent): AgiKey? {
    SPECIAL_KEYS[event.key]?.let { return it }
    val character = event.utf16CodePoint
    if (event.isAltPressed) return AgiKey.alt(character.toChar())
    return if (character in 1..255) AgiKey(character) else null
}

private val SPECIAL_KEYS = mapOf(
    Key.DirectionUp to AgiKey.UP,
    Key.DirectionRight to AgiKey.RIGHT,
    Key.DirectionDown to AgiKey.DOWN,
    Key.DirectionLeft to AgiKey.LEFT,
    Key.PageUp to AgiKey.UP_RIGHT,
    Key.PageDown to AgiKey.DOWN_RIGHT,
    Key.MoveEnd to AgiKey.DOWN_LEFT,
    Key.MoveHome to AgiKey.UP_LEFT,
    // Il tastierino numerico senza e con Bloc Num.
    Key.NumPadDirectionUp to AgiKey.UP,
    Key.NumPadDirectionRight to AgiKey.RIGHT,
    Key.NumPadDirectionDown to AgiKey.DOWN,
    Key.NumPadDirectionLeft to AgiKey.LEFT,
    Key.NumPadPageUp to AgiKey.UP_RIGHT,
    Key.NumPadPageDown to AgiKey.DOWN_RIGHT,
    Key.NumPadMoveEnd to AgiKey.DOWN_LEFT,
    Key.NumPadMoveHome to AgiKey.UP_LEFT,
    Key.NumPad8 to AgiKey.UP,
    Key.NumPad9 to AgiKey.UP_RIGHT,
    Key.NumPad6 to AgiKey.RIGHT,
    Key.NumPad3 to AgiKey.DOWN_RIGHT,
    Key.NumPad2 to AgiKey.DOWN,
    Key.NumPad1 to AgiKey.DOWN_LEFT,
    Key.NumPad4 to AgiKey.LEFT,
    Key.NumPad7 to AgiKey.UP_LEFT,
    Key.NumPad5 to AgiKey.STOP,
    Key.Enter to AgiKey.ENTER,
    Key.NumPadEnter to AgiKey.ENTER,
    Key.Escape to AgiKey.ESCAPE,
    Key.Tab to AgiKey.TAB,
    Key.F1 to AgiKey.function(1),
    Key.F2 to AgiKey.function(2),
    Key.F3 to AgiKey.function(3),
    Key.F4 to AgiKey.function(4),
    Key.F5 to AgiKey.function(5),
    Key.F6 to AgiKey.function(6),
    Key.F7 to AgiKey.function(7),
    Key.F8 to AgiKey.function(8),
    Key.F9 to AgiKey.function(9),
    Key.F10 to AgiKey.function(10),
)

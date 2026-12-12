package io.github.michelelopsdev.agirebirth.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import io.github.michelelopsdev.agirebirth.content.HelpSection
import io.github.michelelopsdev.agirebirth.content.QuickCommands
import io.github.michelelopsdev.agirebirth.content.RoomKeys
import io.github.michelelopsdev.agirebirth.engine.logic.AgiKey
import io.github.michelelopsdev.agirebirth.engine.logic.Writing

// Quello che può coprire il gioco, una cosa alla volta.
private enum class Panel { NONE, CONTROLS, WRITING, HELP, LANGUAGES }

// Il gioco sul telefono, in orizzontale, con i controlli sopra. Le scelte sui controlli stanno in settingsPath.
@Composable
fun PhoneScreen(
    game: RunningGame,
    settingsPath: String,
    onStart: (room: Int?) -> Unit,
    // L'elenco dei giochi copre lo schermo: il gioco aspetta.
    covered: Boolean = false,
    onShowLibrary: () -> Unit = {},
    languages: LanguageMenu? = null,
    help: List<HelpSection> = emptyList(),
    roomKeys: List<RoomKeys> = emptyList(),
    quickCommands: QuickCommands? = null,
) {
    var settings by remember { mutableStateOf(TouchSettings.load(settingsPath)) }
    fun change(newSettings: TouchSettings) {
        settings = newSettings
        newSettings.save(settingsPath)
    }
    // La prima volta si sceglie la lingua e poi si legge l'aiuto, già in quella lingua.
    val firstTime = help.isNotEmpty() && !settings.helpSeen
    var panel by remember {
        mutableStateOf(
            when {
                firstTime && languages != null && languages.current == null -> Panel.LANGUAGES
                firstTime -> Panel.HELP
                else -> Panel.NONE
            },
        )
    }
    LaunchedEffect(game) { game.run() }
    // Con un pannello aperto Larry non deve correre pericoli.
    LaunchedEffect(game, panel, covered) { game.paused = covered || panel != Panel.NONE }
    // A una domanda si risponde scrivendo: il campo si apre da solo.
    LaunchedEffect(game.question) { if (game.question != null && panel == Panel.NONE) panel = Panel.WRITING }

    // Il gioco riparte subito, altrimenti non sentirebbe i tasti che seguono.
    fun resume() {
        panel = Panel.NONE
        game.paused = false
    }

    fun press(key: AgiKey) {
        if (key != AgiKey.RELEASED) resume()
        game.press(key)
    }

    // Con un messaggio o un menu aperto non si può scrivere: il pulsante prima lo chiude.
    fun startWriting() = if (game.writing == Writing.NOTHING) press(AgiKey.ESCAPE) else panel = Panel.WRITING

    Box(Modifier.fillMaxSize().background(Color.Black).keyboardFor(game, active = panel != Panel.WRITING).safeDrawingPadding()) {
        if (panel == Panel.WRITING) {
            // La tastiera copre metà schermo: il gioco si rimpicciolisce a sinistra, e accanto si scrive.
            Row(Modifier.fillMaxSize().padding(8.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                // Qui conta vederlo grande, anche se i punti non vengono tutti uguali.
                Image(game.image, contentDescription = null, Modifier.weight(1f).fillMaxHeight(), contentScale = ContentScale.Fit)
                CommandField(
                    quickCommands = quickCommands,
                    question = game.question,
                    singleKey = game.writing == Writing.SINGLE_KEY,
                    onWrite = {
                        resume()
                        game.write(it)
                    },
                    onClose = ::resume,
                    modifier = Modifier.weight(1f),
                )
            }
            return@Box
        }
        PixelImage(
            image = game.image,
            side = TouchLayout.MIN_SIDE,
            modifier = Modifier
                .fillMaxSize()
                .semantics { contentDescription = "Schermo di gioco" }
                // Un tocco fa camminare Larry o chiude i messaggi. Mentre il gioco fa una domanda fa scrivere la risposta.
                .pointerInput(game) {
                    detectTapGestures { touch ->
                        if (game.asking) {
                            startWriting()
                        } else {
                            val side = TouchLayout.MIN_SIDE.roundToPx()
                            game.touch(TouchLayout.touchedPoint(touch.x, touch.y, size.width, size.height, game.image.width, game.image.height, side))
                        }
                    }
                },
        )
        game.ended?.let {
            BasicText(it, style = TextStyle(color = Color.White), modifier = Modifier.align(Alignment.TopCenter).background(Color.Black).padding(8.dp))
        }
        TouchControls(
            settings = settings,
            onSettings = ::change,
            open = panel == Panel.CONTROLS,
            onOpen = { if (it) panel = Panel.CONTROLS else resume() },
            onPress = ::press,
            onWrite = ::startWriting,
            onHelp = { panel = Panel.HELP },
            moreCommands = listOfNotNull(
                "Giochi" to {
                    panel = Panel.NONE
                    onShowLibrary()
                },
                languages?.let { "Lingua: ${languageName(it.current)}" to { panel = Panel.LANGUAGES } },
                "Dal titolo" to {
                    resume()
                    onStart(null)
                },
                // Per le prove, senza rifare il quiz.
                "Dalla strada" to {
                    resume()
                    onStart(STREET)
                },
            ),
        )
        if (panel == Panel.NONE) {
            RoomKeyRow(buttonsFor(roomKeys, game.room, game.writing), ::press, Modifier.align(BESIDE_THE_INPUT_LINE))
        }
        if (panel == Panel.LANGUAGES && languages != null) {
            Row(Modifier.align(Alignment.TopCenter)) { LanguageRow(languages, onClose = { if (firstTime) panel = Panel.HELP else resume() }) }
        }
        if (panel == Panel.HELP) {
            HelpScreen(help.filter { it.device != "pc" }) {
                if (!settings.helpSeen) change(settings.copy(helpSeen = true))
                resume()
            }
        }
    }
}

// In basso, a destra del testo che il gioco scrive nella riga dei comandi.
private val BESIDE_THE_INPUT_LINE = BiasAlignment(horizontalBias = 0.6f, verticalBias = 1f)

// I pulsanti che servono in questa stanza, con i tasti che premono. Dove si scrivono comandi solo i tasti F:
// una lettera finirebbe nella riga dei comandi.
internal fun buttonsFor(roomKeys: List<RoomKeys>, room: Int, writing: Writing): Map<String, List<AgiKey>> {
    val buttons = roomKeys.filter { room in it.rooms }.flatMap { it.buttons.entries }
    return buttons.filter { (_, keys) ->
        when (writing) {
            Writing.COMMAND -> keys.all { it.startsWith("F") }
            Writing.SINGLE_KEY -> keys.none { it.startsWith("F") }
            else -> false
        }
    }.associate { (label, keys) -> label to keys.map(::agiKeyNamed) }
}

@Composable
private fun RoomKeyRow(buttons: Map<String, List<AgiKey>>, onPress: (AgiKey) -> Unit, modifier: Modifier) {
    Row(modifier.padding(4.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        for ((label, keys) in buttons) BarButton(label) { keys.forEach(onPress) }
    }
}

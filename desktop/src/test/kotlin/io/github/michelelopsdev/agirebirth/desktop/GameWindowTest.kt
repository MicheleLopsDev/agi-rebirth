package io.github.michelelopsdev.agirebirth.desktop

import androidx.compose.ui.graphics.toAwtImage
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.DesktopComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.runDesktopComposeUiTest
import io.github.michelelopsdev.agirebirth.content.GameInstaller
import io.github.michelelopsdev.agirebirth.content.SaveStore
import io.github.michelelopsdev.agirebirth.content.loadGameFont
import io.github.michelelopsdev.agirebirth.content.loadSupportedGames
import io.github.michelelopsdev.agirebirth.content.parseCatalog
import io.github.michelelopsdev.agirebirth.content.readGameFolder
import io.github.michelelopsdev.agirebirth.content.translationFor
import io.github.michelelopsdev.agirebirth.engine.logic.AgiKey
import io.github.michelelopsdev.agirebirth.ui.App
import io.github.michelelopsdev.agirebirth.ui.GameWindow
import io.github.michelelopsdev.agirebirth.ui.RunningGame
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import io.github.michelelopsdev.agirebirth.engine.sound.SoundOutput
import io.github.michelelopsdev.agirebirth.engine.sound.SoundResource
import java.io.File
import javax.imageio.ImageIO
import kotlin.io.path.createTempDirectory
import kotlin.test.Test
import kotlin.test.assertEquals

// Il gioco nella finestra, con le schermate salvate nella cartella build del progetto.
// Il tempo del test è finto: advanceTimeBy fa passare i secondi di gioco in un attimo.
@OptIn(ExperimentalTestApi::class)
class GameWindowTest {
    @Test
    fun `il titolo si anima e dalla strada Larry arriva al vicolo`() {
        val gameFolder = System.getProperty("agi.game.dir") ?: return println("GameWindowTest saltato: manca agi.game.dir")
        val files = readGameFolder(File(gameFolder))
        runDesktopComposeUiTest(width = 680, height = 440) {
            mainClock.autoAdvance = false
            var game by mutableStateOf(RunningGame(files, loadGameFont(), startRoom = null))
            setContent { GameWindow(game, onStart = { room -> game = RunningGame(files, loadGameFont(), room) }, onShowPictures = {}) }
            mainClock.advanceTimeBy(10_000)
            onNodeWithText("Stanza 1").assertExists()
            save("titolo")

            onNodeWithText("Dalla strada").performClick()
            mainClock.advanceTimeBy(1_000)
            onNodeWithText("Stanza 11").assertExists()
            // Il clic non deve togliere i tasti al gioco.
            onRoot().performKeyInput { pressKey(Key.DirectionDown) }
            mainClock.advanceTimeBy(700)
            onRoot().performKeyInput { pressKey(Key.DirectionRight) }
            mainClock.advanceTimeBy(2_000)
            save("strada")
            mainClock.advanceTimeBy(9_000)
            onNodeWithText("Stanza 9").assertExists()
            save("vicolo")
        }
    }

    @Test
    fun `i messaggi si leggono e Invio li chiude`() {
        val gameFolder = System.getProperty("agi.game.dir") ?: return println("GameWindowTest saltato: manca agi.game.dir")
        val files = readGameFolder(File(gameFolder))
        runDesktopComposeUiTest(width = 680, height = 440) {
            mainClock.autoAdvance = false
            val game = RunningGame(files, loadGameFont(), startRoom = null)
            setContent { GameWindow(game, onStart = {}, onShowPictures = {}) }
            mainClock.advanceTimeBy(13_000)
            save("titolo-con-testo", session = "6a")
            onRoot().performKeyInput { pressKey(Key.Enter) }
            mainClock.advanceTimeBy(1_000)
            save("messaggio", session = "6a")
            // Finché il messaggio non è letto il gioco non va avanti.
            mainClock.advanceTimeBy(5_000)
            onNodeWithText("Il gioco è finito.").assertDoesNotExist()
            // L'avviso, l'età lasciata vuota e il messaggio per chi è troppo giovane.
            repeat(3) {
                onRoot().performKeyInput { pressKey(Key.Enter) }
                mainClock.advanceTimeBy(1_000)
            }
            onNodeWithText("Il gioco è finito.").assertExists()
        }
    }

    @Test
    fun `F1 mostra l'aiuto a schermo intero`() {
        val gameFolder = System.getProperty("agi.game.dir") ?: return println("GameWindowTest saltato: manca agi.game.dir")
        val files = readGameFolder(File(gameFolder))
        runDesktopComposeUiTest(width = 680, height = 440) {
            mainClock.autoAdvance = false
            val game = RunningGame(files, loadGameFont(), startRoom = 11)
            setContent { GameWindow(game, onStart = {}, onShowPictures = {}) }
            mainClock.advanceTimeBy(1_000)
            game.press(AgiKey.alt('x')!!)
            game.press(AgiKey.function(1))
            mainClock.advanceTimeBy(1_000)
            save("aiuto", session = "6a")
        }
    }

    @Test
    fun `si scrive un comando e il gioco risponde`() {
        val gameFolder = System.getProperty("agi.game.dir") ?: return println("GameWindowTest saltato: manca agi.game.dir")
        val files = readGameFolder(File(gameFolder))
        runDesktopComposeUiTest(width = 680, height = 440) {
            mainClock.autoAdvance = false
            val game = RunningGame(files, loadGameFont(), startRoom = 11)
            setContent { GameWindow(game, onStart = {}, onShowPictures = {}) }
            mainClock.advanceTimeBy(1_000)
            onRoot().performKeyInput { listOf(Key.L, Key.O, Key.O, Key.K).forEach { pressKey(it) } }
            mainClock.advanceTimeBy(500)
            save("comando", session = "6b")
            onRoot().performKeyInput { pressKey(Key.Enter) }
            mainClock.advanceTimeBy(500)
            save("risposta", session = "6b")
        }
    }

    @Test
    fun `il quiz chiede l'età e fa le domande`() {
        val gameFolder = System.getProperty("agi.game.dir") ?: return println("GameWindowTest saltato: manca agi.game.dir")
        val files = readGameFolder(File(gameFolder))
        runDesktopComposeUiTest(width = 680, height = 440) {
            mainClock.autoAdvance = false
            val game = RunningGame(files, loadGameFont(), startRoom = null)
            setContent { GameWindow(game, onStart = {}, onShowPictures = {}) }
            mainClock.advanceTimeBy(1_000)
            // Titolo, avviso; poi l'età con il tastierino numerico, e il messaggio che presenta le domande.
            repeat(2) {
                onRoot().performKeyInput { pressKey(Key.Enter) }
                mainClock.advanceTimeBy(500)
            }
            onRoot().performKeyInput { listOf(Key.NumPad4, Key.NumPad2).forEach { pressKey(it) } }
            mainClock.advanceTimeBy(500)
            save("eta", session = "6b")
            repeat(2) {
                onRoot().performKeyInput { pressKey(Key.Enter) }
                mainClock.advanceTimeBy(500)
            }
            save("quiz", session = "6b")
            onNodeWithText("Stanza 6").assertExists()
        }
    }

    @Test
    fun `menu, tasche e un oggetto da vicino`() {
        val gameFolder = System.getProperty("agi.game.dir") ?: return println("GameWindowTest saltato: manca agi.game.dir")
        val files = readGameFolder(File(gameFolder))
        runDesktopComposeUiTest(width = 680, height = 440) {
            mainClock.autoAdvance = false
            val game = RunningGame(files, loadGameFont(), startRoom = 11)
            setContent { GameWindow(game, onStart = {}, onShowPictures = {}) }
            fun press(keys: List<Key>) = keys.forEach {
                onRoot().performKeyInput { pressKey(it) }
                mainClock.advanceTimeBy(300)
            }
            mainClock.advanceTimeBy(1_000)
            game.press(AgiKey.alt('x')!!)
            mainClock.advanceTimeBy(300)
            press(listOf(Key.Escape, Key.DirectionRight))
            save("menu", session = "6c")
            // Action, See Object.
            press(listOf(Key.DirectionRight, Key.DirectionDown, Key.Enter))
            save("tasche", session = "6c")
            press(listOf(Key.Enter))
            save("oggetto", session = "6c")
            press(listOf(Key.Enter, Key.Escape, Key.DirectionRight))
            save("menu-special", session = "6c")
        }
    }

    @Test
    fun `il tema parte con il titolo, F2 lo spegne e una partita nuova lo fa ripartire`() {
        val gameFolder = System.getProperty("agi.game.dir") ?: return println("GameWindowTest saltato: manca agi.game.dir")
        val files = readGameFolder(File(gameFolder))
        // Le casse finte ricordano solo il suono che si sentirebbe adesso.
        var playing: Int? = null
        val output = object : SoundOutput {
            override fun play(sound: SoundResource) {
                playing = sound.number
            }

            override fun stop() {
                playing = null
            }

            override fun pause() = Unit

            override fun resume() = Unit
        }
        runDesktopComposeUiTest(width = 680, height = 440) {
            mainClock.autoAdvance = false
            fun newGame(room: Int?) = RunningGame(files, loadGameFont(), room, output)
            var game by mutableStateOf(newGame(null))
            var open by mutableStateOf(true)
            setContent { if (open) GameWindow(game, onStart = { room -> game = newGame(room) }, onShowPictures = { open = false }) }
            mainClock.advanceTimeBy(2_000)
            assertEquals(21, playing)
            onNodeWithText("Dal titolo").performClick()
            mainClock.advanceTimeBy(2_000)
            assertEquals(21, playing)
            onRoot().performKeyInput { pressKey(Key.F2) }
            mainClock.advanceTimeBy(500)
            assertEquals(null, playing)
            onNodeWithText("Dal titolo").performClick()
            mainClock.advanceTimeBy(2_000)
            assertEquals(21, playing)
            // La prima volta sulla strada il gioco suona di nuovo il tema.
            onNodeWithText("Dalla strada").performClick()
            mainClock.advanceTimeBy(1_000)
            assertEquals(21, playing)
            onNodeWithText("Stanze").performClick()
            mainClock.advanceTimeBy(100)
            assertEquals(null, playing)
        }
    }

    @Test
    fun `il gioco in italiano`() {
        val gameFolder = System.getProperty("agi.game.dir") ?: return println("GameWindowTest saltato: manca agi.game.dir")
        val strings = System.getProperty("agi.translation") ?: return println("GameWindowTest saltato: manca agi.translation")
        val files = readGameFolder(File(gameFolder))
        val translation = translationFor(loadSupportedGames().first(), parseCatalog(File(strings).readText()))!!
        runDesktopComposeUiTest(width = 680, height = 440) {
            mainClock.autoAdvance = false
            val game = RunningGame(files, loadGameFont(), startRoom = 11, translation = translation)
            setContent { GameWindow(game, onStart = {}, onShowPictures = {}) }
            fun press(keys: List<Key>) = keys.forEach {
                onRoot().performKeyInput { pressKey(it) }
                mainClock.advanceTimeBy(300)
            }
            mainClock.advanceTimeBy(1_000)
            press(listOf(Key.G, Key.U, Key.A, Key.R, Key.D, Key.A, Key.Enter))
            save("messaggio", session = "8a")
            press(listOf(Key.Enter, Key.Enter))
            game.press(AgiKey.alt('x')!!)
            mainClock.advanceTimeBy(300)
            press(listOf(Key.Escape))
            save("menu-sierra", session = "8a")
            press(listOf(Key.DirectionRight, Key.DirectionRight))
            save("menu-azioni", session = "8a")
            press(listOf(Key.DirectionDown, Key.Enter))
            save("tasche", session = "8a")
            press(listOf(Key.Enter))
            save("oggetto", session = "8a")
            press(listOf(Key.Enter, Key.Escape, Key.DirectionRight))
            save("menu-speciale", session = "8a")
            press(listOf(Key.Escape, Key.F1))
            save("aiuto", session = "8a")
        }
    }

    @Test
    fun `si salva, si chiude la finestra e si riprende dal titolo`() {
        val gameFolder = System.getProperty("agi.game.dir") ?: return println("GameWindowTest saltato: manca agi.game.dir")
        val strings = System.getProperty("agi.translation") ?: return println("GameWindowTest saltato: manca agi.translation")
        val files = readGameFolder(File(gameFolder))
        val larry = loadSupportedGames().first()
        val translation = translationFor(larry, parseCatalog(File(strings).readText()))!!
        val dataFolder = createTempDirectory("agi-saves").toFile()

        fun inWindow(startRoom: Int?, play: DesktopComposeUiTest.(RunningGame, (Key) -> Unit) -> Unit) =
            runDesktopComposeUiTest(width = 680, height = 440) {
                mainClock.autoAdvance = false
                val game = RunningGame(files, loadGameFont(), startRoom, translation = translation, saveSlots = SaveStore(dataFolder.path, larry))
                setContent { GameWindow(game, onStart = {}, onShowPictures = {}) }
                mainClock.advanceTimeBy(2_000)
                play(game) { key ->
                    onRoot().performKeyInput { pressKey(key) }
                    mainClock.advanceTimeBy(300)
                }
            }
        try {
            inWindow(startRoom = 11) { _, press ->
                listOf(Key.F5, Key.DirectionDown).forEach(press)
                save("posti", session = "8c")
                listOf(Key.Enter, Key.S, Key.T, Key.R, Key.A, Key.D, Key.A).forEach(press)
                save("descrizione", session = "8c")
                press(Key.Enter)
                save("salvata", session = "8c")
            }
            inWindow(startRoom = null) { game, press ->
                onNodeWithText("Stanza 1").assertExists()
                game.press(AgiKey.alt('x')!!)
                mainClock.advanceTimeBy(300)
                press(Key.F7)
                save("riprendi", session = "8c")
                press(Key.Enter)
                onNodeWithText("Stanza 11").assertExists()
                save("ripresa", session = "8c")
            }
        } finally {
            dataFolder.deleteRecursively()
        }
    }

    @Test
    fun `si importa una traduzione e la partita continua in italiano`() {
        val gameFolder = System.getProperty("agi.game.dir") ?: return println("GameWindowTest saltato: manca agi.game.dir")
        val strings = System.getProperty("agi.translation") ?: return println("GameWindowTest saltato: manca agi.translation")
        val dataFolder = createTempDirectory("agi-language").toFile()
        GameInstaller(dataFolder.path, loadSupportedGames()).install(readGameFolder(File(gameFolder)))
        var picked = "non è una traduzione".encodeToByteArray()

        fun inWindow(play: DesktopComposeUiTest.() -> Unit) = runDesktopComposeUiTest(width = 680, height = 440) {
            mainClock.autoAdvance = false
            setContent { App(dataFolder.path, pickGameFolder = null, pickTranslation = { onPicked -> onPicked(picked) }, download = { null }) }
            mainClock.advanceTimeBy(1_000)
            onNodeWithText("1987 · Gioca").performClick()
            mainClock.advanceTimeBy(1_000)
            play()
        }
        fun DesktopComposeUiTest.click(text: String) {
            onNodeWithText(text).performClick()
            mainClock.advanceTimeBy(500)
        }
        fun DesktopComposeUiTest.press(keys: List<Key>) = keys.forEach {
            onRoot().performKeyInput { pressKey(it) }
            mainClock.advanceTimeBy(300)
        }
        try {
            inWindow {
                click("Dalla strada")
                click("Lingua: Inglese")
                click("Importa una traduzione")
                onNodeWithText("Questo file non è una traduzione di questo gioco.").assertExists()

                picked = File(strings).readBytes()
                click("Importa una traduzione")
                onNodeWithText("Lingua: Italiano").assertExists()
                onNodeWithText("Stanza 11").assertExists()
                save("continua-in-italiano", session = "8d")
                press(listOf(Key.G, Key.U, Key.A, Key.R, Key.D, Key.A, Key.Enter))
                save("messaggio", session = "8d")

                // "Guarda" dà due messaggi: la lingua cambia quando si è chiuso anche il secondo.
                click("Inglese")
                press(listOf(Key.Enter))
                onNodeWithText("Cambio lingua appena rispondi al gioco.").assertExists()
                press(listOf(Key.Enter))
                onNodeWithText("Cambio lingua appena rispondi al gioco.").assertDoesNotExist()
                onNodeWithText("Stanza 11").assertExists()
                press(listOf(Key.L, Key.O, Key.O, Key.K, Key.Enter))
                save("di-nuovo-inglese", session = "8d")
                press(listOf(Key.Enter, Key.Enter))
                click("Italiano")
            }
            inWindow { onNodeWithText("Lingua: Italiano").assertExists() }
        } finally {
            dataFolder.deleteRecursively()
        }
    }

    private fun DesktopComposeUiTest.save(name: String, session: String = "5d") {
        val buildFolder = File(System.getProperty("agi.build.dir") ?: "build")
        ImageIO.write(onRoot().captureToImage().toAwtImage(), "png", File(buildFolder, "screenshot-sessione-$session-$name.png"))
    }
}

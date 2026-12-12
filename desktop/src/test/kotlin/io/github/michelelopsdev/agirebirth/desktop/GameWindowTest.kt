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
import io.github.michelelopsdev.agirebirth.content.loadGameFont
import io.github.michelelopsdev.agirebirth.content.readGameFolder
import io.github.michelelopsdev.agirebirth.engine.logic.AgiKey
import io.github.michelelopsdev.agirebirth.ui.GameWindow
import io.github.michelelopsdev.agirebirth.ui.RunningGame
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.io.File
import javax.imageio.ImageIO
import kotlin.test.Test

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

    private fun DesktopComposeUiTest.save(name: String, session: String = "5d") {
        val buildFolder = File(System.getProperty("agi.build.dir") ?: "build")
        ImageIO.write(onRoot().captureToImage().toAwtImage(), "png", File(buildFolder, "screenshot-sessione-$session-$name.png"))
    }
}

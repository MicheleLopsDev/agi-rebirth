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
import io.github.michelelopsdev.agirebirth.content.readGameFolder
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
            var game by mutableStateOf(RunningGame(files, startRoom = null))
            setContent { GameWindow(game, onStart = { room -> game = RunningGame(files, room) }, onShowPictures = {}) }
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

    private fun DesktopComposeUiTest.save(name: String) {
        val buildFolder = File(System.getProperty("agi.build.dir") ?: "build")
        ImageIO.write(onRoot().captureToImage().toAwtImage(), "png", File(buildFolder, "screenshot-sessione-5d-$name.png"))
    }
}

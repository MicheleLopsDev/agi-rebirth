package io.github.michelelopsdev.agirebirth.desktop

import androidx.compose.ui.graphics.toAwtImage
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.runDesktopComposeUiTest
import io.github.michelelopsdev.agirebirth.content.loadGameFont
import io.github.michelelopsdev.agirebirth.content.readGameFolder
import io.github.michelelopsdev.agirebirth.engine.resources.AgiResources
import io.github.michelelopsdev.agirebirth.ui.PictureViewer
import java.io.File
import javax.imageio.ImageIO
import kotlin.test.Test

// Le schermate della finestra delle stanze, salvate nella cartella build del progetto.
@OptIn(ExperimentalTestApi::class)
class PictureWindowTest {
    @Test
    fun `le frecce scorrono le stanze e P mostra le priorità`() {
        val gameFolder = System.getProperty("agi.game.dir") ?: return println("PictureWindowTest saltato: manca agi.game.dir")
        val buildFolder = File(System.getProperty("agi.build.dir") ?: "build")
        runDesktopComposeUiTest(width = 680, height = 440) {
            setContent { PictureViewer(AgiResources(readGameFolder(File(gameFolder))), loadGameFont()) }
            waitForIdle()
            repeat(50) {
                if (onAllNodesWithText("Immagine 11 ", substring = true).fetchSemanticsNodes().isNotEmpty()) return@repeat
                onRoot().performKeyInput { pressKey(Key.DirectionRight) }
                waitForIdle()
            }
            onAllNodesWithText("Immagine 11 ", substring = true).fetchSemanticsNodes().single()
            ImageIO.write(onRoot().captureToImage().toAwtImage(), "png", File(buildFolder, "screenshot-sessione-3d-colori.png"))
            onRoot().performKeyInput { pressKey(Key.P) }
            waitForIdle()
            onAllNodesWithText("piano delle priorità", substring = true).fetchSemanticsNodes().single()
            ImageIO.write(onRoot().captureToImage().toAwtImage(), "png", File(buildFolder, "screenshot-sessione-3d-priorita.png"))
        }
    }
}

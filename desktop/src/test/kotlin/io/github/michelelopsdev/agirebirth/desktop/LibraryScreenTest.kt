package io.github.michelelopsdev.agirebirth.desktop

import androidx.compose.ui.graphics.toAwtImage
import androidx.compose.ui.test.DesktopComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runDesktopComposeUiTest
import io.github.michelelopsdev.agirebirth.content.readGameFolder
import io.github.michelelopsdev.agirebirth.engine.GameFiles
import io.github.michelelopsdev.agirebirth.ui.App
import java.io.File
import javax.imageio.ImageIO
import kotlin.io.path.createTempDirectory
import kotlin.test.AfterTest
import kotlin.test.Test

// L'elenco di tutte le avventure AGI, sul PC e sul telefono.
@OptIn(ExperimentalTestApi::class)
class LibraryScreenTest {
    private val dataFolder = createTempDirectory("agi-library").toFile()

    @AfterTest
    fun cleanUp() {
        dataFolder.deleteRecursively()
    }

    @Test
    fun `un gioco non ancora supportato lo dice e non chiede la cartella`() = runDesktopComposeUiTest(width = 891, height = 411) {
        setContent { App(dataFolder.path, pickGameFolder = { error("non deve chiedere la cartella") }, touch = true) }
        onNodeWithText("King's Quest: Quest for the Crown").performClick()
        onNodeWithText("King's Quest: Quest for the Crown: gioco ancora non supportato.").assertExists()
        save("telefono")
    }

    @Test
    fun `si installa Larry, si torna all'elenco e si riprende la partita`() {
        val gameFolder = System.getProperty("agi.game.dir") ?: return println("LibraryScreenTest saltato: manca agi.game.dir")
        var picked = GameFiles()
        runDesktopComposeUiTest(width = 680, height = 440) {
            mainClock.autoAdvance = false
            setContent { App(dataFolder.path, pickGameFolder = { onPicked -> onPicked(picked) }) }
            fun click(text: String) {
                onNodeWithText(text).performClick()
                mainClock.advanceTimeBy(1_000)
            }
            click("1987 · Scegli la cartella del gioco")
            onNodeWithText("Non trovo logdir in questa cartella. Scegli la cartella con i file del gioco.").assertExists()

            picked = readGameFolder(File(gameFolder))
            click("1987 · Scegli la cartella del gioco")
            onNodeWithText("AGI Rebirth").assertDoesNotExist()
            click("Dalla strada")
            onNodeWithText("Stanza 11").assertExists()
            click("Giochi")
            save("pc")
            click("1987 · Riprendi la partita")
            onNodeWithText("AGI Rebirth").assertDoesNotExist()
            onNodeWithText("Stanza 11").assertExists()
        }
    }

    private fun DesktopComposeUiTest.save(name: String) {
        val buildFolder = File(System.getProperty("agi.build.dir") ?: "build")
        ImageIO.write(onRoot().captureToImage().toAwtImage(), "png", File(buildFolder, "screenshot-elenco-giochi-$name.png"))
    }
}

package io.github.michelelopsdev.agirebirth.desktop

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.toAwtImage
import androidx.compose.ui.test.DesktopComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.center
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.runDesktopComposeUiTest
import androidx.compose.ui.test.swipe
import io.github.michelelopsdev.agirebirth.content.loadGameFont
import io.github.michelelopsdev.agirebirth.content.readGameFolder
import io.github.michelelopsdev.agirebirth.ui.PhoneScreen
import io.github.michelelopsdev.agirebirth.ui.RunningGame
import io.github.michelelopsdev.agirebirth.ui.TouchControl
import io.github.michelelopsdev.agirebirth.ui.TouchSettings
import java.io.File
import javax.imageio.ImageIO
import kotlin.io.path.createTempDirectory
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals

// La schermata del telefono provata sul PC, con un dito finto.
@OptIn(ExperimentalTestApi::class)
class PhoneScreenTest {
    private val dataFolder = createTempDirectory("agi-phone").toFile()
    private val settingsPath = "${dataFolder.path}/settings.properties"

    @AfterTest
    fun cleanUp() {
        dataFolder.deleteRecursively()
    }

    @Test
    fun `Larry cammina finché il dito è sulla croce`() {
        val gameFolder = System.getProperty("agi.game.dir") ?: return println("PhoneScreenTest saltato: manca agi.game.dir")
        val files = readGameFolder(File(gameFolder))
        runDesktopComposeUiTest(width = 891, height = 411) {
            mainClock.autoAdvance = false
            val game = RunningGame(files, loadGameFont(), startRoom = 11)
            setContent { PhoneScreen(game, settingsPath, onStart = {}) }
            mainClock.advanceTimeBy(2_000)
            val pad = onNodeWithContentDescription("Croce per camminare")
            val start = game.egoPlace
            pad.performTouchInput { down(bottomCenter.copy(y = height * 0.9f)) }
            mainClock.advanceTimeBy(600)
            save("strada")
            val walked = game.egoPlace
            assertNotEquals(start, walked, "Larry non si è mosso")
            // Il dito scorre a destra senza staccarsi.
            pad.performTouchInput { moveTo(centerRight.copy(x = width * 0.9f)) }
            mainClock.advanceTimeBy(600)
            pad.performTouchInput { up() }
            mainClock.advanceTimeBy(300)
            val stopped = game.egoPlace
            assertNotEquals(walked, stopped, "Larry non ha girato")
            mainClock.advanceTimeBy(600)
            assertEquals(stopped, game.egoPlace, "Larry non si è fermato")
        }
    }

    @Test
    fun `un tocco sullo schermo chiude il messaggio`() {
        val gameFolder = System.getProperty("agi.game.dir") ?: return println("PhoneScreenTest saltato: manca agi.game.dir")
        val files = readGameFolder(File(gameFolder))
        runDesktopComposeUiTest(width = 891, height = 411) {
            mainClock.autoAdvance = false
            val game = RunningGame(files, loadGameFont(), startRoom = null)
            setContent { PhoneScreen(game, settingsPath, onStart = {}) }
            mainClock.advanceTimeBy(2_000)
            val screen = onNodeWithContentDescription("Schermo di gioco")
            screen.performClick()
            mainClock.advanceTimeBy(1_000)
            save("messaggio")
            repeat(5) {
                screen.performClick()
                mainClock.advanceTimeBy(1_000)
            }
            // Il gioco chiede l'età: i tocchi non mandano una risposta vuota, che lo farebbe finire.
            save("domanda")
            onNodeWithText("Il gioco è finito.").assertDoesNotExist()
        }
    }

    @Test
    fun `i controlli si spostano, si fanno trasparenti e restano così`() {
        val gameFolder = System.getProperty("agi.game.dir") ?: return println("PhoneScreenTest saltato: manca agi.game.dir")
        val files = readGameFolder(File(gameFolder))
        runDesktopComposeUiTest(width = 891, height = 411) {
            mainClock.autoAdvance = false
            val game = RunningGame(files, loadGameFont(), startRoom = 11)
            setContent { PhoneScreen(game, settingsPath, onStart = {}) }
            fun click(text: String) {
                onNodeWithText(text).performClick()
                mainClock.advanceTimeBy(300)
            }
            mainClock.advanceTimeBy(1_000)
            val pad = onNodeWithContentDescription("Croce per camminare")
            val larry = game.egoPlace
            click("Tasti")
            click("+")
            click("+")
            onNodeWithText("Trasparenza 60%").assertExists()
            click("Sposta")
            pad.performTouchInput { swipe(center, center + Offset(200f, -60f), durationMillis = 200) }
            mainClock.advanceTimeBy(300)
            save("sposta")
            click("Blocca")
            click("Chiudi")
            mainClock.advanceTimeBy(1_000)
            save("spostati")
            assertEquals(larry, game.egoPlace, "Spostando la croce Larry non deve camminare")

            // La croce funziona anche nel posto nuovo.
            pad.performTouchInput { down(centerRight.copy(x = width * 0.9f)) }
            mainClock.advanceTimeBy(600)
            pad.performTouchInput { up() }
            assertNotEquals(larry, game.egoPlace)
        }
        val saved = TouchSettings.load(settingsPath)
        assertEquals(60, saved.transparency)
        assertEquals(setOf(TouchControl.PAD), saved.positions.keys)
    }

    @Test
    fun `i pulsanti aprono il menu e le tasche`() {
        val gameFolder = System.getProperty("agi.game.dir") ?: return println("PhoneScreenTest saltato: manca agi.game.dir")
        val files = readGameFolder(File(gameFolder))
        runDesktopComposeUiTest(width = 891, height = 411) {
            mainClock.autoAdvance = false
            val game = RunningGame(files, loadGameFont(), startRoom = 11)
            setContent { PhoneScreen(game, settingsPath, onStart = {}) }
            mainClock.advanceTimeBy(1_000)
            onNodeWithText("Menu").performClick()
            mainClock.advanceTimeBy(500)
            save("menu")
            onNodeWithText("Menu").performClick()
            mainClock.advanceTimeBy(500)
            onNodeWithText("Oggetti").performClick()
            mainClock.advanceTimeBy(500)
            save("oggetti")
        }
    }

    private fun DesktopComposeUiTest.save(name: String) {
        val buildFolder = File(System.getProperty("agi.build.dir") ?: "build")
        ImageIO.write(onRoot().captureToImage().toAwtImage(), "png", File(buildFolder, "screenshot-sessione-9a-$name.png"))
    }
}

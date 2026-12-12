package io.github.michelelopsdev.agirebirth.desktop

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.toAwtImage
import androidx.compose.ui.test.DesktopComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.center
import androidx.compose.ui.test.click
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.runDesktopComposeUiTest
import androidx.compose.ui.test.swipe
import io.github.michelelopsdev.agirebirth.content.loadGameFont
import io.github.michelelopsdev.agirebirth.content.loadHelp
import io.github.michelelopsdev.agirebirth.content.loadQuickCommands
import io.github.michelelopsdev.agirebirth.content.loadRoomKeys
import io.github.michelelopsdev.agirebirth.content.readGameFolder
import io.github.michelelopsdev.agirebirth.engine.logic.Writing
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
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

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
            // Il gioco arriva alla domanda sull'età e lì si ferma: una risposta vuota lo farebbe finire.
            repeat(5) {
                if (game.question == null) screen.performClick()
                mainClock.advanceTimeBy(1_000)
            }
            onNodeWithText("Chiudi").performClick()
            mainClock.advanceTimeBy(500)
            screen.performClick()
            mainClock.advanceTimeBy(500)
            onNodeWithContentDescription("Comando").assertExists()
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

    @Test
    fun `si scrive un comando, e il gioco intanto aspetta`() {
        val gameFolder = System.getProperty("agi.game.dir") ?: return println("PhoneScreenTest saltato: manca agi.game.dir")
        val files = readGameFolder(File(gameFolder))
        runDesktopComposeUiTest(width = 891, height = 411) {
            mainClock.autoAdvance = false
            val game = RunningGame(files, loadGameFont(), startRoom = 11)
            setContent { PhoneScreen(game, settingsPath, onStart = {}) }
            mainClock.advanceTimeBy(2_000)
            onNodeWithText("Scrivi").performClick()
            mainClock.advanceTimeBy(300)
            assertTrue(game.paused)
            onNodeWithContentDescription("Comando").performTextInput("look")
            mainClock.advanceTimeBy(300)
            save("scrivi")
            onNodeWithText("Invia").performClick()
            mainClock.advanceTimeBy(500)
            save("risposta")
            assertFalse(game.paused)
            assertEquals(Writing.NOTHING, game.writing, "Il gioco non ha risposto con un messaggio")
        }
    }

    @Test
    fun `alla domanda sull'età il campo si apre da solo, e il quiz ha i suoi pulsanti`() {
        val gameFolder = System.getProperty("agi.game.dir") ?: return println("PhoneScreenTest saltato: manca agi.game.dir")
        val files = readGameFolder(File(gameFolder))
        runDesktopComposeUiTest(width = 891, height = 411) {
            mainClock.autoAdvance = false
            val game = RunningGame(files, loadGameFont(), startRoom = 6)
            setContent { PhoneScreen(game, settingsPath, onStart = {}, roomKeys = loadRoomKeys("lsl1")) }
            val screen = onNodeWithContentDescription("Schermo di gioco")
            fun closeMessagesUntil(done: () -> Boolean) {
                repeat(40) {
                    if (done()) return
                    if (game.writing == Writing.NOTHING) screen.performClick()
                    mainClock.advanceTimeBy(500)
                }
                save("bloccato")
                error("Il gioco non è arrivato dove doveva")
            }
            mainClock.advanceTimeBy(1_000)
            closeMessagesUntil { game.question != null }
            mainClock.advanceTimeBy(300)
            save("eta")
            onNodeWithContentDescription("Comando").performTextInput("40")
            mainClock.advanceTimeBy(300)
            onNodeWithText("Invia").performClick()
            mainClock.advanceTimeBy(1_000)
            closeMessagesUntil { game.writing == Writing.SINGLE_KEY }
            mainClock.advanceTimeBy(500)
            save("quiz")
            onNodeWithText("a").performClick()
            mainClock.advanceTimeBy(1_000)
            save("quiz-risposta")
        }
    }

    @Test
    fun `l'aiuto si apre da solo solo la prima volta`() {
        val gameFolder = System.getProperty("agi.game.dir") ?: return println("PhoneScreenTest saltato: manca agi.game.dir")
        val files = readGameFolder(File(gameFolder))
        runDesktopComposeUiTest(width = 891, height = 411) {
            mainClock.autoAdvance = false
            val game = RunningGame(files, loadGameFont(), startRoom = 11)
            setContent { PhoneScreen(game, settingsPath, onStart = {}, help = loadHelp("lsl1", "it")) }
            mainClock.advanceTimeBy(1_000)
            assertTrue(game.paused)
            save("aiuto")
            onNodeWithText("Torna al gioco").performClick()
            mainClock.advanceTimeBy(300)
            assertFalse(game.paused)
            onNodeWithText("Tasti").performClick()
            mainClock.advanceTimeBy(300)
            save("barra")
        }
        assertTrue(TouchSettings.load(settingsPath).helpSeen)
    }

    @Test
    fun `toccando un punto Larry ci va`() {
        val gameFolder = System.getProperty("agi.game.dir") ?: return println("PhoneScreenTest saltato: manca agi.game.dir")
        val files = readGameFolder(File(gameFolder))
        runDesktopComposeUiTest(width = 891, height = 411) {
            mainClock.autoAdvance = false
            val game = RunningGame(files, loadGameFont(), startRoom = 11)
            setContent { PhoneScreen(game, settingsPath, onStart = {}) }
            mainClock.advanceTimeBy(2_000)
            val (startX, startY) = game.egoPlace
            // A 2 punti per pixel la stanza comincia a x 125 e y 21.
            onNodeWithContentDescription("Schermo di gioco").performTouchInput { click(Offset(125f + 4 * 110, 21f + 2 * 150)) }
            mainClock.advanceTimeBy(4_000)
            save("cammina")
            val (x, y) = game.egoPlace
            assertNotEquals(startX to startY, x to y)
            assertTrue(x in 100..110 && y in 148..152, "Larry è in $x, $y")
        }
    }

    @Test
    fun `le parole pronte si mandano o si finiscono`() {
        val gameFolder = System.getProperty("agi.game.dir") ?: return println("PhoneScreenTest saltato: manca agi.game.dir")
        val files = readGameFolder(File(gameFolder))
        runDesktopComposeUiTest(width = 891, height = 411) {
            mainClock.autoAdvance = false
            val game = RunningGame(files, loadGameFont(), startRoom = 11)
            setContent { PhoneScreen(game, settingsPath, onStart = {}, quickCommands = loadQuickCommands(null)) }
            fun click(text: String) {
                onNodeWithText(text).performClick()
                mainClock.advanceTimeBy(500)
            }
            mainClock.advanceTimeBy(2_000)
            click("Scrivi")
            click("+ Parole")
            save("parole")
            click("open …")
            onNodeWithContentDescription("Comando").performTextInput("door")
            mainClock.advanceTimeBy(300)
            onNodeWithText("open door").assertExists()
            click("+ Parole")
            click("look")
            assertEquals(Writing.NOTHING, game.writing, "Il gioco non ha risposto con un messaggio")
        }
    }

    @Test
    fun `dal titolo si può saltare il quiz`() {
        val gameFolder = System.getProperty("agi.game.dir") ?: return println("PhoneScreenTest saltato: manca agi.game.dir")
        val files = readGameFolder(File(gameFolder))
        runDesktopComposeUiTest(width = 891, height = 411) {
            mainClock.autoAdvance = false
            val game = RunningGame(files, loadGameFont(), startRoom = null)
            setContent { PhoneScreen(game, settingsPath, onStart = {}, roomKeys = loadRoomKeys("lsl1")) }
            mainClock.advanceTimeBy(2_000)
            save("titolo")
            onNodeWithText("Salta il quiz").performClick()
            mainClock.advanceTimeBy(2_000)
            onNodeWithContentDescription("Schermo di gioco").performClick()
            mainClock.advanceTimeBy(2_000)
            assertEquals(11, game.room)
        }
    }

    private fun DesktopComposeUiTest.save(name: String) {
        val buildFolder = File(System.getProperty("agi.build.dir") ?: "build")
        ImageIO.write(onRoot().captureToImage().toAwtImage(), "png", File(buildFolder, "screenshot-telefono-$name.png"))
    }
}

package io.github.michelelopsdev.agirebirth.desktop

import androidx.compose.ui.graphics.toAwtImage
import androidx.compose.ui.test.DesktopComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runDesktopComposeUiTest
import io.github.michelelopsdev.agirebirth.content.AvailablePack
import io.github.michelelopsdev.agirebirth.content.CatalogString
import io.github.michelelopsdev.agirebirth.content.StringCatalog
import io.github.michelelopsdev.agirebirth.content.TranslationIndex
import io.github.michelelopsdev.agirebirth.content.catalogToJson
import io.github.michelelopsdev.agirebirth.content.readGameFolder
import io.github.michelelopsdev.agirebirth.content.sha256Hex
import io.github.michelelopsdev.agirebirth.content.translationIndexToJson
import io.github.michelelopsdev.agirebirth.content.translationIndexUrl
import io.github.michelelopsdev.agirebirth.engine.GameFiles
import io.github.michelelopsdev.agirebirth.ui.App
import io.github.michelelopsdev.agirebirth.ui.AppVisibility
import java.io.File
import javax.imageio.ImageIO
import kotlin.io.path.createTempDirectory
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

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
        setContent { App(dataFolder.path, pickGameFolder = { error("non deve chiedere la cartella") }, touch = true, download = { null }) }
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
            setContent { App(dataFolder.path, pickGameFolder = { onPicked -> onPicked(picked) }, download = { null }) }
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

    @Test
    fun `chiusa l'app sul telefono, la partita riprende da dov'era`() {
        val gameFolder = System.getProperty("agi.game.dir") ?: return println("LibraryScreenTest saltato: manca agi.game.dir")
        val picked = readGameFolder(File(gameFolder))
        val automatic = File(dataFolder, "saves/lsl1/auto.json")

        // Una schermata nuova ogni volta: come se Android avesse chiuso l'app.
        fun openApp(test: DesktopComposeUiTest.(AppVisibility, (String) -> Unit) -> Unit) = runDesktopComposeUiTest(width = 891, height = 411) {
            mainClock.autoAdvance = false
            val visibility = AppVisibility()
            setContent { App(dataFolder.path, pickGameFolder = { it(picked) }, touch = true, visibility = visibility, download = { null }) }
            test(visibility) { text ->
                onNodeWithText(text).performClick()
                mainClock.advanceTimeBy(1_500)
            }
        }
        openApp { visibility, click ->
            click("1987 · Scegli la cartella del gioco")
            // La prima volta: la lingua, poi l'aiuto.
            click("Chiudi")
            click("Torna al gioco")
            visibility.change(hidden = true)
            assertFalse(automatic.exists(), "Il titolo non si salva")
            visibility.change(hidden = false)
            click("Tasti")
            click("Dalla strada")
            visibility.change(hidden = true)
            assertTrue(automatic.exists())
        }
        openApp { _, click ->
            click("1987 · Riprendi la partita")
            // Davanti a Lefty's si può scrivere, sul titolo no.
            click("Scrivi")
            onNodeWithText("Che cosa fa Larry?").assertExists()
            save("ripresa")
        }
    }

    @Test
    fun `la prima volta si scarica la traduzione, e il gioco continua in italiano`() {
        val gameFolder = System.getProperty("agi.game.dir") ?: return println("LibraryScreenTest saltato: manca agi.game.dir")
        val picked = readGameFolder(File(gameFolder))
        val texts = StringCatalog("lsl1", "2.440", "it", listOf(CatalogString("6.8", "message", "Quanti anni hai? ")))
        val file = catalogToJson(texts).encodeToByteArray()
        val pack = AvailablePack("lsl1", "2.440", "it", "Italiano", 1, "https://example.com/it.zip", sha256Hex(file))
        val downloaded = mutableListOf<String>()
        fun download(url: String): ByteArray {
            downloaded += url
            return if (url == pack.url) file else translationIndexToJson(TranslationIndex(listOf(pack))).encodeToByteArray()
        }
        runDesktopComposeUiTest(width = 891, height = 411) {
            mainClock.autoAdvance = false
            setContent { App(dataFolder.path, pickGameFolder = { it(picked) }, touch = true, download = ::download) }
            // La rete finta gira su un thread vero: si aspetta che risponda.
            fun click(text: String) {
                onNodeWithText(text).performClick()
                repeat(20) {
                    mainClock.advanceTimeBy(100)
                    Thread.sleep(10)
                }
            }
            click("1987 · Scegli la cartella del gioco")
            onNodeWithText("• Inglese").assertExists()
            save("lingua")
            click("Italiano")
            onNodeWithText("• Italiano").assertExists()
            click("Inglese")
            click("Italiano")
            assertEquals(listOf(translationIndexUrl(), pack.url), downloaded, "La traduzione già scaricata non si scarica di nuovo")
            click("Chiudi")
            onNodeWithText("Come si parla al gioco").assertExists()
        }
    }

    @Test
    fun `Informazioni mostra la versione e il testo delle licenze`() = runDesktopComposeUiTest(width = 891, height = 411) {
        setContent { App(dataFolder.path, pickGameFolder = null, version = "1.2.3", download = { null }) }
        onNodeWithText("Informazioni").performClick()
        onNodeWithText("AGI Rebirth 1.2.3").assertExists()
        save("informazioni")
        onNodeWithText("Leggi la GPL").performClick()
        onNodeWithText("GNU GENERAL PUBLIC LICENSE", substring = true).assertExists()
        onNodeWithText("Indietro").performClick()
        onNodeWithText("Leggi la GPL").assertExists()
        onNodeWithText("Indietro").performClick()
        onNodeWithText("Informazioni").assertExists()
    }

    private fun DesktopComposeUiTest.save(name: String) {
        val buildFolder = File(System.getProperty("agi.build.dir") ?: "build")
        ImageIO.write(onRoot().captureToImage().toAwtImage(), "png", File(buildFolder, "screenshot-elenco-giochi-$name.png"))
    }
}

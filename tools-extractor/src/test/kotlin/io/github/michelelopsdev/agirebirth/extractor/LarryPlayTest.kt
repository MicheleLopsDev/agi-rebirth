package io.github.michelelopsdev.agirebirth.extractor

import io.github.michelelopsdev.agirebirth.content.SaveStore
import io.github.michelelopsdev.agirebirth.content.loadSupportedGames
import io.github.michelelopsdev.agirebirth.content.readGameFolder
import io.github.michelelopsdev.agirebirth.engine.logic.AgiKey
import io.github.michelelopsdev.agirebirth.engine.resources.AgiResources
import io.github.michelelopsdev.agirebirth.engine.resources.ResourceType
import java.io.File
import kotlin.io.path.createTempDirectory
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

// Il primo pezzo del gioco, giocato davvero: la strada, il bar, il corridoio, il bagno e il retro.
// Serve agi.game.dir in local.properties.
class LarryPlayTest {
    @Test
    fun `da Lefty's fino alle scale del retro`() {
        val path = System.getProperty("agi.game.dir") ?: return println("LarryPlayTest saltato: manca agi.game.dir")
        val larry = LarryPlayer(File(path), startRoom = 11)
        larry.fromStreetToStairs()
        // Whiskey 1, rosa 1, telecomando 2, password 2, anello 3, televisione 3, magnaccia 8.
        assertEquals(20, larry.score)
    }

    @Test
    fun `lo stesso pezzo con i comandi in italiano`() {
        val path = System.getProperty("agi.game.dir") ?: return println("LarryPlayTest saltato: manca agi.game.dir")
        val larry = LarryPlayer(File(path), startRoom = 11, larryTranslation() ?: return)
        larry.fromStreetToBarInItalian()
        larry.fromBarToStairsInItalian()
        assertEquals(20, larry.score)
    }

    @Test
    fun `si salva al bar, si chiude e si finisce in una partita nuova`() {
        val path = System.getProperty("agi.game.dir") ?: return println("LarryPlayTest saltato: manca agi.game.dir")
        val translation = larryTranslation() ?: return
        val dataFolder = createTempDirectory("agi-saves").toFile()
        try {
            val slots = SaveStore(dataFolder.path, loadSupportedGames().single { it.id == "lsl1" })
            val first = LarryPlayer(File(path), startRoom = 11, translation, slots)
            first.fromStreetToBarInItalian()
            first.type("salva")
            first.photo("prima-di-salvare")
            assertEquals("Punti:1", slots.descriptions().first())
            val saved = first.picture()

            // L'altra partita è in un'altra stanza e non sa niente della prima.
            val second = LarryPlayer(File(path), startRoom = 31, translation, slots)
            // Il gioco fa riprendere solo chi ha passato il quiz o lo ha saltato con Alt-X.
            second.press(AgiKey.alt('x')!!)
            second.press(AgiKey.function(7))
            second.photo("ripresa")
            assertEquals(15, second.room)
            // Qualche punto può cambiare: in un ciclo la gente al bar si muove.
            val different = saved.indices.count { saved[it] != second.picture()[it] }
            assertTrue(different < saved.size / 100, "Punti diversi: $different")
            second.fromBarToStairsInItalian()
            assertEquals(20, second.score)
        } finally {
            dataFolder.deleteRecursively()
        }
    }

    private fun LarryPlayer.fromStreetToBarInItalian() {
        walkTo(52..68, 132..135)
        type("apri la porta")
        waitUntil("il bar") { room == 15 }

        ask("guarda", "bar più squallido")
        walkTo(86..97, 130..136)
        type("siediti")
        ask("compra un whisky", "whisky della casa")
        waitUntil("il whisky") { messages.last().contains("Non bevi il whisky") }
        waitUntil("la fine dell'ordine") { variable(65) == 0 }
        type("alzati")
    }

    private fun LarryPlayer.fromBarToStairsInItalian() {
        walkTo(30..48, 100..101)
        press(AgiKey.UP_RIGHT)
        waitUntil("il corridoio") { room == 14 }
        ask("guarda", "corridoio poco illuminato")
        walkTo(42..56, 115..133)
        type("prendi la rosa")
        walkTo(90..120, 126..149)
        type("dai il whisky all'ubriaco")
        waitUntil("il telecomando") { messages.last().contains("telecomando della TV") }
        walkTo(96..103, 111..126)
        type("aprire la porta")
        waitUntil("il bagno") { room == 13 }

        wait(40)
        repeat(3) { type("guarda il muro") }
        ask("leggi le scritte", "Ken sent me")
        walkTo(90..109, 130..150)
        ask("prendi l'anello di diamanti", "Preso!")
        walkTo(51..59, 133..139)
        type("apri la porta")
        waitUntil("il corridoio") { room == 14 }
        walkTo(0..150, 167..167)
        press(AgiKey.DOWN)
        waitUntil("il bar") { room == 15 }

        walkTo(133..148, 138..153)
        ask("bussa alla porta", "finta pelle")
        waitUntil("la domanda") { messages.last().contains("parola d'ordine") }
        type("mi manda Ken")
        waitUntil("il retro") { room == 16 }
        wait(40)
        walkTo(80..100, 125..143)
        ask("usa il telecomando", "tasto di accensione")
        while (variable(82) != 21) {
            waitUntil("la fine del canale") { variable(200) == 0 }
            ask("cambia canale", "tasto dei canali")
        }
        waitUntil("il programma giusto") { messages.last().contains("livello culturale") }
        walkTo(0..159, 40..41)
        press(AgiKey.UP)
        waitUntil("il piano di sopra") { room == 17 }
    }

    private fun LarryPlayer.fromStreetToStairs() {
        walkTo(52..68, 132..135)
        type("open door")
        waitUntil("il bar") { room == 15 }

        ask("look", "sleaziest bar")
        walkTo(86..97, 130..136)
        type("sit")
        photo("bancone")
        ask("buy whiskey", "well whiskey")
        waitUntil("il whiskey") { messages.last().contains("You don't drink the whiskey") }
        assertEquals(91, variable(90))
        waitUntil("la fine dell'ordine") { variable(65) == 0 }
        ask("buy beer", "mug o' beer")
        waitUntil("la birra") { messages.last().contains("woozy") }
        waitUntil("la fine dell'ordine") { variable(65) == 0 }
        ask("stand up", "light-headed")
        waitUntil("che passi la sbornia") { variable(30) == 0 }

        // Il passaggio verso il corridoio è in diagonale.
        photo("bar")
        walkTo(30..48, 100..101)
        press(AgiKey.UP_RIGHT)
        waitUntil("il corridoio") { room == 14 }
        ask("look", "dimly lit hallway")
        photo("corridoio")
        walkTo(42..56, 115..133)
        type("get rose")
        walkTo(90..120, 126..149)
        type("give whiskey to man")
        waitUntil("il telecomando") { messages.last().contains("TV remote control") }
        walkTo(96..103, 111..126)
        type("open door")
        waitUntil("il bagno") { room == 13 }

        wait(40)
        photo("bagno")
        repeat(3) { type("look wall") }
        ask("look wall", "Ken sent me")
        walkTo(90..109, 130..150)
        ask("get ring", "Got it!")
        walkTo(51..59, 133..139)
        type("open door")
        waitUntil("il corridoio") { room == 14 }
        walkTo(0..150, 167..167)
        press(AgiKey.DOWN)
        waitUntil("il bar") { room == 15 }

        walkTo(133..148, 138..153)
        ask("knock on door", "naugahyde")
        waitUntil("la domanda") { messages.last().contains("passwoid") }
        photo("password")
        type("ken sent me")
        waitUntil("il retro") { room == 16 }
        wait(40)
        walkTo(80..100, 125..143)
        ask("use remote control", "power switch")
        photo("televisione")
        while (variable(82) != 21) {
            waitUntil("la fine del canale") { variable(200) == 0 }
            ask("change channel", "channel selector")
        }
        waitUntil("il programma giusto") { messages.last().contains("cultural level") }
        walkTo(0..159, 40..41)
        press(AgiKey.UP)
        waitUntil("il piano di sopra") { room == 17 }
        photo("camera")
    }

    @Test
    fun `tutte le stanze girano senza errori`() {
        val path = System.getProperty("agi.game.dir") ?: return println("LarryPlayTest saltato: manca agi.game.dir")
        val files = readGameFolder(File(path))
        // Le logiche dalla 11 alla 45 sono le stanze in cui Larry va a piedi o in taxi.
        val rooms = AgiResources(files).numbers(ResourceType.LOGIC).filter { it in 11..45 }
        assertEquals(28, rooms.size)
        for (room in rooms) {
            val keys = parseSentences("20:look")!! + List(8) { 60 + it * 40 to listOf(AgiKey.UP, AgiKey.RIGHT, AgiKey.DOWN, AgiKey.LEFT)[it % 4] }
            val (_, interpreter) = runInConsole(files, 400, startRoom = room, keys = keys)
            assertEquals(400, interpreter.cycles, "Stanza $room")
        }
    }
}

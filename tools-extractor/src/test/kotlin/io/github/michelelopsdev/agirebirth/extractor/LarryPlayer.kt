package io.github.michelelopsdev.agirebirth.extractor

import io.github.michelelopsdev.agirebirth.content.loadGameFont
import io.github.michelelopsdev.agirebirth.content.readGameFolder
import io.github.michelelopsdev.agirebirth.engine.logic.AgiKey
import io.github.michelelopsdev.agirebirth.engine.logic.GameHost
import io.github.michelelopsdev.agirebirth.engine.logic.GameState
import io.github.michelelopsdev.agirebirth.engine.logic.Interpreter
import io.github.michelelopsdev.agirebirth.engine.logic.newGame
import io.github.michelelopsdev.agirebirth.engine.picture.PicturePlanes
import io.github.michelelopsdev.agirebirth.engine.save.MemorySaveSlots
import io.github.michelelopsdev.agirebirth.engine.save.SaveSlots
import io.github.michelelopsdev.agirebirth.engine.screen.EgaPalette
import io.github.michelelopsdev.agirebirth.engine.screen.ScreenPainter
import io.github.michelelopsdev.agirebirth.engine.text.Translation
import io.github.michelelopsdev.agirebirth.engine.view.GameScreen
import io.github.michelelopsdev.agirebirth.engine.view.ObjectPlacement
import java.awt.image.BufferedImage
import java.io.File
import javax.imageio.ImageIO
import kotlin.random.Random
import kotlinx.coroutines.runBlocking

// Gioca a Larry al posto di una persona: scrive comandi, cammina fino a un posto e aspetta.
// Se qualcosa non succede in tempo si ferma e racconta gli ultimi messaggi.
class LarryPlayer(gameFolder: File, startRoom: Int, translation: Translation = Translation(), saveSlots: SaveSlots = MemorySaveSlots()) {
    val messages = mutableListOf<String>()
    private val answers = ArrayDeque<String>()
    private val host = object : GameHost {
        override val skipsMessages = true
        override fun messageShown(text: String) {
            messages.add("[stanza $room] " + text.replace("\n", " "))
        }
        // Alle domande risponde con quello che ha preparato answer, ai messaggi solo con Invio.
        override suspend fun waitingForKey() {
            if (game.question != null) answers.removeFirstOrNull()?.forEach { game.pressKey(AgiKey(it.code)) }
            game.pressKey(AgiKey.ENTER)
        }
    }
    val game: Interpreter = newGame(readGameFolder(gameFolder), host, startRoom, translation, saveSlots, Random(SEED))
    private val painter = ScreenPainter(loadGameFont())
    private val ego get() = game.screen.objects[GameScreen.EGO]
    val room get() = variable(GameState.ROOM)
    val score get() = variable(GameState.SCORE)

    init {
        waitUntil("la stanza $startRoom") { room == startRoom }
        wait(2)
    }

    fun variable(number: Int) = game.state.variable(number)

    fun wait(cycles: Int) = runBlocking { repeat(cycles) { game.cycle() } }

    fun waitUntil(what: String, limit: Int = 3_000, reached: () -> Boolean) {
        repeat(limit) {
            if (reached()) return
            wait(1)
        }
        fail("non arriva $what")
    }

    fun type(sentence: String) {
        sentence.forEach { game.pressKey(AgiKey(it.code)) }
        game.pressKey(AgiKey.ENTER)
        wait(2)
    }

    // Scrive e controlla che il gioco risponda con un messaggio che contiene queste parole.
    fun ask(sentence: String, expected: String) {
        val before = messages.size
        type(sentence)
        if (messages.drop(before).none { expected in it }) fail("a \"$sentence\" il gioco non risponde \"$expected\"")
    }

    // Prepara le risposte alle prossime domande, come il numero da comporre al telefono.
    fun answer(vararg texts: String) {
        answers.addAll(texts)
    }

    fun press(key: AgiKey) {
        game.pressKey(key)
        wait(1)
    }

    // Cammina per la strada più breve fino a un punto dentro il rettangolo. La strada si ricalcola a ogni
    // passo, perché qualcuno può mettersi in mezzo.
    fun walkTo(xs: IntRange, ys: IntRange) {
        val start = room
        repeat(LONGEST_WALK) {
            if (room != start) return
            val direction = if (ego.x in xs && ego.y in ys) 0 else nextDirection(xs, ys)
            if (direction == 0 && ego.direction == 0) return
            if (direction != ego.direction) game.pressKey(if (direction == 0) AgiKey.STOP else KEYS[direction - 1])
            wait(1)
        }
        fail("non si arriva a x $xs, y $ys")
    }

    // Una ricerca in ampiezza su tutti i punti in cui Larry può stare.
    private fun nextDirection(xs: IntRange, ys: IntRange): Int {
        val placement = ObjectPlacement(game.screen)
        val item = ego
        val (startX, startY, startPriority) = Triple(item.x, item.y, item.priority)
        val (oldX, oldY) = item.previousX to item.previousY
        val firstStep = mutableMapOf((startX to startY) to 0)
        val queue = ArrayDeque(listOf(startX to startY))
        try {
            while (queue.isNotEmpty()) {
                val (x, y) = queue.removeFirst()
                if (x in xs && y in ys) return firstStep.getValue(x to y)
                for ((index, step) in STEPS.withIndex()) {
                    val next = x + step.first to y + step.second
                    if (next in firstStep || next.first !in 0 until PicturePlanes.WIDTH) continue
                    item.placeAt(next.first, next.second)
                    if (!placement.canStay(item)) continue
                    firstStep[next] = firstStep.getValue(x to y).takeIf { it != 0 } ?: (index + 1)
                    queue.add(next)
                }
            }
        } finally {
            item.x = startX
            item.y = startY
            item.previousX = oldX
            item.previousY = oldY
            item.priority = startPriority
        }
        return 0
    }

    fun picture(): ByteArray = game.paint(painter)

    // Salva lo schermo in tools-extractor/build/partita, per guardare la scena.
    fun photo(name: String) {
        val colors = game.paint(painter)
        val image = BufferedImage(ScreenPainter.WIDTH, ScreenPainter.HEIGHT, BufferedImage.TYPE_INT_RGB)
        for ((index, color) in colors.withIndex()) {
            image.setRGB(index % ScreenPainter.WIDTH, index / ScreenPainter.WIDTH, EgaPalette.argb(color.toInt()))
        }
        val folder = File("build/partita").apply { mkdirs() }
        ImageIO.write(image, "png", File(folder, "$name.png"))
    }

    // Tutto quello che il gioco ha detto, per rileggere la traduzione nell'ordine in cui si vede.
    fun saveMessages() {
        File("build/partita").mkdirs()
        File("build/partita/messaggi.txt").writeText(messages.joinToString("\n"))
    }

    private fun fail(problem: String): Nothing {
        photo("bloccato")
        throw AssertionError("Stanza $room, Larry in (${ego.x}, ${ego.y}): $problem. Ultimi messaggi:\n" + messages.takeLast(6).joinToString("\n"))
    }

    private companion object {
        const val LONGEST_WALK = 1_000

        // Cambiando LARRY_SEED si prova la stessa partita con altri numeri a caso.
        val SEED = System.getenv("LARRY_SEED")?.toInt() ?: 1
        val KEYS = listOf(
            AgiKey.UP, AgiKey.UP_RIGHT, AgiKey.RIGHT, AgiKey.DOWN_RIGHT,
            AgiKey.DOWN, AgiKey.DOWN_LEFT, AgiKey.LEFT, AgiKey.UP_LEFT,
        )
        val STEPS = listOf(0 to -1, 1 to -1, 1 to 0, 1 to 1, 0 to 1, -1 to 1, -1 to 0, -1 to -1)
    }
}

package io.github.michelelopsdev.agirebirth.extractor

import io.github.michelelopsdev.agirebirth.content.readGameFolder
import io.github.michelelopsdev.agirebirth.engine.GameFiles
import io.github.michelelopsdev.agirebirth.engine.resources.AgiResources
import io.github.michelelopsdev.agirebirth.engine.resources.ResourceType
import io.github.michelelopsdev.agirebirth.engine.text.CARRIED_BY_PLAYER
import io.github.michelelopsdev.agirebirth.engine.text.StringKind
import io.github.michelelopsdev.agirebirth.engine.text.extractGameStrings
import io.github.michelelopsdev.agirebirth.engine.text.readInventoryObjects
import io.github.michelelopsdev.agirebirth.engine.text.readLogicMessages
import io.github.michelelopsdev.agirebirth.engine.text.readVocabulary
import io.github.michelelopsdev.agirebirth.engine.logic.readLogicCode
import io.github.michelelopsdev.agirebirth.engine.screen.MessageWindow
import io.github.michelelopsdev.agirebirth.engine.text.MessageValues
import io.github.michelelopsdev.agirebirth.engine.text.completeMessage
import io.github.michelelopsdev.agirebirth.engine.text.wrapText
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

// I numeri attesi vengono da docs/05-analisi-formato-e-larry.md. Senza agi.game.dir il test non controlla nulla.
class LarryTextTest {
    private fun larryFiles(): GameFiles? {
        val path = System.getProperty("agi.game.dir")
        if (path == null) println("LarryTextTest saltato: manca agi.game.dir in local.properties")
        return path?.let { readGameFolder(File(it)) }
    }

    @Test
    fun `le logiche hanno 1883 messaggi`() {
        val files = larryFiles() ?: return
        val resources = AgiResources(files)
        val messages = resources.numbers(ResourceType.LOGIC).flatMap { readLogicMessages(resources.logic(it)) }
        assertEquals(1883, messages.size)
        assertEquals(1762, messages.map { it.text }.distinct().size)
    }

    @Test
    fun `il vocabolario ha 1086 parole in 336 gruppi`() {
        val files = larryFiles() ?: return
        val vocabulary = readVocabulary(files.read("words.tok")!!)
        assertEquals(1086, vocabulary.words.size)
        assertEquals(336, vocabulary.groups().size)
    }

    @Test
    fun `l'inventario ha 20 oggetti più il segnaposto`() {
        val files = larryFiles() ?: return
        val objects = readInventoryObjects(files.read("object")!!)
        assertEquals(21, objects.size)
        assertEquals("?", objects[0].name)
        assertEquals("Wallet", objects[1].name)
        assertEquals(CARRIED_BY_PLAYER, objects[1].startRoom)
    }

    @Test
    fun `l'estrazione dà 1883 messaggi e 20 nomi con indirizzi diversi`() {
        val files = larryFiles() ?: return
        val strings = extractGameStrings(files)
        assertEquals(1883, strings.count { it.kind == StringKind.MESSAGE })
        assertEquals(20, strings.count { it.kind == StringKind.OBJECT })
        assertEquals(strings.size, strings.map { it.address }.distinct().size)
        assertEquals("object.1", strings.first { it.kind == StringKind.OBJECT }.address)
    }

    @Test
    fun `tutti i messaggi si completano e stanno nella finestra`() {
        val path = System.getProperty("agi.game.dir") ?: return println("LarryTextTest saltato: manca agi.game.dir")
        val resources = AgiResources(readGameFolder(File(path)))
        val global = readLogicCode(0, resources.logic(0)).messages
        for (number in resources.numbers(ResourceType.LOGIC)) {
            val messages = readLogicCode(number, resources.logic(number)).messages
            val values = object : MessageValues {
                override fun variable(number: Int) = 255
                override fun string(number: Int) = "stringa"
                override fun message(number: Int) = messages[number]
                override fun globalMessage(number: Int) = global[number]
                override fun playerWord(number: Int) = "parola"
                override fun objectName(number: Int) = "oggetto"
            }
            for ((index, text) in messages) {
                val complete = completeMessage(text, values)
                assertTrue('%' !in complete, "Logica $number, messaggio $index: $complete")
                // Le tabelle della slot machine chiedono con print.at una finestra larga 36.
                val width = if ('|' in text) 36 else MessageWindow.DEFAULT_WIDTH
                assertTrue(wrapText(complete, width).size <= MessageWindow.MAX_LINES, "Logica $number, messaggio $index: troppo lungo")
            }
        }
    }
}

package io.github.michelelopsdev.agirebirth.content

import io.github.michelelopsdev.agirebirth.engine.logic.GameState
import io.github.michelelopsdev.agirebirth.engine.save.SavedGame
import java.io.File
import kotlin.io.path.createTempDirectory
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class SaveStoreTest {
    private val dataFolder = createTempDirectory("agi-test").toFile()
    private val store = SaveStore(dataFolder.path, testGame)
    private val saved = SavedGame(
        variables = List(GameState.COUNT) { it },
        flags = listOf(3, 9),
        strings = List(GameState.STRING_COUNT) { "città $it" },
        inventoryRooms = listOf(0, 255),
        pictures = listOf(listOf(0, 11), listOf(2, 1, 0, 0, 50, 100, 0, 4)),
        objects = mapOf(0 to mapOf("x" to 80)),
        block = listOf(1, 2, 3, 4),
        startPositions = mapOf(7 to 120),
        settings = mapOf("horizon" to 36),
    )

    @AfterTest
    fun deleteDataFolder() {
        dataFolder.deleteRecursively()
    }

    @Test
    fun `quello che si salva si rilegge uguale`() {
        assertTrue(store.save(2, "Al bar, più ricco", saved))
        assertEquals(listOf(null, null, "Al bar, più ricco") + List(9) { null }, store.descriptions())

        val loaded = SaveStore(dataFolder.path, testGame).load(2)!!
        assertEquals(saved.variables, loaded.variables)
        assertEquals(saved.flags, loaded.flags)
        assertEquals(saved.strings, loaded.strings)
        assertEquals(saved.inventoryRooms, loaded.inventoryRooms)
        assertEquals(saved.pictures, loaded.pictures)
        assertEquals(saved.objects, loaded.objects)
        assertEquals(saved.block, loaded.block)
        assertEquals(saved.startPositions, loaded.startPositions)
        assertEquals(saved.settings, loaded.settings)
    }

    @Test
    fun `la partita salvata da sola non occupa nessuno dei dodici posti`() {
        assertFalse(store.hasAutomatic)
        assertNull(store.loadAutomatic())
        store.saveAutomatic(saved)
        assertTrue(store.hasAutomatic)
        assertEquals(saved.variables, store.loadAutomatic()!!.variables)
        assertEquals(List(12) { null }, store.descriptions())
    }

    @Test
    fun `un posto vuoto non si carica`() = assertNull(store.load(0))

    @Test
    fun `un file rovinato si rifiuta ma occupa il suo posto`() {
        store.save(0, "Buono", saved)
        val file = File(dataFolder, "saves/prova/1.json")
        file.writeText(file.readText().dropLast(40))
        assertNull(store.load(0))
        assertEquals("???", store.descriptions().first())
    }

    @Test
    fun `un file con i valori sbagliati si rifiuta`() {
        store.save(0, "Buono", saved)
        val file = File(dataFolder, "saves/prova/1.json")
        file.writeText(file.readText().replace("\"flags\":[3,9]", "\"flags\":[3,999]"))
        assertNull(store.load(0))
    }

    @Test
    fun `il salvataggio di un'altra versione si rifiuta`() {
        store.save(0, "Buono", saved)
        assertNull(SaveStore(dataFolder.path, testGame.copy(interpreter = "2.917")).load(0))
    }

    @Test
    fun `se non si può scrivere lo dice`() {
        File(dataFolder, "saves").writeText("un file al posto della cartella")
        assertFalse(store.save(0, "Perso", saved))
    }
}

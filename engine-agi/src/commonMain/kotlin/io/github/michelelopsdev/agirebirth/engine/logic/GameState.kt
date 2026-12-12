package io.github.michelelopsdev.agirebirth.engine.logic

import io.github.michelelopsdev.agirebirth.engine.save.SavedGame
import io.github.michelelopsdev.agirebirth.engine.text.PlayerWord

// Lo stato del gioco: è tutto qui, per questo i salvataggi di AGI sono piccoli.
// Le variabili sono byte senza segno: i conti girano a 8 bit, 255 + 1 fa 0.
class GameState(inventoryRooms: List<Int> = emptyList()) {
    private val variables = IntArray(COUNT)
    private val flags = BooleanArray(COUNT)
    val strings = Array(STRING_COUNT) { "" }
    val controllers = BooleanArray(COUNT)

    // L'ultima frase del giocatore, già divisa in parole del vocabolario.
    var playerWords: List<PlayerWord> = emptyList()

    // Quale controller accende ogni tasto: lo decide il gioco con set.key.
    val keyControllers = mutableMapOf<AgiKey, Int>()

    // La stanza di ogni oggetto dell'inventario; CARRIED vuol dire che lo porta il giocatore.
    val inventoryRooms = inventoryRooms.toIntArray()
    private val firstInventoryRooms = inventoryRooms.toIntArray()

    fun variable(number: Int): Int = variables[number]

    fun setVariable(number: Int, value: Int) {
        variables[number] = value and 0xFF
    }

    fun flag(number: Int): Boolean = flags[number]

    // Un oggetto che il gioco non ha è come se non fosse in nessuna stanza.
    fun inventoryRoom(item: Int): Int = inventoryRooms.getOrElse(item) { 0 }

    fun setInventoryRoom(item: Int, room: Int) {
        if (item in inventoryRooms.indices) inventoryRooms[item] = room and 0xFF
    }

    fun setFlag(number: Int, value: Boolean) {
        flags[number] = value
    }

    // Come all'avvio, tranne i tasti di set.key: il gioco non li sceglie di nuovo quando ricomincia.
    fun restart() {
        variables.fill(0)
        flags.fill(false)
        strings.fill("")
        controllers.fill(false)
        playerWords = emptyList()
        firstInventoryRooms.copyInto(inventoryRooms)
    }

    // I comandi scritti e i tasti premuti prima di salvare non valgono più: se no "save" salverebbe di nuovo.
    // Il flag 12 dice alle logiche che la partita è appena stata ripresa.
    fun restore(saved: SavedGame) {
        restart()
        saved.variables.forEachIndexed(::setVariable)
        saved.flags.forEach { setFlag(it, true) }
        saved.strings.forEachIndexed { index, text -> strings[index] = text }
        saved.inventoryRooms.forEachIndexed(::setInventoryRoom)
        setFlag(PLAYER_COMMAND_FLAG, false)
        setFlag(SAID_ACCEPTED_FLAG, false)
        setVariable(KEY_PRESSED, 0)
        setVariable(UNKNOWN_WORD, 0)
        setFlag(RESTORE_FLAG, true)
    }

    companion object {
        const val COUNT = 256
        const val STRING_COUNT = 24
        const val CARRIED = 255

        // Le variabili con un significato fisso.
        const val ROOM = 0
        const val PREVIOUS_ROOM = 1
        const val EGO_EDGE = 2
        const val SCORE = 3
        const val OBJECT_EDGE_NUMBER = 4
        const val OBJECT_EDGE = 5
        const val EGO_DIRECTION = 6
        const val MAX_SCORE = 7
        const val UNKNOWN_WORD = 9
        const val CYCLE_DELAY = 10
        const val CLOCK_SECONDS = 11
        const val CLOCK_MINUTES = 12
        const val CLOCK_HOURS = 13
        const val CLOCK_DAYS = 14
        const val EGO_VIEW = 16
        const val KEY_PRESSED = 19
        const val COMPUTER = 20
        const val WINDOW_SECONDS = 21
        const val MAX_INPUT = 24
        const val CHOSEN_OBJECT = 25
        const val MONITOR = 26

        // I flag con un significato fisso.
        const val EGO_ON_WATER_FLAG = 0
        const val PLAYER_COMMAND_FLAG = 2
        const val EGO_ON_TRIGGER_FLAG = 3
        const val SAID_ACCEPTED_FLAG = 4
        const val NEW_ROOM_FLAG = 5
        const val RESTART_FLAG = 6
        const val SOUND_ON_FLAG = 9
        const val RESTORE_FLAG = 12
        const val CHOOSE_OBJECT_FLAG = 13
        const val MENU_ALLOWED_FLAG = 14
        const val WINDOW_STAYS_OPEN_FLAG = 15
        const val RESTART_WITHOUT_ASKING_FLAG = 16
    }
}

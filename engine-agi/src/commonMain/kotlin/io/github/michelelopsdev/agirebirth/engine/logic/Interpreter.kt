package io.github.michelelopsdev.agirebirth.engine.logic

import io.github.michelelopsdev.agirebirth.engine.picture.PicturePlanes
import io.github.michelelopsdev.agirebirth.engine.save.MemorySaveSlots
import io.github.michelelopsdev.agirebirth.engine.save.SaveSlots
import io.github.michelelopsdev.agirebirth.engine.save.SavedGame
import io.github.michelelopsdev.agirebirth.engine.screen.Font8x8
import io.github.michelelopsdev.agirebirth.engine.screen.ScreenPainter
import io.github.michelelopsdev.agirebirth.engine.sound.SoundResource
import io.github.michelelopsdev.agirebirth.engine.text.CommandTranslator
import io.github.michelelopsdev.agirebirth.engine.text.Vocabulary
import io.github.michelelopsdev.agirebirth.engine.view.GameScreen
import io.github.michelelopsdev.agirebirth.engine.view.ObjectPlacement
import io.github.michelelopsdev.agirebirth.engine.view.ViewResource
import kotlin.random.Random

// Il ciclo del gioco: legge un tasto, sceglie le direzioni, esegue la logica 0 che chiama le altre,
// anima e muove gli oggetti e ricompone lo schermo. Chi lo usa chiama cycle() ogni cycleMilliseconds.
// cycle() è suspend perché una logica può fermarsi a metà ad aspettare il giocatore.
class Interpreter(
    val state: GameState,
    loadLogic: (Int) -> LogicCode,
    private val host: GameHost = object : GameHost {},
    loadPicture: (Int) -> ByteArray = { throw LogicException("Nessuna immagine da caricare") },
    loadView: (Int) -> ViewResource = { throw LogicException("Nessuna VIEW da caricare") },
    loadSound: (Int) -> SoundResource = { throw LogicException("Nessun suono da caricare") },
    objectNames: List<String> = emptyList(),
    vocabulary: Vocabulary = Vocabulary(emptyList()),
    // Solo per le prove: si esce dal titolo con Invio e si arriva qui invece che dove vuole il gioco.
    private var startRoom: Int? = null,
    // Le frasi che scrive l'interprete, da tradurre.
    private val interpreterText: (String) -> String = { it },
    commandTranslator: CommandTranslator = CommandTranslator(),
    saveSlots: SaveSlots = MemorySaveSlots(),
    // Con un seme fisso la stessa partita va sempre allo stesso modo: serve ai test.
    random: Random = Random.Default,
) {
    val screen = GameScreen()
    private val sounds = SoundCommands(state, host, loadSound)

    // Anche mentre una logica aspetta il tempo passa, e la musica va avanti.
    private val timedHost = object : GameHost by host {
        override suspend fun waitingForKey() {
            host.waitingForKey()
            sounds.advance(GameHost.KEY_WAIT_MILLISECONDS)
        }

        override suspend fun pause(milliseconds: Int) {
            host.pause(milliseconds)
            sounds.advance(milliseconds)
        }
    }
    private val placement = ObjectPlacement(screen) { ground ->
        state.setFlag(GameState.EGO_ON_WATER_FLAG, ground.water)
        state.setFlag(GameState.EGO_ON_TRIGGER_FLAG, ground.trigger)
    }
    private val motion = Motion(state, screen, placement, random)
    private val animation = Animation(state, placement)
    private val keyboard = Keyboard(state, screen, motion)
    private val clock = GameClock(state)
    val texts = TextCommands(state, keyboard, timedHost, loadLogic, objectNames, interpreterText)
    val inputs = InputCommands(state, keyboard, timedHost, texts, vocabulary, commandTranslator)
    private val status = StatusLine(state, texts.screen, interpreterText)
    private val menu = GameMenu(state, keyboard, timedHost)
    private val inventory = InventoryScreen(state, keyboard, timedHost, texts, screen, objectNames, loadView, interpreterText)
    private val shake = ScreenShake(timedHost)
    private val objects =
        ObjectCommands(state, screen, placement, motion, animation, loadPicture, loadView, onPictureShown = texts::pictureShown)
    private val logics: LogicInterpreter = LogicInterpreter(
        state,
        loadLogic,
        commands = Commands(state, random),
        conditions = ConditionEvaluator(state, hasKey = { keyboard.hasKey(timedHost::waitingForKey) }, said = SaidTest(state)::matches, objectTest = objects::test),
        host = timedHost,
        moreCommands = listOf(
            CommandGroup { name, arguments, _ -> objects.execute(name, arguments) },
            CommandGroup { name, arguments, logic -> saves.execute(name, arguments, logic) },
            texts, inputs, status, menu, inventory, shake, sounds,
        ),
        confirm = { texts.showMessage(interpreterText(it)) },
        restoreGame = { saves.restore() },
    )
    private val saver = GameSaver(state, screen, motion, objects, texts, inputs, status, sounds, logics, menu, loadView)
    private val saves: SaveCommands = SaveCommands(state, keyboard, timedHost, texts, saver, saveSlots, interpreterText)

    // La domanda a cui chi gioca deve rispondere scrivendo.
    val question: Question? get() = inputs.question ?: saves.question

    val writing: Writing
        get() = when {
            question != null -> Writing.ANSWER
            keyboard.blocked -> Writing.NOTHING
            inputs.enabled -> Writing.COMMAND
            else -> Writing.SINGLE_KEY
        }

    var cycles = 0
        private set
    var quit = false
        private set

    // v10 conta i ventesimi di secondo; con 0 il gioco va più veloce che può, 40 cicli al secondo.
    val cycleMilliseconds: Int get() = maxOf(FASTEST_CYCLE, state.variable(GameState.CYCLE_DELAY) * 50)

    val skipped: Map<String, Int> get() = logics.skipped

    init {
        texts.onGraphics = {
            status.redraw()
            inputs.redraw()
        }
        prepareState()
    }

    private fun prepareState() {
        // I valori che l'interprete originale mette all'avvio: un PC con scheda EGA, il suono acceso,
        // 41 caratteri per la riga dei comandi. Si comincia come se si entrasse nella stanza 0.
        state.setVariable(GameState.COMPUTER, 0)
        state.setVariable(GameState.MONITOR, MONITOR_EGA)
        state.setVariable(GameState.MAX_INPUT, 41)
        state.setFlag(GameState.SOUND_ON_FLAG, true)
        state.setFlag(GameState.NEW_ROOM_FLAG, true)
    }

    // Lo schermo intero com'è adesso, 320x200 colori EGA.
    fun paint(painter: ScreenPainter): ByteArray =
        painter.paint(
            screen.visible,
            texts.roomRow,
            text = inventory.shown ?: texts.screen,
            window = texts.window.takeIf { inventory.shown == null },
            menu = menu.picture,
            moved = shake.moved,
        )

    // La partita com'è tra un ciclo e l'altro, per continuarla in un altro interprete: si usa per cambiare lingua.
    // null con una finestra aperta, che andrebbe persa.
    fun snapshot(): SavedGame? = if (texts.window == null) saver.take() else null

    // Da chiamare dopo il primo ciclo, in cui il gioco prepara menu e tasti.
    fun resume(saved: SavedGame) = saver.putBack(saved)

    fun pressKey(key: AgiKey) = keyboard.press(key)

    // Un tocco sullo schermo può far camminare Larry. Con un messaggio aperto o una domanda no.
    val canWalk: Boolean get() = question == null && !keyboard.blocked && motion.canWalk

    // x e y sono punti dello schermo di 320x200.
    fun walkTo(x: Int, y: Int) {
        if (canWalk) motion.walkTo(x / 2, y - texts.roomRow * Font8x8.SIZE)
    }

    suspend fun cycle() {
        if (quit) return
        cycles++
        clock.advance(cycleMilliseconds)
        sounds.advance(cycleMilliseconds)
        menu.openIfRequested()
        if (startRoom != null) keyboard.press(AgiKey.ENTER)
        readKeys()
        motion.syncEgoDirection()
        motion.chooseDirections()
        if (!runLogics()) return
        state.controllers.fill(false)
        screen.objects[GameScreen.EGO].direction = state.variable(GameState.EGO_DIRECTION)
        state.setFlag(GameState.NEW_ROOM_FLAG, false)
        state.setFlag(GameState.RESTART_FLAG, false)
        state.setFlag(GameState.RESTORE_FLAG, false)
        status.refresh()
        updateObjects()
        screen.refresh()
        forgetInput()
    }

    // Mentre si scrive un comando si leggono tutti i tasti arrivati, fino a Invio: chi scrive veloce non
    // deve aspettare il gioco. Altrimenti se ne legge uno per ciclo.
    private fun readKeys() {
        keyboard.startCycle()
        do {
            val key = keyboard.readNext() ?: return
            inputs.type(key)
        } while (inputs.enabled && key != AgiKey.ENTER)
    }

    // Dopo un cambio di stanza o una partita ripresa la logica 0 riparte subito, nello stesso ciclo.
    // Restituisce false se il ciclo finisce qui, perché il gioco è finito o ricomincia.
    private suspend fun runLogics(): Boolean {
        repeat(MAX_ROOM_CHANGES) {
            when (val result = logics.run(0)) {
                RunResult.Finished -> return true
                RunResult.Quit -> {
                    sounds.stop()
                    quit = true
                    return false
                }
                RunResult.Restart -> {
                    restart()
                    return false
                }
                // La stanza è già pronta: la logica 0 trova il flag 12 acceso.
                RunResult.Restored -> Unit
                is RunResult.NewRoom -> enterRoom(nextRoom(result.room))
            }
        }
        throw LogicException("Il gioco continua a cambiare stanza senza fermarsi (stanza ${state.variable(GameState.ROOM)})")
    }

    // Tutto torna come all'avvio, e il flag 6 dice alla logica 0 che la partita ricomincia: così salta
    // il titolo e il quiz. I menu restano quelli già preparati.
    private fun restart() {
        sounds.stop()
        state.restart()
        prepareState()
        state.setFlag(GameState.RESTART_FLAG, true)
        state.setVariable(GameState.CYCLE_DELAY, NORMAL_SPEED)
        screen.restart()
        motion.resetForRoom()
        logics.forgetStartPositions()
        texts.closeWindow()
        inputs.restart()
        menu.enableAll()
    }

    // Nel primo ciclo il gioco entra nel titolo: si lascia fare, perché prepara lì la partita.
    private fun nextRoom(wanted: Int): Int {
        val chosen = startRoom
        if (chosen == null || cycles == 1) return wanted
        startRoom = null
        return chosen
    }

    private fun updateObjects() {
        val active = screen.activeObjects
        if (active.isEmpty()) return
        active.forEach(animation::advance)
        motion.moveAll()
        // object.on.water e object.on.land per Larry valgono un ciclo solo.
        val ego = screen.objects[GameScreen.EGO]
        ego.onWater = false
        ego.onLand = false
    }

    // Quello che ha scritto il giocatore vale un ciclo solo.
    private fun forgetInput() {
        state.setFlag(GameState.PLAYER_COMMAND_FLAG, false)
        state.setFlag(GameState.SAID_ACCEPTED_FLAG, false)
        state.setVariable(GameState.KEY_PRESSED, 0)
        state.setVariable(GameState.UNKNOWN_WORD, 0)
    }

    // Chi esce da un bordo entra da quello opposto: da destra si arriva a sinistra, dall'alto in basso.
    private fun placeEgoAtOppositeEdge() {
        val ego = screen.objects[GameScreen.EGO]
        when (state.variable(GameState.EGO_EDGE)) {
            ScreenEdge.TOP -> ego.y = PicturePlanes.HEIGHT - 1
            ScreenEdge.RIGHT -> ego.x = 0
            ScreenEdge.BOTTOM -> ego.y = screen.horizon + 1
            ScreenEdge.LEFT -> ego.x = PicturePlanes.WIDTH - ego.width
        }
    }

    // Come l'originale: la stanza di prima va in v1, quella nuova in v0, si azzerano i bordi toccati
    // e la parola sconosciuta, e il flag 5 dice alle logiche che la stanza è appena cominciata.
    // Il suono si ferma, e il suo flag acceso lo trova la stanza nuova.
    private fun enterRoom(room: Int) {
        sounds.stop()
        screen.resetForRoom()
        motion.resetForRoom()
        logics.forgetStartPositions()
        state.controllers.fill(false)
        state.setFlag(GameState.PLAYER_COMMAND_FLAG, false)
        placeEgoAtOppositeEdge()
        state.setVariable(GameState.EGO_VIEW, screen.objects[GameScreen.EGO].view?.number ?: 0)
        val previous = state.variable(GameState.ROOM)
        state.setVariable(GameState.PREVIOUS_ROOM, previous)
        state.setVariable(GameState.ROOM, room)
        state.setVariable(GameState.OBJECT_EDGE_NUMBER, 0)
        state.setVariable(GameState.OBJECT_EDGE, 0)
        state.setVariable(GameState.UNKNOWN_WORD, 0)
        state.setVariable(GameState.EGO_EDGE, 0)
        state.setFlag(GameState.NEW_ROOM_FLAG, true)
        status.redraw()
        inputs.redraw()
        host.roomChanged(previous, room)
    }

    private companion object {
        const val MONITOR_EGA = 3
        const val FASTEST_CYCLE = 25
        const val NORMAL_SPEED = 2

        // L'originale non ha un limite, ma due stanze che si rimandano per sempre sono un errore.
        const val MAX_ROOM_CHANGES = 20
    }
}

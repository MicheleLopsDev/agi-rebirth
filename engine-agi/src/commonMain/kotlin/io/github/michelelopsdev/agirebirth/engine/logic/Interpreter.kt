package io.github.michelelopsdev.agirebirth.engine.logic

import io.github.michelelopsdev.agirebirth.engine.picture.PicturePlanes
import io.github.michelelopsdev.agirebirth.engine.screen.ScreenPainter
import io.github.michelelopsdev.agirebirth.engine.view.GameScreen
import io.github.michelelopsdev.agirebirth.engine.view.ObjectPlacement
import io.github.michelelopsdev.agirebirth.engine.view.ViewResource

// Il ciclo del gioco: legge un tasto, sceglie le direzioni, esegue la logica 0 che chiama le altre,
// anima e muove gli oggetti e ricompone lo schermo. Chi lo usa chiama cycle() ogni cycleMilliseconds.
// cycle() è suspend perché una logica può fermarsi a metà ad aspettare il giocatore.
class Interpreter(
    val state: GameState,
    loadLogic: (Int) -> LogicCode,
    private val host: GameHost = object : GameHost {},
    loadPicture: (Int) -> ByteArray = { throw LogicException("Nessuna immagine da caricare") },
    loadView: (Int) -> ViewResource = { throw LogicException("Nessuna VIEW da caricare") },
    objectNames: List<String> = emptyList(),
    // Solo per le prove: il primo cambio di stanza porta qui invece che dove vuole il gioco.
    private var startRoom: Int? = null,
) {
    val screen = GameScreen()
    private val placement = ObjectPlacement(screen) { ground ->
        state.setFlag(GameState.EGO_ON_WATER_FLAG, ground.water)
        state.setFlag(GameState.EGO_ON_TRIGGER_FLAG, ground.trigger)
    }
    private val motion = Motion(state, screen, placement)
    private val animation = Animation(state, placement)
    private val keyboard = Keyboard(state, screen, motion)
    private val clock = GameClock(state)
    val texts = TextCommands(state, keyboard, host, loadLogic, objectNames)
    private val objects =
        ObjectCommands(state, screen, placement, motion, animation, loadPicture, loadView, onPictureShown = texts::pictureShown)
    private val logics = LogicInterpreter(
        state,
        loadLogic,
        conditions = ConditionEvaluator(state, hasKey = { keyboard.hasKey(host::waitingForKey) }, objectTest = objects::test),
        host = host,
        objects = objects,
        texts = texts,
    )
    var cycles = 0
        private set
    var quit = false
        private set

    // v10 conta i ventesimi di secondo; con 0 il gioco va più veloce che può, 40 cicli al secondo.
    val cycleMilliseconds: Int get() = maxOf(FASTEST_CYCLE, state.variable(GameState.CYCLE_DELAY) * 50)

    val skipped: Map<String, Int> get() = logics.skipped

    init {
        // I valori che l'interprete originale mette all'avvio: un PC con scheda EGA, il suono acceso,
        // 41 caratteri per la riga dei comandi. Si comincia come se si entrasse nella stanza 0.
        state.setVariable(GameState.COMPUTER, 0)
        state.setVariable(GameState.MONITOR, MONITOR_EGA)
        state.setVariable(GameState.MAX_INPUT, 41)
        state.setFlag(GameState.SOUND_ON_FLAG, true)
        state.setFlag(GameState.NEW_ROOM_FLAG, true)
    }

    // Lo schermo intero com'è adesso, 320x200 colori EGA.
    fun paint(painter: ScreenPainter): ByteArray = painter.paint(screen.visible, texts.roomRow, texts.screen, texts.window)

    fun pressKey(key: AgiKey) = keyboard.press(key)

    suspend fun cycle() {
        if (quit) return
        cycles++
        clock.advance(cycleMilliseconds)
        keyboard.readNext()
        motion.syncEgoDirection()
        motion.chooseDirections()
        runLogics()
        if (quit) return
        state.controllers.fill(false)
        screen.objects[GameScreen.EGO].direction = state.variable(GameState.EGO_DIRECTION)
        state.setFlag(GameState.NEW_ROOM_FLAG, false)
        state.setFlag(GameState.RESTART_FLAG, false)
        state.setFlag(GameState.RESTORE_FLAG, false)
        updateObjects()
        screen.refresh()
        forgetInput()
    }

    // Dopo un cambio di stanza la logica 0 riparte subito, nello stesso ciclo.
    private suspend fun runLogics() {
        repeat(MAX_ROOM_CHANGES) {
            when (val result = logics.run(0)) {
                RunResult.Finished -> return
                RunResult.Quit -> {
                    quit = true
                    return
                }
                is RunResult.NewRoom -> {
                    enterRoom(startRoom ?: result.room)
                    startRoom = null
                }
            }
        }
        throw LogicException("Il gioco continua a cambiare stanza senza fermarsi (stanza ${state.variable(GameState.ROOM)})")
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
    private fun enterRoom(room: Int) {
        screen.resetForRoom()
        motion.resetForRoom()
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
        host.roomChanged(previous, room)
    }

    private companion object {
        const val MONITOR_EGA = 3
        const val FASTEST_CYCLE = 25

        // L'originale non ha un limite, ma due stanze che si rimandano per sempre sono un errore.
        const val MAX_ROOM_CHANGES = 20
    }
}

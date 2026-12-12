package io.github.michelelopsdev.agirebirth.engine.logic

import io.github.michelelopsdev.agirebirth.engine.save.SavedGame
import io.github.michelelopsdev.agirebirth.engine.save.restore
import io.github.michelelopsdev.agirebirth.engine.save.toSaved
import io.github.michelelopsdev.agirebirth.engine.view.GameScreen
import io.github.michelelopsdev.agirebirth.engine.view.ViewResource

// Prende una partita com'è adesso e ce la rimette. Ogni parte dell'interprete dice cosa salvare di suo.
class GameSaver(
    private val state: GameState,
    private val screen: GameScreen,
    private val motion: Motion,
    private val objects: ObjectCommands,
    private val texts: TextCommands,
    private val inputs: InputCommands,
    private val status: StatusLine,
    private val sounds: SoundCommands,
    private val logics: LogicInterpreter,
    private val menu: GameMenu,
    private val loadView: (Int) -> ViewResource,
) {
    fun take(): SavedGame {
        val flags = (0 until GameState.COUNT).filter(state::flag).toSet()
        return SavedGame(
            variables = List(GameState.COUNT, state::variable),
            // Riprendendo, la musica non c'è più: per il gioco è finita, altrimenti aspetterebbe per sempre.
            flags = (flags + listOfNotNull(sounds.endFlag)).sorted(),
            strings = state.strings.toList(),
            inventoryRooms = state.inventoryRooms.toList(),
            pictures = objects.history.steps,
            objects = screen.objects.toSaved(),
            block = motion.block?.edges,
            startPositions = logics.startPositions.toMap(),
            settings = texts.settings() + mapOf(
                HORIZON to screen.horizon,
                PLAYER_CONTROL to (if (motion.playerControl) 1 else 0),
                COMMAND_LINE to (if (inputs.enabled) 1 else 0),
                STATUS_LINE to (if (status.visible) 1 else 0),
            ),
        )
    }

    // Prima i disegni, quando in giro non c'è ancora nessuno: un oggetto in mezzo sposterebbe quelli
    // che add.to.pic incolla nella stanza.
    fun putBack(saved: SavedGame) {
        sounds.stop()
        screen.restart()
        state.restore(saved)
        objects.drawAgain(saved.pictures)
        for ((number, values) in saved.objects) screen.objects[number].restore(values, loadView)
        screen.horizon = saved.settings.getValue(HORIZON)
        motion.resetForRoom()
        motion.playerControl = saved.settings[PLAYER_CONTROL] != 0
        // Larry riparte da fermo: chi riprende una partita non deve trovarlo già in mezzo alla strada.
        if (motion.playerControl) {
            state.setVariable(GameState.EGO_DIRECTION, 0)
            screen.objects[GameScreen.EGO].direction = 0
        }
        motion.block = saved.block?.let { (left, top, right, bottom) -> Block(left, top, right, bottom) }
        logics.startPositions.clear()
        logics.startPositions.putAll(saved.startPositions)
        menu.enableAll()
        texts.restore(saved.settings)
        status.restore(saved.settings[STATUS_LINE] != 0)
        inputs.restore(saved.settings[COMMAND_LINE] != 0)
        screen.showPicture()
    }

    private companion object {
        const val HORIZON = "horizon"
        const val PLAYER_CONTROL = "playerControl"
        const val COMMAND_LINE = "commandLine"
        const val STATUS_LINE = "statusLine"
    }
}

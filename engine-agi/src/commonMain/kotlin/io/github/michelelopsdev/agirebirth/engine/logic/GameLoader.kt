package io.github.michelelopsdev.agirebirth.engine.logic

import io.github.michelelopsdev.agirebirth.engine.GameFiles
import io.github.michelelopsdev.agirebirth.engine.resources.AgiResources
import io.github.michelelopsdev.agirebirth.engine.save.MemorySaveSlots
import io.github.michelelopsdev.agirebirth.engine.save.SaveSlots
import io.github.michelelopsdev.agirebirth.engine.sound.SoundResource
import io.github.michelelopsdev.agirebirth.engine.sound.readSound
import io.github.michelelopsdev.agirebirth.engine.text.Translation
import io.github.michelelopsdev.agirebirth.engine.text.Vocabulary
import io.github.michelelopsdev.agirebirth.engine.text.readInventoryObjects
import io.github.michelelopsdev.agirebirth.engine.text.readVocabulary
import io.github.michelelopsdev.agirebirth.engine.view.ViewResource
import io.github.michelelopsdev.agirebirth.engine.view.readView
import kotlin.random.Random

// Prepara una partita nuova dai file del gioco. Logiche, VIEW e suoni si leggono una volta sola.
// I testi si traducono qui, mentre si leggono: il resto dell'interprete non sa in che lingua sono.
fun newGame(
    files: GameFiles,
    host: GameHost = object : GameHost {},
    startRoom: Int? = null,
    translation: Translation = Translation(),
    saveSlots: SaveSlots = MemorySaveSlots(),
    random: Random = Random.Default,
): Interpreter {
    val resources = AgiResources(files)
    val inventory = files.read("OBJECT")?.let { readInventoryObjects(it) }.orEmpty()
    val logics = mutableMapOf<Int, LogicCode>()
    val views = mutableMapOf<Int, ViewResource>()
    val sounds = mutableMapOf<Int, SoundResource>()
    return Interpreter(
        GameState(inventory.map { it.startRoom }),
        loadLogic = { number -> logics.getOrPut(number) { readLogicCode(number, resources.logic(number)).translated(translation) } },
        host = host,
        loadPicture = { number ->
            host.pictureLoaded(number)
            resources.picture(number)
        },
        loadView = { number -> views.getOrPut(number) { readView(number, resources.view(number)).translated(translation) } },
        loadSound = { number -> sounds.getOrPut(number) { readSound(number, resources.sound(number)) } },
        objectNames = inventory.map { translation.objectName(it.number, it.name) },
        vocabulary = files.read("WORDS.TOK")?.let { readVocabulary(it) } ?: Vocabulary(emptyList()),
        startRoom = startRoom,
        interpreterText = translation::interpreterText,
        commandTranslator = translation.commands,
        saveSlots = saveSlots,
        random = random,
    )
}

private fun LogicCode.translated(translation: Translation) =
    LogicCode(number, code, messages.mapValues { (message, english) -> translation.message(number, message, english) })

private fun ViewResource.translated(translation: Translation) =
    ViewResource(number, loops, description?.let { translation.viewDescription(number, it) })

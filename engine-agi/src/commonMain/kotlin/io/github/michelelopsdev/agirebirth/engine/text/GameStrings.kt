package io.github.michelelopsdev.agirebirth.engine.text

import io.github.michelelopsdev.agirebirth.engine.GameFiles
import io.github.michelelopsdev.agirebirth.engine.resources.AgiResources
import io.github.michelelopsdev.agirebirth.engine.resources.ResourceType
import io.github.michelelopsdev.agirebirth.engine.view.readView

enum class StringKind(val label: String) {
    MESSAGE("message"),
    OBJECT("object"),
    VIEW("view"),
}

// Un testo del gioco da tradurre. L'indirizzo è la chiave che collega traduzione e originale.
data class GameString(val address: String, val kind: StringKind, val text: String, val context: String)

// Tutti i testi del gioco: prima i messaggi delle logiche in ordine, poi i nomi degli oggetti
// e le loro descrizioni, che stanno dentro le VIEW.
// L'oggetto 0 è il segnaposto "?" del gioco e non si traduce.
fun extractGameStrings(files: GameFiles): List<GameString> {
    val resources = AgiResources(files)
    val messages = resources.numbers(ResourceType.LOGIC).flatMap { logicNumber ->
        readLogicMessages(resources.logic(logicNumber)).map { message ->
            GameString(messageAddress(logicNumber, message.number), StringKind.MESSAGE, message.text, messageContext(logicNumber, message.text))
        }
    }
    val objects = files.read("object")?.let { readInventoryObjects(it) } ?: emptyList()
    val objectNames = objects.filter { it.number != 0 }.map { item ->
        GameString(objectAddress(item.number), StringKind.OBJECT, item.name, objectContext(item.startRoom))
    }
    val descriptions = resources.numbers(ResourceType.VIEW).mapNotNull { number ->
        readView(number, resources.view(number)).description
            ?.let { GameString(viewAddress(number), StringKind.VIEW, it, "descrizione di un oggetto visto da vicino") }
    }
    return messages + objectNames + descriptions
}

// I codici che l'interprete sostituisce mentre stampa, per esempio %w1 o %v18.
private val codePattern = Regex("%([a-z])(\\d+)")

fun messageContext(logicNumber: Int, text: String): String {
    val parts = mutableListOf("logica $logicNumber")
    val codes = codePattern.findAll(text).map { it.value }.distinct().toList()
    if (codes.isNotEmpty()) parts.add(codes.joinToString(", ") { "$it = ${codeMeaning(it)}" })
    if ('\n' in text) {
        val lines = text.split('\n')
        parts.add("a capo fissi: ${lines.size} righe, la più lunga ${lines.maxOf { it.length }} caratteri")
    }
    return parts.joinToString("; ")
}

private fun codeMeaning(code: String): String {
    val number = code.drop(2)
    return when (code[1]) {
        'v' -> "numero (variabile $number)"
        'm' -> "messaggio $number di questa logica"
        'g' -> "messaggio $number della logica 0"
        'w' -> "parola $number scritta dal giocatore"
        's' -> "testo $number"
        'o' -> "nome dell'oggetto $number"
        else -> "codice sconosciuto, da lasciare com'è"
    }
}

fun objectContext(startRoom: Int): String = when (startRoom) {
    CARRIED_BY_PLAYER -> "oggetto dell'inventario, in tasca a Larry all'inizio"
    0 -> "oggetto dell'inventario, compare durante il gioco"
    else -> "oggetto dell'inventario, all'inizio nella stanza $startRoom"
}

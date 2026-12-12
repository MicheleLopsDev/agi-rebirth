package io.github.michelelopsdev.agirebirth.engine.text

// Il gioco in un'altra lingua: i comandi del giocatore e i testi, cercati per indirizzo come in strings_<lingua>.json.
// Quello che manca resta in inglese: il gioco non si blocca mai.
class Translation(
    private val texts: Map<String, String> = emptyMap(),
    // Le poche frasi scritte dall'interprete e non dal gioco, cercate per testo inglese.
    private val interpreterTexts: Map<String, String> = emptyMap(),
    val commands: CommandTranslator = CommandTranslator(),
) {
    fun message(logic: Int, number: Int, english: String): String = texts[messageAddress(logic, number)] ?: english

    fun objectName(number: Int, english: String): String = texts[objectAddress(number)] ?: english

    fun viewDescription(number: Int, english: String): String = texts[viewAddress(number)] ?: english

    fun interpreterText(english: String): String = interpreterTexts[english] ?: english
}

// Gli indirizzi dei testi: "53.12" è il messaggio 12 della logica 53, "object.5" il nome dell'oggetto 5
// dell'inventario, "view.101" la descrizione dentro la VIEW 101.
fun messageAddress(logic: Int, number: Int) = "$logic.$number"

fun objectAddress(number: Int) = "object.$number"

fun viewAddress(number: Int) = "view.$number"

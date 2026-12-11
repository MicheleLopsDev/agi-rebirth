package io.github.michelelopsdev.agirebirth.extractor

import io.github.michelelopsdev.agirebirth.content.StringCatalog
import org.apache.commons.csv.CSVFormat
import org.apache.commons.csv.CSVParser
import org.apache.commons.csv.CSVPrinter
import java.io.Reader
import java.io.Writer

// Il foglio di traduzione, ripreso da Z-Machine Rebirth con le stesse colonne: una riga per testo,
// da aprire in Google Fogli, LibreOffice o Excel (docs/08-sessione-2-testi.md).
// Senza "#" un foglio leggerebbe indirizzi come "53.12" come numeri.
private const val ADDRESS_PREFIX = "#"
private const val OBJECT_PREFIX = "object."
private val COLUMNS = arrayOf("indirizzo", "tipo", "oggetto", "inglese", "contesto", "bozza", "traduzione")

fun writeSheet(catalog: StringCatalog, output: Writer) {
    val format = CSVFormat.DEFAULT.builder().setHeader(*COLUMNS).get()
    CSVPrinter(output, format).use { printer ->
        for (string in catalog.strings) {
            printer.printRecord(
                ADDRESS_PREFIX + string.address,
                string.kind,
                // Per i nomi degli oggetti la colonna "oggetto" ha il numero, come in Z-Machine Rebirth.
                if (string.address.startsWith(OBJECT_PREFIX)) string.address.removePrefix(OBJECT_PREFIX) else "",
                string.text,
                string.context ?: "",
                "",
                "",
            )
        }
    }
}

class SheetResult(val catalog: StringCatalog, val translated: Int, val fromDraft: Int, val missing: Int)

// Per ogni testo vale la traduzione rivista, se c'è; altrimenti la bozza; altrimenti resta l'inglese.
// Contano solo indirizzo, bozza e traduzione: l'ordine delle righe e le altre colonne non si leggono.
fun readSheet(original: StringCatalog, input: Reader, language: String): SheetResult {
    val format = CSVFormat.DEFAULT.builder().setHeader().setSkipHeaderRecord(true).get()
    val rows = CSVParser.parse(input, format).use { parser ->
        parser.records.associateBy { it.get("indirizzo").removePrefix(ADDRESS_PREFIX) }
    }
    var translated = 0
    var fromDraft = 0
    var missing = 0
    val strings = original.strings.map { string ->
        val row = rows[string.address]
        val revised = row?.get("traduzione").orEmpty()
        val draft = row?.get("bozza").orEmpty()
        val text = when {
            revised.isNotBlank() -> { translated++; revised }
            draft.isNotBlank() -> { fromDraft++; draft }
            else -> { missing++; string.text }
        }
        string.copy(text = keepSpaces(string.text, text))
    }
    return SheetResult(original.copy(language = language, strings = strings), translated, fromDraft, missing)
}

// Google Translate e i fogli tolgono spazi e a capo all'inizio e alla fine: si rimettono come nell'originale.
fun keepSpaces(original: String, translation: String): String {
    val leading = original.takeWhile { it == ' ' || it == '\n' }
    val trailing = original.takeLastWhile { it == ' ' || it == '\n' }
    val core = translation.trim(' ', '\n')
    return if (core.isEmpty()) original else leading + core + trailing
}

package io.github.michelelopsdev.agirebirth

import android.content.ContentResolver
import android.net.Uri
import android.provider.DocumentsContract
import android.provider.DocumentsContract.Document
import io.github.michelelopsdev.agirebirth.engine.GameFiles

// Legge in memoria i file della cartella scelta con il selettore di sistema, senza entrare nelle sottocartelle.
// I file troppo grandi per essere di un gioco AGI si saltano: si potrebbe scegliere la cartella dei video.
fun readGameFolder(resolver: ContentResolver, folder: Uri): GameFiles {
    val files = GameFiles()
    val children = DocumentsContract.buildChildDocumentsUriUsingTree(folder, DocumentsContract.getTreeDocumentId(folder))
    val columns = arrayOf(Document.COLUMN_DOCUMENT_ID, Document.COLUMN_DISPLAY_NAME, Document.COLUMN_SIZE, Document.COLUMN_MIME_TYPE)
    resolver.query(children, columns, null, null, null)?.use { rows ->
        while (rows.moveToNext()) {
            if (rows.getString(3) == Document.MIME_TYPE_DIR || rows.getLong(2) > LARGEST_FILE) continue
            val file = DocumentsContract.buildDocumentUriUsingTree(folder, rows.getString(0))
            val content = resolver.openInputStream(file)?.use { it.readBytes() } ?: continue
            files.write(rows.getString(1), content)
        }
    }
    return files
}

private const val LARGEST_FILE = 2_000_000L

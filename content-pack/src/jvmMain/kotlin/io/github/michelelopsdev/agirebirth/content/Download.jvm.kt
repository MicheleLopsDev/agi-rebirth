package io.github.michelelopsdev.agirebirth.content

import java.io.ByteArrayOutputStream
import java.io.IOException
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URL

private const val TIMEOUT_MILLISECONDS = 15_000

actual fun downloadFile(url: String): ByteArray? {
    if (!url.startsWith("https://")) return null
    return try {
        val connection = URL(url).openConnection() as HttpURLConnection
        connection.connectTimeout = TIMEOUT_MILLISECONDS
        connection.readTimeout = TIMEOUT_MILLISECONDS
        try {
            if (connection.responseCode != HttpURLConnection.HTTP_OK) return null
            connection.inputStream.use { it.readUpTo(MAX_DOWNLOAD_SIZE + 1) }.takeIf { it.size <= MAX_DOWNLOAD_SIZE }
        } finally {
            connection.disconnect()
        }
    } catch (_: IOException) {
        null
    }
}

// readNBytes su Android c'è solo dalla versione 13.
private fun InputStream.readUpTo(limit: Int): ByteArray {
    val output = ByteArrayOutputStream()
    val buffer = ByteArray(8192)
    while (output.size() < limit) {
        val count = read(buffer)
        if (count < 0) break
        output.write(buffer, 0, count)
    }
    return output.toByteArray()
}

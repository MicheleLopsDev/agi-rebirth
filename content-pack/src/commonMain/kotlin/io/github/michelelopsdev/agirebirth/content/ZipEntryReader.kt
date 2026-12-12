package io.github.michelelopsdev.agirebirth.content

// Legge un solo file dallo zip, cercato per nome; null se non c'è o se non è uno zip.
// Gli altri file non si estraggono mai.
expect fun readZipEntry(zip: ByteArray, name: String): ByteArray?

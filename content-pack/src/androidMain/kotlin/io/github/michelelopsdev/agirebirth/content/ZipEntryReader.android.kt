package io.github.michelelopsdev.agirebirth.content

import java.util.zip.ZipInputStream

actual fun readZipEntry(zip: ByteArray, name: String): ByteArray? =
    ZipInputStream(zip.inputStream()).use { input ->
        val found = generateSequence { input.nextEntry }.any { it.name == name }
        if (found) input.readBytes() else null
    }

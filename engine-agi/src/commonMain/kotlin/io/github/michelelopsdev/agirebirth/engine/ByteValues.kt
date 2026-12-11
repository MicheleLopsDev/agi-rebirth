package io.github.michelelopsdev.agirebirth.engine

// In Kotlin Byte va da -128 a 127: nei formati AGI ogni byte è un numero da 0 a 255.
internal fun Byte.toUnsigned(): Int = toInt() and 0xFF

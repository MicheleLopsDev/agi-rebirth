package io.github.michelelopsdev.agirebirth.engine.resources

// Dove sta una risorsa: in quale volume (vol.0, vol.1...) e a quale byte.
data class ResourceLocation(val volume: Int, val offset: Int)

// Legge un indice (logdir, picdir, viewdir, snddir). Ogni risorsa occupa 3 byte, nell'ordine dei numeri:
// i 4 bit alti del primo byte sono il volume, gli altri 20 bit la posizione nel volume.
// FF FF FF vuol dire che la risorsa con quel numero non esiste.
fun readResourceDirectory(bytes: ByteArray): Map<Int, ResourceLocation> {
    val locations = mutableMapOf<Int, ResourceLocation>()
    for (number in 0 until bytes.size / 3) {
        val first = bytes[number * 3].toUnsigned()
        val second = bytes[number * 3 + 1].toUnsigned()
        val third = bytes[number * 3 + 2].toUnsigned()
        if (first == 0xFF && second == 0xFF && third == 0xFF) continue
        val volume = first shr 4
        val offset = ((first and 0x0F) shl 16) or (second shl 8) or third
        locations[number] = ResourceLocation(volume, offset)
    }
    return locations
}

// In Kotlin Byte va da -128 a 127: nei formati AGI ogni byte è un numero da 0 a 255.
internal fun Byte.toUnsigned(): Int = toInt() and 0xFF

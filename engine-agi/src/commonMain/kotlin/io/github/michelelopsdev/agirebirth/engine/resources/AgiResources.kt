package io.github.michelelopsdev.agirebirth.engine.resources

import io.github.michelelopsdev.agirebirth.engine.GameFiles
import io.github.michelelopsdev.agirebirth.engine.toUnsigned

enum class ResourceType(val directoryFile: String, val label: String) {
    LOGIC("logdir", "logica"),
    PICTURE("picdir", "immagine"),
    VIEW("viewdir", "view"),
    SOUND("snddir", "suono"),
}

class ResourceException(message: String) : Exception(message)

// Le risorse del gioco: logiche, immagini, VIEW e suoni, cercate negli indici e lette dai volumi.
// Nei volumi ogni risorsa inizia con 5 byte: 12 34, il numero del volume e la lunghezza (little endian).
class AgiResources(private val files: GameFiles) {
    private val directories: Map<ResourceType, Map<Int, ResourceLocation>> =
        ResourceType.entries.associateWith { type ->
            files.read(type.directoryFile)?.let { readResourceDirectory(it) } ?: emptyMap()
        }

    fun numbers(type: ResourceType): List<Int> = directories.getValue(type).keys.sorted()

    fun has(type: ResourceType, number: Int): Boolean = number in directories.getValue(type)

    fun logic(number: Int): ByteArray = load(ResourceType.LOGIC, number)

    fun picture(number: Int): ByteArray = load(ResourceType.PICTURE, number)

    fun view(number: Int): ByteArray = load(ResourceType.VIEW, number)

    fun sound(number: Int): ByteArray = load(ResourceType.SOUND, number)

    fun load(type: ResourceType, number: Int): ByteArray {
        val name = "${type.label} $number"
        val location = directories.getValue(type)[number] ?: throw ResourceException("La risorsa $name non esiste")
        val volume = files.read("vol.${location.volume}")
            ?: throw ResourceException("Manca il file vol.${location.volume}, che contiene la risorsa $name")

        val start = location.offset
        if (start + HEADER_SIZE > volume.size) {
            throw ResourceException("La risorsa $name è oltre la fine di vol.${location.volume}")
        }
        if (volume[start].toUnsigned() != 0x12 || volume[start + 1].toUnsigned() != 0x34) {
            throw ResourceException("La risorsa $name non inizia con 12 34 in vol.${location.volume}")
        }
        if (volume[start + 2].toUnsigned() != location.volume) {
            throw ResourceException("La risorsa $name dice di stare in un altro volume")
        }
        val length = volume[start + 3].toUnsigned() or (volume[start + 4].toUnsigned() shl 8)
        val end = start + HEADER_SIZE + length
        if (end > volume.size) {
            throw ResourceException("La risorsa $name finisce oltre la fine di vol.${location.volume}")
        }
        return volume.copyOfRange(start + HEADER_SIZE, end)
    }

    private companion object {
        const val HEADER_SIZE = 5
    }
}

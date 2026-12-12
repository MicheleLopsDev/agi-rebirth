package io.github.michelelopsdev.agirebirth.ui

import io.github.michelelopsdev.agirebirth.content.readSettings
import io.github.michelelopsdev.agirebirth.content.writeSettings

// Il centro di un controllo, come frazione della larghezza e dell'altezza dello schermo: vale su ogni telefono.
data class TouchPosition(val x: Float, val y: Float) {
    fun moved(dx: Float, dy: Float) = TouchPosition((x + dx).coerceIn(0f, 1f), (y + dy).coerceIn(0f, 1f))

    companion object {
        fun parse(text: String): TouchPosition? {
            val numbers = text.split(",").map { it.toFloatOrNull() ?: return null }
            if (numbers.size != 2) return null
            return TouchPosition(numbers[0].coerceIn(0f, 1f), numbers[1].coerceIn(0f, 1f))
        }
    }
}

// Come il giocatore vuole i controlli sullo schermo: quanto trasparenti e, se li ha spostati, dove.
// helpSeen dice se l'aiuto si è già aperto da solo, la prima volta.
data class TouchSettings(
    val transparency: Int = 40,
    val positions: Map<TouchControl, TouchPosition> = emptyMap(),
    val helpSeen: Boolean = false,
) {
    fun withTransparency(percent: Int) = copy(transparency = percent.coerceIn(0, MOST_TRANSPARENT))

    fun toMap(): Map<String, String> =
        mapOf(TRANSPARENCY to transparency.toString(), HELP_SEEN to helpSeen.toString()) +
            positions.map { (control, position) -> "touch.${control.id}" to "${position.x},${position.y}" }

    fun save(path: String) = writeSettings(path, toMap())

    companion object {
        // Più trasparenti di così non si troverebbero più.
        const val MOST_TRANSPARENT = 80
        private const val TRANSPARENCY = "touchTransparency"
        private const val HELP_SEEN = "helpSeen"

        fun load(path: String): TouchSettings = fromMap(readSettings(path))

        // Un valore che manca o è sbagliato prende quello di partenza.
        fun fromMap(values: Map<String, String>): TouchSettings {
            val positions = buildMap {
                for (control in TouchControl.entries) {
                    values["touch.${control.id}"]?.let(TouchPosition::parse)?.let { put(control, it) }
                }
            }
            val settings = TouchSettings(positions = positions, helpSeen = values[HELP_SEEN] == "true")
            return values[TRANSPARENCY]?.toIntOrNull()?.let(settings::withTransparency) ?: settings
        }
    }
}

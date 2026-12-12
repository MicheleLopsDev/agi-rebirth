package io.github.michelelopsdev.agirebirth.engine.view

import io.github.michelelopsdev.agirebirth.engine.picture.PicturePlanes

// Quello che Larry ha sotto i piedi: le logiche lo leggono nei flag 0 (acqua) e 3 (zona speciale).
class GroundTouch(val water: Boolean, val trigger: Boolean)

// Dice dove un oggetto può stare: dentro lo schermo, sotto l'orizzonte, non addosso a un altro e non
// sopra un muro disegnato nel piano delle priorità.
class ObjectPlacement(private val screen: GameScreen, private val egoTouches: (GroundTouch) -> Unit = {}) {

    // Se l'oggetto non può stare dov'è, lo sposta nel posto libero più vicino girando a spirale:
    // 1 a sinistra, 1 in basso, 2 a destra, 2 in alto, 3 a sinistra… come l'originale.
    fun findFreePlace(item: AnimatedObject) {
        if (!item.ignoresHorizon && item.y <= screen.horizon) item.y = screen.horizon + 1
        val startX = item.x
        val startY = item.y
        var direction = 0
        var side = 1
        while (!canStay(item)) {
            repeat(side) {
                if (canStay(item)) return
                when (direction) {
                    0 -> item.x--
                    1 -> item.y++
                    2 -> item.x++
                    3 -> item.y--
                }
            }
            if (direction == 1 || direction == 3) side++
            direction = (direction + 1) % 4
            // L'originale cercherebbe per sempre: se non c'è posto, l'oggetto resta dov'era.
            if (side > LONGEST_SIDE) {
                item.x = startX
                item.y = startY
                return
            }
        }
    }

    // Un cel più grande può uscire dallo schermo: l'originale sposta l'oggetto quanto basta.
    fun keepOnScreen(item: AnimatedObject) {
        val oldX = item.x
        val oldY = item.y
        if (item.x + item.width > PicturePlanes.WIDTH) item.x = PicturePlanes.WIDTH - item.width
        if (item.y - item.height + 1 < 0) item.y = item.height - 1
        if (item.y <= screen.horizon && !item.ignoresHorizon) item.y = screen.horizon + 1
        if (item.x != oldX || item.y != oldY) item.justPlaced = true
    }

    fun canStay(item: AnimatedObject): Boolean = isOnScreen(item) && !touchesAnother(item) && isGroundFree(item)

    private fun isOnScreen(item: AnimatedObject): Boolean =
        item.x >= 0 && item.x + item.width <= PicturePlanes.WIDTH &&
            item.y - item.height >= -1 && item.y < PicturePlanes.HEIGHT &&
            (item.ignoresHorizon || item.y > screen.horizon)

    // Due oggetti si toccano se si sovrappongono in larghezza e hanno i piedi sulla stessa riga,
    // oppure se in questo passo uno ha superato l'altro.
    fun touchesAnother(item: AnimatedObject): Boolean {
        if (item.ignoresObjects) return false
        return screen.objects.any { other ->
            other.animated && other.drawn && !other.ignoresObjects && other.number != item.number &&
                item.x + item.width >= other.x && item.x <= other.x + other.width &&
                (item.y == other.y ||
                    (item.y > other.y && item.previousY < other.previousY) ||
                    (item.y < other.y && item.previousY > other.previousY))
        }
    }

    // Guarda la riga dei piedi nel piano delle priorità: 0 è un muro, 1 un muro per chi non ignora
    // i blocchi, 2 una zona speciale, 3 l'acqua. Aggiorna anche la priorità, se non è fissata.
    fun isGroundFree(item: AnimatedObject): Boolean {
        if (!item.fixedPriority) item.priority = PriorityBands.priorityOf(item.y)
        var free = true
        var water = false
        var trigger = false
        if (item.priority != GameScreen.ALWAYS_IN_FRONT) {
            water = true
            for (x in item.x until item.x + item.width) {
                val ground = screen.background.priorityAt(x, item.y)
                if (ground != WATER) water = false
                if (ground == TRIGGER) trigger = true
                if (ground == WALL || (ground == BLOCK && !item.ignoresBlocks)) {
                    free = false
                    break
                }
            }
            if (!water && item.onWater || water && item.onLand) free = false
        }
        if (item.number == GameScreen.EGO) egoTouches(GroundTouch(water, trigger))
        return free
    }

    private companion object {
        const val WALL = 0
        const val BLOCK = 1
        const val TRIGGER = 2
        const val WATER = 3
        const val LONGEST_SIDE = 2 * PicturePlanes.HEIGHT
    }
}

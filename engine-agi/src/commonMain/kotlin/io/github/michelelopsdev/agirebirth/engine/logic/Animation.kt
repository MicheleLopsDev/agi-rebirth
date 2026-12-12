package io.github.michelelopsdev.agirebirth.engine.logic

import io.github.michelelopsdev.agirebirth.engine.view.AnimatedObject
import io.github.michelelopsdev.agirebirth.engine.view.CycleKind
import io.github.michelelopsdev.agirebirth.engine.view.ObjectPlacement

// Cambia le pose degli oggetti: sceglie il loop dalla direzione e fa avanzare i cel.
class Animation(private val state: GameState, private val placement: ObjectPlacement) {

    fun advance(item: AnimatedObject) {
        if (!item.fixedLoop) turnTowardsDirection(item)
        if (!item.cycling || item.cycleCountdown == 0) return
        item.cycleCountdown--
        if (item.cycleCountdown == 0) {
            nextCel(item)
            item.cycleCountdown = item.cycleTime
        }
    }

    // end.of.loop e reverse.loop: l'animazione corre fino in fondo una volta sola, poi accende il flag.
    fun playOnce(item: AnimatedObject, kind: CycleKind, flag: Int) {
        item.cycleKind = kind
        item.keepCelOnce = true
        item.updating = true
        item.cycling = true
        item.cycleEndFlag = flag
        state.setFlag(flag, false)
    }

    // Con 2 o 3 loop ci sono solo destra e sinistra; con 4 anche verso lo schermo e verso il fondo.
    private fun turnTowardsDirection(item: AnimatedObject) {
        val loop = when (item.loops.size) {
            2, 3 -> LEFT_RIGHT_LOOPS[item.direction]
            4 -> FOUR_WAY_LOOPS[item.direction]
            else -> null
        }
        // L'originale si gira solo nel ciclo in cui l'oggetto fa un passo.
        if (loop == null || loop == item.loopNumber || item.stepCountdown != 1) return
        item.changeLoop(loop)
        placement.keepOnScreen(item)
    }

    private fun nextCel(item: AnimatedObject) {
        if (item.keepCelOnce) {
            item.keepCelOnce = false
            return
        }
        val last = item.cels.size - 1
        val cel = item.celNumber
        val next = when (item.cycleKind) {
            CycleKind.FORWARD -> if (cel < last) cel + 1 else 0
            CycleKind.BACKWARD -> if (cel > 0) cel - 1 else last
            CycleKind.TO_LAST -> minOf(cel + 1, last)
            CycleKind.TO_FIRST -> maxOf(cel - 1, 0)
        }
        val finished = item.cycleKind == CycleKind.TO_LAST && next == last || item.cycleKind == CycleKind.TO_FIRST && next == 0
        if (finished) {
            state.setFlag(item.cycleEndFlag, true)
            item.cycling = false
            item.direction = 0
            item.cycleKind = CycleKind.FORWARD
        }
        item.changeCel(next)
        placement.keepOnScreen(item)
    }

    private companion object {
        // Per ogni direzione da 0 a 8 il loop da usare; null vuol dire "resta com'è".
        val LEFT_RIGHT_LOOPS = listOf(null, null, 0, 0, 0, null, 1, 1, 1)
        val FOUR_WAY_LOOPS = listOf(null, 3, 0, 0, 0, 2, 1, 1, 1)
    }
}

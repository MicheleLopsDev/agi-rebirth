package io.github.michelelopsdev.agirebirth.engine.logic

import io.github.michelelopsdev.agirebirth.engine.picture.PicturePlanes
import io.github.michelelopsdev.agirebirth.engine.view.AnimatedObject
import io.github.michelelopsdev.agirebirth.engine.view.GameScreen
import io.github.michelelopsdev.agirebirth.engine.view.MotionKind
import io.github.michelelopsdev.agirebirth.engine.view.ObjectPlacement
import kotlin.math.abs
import kotlin.random.Random

// Il rettangolo di block: chi è fuori non entra e chi è dentro non esce.
class Block(private val left: Int, private val top: Int, private val right: Int, private val bottom: Int) {
    val edges get() = listOf(left, top, right, bottom)

    fun contains(x: Int, y: Int): Boolean = x > left && x < right && y > top && y < bottom
}

// Muove gli oggetti. Prima delle logiche sceglie la direzione di ognuno, dopo fa il passo.
// Le direzioni vanno da 1 (in alto) a 8 in senso orario; 0 vuol dire fermo.
class Motion(
    private val state: GameState,
    private val screen: GameScreen,
    private val placement: ObjectPlacement,
    private val random: Random = Random.Default,
) {
    // Se è falso Larry lo guida il gioco e le frecce non contano.
    var playerControl = true
    var block: Block? = null

    private val ego get() = screen.objects[GameScreen.EGO]
    private fun isEgo(item: AnimatedObject) = item.number == GameScreen.EGO

    // Dove il giocatore vuole che Larry vada, toccando lo schermo; null se lo guida con le frecce.
    private var walk: Walk? = null

    // Larry può camminare: c'è, e lo guida il giocatore.
    val canWalk: Boolean get() = playerControl && ego in screen.activeObjects

    fun resetForRoom() {
        playerControl = true
        block = null
        walk = null
    }

    // Larry porta i piedi in questo punto della stanza, in linea retta. Un punto fuori lo fa uscire dal bordo.
    fun walkTo(x: Int, y: Int) {
        if (!canWalk) return
        ego.motionKind = MotionKind.NORMAL
        walk = Walk(x, y, direction = state.variable(GameState.EGO_DIRECTION))
    }

    fun syncEgoDirection() {
        if (playerControl) ego.direction = state.variable(GameState.EGO_DIRECTION)
        else state.setVariable(GameState.EGO_DIRECTION, ego.direction)
    }

    fun chooseDirections() {
        for (item in screen.activeObjects.filter { it.stepCountdown == 1 }) {
            when (item.motionKind) {
                MotionKind.NORMAL -> if (isEgo(item)) continueWalk()
                MotionKind.MOVE_TO -> aimAtTarget(item)
                MotionKind.FOLLOW_EGO -> followEgo(item)
                MotionKind.WANDER -> wander(item)
            }
            stopAtBlock(item)
        }
    }

    fun moveTo(item: AnimatedObject, x: Int, y: Int, step: Int, flag: Int) {
        item.motionKind = MotionKind.MOVE_TO
        item.targetX = x
        item.targetY = y
        item.stepSizeBeforeMove = item.stepSize
        if (step != 0) item.stepSize = step
        item.motionEndFlag = flag
        state.setFlag(flag, false)
        item.updating = true
        if (isEgo(item)) playerControl = false
        aimAtTarget(item)
    }

    fun startFollowing(item: AnimatedObject, step: Int, flag: Int) {
        item.motionKind = MotionKind.FOLLOW_EGO
        item.followDistance = maxOf(step, item.stepSize)
        item.detourLeft = JUST_STARTED
        item.motionEndFlag = flag
        state.setFlag(flag, false)
        item.updating = true
    }

    fun startWandering(item: AnimatedObject) {
        if (isEgo(item)) playerControl = false
        item.motionKind = MotionKind.WANDER
        item.updating = true
    }

    fun stop(item: AnimatedObject) {
        item.motionKind = MotionKind.NORMAL
        turn(item, 0)
        if (isEgo(item)) playerControl = false
    }

    fun start(item: AnimatedObject) {
        item.motionKind = MotionKind.NORMAL
        if (isEgo(item)) {
            state.setVariable(GameState.EGO_DIRECTION, 0)
            playerControl = true
        }
    }

    fun givePlayerControl() {
        playerControl = true
        ego.motionKind = MotionKind.NORMAL
    }

    // La direzione di Larry sta anche in v6, dove la leggono le logiche.
    private fun turn(item: AnimatedObject, direction: Int) {
        item.direction = direction
        if (isEgo(item)) state.setVariable(GameState.EGO_DIRECTION, direction)
    }

    // La strada finisce se Larry arriva, se trova un ostacolo, oppure se una freccia o il gioco gli hanno
    // cambiato direzione.
    private fun continueWalk() {
        val walk = walk ?: return
        val place = ego.x to ego.y
        if (!playerControl || state.variable(GameState.EGO_DIRECTION) != walk.direction) {
            this.walk = null
        } else if (place == walk.lastPlace) {
            this.walk = null
            turn(ego, 0)
        } else {
            turn(ego, directionTowards(walk.x - (ego.x + ego.width / 2), walk.y - ego.y, ego.stepSize))
            walk.direction = ego.direction
            walk.lastPlace = place
            if (ego.direction == 0) this.walk = null
        }
    }

    private class Walk(val x: Int, val y: Int, var direction: Int) {
        // Dov'era Larry prima dell'ultimo passo: se è ancora lì, qualcosa lo blocca.
        var lastPlace: Pair<Int, Int>? = null
    }

    private fun aimAtTarget(item: AnimatedObject) {
        turn(item, directionTowards(item.targetX - item.x, item.targetY - item.y, item.stepSize))
        if (item.direction == 0) finishMove(item)
    }

    private fun finishMove(item: AnimatedObject) {
        item.stepSize = item.stepSizeBeforeMove
        item.motionKind = MotionKind.NORMAL
        state.setFlag(item.motionEndFlag, true)
        if (isEgo(item)) {
            playerControl = true
            state.setVariable(GameState.EGO_DIRECTION, 0)
        }
    }

    // Se qualcosa blocca la strada, l'oggetto va a caso per un po' e poi riprova.
    private fun followEgo(item: AnimatedObject) {
        val deltaX = (ego.x + ego.width / 2) - (item.x + item.width / 2)
        val deltaY = ego.y - item.y
        val direction = directionTowards(deltaX, deltaY, item.followDistance)
        if (direction == 0) {
            item.direction = 0
            item.motionKind = MotionKind.NORMAL
            state.setFlag(item.motionEndFlag, true)
            return
        }
        if (item.detourLeft == JUST_STARTED) {
            // Prima di partire era fermo, ma non perché qualcosa lo bloccava.
            item.detourLeft = 0
            item.direction = direction
        } else if (item.didNotMove) {
            item.direction = random.nextInt(1, 9)
            val halfDistance = (abs(deltaX) + abs(deltaY)) / 2
            item.detourLeft = if (halfDistance <= item.stepSize) item.stepSize else random.nextInt(item.stepSize, halfDistance + 1)
        } else if (item.detourLeft > 0) {
            item.detourLeft = maxOf(0, item.detourLeft - item.stepSize)
        } else {
            item.direction = direction
        }
    }

    private fun wander(item: AnimatedObject) {
        val timeToTurn = item.wanderLeft == 0 || item.didNotMove
        item.wanderLeft--
        if (!timeToTurn) return
        turn(item, random.nextInt(0, 9))
        if (item.wanderLeft < SHORTEST_WANDER) item.wanderLeft = random.nextInt(SHORTEST_WANDER, LONGEST_WANDER + 1)
    }

    private fun stopAtBlock(item: AnimatedObject) {
        val area = block ?: return
        if (item.ignoresBlocks || item.direction == 0) return
        val nextX = item.x + item.stepSize * STEP_X[item.direction]
        val nextY = item.y + item.stepSize * STEP_Y[item.direction]
        if (area.contains(item.x, item.y) != area.contains(nextX, nextY)) turn(item, 0)
    }

    fun moveAll() {
        state.setVariable(GameState.EGO_EDGE, 0)
        state.setVariable(GameState.OBJECT_EDGE_NUMBER, 0)
        state.setVariable(GameState.OBJECT_EDGE, 0)
        val stepped = mutableListOf<AnimatedObject>()
        for (item in screen.activeObjects) {
            if (item.stepCountdown > 1) {
                item.stepCountdown--
            } else {
                item.stepCountdown = item.stepTime
                step(item)
                stepped.add(item)
            }
        }
        // La posizione di prima cambia solo quando tutti si sono mossi: serve a capire chi si è incrociato.
        for (item in stepped) {
            item.didNotMove = item.x == item.previousX && item.y == item.previousY
            item.previousX = item.x
            item.previousY = item.y
        }
    }

    private fun step(item: AnimatedObject) {
        val oldX = item.x
        val oldY = item.y
        // Chi è appena stato spostato da una logica salta un passo.
        if (!item.justPlaced) {
            item.x += item.stepSize * STEP_X[item.direction]
            item.y += item.stepSize * STEP_Y[item.direction]
        }
        item.justPlaced = false
        val edge = stopAtEdge(item)
        if (placement.touchesAnother(item) || !placement.isGroundFree(item)) {
            item.x = oldX
            item.y = oldY
            placement.findFreePlace(item)
            return
        }
        if (edge == 0) return
        if (isEgo(item)) {
            state.setVariable(GameState.EGO_EDGE, edge)
        } else {
            state.setVariable(GameState.OBJECT_EDGE_NUMBER, item.number)
            state.setVariable(GameState.OBJECT_EDGE, edge)
        }
        if (item.motionKind == MotionKind.MOVE_TO) finishMove(item)
    }

    // Riporta l'oggetto dentro lo schermo e dice quale bordo ha toccato; 0 se nessuno.
    private fun stopAtEdge(item: AnimatedObject): Int {
        var edge = 0
        if (item.x < 0) {
            item.x = 0
            edge = ScreenEdge.LEFT
        } else if (item.x + item.width > PicturePlanes.WIDTH) {
            item.x = PicturePlanes.WIDTH - item.width
            edge = ScreenEdge.RIGHT
        }
        if (item.y - item.height < -1) {
            item.y = item.height - 1
            edge = ScreenEdge.TOP
        } else if (item.y >= PicturePlanes.HEIGHT) {
            item.y = PicturePlanes.HEIGHT - 1
            edge = ScreenEdge.BOTTOM
        } else if (!item.ignoresHorizon && item.y <= screen.horizon) {
            item.y = screen.horizon + 1
            edge = ScreenEdge.TOP
        }
        return edge
    }

    private companion object {
        val STEP_X = listOf(0, 0, 1, 1, 1, 0, -1, -1, -1)
        val STEP_Y = listOf(0, -1, -1, 0, 1, 1, 1, 0, -1)
        const val JUST_STARTED = -1
        const val SHORTEST_WANDER = 6
        const val LONGEST_WANDER = 50
    }
}

// I numeri dei bordi in v2 e v5. L'orizzonte vale come il bordo in alto.
object ScreenEdge {
    const val TOP = 1
    const val RIGHT = 2
    const val BOTTOM = 3
    const val LEFT = 4
}

// Più vicino di un passo conta come arrivato: 0 se lo è in orizzontale e in verticale.
internal fun directionTowards(deltaX: Int, deltaY: Int, step: Int): Int {
    fun sign(delta: Int) = if (delta <= -step) -1 else if (delta >= step) 1 else 0
    return DIRECTIONS[sign(deltaY) + 1][sign(deltaX) + 1]
}

private val DIRECTIONS = listOf(
    listOf(8, 1, 2),
    listOf(7, 0, 3),
    listOf(6, 5, 4),
)

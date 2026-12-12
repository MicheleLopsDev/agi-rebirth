package io.github.michelelopsdev.agirebirth.engine.logic

import io.github.michelelopsdev.agirebirth.engine.view.AnimatedObject
import io.github.michelelopsdev.agirebirth.engine.view.CycleKind
import io.github.michelelopsdev.agirebirth.engine.view.GameScreen
import io.github.michelelopsdev.agirebirth.engine.view.MotionKind
import io.github.michelelopsdev.agirebirth.engine.view.ObjectPlacement
import io.github.michelelopsdev.agirebirth.engine.view.PictureHistory
import io.github.michelelopsdev.agirebirth.engine.view.ViewResource
import kotlin.math.abs

// I comandi e i test sulla stanza e sugli oggetti animati. Il movimento lo fa Motion, le pose Animation.
class ObjectCommands(
    private val state: GameState,
    private val screen: GameScreen,
    private val placement: ObjectPlacement,
    private val motion: Motion,
    private val animation: Animation,
    private val loadPicture: (Int) -> ByteArray,
    private val loadView: (Int) -> ViewResource,
    private val onPictureShown: () -> Unit = {},
) {
    val history = PictureHistory()

    // Come Commands: dice se conosce il comando.
    fun execute(name: String, arguments: IntArray): Boolean {
        fun a(index: Int) = arguments[index]
        fun v(index: Int) = state.variable(arguments[index])
        fun setV(index: Int, value: Int) = state.setVariable(arguments[index], value)
        fun item(index: Int = 0) = screen.objects[arguments[index]]
        when (name) {
            "draw.pic" -> drawPicture(v(0))
            "overlay.pic" -> overlayPicture(v(0))
            "show.pic" -> {
                onPictureShown()
                screen.showPicture()
            }
            "add.to.pic" -> addToPicture(arguments.toList())
            "add.to.pic.v" -> addToPicture(List(arguments.size) { v(it) })

            "animate.obj" -> item().startAnimating()
            "unanimate.all" -> screen.objects.forEach {
                it.animated = false
                it.drawn = false
            }
            "draw" -> draw(item())
            "erase" -> item().drawn = false
            "stop.update" -> item().updating = false
            "start.update" -> item().updating = true
            "force.update" -> screen.refresh()

            "position" -> item().placeAt(a(1), a(2))
            "position.v" -> item().placeAt(v(1), v(2))
            "get.posn" -> {
                setV(1, item().x)
                setV(2, item().y)
            }
            "reposition" -> moveTo(item(), maxOf(0, item().x + signed(v(1))), maxOf(0, item().y + signed(v(2))))
            "reposition.to" -> moveTo(item(), a(1), a(2))
            "reposition.to.v" -> moveTo(item(), v(1), v(2))
            "distance" -> setV(2, distance(item(0), item(1)))

            "set.view" -> change(item()) { it.changeView(loadView(a(1))) }
            "set.view.v" -> change(item()) { it.changeView(loadView(v(1))) }
            "set.loop" -> change(item()) { it.changeLoop(a(1)) }
            "set.loop.v" -> change(item()) { it.changeLoop(v(1)) }
            "set.cel" -> setCel(item(), a(1))
            "set.cel.v" -> setCel(item(), v(1))
            "fix.loop" -> item().fixedLoop = true
            "release.loop" -> item().fixedLoop = false
            "last.cel" -> setV(1, item().cels.size - 1)
            "current.cel" -> setV(1, item().celNumber)
            "current.loop" -> setV(1, item().loopNumber)
            "current.view" -> setV(1, item().view?.number ?: 0)
            "number.of.loops" -> setV(1, item().loops.size)

            "set.priority" -> fixPriority(item(), a(1))
            "set.priority.v" -> fixPriority(item(), v(1))
            "release.priority" -> item().fixedPriority = false
            "get.priority" -> setV(1, item().priority)

            "stop.cycling" -> item().cycling = false
            "start.cycling" -> item().cycling = true
            "normal.cycle" -> {
                item().cycleKind = CycleKind.FORWARD
                item().cycling = true
            }
            "reverse.cycle" -> {
                item().cycleKind = CycleKind.BACKWARD
                item().cycling = true
            }
            "end.of.loop" -> animation.playOnce(item(), CycleKind.TO_LAST, flag = a(1))
            "reverse.loop" -> animation.playOnce(item(), CycleKind.TO_FIRST, flag = a(1))
            "cycle.time" -> {
                item().cycleTime = v(1)
                item().cycleCountdown = v(1)
            }

            "step.size" -> item().stepSize = v(1)
            "step.time" -> {
                item().stepTime = v(1)
                item().stepCountdown = v(1)
            }
            "stop.motion" -> motion.stop(item())
            "start.motion" -> motion.start(item())
            "normal.motion" -> item().motionKind = MotionKind.NORMAL
            "move.obj" -> motion.moveTo(item(), a(1), a(2), step = a(3), flag = a(4))
            "move.obj.v" -> motion.moveTo(item(), v(1), v(2), step = v(3), flag = a(4))
            "follow.ego" -> motion.startFollowing(item(), step = a(1), flag = a(2))
            "wander" -> motion.startWandering(item())
            "set.dir" -> item().direction = v(1)
            "get.dir" -> setV(1, item().direction)
            "program.control" -> motion.playerControl = false
            "player.control" -> motion.givePlayerControl()
            "block" -> motion.block = Block(a(0), a(1), a(2), a(3))
            "unblock" -> motion.block = null

            "set.horizon" -> screen.horizon = a(0)
            "ignore.horizon" -> item().ignoresHorizon = true
            "observe.horizon" -> item().ignoresHorizon = false
            "ignore.objs" -> item().ignoresObjects = true
            "observe.objs" -> item().ignoresObjects = false
            "ignore.blocks" -> item().ignoresBlocks = true
            "observe.blocks" -> item().ignoresBlocks = false
            "object.on.water" -> item().onWater = true
            "object.on.land" -> item().onLand = true
            "object.on.anything" -> {
                item().onWater = false
                item().onLand = false
            }

            else -> return false
        }
        return true
    }

    // I test guardano punti diversi dei piedi: il bordo sinistro, tutto il cel, il centro, il bordo destro.
    fun test(name: String, arguments: IntArray): Boolean {
        val item = screen.objects.getOrNull(arguments.getOrElse(0) { -1 }) ?: return false
        val (left, right) = when (name) {
            "posn" -> item.x to item.x
            "obj.in.box" -> item.x to item.x + item.width - 1
            "center.posn" -> (item.x + item.width / 2).let { it to it }
            "right.posn" -> (item.x + item.width - 1).let { it to it }
            else -> return false
        }
        return left >= arguments[1] && item.y >= arguments[2] && right <= arguments[3] && item.y <= arguments[4]
    }

    private fun draw(item: AnimatedObject) {
        if (item.drawn) return
        item.updating = true
        placement.findFreePlace(item)
        item.previousX = item.x
        item.previousY = item.y
        item.drawn = true
        item.keepCelOnce = false
    }

    private fun moveTo(item: AnimatedObject, x: Int, y: Int) {
        item.x = x
        item.y = y
        item.justPlaced = true
        placement.findFreePlace(item)
    }

    private fun fixPriority(item: AnimatedObject, priority: Int) {
        item.fixedPriority = true
        item.priority = priority
    }

    private fun setCel(item: AnimatedObject, number: Int) {
        change(item) { it.changeCel(number) }
        item.keepCelOnce = false
    }

    private fun change(item: AnimatedObject, action: (AnimatedObject) -> Unit) {
        action(item)
        placement.keepOnScreen(item)
    }

    // Gli argomenti sono VIEW, loop, cel, x, y, priorità e margine.
    // Nella storia va il posto in cui è finito davvero.
    private fun addToPicture(values: List<Int>) {
        val (view, loop, cel, x, y) = values
        val (priority, margin) = values.drop(5)
        val added = screen.addToPicture(loadView(view), loop, cel, x, y, priority, margin)
        history.added(listOf(view, loop, cel, added.x, added.y, priority, margin))
    }

    private fun drawPicture(number: Int) {
        screen.drawPicture(loadPicture(number))
        history.drawn(number)
    }

    private fun overlayPicture(number: Int) {
        screen.overlayPicture(loadPicture(number))
        history.overlaid(number)
    }

    // Per riprendere una partita: rifà la stanza un passo alla volta.
    fun drawAgain(steps: List<List<Int>>) {
        for (step in steps) {
            when (step.first()) {
                PictureHistory.DRAW -> drawPicture(step[1])
                PictureHistory.OVERLAY -> overlayPicture(step[1])
                PictureHistory.ADD -> addToPicture(step.drop(1))
            }
        }
    }

    // La distanza tra i piedi, in orizzontale più in verticale; 255 se uno dei due non si vede.
    private fun distance(first: AnimatedObject, second: AnimatedObject): Int {
        if (!first.drawn || !second.drawn) return 255
        val horizontal = abs((first.x + first.width / 2) - (second.x + second.width / 2))
        return minOf(254, horizontal + abs(first.y - second.y))
    }

    private fun signed(value: Int): Int = if (value > 127) value - 256 else value
}

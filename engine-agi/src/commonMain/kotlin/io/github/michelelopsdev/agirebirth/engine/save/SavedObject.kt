package io.github.michelelopsdev.agirebirth.engine.save

import io.github.michelelopsdev.agirebirth.engine.view.AnimatedObject
import io.github.michelelopsdev.agirebirth.engine.view.CycleKind
import io.github.michelelopsdev.agirebirth.engine.view.MotionKind
import io.github.michelelopsdev.agirebirth.engine.view.ViewResource
import kotlin.reflect.KMutableProperty1

// Le proprietà da salvare, ognuna con il nome che ha nel file. Una sola lista per salvare e riprendere:
// così non si può dimenticarne una da una parte sola.
private val NUMBERS: Map<String, KMutableProperty1<AnimatedObject, Int>> = listOf(
    AnimatedObject::x, AnimatedObject::y, AnimatedObject::previousX, AnimatedObject::previousY,
    AnimatedObject::priority,
    AnimatedObject::direction, AnimatedObject::stepSize, AnimatedObject::stepTime, AnimatedObject::stepCountdown,
    AnimatedObject::motionEndFlag, AnimatedObject::targetX, AnimatedObject::targetY, AnimatedObject::stepSizeBeforeMove,
    AnimatedObject::followDistance, AnimatedObject::detourLeft, AnimatedObject::wanderLeft,
    AnimatedObject::cycleTime, AnimatedObject::cycleCountdown, AnimatedObject::cycleEndFlag,
).associateBy { it.name }

// Nel file valgono 1 o 0.
private val SWITCHES: Map<String, KMutableProperty1<AnimatedObject, Boolean>> = listOf(
    AnimatedObject::animated, AnimatedObject::drawn, AnimatedObject::updating, AnimatedObject::cycling,
    AnimatedObject::fixedPriority, AnimatedObject::fixedLoop,
    AnimatedObject::ignoresHorizon, AnimatedObject::ignoresObjects, AnimatedObject::ignoresBlocks,
    AnimatedObject::onWater, AnimatedObject::onLand,
    AnimatedObject::didNotMove, AnimatedObject::justPlaced, AnimatedObject::keepCelOnce,
).associateBy { it.name }

private val UNUSED_OBJECT = AnimatedObject(0).toSaved()

// Quasi tutti i 256 oggetti non sono mai stati usati: si salvano solo gli altri.
fun List<AnimatedObject>.toSaved(): Map<Int, Map<String, Int>> =
    associate { it.number to it.toSaved() }.filterValues { it != UNUSED_OBJECT }

private fun AnimatedObject.toSaved(): Map<String, Int> =
    NUMBERS.mapValues { it.value.get(this) } +
        SWITCHES.mapValues { if (it.value.get(this)) 1 else 0 } +
        mapOf("motionKind" to motionKind.ordinal, "cycleKind" to cycleKind.ordinal) +
        (view?.let { mapOf("view" to it.number, "loop" to loopNumber, "cel" to celNumber) } ?: emptyMap())

// Rimette un oggetto appena creato com'era. Quello che nel file manca resta come all'avvio.
fun AnimatedObject.restore(saved: Map<String, Int>, loadView: (Int) -> ViewResource) {
    saved["view"]?.let { changeView(loadView(it)) }
    saved["loop"]?.let { changeLoop(it) }
    saved["cel"]?.let { changeCel(it) }
    for ((name, property) in NUMBERS) saved[name]?.let { property.set(this, it) }
    for ((name, property) in SWITCHES) saved[name]?.let { property.set(this, it != 0) }
    saved["motionKind"]?.let { motionKind = MotionKind.entries[it] }
    saved["cycleKind"]?.let { cycleKind = CycleKind.entries[it] }
}

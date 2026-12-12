package io.github.michelelopsdev.agirebirth.engine.save

import io.github.michelelopsdev.agirebirth.engine.view.AnimatedObject
import io.github.michelelopsdev.agirebirth.engine.view.Cel
import io.github.michelelopsdev.agirebirth.engine.view.CycleKind
import io.github.michelelopsdev.agirebirth.engine.view.MotionKind
import io.github.michelelopsdev.agirebirth.engine.view.ViewLoop
import io.github.michelelopsdev.agirebirth.engine.view.ViewResource
import kotlin.test.Test
import kotlin.test.assertEquals

class SavedObjectTest {
    private val cel = Cel(width = 2, height = 1, transparent = 0, mirrored = false, byteArrayOf(4, 4))
    private val walkingView = ViewResource(7, List(3) { ViewLoop(List(4) { cel }) }, null)

    @Test
    fun `un oggetto torna com'era e quelli mai usati non si salvano`() {
        val objects = List(5) { AnimatedObject(it) }
        val walking = objects[3].apply {
            changeView(walkingView)
            changeLoop(2)
            changeCel(1)
            placeAt(40, 120)
            animated = true
            drawn = true
            fixedPriority = true
            priority = 9
            motionKind = MotionKind.MOVE_TO
            targetX = 90
            cycleKind = CycleKind.TO_LAST
        }
        val saved = objects.toSaved()
        assertEquals(setOf(3), saved.keys)

        val restored = List(5) { AnimatedObject(it) }
        restored[3].restore(saved.getValue(3), loadView = { walkingView })
        assertEquals(saved, restored.toSaved())
        assertEquals(walking.loopNumber, restored[3].loopNumber)
        assertEquals(MotionKind.MOVE_TO, restored[3].motionKind)
        assertEquals(CycleKind.TO_LAST, restored[3].cycleKind)
    }
}

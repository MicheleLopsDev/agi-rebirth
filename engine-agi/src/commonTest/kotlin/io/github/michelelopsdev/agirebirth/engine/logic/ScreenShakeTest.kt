package io.github.michelelopsdev.agirebirth.engine.logic

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlinx.coroutines.runBlocking

class ScreenShakeTest {
    @Test
    fun `lo schermo va e torna 4 volte per ogni scossa`() {
        val seen = mutableListOf<Boolean>()
        lateinit var shake: ScreenShake
        val host = object : GameHost {
            override suspend fun pause(milliseconds: Int) {
                seen.add(shake.moved)
            }
        }
        shake = ScreenShake(host)
        runBlocking { shake.execute("shake.screen", intArrayOf(1), LogicCode(0, ByteArray(0), emptyMap())) }
        assertEquals(List(4) { listOf(true, false) }.flatten(), seen)
        assertFalse(shake.moved)
    }
}

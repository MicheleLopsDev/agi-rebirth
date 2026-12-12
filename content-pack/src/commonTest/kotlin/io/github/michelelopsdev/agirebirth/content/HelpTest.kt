package io.github.michelelopsdev.agirebirth.content

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class HelpTest {
    @Test
    fun `l'aiuto è nella lingua in cui si gioca, altrimenti in inglese`() {
        assertTrue(loadHelp("lsl1", "it").any { it.title == "Cose utili" })
        assertEquals(loadHelp("lsl1", null), loadHelp("lsl1", "fr"))
        assertEquals(loadHelp("lsl1", "it").map { it.device }, loadHelp("lsl1", null).map { it.device })
    }

    @Test
    fun `un gioco che non c'è non ha né aiuto né tasti`() {
        assertEquals(emptyList(), loadHelp("kq1", "it"))
        assertEquals(emptyList(), loadRoomKeys("kq1"))
    }
}

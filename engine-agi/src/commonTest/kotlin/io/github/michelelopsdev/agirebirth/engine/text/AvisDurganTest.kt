package io.github.michelelopsdev.agirebirth.engine.text

import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals

class AvisDurganTest {
    @Test
    fun `decifrato due volte torna uguale`() {
        val original = "Hello, Larry!".encodeToByteArray()
        assertContentEquals(original, decryptAvisDurgan(decryptAvisDurgan(original)))
    }

    @Test
    fun `uno zero cifrato diventa la lettera della chiave`() {
        assertEquals("Avis Durgan", decryptAvisDurgan(ByteArray(11)).decodeToString())
    }
}

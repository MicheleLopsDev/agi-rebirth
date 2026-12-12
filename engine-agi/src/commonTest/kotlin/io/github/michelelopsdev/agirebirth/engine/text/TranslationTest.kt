package io.github.michelelopsdev.agirebirth.engine.text

import kotlin.test.Test
import kotlin.test.assertEquals

class TranslationTest {
    private val translation = Translation(
        texts = mapOf("15.3" to "Ciao", "object.9" to "Rosa", "view.109" to "Una rosa."),
        interpreterTexts = mapOf("nothing" to "niente"),
    )

    @Test
    fun `ogni testo si cerca con il suo indirizzo`() {
        assertEquals("Ciao", translation.message(15, 3, "Hello"))
        assertEquals("Rosa", translation.objectName(9, "Rose"))
        assertEquals("Una rosa.", translation.viewDescription(109, "A rose."))
        assertEquals("niente", translation.interpreterText("nothing"))
    }

    @Test
    fun `quello che manca resta in inglese`() {
        assertEquals("Hello", translation.message(15, 4, "Hello"))
        assertEquals("Hammer", translation.objectName(18, "Hammer"))
        assertEquals("on", translation.interpreterText("on"))
        assertEquals("Hello", Translation().message(15, 3, "Hello"))
    }
}

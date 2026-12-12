package io.github.michelelopsdev.agirebirth.engine.text

import kotlin.test.Test
import kotlin.test.assertEquals

class MessageTextTest {
    private val messages = mapOf(1 to "Ciao %s0", 2 to "%m1!", 3 to "%m3")
    private val values = object : MessageValues {
        override fun variable(number: Int) = number
        override fun string(number: Int) = "Larry"
        override fun message(number: Int) = messages[number]
        override fun globalMessage(number: Int) = "globale $number"
        override fun playerWord(number: Int) = if (number == 1) "door" else null
        override fun objectName(number: Int) = "oggetto $number"
    }

    private fun complete(text: String) = completeMessage(text, values)

    @Test
    fun `le variabili si scrivono con o senza zeri davanti`() {
        assertEquals("Sono le 9:05.", complete("Sono le %v9:%v5|2."))
        assertEquals("$120.00", complete("$%v120.00"))
    }

    @Test
    fun `un messaggio può contenerne un altro`() {
        assertEquals("Ciao Larry!", complete("%m2"))
    }

    @Test
    fun `un messaggio che richiama sé stesso non blocca il gioco`() {
        assertEquals("", complete("%m3"))
    }

    @Test
    fun `gli altri codici`() {
        assertEquals("globale 4, door, oggetto 1", complete("%g4, %w1, %01"))
        assertEquals("a  b", complete("a %w7 b"))
        assertEquals("100%", complete("100\\%"))
        assertEquals("fine", complete("fine%"))
    }
}

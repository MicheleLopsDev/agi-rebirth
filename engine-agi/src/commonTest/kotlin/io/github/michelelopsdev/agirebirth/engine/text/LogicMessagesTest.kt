package io.github.michelelopsdev.agirebirth.engine.text

import kotlin.test.Test
import kotlin.test.assertEquals

class LogicMessagesTest {
    // Una logica finta: 2 byte di bytecode, poi tre messaggi di cui il secondo vuoto.
    private fun testLogic(): ByteArray {
        val bytecode = byteArrayOf(0x12, 0x00)
        val texts = "Hi\u0000Bye\u0000".encodeToByteArray()
        val count = 3
        // I puntatori contano dal byte dopo il numero dei messaggi: lì ci sono 2 byte di fine e 2 per puntatore.
        val first = 2 + 2 * count
        val third = first + 3
        val textEnd = first + texts.size
        val section = byteArrayOf(
            count.toByte(),
            textEnd.toByte(), 0,
            first.toByte(), 0,
            0, 0,
            third.toByte(), 0,
        )
        return byteArrayOf(bytecode.size.toByte(), 0) + bytecode + section + decryptAvisDurgan(texts)
    }

    @Test
    fun `legge i messaggi e salta il puntatore vuoto`() {
        assertEquals(
            listOf(LogicMessage(1, "Hi"), LogicMessage(3, "Bye")),
            readLogicMessages(testLogic()),
        )
    }

    @Test
    fun `una logica senza messaggi dà un elenco vuoto`() {
        val logic = byteArrayOf(2, 0, 0x12, 0x00, 0, 2, 0)
        assertEquals(emptyList(), readLogicMessages(logic))
    }

    @Test
    fun `una logica tagliata non fa crash`() {
        assertEquals(emptyList(), readLogicMessages(byteArrayOf(0x50, 0x00, 1)))
    }
}

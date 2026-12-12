package io.github.michelelopsdev.agirebirth.engine.logic

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class LogicDisassemblerTest {
    // Il codice senza i 2 byte della lunghezza, con i messaggi già letti.
    private fun disassemble(vararg code: Int, messages: Map<Int, String> = emptyMap()) =
        disassembleLogic(LogicCode(1, ByteArray(code.size) { code[it].toByte() }, messages))

    @Test
    fun `readLogicCode separa il codice dai messaggi`() {
        // Codice di 2 byte (increment v5, return), poi una sezione dei messaggi vuota.
        val logic = readLogicCode(7, byteArrayOf(2, 0, 0x01, 5, 0, 0, 0))
        assertEquals(listOf<Byte>(0x01, 5), logic.code.toList())
        assertEquals(emptyMap(), logic.messages)
    }

    @Test
    fun `i comandi con i loro argomenti`() {
        assertEquals(
            listOf("assignn(v10, 3);", "set(f5);", "print(\"Ciao\\nmondo\");", "return();"),
            disassemble(0x03, 10, 3, 0x0C, 5, 0x65, 1, 0x00, messages = mapOf(1 to "Ciao\nmondo")),
        )
    }

    @Test
    fun `if con non, e, oppure`() {
        // if (isset(f1) && !equaln(v2, 3) && (has(i4) || said(12))) { increment(v1) }
        val code = intArrayOf(
            0xFF, 0x07, 1, 0xFD, 0x01, 2, 3, 0xFC, 0x09, 4, 0x0E, 1, 12, 0, 0xFC, 0xFF, 2, 0,
            0x01, 1,
        )
        assertEquals(
            listOf("if (isset(f1) && !equaln(v2, 3) && (has(i4) || said(12))) {", "  increment(v1);", "}"),
            disassemble(*code),
        )
    }

    @Test
    fun `un salto alla fine del blocco è un else`() {
        // if (isset(f1)) { increment(v1) } else { decrement(v1) }
        val code = intArrayOf(0xFF, 0x07, 1, 0xFF, 5, 0, 0x01, 1, 0xFE, 2, 0, 0x02, 1)
        assertEquals(
            listOf("if (isset(f1)) {", "  increment(v1);", "} else {", "  decrement(v1);", "}"),
            disassemble(*code),
        )
    }

    @Test
    fun `un salto all'indietro è un goto con la sua etichetta`() {
        val code = intArrayOf(0x01, 1, 0xFE, 0xFB, 0xFF)
        assertEquals(listOf("Etichetta0:", "increment(v1);", "goto(Etichetta0);"), disassemble(*code))
    }

    @Test
    fun `un byte sconosciuto ferma tutto e dice dove`() {
        val error = assertFailsWith<LogicException> { disassemble(0x01, 1, 0xC0) }
        assertEquals("Nella logica 1, posizione 2: comando sconosciuto 0xC0", error.message)
    }
}

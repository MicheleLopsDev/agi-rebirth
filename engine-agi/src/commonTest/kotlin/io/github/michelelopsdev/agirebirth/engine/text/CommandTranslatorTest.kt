package io.github.michelelopsdev.agirebirth.engine.text

import kotlin.test.Test
import kotlin.test.assertEquals

class CommandTranslatorTest {
    private val translator = CommandTranslator(
        ignored = setOf("il", "la", "l", "i", "di", "a"),
        forms = mapOf("aprire" to "apri", "dalla" to "da", "all" to "a"),
        atEnd = mapOf("su" to "up", "i" to "inventory"),
        words = mapOf(
            "apri" to "open", "guarda" to "look", "porta" to "door", "prendi" to "take", "sali" to "climb", "su" to "on",
            "anello" to "ring", "anello di diamanti" to "diamond ring", "citta" to "city", "esci da" to "exit", "da" to "from",
            "i'm" to "i'm", "vaffanculo" to "fuck you",
        ),
    )

    private fun english(sentence: String) = translator.toEnglish(sentence).english

    @Test
    fun `articoli tolti, maiuscole, accenti e forme del verbo`() {
        assertEquals("look door", english("Guarda la porta!"))
        assertEquals("open door", english("aprire la porta"))
        assertEquals("look city", english("guarda la città"))
    }

    @Test
    fun `vince la chiave più lunga`() {
        assertEquals("take ring", english("prendi l'anello"))
        assertEquals("take diamond ring", english("prendi l'anello di diamanti"))
        assertEquals("exit door", english("esci dalla porta"))
        assertEquals("take ring from door", english("prendi l'anello dalla porta"))
    }

    @Test
    fun `in fondo al comando una parola può cambiare senso`() {
        assertEquals("climb up", english("sali su"))
        assertEquals("climb on door", english("sali su la porta"))
        assertEquals("inventory", english("i"))
        assertEquals("look ring", english("guarda i anello"))
    }

    @Test
    fun `l'inglese e le parole sconosciute passano come sono`() {
        assertEquals("look at the door", english("look at the door"))
        assertEquals("don't look", english("don't look"))
        assertEquals("i'm", english("I'm"))
        assertEquals("look perché", english("guarda perché"))
        assertEquals("open the door", CommandTranslator().toEnglish("open the door").english)
    }

    @Test
    fun `ricorda le parole scritte dal giocatore`() {
        val command = translator.toEnglish("vaffanculo porta")
        assertEquals("fuck you door", command.english)
        assertEquals("vaffanculo", command.written["fuck you"])
    }
}

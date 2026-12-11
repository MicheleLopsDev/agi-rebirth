package io.github.michelelopsdev.agirebirth.engine.text

import kotlin.test.Test
import kotlin.test.assertEquals

class GameStringsTest {
    @Test
    fun `il contesto di un messaggio semplice dice solo la logica`() {
        assertEquals("logica 23", messageContext(23, "Gaudy, aren't they?"))
    }

    @Test
    fun `il contesto spiega i codici una volta sola`() {
        assertEquals(
            "logica 0; %m10 = messaggio 10 di questa logica, %w1 = parola 1 scritta dal giocatore",
            messageContext(0, "%m10%w1? %w1!"),
        )
    }

    @Test
    fun `il contesto conta gli a capo fissi`() {
        assertEquals(
            "logica 2; a capo fissi: 3 righe, la più lunga 13 caratteri",
            messageContext(2, "Question?\n\n  a. answer 1"),
        )
    }

    @Test
    fun `il contesto di un oggetto dice dove si trova all'inizio`() {
        assertEquals("oggetto dell'inventario, in tasca a Larry all'inizio", objectContext(CARRIED_BY_PLAYER))
        assertEquals("oggetto dell'inventario, all'inizio nella stanza 32", objectContext(32))
        assertEquals("oggetto dell'inventario, compare durante il gioco", objectContext(0))
    }
}

package io.github.michelelopsdev.agirebirth.extractor

import io.github.michelelopsdev.agirebirth.content.GameVerifier
import io.github.michelelopsdev.agirebirth.content.VerificationResult
import io.github.michelelopsdev.agirebirth.content.loadSupportedGames
import io.github.michelelopsdev.agirebirth.content.readGameFolder
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

// I file del gioco non sono nel repository: la cartella si indica in local.properties con "agi.game.dir".
// Senza quella riga il test non controlla nulla e lo dice nel log.
class LarryCopyTest {
    @Test
    fun `la copia del maintainer è riconosciuta`() {
        val path = System.getProperty("agi.game.dir")
        if (path == null) {
            println("LarryCopyTest saltato: manca agi.game.dir in local.properties")
            return
        }
        val result = GameVerifier(loadSupportedGames()).verify(readGameFolder(File(path)))
        assertIs<VerificationResult.Recognized>(result)
        assertEquals("lsl1", result.game.id)
    }
}

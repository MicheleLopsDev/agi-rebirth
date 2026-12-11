package io.github.michelelopsdev.agirebirth.content

import io.github.michelelopsdev.agirebirth.engine.GameFiles

import kotlin.test.Test
import kotlin.test.assertEquals

class GameVerifierTest {
    private val verifier = GameVerifier(listOf(testGame))

    @Test
    fun `i file giusti sono riconosciuti`() {
        assertEquals(VerificationResult.Recognized(testGame), verifier.verify(testGameFiles()))
    }

    @Test
    fun `i nomi in maiuscolo vanno bene`() {
        val files = testGameFiles()
        val content = files.read("vol.0")!!
        files.remove("vol.0")
        files.write("VOL.0", content)
        assertEquals(VerificationResult.Recognized(testGame), verifier.verify(files))
    }

    @Test
    fun `dice quali file mancano`() {
        val files = testGameFiles()
        files.remove("vol.0")
        files.remove("words.tok")
        assertEquals(VerificationResult.MissingFiles(testGame, listOf("vol.0", "words.tok")), verifier.verify(files))
    }

    @Test
    fun `dice quali file sono diversi`() {
        val files = testGameFiles()
        files.write("vol.0", byteArrayOf(4, 6))
        assertEquals(VerificationResult.DifferentFiles(testGame, listOf("vol.0")), verifier.verify(files))
    }

    @Test
    fun `un file più lungo è diverso`() {
        val files = testGameFiles()
        files.write("words.tok", byteArrayOf(6, 0))
        assertEquals(VerificationResult.DifferentFiles(testGame, listOf("words.tok")), verifier.verify(files))
    }

    @Test
    fun `senza logdir non è un gioco AGI`() {
        val files = testGameFiles()
        files.remove("logdir")
        assertEquals(VerificationResult.NotAnAgiGame, verifier.verify(files))
    }

    @Test
    fun `un altro gioco AGI non è supportato`() {
        val files = GameFiles()
        files.write("logdir", byteArrayOf(9, 9, 9))
        files.write("vol.0", byteArrayOf(9))
        assertEquals(VerificationResult.UnsupportedGame, verifier.verify(files))
    }

    @Test
    fun `i file in più si ignorano`() {
        val files = testGameFiles()
        files.write("agi", byteArrayOf(0))
        files.write("lllllsg.1", byteArrayOf(0))
        files.write("sierra.com", byteArrayOf(0))
        assertEquals(VerificationResult.Recognized(testGame), verifier.verify(files))
    }
}

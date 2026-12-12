package io.github.michelelopsdev.agirebirth.extractor

import io.github.michelelopsdev.agirebirth.content.readGameFolder
import io.github.michelelopsdev.agirebirth.engine.logic.disassembleLogic
import io.github.michelelopsdev.agirebirth.engine.logic.readLogicCode
import io.github.michelelopsdev.agirebirth.engine.resources.AgiResources
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals

// Le domande italiane stanno in docs/21-quiz-italiano.md, con una freccia sulla risposta giusta.
class LarryQuizTest {
    private class Question(val logic: Int, val number: Int, val text: String, val answers: String)

    private val arrow = "   <--"
    private val questions = File("../docs/21-quiz-italiano.md").readText().replace("\r\n", "\n")
        .substringAfterLast("## Le domande").substringAfter("```\n").substringBefore("\n```")
        .split("\n\n").map { block ->
            val (logic, number) = block.substringAfter('[').substringBefore(']').split('.').map { it.toInt() }
            val options = block.lines().drop(1)
            Question(
                logic,
                number,
                text = block.lines().first().substringAfter("] ") + "\n\n" + options.joinToString("\n") { it.removeSuffix(arrow) },
                answers = options.filter { it.endsWith(arrow) }.joinToString("") { it.trim().take(1) },
            )
        }

    @Test
    fun `le risposte giuste sono quelle del gioco`() {
        val path = System.getProperty("agi.game.dir") ?: return println("LarryQuizTest saltato: manca agi.game.dir")
        val resources = AgiResources(readGameFolder(File(path)))
        assertEquals(85, questions.size)
        for ((logic, inLogic) in questions.groupBy { it.logic }) {
            val code = disassembleLogic(readLogicCode(logic, resources.logic(logic))).joinToString("\n")
            for (question in inLogic) {
                // 0 vuol dire che vale qualsiasi risposta.
                val answer = Regex("""equaln\(v96, ${question.number}\)\) \{\s+assignn\(v93, (\d)\)""").find(code)!!.groupValues[1].toInt()
                val expected = if (answer == 0) "abcd" else "abcd"[answer - 1].toString()
                assertEquals(expected, question.answers, "Domanda $logic.${question.number}")
            }
        }
    }

    @Test
    fun `la traduzione contiene le domande italiane`() {
        val translation = larryTranslation() ?: return
        for (question in questions) assertEquals(question.text, translation.message(question.logic, question.number, "manca"))
    }
}

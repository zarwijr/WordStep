package com.nhom3.wordstep.ui.quiz

import androidx.compose.runtime.saveable.SaverScope
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class QuizScreenTest {
    @Test
    fun acceptsFiveDistinctWords() {
        assertTrue(validQuestions().isValidQuiz())
    }

    @Test
    fun rejectsDuplicateWordIds() {
        val questions = validQuestions().toMutableList()
        questions[4] = questions[4].copy(wordId = questions[0].wordId)

        assertFalse(questions.isValidQuiz())
    }

    @Test
    fun restoresCurrentQuestionAndSelectedAnswers() {
        val progress = QuizProgress(questionIndex = 2, selectedOptionIds = listOf("a", "d", "b"))
        val bundleValues = SaverScope { it is Int || it is String }
        val saved = with(QuizProgressSaver) { bundleValues.save(progress) }

        assertNotNull(saved)
        assertEquals(progress, QuizProgressSaver.restore(checkNotNull(saved)))
    }

    private fun validQuestions(): List<QuizQuestion> = (1..5).map { index ->
        QuizQuestion(
            wordId = "word-$index",
            prompt = "Question $index",
            options = listOf("a", "b", "c", "d").map { QuizOption(optionId = it, text = it) },
            correctOptionId = "a",
        )
    }
}

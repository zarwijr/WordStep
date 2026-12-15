package com.nhom3.wordstep.ui.quiz

import com.nhom3.wordstep.data.model.QuizOption
import com.nhom3.wordstep.data.model.QuizQuestion
import com.nhom3.wordstep.data.model.QuizSubmittedAnswer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertNotNull
import org.junit.Test

class QuizScreenTest {
    @Test
    fun acceptsFiveDistinctQuestionsWithFourOptionsEach() {
        assertNull(validateQuizQuestions(validQuestions()))
    }

    @Test
    fun rejectsDuplicateWordIds() {
        val questions = validQuestions().toMutableList()
        questions[1] = questions[1].copy(wordId = questions[0].wordId)
        assertNotNull(validateQuizQuestions(questions))
    }

    @Test
    fun rejectsQuestionWithOnlyThreeOptions() {
        val questions = validQuestions().toMutableList()
        questions[0] = questions[0].copy(options = questions[0].options.take(3))
        assertNotNull(validateQuizQuestions(questions))
    }

    @Test
    fun calculatesThreeCorrectAnswersOutOfFiveAndReturnsTwoWrongWordIds() {
        val answers = listOf(
            QuizSubmittedAnswer("food-drinks-apple", "A", true),
            QuizSubmittedAnswer("food-drinks-bread", "C", false),
            QuizSubmittedAnswer("food-drinks-milk", "B", true),
            QuizSubmittedAnswer("food-drinks-rice", "D", true),
            QuizSubmittedAnswer("food-drinks-water", "A", false),
        )
        val result = calculateQuizScore(answers)
        assertEquals(3, result.correctCount)
        assertEquals(5, result.totalQuestions)
        assertEquals(listOf("food-drinks-bread", "food-drinks-water"), result.wrongWordIds)
    }

    @Test
    fun countsEachSubmittedAnswerOnce() {
        val answers = listOf(
            QuizSubmittedAnswer("word-one", "A", true),
            QuizSubmittedAnswer("word-two", "B", false),
            QuizSubmittedAnswer("word-three", "C", true),
        )
        val result = calculateQuizScore(answers)
        assertEquals(2, result.correctCount)
        assertEquals(3, result.totalQuestions)
        assertEquals(listOf("word-two"), result.wrongWordIds)
    }

    private fun validQuestions() = (1..5).map { number ->
        QuizQuestion(
            wordId = "topic-word-$number",
            prompt = "Word $number",
            options = listOf(
                QuizOption("A", "Choice A"),
                QuizOption("B", "Choice B"),
                QuizOption("C", "Choice C"),
                QuizOption("D", "Choice D"),
            ),
            correctOptionId = "A",
        )
    }
}

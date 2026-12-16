package com.nhom3.wordstep.data

import com.nhom3.wordstep.data.local.QuizAttemptEntity
import com.nhom3.wordstep.data.local.WordStepSeedData
import com.nhom3.wordstep.data.model.QuizSubmission
import com.nhom3.wordstep.data.model.QuizSubmittedAnswer
import com.nhom3.wordstep.data.model.validateAndSummarizeQuizSubmission
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class QuizSubmissionValidationTest {

    private val foodDrinkWordIds: Set<String> = WordStepSeedData.words
        .filter { it.topicId == "food-drinks" }
        .map { it.id }
        .toSet()

    @Test
    fun validFiveQuestionSubmission_aggregatesScoreAndWrongWordIds() {
        val submission = QuizSubmission(
            topicId = "food-drinks",
            answers = listOf(
                QuizSubmittedAnswer("food-drinks-apple", "opt-1", isCorrect = true),
                QuizSubmittedAnswer("food-drinks-bread", "opt-2", isCorrect = false),
                QuizSubmittedAnswer("food-drinks-milk", "opt-3", isCorrect = true),
                QuizSubmittedAnswer("food-drinks-rice", "opt-4", isCorrect = true),
                QuizSubmittedAnswer("food-drinks-water", "opt-1", isCorrect = false),
            ),
        )

        val result = validateAndSummarizeQuizSubmission(
            submission = submission,
            validTopicWordIds = foodDrinkWordIds,
            attemptId = "attempt-001",
            completedAt = 1_700_000_000_000L,
        )

        assertEquals("attempt-001", result.attemptId)
        assertEquals("food-drinks", result.topicId)
        assertEquals(3, result.correctCount)
        assertEquals(5, result.totalQuestions)
        assertEquals(listOf("food-drinks-bread", "food-drinks-water"), result.wrongWordIds)
    }

    @Test(expected = IllegalArgumentException::class)
    fun duplicateWordId_isRejected() {
        val submission = QuizSubmission(
            topicId = "food-drinks",
            answers = listOf(
                QuizSubmittedAnswer("food-drinks-apple", "opt-1", isCorrect = true),
                QuizSubmittedAnswer("food-drinks-apple", "opt-2", isCorrect = false),
                QuizSubmittedAnswer("food-drinks-milk", "opt-3", isCorrect = true),
                QuizSubmittedAnswer("food-drinks-rice", "opt-4", isCorrect = true),
                QuizSubmittedAnswer("food-drinks-water", "opt-1", isCorrect = false),
            ),
        )

        validateAndSummarizeQuizSubmission(
            submission = submission,
            validTopicWordIds = foodDrinkWordIds,
            attemptId = "attempt-dup",
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun wordFromAnotherTopic_isRejected() {
        val submission = QuizSubmission(
            topicId = "food-drinks",
            answers = listOf(
                QuizSubmittedAnswer("food-drinks-apple", "opt-1", isCorrect = true),
                QuizSubmittedAnswer("daily-life-morning", "opt-2", isCorrect = false),
                QuizSubmittedAnswer("food-drinks-milk", "opt-3", isCorrect = true),
                QuizSubmittedAnswer("food-drinks-rice", "opt-4", isCorrect = true),
                QuizSubmittedAnswer("food-drinks-water", "opt-1", isCorrect = false),
            ),
        )

        validateAndSummarizeQuizSubmission(
            submission = submission,
            validTopicWordIds = foodDrinkWordIds,
            attemptId = "attempt-wrong-topic",
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun wrongQuestionCount_isRejected() {
        val submission = QuizSubmission(
            topicId = "food-drinks",
            answers = listOf(
                QuizSubmittedAnswer("food-drinks-apple", "opt-1", isCorrect = true),
                QuizSubmittedAnswer("food-drinks-bread", "opt-2", isCorrect = false),
            ),
        )

        validateAndSummarizeQuizSubmission(
            submission = submission,
            validTopicWordIds = foodDrinkWordIds,
            attemptId = "attempt-short",
        )
    }

    @Test
    fun quizAttemptEntity_mapsEmptyAndNonEmptyWrongWordIds() {
        val perfectEntity = QuizAttemptEntity(
            attemptId = "a-1",
            topicId = "food-drinks",
            correctCount = 5,
            totalQuestions = 5,
            wrongWordIdsCsv = "",
            completedAt = 12345L,
        )
        assertTrue(perfectEntity.toResult().wrongWordIds.isEmpty())

        val partialEntity = perfectEntity.copy(
            attemptId = "a-2",
            correctCount = 3,
            wrongWordIdsCsv = "food-drinks-bread,food-drinks-water",
        )
        assertEquals(
            listOf("food-drinks-bread", "food-drinks-water"),
            partialEntity.toResult().wrongWordIds,
        )
        assertEquals(3, partialEntity.toSummary().correctCount)
    }
}

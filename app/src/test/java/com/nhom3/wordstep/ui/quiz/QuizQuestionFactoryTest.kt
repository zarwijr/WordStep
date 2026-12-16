
package com.nhom3.wordstep.ui.quiz

import com.nhom3.wordstep.data.model.Word
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class QuizQuestionFactoryTest {

    private val topicWords = listOf(
        Word("1", "food", "Apple", "Táo", "I eat an apple."),
        Word("2", "food", "Banana", "Chuối", "I eat a banana."),
        Word("3", "food", "Orange", "Cam", "I drink orange juice."),
        Word("4", "food", "Bread", "Bánh mì", "I eat bread."),
        Word("5", "food", "Milk", "Sữa", "I drink milk."),
        Word("6", "food", "Rice", "Cơm", "I eat rice."),
        Word("7", "food", "Fish", "Cá", "I eat fish."),
        Word("8", "food", "Chicken", "Thịt gà", "I eat chicken.")
    )

    @Test
    fun createQuizQuestions_returnsExactlyFiveQuestions() {
        val questions = createQuizQuestions(
            topicWords = topicWords,
            random = Random(42)
        )

        assertEquals(5, questions.size)
    }

    @Test
    fun createQuizQuestions_eachQuestionHasFourOptions() {
        val questions = createQuizQuestions(
            topicWords = topicWords,
            random = Random(42)
        )

        questions.forEach { question ->
            assertEquals(4, question.options.size)
        }
    }

    @Test
    fun createQuizQuestions_eachQuestionHasOneCorrectOption() {
        val questions = createQuizQuestions(
            topicWords = topicWords,
            random = Random(42)
        )

        questions.forEach { question ->
            assertTrue(
                question.options.any {
                    it.optionId == question.correctOptionId
                }
            )
        }
    }

    @Test
    fun createQuizQuestions_doesNotRepeatQuestionWords() {
        val questions = createQuizQuestions(
            topicWords = topicWords,
            random = Random(42)
        )

        val questionWordIds = questions.map { it.wordId }

        assertEquals(
            questionWordIds.size,
            questionWordIds.distinct().size
        )
    }

    @Test
    fun createQuizQuestions_returnsEmptyWhenFewerThanFiveWords() {
        val questions = createQuizQuestions(
            topicWords = topicWords.take(4),
            random = Random(42)
        )

        assertTrue(questions.isEmpty())
    }

    @Test
    fun createQuizQuestions_usesWordsFromTheProvidedTopic() {
        val questions = createQuizQuestions(
            topicWords = topicWords,
            random = Random(42)
        )

        val validWordIds = topicWords.map { it.id }.toSet()

        questions.forEach { question ->
            assertTrue(question.wordId in validWordIds)
        }
    }

    @Test
    fun createQuizQuestions_hasUniqueOptionIdsWithinEachQuestion() {
        val questions = createQuizQuestions(
            topicWords = topicWords,
            random = Random(42)
        )

        questions.forEach { question ->
            val optionIds = question.options.map { it.optionId }

            assertEquals(
                optionIds.size,
                optionIds.distinct().size
            )
        }
    }
}

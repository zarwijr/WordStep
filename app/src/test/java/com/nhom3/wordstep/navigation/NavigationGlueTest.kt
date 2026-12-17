package com.nhom3.wordstep.navigation

import com.nhom3.wordstep.data.local.WordStepSeedData
import com.nhom3.wordstep.data.model.QuizAttemptResult
import com.nhom3.wordstep.data.model.QuizSubmission
import com.nhom3.wordstep.data.repository.WordStepRepository
import com.nhom3.wordstep.ui.quiz.validateQuizQuestions
import java.lang.reflect.Proxy
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class NavigationGlueTest {
    private val byTopic = WordStepSeedData.words.groupBy { it.topicId }

    @Test
    fun everySeedTopicBuildsAValidQuiz() {
        byTopic.values.forEach { words ->
            repeat(50) { seed ->
                val quiz = buildQuiz(words, seed)
                assertNull(validateQuizQuestions(quiz))
                quiz.forEach { question ->
                    val word = words.first { it.id == question.wordId }
                    assertEquals(listOf("A", "B", "C", "D"), question.options.map { it.optionId })
                    assertEquals(word.vietnamese, question.options.first { it.optionId == question.correctOptionId }.text)
                }
            }
        }
    }

    @Test
    fun sameSeedKeepsTheSameQuizWhateverTheInputOrder() {
        val words = byTopic.getValue("food-drinks")
        assertEquals(buildQuiz(words, 7), buildQuiz(words.reversed(), 7))
    }

    @Test
    fun tooFewWordsGiveNoQuiz() {
        assertTrue(buildQuiz(WordStepSeedData.words.take(4), 1).isEmpty())
    }

    @Test
    fun sharedMeaningsStillGiveFourDistinctChoices() {
        val words = byTopic.getValue("food-drinks").take(5)
        val withSynonyms = words.dropLast(1) +
            words.last().copy(vietnamese = words.first().vietnamese)

        val questions = buildQuiz(withSynonyms, 7)

        assertEquals(5, questions.size)
        assertNull(validateQuizQuestions(questions))
        assertTrue(questions.all { question ->
            question.options.map { it.text }.distinct().size == 4
        })
    }

    @Test
    fun malformedVocabularyGivesTheUnavailableQuizState() {
        val words = byTopic.getValue("food-drinks")
        val withDuplicateId = words + words.first()

        assertTrue(buildQuiz(withDuplicateId, 7).isEmpty())
    }

    @Test
    fun doubleSubmitSavesOnceAndAFailureCanBeRetried() {
        var calls = 0
        var fail = true
        var pending = CompletableDeferred<Result<QuizAttemptResult>>()
        val repository = object : WordStepRepository by unusedRepository() {
            override suspend fun submitQuiz(submission: QuizSubmission): Result<QuizAttemptResult> {
                calls++
                return pending.await()
            }
        }
        val submitter = QuizSubmitter(repository, CoroutineScope(Dispatchers.Unconfined))
        val submission = QuizSubmission("food-drinks", emptyList())

        fun finish() {
            val answered = pending
            pending = CompletableDeferred()
            answered.complete(
                if (fail) {
                    Result.failure(IllegalStateException("disk"))
                } else {
                    Result.success(QuizAttemptResult("attempt-1", "food-drinks", 3, 5, emptyList(), 0L))
                },
            )
        }

        submitter.submit(submission)
        submitter.submit(submission)
        assertEquals(1, calls)
        finish()
        assertEquals(SubmitState.Failed, submitter.state.value)

        fail = false
        submitter.submit(submission)
        finish()
        submitter.submit(submission)
        assertEquals(2, calls)
        assertEquals(SubmitState.Saved("attempt-1"), submitter.state.value)
    }

    /** Delegate target for the members this test never calls. */
    private fun unusedRepository() = Proxy.newProxyInstance(
        WordStepRepository::class.java.classLoader,
        arrayOf(WordStepRepository::class.java),
    ) { _, method, _ -> error("unused: ${method.name}") } as WordStepRepository
}

package com.nhom3.wordstep.data.repository

import android.content.Context
import android.content.SharedPreferences
import com.nhom3.wordstep.data.local.WordStepSeedData
import com.nhom3.wordstep.data.model.QuizAttemptResult
import com.nhom3.wordstep.data.model.QuizAttemptSummary
import com.nhom3.wordstep.data.model.QuizSubmission
import com.nhom3.wordstep.data.model.Topic
import com.nhom3.wordstep.data.model.Word
import com.nhom3.wordstep.data.model.summarizeQuizSubmission
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import java.util.UUID

interface WordStepRepository {
    fun observeTopics(): Flow<List<Topic>>
    fun observeWordsByTopic(topicId: String): Flow<List<Word>>
    suspend fun getWordsByIds(wordIds: List<String>): List<Word>

    fun observeFavoriteWordIds(): Flow<Set<String>>
    fun observeFavoriteWords(): Flow<List<Word>>
    suspend fun setFavorite(wordId: String, isFavorite: Boolean)
    suspend fun toggleFavorite(wordId: String)

    suspend fun submitQuiz(submission: QuizSubmission): Result<QuizAttemptResult>
    suspend fun getQuizAttemptResult(attemptId: String): QuizAttemptResult?
    fun observeQuizHistory(): Flow<List<QuizAttemptSummary>>
}

/**
 * Early foundation repository using [WordStepSeedData] and [SharedPreferences]
 * for favorite word IDs. Room persistence for words and quiz attempts will be
 * plugged in once the Room Gradle dependency is coordinated with P1.
 */
class LocalWordStepRepository(
    context: Context,
) : WordStepRepository {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val topicsFlow = MutableStateFlow(WordStepSeedData.topics)
    private val wordsFlow = MutableStateFlow(WordStepSeedData.words)
    private val favoriteIdsFlow = MutableStateFlow(loadFavoriteIds())
    private val quizResultsFlow = MutableStateFlow<List<QuizAttemptResult>>(emptyList())

    override fun observeTopics(): Flow<List<Topic>> = topicsFlow.asStateFlow()

    override fun observeWordsByTopic(topicId: String): Flow<List<Word>> =
        wordsFlow.map { list -> list.filter { it.topicId == topicId } }

    override suspend fun getWordsByIds(wordIds: List<String>): List<Word> {
        val lookup = wordsFlow.value.associateBy { it.id }
        return wordIds.mapNotNull { lookup[it] }
    }

    override fun observeFavoriteWordIds(): Flow<Set<String>> = favoriteIdsFlow.asStateFlow()

    override fun observeFavoriteWords(): Flow<List<Word>> =
        favoriteIdsFlow.map { ids ->
            wordsFlow.value.filter { it.id in ids }
        }

    override suspend fun setFavorite(wordId: String, isFavorite: Boolean) {
        val updated = favoriteIdsFlow.value.toMutableSet().apply {
            if (isFavorite) add(wordId) else remove(wordId)
        }
        saveFavoriteIds(updated)
        favoriteIdsFlow.value = updated
    }

    override suspend fun toggleFavorite(wordId: String) {
        val isCurrentlyFavorite = wordId in favoriteIdsFlow.value
        setFavorite(wordId, !isCurrentlyFavorite)
    }

    override suspend fun submitQuiz(submission: QuizSubmission): Result<QuizAttemptResult> =
        runCatching {
            require(submission.topicId.isNotBlank()) { "topicId must not be blank" }
            require(submission.answers.isNotEmpty()) { "Quiz submission must contain at least one answer" }
            val result = summarizeQuizSubmission(
                submission = submission,
                attemptId = "attempt-${UUID.randomUUID()}",
            )
            quizResultsFlow.value = listOf(result) + quizResultsFlow.value
            result
        }

    override suspend fun getQuizAttemptResult(attemptId: String): QuizAttemptResult? =
        quizResultsFlow.value.firstOrNull { it.attemptId == attemptId }

    override fun observeQuizHistory(): Flow<List<QuizAttemptSummary>> =
        quizResultsFlow.map { results ->
            results.map {
                QuizAttemptSummary(
                    attemptId = it.attemptId,
                    topicId = it.topicId,
                    correctCount = it.correctCount,
                    totalQuestions = it.totalQuestions,
                    completedAt = it.completedAt,
                )
            }
        }

    private fun loadFavoriteIds(): Set<String> =
        prefs.getStringSet(KEY_FAVORITE_WORD_IDS, emptySet())?.toSet() ?: emptySet()

    private fun saveFavoriteIds(ids: Set<String>) {
        prefs.edit().putStringSet(KEY_FAVORITE_WORD_IDS, ids.toSet()).apply()
    }

    companion object {
        private const val PREFS_NAME = "wordstep_favorites"
        private const val KEY_FAVORITE_WORD_IDS = "favorite_word_ids"
    }
}

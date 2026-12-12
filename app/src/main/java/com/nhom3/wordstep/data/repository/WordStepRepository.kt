package com.nhom3.wordstep.data.repository

import android.content.Context
import android.content.SharedPreferences
import com.nhom3.wordstep.data.local.WordStepSeedData
import com.nhom3.wordstep.data.model.QuizAttemptResult
import com.nhom3.wordstep.data.model.QuizAttemptSummary
import com.nhom3.wordstep.data.model.QuizSubmission
import com.nhom3.wordstep.data.model.Topic
import com.nhom3.wordstep.data.model.Word
import com.nhom3.wordstep.data.model.validateAndSummarizeQuizSubmission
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
 * for favorite word IDs. Use [getInstance] so all screens share one synchronized
 * repository instance; direct instances also stay synced via [SharedPreferences].
 * Room persistence for words and quiz attempts will be plugged in once the
 * Room Gradle dependency is coordinated with P1.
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

    private val preferenceListener =
        SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
            if (key == KEY_FAVORITE_WORD_IDS) {
                favoriteIdsFlow.value = loadFavoriteIds()
            }
        }

    init {
        prefs.registerOnSharedPreferenceChangeListener(preferenceListener)
    }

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
        if (wordId.isBlank()) return
        synchronized(prefsLock) {
            val current = loadFavoriteIds().toMutableSet()
            if (isFavorite) current.add(wordId) else current.remove(wordId)
            val snapshot = current.toSet()
            saveFavoriteIds(snapshot)
            favoriteIdsFlow.value = snapshot
        }
    }

    override suspend fun toggleFavorite(wordId: String) {
        if (wordId.isBlank()) return
        synchronized(prefsLock) {
            val current = loadFavoriteIds().toMutableSet()
            if (!current.add(wordId)) {
                current.remove(wordId)
            }
            val snapshot = current.toSet()
            saveFavoriteIds(snapshot)
            favoriteIdsFlow.value = snapshot
        }
    }

    override suspend fun submitQuiz(submission: QuizSubmission): Result<QuizAttemptResult> =
        runCatching {
            require(topicsFlow.value.any { it.id == submission.topicId }) {
                "Unknown topicId: ${submission.topicId}"
            }
            val validTopicWordIds = wordsFlow.value
                .asSequence()
                .filter { it.topicId == submission.topicId }
                .map { it.id }
                .toSet()

            val result = validateAndSummarizeQuizSubmission(
                submission = submission,
                validTopicWordIds = validTopicWordIds,
                attemptId = "attempt-${UUID.randomUUID()}",
            )
            synchronized(quizLock) {
                quizResultsFlow.value = listOf(result) + quizResultsFlow.value
            }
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
        prefs.edit().putStringSet(KEY_FAVORITE_WORD_IDS, HashSet(ids)).apply()
    }

    companion object {
        private const val PREFS_NAME = "wordstep_favorites"
        private const val KEY_FAVORITE_WORD_IDS = "favorite_word_ids"

        private val prefsLock = Any()
        private val quizLock = Any()

        @Volatile
        private var instance: LocalWordStepRepository? = null

        fun getInstance(context: Context): LocalWordStepRepository =
            instance ?: synchronized(this) {
                instance ?: LocalWordStepRepository(context.applicationContext).also {
                    instance = it
                }
            }
    }
}

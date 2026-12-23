package com.nhom3.wordstep.data.repository

import android.content.Context
import android.content.SharedPreferences
import com.nhom3.wordstep.data.local.QuizAnswerEntity
import com.nhom3.wordstep.data.local.QuizAttemptEntity
import com.nhom3.wordstep.data.local.TopicEntity
import com.nhom3.wordstep.data.local.WordEntity
import com.nhom3.wordstep.data.local.WordStepDao
import com.nhom3.wordstep.data.local.WordStepDatabase
import com.nhom3.wordstep.data.local.WordStepSeedData
import com.nhom3.wordstep.data.model.QuizAttemptResult
import com.nhom3.wordstep.data.model.QuizAttemptSummary
import com.nhom3.wordstep.data.model.QuizSubmission
import com.nhom3.wordstep.data.model.QuizSubmittedAnswer
import com.nhom3.wordstep.data.model.Topic
import com.nhom3.wordstep.data.model.Word
import com.nhom3.wordstep.data.model.validateAndSummarizeQuizSubmission
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.util.UUID

interface WordStepRepository {
    fun observeTopics(): Flow<List<Topic>>
    fun observeWords(): Flow<List<Word>>
    fun observeWordsByTopic(topicId: String): Flow<List<Word>>
    suspend fun getWordsByIds(wordIds: List<String>): List<Word>

    fun observeFavoriteWordIds(): Flow<Set<String>>
    fun observeFavoriteWords(): Flow<List<Word>>
    suspend fun setFavorite(wordId: String, isFavorite: Boolean)
    suspend fun toggleFavorite(wordId: String)

    suspend fun submitQuiz(submission: QuizSubmission): Result<QuizAttemptResult>
    suspend fun getQuizAttemptResult(attemptId: String): QuizAttemptResult?
    suspend fun getQuizAnswers(attemptId: String): List<QuizSubmittedAnswer>
    fun observeQuizHistory(): Flow<List<QuizAttemptSummary>>
}

interface FavoritesStore {
    fun observeFavoriteIds(): Flow<Set<String>>
    fun setFavorite(wordId: String, isFavorite: Boolean)
    fun toggleFavorite(wordId: String)
}

class SharedPrefsFavoritesStore(context: Context) : FavoritesStore {
    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val favoriteIdsFlow = MutableStateFlow(loadFavoriteIds())

    private val preferenceListener =
        SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
            if (key == KEY_FAVORITE_WORD_IDS) {
                favoriteIdsFlow.value = loadFavoriteIds()
            }
        }

    init {
        prefs.registerOnSharedPreferenceChangeListener(preferenceListener)
    }

    override fun observeFavoriteIds(): Flow<Set<String>> = favoriteIdsFlow.asStateFlow()

    override fun setFavorite(wordId: String, isFavorite: Boolean) {
        if (wordId.isBlank()) return
        synchronized(prefsLock) {
            val current = loadFavoriteIds().toMutableSet()
            if (isFavorite) current.add(wordId) else current.remove(wordId)
            val snapshot = current.toSet()
            saveFavoriteIds(snapshot)
            favoriteIdsFlow.value = snapshot
        }
    }

    override fun toggleFavorite(wordId: String) {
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

    private fun loadFavoriteIds(): Set<String> =
        prefs.getStringSet(KEY_FAVORITE_WORD_IDS, emptySet())?.toSet() ?: emptySet()

    private fun saveFavoriteIds(ids: Set<String>) {
        prefs.edit().putStringSet(KEY_FAVORITE_WORD_IDS, HashSet(ids)).apply()
    }

    private companion object {
        const val PREFS_NAME = "wordstep_favorites"
        const val KEY_FAVORITE_WORD_IDS = "favorite_word_ids"
        val prefsLock = Any()
    }
}

class RoomWordStepRepository internal constructor(
    private val dao: WordStepDao,
    private val favoritesStore: FavoritesStore,
    autoSeedOnInit: Boolean = true,
) : WordStepRepository {

    constructor(context: Context) : this(
        dao = WordStepDatabase.getInstance(context).wordStepDao(),
        favoritesStore = SharedPrefsFavoritesStore(context),
        autoSeedOnInit = true,
    )

    private val seedMutex = Mutex()

    @Volatile
    private var seeded = false
    private val ioScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    init {
        if (autoSeedOnInit) {
            ioScope.launch { ensureSeeded() }
        }
    }

    override fun observeTopics(): Flow<List<Topic>> =
        dao.observeTopics().map { list -> list.map { it.toModel() } }

    override fun observeWords(): Flow<List<Word>> =
        dao.observeAllWords().map { list -> list.map { it.toModel() } }

    override fun observeWordsByTopic(topicId: String): Flow<List<Word>> =
        dao.observeWordsByTopic(topicId).map { list -> list.map { it.toModel() } }

    override suspend fun getWordsByIds(wordIds: List<String>): List<Word> {
        if (wordIds.isEmpty()) return emptyList()
        ensureSeeded()
        val lookup = dao.getWordsByIds(wordIds).associate { it.id to it.toModel() }
        return wordIds.mapNotNull { lookup[it] }
    }

    override fun observeFavoriteWordIds(): Flow<Set<String>> = favoritesStore.observeFavoriteIds()

    override fun observeFavoriteWords(): Flow<List<Word>> =
        combine(dao.observeAllWords(), favoritesStore.observeFavoriteIds()) { words, favoriteIds ->
            words.asSequence()
                .filter { it.id in favoriteIds }
                .map { it.toModel() }
                .toList()
        }

    override suspend fun setFavorite(wordId: String, isFavorite: Boolean) {
        favoritesStore.setFavorite(wordId, isFavorite)
    }

    override suspend fun toggleFavorite(wordId: String) {
        favoritesStore.toggleFavorite(wordId)
    }

    override suspend fun submitQuiz(submission: QuizSubmission): Result<QuizAttemptResult> =
        runCatching {
            ensureSeeded()
            require(dao.topicExists(submission.topicId)) {
                "Unknown topicId: ${submission.topicId}"
            }
            val validTopicWordIds = dao.getWordIdsByTopic(submission.topicId).toSet()
            val result = validateAndSummarizeQuizSubmission(
                submission = submission,
                validTopicWordIds = validTopicWordIds,
                attemptId = "attempt-${UUID.randomUUID()}",
            )
            val attemptEntity = QuizAttemptEntity(
                attemptId = result.attemptId,
                topicId = result.topicId,
                correctCount = result.correctCount,
                totalQuestions = result.totalQuestions,
                wrongWordIdsCsv = result.wrongWordIds.joinToString(","),
                completedAt = result.completedAt,
            )
            val answerEntities = submission.answers.mapIndexed { index, answer ->
                QuizAnswerEntity(
                    attemptId = result.attemptId,
                    wordId = answer.wordId,
                    selectedOptionId = answer.selectedOptionId,
                    isCorrect = answer.isCorrect,
                    questionOrder = index,
                )
            }
            dao.insertQuizAttemptWithAnswers(attemptEntity, answerEntities)
            result
        }

    override suspend fun getQuizAttemptResult(attemptId: String): QuizAttemptResult? {
        ensureSeeded()
        return dao.getQuizAttemptById(attemptId)?.toResult()
    }

    override suspend fun getQuizAnswers(attemptId: String): List<QuizSubmittedAnswer> {
        ensureSeeded()
        return dao.getQuizAnswersByAttemptId(attemptId).map { it.toModel() }
    }

    override fun observeQuizHistory(): Flow<List<QuizAttemptSummary>> =
        dao.observeQuizAttempts().map { list -> list.map { it.toSummary() } }

    /**
     * Copies new and changed seed rows into Room, once per process. Rows are compared by content, so
     * an installed app also gets a corrected meaning when the number of words stays the same.
     * Rows are updated in place and never deleted: saved words and quiz history stay valid.
     */
    suspend fun ensureSeeded() {
        if (seeded) return
        seedMutex.withLock {
            if (seeded) return
            withContext(Dispatchers.IO) {
                val storedTopics = dao.observeTopics().first().toSet()
                val storedWords = dao.observeAllWords().first().toSet()
                val topics = WordStepSeedData.topics
                    .mapIndexed { index, topic -> topic.toEntity(index) }
                    .filterNot { it in storedTopics }
                val words = WordStepSeedData.words
                    .mapIndexed { index, word -> word.toEntity(index) }
                    .filterNot { it in storedWords }
                if (topics.isNotEmpty() || words.isNotEmpty()) dao.seedCatalog(topics, words)
            }
            seeded = true
        }
    }

    private fun Topic.toEntity(order: Int) = TopicEntity(
        id = id,
        titleVi = titleVi,
        titleEn = titleEn,
        icon = icon,
        displayOrder = order,
    )

    private fun Word.toEntity(order: Int) = WordEntity(
        id = id,
        topicId = topicId,
        english = english,
        vietnamese = vietnamese,
        exampleSentence = exampleSentence,
        exampleVi = exampleVi,
        icon = icon,
        sortOrder = order,
    )

    companion object {
        @Volatile
        private var instance: RoomWordStepRepository? = null

        fun getInstance(context: Context): RoomWordStepRepository =
            instance ?: synchronized(this) {
                instance ?: RoomWordStepRepository(context.applicationContext).also {
                    instance = it
                }
            }
    }
}

object LocalWordStepRepository {
    fun getInstance(context: Context): WordStepRepository =
        RoomWordStepRepository.getInstance(context)
}

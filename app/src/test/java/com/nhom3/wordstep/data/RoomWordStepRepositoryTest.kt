package com.nhom3.wordstep.data

import com.nhom3.wordstep.data.local.QuizAnswerEntity
import com.nhom3.wordstep.data.local.QuizAttemptEntity
import com.nhom3.wordstep.data.local.TopicEntity
import com.nhom3.wordstep.data.local.WordEntity
import com.nhom3.wordstep.data.local.WordStepDao
import com.nhom3.wordstep.data.local.WordStepSeedData
import com.nhom3.wordstep.data.model.QuizSubmission
import com.nhom3.wordstep.data.model.QuizSubmittedAnswer
import com.nhom3.wordstep.data.repository.FavoritesStore
import com.nhom3.wordstep.data.repository.RoomWordStepRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RoomWordStepRepositoryTest {

    @Test
    fun reseedWithOneMoreWord_preservesQuizHistoryAndAnswers() = runBlocking {
        val dao = InMemoryWordStepDao()
        val favoritesStore = InMemoryFavoritesStore()
        val repository = RoomWordStepRepository(dao, favoritesStore, autoSeedOnInit = false)

        // Leave the last word out to simulate an older version of the app.
        val initialTopics = WordStepSeedData.topics.mapIndexed { index, topic ->
            TopicEntity(topic.id, topic.titleVi, topic.titleEn, topic.icon, index)
        }
        val olderWords = WordStepSeedData.words.dropLast(1).mapIndexed { index, word ->
            WordEntity(
                id = word.id,
                topicId = word.topicId,
                english = word.english,
                vietnamese = word.vietnamese,
                exampleSentence = word.exampleSentence,
                exampleVi = word.exampleVi,
                icon = word.icon,
                sortOrder = index,
            )
        }
        dao.seedCatalog(initialTopics, olderWords)
        assertEquals(WordStepSeedData.words.size - 1, dao.countWords())

        val submitResult = repository.submitQuiz(
            QuizSubmission(
                topicId = "food-drinks",
                answers = listOf(
                    QuizSubmittedAnswer("food-drinks-apple", "opt-1", isCorrect = true),
                    QuizSubmittedAnswer("food-drinks-bread", "opt-2", isCorrect = false),
                    QuizSubmittedAnswer("food-drinks-milk", "opt-3", isCorrect = true),
                    QuizSubmittedAnswer("food-drinks-rice", "opt-4", isCorrect = true),
                    QuizSubmittedAnswer("food-drinks-water", "opt-1", isCorrect = false),
                ),
            ),
        )
        assertTrue(submitResult.isSuccess)
        val attemptId = submitResult.getOrThrow().attemptId

        // Seeding adds the missing word; upsertTopics must not delete parent rows or cascade-delete quiz attempts.
        repository.ensureSeeded()

        assertEquals(WordStepSeedData.words.size, dao.countWords())
        val persistedResult = repository.getQuizAttemptResult(attemptId)
        assertNotNull(persistedResult)
        assertEquals(3, persistedResult!!.correctCount)
        assertEquals(listOf("food-drinks-bread", "food-drinks-water"), persistedResult.wrongWordIds)

        val persistedAnswers = repository.getQuizAnswers(attemptId)
        assertEquals(5, persistedAnswers.size)
        assertEquals("opt-2", persistedAnswers[1].selectedOptionId)
        assertEquals(false, persistedAnswers[1].isCorrect)
    }

    @Test
    fun correctedMeaning_reachesAnInstalledApp_andKeepsSavedWords() = runBlocking {
        val dao = InMemoryWordStepDao()
        val firstRun = RoomWordStepRepository(dao, InMemoryFavoritesStore(), autoSeedOnInit = false)
        firstRun.ensureSeeded()
        val apple = dao.getWordsByIds(listOf("food-drinks-apple")).single()
        dao.upsertWords(listOf(apple.copy(vietnamese = "Old meaning")))

        // Same number of words, one of them out of date.
        val favorites = InMemoryFavoritesStore().apply { setFavorite("food-drinks-apple", true) }
        val updated = RoomWordStepRepository(dao, favorites, autoSeedOnInit = false)
        updated.ensureSeeded()

        assertEquals("Quả táo", updated.observeFavoriteWords().first().single().vietnamese)
        assertEquals(WordStepSeedData.words, updated.observeWords().first())
    }

    @Test
    fun submitQuiz_persistsAttemptAndIndividualChoices() = runBlocking {
        val dao = InMemoryWordStepDao()
        val favoritesStore = InMemoryFavoritesStore()
        val repository = RoomWordStepRepository(dao, favoritesStore, autoSeedOnInit = false)

        val expectedAnswers = listOf(
            QuizSubmittedAnswer("food-drinks-apple", "opt-a", isCorrect = true),
            QuizSubmittedAnswer("food-drinks-bread", "opt-b", isCorrect = false),
            QuizSubmittedAnswer("food-drinks-milk", "opt-c", isCorrect = true),
            QuizSubmittedAnswer("food-drinks-rice", "opt-d", isCorrect = true),
            QuizSubmittedAnswer("food-drinks-water", "opt-a", isCorrect = false),
        )

        val result = repository.submitQuiz(QuizSubmission("food-drinks", expectedAnswers)).getOrThrow()
        val loadedAnswers = repository.getQuizAnswers(result.attemptId)
        val history = repository.observeQuizHistory().first()

        assertEquals(expectedAnswers, loadedAnswers)
        assertEquals(1, history.size)
        assertEquals(result.attemptId, history.first().attemptId)
    }

    @Test
    fun favoriteOperations_updateObservedWords() = runBlocking {
        val dao = InMemoryWordStepDao()
        val favoritesStore = InMemoryFavoritesStore()
        val repository = RoomWordStepRepository(dao, favoritesStore, autoSeedOnInit = false)
        repository.ensureSeeded()

        repository.setFavorite("food-drinks-apple", true)
        repository.toggleFavorite("food-drinks-tea")

        assertEquals(
            setOf("food-drinks-apple", "food-drinks-tea"),
            repository.observeFavoriteWordIds().first(),
        )
        assertEquals(
            listOf("food-drinks-apple", "food-drinks-tea"),
            repository.observeFavoriteWords().first().map { it.id },
        )

        repository.toggleFavorite("food-drinks-apple")
        assertEquals(setOf("food-drinks-tea"), repository.observeFavoriteWordIds().first())
    }
}

internal class InMemoryFavoritesStore : FavoritesStore {
    private val idsFlow = MutableStateFlow<Set<String>>(emptySet())

    override fun observeFavoriteIds(): Flow<Set<String>> = idsFlow.asStateFlow()

    override fun setFavorite(wordId: String, isFavorite: Boolean) {
        idsFlow.value = idsFlow.value.toMutableSet().apply {
            if (isFavorite) add(wordId) else remove(wordId)
        }
    }

    override fun toggleFavorite(wordId: String) {
        idsFlow.value = idsFlow.value.toMutableSet().apply {
            if (!add(wordId)) remove(wordId)
        }
    }
}

internal class InMemoryWordStepDao : WordStepDao {
    private val topics = MutableStateFlow<List<TopicEntity>>(emptyList())
    private val words = MutableStateFlow<List<WordEntity>>(emptyList())
    private val attempts = MutableStateFlow<List<QuizAttemptEntity>>(emptyList())
    private val answers = mutableListOf<QuizAnswerEntity>()

    override fun observeTopics(): Flow<List<TopicEntity>> =
        topics.map { list -> list.sortedBy { it.displayOrder } }

    override fun observeWordsByTopic(topicId: String): Flow<List<WordEntity>> =
        words.map { list -> list.filter { it.topicId == topicId }.sortedBy { it.sortOrder } }

    override fun observeAllWords(): Flow<List<WordEntity>> =
        words.map { list -> list.sortedBy { it.sortOrder } }

    override suspend fun getWordsByIds(wordIds: List<String>): List<WordEntity> =
        words.value.filter { it.id in wordIds }

    override suspend fun getWordIdsByTopic(topicId: String): List<String> =
        words.value.filter { it.topicId == topicId }.map { it.id }

    override suspend fun topicExists(topicId: String): Boolean =
        topics.value.any { it.id == topicId }

    override suspend fun countTopics(): Int = topics.value.size

    override suspend fun countWords(): Int = words.value.size

    override suspend fun upsertTopics(topics: List<TopicEntity>) {
        val merged = this.topics.value.associateBy { it.id }.toMutableMap()
        topics.forEach { merged[it.id] = it }
        this.topics.value = merged.values.toList()
    }

    override suspend fun upsertWords(words: List<WordEntity>) {
        val merged = this.words.value.associateBy { it.id }.toMutableMap()
        words.forEach { merged[it.id] = it }
        this.words.value = merged.values.toList()
    }

    override suspend fun insertQuizAttempt(attempt: QuizAttemptEntity) {
        attempts.value = listOf(attempt) + attempts.value.filterNot { it.attemptId == attempt.attemptId }
    }

    override suspend fun insertQuizAnswers(answers: List<QuizAnswerEntity>) {
        val attemptIds = answers.map { it.attemptId }.toSet()
        this.answers.removeAll { it.attemptId in attemptIds }
        this.answers.addAll(answers)
    }

    override suspend fun getQuizAttemptById(attemptId: String): QuizAttemptEntity? =
        attempts.value.firstOrNull { it.attemptId == attemptId }

    override suspend fun getQuizAnswersByAttemptId(attemptId: String): List<QuizAnswerEntity> =
        answers.filter { it.attemptId == attemptId }.sortedBy { it.questionOrder }

    override fun observeQuizAttempts(): Flow<List<QuizAttemptEntity>> =
        attempts.map { list -> list.sortedByDescending { it.completedAt } }
}

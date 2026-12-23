package com.nhom3.wordstep.navigation

import com.nhom3.wordstep.data.InMemoryFavoritesStore
import com.nhom3.wordstep.data.InMemoryWordStepDao
import com.nhom3.wordstep.data.local.WordStepSeedData
import com.nhom3.wordstep.data.model.QuizAttemptSummary
import com.nhom3.wordstep.data.model.QuizSubmission
import com.nhom3.wordstep.data.model.QuizSubmittedAnswer
import com.nhom3.wordstep.data.model.Topic
import com.nhom3.wordstep.data.model.Word
import com.nhom3.wordstep.data.repository.RoomWordStepRepository
import com.nhom3.wordstep.data.repository.WordStepRepository
import java.io.IOException
import java.lang.reflect.Proxy
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LearningViewModelTest {
    private val scope = CoroutineScope(Job() + Dispatchers.Unconfined)

    @After
    fun tearDown() = scope.cancel()

    @Test
    fun roomError_givesErrorState_andRetryRecovers() = runBlocking {
        val repository = FakeRepository(failTopics = true)
        val viewModel = LearningViewModel(repository, scope)

        val failed = viewModel.await { it.error != null }
        assertEquals(LOAD_ERROR_MESSAGE, failed.error)
        assertFalse(failed.loading)

        repository.failTopics = false
        viewModel.retry()

        val loaded = viewModel.await { !it.loading && it.error == null }
        assertEquals(WordStepSeedData.words, loaded.words)
        assertEquals(WordStepSeedData.topics, loaded.topics)
    }

    @Test
    fun searchQuery_findsWordsOfEveryTopic_andClearsToNothing() = runBlocking {
        val viewModel = LearningViewModel(FakeRepository(), scope)
        assertTrue(viewModel.await { !it.loading }.searchResults.isEmpty())

        viewModel.setSearchQuery("  TÁO ")
        val apple = viewModel.await { it.searchQuery == "  TÁO " }
        assertEquals(listOf("food-drinks-apple"), apple.searchResults.map { it.id })
        assertEquals("Đồ ăn và thức uống", apple.topic(apple.searchResults.single().topicId)?.titleVi)

        viewModel.setSearchQuery("notebook")
        val notebook = viewModel.await { it.searchQuery == "notebook" }
        assertEquals("school-work", notebook.searchResults.first().topicId)
        assertEquals(
            WordStepSeedData.words.filter { it.topicId == "food-drinks" },
            notebook.wordsOf("food-drinks"),
        )

        viewModel.setSearchQuery("")
        assertTrue(viewModel.await { it.searchQuery.isEmpty() }.searchResults.isEmpty())
    }

    @Test
    fun savedTopicFilter_keepsSavedWordsOfThatTopic() = runBlocking {
        val repository = FakeRepository(
            favorites = setOf("food-drinks-apple", "school-work-notebook", "daily-life-home"),
        )
        val viewModel = LearningViewModel(repository, scope)
        val all = viewModel.await { !it.loading }
        assertEquals(3, all.filteredFavoriteWords.size)

        viewModel.setSavedTopicFilter("school-work")
        val filtered = viewModel.await { it.savedTopicFilter == "school-work" }
        assertEquals(listOf("school-work-notebook"), filtered.filteredFavoriteWords.map { it.id })
        assertEquals(3, filtered.favoriteWords.size)

        viewModel.setSavedTopicFilter(null)
        assertNull(viewModel.await { it.savedTopicFilter == null }.savedTopicFilter)
    }

    @Test
    fun resultReadError_givesFailedInsteadOfCrash() = runBlocking {
        val viewModel = LearningViewModel(FakeRepository(failResult = true), scope)
        assertEquals(ResultLoad.Failed(RESULT_ERROR_MESSAGE), viewModel.loadResult("attempt-1"))
    }

    @Test
    fun invalidSubmission_isNotSaved_andEndsInFailed() = runBlocking {
        val dao = InMemoryWordStepDao()
        val repository = RoomWordStepRepository(dao, InMemoryFavoritesStore(), autoSeedOnInit = false)
        repository.ensureSeeded()
        val submitter = QuizSubmitter(repository, scope)

        // Four answers and a word from another topic: both break the 5-question contract.
        submitter.submit(
            QuizSubmission(
                topicId = "food-drinks",
                answers = listOf(
                    QuizSubmittedAnswer("food-drinks-apple", "A", isCorrect = true),
                    QuizSubmittedAnswer("food-drinks-bread", "B", isCorrect = false),
                    QuizSubmittedAnswer("food-drinks-milk", "C", isCorrect = true),
                    QuizSubmittedAnswer("school-work-notebook", "D", isCorrect = true),
                ),
            ),
        )

        withTimeout(5_000) { submitter.state.first { it != SubmitState.Saving } }
        assertEquals(SubmitState.Failed, submitter.state.value)
        assertTrue(repository.observeQuizHistory().first().isEmpty())
    }

    private suspend fun LearningViewModel.await(predicate: (LearningUiState) -> Boolean) =
        withTimeout(5_000) { state.first(predicate) }
}

/** Serves the seed data; can fail the topic stream or the result read on purpose. */
private class FakeRepository(
    var failTopics: Boolean = false,
    private val failResult: Boolean = false,
    favorites: Set<String> = emptySet(),
) : WordStepRepository by unusedRepository() {
    private val favoriteIds = MutableStateFlow(favorites)

    override fun observeTopics(): Flow<List<Topic>> = flow {
        if (failTopics) throw IOException("database is locked")
        emit(WordStepSeedData.topics)
    }

    override fun observeWords(): Flow<List<Word>> = flowOf(WordStepSeedData.words)

    override fun observeFavoriteWordIds(): Flow<Set<String>> = favoriteIds

    override fun observeQuizHistory(): Flow<List<QuizAttemptSummary>> = flowOf(emptyList())

    override suspend fun getQuizAttemptResult(attemptId: String) =
        if (failResult) throw IOException("disk I/O error") else null
}

private fun unusedRepository() = Proxy.newProxyInstance(
    WordStepRepository::class.java.classLoader,
    arrayOf(WordStepRepository::class.java),
) { _, method, _ -> error("unused: ${method.name}") } as WordStepRepository

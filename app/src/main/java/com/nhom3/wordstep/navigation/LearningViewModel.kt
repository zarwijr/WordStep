package com.nhom3.wordstep.navigation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.nhom3.wordstep.data.model.QuizAttemptResult
import com.nhom3.wordstep.data.model.QuizAttemptSummary
import com.nhom3.wordstep.data.model.Topic
import com.nhom3.wordstep.data.model.Word
import com.nhom3.wordstep.data.repository.WordStepRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal const val LOAD_ERROR_MESSAGE = "Không đọc được dữ liệu học trên máy. Hãy thử lại."
internal const val RESULT_ERROR_MESSAGE = "Không đọc được kết quả bài quiz. Hãy thử lại."

/** What the user typed in the word list search box, and for which topic. */
internal data class WordSearch(val topicId: String? = null, val query: String = "")

internal data class LearningUiState(
    val loading: Boolean = true,
    /** Message for the user when Room could not be read; screens show it with a "Thử lại" button. */
    val error: String? = null,
    val topics: List<Topic> = emptyList(),
    val words: List<Word> = emptyList(),
    val favoriteIds: Set<String> = emptySet(),
    val attempts: List<QuizAttemptSummary> = emptyList(),
    val search: WordSearch = WordSearch(),
    /** Words of [WordSearch.topicId] that match [WordSearch.query]. */
    val searchResults: List<Word> = emptyList(),
    /** Topic chosen in the saved words filter; `null` means "Tất cả". */
    val savedTopicFilter: String? = null,
    /** Saved words after [savedTopicFilter]. */
    val filteredFavoriteWords: List<Word> = emptyList(),
) {
    fun topic(id: String?) = topics.firstOrNull { it.id == id }
    fun wordsOf(topicId: String?) = words.filter { it.topicId == topicId }
    val favoriteWords get() = words.filter { it.id in favoriteIds }

    /** The query of the search box on [topicId]'s word list; another topic starts empty. */
    fun searchQueryFor(topicId: String): String = if (search.topicId == topicId) search.query else ""

    /** Words shown on [topicId]'s word list after the search box. */
    fun visibleWordsOf(topicId: String): List<Word> =
        if (search.topicId == topicId) searchResults else wordsOf(topicId)
}

/** Result of reading one saved quiz attempt for the result screen. */
internal sealed interface ResultLoad {
    data object Loading : ResultLoad
    /** [value] is null when the attempt no longer exists. */
    data class Done(val value: Pair<QuizAttemptResult, List<Word>>?) : ResultLoad
    data class Failed(val message: String) : ResultLoad
}

private sealed interface RoomData {
    data object Loading : RoomData
    data class Loaded(
        val topics: List<Topic>,
        val words: List<Word>,
        val favoriteIds: Set<String>,
        val attempts: List<QuizAttemptSummary>,
    ) : RoomData
    data class Failed(val message: String) : RoomData
}

/**
 * Shared learning state for the whole navigation graph, scoped to the activity.
 *
 * **State:** topics, the 30 words, saved word ids and quiz history read from Room, plus the
 * word list search query and the saved words topic filter. Filtering happens here with the pure
 * functions in `WordFilters.kt`; screens only receive the result and send events back.
 *
 * **Screens:** Home, Topics, Word list, Flashcard, Quiz (word list), Result, Saved words and
 * Progress, all through `WordStepApp`.
 *
 * **Why StateFlow and not LiveData:** Room already returns `Flow`, so the data stays in one
 * coroutine and Flow pipeline (`combine`, `catch`, `stateIn`) without converting types.
 * Compose reads it directly with `collectAsStateWithLifecycle`, which stops collecting when the
 * screen is in the background, like LiveData does. The course brief (II.3) lists StateFlow.
 * Because the ViewModel outlives rotation, the search query and filter survive it too.
 *
 * **Errors:** a Room read that throws becomes [LearningUiState.error] instead of crashing the
 * app; [retry] subscribes to Room again.
 */
@OptIn(ExperimentalCoroutinesApi::class)
internal class LearningViewModel(
    private val repository: WordStepRepository,
    scope: CoroutineScope,
) : ViewModel(scope) {
    private val retryCount = MutableStateFlow(0)
    private val search = MutableStateFlow(WordSearch())
    private val savedTopicFilter = MutableStateFlow<String?>(null)

    private val roomData: Flow<RoomData> = retryCount.flatMapLatest {
        val topicsWithWords = repository.observeTopics().flatMapLatest { topics ->
            if (topics.isEmpty()) {
                flowOf(topics to emptyList<Word>())
            } else {
                combine(topics.map { repository.observeWordsByTopic(it.id) }) { lists ->
                    topics to lists.flatMap { it }
                }
            }
        }
        combine(
            topicsWithWords,
            repository.observeFavoriteWordIds(),
            repository.observeQuizHistory(),
        ) { (topics, words), favorites, attempts ->
            RoomData.Loaded(topics, words, favorites, attempts) as RoomData
        }
            .onStart { emit(RoomData.Loading) }
            .catch { error ->
                if (error is CancellationException) throw error
                emit(RoomData.Failed(LOAD_ERROR_MESSAGE))
            }
    }

    val state: StateFlow<LearningUiState> = combine(
        roomData,
        search,
        savedTopicFilter,
    ) { data, search, topicFilter ->
        when (data) {
            RoomData.Loading -> LearningUiState(loading = true, search = search, savedTopicFilter = topicFilter)
            is RoomData.Failed -> LearningUiState(
                loading = false,
                error = data.message,
                search = search,
                savedTopicFilter = topicFilter,
            )
            is RoomData.Loaded -> {
                val favorites = data.words.filter { it.id in data.favoriteIds }
                LearningUiState(
                    // Room emits empty lists until the first-run seed finishes.
                    loading = data.words.isEmpty(),
                    topics = data.topics,
                    words = data.words,
                    favoriteIds = data.favoriteIds,
                    attempts = data.attempts,
                    search = search,
                    searchResults = filterWords(
                        filterByTopic(data.words, search.topicId ?: NO_TOPIC),
                        search.query,
                    ),
                    savedTopicFilter = topicFilter,
                    filteredFavoriteWords = filterByTopic(favorites, topicFilter),
                )
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), LearningUiState())

    /** Subscribes to Room again after [LearningUiState.error]. */
    fun retry() {
        retryCount.update { it + 1 }
    }

    fun setSearchQuery(topicId: String, query: String) {
        search.value = WordSearch(topicId, query)
    }

    fun clearSearch(topicId: String) = setSearchQuery(topicId, "")

    /** `null` shows every saved word. */
    fun setSavedTopicFilter(topicId: String?) {
        savedTopicFilter.value = topicId
    }

    fun setFavorite(wordId: String, isFavorite: Boolean) {
        viewModelScope.launch { repository.setFavorite(wordId, isFavorite) }
    }

    /** Reads one saved attempt; a Room error becomes [ResultLoad.Failed] instead of a crash. */
    suspend fun loadResult(attemptId: String): ResultLoad = try {
        val result = repository.getQuizAttemptResult(attemptId)
        ResultLoad.Done(result?.let { it to repository.getWordsByIds(it.wrongWordIds) })
    } catch (error: CancellationException) {
        throw error
    } catch (_: Exception) {
        ResultLoad.Failed(RESULT_ERROR_MESSAGE)
    }

    class Factory(private val repository: WordStepRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            LearningViewModel(repository, CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)) as T
    }

    private companion object {
        /** No word has this topic, so a search without a topic matches nothing. */
        const val NO_TOPIC = ""
    }
}

/**
 * Scoped to one quiz destination, so retrying a topic always starts a new attempt.
 *
 * **State:** [QuizSubmitter.state] (`Idle`, `Saving`, `Saved`, `Failed`) for the quiz screen. The
 * questions themselves come from [LearningViewModel] and `buildQuiz`.
 *
 * **Why StateFlow:** saving is a suspend call to Room, and the quiz route reads the state with
 * `collectAsStateWithLifecycle` the same way as every other screen.
 */
internal class QuizViewModel(repository: WordStepRepository) : ViewModel() {
    val submitter = QuizSubmitter(repository, viewModelScope)

    class Factory(private val repository: WordStepRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T = QuizViewModel(repository) as T
    }
}

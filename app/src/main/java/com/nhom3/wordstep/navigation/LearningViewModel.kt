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
import kotlinx.coroutines.CoroutineDispatcher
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
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal const val LOAD_ERROR_MESSAGE = "Không đọc được dữ liệu học trên máy. Hãy thử lại."
internal const val RESULT_ERROR_MESSAGE = "Không đọc được kết quả bài quiz. Hãy thử lại."

internal data class LearningUiState(
    val loading: Boolean = true,
    /** Message for the user when Room could not be read; screens show it with a "Thử lại" button. */
    val error: String? = null,
    val topics: List<Topic> = emptyList(),
    val words: List<Word> = emptyList(),
    val favoriteIds: Set<String> = emptySet(),
    val attempts: List<QuizAttemptSummary> = emptyList(),
    /** What the user typed in the search box on Home. */
    val searchQuery: String = "",
    /** Words of every topic that match [searchQuery], best match first; empty for a blank query. */
    val searchResults: List<Word> = emptyList(),
    /** Topic chosen in the saved words filter; `null` means "Tất cả". */
    val savedTopicFilter: String? = null,
    /** Every saved word. */
    val favoriteWords: List<Word> = emptyList(),
    /** Saved words after [savedTopicFilter]. */
    val filteredFavoriteWords: List<Word> = emptyList(),
    private val wordsByTopic: Map<String, List<Word>> = emptyMap(),
) {
    fun topic(id: String?) = topics.firstOrNull { it.id == id }
    fun wordsOf(topicId: String?) = wordsByTopic[topicId].orEmpty()
}

/** Result of reading one saved quiz attempt for the result screen. */
internal sealed interface ResultLoad {
    data object Loading : ResultLoad
    /** [value] is null when the attempt no longer exists. */
    data class Done(val value: Pair<QuizAttemptResult, List<Word>>?) : ResultLoad
    data class Failed(val message: String) : ResultLoad
}

/** Words prepared once for each change in Room, so a keystroke or a saved word does not redo it. */
private class WordLibrary(val words: List<Word>) {
    val byTopic = words.groupBy { it.topicId }
    val searchIndex = WordSearchIndex(words)
}

private sealed interface RoomData {
    data object Loading : RoomData
    data class Loaded(
        val topics: List<Topic>,
        val library: WordLibrary,
        val favoriteIds: Set<String>,
        val attempts: List<QuizAttemptSummary>,
    ) : RoomData
    data class Failed(val message: String) : RoomData
}

/**
 * Shared learning state for the whole navigation graph, scoped to the activity.
 *
 * **State:** topics, the words, saved word ids and quiz history read from Room, plus the
 * Home search query and the saved words topic filter. Filtering happens here with the pure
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
 * **Threads:** grouping and searching run on [workDispatcher], so typing in the search box stays
 * smooth when the word list grows.
 *
 * **Errors:** a Room read that throws becomes [LearningUiState.error] instead of crashing the
 * app; [retry] subscribes to Room again.
 */
@OptIn(ExperimentalCoroutinesApi::class)
internal class LearningViewModel(
    private val repository: WordStepRepository,
    scope: CoroutineScope,
    workDispatcher: CoroutineDispatcher = Dispatchers.Default,
) : ViewModel(scope) {
    private val retryCount = MutableStateFlow(0)
    private val searchQuery = MutableStateFlow("")
    private val savedTopicFilter = MutableStateFlow<String?>(null)

    private val roomData: Flow<RoomData> = retryCount.flatMapLatest {
        combine(
            repository.observeTopics(),
            repository.observeWords().map { WordLibrary(it) },
            repository.observeFavoriteWordIds(),
            repository.observeQuizHistory(),
        ) { topics, library, favorites, attempts ->
            RoomData.Loaded(topics, library, favorites, attempts) as RoomData
        }
            .onStart { emit(RoomData.Loading) }
            .catch { error ->
                if (error is CancellationException) throw error
                emit(RoomData.Failed(LOAD_ERROR_MESSAGE))
            }
    }

    val state: StateFlow<LearningUiState> = combine(
        roomData,
        searchQuery,
        savedTopicFilter,
    ) { data, query, topicFilter ->
        when (data) {
            RoomData.Loading -> LearningUiState(loading = true, searchQuery = query, savedTopicFilter = topicFilter)
            is RoomData.Failed -> LearningUiState(
                loading = false,
                error = data.message,
                searchQuery = query,
                savedTopicFilter = topicFilter,
            )
            is RoomData.Loaded -> {
                val words = data.library.words
                val favorites = words.filter { it.id in data.favoriteIds }
                LearningUiState(
                    // Room emits empty lists until the first-run seed finishes.
                    loading = words.isEmpty() || data.topics.isEmpty(),
                    topics = data.topics,
                    words = words,
                    favoriteIds = data.favoriteIds,
                    attempts = data.attempts,
                    searchQuery = query,
                    searchResults = lookUpWords(data.library.searchIndex, query),
                    savedTopicFilter = topicFilter,
                    favoriteWords = favorites,
                    filteredFavoriteWords = filterByTopic(favorites, topicFilter),
                    wordsByTopic = data.library.byTopic,
                )
            }
        }
    }.flowOn(workDispatcher)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), LearningUiState())

    /** Subscribes to Room again after [LearningUiState.error]. */
    fun retry() {
        retryCount.update { it + 1 }
    }

    fun setSearchQuery(query: String) {
        searchQuery.value = query
    }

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

package com.nhom3.wordstep.navigation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.nhom3.wordstep.data.model.QuizAttemptResult
import com.nhom3.wordstep.data.model.QuizAttemptSummary
import com.nhom3.wordstep.data.model.Topic
import com.nhom3.wordstep.data.model.Word
import com.nhom3.wordstep.data.repository.WordStepRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

internal data class LearningUiState(
    val loading: Boolean = true,
    val topics: List<Topic> = emptyList(),
    val words: List<Word> = emptyList(),
    val favoriteIds: Set<String> = emptySet(),
    val attempts: List<QuizAttemptSummary> = emptyList(),
) {
    fun topic(id: String?) = topics.firstOrNull { it.id == id }
    fun wordsOf(topicId: String?) = words.filter { it.topicId == topicId }
    val favoriteWords get() = words.filter { it.id in favoriteIds }
}

/** Shared learning data for the navigation graph; screens stay independent of the repository. */
@OptIn(ExperimentalCoroutinesApi::class)
internal class LearningViewModel(private val repository: WordStepRepository) : ViewModel() {
    private val topicsWithWords = repository.observeTopics().flatMapLatest { topics ->
        if (topics.isEmpty()) {
            flowOf(topics to emptyList<Word>())
        } else {
            combine(topics.map { repository.observeWordsByTopic(it.id) }) { lists ->
                topics to lists.flatMap { it }
            }
        }
    }

    val state: StateFlow<LearningUiState> = combine(
        topicsWithWords,
        repository.observeFavoriteWordIds(),
        repository.observeQuizHistory(),
    ) { (topics, words), favorites, attempts ->
        LearningUiState(words.isEmpty(), topics, words, favorites, attempts)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), LearningUiState())

    fun setFavorite(wordId: String, isFavorite: Boolean) {
        viewModelScope.launch { repository.setFavorite(wordId, isFavorite) }
    }

    /** Null when the attempt no longer exists. */
    suspend fun loadResult(attemptId: String): Pair<QuizAttemptResult, List<Word>>? {
        val result = repository.getQuizAttemptResult(attemptId) ?: return null
        return result to repository.getWordsByIds(result.wrongWordIds)
    }

    class Factory(private val repository: WordStepRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T = LearningViewModel(repository) as T
    }
}

/** Scoped to one quiz destination, so retrying a topic always starts a new attempt. */
internal class QuizViewModel(repository: WordStepRepository) : ViewModel() {
    val submitter = QuizSubmitter(repository, viewModelScope)

    class Factory(private val repository: WordStepRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T = QuizViewModel(repository) as T
    }
}

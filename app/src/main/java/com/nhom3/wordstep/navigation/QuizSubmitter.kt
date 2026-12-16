package com.nhom3.wordstep.navigation

import com.nhom3.wordstep.data.model.QuizSubmission
import com.nhom3.wordstep.data.repository.WordStepRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

internal sealed interface SubmitState {
    data object Idle : SubmitState
    data object Saving : SubmitState
    data class Saved(val attemptId: String) : SubmitState
    data object Failed : SubmitState
}

/** Saves one quiz attempt at most once; a failed save can be retried. */
internal class QuizSubmitter(
    private val repository: WordStepRepository,
    private val scope: CoroutineScope,
) {
    private val mutableState = MutableStateFlow<SubmitState>(SubmitState.Idle)
    val state: StateFlow<SubmitState> = mutableState.asStateFlow()

    fun submit(submission: QuizSubmission) {
        val current = mutableState.value
        if (current is SubmitState.Saving || current is SubmitState.Saved) return
        mutableState.value = SubmitState.Saving
        scope.launch {
            mutableState.value = repository.submitQuiz(submission).fold(
                onSuccess = { SubmitState.Saved(it.attemptId) },
                onFailure = { SubmitState.Failed },
            )
        }
    }
}

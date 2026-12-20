package com.nhom3.wordstep.navigation

import com.nhom3.wordstep.data.model.QuizSubmission
import com.nhom3.wordstep.data.repository.WordStepRepository
import kotlinx.coroutines.CancellationException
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

/**
 * Saves one quiz attempt at most once; a failed save can be retried.
 *
 * The repository validates the submission (5 different words of the topic) and returns
 * `Result.failure` instead of throwing, so an invalid or unsaved attempt ends in [SubmitState.Failed]
 * and the quiz screen shows a message with a "Thử nộp lại" button.
 */
internal class QuizSubmitter(
    private val repository: WordStepRepository,
    private val scope: CoroutineScope,
) {
    private val mutableState = MutableStateFlow<SubmitState>(SubmitState.Idle)
    val state: StateFlow<SubmitState> = mutableState.asStateFlow()

    private var lastSubmission: QuizSubmission? = null

    fun submit(submission: QuizSubmission) {
        val current = mutableState.value
        if (current is SubmitState.Saving || current is SubmitState.Saved) return
        lastSubmission = submission
        mutableState.value = SubmitState.Saving
        scope.launch {
            val outcome = try {
                repository.submitQuiz(submission)
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                Result.failure(error)
            }
            mutableState.value = outcome.fold(
                onSuccess = { SubmitState.Saved(it.attemptId) },
                onFailure = { SubmitState.Failed },
            )
        }
    }

    /** Sends the last submission again after [SubmitState.Failed]. */
    fun retry() {
        if (mutableState.value != SubmitState.Failed) return
        lastSubmission?.let(::submit)
    }
}

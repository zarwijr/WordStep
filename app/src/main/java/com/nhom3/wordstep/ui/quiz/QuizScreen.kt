package com.nhom3.wordstep.ui.quiz

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.nhom3.wordstep.ui.ScreenHeader
import com.nhom3.wordstep.ui.WordStepCard
import com.nhom3.wordstep.ui.WordStepPrimaryButton
import com.nhom3.wordstep.ui.theme.WordStepSpacing

// Temporary UI types for this screen while the shared data contract is being agreed.
internal data class QuizOption(
    val optionId: String,
    val text: String,
)

internal data class QuizQuestion(
    val wordId: String,
    val prompt: String,
    val options: List<QuizOption>,
    val correctOptionId: String,
)

internal data class QuizSubmission(
    val topicId: String,
    val answers: List<QuizSubmittedAnswer>,
)

internal data class QuizSubmittedAnswer(
    val wordId: String,
    val selectedOptionId: String,
    val isCorrect: Boolean,
)

internal data class QuizProgress(
    val questionIndex: Int = 0,
    val selectedOptionIds: List<String> = emptyList(),
)

internal val QuizProgressSaver = listSaver<QuizProgress, Any>(
    save = { listOf(it.questionIndex) + it.selectedOptionIds },
    restore = { values ->
        QuizProgress(
            questionIndex = values.first() as Int,
            selectedOptionIds = values.drop(1).map { it as String },
        )
    },
)

internal fun List<QuizQuestion>.isValidQuiz(): Boolean =
    size == 5 && map { it.wordId }.toSet().size == size && all { question ->
        question.wordId.isNotBlank() && question.prompt.isNotBlank() &&
            question.options.size == 4 &&
            question.options.map { it.optionId }.distinct().size == 4 &&
            question.options.any { it.optionId == question.correctOptionId }
    }

/**
 * P4 quiz UI. It does not navigate or persist data; P1/P5 handle those through onSubmit.
 * The five questions must reference distinct words and have four options each.
 */
@Composable
internal fun QuizScreen(
    topicId: String,
    questions: List<QuizQuestion>,
    onBack: () -> Unit,
    onSubmit: (QuizSubmission) -> Unit,
) {
    if (!questions.isValidQuiz()) {
        ScreenHeader("Quiz", onBack)
        WordStepCard {
            Text("Chưa thể mở quiz", style = MaterialTheme.typography.titleLarge)
            Text("Bộ câu hỏi cần có 5 từ khác nhau. Mỗi câu có 4 lựa chọn riêng biệt và một đáp án đúng.")
        }
        return
    }

    // A different topic or question set starts a fresh attempt.
    key(topicId, questions) {
        QuizContent(topicId, questions, onBack, onSubmit)
    }
}

@Composable
private fun QuizContent(
    topicId: String,
    questions: List<QuizQuestion>,
    onBack: () -> Unit,
    onSubmit: (QuizSubmission) -> Unit,
) {
    var progress by rememberSaveable(stateSaver = QuizProgressSaver) { mutableStateOf(QuizProgress()) }
    val questionIndex = progress.questionIndex
    val question = questions[questionIndex]
    val selectedOptionId = progress.selectedOptionIds.getOrNull(questionIndex)
    val isCorrect = selectedOptionId == question.correctOptionId
    val scheme = MaterialTheme.colorScheme
    val isLastQuestion = questionIndex == questions.lastIndex

    Column(verticalArrangement = Arrangement.spacedBy(WordStepSpacing.regular)) {
        ScreenHeader("Quiz", onBack, "${questionIndex + 1}/${questions.size}", close = true)
        androidx.compose.material3.LinearProgressIndicator(
            progress = { (questionIndex + if (selectedOptionId != null) 1f else 0f) / questions.size },
            modifier = Modifier.fillMaxWidth(),
            trackColor = scheme.primaryContainer,
        )
        Text("Chọn đáp án đúng.", style = MaterialTheme.typography.headlineMedium)
        WordStepCard {
            Text(
                question.prompt,
                modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
                style = MaterialTheme.typography.displayMedium,
                textAlign = TextAlign.Center,
            )
        }

        question.options.forEach { option ->
            val isSelected = option.optionId == selectedOptionId
            val isRightAnswer = option.optionId == question.correctOptionId
            OutlinedCard(
                onClick = {
                    if (progress.questionIndex == questionIndex &&
                        progress.selectedOptionIds.size == questionIndex
                    ) {
                        progress = progress.copy(
                            selectedOptionIds = progress.selectedOptionIds + option.optionId,
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(
                    1.dp,
                    when {
                        isSelected && isCorrect -> scheme.primary
                        isSelected -> scheme.error
                        else -> scheme.outlineVariant
                    },
                ),
                colors = CardDefaults.outlinedCardColors(
                    containerColor = when {
                        selectedOptionId != null && isRightAnswer -> scheme.primaryContainer
                        isSelected -> scheme.errorContainer
                        else -> scheme.surface
                    },
                ),
            ) {
                Text(
                    text = option.text,
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    color = when {
                        selectedOptionId != null && isRightAnswer -> scheme.onPrimaryContainer
                        isSelected -> scheme.onErrorContainer
                        else -> scheme.onSurface
                    },
                )
            }
        }

        if (selectedOptionId != null) {
            Surface(
                modifier = Modifier.fillMaxWidth().semantics { liveRegion = LiveRegionMode.Polite },
                shape = MaterialTheme.shapes.medium,
                color = if (isCorrect) scheme.primaryContainer else scheme.errorContainer,
                contentColor = if (isCorrect) scheme.onPrimaryContainer else scheme.onErrorContainer,
            ) {
                Text(
                    if (isCorrect) "✓ Chính xác!" else "Chưa đúng. Đáp án: ${question.options.first { it.optionId == question.correctOptionId }.text}",
                    modifier = Modifier.padding(WordStepSpacing.regular),
                )
            }
        }

        WordStepPrimaryButton(
            label = when {
                selectedOptionId == null -> "Chọn một đáp án"
                isLastQuestion -> "Nộp bài"
                else -> "Câu tiếp theo"
            },
            enabled = selectedOptionId != null,
            onClick = {
                if (selectedOptionId != null && progress.questionIndex == questionIndex) {
                    if (!isLastQuestion) {
                        progress = progress.copy(questionIndex = questionIndex + 1)
                    } else {
                        val submission = QuizSubmission(
                            topicId = topicId,
                            answers = questions.mapIndexed { index, item ->
                                val selected = progress.selectedOptionIds[index]
                                QuizSubmittedAnswer(
                                    wordId = item.wordId,
                                    selectedOptionId = selected,
                                    isCorrect = selected == item.correctOptionId,
                                )
                            },
                        )
                        onSubmit(submission)
                    }
                }
            },
        )
    }
}

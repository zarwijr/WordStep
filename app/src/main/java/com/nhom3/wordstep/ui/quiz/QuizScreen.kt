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
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableIntStateOf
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

/**
 * P4 quiz UI. It does not navigate or persist data; P1/P5 handle those through onSubmit.
 * Each question must reference one word and contain four distinct options.
 */
@Composable
internal fun QuizScreen(
    topicId: String,
    questions: List<QuizQuestion>,
    onBack: () -> Unit,
    onSubmit: (QuizSubmission) -> Unit,
) {
    val validQuestions = questions.size == 5 && questions.all { question ->
        question.wordId.isNotBlank() && question.prompt.isNotBlank() &&
            question.options.size == 4 &&
            question.options.map { it.optionId }.distinct().size == 4 &&
            question.options.any { it.optionId == question.correctOptionId }
    }

    if (!validQuestions) {
        ScreenHeader("Quiz", onBack)
        WordStepCard {
            Text("Chưa thể mở quiz", style = MaterialTheme.typography.titleLarge)
            Text("Bộ câu hỏi cần có đúng 5 câu; mỗi câu có 4 lựa chọn riêng biệt và một đáp án đúng.")
        }
        return
    }

    var questionIndex by remember(topicId, questions) { mutableIntStateOf(0) }
    val selectedByWord = remember(topicId, questions) { mutableStateMapOf<String, String>() }
    val question = questions[questionIndex]
    val selectedOptionId = selectedByWord[question.wordId]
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
                    if (selectedOptionId == null) {
                        selectedByWord[question.wordId] = option.optionId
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
                if (selectedOptionId != null) {
                    if (!isLastQuestion) {
                        questionIndex++
                    } else {
                        val submission = QuizSubmission(
                            topicId = topicId,
                            answers = questions.map { item ->
                                val selected = selectedByWord.getValue(item.wordId)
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

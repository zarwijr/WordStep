package com.nhom3.wordstep.ui.quiz

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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

/** A stable identifier and its learner-visible label. */
data class QuizOption(
    val optionId: String,
    val text: String,
)

/** One question based on a distinct vocabulary word. */
data class QuizQuestion(
    val wordId: String,
    val prompt: String,
    val options: List<QuizOption>,
    val correctOptionId: String,
)

/** One answer as submitted by the learner. */
data class QuizSubmittedAnswer(
    val wordId: String,
    val selectedOptionId: String,
    val isCorrect: Boolean,
)

/** Payload passed to the owner of the quiz flow (P1/P5 integration). */
data class QuizSubmission(
    val topicId: String,
    val answers: List<QuizSubmittedAnswer>,
)

/**
 * P4 UI contract. This composable does not navigate or access Room.
 * The caller supplies five questions and handles the resulting submission.
 */
@Composable
fun QuizScreen(
    topicId: String,
    questions: List<QuizQuestion>,
    onBack: () -> Unit,
    onSubmit: (QuizSubmission) -> Unit,
) {
    val validationMessage = validateQuizQuestions(questions)
    if (validationMessage != null) {
        ScreenHeader("Quiz", onBack, close = true)
        WordStepCard {
            Text("Chưa thể bắt đầu quiz", style = MaterialTheme.typography.titleLarge)
            Text(validationMessage, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        return
    }

    var questionIndex by rememberSaveable(topicId) { mutableIntStateOf(0) }
    var selectedOptionIds by rememberSaveable(topicId) {
        mutableStateOf(List(questions.size) { "" })
    }

    val question = questions[questionIndex]
    val selectedOptionId = selectedOptionIds[questionIndex].ifBlank { null }
    val selectedOption = question.options.firstOrNull { it.optionId == selectedOptionId }
    val isCorrect = selectedOptionId != null && selectedOptionId == question.correctOptionId
    val correctOption = question.options.first { it.optionId == question.correctOptionId }
    val scheme = MaterialTheme.colorScheme

    Column(verticalArrangement = Arrangement.spacedBy(WordStepSpacing.regular)) {
        ScreenHeader("Kiểm tra từ vựng", onBack, "${questionIndex + 1}/${questions.size}", close = true)
        LinearProgressIndicator(
            progress = { (questionIndex + if (selectedOptionId != null) 1f else 0f) / questions.size },
            modifier = Modifier.fillMaxWidth().heightIn(min = 8.dp),
            trackColor = scheme.primaryContainer,
        )
        Text("CHỌN ĐÁP ÁN ĐÚNG", color = scheme.onSurfaceVariant,
            style = MaterialTheme.typography.labelLarge)
        WordStepCard(emphasized = true) {
            Text(question.prompt, modifier = Modifier.fillMaxWidth().padding(vertical = WordStepSpacing.small),
                style = MaterialTheme.typography.headlineMedium, textAlign = TextAlign.Center)
        }

        question.options.forEach { option ->
            val isSelected = option.optionId == selectedOptionId
            val isCorrectOption = option.optionId == question.correctOptionId
            val containerColor = when {
                selectedOptionId == null -> scheme.surface
                isCorrectOption -> scheme.primaryContainer
                isSelected -> scheme.errorContainer
                else -> scheme.surface
            }
            val borderColor = when {
                selectedOptionId != null && isCorrectOption -> scheme.primary
                isSelected -> scheme.error
                else -> scheme.outlineVariant
            }
            OutlinedCard(
                onClick = {
                    if (selectedOptionId == null) {
                        selectedOptionIds = selectedOptionIds.toMutableList().also {
                            it[questionIndex] = option.optionId
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth().heightIn(min = WordStepSpacing.touch),
                enabled = selectedOptionId == null,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, borderColor),
                colors = CardDefaults.outlinedCardColors(containerColor = containerColor),
            ) {
                Text(
                    text = "${option.optionId}. ${option.text}" + if (isSelected) "  · Đã chọn" else "",
                    modifier = Modifier.fillMaxWidth().padding(WordStepSpacing.regular),
                    style = MaterialTheme.typography.bodyLarge,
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
                Column(Modifier.padding(WordStepSpacing.regular),
                    verticalArrangement = Arrangement.spacedBy(WordStepSpacing.small)) {
                    Text(if (isCorrect) "✓ Chính xác!" else "Chưa chính xác",
                        style = MaterialTheme.typography.titleMedium)
                    if (!isCorrect) Text("Đáp án đúng: ${correctOption.text}")
                }
            }
            WordStepPrimaryButton(
                label = if (questionIndex < questions.lastIndex) "Câu tiếp theo" else "Nộp bài",
                onClick = {
                    if (questionIndex < questions.lastIndex) {
                        questionIndex += 1
                    } else {
                        val answers = questions.mapIndexed { index, item ->
                            val chosenId = selectedOptionIds[index]
                            QuizSubmittedAnswer(
                                wordId = item.wordId,
                                selectedOptionId = chosenId,
                                isCorrect = chosenId == item.correctOptionId,
                            )
                        }
                        onSubmit(QuizSubmission(topicId = topicId, answers = answers))
                    }
                },
            )
        }
    }
}

/** Returns a user-facing reason when the supplied quiz does not meet the P4 contract. */
internal fun validateQuizQuestions(questions: List<QuizQuestion>): String? {
    if (questions.size != 5) return "Bài quiz cần có đúng 5 câu hỏi."
    if (questions.any { it.wordId.isBlank() || it.prompt.isBlank() }) {
        return "Mỗi câu hỏi cần có mã từ và nội dung không được để trống."
    }
    if (questions.map { it.wordId }.distinct().size != questions.size) {
        return "Mỗi câu hỏi phải dựa trên một từ khác nhau."
    }
    for (question in questions) {
        if (question.options.size != 4) return "Mỗi câu hỏi cần có đúng 4 lựa chọn."
        if (question.options.any { it.optionId.isBlank() || it.text.isBlank() }) {
            return "Mã và nội dung của lựa chọn không được để trống."
        }
        if (question.options.map { it.optionId }.distinct().size != 4) {
            return "Bốn lựa chọn trong mỗi câu phải có mã khác nhau."
        }
        if (question.options.none { it.optionId == question.correctOptionId }) {
            return "Đáp án đúng phải khớp với mã của một lựa chọn."
        }
    }
    return null
}

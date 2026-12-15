package com.nhom3.wordstep.ui.quiz

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import com.nhom3.wordstep.data.model.QuizSubmittedAnswer
import com.nhom3.wordstep.ui.ScreenHeader
import com.nhom3.wordstep.ui.WordStepCard
import com.nhom3.wordstep.ui.WordStepPrimaryButton
import com.nhom3.wordstep.ui.theme.WordStepSpacing

/**
 * Small presentation model for the words shown in the review section.
 *
 * P1 can map the persisted Word records returned by P5 into this UI model.
 * This keeps the quiz UI independent from Room entities.
 */
data class QuizReviewWord(
    val wordId: String,
    val english: String,
    val vietnamese: String,
)

/**
 * Result screen only renders data and invokes callbacks.
 * It does not navigate, access Room, or load words itself.
 */
@Composable
fun QuizResultScreen(
    correctCount: Int,
    totalQuestions: Int,
    wrongWords: List<QuizReviewWord>,
    onRetry: () -> Unit,
    onHome: () -> Unit,
) {
    val safeTotal = totalQuestions.coerceAtLeast(0)
    val safeCorrect = correctCount.coerceIn(0, safeTotal)
    val scoreText = "$safeCorrect/$safeTotal"
    val isPerfect = safeTotal > 0 && safeCorrect == safeTotal

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(WordStepSpacing.regular),
    ) {
        ScreenHeader("Kết quả", onHome)

        WordStepCard(emphasized = true) {
            Text(
                text = if (isPerfect) "Xuất sắc!" else "Hoàn thành bài quiz!",
                modifier = Modifier.fillMaxWidth(),
                style = MaterialTheme.typography.headlineMedium,
                textAlign = TextAlign.Center,
            )
            Text(
                text = "Mỗi từ là một bước tiến.",
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(WordStepSpacing.small),
        ) {
            WordStepCard(modifier = Modifier.weight(1f)) {
                Text(
                    text = scoreText,
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.displaySmall,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = "Câu đúng",
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center,
                )
            }
            WordStepCard(modifier = Modifier.weight(1f)) {
                Text(
                    text = wrongWords.size.toString(),
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.displaySmall,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = "Từ cần ôn",
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center,
                )
            }
        }

        Text("Từ cần ôn lại", style = MaterialTheme.typography.titleLarge)

        if (wrongWords.isEmpty()) {
            WordStepCard {
                Text(
                    text = "Bạn đã trả lời đúng tất cả. Tuyệt vời!",
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        } else {
            wrongWords.forEach { word ->
                WordStepCard {
                    Text(word.english, style = MaterialTheme.typography.titleMedium)
                    Text(
                        word.vietnamese,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        WordStepPrimaryButton(
            label = "Luyện lại",
            onClick = onRetry,
        )

        TextButton(
            onClick = onHome,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Về trang chủ")
        }
    }
}


/**
 * Pure scoring result used by the P4 unit test.
 * `isCorrect` is the submitted answer's correctness flag, calculated by QuizScreen
 * from selectedOptionId == correctOptionId.
 */
internal data class QuizScore(
    val correctCount: Int,
    val totalQuestions: Int,
    val wrongWordIds: List<String>,
)

internal fun calculateQuizScore(answers: List<QuizSubmittedAnswer>): QuizScore =
    QuizScore(
        correctCount = answers.count { it.isCorrect },
        totalQuestions = answers.size,
        wrongWordIds = answers.filterNot { it.isCorrect }.map { it.wordId },
    )

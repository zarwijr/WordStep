package com.nhom3.wordstep.ui.progress

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import com.nhom3.wordstep.data.model.QuizAttemptSummary
import com.nhom3.wordstep.data.model.Topic
import com.nhom3.wordstep.ui.ScreenHeader
import com.nhom3.wordstep.ui.WordStepCard
import com.nhom3.wordstep.ui.WordStepPrimaryButton
import com.nhom3.wordstep.ui.WordStepSecondaryButton
import com.nhom3.wordstep.ui.theme.WordStepSpacing
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ProgressScreen(
    topics: List<Topic>,
    attempts: List<QuizAttemptSummary>,
    favoriteCount: Int,
    totalWordsCount: Int,
    onStartTopic: (topicId: String) -> Unit,
    onBack: () -> Unit,
    onExploreTopics: () -> Unit,
) {
    val topicLookup = remember(topics) { topics.associateBy { it.id } }
    val latestAttempt = attempts.firstOrNull()
    val bestPercentage = remember(attempts) {
        attempts.maxOfOrNull { attempt ->
            if (attempt.totalQuestions > 0) (attempt.correctCount * 100) / attempt.totalQuestions else 0
        } ?: 0
    }
    val dateFormatter = remember { SimpleDateFormat("dd/MM HH:mm", Locale.getDefault()) }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(WordStepSpacing.regular),
    ) {
        ScreenHeader(
            title = "Tiến độ",
            onBack = onBack,
        )

        // Cùng chiều cao cho 3 thẻ thống kê (lỗi L04 phần 2 trong báo cáo kiểm thử P6).
        Row(
            modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Max),
            horizontalArrangement = Arrangement.spacedBy(WordStepSpacing.small),
        ) {
            WordStepCard(modifier = Modifier.weight(1f).fillMaxHeight(), emphasized = true) {
                Text(
                    text = attempts.size.toString(),
                    modifier = Modifier.fillMaxWidth(),
                    style = MaterialTheme.typography.displaySmall,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = "Lượt quiz",
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center,
                )
            }
            WordStepCard(modifier = Modifier.weight(1f).fillMaxHeight()) {
                Text(
                    text = "$bestPercentage%",
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.displaySmall,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = "Điểm cao nhất",
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center,
                )
            }
            WordStepCard(modifier = Modifier.weight(1f).fillMaxHeight()) {
                Text(
                    text = "$favoriteCount/$totalWordsCount",
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.headlineMedium,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = "Từ đã lưu",
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center,
                )
            }
        }

        if (latestAttempt != null) {
            val latestTopicTitle = topicLookup[latestAttempt.topicId]?.titleVi ?: latestAttempt.topicId
            WordStepCard {
                Text("Lượt quiz gần nhất", style = MaterialTheme.typography.titleMedium)
                Text(
                    "$latestTopicTitle: ${latestAttempt.correctCount}/${latestAttempt.totalQuestions} câu đúng",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }

        if (topics.isNotEmpty()) {
            Text("Theo chủ đề", style = MaterialTheme.typography.titleLarge)
            topics.forEach { topic ->
                val topicAttempts = attempts.filter { it.topicId == topic.id }
                val bestTopicRatio = topicAttempts.maxOfOrNull {
                    if (it.totalQuestions > 0) it.correctCount.toFloat() / it.totalQuestions else 0f
                } ?: 0f
                WordStepCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = if (topic.icon.isNotBlank()) "${topic.icon} ${topic.titleVi}" else topic.titleVi,
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Text(
                            text = "${topicAttempts.size} lượt",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    LinearProgressIndicator(
                        progress = { bestTopicRatio },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    WordStepSecondaryButton(
                        label = if (topicAttempts.isEmpty()) "Học chủ đề" else "Luyện lại",
                        onClick = { onStartTopic(topic.id) },
                    )
                }
            }
        }

        Text("Lịch sử làm bài", style = MaterialTheme.typography.titleLarge)
        if (attempts.isEmpty()) {
            WordStepCard {
                Text("Chưa có lượt quiz nào", style = MaterialTheme.typography.titleMedium)
                Text("Hoàn thành một bài quiz 5 câu để xem lịch sử và điểm số tại đây.")
            }
            WordStepPrimaryButton(
                label = "Bắt đầu học ngay",
                onClick = onExploreTopics,
            )
        } else {
            attempts.forEach { attempt ->
                val topicName = topicLookup[attempt.topicId]?.titleVi ?: attempt.topicId
                val percent = if (attempt.totalQuestions > 0) {
                    (attempt.correctCount * 100) / attempt.totalQuestions
                } else {
                    0
                }
                WordStepCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(topicName, style = MaterialTheme.typography.titleMedium)
                        Text(
                            "${attempt.correctCount}/${attempt.totalQuestions} ($percent%)",
                            color = MaterialTheme.colorScheme.primary,
                            style = MaterialTheme.typography.titleMedium,
                        )
                    }
                    Text(
                        text = dateFormatter.format(Date(attempt.completedAt)),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

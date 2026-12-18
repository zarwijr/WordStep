package com.nhom3.wordstep.ui.topics

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import com.nhom3.wordstep.data.content.TopicContent
import com.nhom3.wordstep.data.content.WordContent
import com.nhom3.wordstep.ui.ScreenHeader
import com.nhom3.wordstep.ui.WordStepCard
import com.nhom3.wordstep.ui.WordStepPrimaryButton
import com.nhom3.wordstep.ui.theme.WordStepSpacing

/** Pass null for an unknown topic. A mixed input list cannot leak other topics' words. */
@Composable
fun WordListScreen(
    topic: TopicContent?,
    words: List<WordContent>,
    onStartLearning: (topicId: String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val visibleWords = words.filter { it.topicId == topic?.id }
    // Switching topic resets scroll state even if the host reuses this composition.
    key(topic?.id) {
        LazyColumn(
            modifier = modifier.fillMaxSize(),
            state = rememberLazyListState(),
            contentPadding = PaddingValues(WordStepSpacing.screen),
            verticalArrangement = Arrangement.spacedBy(WordStepSpacing.regular),
        ) {
            item(key = "header") { ScreenHeader(topic?.titleVi ?: "Danh sách từ", onBack) }
            if (topic == null) {
                item(key = "missing") {
                    WordStepCard {
                        Text("Không tìm thấy chủ đề", style = MaterialTheme.typography.titleMedium)
                        Text("Hãy quay lại và chọn một chủ đề khác.")
                    }
                }
            } else {
                item(key = "summary") {
                    WordStepCard(emphasized = true) {
                        Text(topic.titleEn, style = MaterialTheme.typography.titleLarge)
                        Text("${visibleWords.size} từ vựng · Tiếng Anh – Tiếng Việt")
                        Text("Đọc nghĩa và ví dụ, rồi bắt đầu học với flashcard.")
                        WordStepPrimaryButton(
                            label = "Bắt đầu học",
                            onClick = { onStartLearning(topic.id) },
                            enabled = visibleWords.isNotEmpty(),
                        )
                    }
                }
                if (visibleWords.isEmpty()) {
                    item(key = "empty") {
                        WordStepCard {
                            Text("Chưa có từ vựng", style = MaterialTheme.typography.titleMedium)
                            Text("Chủ đề này chưa có từ để học. Hãy quay lại chọn chủ đề khác.")
                        }
                    }
                }
                items(visibleWords, key = { "word-${it.id}" }) { word ->
                    WordStepCard {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(WordStepSpacing.regular),
                        ) {
                            Text(
                                word.icon,
                                modifier = Modifier.clearAndSetSemantics { },
                                style = MaterialTheme.typography.headlineMedium,
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(WordStepSpacing.small),
                            ) {
                                Text(word.english, style = MaterialTheme.typography.titleLarge)
                                Text(word.vietnamese, style = MaterialTheme.typography.bodyLarge)
                            }
                        }
                        Text(
                            "Ví dụ: ${word.exampleSentence}",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                }
            }
        }
    }
}

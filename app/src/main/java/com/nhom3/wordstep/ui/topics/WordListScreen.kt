package com.nhom3.wordstep.ui.topics

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import com.nhom3.wordstep.data.content.TopicContent
import com.nhom3.wordstep.data.content.WordContent
import com.nhom3.wordstep.ui.ScreenHeader
import com.nhom3.wordstep.ui.WordStepCard
import com.nhom3.wordstep.ui.WordStepPrimaryButton
import com.nhom3.wordstep.ui.theme.WordStepSpacing

/**
 * Pass null for an unknown topic. A mixed input list cannot leak other topics' words.
 *
 * [words] is the list after the search box; [totalWordCount] is the size of the whole topic.
 * Filtering happens in `LearningViewModel`: this screen only shows [searchQuery] and reports edits
 * through [onSearchQueryChange]. Without that callback the search box is hidden (previews).
 */
@Composable
fun WordListScreen(
    topic: TopicContent?,
    words: List<WordContent>,
    onStartLearning: (topicId: String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    searchQuery: String = "",
    onSearchQueryChange: ((String) -> Unit)? = null,
    totalWordCount: Int? = null,
) {
    val visibleWords = words.filter { it.topicId == topic?.id }
    val wordCount = totalWordCount ?: visibleWords.size
    val searching = searchQuery.isNotBlank()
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
                        Text("$wordCount từ vựng · Tiếng Anh – Tiếng Việt")
                        Text("Đọc nghĩa và ví dụ, rồi bắt đầu học với flashcard.")
                        WordStepPrimaryButton(
                            label = "Bắt đầu học",
                            onClick = { onStartLearning(topic.id) },
                            enabled = wordCount > 0,
                        )
                    }
                }
                if (onSearchQueryChange != null && wordCount > 0) {
                    item(key = "search") {
                        WordSearchField(query = searchQuery, onQueryChange = onSearchQueryChange)
                    }
                }
                if (searching && visibleWords.isEmpty()) {
                    item(key = "no-match") {
                        WordStepCard {
                            Text("Không tìm thấy từ phù hợp", style = MaterialTheme.typography.titleMedium)
                            Text("Thử từ khóa khác bằng tiếng Anh hoặc tiếng Việt, hoặc xóa ô tìm kiếm.")
                        }
                    }
                } else if (visibleWords.isEmpty()) {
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

@Composable
private fun WordSearchField(query: String, onQueryChange: (String) -> Unit) {
    val focusManager = LocalFocusManager.current
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = Modifier.fillMaxWidth(),
        label = { Text("Tìm từ") },
        placeholder = { Text("Tiếng Anh hoặc tiếng Việt") },
        singleLine = true,
        shape = MaterialTheme.shapes.medium,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
        trailingIcon = if (query.isEmpty()) null else {
            {
                IconButton(
                    onClick = { onQueryChange("") },
                    modifier = Modifier.semantics { contentDescription = "Xóa ô tìm kiếm" },
                ) {
                    Text("×", style = MaterialTheme.typography.titleLarge)
                }
            }
        },
    )
}

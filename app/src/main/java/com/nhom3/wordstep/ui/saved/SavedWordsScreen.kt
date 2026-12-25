package com.nhom3.wordstep.ui.saved

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.nhom3.wordstep.data.model.Topic
import com.nhom3.wordstep.data.model.Word
import com.nhom3.wordstep.ui.ScreenHeader
import com.nhom3.wordstep.ui.WordStepCard
import com.nhom3.wordstep.ui.WordStepPrimaryButton
import com.nhom3.wordstep.ui.WordStepSecondaryButton
import com.nhom3.wordstep.ui.theme.WordStepSpacing

/**
 * [favoriteWords] is already filtered by [selectedTopicId] in `LearningViewModel`;
 * [totalSavedCount] counts every saved word. `null` in [selectedTopicId] means "Tất cả".
 */
@Composable
fun SavedWordsScreen(
    favoriteWords: List<Word>,
    onRemoveFavorite: (wordId: String) -> Unit,
    onOpenTopic: (topicId: String) -> Unit,
    onBack: () -> Unit,
    onExploreTopics: () -> Unit,
    topics: List<Topic> = emptyList(),
    selectedTopicId: String? = null,
    onSelectTopic: (topicId: String?) -> Unit = {},
    totalSavedCount: Int = favoriteWords.size,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(WordStepSpacing.screen),
        verticalArrangement = Arrangement.spacedBy(WordStepSpacing.regular),
    ) {
        item(key = "header") {
            ScreenHeader(
                title = "Từ đã lưu",
                onBack = onBack,
                counter = if (totalSavedCount > 0) "$totalSavedCount từ" else null,
            )
        }

        if (totalSavedCount > 0 && topics.isNotEmpty()) {
            item(key = "filter") { TopicFilterRow(topics, selectedTopicId, onSelectTopic) }
        }

        if (totalSavedCount > 0 && favoriteWords.isEmpty()) {
            item(key = "empty-topic") {
                WordStepCard {
                    Text("Chưa có từ đã lưu trong chủ đề này", style = MaterialTheme.typography.titleMedium)
                    Text("Chọn \"Tất cả\" để xem mọi từ đã lưu.")
                }
            }
        } else if (favoriteWords.isEmpty()) {
            item(key = "empty") {
                WordStepCard(emphasized = true) {
                    Text("Chưa có từ nào được lưu", style = MaterialTheme.typography.titleLarge)
                    Text(
                        "Khi học flashcard, bạn có thể bấm Yêu thích để lưu lại những từ cần ôn.",
                    )
                }
            }
            item(key = "explore") {
                WordStepPrimaryButton(
                    label = "Chọn chủ đề để học",
                    onClick = onExploreTopics,
                )
            }
        } else {
            // Only the cards on screen are composed, so a long list opens quickly.
            items(favoriteWords, key = { "word-${it.id}" }) { word ->
                SavedWordCard(word, onRemoveFavorite, onOpenTopic)
            }
        }
    }
}

@Composable
private fun SavedWordCard(
    word: Word,
    onRemoveFavorite: (wordId: String) -> Unit,
    onOpenTopic: (topicId: String) -> Unit,
) {
    WordStepCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = if (word.icon.isNotBlank()) "${word.icon} ${word.english}" else word.english,
                style = MaterialTheme.typography.titleLarge,
            )
            Text(
                text = word.vietnamese,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        if (word.exampleSentence.isNotBlank()) {
            Text(
                text = word.exampleSentence,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(WordStepSpacing.small),
        ) {
            WordStepSecondaryButton(
                label = "Bỏ lưu",
                onClick = { onRemoveFavorite(word.id) },
            )
            WordStepSecondaryButton(
                label = "Ôn chủ đề",
                onClick = { onOpenTopic(word.topicId) },
            )
        }
    }
}

@Composable
private fun TopicFilterRow(
    topics: List<Topic>,
    selectedTopicId: String?,
    onSelectTopic: (String?) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(WordStepSpacing.small),
    ) {
        TopicChip("Tất cả", selectedTopicId == null) { onSelectTopic(null) }
        topics.forEach { topic ->
            TopicChip(topic.titleVi, selectedTopicId == topic.id) { onSelectTopic(topic.id) }
        }
    }
}

@Composable
private fun TopicChip(label: String, selected: Boolean, onClick: () -> Unit) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label) },
        modifier = Modifier.heightIn(min = WordStepSpacing.touch),
        leadingIcon = if (selected) {
            { Text("✓") }
        } else {
            null
        },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
            selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
        ),
    )
}

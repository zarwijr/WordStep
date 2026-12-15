package com.nhom3.wordstep.ui.saved

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.nhom3.wordstep.data.model.Word
import com.nhom3.wordstep.ui.ScreenHeader
import com.nhom3.wordstep.ui.WordStepCard
import com.nhom3.wordstep.ui.WordStepPrimaryButton
import com.nhom3.wordstep.ui.WordStepSecondaryButton
import com.nhom3.wordstep.ui.theme.WordStepSpacing

@Composable
fun SavedWordsScreen(
    favoriteWords: List<Word>,
    onRemoveFavorite: (wordId: String) -> Unit,
    onOpenTopic: (topicId: String) -> Unit,
    onBack: () -> Unit,
    onExploreTopics: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(WordStepSpacing.regular),
    ) {
        ScreenHeader(
            title = "Từ đã lưu",
            onBack = onBack,
            counter = if (favoriteWords.isNotEmpty()) "${favoriteWords.size} từ" else null,
        )

        if (favoriteWords.isEmpty()) {
            WordStepCard(emphasized = true) {
                Text("Chưa có từ nào được lưu", style = MaterialTheme.typography.titleLarge)
                Text(
                    "Khi học flashcard hoặc xem danh sách từ, bạn có thể bấm Yêu thích để lưu lại những từ cần ôn.",
                )
            }
            WordStepPrimaryButton(
                label = "Chọn chủ đề để học",
                onClick = onExploreTopics,
            )
        } else {
            favoriteWords.forEach { word ->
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
        }
    }
}

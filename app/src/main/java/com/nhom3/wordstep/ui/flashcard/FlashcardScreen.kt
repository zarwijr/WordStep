package com.nhom3.wordstep.ui.flashcard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.nhom3.wordstep.ui.LessonProgress
import com.nhom3.wordstep.ui.SampleWord
import com.nhom3.wordstep.ui.ScreenHeader
import com.nhom3.wordstep.ui.WordStepCard
import com.nhom3.wordstep.ui.WordStepPrimaryButton
import com.nhom3.wordstep.ui.theme.WordStepSpacing

internal fun nextCardIndex(currentIndex: Int, totalCount: Int): Int {
    if (totalCount <= 0) return 0
    return (currentIndex + 1).coerceAtMost(totalCount - 1)
}

internal fun previousCardIndex(currentIndex: Int): Int {
    return (currentIndex - 1).coerceAtLeast(0)
}

@Composable
internal fun FlashcardScreen(
    topicId: String,
    topicTitle: String,
    words: List<SampleWord>,
    favoriteWordIds: Set<String> = emptySet(),
    onToggleFavorite: (wordId: String, isFavorite: Boolean) -> Unit = { _, _ -> },
    onStartQuiz: (topicId: String) -> Unit,
    onBack: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(WordStepSpacing.screen),
        verticalArrangement = Arrangement.spacedBy(WordStepSpacing.regular),
    ) {
        if (words.isEmpty()) {
            ScreenHeader(topicTitle, onBack)
            WordStepCard {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(WordStepSpacing.regular),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(WordStepSpacing.small),
                ) {
                    Text(
                        text = "Chủ đề này chưa có từ vựng để học.",
                        style = MaterialTheme.typography.titleMedium,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        text = "Vui lòng quay lại và chọn chủ đề khác.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                }
            }
            WordStepPrimaryButton("Quay lại", onBack)
            return@Column
        }

        var index by rememberSaveable(topicId) { mutableIntStateOf(0) }
        val safeIndex = index.coerceIn(0, words.lastIndex)
        var revealed by rememberSaveable(topicId, safeIndex) { mutableStateOf(false) }

        val word = words[safeIndex]
        val wordId = "$topicId-${word.english.lowercase().replace(" ", "-")}"
        var isFavorite by rememberSaveable(wordId, favoriteWordIds.contains(wordId)) {
            mutableStateOf(favoriteWordIds.contains(wordId))
        }

        ScreenHeader(topicTitle, onBack, "${safeIndex + 1}/${words.size}")
        LessonProgress((safeIndex + 1f) / words.size)

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "FLASHCARD",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            TextButton(
                onClick = {
                    val nextState = !isFavorite
                    isFavorite = nextState
                    onToggleFavorite(wordId, nextState)
                },
            ) {
                Text(
                    text = if (isFavorite) "♥ Đã yêu thích" else "♡ Yêu thích",
                    color = if (isFavorite) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                )
            }
        }

        WordStepCard(onClick = { revealed = !revealed }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 260.dp)
                    .padding(WordStepSpacing.regular),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
            ) {
                Text(word.art, style = MaterialTheme.typography.displayLarge)
                Text(
                    text = if (revealed) word.vietnamese else word.english,
                    style = MaterialTheme.typography.displayMedium,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = if (revealed) word.example else "Chạm thẻ hoặc bấm nút để xem nghĩa",
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = "↻",
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.titleLarge,
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(WordStepSpacing.small),
        ) {
            OutlinedButton(
                onClick = { index = previousCardIndex(safeIndex) },
                enabled = safeIndex > 0,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 50.dp),
                shape = RoundedCornerShape(14.dp),
            ) {
                Text("← Từ trước")
            }
            OutlinedButton(
                onClick = { revealed = !revealed },
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 50.dp),
                shape = RoundedCornerShape(14.dp),
            ) {
                Text(if (revealed) "Xem tiếng Anh" else "Xem nghĩa")
            }
        }

        if (safeIndex < words.lastIndex) {
            WordStepPrimaryButton("Từ tiếp theo →", {
                index = nextCardIndex(safeIndex, words.size)
            })
        } else {
            WordStepPrimaryButton("Làm Quiz chủ đề này", {
                onStartQuiz(topicId)
            })
        }
    }
}
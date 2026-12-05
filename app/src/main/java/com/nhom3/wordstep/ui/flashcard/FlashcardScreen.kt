package com.nhom3.wordstep.ui.flashcard

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.nhom3.wordstep.ui.LessonProgress
import com.nhom3.wordstep.ui.SampleWord
import com.nhom3.wordstep.ui.ScreenHeader
import com.nhom3.wordstep.ui.WordStepCard
import com.nhom3.wordstep.ui.WordStepPrimaryButton
import com.nhom3.wordstep.ui.theme.WordStepSpacing

@Composable
internal fun FlashcardScreen(
    topicId: String,
    topicTitle: String,
    words: List<SampleWord>,
    favoriteWordIds: Set<String> = emptySet(),
    onToggleFavorite: (wordId: String, isFavorite: Boolean) -> Unit,
    onStartQuiz: (topicId: String) -> Unit,
    onBack: () -> Unit,
) {
    if (words.isEmpty()) {
        Scaffold(
            topBar = {
                ScreenHeader(
                    title = topicTitle,
                    onBack = onBack,
                )
            },
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(WordStepSpacing.screen),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Text(
                    text = "Chủ đề này chưa có từ vựng để học.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(16.dp))
                WordStepPrimaryButton(
                    label = "Quay lại",
                    onClick = onBack,
                )
            }
        }
        return
    }

    var currentIndex by rememberSaveable(topicId) { mutableIntStateOf(0) }
    val safeIndex = currentIndex.coerceIn(0, words.lastIndex)
    var revealed by rememberSaveable(topicId, safeIndex) { mutableStateOf(false) }

    val word = words[safeIndex]
    // TODO(P3): Thay sang word.id ngay khi P5 merge model Word vào main
    val wordId = "$topicId-${word.english.lowercase().replace(" ", "-")}"
    val isFavorite = wordId in favoriteWordIds
    val isLastCard = safeIndex == words.lastIndex

    Scaffold(
        topBar = {
            ScreenHeader(
                title = topicTitle,
                onBack = onBack,
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(WordStepSpacing.screen),
            verticalArrangement = Arrangement.spacedBy(WordStepSpacing.regular),
        ) {
            LessonProgress(
                progress = (safeIndex + 1f) / words.size.toFloat(),
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "FLASHCARD • ${safeIndex + 1}/${words.size}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                TextButton(
                    onClick = { onToggleFavorite(wordId, !isFavorite) },
                ) {
                    Text(
                        text = if (isFavorite) "♥ Đã yêu thích" else "♡ Yêu thích",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (isFavorite) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                    )
                }
            }

            WordStepCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clickable { revealed = !revealed },
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
                ) {
                    if (!revealed) {
                        Text(
                            text = word.english,
                            style = MaterialTheme.typography.displaySmall,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                        )
                        Text(
                            text = "Chạm thẻ hoặc bấm nút để xem nghĩa",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                        )
                        Text(
                            text = "↻",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    } else {
                        if (word.art.isNotBlank()) {
                            Text(
                                text = word.art,
                                style = MaterialTheme.typography.displayLarge,
                            )
                        }
                        Text(
                            text = word.vietnamese,
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            textAlign = TextAlign.Center,
                        )
                        if (word.example.isNotBlank()) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    text = "\"${word.example}\"",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontStyle = FontStyle.Italic,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(12.dp),
                                )
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                OutlinedButton(
                    onClick = { currentIndex = previousCardIndex(safeIndex) },
                    enabled = safeIndex > 0,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Text(text = "← Từ trước")
                }

                OutlinedButton(
                    onClick = { revealed = !revealed },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Text(text = if (revealed) "Ẩn nghĩa" else "Xem nghĩa")
                }
            }

            WordStepPrimaryButton(
                label = if (isLastCard) "Làm Quiz chủ đề này" else "Từ tiếp theo →",
                onClick = {
                    if (isLastCard) {
                        onStartQuiz(topicId)
                    } else {
                        currentIndex = nextCardIndex(safeIndex, words.size)
                    }
                },
            )
        }
    }
}

internal fun nextCardIndex(currentIndex: Int, totalCount: Int): Int {
    if (totalCount <= 0) return 0
    return (currentIndex + 1).coerceAtMost(totalCount - 1)
}

internal fun previousCardIndex(currentIndex: Int): Int {
    return (currentIndex - 1).coerceAtLeast(0)
}
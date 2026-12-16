package com.nhom3.wordstep.ui.flashcard

import androidx.compose.foundation.clickable
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Box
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
import com.nhom3.wordstep.data.model.Word
import com.nhom3.wordstep.ui.LessonProgress
import com.nhom3.wordstep.ui.ScreenHeader
import com.nhom3.wordstep.ui.WordStepCard
import com.nhom3.wordstep.ui.WordStepPrimaryButton
import com.nhom3.wordstep.ui.theme.WordStepSpacing

@Composable
fun FlashcardScreen(
    topicId: String,
    topicTitle: String,
    words: List<Word>,
    favoriteWordIds: Set<String> = emptySet(),
    onToggleFavorite: (wordId: String, isFavorite: Boolean) -> Unit,
    onStartQuiz: (topicId: String) -> Unit,
    onBack: () -> Unit,
) {
    if (words.isEmpty()) {
        Scaffold(
            topBar = {
                Box(Modifier.padding(horizontal = WordStepSpacing.screen)) {
                    ScreenHeader(title = topicTitle, onBack = onBack)
                }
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
    val isFavorite = word.id in favoriteWordIds
    val isLastCard = safeIndex == words.lastIndex

    Scaffold(
        topBar = {
            Box(Modifier.padding(horizontal = WordStepSpacing.screen)) {
                ScreenHeader(title = topicTitle, onBack = onBack)
            }
        },
    ) { innerPadding ->
        // Màn hình thấp (xoay ngang): cả trang cuộn được, thẻ giữ chiều cao tối thiểu để không cắt ví dụ.
        BoxWithConstraints(Modifier.fillMaxSize().padding(innerPadding)) {
        val cardMinHeight = (maxHeight - 264.dp).coerceAtLeast(280.dp)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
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
                    onClick = { onToggleFavorite(word.id, !isFavorite) },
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
                    .heightIn(min = cardMinHeight)
                    .clickable { revealed = !revealed },
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = cardMinHeight - 32.dp)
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
                        if (word.icon.isNotBlank()) {
                            Text(
                                text = word.icon,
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
                        if (word.exampleSentence.isNotBlank()) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Text(
                                        text = "\"${word.exampleSentence}\"",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontStyle = FontStyle.Italic,
                                        textAlign = TextAlign.Center,
                                    )
                                    if (word.exampleVi.isNotBlank()) {
                                        Text(
                                            text = word.exampleVi,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            textAlign = TextAlign.Center,
                                        )
                                    }
                                }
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
}

internal fun nextCardIndex(currentIndex: Int, totalCount: Int): Int {
    if (totalCount <= 0) return 0
    return (currentIndex + 1).coerceAtMost(totalCount - 1)
}

internal fun previousCardIndex(currentIndex: Int): Int {
    return (currentIndex - 1).coerceAtLeast(0)
}
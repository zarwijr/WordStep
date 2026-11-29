package com.nhom3.wordstep.ui

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import com.nhom3.wordstep.ui.theme.WordStepSpacing

internal data class SampleWord(val english: String, val vietnamese: String, val example: String)

@Composable
internal fun WordListPreview(word: SampleWord, onNext: () -> Unit) {
    Text("Từ mẫu")
    WordStepCard {
        Text(word.english, style = MaterialTheme.typography.titleLarge)
        Text(word.vietnamese)
        Text(word.example, style = MaterialTheme.typography.bodyMedium)
    }
    WordStepPrimaryButton("Học flashcard", onNext)
}

@Composable
internal fun FlashcardPreview(word: SampleWord, onNext: () -> Unit) {
    var revealed by rememberSaveable(word.english) { mutableStateOf(false) }
    Text("Thẻ mẫu · 1/1")
    WordStepCard(onClick = { revealed = !revealed }, emphasized = true) {
        Text(if (revealed) word.vietnamese else word.english, style = MaterialTheme.typography.headlineLarge)
        Text(if (revealed) word.example else "Chạm thẻ để xem nghĩa")
    }
    WordStepSecondaryButton(if (revealed) "Xem từ tiếng Anh" else "Xem nghĩa") { revealed = !revealed }
    WordStepPrimaryButton("Làm câu hỏi mẫu", onNext)
}

@Composable
internal fun QuizPreview(word: SampleWord, answers: List<String>, onNext: (Boolean) -> Unit) {
    var selected by rememberSaveable(word.english) { mutableStateOf<String?>(null) }
    val correct = selected == word.vietnamese
    Text("Câu hỏi mẫu · 1/1")
    LinearProgressIndicator(progress = { if (selected == null) 0f else 1f },
        modifier = Modifier.fillMaxWidth())
    Text("Từ “${word.english}” nghĩa là gì?", style = MaterialTheme.typography.titleLarge)
    answers.forEach { answer ->
        WordStepCard(onClick = if (selected == null) ({ selected = answer }) else null,
            emphasized = answer == selected && correct) {
            Text(if (answer == selected) "Đã chọn: $answer" else answer)
        }
    }
    if (selected != null) {
        val colors = MaterialTheme.colorScheme
        Surface(
            modifier = Modifier.fillMaxWidth().semantics { liveRegion = LiveRegionMode.Polite },
            shape = MaterialTheme.shapes.medium,
            color = if (correct) colors.primaryContainer else colors.errorContainer,
            contentColor = if (correct) colors.onPrimaryContainer else colors.onErrorContainer,
        ) {
            Text(if (correct) "✓ Đúng rồi!" else "Chưa đúng. Đáp án là “${word.vietnamese}”.",
                Modifier.padding(WordStepSpacing.regular))
        }
    }
    WordStepPrimaryButton("Xem kết quả mẫu", { onNext(correct) }, enabled = selected != null)
}

@Composable
internal fun ResultPreview(correct: Boolean?, onRetry: () -> Unit, onTopics: () -> Unit) {
    WordStepCard(emphasized = true) {
        Text("Kết quả mẫu", style = MaterialTheme.typography.titleLarge)
        Text(when (correct) {
            true -> "1/1 câu đúng"
            false -> "0/1 câu đúng"
            null -> "Chưa có câu trả lời"
        }, style = MaterialTheme.typography.headlineMedium)
        if (correct == false) Text("Ôn lại thẻ để ghi nhớ nghĩa của từ.")
    }
    WordStepPrimaryButton("Về danh sách chủ đề", onTopics)
    WordStepSecondaryButton("Ôn lại thẻ mẫu", onRetry)
}

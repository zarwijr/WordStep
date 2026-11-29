package com.nhom3.wordstep.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.nhom3.wordstep.R
import com.nhom3.wordstep.ui.theme.WordStepSpacing

internal data class SampleWord(val english: String, val vietnamese: String, val example: String, val art: String)

@Composable
internal fun WordListPreview(words: List<SampleWord>, onNext: () -> Unit) {
    words.forEach { word ->
        WordStepCard {
            Text("${word.art}  ${word.english}", style = MaterialTheme.typography.titleLarge)
            Text(word.vietnamese)
        }
    }
    WordStepPrimaryButton("Học flashcard", onNext)
}

@Composable
internal fun LessonProgress(progress: Float) {
    LinearProgressIndicator(
        progress = { progress },
        modifier = Modifier.fillMaxWidth().height(9.dp),
        trackColor = MaterialTheme.colorScheme.primaryContainer,
    )
}

@Composable
internal fun FlashcardPreview(title: String, words: List<SampleWord>, onBack: () -> Unit, onNext: () -> Unit) {
    var index by rememberSaveable(title) { mutableIntStateOf(0) }
    var revealed by rememberSaveable(title, index) { mutableStateOf(false) }
    val word = words[index]
    ScreenHeader(title, onBack, "${index + 1}/${words.size}")
    LessonProgress((index + 1f) / words.size)
    Text("FLASHCARD", Modifier.fillMaxWidth(), textAlign = TextAlign.Center,
        style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
    WordStepCard(onClick = { revealed = !revealed }) {
        Column(
            Modifier.fillMaxWidth().heightIn(min = 260.dp).padding(WordStepSpacing.regular),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        ) {
            Text(word.art, style = MaterialTheme.typography.displayLarge)
            Text(if (revealed) word.vietnamese else word.english,
                style = MaterialTheme.typography.displayMedium, textAlign = TextAlign.Center)
            Text(if (revealed) word.example else "Chạm để xem nghĩa", textAlign = TextAlign.Center)
            Text("↻", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.titleLarge)
        }
    }
    WordStepPrimaryButton(if (index < words.lastIndex) "Từ tiếp theo" else "Làm câu hỏi mẫu", {
        if (index < words.lastIndex) index++ else onNext()
    })
}

@Composable
internal fun QuizPreview(word: SampleWord, answers: List<String>, onBack: () -> Unit, onNext: (Boolean) -> Unit) {
    var selected by rememberSaveable(word.english) { mutableStateOf<String?>(null) }
    val correct = selected == word.vietnamese
    val scheme = MaterialTheme.colorScheme
    ScreenHeader("Quiz nhanh", onBack, "1/1", close = true)
    LessonProgress(if (selected == null) 0f else 1f)
    Text("Chọn nghĩa đúng.", style = MaterialTheme.typography.headlineMedium)
    WordStepCard {
        Text(word.english, Modifier.fillMaxWidth().padding(vertical = 6.dp),
            style = MaterialTheme.typography.displayMedium, textAlign = TextAlign.Center)
    }
    answers.forEach { answer ->
        val isSelected = answer == selected
        OutlinedCard(
            onClick = { if (selected == null) selected = answer },
            modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, if (isSelected) scheme.primary else scheme.outlineVariant),
            colors = CardDefaults.outlinedCardColors(
                containerColor = when {
                    isSelected && correct -> scheme.primaryContainer
                    isSelected -> scheme.errorContainer
                    else -> scheme.surface
                },
            ),
        ) {
            Text(if (isSelected) "Đã chọn: $answer" else answer, Modifier.padding(16.dp))
        }
    }
    if (selected != null) {
        Surface(
            modifier = Modifier.fillMaxWidth().semantics { liveRegion = LiveRegionMode.Polite },
            shape = MaterialTheme.shapes.medium,
            color = if (correct) scheme.primaryContainer else scheme.errorContainer,
            contentColor = if (correct) scheme.onPrimaryContainer else scheme.onErrorContainer,
        ) {
            Text(if (correct) "✓ Đúng rồi!" else "Chưa đúng. Đáp án: ${word.vietnamese}.",
                Modifier.padding(WordStepSpacing.regular))
        }
        WordStepPrimaryButton("Xem kết quả", { onNext(correct) })
    }
}

@Composable
internal fun ResultPreview(correct: Boolean?, onRetry: () -> Unit, onHome: () -> Unit) {
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(WordStepSpacing.regular)) {
        Image(painterResource(R.drawable.wordstep_complete), null, Modifier.size(112.dp))
        Text(if (correct == null) "Chưa có kết quả" else "Hoàn thành bài học!",
            style = MaterialTheme.typography.displaySmall, textAlign = TextAlign.Center)
        Text("Mỗi từ là một bước tiến.", textAlign = TextAlign.Center)
    }
    Row(horizontalArrangement = Arrangement.spacedBy(WordStepSpacing.small)) {
        ResultStat(when (correct) { true -> "1/1"; false -> "0/1"; null -> "—" },
            "Câu đúng", Modifier.weight(1f))
        ResultStat(when (correct) { true -> "0"; false -> "1"; null -> "—" },
            "Từ cần ôn", Modifier.weight(1f))
    }
    WordStepPrimaryButton("Luyện lại", onRetry)
    TextButton(onClick = onHome, modifier = Modifier.fillMaxWidth()) { Text("Về trang chủ") }
}

@Composable
private fun ResultStat(value: String, label: String, modifier: Modifier) {
    WordStepCard(modifier) {
        Text(value, Modifier.fillMaxWidth(), color = MaterialTheme.colorScheme.primary,
            style = MaterialTheme.typography.displaySmall, textAlign = TextAlign.Center)
        Text(label, Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
    }
}

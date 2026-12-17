package com.nhom3.wordstep.ui.topics

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.nhom3.wordstep.data.content.VocabularyCatalog
import com.nhom3.wordstep.ui.theme.WordStepTheme

// Debug-only entry points: no production routes or shared models are changed.
@Composable
private fun PreviewSurface(content: @Composable () -> Unit) {
    WordStepTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background,
        ) {
            content()
        }
    }
}

@Preview(name = "Chủ đề", group = "01 · Chủ đề", widthDp = 390, heightDp = 844)
@Preview(name = "Màn hình hẹp", group = "01 · Chủ đề", widthDp = 320, heightDp = 640)
@Preview(name = "Chữ lớn", group = "01 · Chủ đề", widthDp = 390, heightDp = 844, fontScale = 1.5f)
@Composable
private fun TopicsScreenPreview() {
    PreviewSurface {
        TopicsScreen(
            topics = VocabularyCatalog.topics,
            onTopicSelected = {},
            onBack = {},
        )
    }
}

@Preview(name = "Đồ ăn và thức uống", group = "02 · Danh sách từ", widthDp = 390, heightDp = 844)
@Preview(name = "Chữ lớn", group = "02 · Danh sách từ", widthDp = 390, heightDp = 844, fontScale = 1.5f)
@Preview(name = "Màn hình ngang", group = "02 · Danh sách từ", widthDp = 844, heightDp = 390)
@Composable
private fun FoodWordsPreview() {
    TopicWordsPreview("food-drinks")
}

@Preview(name = "Đời sống hằng ngày", group = "02 · Danh sách từ", widthDp = 390, heightDp = 844)
@Composable
private fun DailyLifeWordsPreview() {
    TopicWordsPreview("daily-life")
}

@Preview(name = "Trường học và công việc", group = "02 · Danh sách từ", widthDp = 390, heightDp = 844)
@Composable
private fun SchoolWorkWordsPreview() {
    TopicWordsPreview("school-work")
}

@Composable
private fun TopicWordsPreview(topicId: String) {
    PreviewSurface {
        WordListScreen(
            topic = VocabularyCatalog.topics.first { it.id == topicId },
            words = VocabularyCatalog.wordsForTopic(topicId),
            onStartLearning = {},
            onBack = {},
        )
    }
}

@Preview(name = "Chưa có chủ đề", group = "03 · Trạng thái rỗng", widthDp = 390, heightDp = 844)
@Composable
private fun EmptyTopicsPreview() {
    PreviewSurface {
        TopicsScreen(topics = emptyList(), onTopicSelected = {}, onBack = {})
    }
}

@Preview(name = "Chủ đề chưa có từ", group = "03 · Trạng thái rỗng", widthDp = 390, heightDp = 844)
@Composable
private fun EmptyWordListPreview() {
    PreviewSurface {
        WordListScreen(
            topic = VocabularyCatalog.topics.first(),
            words = emptyList(),
            onStartLearning = {},
            onBack = {},
        )
    }
}

@Preview(name = "Không tìm thấy chủ đề", group = "03 · Trạng thái rỗng", widthDp = 390, heightDp = 844)
@Composable
private fun MissingTopicPreview() {
    PreviewSurface {
        WordListScreen(
            topic = null,
            words = VocabularyCatalog.words,
            onStartLearning = {},
            onBack = {},
        )
    }
}

/** Enable Interactive mode to select a topic, scroll words, go back and inspect the callback ID. */
@Preview(name = "Chọn chủ đề → Danh sách từ", group = "04 · Tương tác", widthDp = 390, heightDp = 844)
@Composable
private fun TopicsFlowPreview() {
    var selectedTopicId by rememberSaveable { mutableStateOf<String?>(null) }
    var learningTopicId by rememberSaveable { mutableStateOf<String?>(null) }
    val selectedTopic = VocabularyCatalog.topics.firstOrNull { it.id == selectedTopicId }

    PreviewSurface {
        if (selectedTopic == null) {
            TopicsScreen(
                topics = VocabularyCatalog.topics,
                onTopicSelected = { selectedTopicId = it },
                onBack = { selectedTopicId = null },
            )
        } else {
            WordListScreen(
                topic = selectedTopic,
                words = VocabularyCatalog.words,
                onStartLearning = { learningTopicId = it },
                onBack = { selectedTopicId = null },
            )
        }
        learningTopicId?.let { topicId ->
            AlertDialog(
                onDismissRequest = { learningTopicId = null },
                title = { Text("Callback bắt đầu học") },
                text = {
                    Text("topicId: $topicId\n\nĐây là preview P2. Flashcard sẽ do P1/P3 tích hợp.")
                },
                confirmButton = {
                    TextButton(onClick = { learningTopicId = null }) { Text("Đóng") }
                },
            )
        }
    }
}

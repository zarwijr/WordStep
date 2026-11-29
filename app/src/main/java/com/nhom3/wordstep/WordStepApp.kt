package com.nhom3.wordstep

import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.nhom3.wordstep.ui.FlashcardPreview
import com.nhom3.wordstep.ui.QuizPreview
import com.nhom3.wordstep.ui.ResultPreview
import com.nhom3.wordstep.ui.SampleWord
import com.nhom3.wordstep.ui.WordListPreview
import com.nhom3.wordstep.ui.WordStepCard
import com.nhom3.wordstep.ui.WordStepPrimaryButton
import com.nhom3.wordstep.ui.WordStepSecondaryButton
import com.nhom3.wordstep.ui.theme.WordStepSpacing

private data class Topic(val id: String, val title: String, val english: String, val word: SampleWord)

private val topics = listOf(
    Topic("daily-life", "Đời sống hằng ngày", "Daily Life", SampleWord("morning", "Buổi sáng", "I study English in the morning.")),
    Topic("school-work", "Trường học và công việc", "School & Work", SampleWord("notebook", "Vở ghi", "I write new words in my notebook.")),
    Topic("food-drinks", "Đồ ăn và thức uống", "Food & Drinks", SampleWord("water", "Nước", "I drink water every day.")),
)

private const val SAMPLE_RESULT = "sampleResult"

@Composable
internal fun WordStepApp() {
    val nav = rememberNavController()
    Scaffold(containerColor = MaterialTheme.colorScheme.background,
        contentColor = MaterialTheme.colorScheme.onBackground) { insets ->
        NavHost(nav, startDestination = "home", modifier = Modifier.padding(insets)) {
            composable("home") {
                Screen("WordStep") {
                    WordStepCard(emphasized = true) {
                        Row(verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(WordStepSpacing.small)) {
                            Text("Học một từ, tiến một bước.", Modifier.weight(1f),
                                style = MaterialTheme.typography.headlineMedium)
                            Image(painterResource(R.drawable.wordstep_icon_foreground), null, Modifier.size(76.dp))
                        }
                        Text("Chọn một chủ đề để luyện từ vựng tiếng Anh.")
                        WordStepPrimaryButton("Bắt đầu học", { nav.navigate("topics") })
                    }
                    Text("Ôn tập", style = MaterialTheme.typography.titleLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(WordStepSpacing.small)) {
                        WordStepCard(Modifier.weight(1f), onClick = { nav.navigate("saved") }) {
                            Text("Từ đã lưu")
                        }
                        WordStepCard(Modifier.weight(1f), onClick = { nav.navigate("progress") }) {
                            Text("Tiến độ")
                        }
                    }
                    WordStepSecondaryButton("Cài đặt nhắc học") { nav.navigate("settings") }
                }
            }
            composable("topics") {
                Screen("Chủ đề", onBack = { nav.popBackStack() }) {
                    Text("Bạn muốn học từ vựng về chủ đề nào?")
                    topics.forEach { topic ->
                        WordStepCard(onClick = { nav.navigate(topicRoute("words", topic.id)) }) {
                            Text(topic.title, style = MaterialTheme.typography.titleLarge)
                            Text(topic.english, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
            topicScreen("words") { id ->
                val topic = topics.firstOrNull { it.id == id }
                TopicScreen("Danh sách từ", topic, onBack = { nav.popBackStack() }) {
                    WordListPreview(it.word) { nav.navigate(topicRoute("flashcards", id)) }
                }
            }
            topicScreen("flashcards") { id ->
                val topic = topics.firstOrNull { it.id == id }
                TopicScreen("Flashcard", topic, onBack = { nav.popBackStack() }) {
                    FlashcardPreview(it.word) { nav.navigate(topicRoute("quiz", id)) }
                }
            }
            topicScreen("quiz") { id ->
                val topic = topics.firstOrNull { it.id == id }
                TopicScreen("Quiz", topic, onBack = { nav.popBackStack() }) {
                    QuizPreview(it.word, topics.map { item -> item.word.vietnamese }) { correct ->
                        nav.currentBackStackEntry?.savedStateHandle?.set(SAMPLE_RESULT, correct)
                        nav.navigate(topicRoute("result", id))
                    }
                }
            }
            topicScreen("result") { id ->
                val topic = topics.firstOrNull { it.id == id }
                TopicScreen("Kết quả", topic, onBack = { nav.popBackStack() }) {
                    ResultPreview(
                        correct = nav.previousBackStackEntry?.savedStateHandle?.get<Boolean>(SAMPLE_RESULT),
                        onRetry = { nav.popBackStack(topicRoute("flashcards", id), inclusive = false) },
                        onTopics = { nav.popBackStack("topics", inclusive = false) },
                    )
                }
            }
            listOf(
                Triple("saved", "Từ đã lưu", "Danh sách từ đã lưu sẽ xuất hiện khi tính năng này được tích hợp."),
                Triple("progress", "Tiến độ", "Kết quả học sẽ xuất hiện khi tính năng này được tích hợp."),
                Triple("settings", "Cài đặt nhắc học", "Tùy chọn nhắc học đang được phát triển."),
            ).forEach { (route, title, message) ->
                composable(route) {
                    Screen(title, onBack = { nav.popBackStack() }) {
                        WordStepCard { Text(message) }
                        WordStepPrimaryButton("Về trang chủ", { nav.popBackStack("home", inclusive = false) })
                    }
                }
            }
        }
    }
}

private fun topicRoute(screen: String, topicId: String): String = "$screen/${Uri.encode(topicId)}"

private fun NavGraphBuilder.topicScreen(screen: String, content: @Composable (String) -> Unit) {
    composable("$screen/{topicId}", arguments = listOf(navArgument("topicId") { type = NavType.StringType })) {
        content(requireNotNull(it.arguments?.getString("topicId")))
    }
}

@Composable
private fun TopicScreen(title: String, topic: Topic?, onBack: () -> Unit, content: @Composable (Topic) -> Unit) {
    Screen(title, onBack) {
        if (topic == null) {
            WordStepCard { Text("Chủ đề này hiện chưa có dữ liệu.") }
        } else {
            Text(topic.title, style = MaterialTheme.typography.titleLarge)
            content(topic)
        }
    }
}

@Composable
private fun Screen(title: String, onBack: (() -> Unit)? = null, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(WordStepSpacing.screen),
        verticalArrangement = Arrangement.spacedBy(WordStepSpacing.regular),
    ) {
        if (onBack != null) WordStepSecondaryButton("Quay lại", onBack)
        Text(title, Modifier.semantics { heading() }, style = MaterialTheme.typography.headlineLarge)
        content()
    }
}

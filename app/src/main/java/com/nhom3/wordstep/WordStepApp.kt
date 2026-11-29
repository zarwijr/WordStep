package com.nhom3.wordstep

import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument

private val sampleTopics = listOf(
    "daily-life" to "Đời sống hằng ngày",
    "school-work" to "Trường học và công việc",
    "food-drinks" to "Đồ ăn và thức uống",
)

@Composable
internal fun WordStepApp() {
    val nav = rememberNavController()
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentColor = MaterialTheme.colorScheme.onBackground,
    ) { insets ->
        NavHost(nav, startDestination = "home", modifier = Modifier.padding(insets)) {
            composable("home") {
                Screen("WordStep") {
                    Text("Học từ vựng tiếng Anh theo chủ đề")
                    Button(onClick = { nav.navigate("topics") }) { Text("Chọn chủ đề") }
                    FilledTonalButton(onClick = { nav.navigate("saved") }) { Text("Từ đã lưu") }
                    FilledTonalButton(onClick = { nav.navigate("progress") }) { Text("Tiến độ") }
                    FilledTonalButton(onClick = { nav.navigate("settings") }) { Text("Cài đặt nhắc học") }
                }
            }
            composable("topics") {
                Screen("Chủ đề", onBack = { nav.popBackStack() }) {
                    sampleTopics.forEach { (id, title) ->
                        Card(
                            onClick = { nav.navigate(topicRoute("words", id)) },
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surface,
                                contentColor = MaterialTheme.colorScheme.onSurface,
                            ),
                        ) {
                            Text(title, modifier = Modifier.padding(16.dp))
                        }
                    }
                }
            }
            topicScreen("words") { topicId ->
                LearningPlaceholder("Danh sách từ", topicId, "Học flashcard",
                    onBack = { nav.popBackStack() },
                    onNext = { nav.navigate(topicRoute("flashcards", topicId)) })
            }
            topicScreen("flashcards") { topicId ->
                LearningPlaceholder("Flashcard", topicId, "Làm quiz",
                    onBack = { nav.popBackStack() },
                    onNext = { nav.navigate(topicRoute("quiz", topicId)) })
            }
            topicScreen("quiz") { topicId ->
                LearningPlaceholder("Quiz", topicId, "Mở màn hình kết quả mẫu",
                    onBack = { nav.popBackStack() },
                    onNext = { nav.navigate(topicRoute("result", topicId)) })
            }
            topicScreen("result") { topicId ->
                LearningPlaceholder("Kết quả", topicId, "Về danh sách chủ đề",
                    onBack = { nav.popBackStack() },
                    onNext = { nav.popBackStack("topics", inclusive = false) })
            }
            listOf("saved" to "Từ đã lưu", "progress" to "Tiến độ", "settings" to "Cài đặt nhắc học")
                .forEach { (route, title) ->
                    composable(route) {
                        Screen(title, onBack = { nav.popBackStack() }) {
                            Text("Màn hình khung, đang chờ tích hợp chức năng.")
                        }
                    }
                }
        }
    }
}

private fun topicRoute(screen: String, topicId: String): String =
    "$screen/${Uri.encode(topicId)}"

private fun NavGraphBuilder.topicScreen(
    screen: String,
    content: @Composable (topicId: String) -> Unit,
) {
    composable(
        "$screen/{topicId}",
        arguments = listOf(navArgument("topicId") { type = NavType.StringType }),
    ) { entry ->
        content(requireNotNull(entry.arguments?.getString("topicId")))
    }
}

@Composable
private fun LearningPlaceholder(
    title: String,
    topicId: String,
    nextLabel: String,
    onBack: () -> Unit,
    onNext: () -> Unit,
) {
    Screen(title, onBack) {
        val topicTitle = sampleTopics.firstOrNull { it.first == topicId }?.second
        if (topicTitle != null) Text(topicTitle)
        Text("Màn hình khung, đang chờ tích hợp chức năng.")
        Button(onClick = onNext) { Text(nextLabel) }
    }
}

@Composable
private fun Screen(
    title: String,
    onBack: (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (onBack != null) FilledTonalButton(onClick = onBack) { Text("Quay lại") }
        Text(title, style = MaterialTheme.typography.headlineMedium)
        content()
    }
}

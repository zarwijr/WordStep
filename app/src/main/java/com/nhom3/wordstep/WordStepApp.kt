package com.nhom3.wordstep

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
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
    Scaffold { insets ->
        NavHost(nav, startDestination = "home", modifier = Modifier.padding(insets)) {
            composable("home") {
                Screen("WordStep") {
                    Text("Học từ vựng tiếng Anh theo chủ đề")
                    Button(onClick = { nav.navigate("topics") }) { Text("Chọn chủ đề") }
                    Button(onClick = { nav.navigate("saved") }) { Text("Từ đã lưu") }
                    Button(onClick = { nav.navigate("progress") }) { Text("Tiến độ") }
                    Button(onClick = { nav.navigate("settings") }) { Text("Cài đặt nhắc học") }
                }
            }
            composable("topics") {
                Screen("Chủ đề", onBack = { nav.popBackStack() }) {
                    sampleTopics.forEach { (id, title) ->
                        Button(onClick = { nav.navigate("words/$id") }) { Text(title) }
                    }
                }
            }
            val learningSteps = listOf(
                Triple("words", "Danh sách từ", "Học flashcard"),
                Triple("flashcards", "Flashcard", "Làm quiz"),
                Triple("quiz", "Quiz", "Mở màn hình kết quả mẫu"),
                Triple("result", "Kết quả", "Về danh sách chủ đề"),
            )
            learningSteps.forEachIndexed { index, (route, title, nextLabel) ->
                composable(
                    "$route/{topicId}",
                    arguments = listOf(navArgument("topicId") { type = NavType.StringType }),
                ) { entry ->
                    val topicId = requireNotNull(entry.arguments?.getString("topicId"))
                    val topicTitle = sampleTopics.firstOrNull { it.first == topicId }?.second
                    Screen(title, onBack = { nav.popBackStack() }) {
                        if (topicTitle != null) Text(topicTitle)
                        Text("Màn hình khung, đang chờ tích hợp chức năng.")
                        Button(onClick = {
                            val next = learningSteps.getOrNull(index + 1)
                            if (next == null) nav.popBackStack("topics", inclusive = false)
                            else nav.navigate("${next.first}/$topicId")
                        }) { Text(nextLabel) }
                    }
                }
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
        if (onBack != null) Button(onClick = onBack) { Text("Quay lại") }
        Text(title, style = MaterialTheme.typography.headlineMedium)
        content()
    }
}

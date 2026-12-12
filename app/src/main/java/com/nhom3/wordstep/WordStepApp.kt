package com.nhom3.wordstep

import android.net.Uri
import android.os.Bundle
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.font.FontWeight
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.nhom3.wordstep.ui.FlashcardPreview
import com.nhom3.wordstep.ui.QuizPreview
import com.nhom3.wordstep.ui.ResultPreview
import com.nhom3.wordstep.ui.SampleWord
import com.nhom3.wordstep.ui.ScreenHeader
import com.nhom3.wordstep.ui.WordListPreview
import com.nhom3.wordstep.ui.reminder.ReminderSettingsRoute
import com.nhom3.wordstep.ui.WordStepCard
import com.nhom3.wordstep.ui.WordStepPrimaryButton
import com.nhom3.wordstep.ui.WordStepSecondaryButton
import com.nhom3.wordstep.ui.theme.WordStepSpacing
import com.nhom3.wordstep.ui.flashcard.FlashcardScreen
import com.nhom3.wordstep.ui.quiz.QuizOption
import com.nhom3.wordstep.ui.quiz.QuizQuestion
import com.nhom3.wordstep.ui.quiz.QuizResultScreen
import com.nhom3.wordstep.ui.quiz.QuizReviewWord
import com.nhom3.wordstep.ui.quiz.QuizScreen
import com.nhom3.wordstep.ui.quiz.calculateQuizScore
import kotlin.random.Random

private data class Topic(
    val id: String, val title: String, val english: String, val art: String,
    val accent: Color, val words: List<SampleWord>,
)

private const val FOOD_DEMO_TOPIC = "food-drinks"
private const val FOOD_DEMO_SCORE = "foodDemoScore"
private const val DEMO_CORRECT_COUNT = "correctCount"
private const val DEMO_TOTAL = "totalQuestions"
private const val DEMO_WRONG_WORD_IDS = "wrongWordIds"

private val topics = listOf(
    Topic(FOOD_DEMO_TOPIC, "Đồ ăn và thức uống", "Food & Drinks", "🍎", Color(0xFFFBE2D8), listOf(
        SampleWord("Apple", "Quả táo", "I eat an apple.", "🍎"),
        SampleWord("Bread", "Bánh mì", "I buy bread.", "🍞"),
        SampleWord("Milk", "Sữa", "I drink milk.", "🥛"),
        SampleWord("Rice", "Cơm", "I eat rice for lunch.", "🍚"),
        SampleWord("Water", "Nước", "I drink water every day.", "💧"),
    )),
    Topic("daily-life", "Đời sống hằng ngày", "Daily Life", "🏠", Color(0xFFF4EACB), listOf(
        SampleWord("Home", "Nhà", "I go home after school.", "🏠"),
        SampleWord("Morning", "Buổi sáng", "I study in the morning.", "☀️"),
        SampleWord("Clock", "Đồng hồ", "Look at the clock.", "🕒"),
    )),
    Topic("school-work", "Trường học và công việc", "School & Work", "📚", Color(0xFFDFE7FA), listOf(
        SampleWord("Notebook", "Vở ghi", "I write in my notebook.", "📒"),
        SampleWord("Pencil", "Bút chì", "This is my pencil.", "✏️"),
        SampleWord("Desk", "Bàn làm việc", "My bag is on the desk.", "🪑"),
    )),
)

private const val SAMPLE_RESULT = "sampleResult"

@Composable
internal fun WordStepApp() {
    val nav = rememberNavController()
    val current by nav.currentBackStackEntryAsState()
    val demoFavorites = rememberSaveable { mutableStateOf(arrayListOf<String>()) }
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentColor = MaterialTheme.colorScheme.onBackground,
        bottomBar = {
            if (current?.destination?.route == "home") {
                HomeNavigation(
                    onTopics = { nav.navigate("topics") },
                    onPractice = { nav.navigate("practice") },
                )
            }
        },
    ) { insets ->
        NavHost(nav, startDestination = "home", modifier = Modifier.padding(insets)) {
            composable("home") {
                HomeScreen(
                    onTopics = { nav.navigate("topics") },
                    onTopic = { nav.navigate(topicRoute("words", it)) },
                    onSettings = { nav.navigate("settings") },
                )
            }
            composable("topics") {
                ContentPage {
                    ScreenHeader("Khám phá chủ đề", { nav.popBackStack() })
                    Text("Hôm nay bạn muốn học gì?", style = MaterialTheme.typography.bodyLarge)
                    topics.forEach { topic -> TopicTile(topic) { nav.navigate(topicRoute("words", topic.id)) } }
                }
            }
            composable("practice") {
                ContentPage {
                    ScreenHeader("Ôn tập", { nav.popBackStack() })
                    WordStepCard(onClick = { nav.navigate("saved") }) { Text("Từ đã lưu") }
                    WordStepCard(onClick = { nav.navigate("progress") }) { Text("Tiến độ") }
                    WordStepPrimaryButton("Chọn chủ đề", { nav.navigate("topics") })
                }
            }
            topicScreen("words") { topic, _ ->
                ContentPage {
                    ScreenHeader(topic.title, { nav.popBackStack() })
                    Text("Danh sách từ mẫu", style = MaterialTheme.typography.titleLarge)
                    WordListPreview(topic.words) { nav.navigate(topicRoute("flashcards", topic.id)) }
                }
            }
            topicScreen("flashcards") { topic, _ ->
                if (topic.id == FOOD_DEMO_TOPIC) {
                    FlashcardScreen(
                        topicId = topic.id,
                        topicTitle = topic.title,
                        words = topic.words,
                        favoriteWordIds = demoFavorites.value.toSet(),
                        onToggleFavorite = { wordId, isFavorite ->
                            val ids = demoFavorites.value.toMutableSet()
                            if (isFavorite) ids.add(wordId) else ids.remove(wordId)
                            demoFavorites.value = ArrayList(ids)
                        },
                        onStartQuiz = { nav.navigate(topicRoute("quiz", it)) { launchSingleTop = true } },
                        onBack = { nav.popBackStack() },
                    )
                } else {
                    ContentPage {
                        FlashcardPreview(topic.title, topic.words, { nav.popBackStack() }) {
                            nav.navigate(topicRoute("quiz", topic.id))
                        }
                    }
                }
            }
            topicScreen("quiz") { topic, entry ->
                ContentPage {
                    if (topic.id == FOOD_DEMO_TOPIC) {
                        val questions = remember(topic) { foodDemoQuestions(topic) }
                        QuizScreen(
                            topicId = topic.id,
                            questions = questions,
                            onBack = { nav.popBackStack() },
                            onSubmit = submit@{ submission ->
                                if (nav.currentBackStackEntry != entry || submission.topicId != topic.id) {
                                    return@submit
                                }
                                val score = calculateQuizScore(submission.answers)
                                entry.savedStateHandle[FOOD_DEMO_SCORE] = Bundle().apply {
                                    putInt(DEMO_CORRECT_COUNT, score.correctCount)
                                    putInt(DEMO_TOTAL, score.totalQuestions)
                                    putStringArrayList(DEMO_WRONG_WORD_IDS, ArrayList(score.wrongWordIds))
                                }
                                nav.navigate(topicRoute("result", topic.id)) { launchSingleTop = true }
                            },
                        )
                    } else {
                        val meanings = topic.words.map { it.vietnamese }
                        val answers = listOf(meanings[1], meanings[0], meanings[2], "Không biết")
                        QuizPreview(topic.words.first(), answers, { nav.popBackStack() }) { correct ->
                            entry.savedStateHandle[SAMPLE_RESULT] = correct
                            nav.navigate(topicRoute("result", topic.id)) { launchSingleTop = true }
                        }
                    }
                }
            }
            topicScreen("result") { topic, _ ->
                val onRetry: () -> Unit = {
                    val flashcards = topicRoute("flashcards", topic.id)
                    nav.navigate(flashcards) {
                        popUpTo(flashcards) { inclusive = true }
                        launchSingleTop = true
                    }
                }
                val onHome: () -> Unit = { nav.popBackStack("home", inclusive = false) }
                val quizEntry = nav.previousBackStackEntry
                ContentPage {
                    if (topic.id == FOOD_DEMO_TOPIC) {
                        BackHandler(onBack = onRetry)
                        val score = quizEntry?.savedStateHandle?.get<Bundle>(FOOD_DEMO_SCORE)
                        if (score == null) {
                            ScreenHeader("Kết quả", onHome)
                            WordStepCard { Text("Chưa có kết quả. Hãy bắt đầu lại bài học.") }
                            WordStepPrimaryButton("Học lại", onRetry)
                        } else {
                            val wordsById = topic.words.associateBy { demoWordId(topic.id, it) }
                            val wrongWords = score.getStringArrayList(DEMO_WRONG_WORD_IDS).orEmpty().mapNotNull { id ->
                                wordsById[id]?.let { QuizReviewWord(id, it.english, it.vietnamese) }
                            }
                            QuizResultScreen(
                                correctCount = score.getInt(DEMO_CORRECT_COUNT),
                                totalQuestions = score.getInt(DEMO_TOTAL),
                                wrongWords = wrongWords,
                                onRetry = onRetry,
                                onHome = onHome,
                            )
                        }
                    } else {
                        ResultPreview(
                            correct = quizEntry?.savedStateHandle?.get<Boolean>(SAMPLE_RESULT),
                            onRetry = onRetry,
                            onHome = onHome,
                        )
                    }
                }
            }
            composable("settings") { entry ->
                ReminderSettingsRoute(
                    owner = entry,
                    onBack = { nav.popBackStack() },
                    onHome = { nav.popBackStack("home", inclusive = false) },
                )
            }
            listOf(
                Triple("saved", "Từ đã lưu", "Danh sách từ đã lưu sẽ xuất hiện khi tính năng này được tích hợp."),
                Triple("progress", "Tiến độ", "Kết quả học sẽ xuất hiện khi tính năng này được tích hợp."),
            ).forEach { (route, title, message) ->
                composable(route) {
                    ContentPage {
                        ScreenHeader(title, { nav.popBackStack() })
                        WordStepCard { Text(message) }
                        WordStepPrimaryButton("Về trang chủ", { nav.popBackStack("home", inclusive = false) })
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeScreen(onTopics: () -> Unit, onTopic: (String) -> Unit, onSettings: () -> Unit) {
    ContentPage {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(WordStepSpacing.small)) {
            Image(painterResource(R.drawable.wordstep_brand), null, Modifier.size(48.dp))
            Text("WordStep", Modifier.weight(1f), style = MaterialTheme.typography.headlineMedium)
            IconButton(onClick = onSettings, modifier = Modifier.semantics { contentDescription = "Cài đặt nhắc học" }) {
                Text("⚙", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.headlineSmall)
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(WordStepSpacing.small)) {
            Text("Sẵn sàng học chưa?", Modifier.semantics { heading() },
                style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Bold)
            Text("Mỗi lần một từ.", style = MaterialTheme.typography.bodyLarge)
        }
        WordStepCard(emphasized = true) {
            Row(Modifier.heightIn(min = 138.dp), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(WordStepSpacing.small)) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(WordStepSpacing.small)) {
                    Text("Cùng học\nđiều mới.", style = MaterialTheme.typography.headlineMedium)
                    Text("Chọn một chủ đề và bắt đầu bài học.")
                }
                Image(painterResource(R.drawable.wordstep_hero), null, Modifier.size(104.dp))
            }
            WordStepPrimaryButton("Bắt đầu học", onTopics)
        }
        Text("Khám phá chủ đề", Modifier.semantics { heading() }, style = MaterialTheme.typography.titleLarge)
        Row(horizontalArrangement = Arrangement.spacedBy(WordStepSpacing.small)) {
            topics.take(2).forEach { topic ->
                WordStepCard(Modifier.weight(1f).heightIn(min = 146.dp), onClick = { onTopic(topic.id) }) {
                    TopicBadge(topic, 48)
                    Text(topic.english, style = MaterialTheme.typography.titleMedium)
                    Text("Từ vựng", style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}

@Composable
private fun HomeNavigation(onTopics: () -> Unit, onPractice: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth().navigationBarsPadding()
            .padding(horizontal = WordStepSpacing.screen, vertical = WordStepSpacing.small),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            HomeTab("⌂", "Trang chủ", Modifier.weight(1f), selected = true)
            HomeTab("▤", "Chủ đề", Modifier.weight(1f), onClick = onTopics)
            HomeTab("▱", "Ôn tập", Modifier.weight(1f), onClick = onPractice)
        }
    }
}

@Composable
private fun HomeTab(symbol: String, label: String, modifier: Modifier, selected: Boolean = false,
                    onClick: (() -> Unit)? = null) {
    val content: @Composable () -> Unit = {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(symbol, style = MaterialTheme.typography.titleLarge)
            Text(label, style = MaterialTheme.typography.labelMedium)
        }
    }
    if (onClick == null) {
        Box(modifier.heightIn(min = 54.dp), contentAlignment = Alignment.Center) {
            CompositionLocalProvider(LocalContentColor provides
                if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface) { content() }
        }
    } else TextButton(onClick, modifier.heightIn(min = 54.dp)) { content() }
}

@Composable
private fun TopicTile(topic: Topic, onClick: () -> Unit) {
    WordStepCard(onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(WordStepSpacing.small)) {
            TopicBadge(topic, 56)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(topic.english, style = MaterialTheme.typography.titleMedium)
                Text("${topic.words.size} từ mẫu · ${topic.title}", style = MaterialTheme.typography.bodyMedium)
            }
            Text("›", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.headlineSmall)
        }
    }
}

@Composable
private fun TopicBadge(topic: Topic, size: Int) {
    Box(Modifier.size(size.dp).background(topic.accent, RoundedCornerShape(12.dp)),
        contentAlignment = Alignment.Center) {
        Text(topic.art, style = MaterialTheme.typography.headlineSmall)
    }
}

private fun topicRoute(screen: String, topicId: String): String = "$screen/${Uri.encode(topicId)}"

private fun demoWordId(topicId: String, word: SampleWord): String =
    "$topicId-${word.english.lowercase().replace(" ", "-")}"

private fun foodDemoQuestions(topic: Topic): List<QuizQuestion> =
    topic.words.mapIndexed { index, word ->
        val options = listOf(word) + topic.words.filterNot { it == word }.take(3)
        QuizQuestion(
            wordId = demoWordId(topic.id, word),
            prompt = word.english,
            options = options.shuffled(Random(index)).map { option ->
                QuizOption(demoWordId(topic.id, option), option.vietnamese)
            },
            correctOptionId = demoWordId(topic.id, word),
        )
    }

private fun NavGraphBuilder.topicScreen(
    screen: String,
    content: @Composable (Topic, NavBackStackEntry) -> Unit,
) {
    composable("$screen/{topicId}", arguments = listOf(navArgument("topicId") { type = NavType.StringType })) { entry ->
        val topic = topics.firstOrNull { it.id == entry.arguments?.getString("topicId") }
        if (topic == null) {
            ContentPage { WordStepCard { Text("Chủ đề này hiện chưa có dữ liệu.") } }
        } else content(topic, entry)
    }
}

@Composable
private fun ContentPage(content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(WordStepSpacing.screen),
        verticalArrangement = Arrangement.spacedBy(WordStepSpacing.regular),
        content = content,
    )
}

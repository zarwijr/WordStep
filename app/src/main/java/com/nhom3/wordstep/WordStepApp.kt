package com.nhom3.wordstep

import android.net.Uri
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
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.activity.ComponentActivity
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.NavBackStackEntry
import com.nhom3.wordstep.data.model.QuizAttemptResult
import com.nhom3.wordstep.data.model.Topic
import com.nhom3.wordstep.data.model.Word
import com.nhom3.wordstep.data.repository.LocalWordStepRepository
import com.nhom3.wordstep.navigation.*
import com.nhom3.wordstep.ui.flashcard.FlashcardScreen
import com.nhom3.wordstep.ui.progress.ProgressScreen
import com.nhom3.wordstep.ui.quiz.QuizResultScreen
import com.nhom3.wordstep.ui.quiz.QuizScreen
import com.nhom3.wordstep.ui.saved.SavedWordsScreen
import com.nhom3.wordstep.ui.topics.TopicsScreen
import com.nhom3.wordstep.ui.topics.WordListScreen
import kotlin.random.Random
import com.nhom3.wordstep.ui.ScreenHeader
import com.nhom3.wordstep.ui.reminder.ReminderSettingsRoute
import com.nhom3.wordstep.ui.WordStepCard
import com.nhom3.wordstep.ui.WordStepPrimaryButton
import com.nhom3.wordstep.ui.WordStepSecondaryButton
import com.nhom3.wordstep.ui.theme.WordStepSpacing

private val topicAccents = mapOf(
    "food-drinks" to Color(0xFFFBE2D8),
    "daily-life" to Color(0xFFF4EACB),
    "school-work" to Color(0xFFDFE7FA),
)

@Composable
internal fun WordStepApp() {
    val nav = rememberNavController()
    val current by nav.currentBackStackEntryAsState()
    val context = LocalContext.current
    val repository = remember(context) { LocalWordStepRepository.getInstance(context.applicationContext) }
    val activity = context as ComponentActivity
    val learning = remember(activity) {
        ViewModelProvider(activity, LearningViewModel.Factory(repository))[LearningViewModel::class.java]
    }
    val data by learning.state.collectAsState()
    val openWords: (String) -> Unit = { nav.navigate(topicRoute("words", it)) }
    val openTopics: () -> Unit = { nav.navigate("topics") { launchSingleTop = true } }
    val back: () -> Unit = { nav.popBackStack() }
    val home: () -> Unit = { nav.popBackStack("home", inclusive = false) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentColor = MaterialTheme.colorScheme.onBackground,
        bottomBar = {
            if (current?.destination?.route == "home") {
                HomeNavigation(onTopics = openTopics, onPractice = { nav.navigate("practice") })
            }
        },
    ) { insets ->
        NavHost(nav, startDestination = "home", modifier = Modifier.padding(insets).consumeWindowInsets(insets)) {
            composable("home") {
                HomeScreen(data.topics, openTopics, openWords, onSettings = { nav.navigate("settings") })
            }
            composable("topics") {
                TopicsScreen(data.topics.map { it.toContent() }, openWords, back)
            }
            composable("practice") {
                ContentPage {
                    ScreenHeader("Ôn tập", back)
                    WordStepCard(onClick = { nav.navigate("saved") }) { Text("Từ đã lưu") }
                    WordStepCard(onClick = { nav.navigate("progress") }) { Text("Tiến độ") }
                    WordStepPrimaryButton("Chọn chủ đề", openTopics)
                }
            }
            topicScreen("words") { topicId, _ ->
                if (data.loading) {
                    LoadingPage(back)
                } else {
                    WordListScreen(
                        topic = data.topic(topicId)?.toContent(),
                        words = data.wordsOf(topicId).map { it.toContent() },
                        onStartLearning = { nav.navigate(topicRoute("flashcards", it)) },
                        onBack = back,
                    )
                }
            }
            topicScreen("flashcards") { topicId, _ ->
                val words = data.wordsOf(topicId)
                if (data.loading) {
                    LoadingPage(back)
                } else {
                    val wordIds = flashcardIdsToWordIds(words)
                    // Scrolls in landscape, fills the screen in portrait.
                    BoxWithConstraints(Modifier.fillMaxSize()) {
                        val pageHeight = maxOf(maxHeight, 560.dp)
                        Box(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                            Box(Modifier.height(pageHeight)) {
                                FlashcardScreen(
                                    topicId = topicId,
                                    topicTitle = data.topic(topicId)?.titleVi ?: "Flashcard",
                                    words = words.map { it.toFlashcardWord() },
                                    favoriteWordIds = wordIds.filterValues { it in data.favoriteIds }.keys,
                                    onToggleFavorite = { id, favorite ->
                                        wordIds[id]?.let { learning.setFavorite(it, favorite) }
                                    },
                                    onStartQuiz = {
                                        nav.navigate(topicRoute("quiz", it)) { launchSingleTop = true }
                                    },
                                    onBack = back,
                                )
                            }
                        }
                    }
                }
            }
            topicScreen("quiz") { topicId, entry ->
                val quiz = remember(entry) {
                    ViewModelProvider(entry, QuizViewModel.Factory(repository))[QuizViewModel::class.java]
                }
                val submitState by quiz.submitter.state.collectAsState()
                val seed = rememberSaveable { Random.nextInt() }
                val words = data.wordsOf(topicId)
                val questions = remember(words, seed) { buildQuiz(words, seed) }

                LaunchedEffect(submitState) {
                    val saved = submitState as? SubmitState.Saved ?: return@LaunchedEffect
                    nav.navigate("${topicRoute("result", topicId)}/${Uri.encode(saved.attemptId)}") {
                        popUpTo(entry.destination.id) { inclusive = true }
                    }
                }

                if (data.loading) {
                    LoadingPage(back)
                } else {
                    ContentPage {
                        QuizScreen(
                            topicId = topicId,
                            questions = questions,
                            onBack = back,
                            onSubmit = quiz.submitter::submit,
                        )
                        if (submitState == SubmitState.Saving) Text("Đang lưu kết quả…")
                        if (submitState == SubmitState.Failed) {
                            Text(
                                "Chưa lưu được kết quả. Bấm Nộp bài để thử lại.",
                                color = MaterialTheme.colorScheme.error,
                            )
                        }
                    }
                }
            }
            composable(
                "result/{topicId}/{attemptId}",
                arguments = listOf(
                    navArgument("topicId") { type = NavType.StringType },
                    navArgument("attemptId") { type = NavType.StringType },
                ),
            ) { entry ->
                val topicId = entry.arguments?.getString("topicId").orEmpty()
                val attemptId = entry.arguments?.getString("attemptId").orEmpty()
                val loaded by produceState<ResultLoad>(ResultLoad.Loading, attemptId) {
                    value = ResultLoad.Done(learning.loadResult(attemptId))
                }
                val retry: () -> Unit = {
                    val flashcards = topicRoute("flashcards", topicId)
                    nav.navigate(flashcards) {
                        popUpTo(flashcards) { inclusive = true }
                        launchSingleTop = true
                    }
                }
                when (val load = loaded) {
                    ResultLoad.Loading -> LoadingPage(home)
                    is ResultLoad.Done -> ContentPage {
                        val result = load.value
                        if (result == null) {
                            ScreenHeader("Kết quả", home)
                            WordStepCard { Text("Không tìm thấy kết quả. Hãy làm lại bài quiz.") }
                            WordStepPrimaryButton("Học lại", retry)
                        } else {
                            val (attempt, wrongWords) = result
                            QuizResultScreen(
                                correctCount = attempt.correctCount,
                                totalQuestions = attempt.totalQuestions,
                                wrongWords = wrongWords.map { it.toReviewWord() },
                                onRetry = retry,
                                onHome = home,
                            )
                        }
                    }
                }
            }
            composable("settings") { entry ->
                ReminderSettingsRoute(owner = entry, onBack = back, onHome = home)
            }
            composable("saved") {
                ContentPage {
                    SavedWordsScreen(
                        favoriteWords = data.favoriteWords,
                        onRemoveFavorite = { learning.setFavorite(it, false) },
                        onOpenTopic = openWords,
                        onBack = back,
                        onExploreTopics = openTopics,
                    )
                }
            }
            composable("progress") {
                ContentPage {
                    ProgressScreen(
                        topics = data.topics,
                        attempts = data.attempts,
                        favoriteCount = data.favoriteWords.size,
                        totalWordsCount = data.words.size,
                        onStartTopic = openWords,
                        onBack = back,
                        onExploreTopics = openTopics,
                    )
                }
            }
        }
    }
}

private sealed interface ResultLoad {
    data object Loading : ResultLoad
    data class Done(val value: Pair<QuizAttemptResult, List<Word>>?) : ResultLoad
}

@Composable
private fun LoadingPage(onBack: () -> Unit) {
    ContentPage {
        ScreenHeader("WordStep", onBack)
        Text("Đang tải dữ liệu…")
    }
}

@Composable
private fun HomeScreen(
    topics: List<Topic>,
    onTopics: () -> Unit,
    onTopic: (String) -> Unit,
    onSettings: () -> Unit,
) {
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
                    Text(topic.titleEn, style = MaterialTheme.typography.titleMedium)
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
private fun TopicBadge(topic: Topic, size: Int) {
    Box(Modifier.size(size.dp).background(topicAccents[topic.id] ?: MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(12.dp)),
        contentAlignment = Alignment.Center) {
        Text(topic.icon, style = MaterialTheme.typography.headlineSmall)
    }
}

private fun topicRoute(screen: String, topicId: String): String = "$screen/${Uri.encode(topicId)}"

private fun NavGraphBuilder.topicScreen(
    screen: String,
    content: @Composable (String, NavBackStackEntry) -> Unit,
) {
    composable("$screen/{topicId}", arguments = listOf(navArgument("topicId") { type = NavType.StringType })) { entry ->
        content(entry.arguments?.getString("topicId").orEmpty(), entry)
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

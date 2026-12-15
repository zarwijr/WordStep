package com.nhom3.wordstep.ui.topics

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import com.nhom3.wordstep.data.content.TopicContent
import com.nhom3.wordstep.ui.ScreenHeader
import com.nhom3.wordstep.ui.WordStepCard
import com.nhom3.wordstep.ui.theme.WordStepSpacing

/** P1 owns navigation. Content is supplied by the caller, eventually from P5's repository. */
@Composable
fun TopicsScreen(
    topics: List<TopicContent>,
    onTopicSelected: (topicId: String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(WordStepSpacing.screen),
        verticalArrangement = Arrangement.spacedBy(WordStepSpacing.regular),
    ) {
        item(key = "header") { ScreenHeader("Khám phá chủ đề", onBack) }
        item(key = "intro") {
            Text("Hôm nay bạn muốn học gì?", style = MaterialTheme.typography.bodyLarge)
        }
        if (topics.isEmpty()) {
            item(key = "empty") {
                WordStepCard {
                    Text("Chưa có chủ đề", style = MaterialTheme.typography.titleMedium)
                    Text("Chủ đề học sẽ xuất hiện khi dữ liệu sẵn sàng.")
                }
            }
        }
        items(topics, key = { "topic-${it.id}" }) { topic ->
            WordStepCard(onClick = { onTopicSelected(topic.id) }) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(WordStepSpacing.regular),
                ) {
                    Text(
                        topic.icon,
                        modifier = Modifier.clearAndSetSemantics { },
                        style = MaterialTheme.typography.headlineMedium,
                    )
                    Column(
                        modifier = Modifier.weight(1f).sizeIn(minHeight = WordStepSpacing.touch),
                        verticalArrangement = Arrangement.spacedBy(WordStepSpacing.small),
                    ) {
                        Text(topic.titleVi, style = MaterialTheme.typography.titleMedium)
                        Text(
                            topic.titleEn,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                    Text(
                        "›",
                        modifier = Modifier.clearAndSetSemantics { },
                        color = MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.headlineSmall,
                    )
                }
            }
        }
    }
}

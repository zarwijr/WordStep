package com.nhom3.wordstep.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import com.nhom3.wordstep.ui.theme.WordStepSpacing

@Composable
internal fun WordStepPrimaryButton(label: String, onClick: () -> Unit, enabled: Boolean = true) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.fillMaxWidth().heightIn(min = WordStepSpacing.primaryHeight),
        shape = MaterialTheme.shapes.medium,
    ) { Text(label) }
}

@Composable
internal fun WordStepSecondaryButton(label: String, onClick: () -> Unit) {
    FilledTonalButton(onClick = onClick, modifier = Modifier.heightIn(min = WordStepSpacing.touch),
        shape = MaterialTheme.shapes.medium) { Text(label) }
}

@Composable
internal fun WordStepCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    emphasized: Boolean = false,
    content: @Composable ColumnScope.() -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val colors = CardDefaults.cardColors(
        containerColor = if (emphasized) scheme.primaryContainer else scheme.surface,
        contentColor = if (emphasized) scheme.onPrimaryContainer else scheme.onSurface,
    )
    val body: @Composable ColumnScope.() -> Unit = {
        Column(Modifier.fillMaxWidth().padding(WordStepSpacing.regular),
            verticalArrangement = Arrangement.spacedBy(WordStepSpacing.small), content = content)
    }
    if (onClick == null) Card(modifier.fillMaxWidth(), MaterialTheme.shapes.large, colors, content = body)
    else Card(onClick, modifier.fillMaxWidth().heightIn(min = WordStepSpacing.touch),
        enabled = true, shape = MaterialTheme.shapes.large, colors = colors, content = body)
}

@Composable
internal fun ScreenHeader(title: String, onBack: () -> Unit, counter: String? = null, close: Boolean = false) {
    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(WordStepSpacing.small),
    ) {
        IconButton(onClick = onBack, modifier = Modifier.semantics {
            contentDescription = if (close) "Thoát câu hỏi" else "Quay lại"
        }) {
            Text(if (close) "×" else "‹", style = MaterialTheme.typography.headlineMedium)
        }
        Text(title, Modifier.weight(1f).semantics { heading() },
            style = MaterialTheme.typography.headlineSmall)
        if (counter != null) Text(counter, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

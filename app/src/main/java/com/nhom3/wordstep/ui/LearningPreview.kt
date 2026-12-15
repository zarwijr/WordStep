package com.nhom3.wordstep.ui

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

internal data class SampleWord(val english: String, val vietnamese: String, val example: String, val art: String)

@Composable
internal fun LessonProgress(progress: Float) {
    LinearProgressIndicator(
        progress = { progress },
        modifier = Modifier.fillMaxWidth().height(9.dp),
        trackColor = MaterialTheme.colorScheme.primaryContainer,
    )
}

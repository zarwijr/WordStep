package com.nhom3.wordstep.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val WordStepColors = lightColorScheme(
    primary = Color(0xFF256548),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDCEFE3),
    onPrimaryContainer = Color(0xFF194D36),
    secondary = Color(0xFF805067),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFF8DFE7),
    onSecondaryContainer = Color(0xFF63384D),
    background = Color(0xFFFFF3F6),
    onBackground = Color(0xFF30222B),
    surface = Color.White,
    onSurface = Color(0xFF30222B),
    surfaceVariant = Color(0xFFF8DFE7),
    onSurfaceVariant = Color(0xFF63384D),
    error = Color(0xFF962F46),
    onError = Color.White,
    errorContainer = Color(0xFFFBDCE3),
    onErrorContainer = Color(0xFF741F35),
    outline = Color(0xFF886879),
)

@Composable
fun WordStepTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = WordStepColors, content = content)
}

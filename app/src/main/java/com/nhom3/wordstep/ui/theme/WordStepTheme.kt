package com.nhom3.wordstep.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

private val WordStepColors = lightColorScheme(
    primary = Color(0xFF246347),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDCEEE1),
    onPrimaryContainer = Color(0xFF194D36),
    secondary = Color(0xFF805067),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFF8DFE7),
    onSecondaryContainer = Color(0xFF63384D),
    background = Color(0xFFFFF4F6),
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

object WordStepSpacing {
    val small = 8.dp
    val regular = 16.dp
    val section = 24.dp
    val screen = 20.dp
    val touch = 48.dp
    val primaryHeight = 56.dp
    val icon = 24.dp
}

private val WordStepShapes = Shapes(
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
)

private val baseTypography = Typography()
private val WordStepTypography = baseTypography.copy(
    headlineLarge = baseTypography.headlineLarge.copy(fontWeight = FontWeight.Bold),
    headlineMedium = baseTypography.headlineMedium.copy(fontWeight = FontWeight.Bold),
    titleLarge = baseTypography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
)

@Composable
fun WordStepTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = WordStepColors,
        typography = WordStepTypography,
        shapes = WordStepShapes,
        content = content,
    )
}

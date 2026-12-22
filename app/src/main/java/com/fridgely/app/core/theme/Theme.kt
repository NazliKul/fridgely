package com.fridgely.app.core.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily

val Butter = Color(0xFFFFFBCC)
val Cream = Color(0xFFFFFEF3)
val Olive = Color(0xFF46512F)
val Honey = Color(0xFFA87B22)
val Ink = Color(0xFF25261F)
val Tomato = Color(0xFFB3261E)
val Frost = Color(0xFFF1F7F2)

private val Colors = lightColorScheme(
    primary = Olive, onPrimary = Cream,
    secondary = Honey,
    background = Butter, onBackground = Ink,
    surface = Cream, onSurface = Ink,
    surfaceContainer = Cream,
    outline = Color(0xFFB9B58A),
    error = Tomato
)

private val Base = Typography()
private val Type = Base.copy(
    headlineMedium = Base.headlineMedium.copy(fontFamily = FontFamily.Serif),
    headlineSmall = Base.headlineSmall.copy(fontFamily = FontFamily.Serif),
    titleLarge = Base.titleLarge.copy(fontFamily = FontFamily.Serif)
)

@Composable
fun FridgelyTheme(content: @Composable () -> Unit) =
    MaterialTheme(colorScheme = Colors, typography = Type, content = content)

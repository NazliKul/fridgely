package com.fridgely.app.core.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import com.fridgely.app.R

val Butter = Color(0xFFFDFBD4)
val Cream = Color(0xFFFFFBEA)
val Olive = Color(0xFF654321)
val FridgeOlive = Color(0xFF636B2F)
val ProductFormSurface = Color(0xFFBAC095)
val Honey = Color(0xFF8A6337)
val Ink = Olive
val Tomato = Color(0xFFB3261E)
val Frost = Color(0xFFF4F1D7)

private val Colors = lightColorScheme(
    primary = Olive, onPrimary = Cream,
    secondary = Honey, onSecondary = Color.White,
    background = Butter, onBackground = Ink,
    surface = Cream, onSurface = Ink,
    surfaceContainer = Cream,
    outline = Color(0xFFB9AD8D),
    error = Tomato, onError = Color.White
)

private val AppFont = FontFamily(Font(R.font.caprasimo_regular))
private val Base = Typography()
private val Type = Typography(
    displayLarge = Base.displayLarge.copy(fontFamily = AppFont),
    displayMedium = Base.displayMedium.copy(fontFamily = AppFont),
    displaySmall = Base.displaySmall.copy(fontFamily = AppFont),
    headlineLarge = Base.headlineLarge.copy(fontFamily = AppFont),
    headlineMedium = Base.headlineMedium.copy(fontFamily = AppFont),
    headlineSmall = Base.headlineSmall.copy(fontFamily = AppFont),
    titleLarge = Base.titleLarge.copy(fontFamily = AppFont),
    titleMedium = Base.titleMedium.copy(fontFamily = AppFont),
    titleSmall = Base.titleSmall.copy(fontFamily = AppFont),
    bodyLarge = Base.bodyLarge.copy(fontFamily = AppFont),
    bodyMedium = Base.bodyMedium.copy(fontFamily = AppFont),
    bodySmall = Base.bodySmall.copy(fontFamily = AppFont),
    labelLarge = Base.labelLarge.copy(fontFamily = AppFont),
    labelMedium = Base.labelMedium.copy(fontFamily = AppFont),
    labelSmall = Base.labelSmall.copy(fontFamily = AppFont)
)

@Composable
fun FridgelyTheme(content: @Composable () -> Unit) =
    MaterialTheme(colorScheme = Colors, typography = Type, content = content)

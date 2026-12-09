package app.globalbangla.panchang.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val Saffron = Color(0xFFC25E00)
val Gold = Color(0xFF8A6A00)
val Teal = Color(0xFF1B6E5E)
val Ink = Color(0xFF3B3558)
val SundayRed = Color(0xFFB3261E)

private val Light = lightColorScheme(
    primary = Saffron, onPrimary = Color.White,
    primaryContainer = Color(0xFFFFE6C8), onPrimaryContainer = Color(0xFF4A2400),
    secondary = Gold, onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFF0C2), onSecondaryContainer = Color(0xFF3D2F00),
    tertiary = Teal, onTertiary = Color.White,
    background = Color(0xFFFFFBF3), onBackground = Color(0xFF2A2118),
    surface = Color.White, onSurface = Color(0xFF2A2118),
    surfaceVariant = Color(0xFFF7ECDD), onSurfaceVariant = Color(0xFF5C4E40),
    outline = Color(0xFFD9C7AE), outlineVariant = Color(0xFFEBDDC8)
)

private val Dark = darkColorScheme(
    primary = Color(0xFFFFB561), onPrimary = Color(0xFF3F1F00),
    primaryContainer = Color(0xFF5A3000), onPrimaryContainer = Color(0xFFFFE6C8),
    secondary = Color(0xFFE8C36A), onSecondary = Color(0xFF3D2F00),
    secondaryContainer = Color(0xFF4A3B00), onSecondaryContainer = Color(0xFFFFF0C2),
    tertiary = Color(0xFF6FD3BD), onTertiary = Color(0xFF00382E),
    background = Color(0xFF17120C), onBackground = Color(0xFFF1E7DA),
    surface = Color(0xFF211A12), onSurface = Color(0xFFF1E7DA),
    surfaceVariant = Color(0xFF332A1F), onSurfaceVariant = Color(0xFFD3C4B1),
    outline = Color(0xFF6E5F4D), outlineVariant = Color(0xFF433829)
)

private val Type = Typography(
    headlineMedium = TextStyle(fontSize = 28.sp, lineHeight = 36.sp, fontWeight = FontWeight.SemiBold),
    titleLarge = TextStyle(fontSize = 22.sp, lineHeight = 30.sp, fontWeight = FontWeight.SemiBold),
    titleMedium = TextStyle(fontSize = 17.sp, lineHeight = 24.sp, fontWeight = FontWeight.SemiBold),
    bodyLarge = TextStyle(fontSize = 16.sp, lineHeight = 24.sp),
    bodyMedium = TextStyle(fontSize = 15.sp, lineHeight = 22.sp),
    bodySmall = TextStyle(fontSize = 13.sp, lineHeight = 18.sp),
    labelLarge = TextStyle(fontSize = 15.sp, lineHeight = 20.sp, fontWeight = FontWeight.Medium),
    labelMedium = TextStyle(fontSize = 13.sp, lineHeight = 18.sp, fontWeight = FontWeight.Medium)
)

@Composable
fun GbpTheme(themeMode: Int, content: @Composable () -> Unit) {
    val dark = when (themeMode) { 1 -> false; 2 -> true; else -> isSystemInDarkTheme() }
    MaterialTheme(colorScheme = if (dark) Dark else Light, typography = Type, content = content)
}

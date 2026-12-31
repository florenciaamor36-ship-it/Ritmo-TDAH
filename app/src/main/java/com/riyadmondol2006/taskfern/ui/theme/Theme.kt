package com.riyadmondol2006.taskfern.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.ColorUtils
import androidx.core.view.WindowCompat
import com.riyadmondol2006.taskfern.data.prefs.Accent
import com.riyadmondol2006.taskfern.data.prefs.ThemeMode

/** Seed colours of the accent palettes offered when dynamic colour is off. */
fun Accent.seed(): Color = when (this) {
    Accent.FERN -> Color(0xFFE64FAE)
    Accent.MOSS -> Color(0xFF8A58E8)
    Accent.OCEAN -> Color(0xFF22AFC1)
    Accent.DUSK -> Color(0xFF6F66E8)
    Accent.CLAY -> Color(0xFFFF8B55)
}

/** Colours that carry meaning in the app and stay recognisable in every theme. */
data class TaskfernColors(
    val priorityHigh: Color,
    val priorityMedium: Color,
    val priorityLow: Color,
    val overdue: Color,
    val success: Color,
    /** Palette for user-chosen list colours (index stored in the database). */
    val listColors: List<Color>,
)

val LocalTaskfernColors = staticCompositionLocalOf {
    TaskfernColors(
        Color(0xFFC0392B), Color(0xFFD08A1E), Color(0xFF3A7CA5), Color(0xFFB3261E), Color(0xFF2F6B4F), emptyList(),
    )
}

private val listPaletteLight = listOf(
    Color(0xFF2F6B4F), Color(0xFF256A7C), Color(0xFF5A5891), Color(0xFF9A5A3A), Color(0xFFB0475E),
    Color(0xFF8A6D1F), Color(0xFF4E6A2C), Color(0xFF4A5C6A),
)
private val listPaletteDark = listOf(
    Color(0xFF8FD3AE), Color(0xFF86CFE0), Color(0xFFC1BFFA), Color(0xFFF0B796), Color(0xFFF4A9B8),
    Color(0xFFE6C66E), Color(0xFFB7D47E), Color(0xFFB2C5D3),
)

/** A tone of [seed] at the given HSL lightness (0..1), keeping hue and capping saturation. Simple but predictable. */
private fun tone(seed: Color, lightness: Float, saturationScale: Float = 1f): Color {
    val hsl = FloatArray(3)
    ColorUtils.colorToHSL(seed.toArgb(), hsl)
    hsl[1] = (hsl[1] * saturationScale).coerceIn(0f, 1f)
    hsl[2] = lightness
    return Color(ColorUtils.HSLToColor(hsl))
}

private fun lightScheme(seed: Color): ColorScheme = lightColorScheme(
    primary = tone(seed, 0.40f), onPrimary = Color.White,
    primaryContainer = Color(0xFFFFE0F2), onPrimaryContainer = Color(0xFF421133),
    secondary = Color(0xFF187D83), onSecondary = Color.White,
    secondaryContainer = Color(0xFFC9F5F0), onSecondaryContainer = Color(0xFF073B3F),
    tertiary = Color(0xFF9A6500), onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFFE7A8), onTertiaryContainer = Color(0xFF3D2800),
    background = Color(0xFFFFF7FC), onBackground = Color(0xFF291B2C),
    surface = Color(0xFFFFF7FC), onSurface = Color(0xFF291B2C),
    surfaceVariant = Color(0xFFF6E8F3), onSurfaceVariant = Color(0xFF5B4A5D),
    surfaceContainerLowest = Color.White, surfaceContainerLow = Color(0xFFFFF0F8),
    surfaceContainer = Color(0xFFFFEAF5), surfaceContainerHigh = Color(0xFFFBE2F0),
    surfaceContainerHighest = Color(0xFFF3D9EA), outline = Color(0xFF88758A),
    outlineVariant = Color(0xFFE4C9DE), error = Color(0xFFBA1A48), errorContainer = Color(0xFFFFD9E1),
)

private fun darkScheme(seed: Color, amoled: Boolean): ColorScheme {
    val base = darkColorScheme(
        primary = tone(seed, 0.78f), onPrimary = Color(0xFF39112D),
        primaryContainer = Color(0xFF63254F), onPrimaryContainer = Color(0xFFFFD8EE),
        secondary = Color(0xFF79DDD2), onSecondary = Color(0xFF003736),
        secondaryContainer = Color(0xFF155451), onSecondaryContainer = Color(0xFFB6F3E9),
        tertiary = Color(0xFFFFD166), onTertiary = Color(0xFF402D00),
        tertiaryContainer = Color(0xFF624800), onTertiaryContainer = Color(0xFFFFE7A8),
        background = Color(0xFF1C1422), onBackground = Color(0xFFF5EAF4),
        surface = Color(0xFF1C1422), onSurface = Color(0xFFF5EAF4),
        surfaceVariant = Color(0xFF382B3D), onSurfaceVariant = Color(0xFFD6C2D6),
        surfaceContainerLowest = Color(0xFF17101D), surfaceContainerLow = Color(0xFF251A2B),
        surfaceContainer = Color(0xFF2D2033), surfaceContainerHigh = Color(0xFF38283F),
        surfaceContainerHighest = Color(0xFF44304B), outline = Color(0xFFA994AA),
        outlineVariant = Color(0xFF59465E), error = Color(0xFFFFB2BD), errorContainer = Color(0xFF7D2942),
    )
    return if (amoled) base.amoled() else base
}

/** True black backgrounds for OLED screens; containers stay just above black so cards remain visible. */
private fun ColorScheme.amoled(): ColorScheme = copy(
    background = Color.Black,
    surface = Color.Black,
    surfaceContainerLowest = Color.Black,
    surfaceContainerLow = Color(0xFF0B0D0C),
    surfaceContainer = Color(0xFF111413),
    surfaceContainerHigh = Color(0xFF171A19),
    surfaceContainerHighest = Color(0xFF1D201F),
)

val TaskfernTypography = Typography().let { t ->
    t.copy(
        displaySmall = t.displaySmall.copy(fontWeight = FontWeight.SemiBold, letterSpacing = (-0.5).sp),
        headlineLarge = t.headlineLarge.copy(fontWeight = FontWeight.SemiBold, letterSpacing = (-0.5).sp),
        headlineMedium = t.headlineMedium.copy(fontWeight = FontWeight.SemiBold, letterSpacing = (-0.25).sp),
        headlineSmall = t.headlineSmall.copy(fontWeight = FontWeight.SemiBold),
        titleLarge = t.titleLarge.copy(fontWeight = FontWeight.SemiBold),
        titleMedium = t.titleMedium.copy(fontWeight = FontWeight.SemiBold),
        labelLarge = t.labelLarge.copy(fontWeight = FontWeight.SemiBold),
    )
}

val TaskfernShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(16.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(36.dp),
)

/** Small text used for metadata (due labels, counts). */
val MetaTextStyle: TextStyle @Composable get() = MaterialTheme.typography.labelMedium

@Composable
fun TaskfernTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    dynamicColor: Boolean = true,
    amoledBlack: Boolean = false,
    accent: Accent = Accent.FERN,
    content: @Composable () -> Unit,
) {
    val dark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    val context = LocalContext.current
    val useDynamic = dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    val scheme = when {
        useDynamic && dark -> dynamicDarkColorScheme(context).let { if (amoledBlack) it.amoled() else it }
        useDynamic -> dynamicLightColorScheme(context)
        dark -> darkScheme(accent.seed(), amoledBlack)
        else -> lightScheme(accent.seed())
    }
    val semantic = if (dark) {
        TaskfernColors(Color(0xFFFFB4A9), Color(0xFFF2C063), Color(0xFF98CBEF), Color(0xFFFFB4AB), Color(0xFF8FD3AE), listPaletteDark)
    } else {
        TaskfernColors(Color(0xFFC0392B), Color(0xFFB7771A), Color(0xFF2F72A0), Color(0xFFB3261E), Color(0xFF2F6B4F), listPaletteLight)
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !dark
                isAppearanceLightNavigationBars = !dark
            }
        }
    }

    androidx.compose.runtime.CompositionLocalProvider(LocalTaskfernColors provides semantic) {
        MaterialTheme(colorScheme = scheme, typography = TaskfernTypography, shapes = TaskfernShapes, content = content)
    }
}

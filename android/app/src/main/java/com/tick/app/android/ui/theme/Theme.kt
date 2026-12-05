package com.tick.app.android.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tick.app.android.model.ThemeMode

/** 皮肤浅色 ColorScheme（Material 3 Expressive 色调表面） */
fun Skin.lightColorScheme(): ColorScheme {
    val p = brand.toColor()
    val onP = p.contrastOn()
    val bg = Color(0xFFFDFBFF)
    val surface = Color(0xFFFFFFFF)
    return lightColorScheme(
        primary = p,
        onPrimary = onP,
        primaryContainer = p.lighten(0.72f),
        onPrimaryContainer = p.darken(0.42f),
        secondary = brandSecondary(false),
        onSecondary = Color(0xFFFFFFFF),
        secondaryContainer = brandSecondary(false).lighten(0.72f),
        onSecondaryContainer = brandSecondary(false).darken(0.42f),
        tertiary = brandTertiary(false),
        onTertiary = Color(0xFFFFFFFF),
        tertiaryContainer = brandTertiary(false).lighten(0.78f),
        onTertiaryContainer = brandTertiary(false).darken(0.42f),
        background = bg,
        onBackground = Color(0xFF1C1B1F),
        surface = surface,
        onSurface = Color(0xFF1C1B1F),
        surfaceVariant = p.lighten(0.92f),
        onSurfaceVariant = Color(0xFF49454F),
        surfaceTint = p,
        surfaceBright = Color(0xFFFFFFFF),
        surfaceDim = p.lighten(0.84f),
        surfaceContainerLowest = Color(0xFFFFFFFF),
        surfaceContainerLow = p.lighten(0.965f),
        surfaceContainer = p.lighten(0.94f),
        surfaceContainerHigh = p.lighten(0.91f),
        surfaceContainerHighest = p.lighten(0.88f),
        outline = Color(0xFF79747E),
        outlineVariant = p.lighten(0.84f),
        error = Color(0xFFB3261E),
        onError = Color(0xFFFFFFFF),
        errorContainer = Color(0xFFF9DEDC),
        onErrorContainer = Color(0xFF410E0B)
    )
}

/** 皮肤深色 ColorScheme（Material 3 Expressive 色调表面） */
fun Skin.darkColorScheme(): ColorScheme {
    val p = brand.toColor().lighten(0.35f)
    val onP = p.contrastOn()
    val bg = Color(0xFF121014)
    val surface = Color(0xFF1A181C)
    return darkColorScheme(
        primary = p,
        onPrimary = onP,
        primaryContainer = brand.toColor().darken(0.30f),
        onPrimaryContainer = p.lighten(0.55f),
        secondary = brandSecondary(true),
        onSecondary = Color(0xFF000000),
        secondaryContainer = brandSecondary(true).darken(0.30f),
        onSecondaryContainer = brandSecondary(true).lighten(0.65f),
        tertiary = brandTertiary(true),
        onTertiary = Color(0xFF000000),
        tertiaryContainer = brandTertiary(true).darken(0.42f),
        onTertiaryContainer = brandTertiary(true).lighten(0.62f),
        background = bg,
        onBackground = Color(0xFFE6E1E5),
        surface = surface,
        onSurface = Color(0xFFE6E1E5),
        surfaceVariant = brand.toColor().darken(0.78f),
        onSurfaceVariant = Color(0xFFCAC4D0),
        surfaceTint = p,
        surfaceBright = brand.toColor().darken(0.62f),
        surfaceDim = Color(0xFF121014),
        surfaceContainerLowest = Color(0xFF0D0B0F),
        surfaceContainerLow = brand.toColor().darken(0.88f),
        surfaceContainer = brand.toColor().darken(0.85f),
        surfaceContainerHigh = brand.toColor().darken(0.82f),
        surfaceContainerHighest = brand.toColor().darken(0.78f),
        outline = Color(0xFF938F99),
        outlineVariant = brand.toColor().darken(0.70f),
        error = Color(0xFFF2B8B5),
        onError = Color(0xFF601410),
        errorContainer = Color(0xFF8C1D18),
        onErrorContainer = Color(0xFFF9DEDC)
    )
}

/**
 * Material 3 Expressive 官方形状标尺：
 * extraSmall 4 / small 8 / medium 12 / large 16 / largeIncreased 20 /
 * extraLarge 28 / extraLargeIncreased 32 / extraExtraLarge 48。
 */
private fun expressiveShapes(): Shapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    largeIncreased = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp),
    extraLargeIncreased = RoundedCornerShape(32.dp),
    extraExtraLarge = RoundedCornerShape(48.dp)
)

/**
 * 排版：字号越大字距越紧，正文保持中性字距（Apple 光学字距经验）。
 * 仅调整字距，不改变行高与字号，避免影响既有布局。
 */
private fun expressiveTypography(): Typography {
    val base = Typography()
    return base.copy(
        displayLarge = base.displayLarge.copy(letterSpacing = (-1.0).sp),
        displayMedium = base.displayMedium.copy(letterSpacing = (-0.5).sp),
        displaySmall = base.displaySmall.copy(letterSpacing = (-0.25).sp),
        headlineLarge = base.headlineLarge.copy(letterSpacing = (-0.25).sp),
        headlineMedium = base.headlineMedium.copy(letterSpacing = (-0.1).sp),
        headlineSmall = base.headlineSmall.copy(letterSpacing = 0.sp),
        titleLarge = base.titleLarge.copy(letterSpacing = 0.sp),
        bodyLarge = base.bodyLarge.copy(letterSpacing = 0.sp),
        bodyMedium = base.bodyMedium.copy(letterSpacing = 0.sp)
    )
}

/**
 * 应用主题：Material 3 Expressive（官方 motion scheme + 形状标尺 + 排版标尺）。
 * 配色仍由 [Skin] 参数化，深/浅/跟随系统由 [ThemeMode] 决定。
 */
@Composable
fun TickTheme(
    skin: Skin,
    themeMode: ThemeMode,
    content: @Composable () -> Unit
) {
    val dark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
    }
    val colorScheme = if (dark) skin.darkColorScheme() else skin.lightColorScheme()
    MaterialExpressiveTheme(
        colorScheme = colorScheme,
        motionScheme = MotionScheme.expressive(),
        shapes = expressiveShapes(),
        typography = expressiveTypography(),
        content = content
    )
}

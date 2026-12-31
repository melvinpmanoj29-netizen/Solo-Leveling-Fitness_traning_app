package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.dp

val LocalSystemPalette = staticCompositionLocalOf {
    buildSystemPalette(AccentTheme.CYAN, highContrastDim = false)
}

object SystemTheme {
    val palette: SystemPalette
        @Composable
        @ReadOnlyComposable
        get() = LocalSystemPalette.current
}

private val SystemShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun SystemAwakenTheme(
    accentTheme: AccentTheme = AccentTheme.CYAN,
    highContrastDim: Boolean = false,
    content: @Composable () -> Unit
) {
    val palette = buildSystemPalette(accentTheme, highContrastDim)
    val colorScheme = darkColorScheme(
        primary = palette.primary,
        onPrimary = ObsidianDeep,
        primaryContainer = palette.primary.copy(alpha = 0.14f),
        onPrimaryContainer = palette.primary,
        secondary = palette.secondary,
        onSecondary = ObsidianDeep,
        secondaryContainer = palette.secondary.copy(alpha = 0.14f),
        onSecondaryContainer = palette.textPrimary,
        tertiary = palette.tertiary,
        onTertiary = ObsidianDeep,
        background = palette.background,
        onBackground = palette.textPrimary,
        surface = palette.surface,
        onSurface = palette.textPrimary,
        surfaceVariant = palette.surfaceElevated,
        onSurfaceVariant = palette.textSecondary,
        error = palette.danger,
        onError = TextPrimary,
        outline = palette.borderSubtle
    )

    CompositionLocalProvider(LocalSystemPalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = SystemShapes,
            content = content
        )
    }
}

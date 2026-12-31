package com.example.ui.theme

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

// Architectural Luxury easing: calm, weighted, zero arcade bounce
val ArchitecturalEasing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)

// Deep matte obsidian & elevated architectural slate surfaces
val ObsidianDeep = Color(0xFF090A0D)
val ObsidianBase = Color(0xFF0D0F14)
val ObsidianElevated = Color(0xFF171A21)
val ObsidianCard = Color(0xFF111318)
val ObsidianCardDim = Color(0xFF161920)

// Soft-contrast mode for bright environments
val DimDeep = Color(0xFF101217)
val DimBase = Color(0xFF151820)
val DimElevated = Color(0xFF1E222D)

// Restrained metallic & cool slate palette
val ChampagneGold = Color(0xFFC9A86A)
val ChampagneMuted = Color(0xFFA68952)
val GlacialSlateBlue = Color(0xFF6FA8DC)
val SlateBlueDeep = Color(0xFF4F82B2)
val MutedCrimson = Color(0xFFC44545)
val CrimsonSoft = Color(0xFFD46A6A)
val MutedSage = Color(0xFF6BA88D)
val MutedLavender = Color(0xFF9C96C7)
val TitaniumSilver = Color(0xFFB7BEC9)

// Crisp alabaster & muted titanium typography tones
val TextPrimary = Color(0xFFF4F5F7)
val TextSecondary = Color(0xFF8E95A2)
val TextMuted = Color(0xFF5F6673)

enum class AccentTheme(
    val id: String,
    val label: String,
    val primary: Color,
    val secondary: Color,
    val tertiary: Color,
    val priceGold: Int,
    val description: String
) {
    CYAN(
        id = "cyan",
        label = "Glacial Slate",
        primary = GlacialSlateBlue,
        secondary = SlateBlueDeep,
        tertiary = ChampagneGold,
        priceGold = 0,
        description = "Architectural slate-blue paired with champagne gold."
    ),
    SHADOW_VIOLET(
        id = "violet",
        label = "Muted Amethyst",
        primary = MutedLavender,
        secondary = Color(0xFF7B75A8),
        tertiary = ChampagneGold,
        priceGold = 250,
        description = "Understated evening lavender accent."
    ),
    CRIMSON_MONARCH(
        id = "crimson",
        label = "Reserve Crimson",
        primary = MutedCrimson,
        secondary = CrimsonSoft,
        tertiary = ChampagneGold,
        priceGold = 450,
        description = "Deep oxblood architectural accent."
    ),
    FROST_BLUE(
        id = "frost",
        label = "Champagne Gold",
        primary = ChampagneGold,
        secondary = ChampagneMuted,
        tertiary = GlacialSlateBlue,
        priceGold = 300,
        description = "Monochrome matte obsidian & brushed gold."
    );

    companion object {
        fun fromId(id: String): AccentTheme = entries.firstOrNull { it.id == id } ?: CYAN
    }
}

@Immutable
data class SystemPalette(
    val background: Color,
    val surface: Color,
    val surfaceElevated: Color,
    val cardGlass: Color,
    val primary: Color,
    val secondary: Color,
    val tertiary: Color,
    val danger: Color,
    val gold: Color,
    val vitality: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val borderGlow: Color,
    val borderSubtle: Color
)

fun buildSystemPalette(accent: AccentTheme, highContrastDim: Boolean): SystemPalette {
    val bg = if (highContrastDim) DimDeep else ObsidianDeep
    val surf = if (highContrastDim) DimBase else ObsidianBase
    val elev = if (highContrastDim) DimElevated else ObsidianElevated
    val card = if (highContrastDim) ObsidianCardDim else ObsidianCard
    return SystemPalette(
        background = bg,
        surface = surf,
        surfaceElevated = elev,
        cardGlass = card,
        primary = accent.primary,
        secondary = accent.secondary,
        tertiary = accent.tertiary,
        danger = MutedCrimson,
        gold = ChampagneGold,
        vitality = MutedSage,
        textPrimary = TextPrimary,
        textSecondary = if (highContrastDim) Color(0xFFA6ADBA) else TextSecondary,
        textMuted = if (highContrastDim) Color(0xFF727A88) else TextMuted,
        borderGlow = accent.primary.copy(alpha = 0.28f),
        borderSubtle = Color.White.copy(alpha = if (highContrastDim) 0.11f else 0.08f)
    )
}

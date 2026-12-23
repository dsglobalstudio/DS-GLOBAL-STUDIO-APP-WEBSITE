package com.example.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private const val MORPH_DURATION_MS = 650

private val ObsidianColorScheme = darkColorScheme(
    primary = LiquidGold,
    onPrimary = LiquidGoldDark,
    primaryContainer = Color(0xFF3A2D15),
    onPrimaryContainer = Color(0xFFFBE6BB),
    secondary = RoseGoldAccent,
    onSecondary = Color(0xFF2B170F),
    secondaryContainer = Color(0xFF36211B),
    onSecondaryContainer = Color(0xFFF8DDD2),
    tertiary = Color(0xFF9AC9B5),
    onTertiary = Color(0xFF0A2A1E),
    background = ObsidianBg,
    onBackground = WarmIvory,
    surface = ObsidianSurface,
    onSurface = WarmIvory,
    surfaceVariant = ObsidianSurfaceHigh,
    onSurfaceVariant = MutedChampagne,
    outline = Color(0x66E2BE74),
    outlineVariant = Color(0x2AE2BE74),
    error = Color(0xFFE58C8A),
    onError = Color(0xFF3A0D0C),
)

private val PearlColorScheme = lightColorScheme(
    primary = BlushQuartz,
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFF2DDD5),
    onPrimaryContainer = Color(0xFF43251F),
    secondary = AntiqueBronze,
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFEDE0D4),
    onSecondaryContainer = Color(0xFF382315),
    tertiary = Color(0xFF4C7D68),
    onTertiary = Color(0xFFFFFFFF),
    background = PearlBg,
    onBackground = VelvetCharcoal,
    surface = PearlSurface,
    onSurface = VelvetCharcoal,
    surfaceVariant = PearlSurfaceHigh,
    onSurfaceVariant = WarmTaupe,
    outline = Color(0x668C6648),
    outlineVariant = Color(0x288C6648),
    error = Color(0xFFB44C4E),
    onError = Color(0xFFFFFFFF),
)

private val SapphireColorScheme = darkColorScheme(
    primary = CelestialPlatinum,
    onPrimary = SapphireInk,
    primaryContainer = Color(0xFF1D345E),
    onPrimaryContainer = Color(0xFFEAF2FF),
    secondary = AuroraIce,
    onSecondary = Color(0xFF06203F),
    secondaryContainer = Color(0xFF172E52),
    onSecondaryContainer = Color(0xFFD6EAFF),
    tertiary = Color(0xFF79D8C8),
    onTertiary = Color(0xFF062B25),
    background = SapphireBg,
    onBackground = DiamondMist,
    surface = SapphireSurface,
    onSurface = DiamondMist,
    surfaceVariant = SapphireSurfaceHigh,
    onSurfaceVariant = SilverSlate,
    outline = Color(0x66C4D6F2),
    outlineVariant = Color(0x2AC4D6F2),
    error = Color(0xFFEF92A3),
    onError = Color(0xFF3E0A17),
)

val LuxuryShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(36.dp),
)

@Composable
private fun animateColor(target: Color): Color {
    val animated by animateColorAsState(
        targetValue = target,
        animationSpec = tween(durationMillis = MORPH_DURATION_MS),
        label = "luxury_color_morph",
    )
    return animated
}

@Composable
fun DSGlobalStudioTheme(
    luxuryTheme: LuxuryTheme = LuxuryTheme.OBSIDIAN_GOLD,
    content: @Composable () -> Unit,
) {
    val rawScheme: ColorScheme = when (luxuryTheme) {
        LuxuryTheme.OBSIDIAN_GOLD -> ObsidianColorScheme
        LuxuryTheme.PEARL_SILK -> PearlColorScheme
        LuxuryTheme.SAPPHIRE_PLATINUM -> SapphireColorScheme
    }
    val rawPalette = paletteFor(luxuryTheme)

    val animatedScheme = rawScheme.copy(
        primary = animateColor(rawScheme.primary),
        onPrimary = animateColor(rawScheme.onPrimary),
        primaryContainer = animateColor(rawScheme.primaryContainer),
        onPrimaryContainer = animateColor(rawScheme.onPrimaryContainer),
        secondary = animateColor(rawScheme.secondary),
        onSecondary = animateColor(rawScheme.onSecondary),
        secondaryContainer = animateColor(rawScheme.secondaryContainer),
        onSecondaryContainer = animateColor(rawScheme.onSecondaryContainer),
        tertiary = animateColor(rawScheme.tertiary),
        onTertiary = animateColor(rawScheme.onTertiary),
        background = animateColor(rawScheme.background),
        onBackground = animateColor(rawScheme.onBackground),
        surface = animateColor(rawScheme.surface),
        onSurface = animateColor(rawScheme.onSurface),
        surfaceVariant = animateColor(rawScheme.surfaceVariant),
        onSurfaceVariant = animateColor(rawScheme.onSurfaceVariant),
        outline = animateColor(rawScheme.outline),
        outlineVariant = animateColor(rawScheme.outlineVariant),
        error = animateColor(rawScheme.error),
        onError = animateColor(rawScheme.onError),
    )

    val animatedPalette = LuxuryPalette(
        theme = luxuryTheme,
        bgTop = animateColor(rawPalette.bgTop),
        bgMid = animateColor(rawPalette.bgMid),
        bgBottom = animateColor(rawPalette.bgBottom),
        cardSurface = animateColor(rawPalette.cardSurface),
        cardElevated = animateColor(rawPalette.cardElevated),
        cardBorder = animateColor(rawPalette.cardBorder),
        metallicStart = animateColor(rawPalette.metallicStart),
        metallicMid = animateColor(rawPalette.metallicMid),
        metallicEnd = animateColor(rawPalette.metallicEnd),
        bokehPrimary = animateColor(rawPalette.bokehPrimary),
        bokehSecondary = animateColor(rawPalette.bokehSecondary),
        ribbonPrimary = animateColor(rawPalette.ribbonPrimary),
        ribbonSecondary = animateColor(rawPalette.ribbonSecondary),
        waterTop = animateColor(rawPalette.waterTop),
        waterBottom = animateColor(rawPalette.waterBottom),
        waterCrest = animateColor(rawPalette.waterCrest),
        textPrimary = animateColor(rawPalette.textPrimary),
        textSecondary = animateColor(rawPalette.textSecondary),
        accentGlow = animateColor(rawPalette.accentGlow),
        successTone = animateColor(rawPalette.successTone),
        dangerTone = animateColor(rawPalette.dangerTone),
        navContainer = animateColor(rawPalette.navContainer),
        scrimTint = animateColor(rawPalette.scrimTint),
    )

    CompositionLocalProvider(LocalLuxuryPalette provides animatedPalette) {
        MaterialTheme(
            colorScheme = animatedScheme,
            typography = AppTypography,
            shapes = LuxuryShapes,
            content = content,
        )
    }
}

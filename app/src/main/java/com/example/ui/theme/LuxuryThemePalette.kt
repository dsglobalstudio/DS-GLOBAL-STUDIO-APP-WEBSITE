package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

enum class LuxuryTheme(
    val id: String,
    val title: String,
    val subtitle: String,
    val isDark: Boolean,
) {
    OBSIDIAN_GOLD(
        id = "OBSIDIAN_GOLD",
        title = "Imperial Obsidian",
        subtitle = "Liquid Gold & Amber Bokeh",
        isDark = true,
    ),
    PEARL_SILK(
        id = "PEARL_SILK",
        title = "Ethereal Pearl",
        subtitle = "Champagne Silk & Blush Quartz",
        isDark = false,
    ),
    SAPPHIRE_PLATINUM(
        id = "SAPPHIRE_PLATINUM",
        title = "Midnight Sapphire",
        subtitle = "Celestial Platinum & Aurora",
        isDark = true,
    );

    companion object {
        fun fromId(raw: String?): LuxuryTheme =
            entries.firstOrNull { it.id == raw || it.name == raw } ?: OBSIDIAN_GOLD
    }
}

@Immutable
data class LuxuryPalette(
    val theme: LuxuryTheme,
    val bgTop: Color,
    val bgMid: Color,
    val bgBottom: Color,
    val cardSurface: Color,
    val cardElevated: Color,
    val cardBorder: Color,
    val metallicStart: Color,
    val metallicMid: Color,
    val metallicEnd: Color,
    val bokehPrimary: Color,
    val bokehSecondary: Color,
    val ribbonPrimary: Color,
    val ribbonSecondary: Color,
    val waterTop: Color,
    val waterBottom: Color,
    val waterCrest: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val accentGlow: Color,
    val successTone: Color,
    val dangerTone: Color,
    val navContainer: Color,
    val scrimTint: Color,
)

val ObsidianGoldPalette = LuxuryPalette(
    theme = LuxuryTheme.OBSIDIAN_GOLD,
    bgTop = Color(0xFF0A0810),
    bgMid = Color(0xFF14101A),
    bgBottom = Color(0xFF07060B),
    cardSurface = Color(0xCC18141E),
    cardElevated = Color(0xE6221C29),
    cardBorder = Color(0x55E2BE74),
    metallicStart = Color(0xFFF6E2B3),
    metallicMid = Color(0xFFDAB063),
    metallicEnd = Color(0xFF9E7033),
    bokehPrimary = Color(0x45E9BA6A),
    bokehSecondary = Color(0x30C97E56),
    ribbonPrimary = Color(0x38E7C888),
    ribbonSecondary = Color(0x28D49B7E),
    waterTop = Color(0xFFE7C784),
    waterBottom = Color(0xFF9E6F36),
    waterCrest = Color(0xFFFFF1CE),
    textPrimary = Color(0xFFF7F1E3),
    textSecondary = Color(0xFFC5B9A5),
    accentGlow = Color(0xFFE8C478),
    successTone = Color(0xFF7FD1AE),
    dangerTone = Color(0xFFE58C8A),
    navContainer = Color(0xEE120E17),
    scrimTint = Color(0xB809070D),
)

val PearlSilkPalette = LuxuryPalette(
    theme = LuxuryTheme.PEARL_SILK,
    bgTop = Color(0xFFFAF6F0),
    bgMid = Color(0xFFF2EAE0),
    bgBottom = Color(0xFFEBE0D6),
    cardSurface = Color(0xDEFFFFFF),
    cardElevated = Color(0xF5FDF9F4),
    cardBorder = Color(0x50B89274),
    metallicStart = Color(0xFF9A6F52),
    metallicMid = Color(0xFFC59675),
    metallicEnd = Color(0xFF7D5840),
    bokehPrimary = Color(0x38E0B4A4),
    bokehSecondary = Color(0x35C9A87C),
    ribbonPrimary = Color(0x3CE0B9A9),
    ribbonSecondary = Color(0x32FFFFFF),
    waterTop = Color(0xFFE4B9AD),
    waterBottom = Color(0xFF9E7166),
    waterCrest = Color(0xFFFFF7F2),
    textPrimary = Color(0xFF231D1F),
    textSecondary = Color(0xFF695A58),
    accentGlow = Color(0xFFC18C7E),
    successTone = Color(0xFF3E8469),
    dangerTone = Color(0xFFB44C4E),
    navContainer = Color(0xF2FBF7F2),
    scrimTint = Color(0x99F7F1EA),
)

val SapphirePlatinumPalette = LuxuryPalette(
    theme = LuxuryTheme.SAPPHIRE_PLATINUM,
    bgTop = Color(0xFF060E20),
    bgMid = Color(0xFF0C1A36),
    bgBottom = Color(0xFF050A17),
    cardSurface = Color(0xCC101E3A),
    cardElevated = Color(0xE617294C),
    cardBorder = Color(0x55BBD0F2),
    metallicStart = Color(0xFFF0F6FF),
    metallicMid = Color(0xFFB8CBEB),
    metallicEnd = Color(0xFF7B98C7),
    bokehPrimary = Color(0x3A8EC5FC),
    bokehSecondary = Color(0x2EC6D7F5),
    ribbonPrimary = Color(0x36A5CEFF),
    ribbonSecondary = Color(0x2AE0ECFF),
    waterTop = Color(0xFF9CD0FF),
    waterBottom = Color(0xFF38649E),
    waterCrest = Color(0xFFF0F8FF),
    textPrimary = Color(0xFFEEF4FF),
    textSecondary = Color(0xFFAEBED9),
    accentGlow = Color(0xFF9BC6F7),
    successTone = Color(0xFF79D8C8),
    dangerTone = Color(0xFFEF92A3),
    navContainer = Color(0xEE09142B),
    scrimTint = Color(0xB8060D1E),
)

fun paletteFor(theme: LuxuryTheme): LuxuryPalette = when (theme) {
    LuxuryTheme.OBSIDIAN_GOLD -> ObsidianGoldPalette
    LuxuryTheme.PEARL_SILK -> PearlSilkPalette
    LuxuryTheme.SAPPHIRE_PLATINUM -> SapphirePlatinumPalette
}

val LocalLuxuryPalette = staticCompositionLocalOf { ObsidianGoldPalette }

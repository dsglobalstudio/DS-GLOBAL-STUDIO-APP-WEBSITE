package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Brush
import androidx.compose.material.icons.outlined.DirectionsRun
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.NightsStay
import androidx.compose.material.icons.outlined.SelfImprovement
import androidx.compose.material.icons.outlined.Spa
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LocalLuxuryPalette
import com.example.ui.theme.LuxuryTheme

fun habitIconForKey(key: String): ImageVector = when (key) {
    "water_drop" -> Icons.Outlined.WaterDrop
    "self_improvement" -> Icons.Outlined.SelfImprovement
    "fitness" -> Icons.Outlined.DirectionsRun
    "edit" -> Icons.Outlined.Edit
    "nights_stay" -> Icons.Outlined.NightsStay
    "brush" -> Icons.Outlined.Brush
    "spa" -> Icons.Outlined.Spa
    else -> Icons.Outlined.AutoAwesome
}

@Composable
fun LuxuryGlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 24.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val palette = LocalLuxuryPalette.current
    val shape = RoundedCornerShape(cornerRadius)
    Surface(
        modifier = modifier
            .clip(shape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        shape = shape,
        color = palette.cardSurface,
        border = BorderStroke(
            width = 1.dp,
            brush = Brush.linearGradient(
                listOf(palette.cardBorder, palette.cardBorder.copy(alpha = 0.18f), palette.cardBorder),
            ),
        ),
        tonalElevation = 2.dp,
    ) {
        Column(modifier = Modifier.padding(18.dp), content = content)
    }
}

@Composable
fun ThemeMorphStrip(
    selectedTheme: LuxuryTheme,
    onSelectTheme: (LuxuryTheme) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalLuxuryPalette.current
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        LuxuryTheme.entries.forEach { theme ->
            val active = theme == selectedTheme
            val swatch = when (theme) {
                LuxuryTheme.OBSIDIAN_GOLD -> listOf(
                    com.example.ui.theme.ObsidianGoldPalette.bgMid,
                    com.example.ui.theme.ObsidianGoldPalette.metallicStart,
                )
                LuxuryTheme.PEARL_SILK -> listOf(
                    com.example.ui.theme.PearlSilkPalette.bgMid,
                    com.example.ui.theme.PearlSilkPalette.metallicStart,
                )
                LuxuryTheme.SAPPHIRE_PLATINUM -> listOf(
                    com.example.ui.theme.SapphirePlatinumPalette.bgMid,
                    com.example.ui.theme.SapphirePlatinumPalette.metallicStart,
                )
            }
            val label = when (theme) {
                LuxuryTheme.OBSIDIAN_GOLD -> "Obsidian"
                LuxuryTheme.PEARL_SILK -> "Pearl"
                LuxuryTheme.SAPPHIRE_PLATINUM -> "Sapphire"
            }
            Surface(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("theme_chip_${theme.id.lowercase()}")
                    .clip(RoundedCornerShape(50))
                    .clickable { onSelectTheme(theme) },
                shape = RoundedCornerShape(50),
                color = if (active) palette.metallicMid.copy(alpha = 0.24f) else palette.cardSurface.copy(alpha = 0.72f),
                border = BorderStroke(
                    width = if (active) 1.2.dp else 0.8.dp,
                    color = if (active) palette.metallicStart else palette.cardBorder.copy(alpha = 0.4f),
                ),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(swatch)),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (active) palette.textPrimary else palette.textSecondary,
                    )
                }
            }
        }
    }
}

@Composable
fun MetallicPillBadge(
    text: String,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
) {
    val palette = LocalLuxuryPalette.current
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = palette.metallicMid.copy(alpha = 0.16f),
        border = BorderStroke(0.8.dp, palette.cardBorder),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = palette.metallicStart,
                    modifier = Modifier.size(13.dp),
                )
                Spacer(Modifier.width(4.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall,
                color = palette.metallicStart,
            )
        }
    }
}

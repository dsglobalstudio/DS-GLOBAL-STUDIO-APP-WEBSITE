package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.DateHelpers
import com.example.data.HydrationLog
import com.example.data.HydrationPresets
import com.example.data.UserProfile
import com.example.ui.UiState
import com.example.ui.components.CrystallineWaterVessel
import com.example.ui.components.LuxuryGlassCard
import com.example.ui.theme.LocalLuxuryPalette

@Composable
fun HydrationScreen(
    profileState: UiState<UserProfile?>,
    hydrationState: UiState<List<HydrationLog>>,
    rippleTrigger: Int,
    onLogHydration: (amountMl: Int, vesselLabel: String) -> Unit,
    onDeleteLog: (HydrationLog) -> Unit,
    onOpenCustomPour: () -> Unit,
    onOpenGoalDialog: () -> Unit,
) {
    val palette = LocalLuxuryPalette.current
    val todayKey = DateHelpers.todayKey()
    val weekKeys = DateHelpers.currentWeekKeys()

    val goalMl = (profileState as? UiState.Success)?.data?.dailyHydrationGoalMl?.toInt() ?: 2500
    val allLogs = (hydrationState as? UiState.Success)?.data.orEmpty()
    val todayLogs = allLogs.filter { it.dateKey == todayKey }
    val todayTotal = todayLogs.sumOf { it.amountMl }.toInt()
    val remaining = (goalMl - todayTotal).coerceAtLeast(0)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 108.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text("Crystalline Hydration", style = MaterialTheme.typography.headlineLarge, color = palette.textPrimary)
                    Text(
                        text = if (remaining == 0) "Daily sanctuary goal fulfilled" else "$remaining ml remaining today",
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.textSecondary,
                    )
                }
                IconButton(
                    onClick = onOpenGoalDialog,
                    modifier = Modifier.testTag("adjust_hydration_goal_button"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Tune,
                        contentDescription = "Adjust daily hydration goal",
                        tint = palette.metallicStart,
                    )
                }
            }
        }

        // Sculptural Animated Crystalline Water Vessel
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                contentAlignment = Alignment.Center,
            ) {
                CrystallineWaterVessel(
                    currentMl = todayTotal,
                    goalMl = goalMl,
                    rippleTrigger = rippleTrigger,
                    vesselSize = 246.dp,
                )
            }
        }

        // One-Tap Vessel Preset Grid
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("QUICK POUR", style = MaterialTheme.typography.labelMedium, color = palette.textSecondary)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    HydrationPresets.take(2).forEach { preset ->
                        PresetPourCard(
                            label = preset.label,
                            subtitle = preset.subtitle,
                            amountMl = preset.amountMl,
                            onClick = { onLogHydration(preset.amountMl, preset.label) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("pour_preset_${preset.amountMl}"),
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    HydrationPresets.drop(2).forEach { preset ->
                        PresetPourCard(
                            label = preset.label,
                            subtitle = preset.subtitle,
                            amountMl = preset.amountMl,
                            onClick = { onLogHydration(preset.amountMl, preset.label) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("pour_preset_${preset.amountMl}"),
                        )
                    }
                }
                OutlinedButton(
                    onClick = onOpenCustomPour,
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, palette.cardBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("custom_pour_button"),
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Custom Volume Pour", style = MaterialTheme.typography.labelLarge)
                }
            }
        }

        // 7-Day Hydration Rhythm Chart
        item {
            LuxuryGlassCard {
                Text("WEEKLY RHYTHM", style = MaterialTheme.typography.labelMedium, color = palette.textSecondary)
                Spacer(Modifier.height(14.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(112.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom,
                ) {
                    weekKeys.forEach { key ->
                        val dayTotal = allLogs.filter { it.dateKey == key }.sumOf { it.amountMl }.toInt()
                        val ratio = (dayTotal.toFloat() / goalMl.coerceAtLeast(1)).coerceIn(0.06f, 1f)
                        val isToday = key == todayKey
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Bottom,
                            modifier = Modifier.weight(1f),
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(18.dp)
                                    .height((ratio * 78f).dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(
                                        if (dayTotal > 0) Brush.verticalGradient(listOf(palette.waterCrest, palette.waterTop, palette.waterBottom))
                                        else Brush.verticalGradient(listOf(palette.cardBorder.copy(alpha = 0.25f), palette.cardBorder.copy(alpha = 0.1f))),
                                    ),
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = DateHelpers.shortDayInitial(key),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isToday) palette.metallicStart else palette.textSecondary,
                            )
                        }
                    }
                }
            }
        }

        // Today's Pour Timeline
        item {
            Text(
                text = "TODAY'S POURS (${todayLogs.size})",
                style = MaterialTheme.typography.labelMedium,
                color = palette.textSecondary,
            )
        }

        if (todayLogs.isEmpty()) {
            item {
                LuxuryGlassCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.WaterDrop, contentDescription = null, tint = palette.metallicStart)
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text = "Tap any vessel above to record your first luminous pour today.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.textSecondary,
                        )
                    }
                }
            }
        } else {
            items(todayLogs, key = { it.id }) { log ->
                LuxuryGlassCard(cornerRadius = 18.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = palette.metallicMid.copy(alpha = 0.16f),
                            modifier = Modifier.size(40.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Outlined.WaterDrop,
                                    contentDescription = null,
                                    tint = palette.metallicStart,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(log.vesselLabel, style = MaterialTheme.typography.titleSmall, color = palette.textPrimary)
                            Text(log.timeLabel, style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                        }
                        Text(
                            text = "+${log.amountMl} ml",
                            style = MaterialTheme.typography.titleSmall,
                            color = palette.metallicStart,
                        )
                        IconButton(
                            onClick = { onDeleteLog(log) },
                            modifier = Modifier.testTag("delete_hydration_${log.id}"),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.DeleteOutline,
                                contentDescription = "Remove hydration entry",
                                tint = palette.textSecondary,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PresetPourCard(
    label: String,
    subtitle: String,
    amountMl: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalLuxuryPalette.current
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        color = palette.cardSurface,
        border = BorderStroke(1.dp, palette.cardBorder),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "${amountMl} ml",
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.metallicStart,
                )
                Icon(
                    imageVector = Icons.Outlined.WaterDrop,
                    contentDescription = null,
                    tint = palette.accentGlow,
                    modifier = Modifier.size(16.dp),
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(label, style = MaterialTheme.typography.titleSmall, color = palette.textPrimary, maxLines = 1)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = palette.textSecondary, maxLines = 1)
        }
    }
}

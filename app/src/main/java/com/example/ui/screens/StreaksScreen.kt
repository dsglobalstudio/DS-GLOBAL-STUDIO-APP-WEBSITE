package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.DateHelpers
import com.example.data.Habit
import com.example.data.HabitCategory
import com.example.data.HydrationLog
import com.example.data.UserProfile
import com.example.ui.UiState
import com.example.ui.components.LuxuryGlassCard
import com.example.ui.components.WeeklyStreakRing
import com.example.ui.theme.LocalLuxuryPalette

@Composable
fun StreaksScreen(
    profileState: UiState<UserProfile?>,
    habitsState: UiState<List<Habit>>,
    hydrationState: UiState<List<HydrationLog>>,
    onToggleHabitDate: (Habit, String) -> Unit,
) {
    val palette = LocalLuxuryPalette.current
    val weekKeys = DateHelpers.currentWeekKeys()
    val todayKey = DateHelpers.todayKey()

    val habits = (habitsState as? UiState.Success)?.data.orEmpty()
    val goalMl = (profileState as? UiState.Success)?.data?.dailyHydrationGoalMl?.toInt() ?: 2500
    val logs = (hydrationState as? UiState.Success)?.data.orEmpty()

    val totalTargets = habits.sumOf { it.targetPerWeek.toInt() }.coerceAtLeast(1)
    val totalCompletedThisWeek = habits.sumOf { it.completedInWeek(weekKeys) }
    val weeklyHabitRatio = if (habits.isEmpty()) 0f else (totalCompletedThisWeek.toFloat() / totalTargets).coerceIn(0f, 1f)
    val bestStreak = habits.maxOfOrNull { it.currentStreak() } ?: 0
    val hydratedDaysThisWeek = weekKeys.count { key ->
        logs.filter { it.dateKey == key }.sumOf { it.amountMl } >= goalMl
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 108.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Column {
                Text("Weekly Streak Rings", style = MaterialTheme.typography.headlineLarge, color = palette.textPrimary)
                Text(
                    text = "Tap any day circle below to update your weekly cadence.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textSecondary,
                )
            }
        }

        // Master Summary Ring Card
        item {
            LuxuryGlassCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    WeeklyStreakRing(
                        progress = weeklyHabitRatio,
                        ringSize = 132.dp,
                        strokeWidth = 9.dp,
                        centerText = "${(weeklyHabitRatio * 100).toInt()}%",
                        centerSubtext = "Week Goal",
                    )
                    Spacer(Modifier.width(18.dp))
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        StatMetricRow("Best Streak", "$bestStreak days")
                        StatMetricRow("Sealed Check-Ins", "$totalCompletedThisWeek / ${if (habits.isEmpty()) 0 else totalTargets}")
                        StatMetricRow("Hydrated Days", "$hydratedDaysThisWeek / 7")
                    }
                }
            }
        }

        // Hydration Weekly Ring Strip
        item {
            LuxuryGlassCard {
                Text("HYDRATION STREAK RINGS", style = MaterialTheme.typography.labelMedium, color = palette.textSecondary)
                Spacer(Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    weekKeys.forEach { key ->
                        val total = logs.filter { it.dateKey == key }.sumOf { it.amountMl }.toInt()
                        val ratio = (total.toFloat() / goalMl.coerceAtLeast(1)).coerceIn(0f, 1f)
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            WeeklyStreakRing(
                                progress = ratio,
                                ringSize = 40.dp,
                                strokeWidth = 3.5.dp,
                                centerText = DateHelpers.shortDayInitial(key),
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = if (total >= 1000) String.format("%.1fL", total / 1000f) else if (total > 0) "${total}m" else "—",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (key == todayKey) palette.metallicStart else palette.textSecondary,
                            )
                        }
                    }
                }
            }
        }

        // Per-Habit Interactive Weekly Streak Ring Cards
        item {
            Text(
                text = "RITUAL CADENCE (${habits.size})",
                style = MaterialTheme.typography.labelMedium,
                color = palette.textSecondary,
            )
        }

        if (habits.isEmpty()) {
            item {
                LuxuryGlassCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.AutoAwesome, contentDescription = null, tint = palette.metallicStart)
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text = "Add a ritual on the Today tab to unlock its weekly streak ring.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.textSecondary,
                        )
                    }
                }
            }
        } else {
            items(habits, key = { it.id }) { habit ->
                val weekDone = habit.completedInWeek(weekKeys)
                val target = habit.targetPerWeek.toInt().coerceIn(1, 7)
                val progress = (weekDone.toFloat() / target).coerceIn(0f, 1f)
                val streak = habit.currentStreak()

                LuxuryGlassCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        WeeklyStreakRing(
                            progress = progress,
                            ringSize = 58.dp,
                            strokeWidth = 5.dp,
                            centerText = "$weekDone/$target",
                        )
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = habit.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = palette.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = HabitCategory.fromRaw(habit.category).label,
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.textSecondary,
                            )
                        }
                        if (streak > 0) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Outlined.LocalFireDepartment,
                                    contentDescription = "Current streak",
                                    tint = palette.metallicStart,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(Modifier.width(2.dp))
                                Text("${streak}d", style = MaterialTheme.typography.labelLarge, color = palette.metallicStart)
                            }
                        }
                    }

                    Spacer(Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        weekKeys.forEach { key ->
                            val checked = habit.completedDates.contains(key)
                            val isToday = key == todayKey
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Surface(
                                    shape = CircleShape,
                                    color = if (checked) MaterialTheme.colorScheme.primary else palette.cardElevated,
                                    border = BorderStroke(
                                        width = if (isToday) 1.5.dp else 0.8.dp,
                                        color = if (checked || isToday) palette.metallicStart else palette.cardBorder.copy(alpha = 0.45f),
                                    ),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .clickable { onToggleHabitDate(habit, key) }
                                        .testTag("streak_day_${habit.id}_$key"),
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        if (checked) {
                                            Icon(
                                                imageVector = Icons.Filled.Check,
                                                contentDescription = "Completed on $key",
                                                tint = MaterialTheme.colorScheme.onPrimary,
                                                modifier = Modifier.size(16.dp),
                                            )
                                        } else {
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
                    }
                }
            }
        }
    }
}

@Composable
private fun StatMetricRow(label: String, value: String) {
    val palette = LocalLuxuryPalette.current
    Column {
        Text(value, style = MaterialTheme.typography.titleMedium, color = palette.metallicStart)
        Text(label, style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
    }
}

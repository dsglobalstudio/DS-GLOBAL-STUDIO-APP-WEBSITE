package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.DateHelpers
import com.example.data.Habit
import com.example.data.HabitCategory
import com.example.data.HydrationLog
import com.example.data.UserProfile
import com.example.ui.UiState
import com.example.ui.components.LuxuryGlassCard
import com.example.ui.components.MetallicPillBadge
import com.example.ui.components.ThemeMorphStrip
import com.example.ui.components.WeeklyStreakRing
import com.example.ui.components.habitIconForKey
import com.example.ui.theme.LocalLuxuryPalette
import com.example.ui.theme.LuxuryTheme

@Composable
fun SanctuaryHomeScreen(
    displayName: String,
    selectedTheme: LuxuryTheme,
    profileState: UiState<UserProfile?>,
    habitsState: UiState<List<Habit>>,
    hydrationState: UiState<List<HydrationLog>>,
    isSeeding: Boolean,
    onSelectTheme: (LuxuryTheme) -> Unit,
    onToggleHabitToday: (Habit) -> Unit,
    onEditHabit: (Habit) -> Unit,
    onOpenNewHabit: () -> Unit,
    onLoadSignatureRituals: () -> Unit,
    onQuickHydrate: (Int, String) -> Unit,
    onOpenHydrationTab: () -> Unit,
    onLaunchBrandFilm: () -> Unit,
) {
    val palette = LocalLuxuryPalette.current
    val todayKey = DateHelpers.todayKey()
    val weekKeys = DateHelpers.currentWeekKeys()

    val goalMl = (profileState as? UiState.Success)?.data?.dailyHydrationGoalMl?.toInt() ?: 2500
    val todayHydrationMl = (hydrationState as? UiState.Success)?.data
        ?.filter { it.dateKey == todayKey }
        ?.sumOf { it.amountMl }?.toInt() ?: 0
    val hydrationFraction = (todayHydrationMl.toFloat() / goalMl.coerceAtLeast(1)).coerceIn(0f, 1f)

    val habits = (habitsState as? UiState.Success)?.data.orEmpty()
    val completedCount = habits.count { it.completedToday(todayKey) }
    val completionFraction = if (habits.isEmpty()) 0f else completedCount.toFloat() / habits.size

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 108.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Editorial Hero Pavilion Banner
        item {
            Surface(
                shape = RoundedCornerShape(28.dp),
                border = BorderStroke(1.dp, palette.cardBorder),
                color = palette.cardSurface,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(212.dp),
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_hero_sanctuary),
                        contentDescription = "Sunlit marble pavilion sanctuary",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        palette.bgTop.copy(alpha = 0.25f),
                                        palette.bgTop.copy(alpha = 0.72f),
                                        palette.bgTop.copy(alpha = 0.92f),
                                    ),
                                ),
                            ),
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            MetallicPillBadge(
                                text = DateHelpers.greetingDateLabel().uppercase(),
                                leadingIcon = Icons.Outlined.AutoAwesome,
                            )
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = palette.bgTop.copy(alpha = 0.65f),
                                border = BorderStroke(0.8.dp, palette.cardBorder),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(50))
                                    .clickable { onLaunchBrandFilm() }
                                    .testTag("home_play_film_button"),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.PlayArrow,
                                        contentDescription = "Play Brand Film",
                                        tint = palette.metallicStart,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        text = "Film",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = palette.textPrimary,
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Welcome, ${displayName.substringBefore(' ')}",
                                    style = MaterialTheme.typography.displaySmall,
                                    color = com.example.ui.theme.WarmIvory,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = if (habits.isEmpty()) "Begin your serene ritual cadence"
                                    else "$completedCount of ${habits.size} rituals sealed today",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = com.example.ui.theme.MutedChampagne,
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            WeeklyStreakRing(
                                progress = completionFraction,
                                ringSize = 68.dp,
                                strokeWidth = 5.5.dp,
                                centerText = "${(completionFraction * 100).toInt()}%",
                            )
                        }
                    }
                }
            }
        }

        // Dynamic Theme Morph Strip
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "ATMOSPHERE",
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.textSecondary,
                )
                ThemeMorphStrip(
                    selectedTheme = selectedTheme,
                    onSelectTheme = onSelectTheme,
                )
            }
        }

        // Quick Hydration Card
        item {
            LuxuryGlassCard(onClick = onOpenHydrationTab) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    WeeklyStreakRing(
                        progress = hydrationFraction,
                        ringSize = 72.dp,
                        strokeWidth = 6.dp,
                        centerText = "${(hydrationFraction * 100).toInt()}%",
                        centerSubtext = "ml",
                    )
                    Spacer(Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Outlined.WaterDrop,
                                contentDescription = null,
                                tint = palette.metallicStart,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "Crystalline Hydration",
                                style = MaterialTheme.typography.titleMedium,
                                color = palette.textPrimary,
                            )
                        }
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "$todayHydrationMl / $goalMl ml today",
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.textSecondary,
                        )
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(50))
                                    .clickable { onQuickHydrate(250, "Fluted Glass") }
                                    .testTag("home_quick_hydrate_250"),
                            ) {
                                Text(
                                    text = "+250 ml",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = palette.cardElevated,
                                border = BorderStroke(0.8.dp, palette.cardBorder),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(50))
                                    .clickable { onQuickHydrate(500, "Elixir Vessel") }
                                    .testTag("home_quick_hydrate_500"),
                            ) {
                                Text(
                                    text = "+500 ml",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = palette.textPrimary,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                )
                            }
                        }
                    }
                }
            }
        }

        // Daily Rituals Section Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "DAILY RITUALS",
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.textSecondary,
                )
                Text(
                    text = "$completedCount / ${habits.size} Complete",
                    style = MaterialTheme.typography.labelLarge,
                    color = palette.metallicStart,
                )
            }
        }

        when (habitsState) {
            is UiState.Loading -> item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 32.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(color = palette.metallicStart)
                }
            }

            is UiState.Error -> item {
                LuxuryGlassCard {
                    Text("Unable to load rituals", style = MaterialTheme.typography.titleMedium, color = palette.dangerTone)
                    Spacer(Modifier.height(4.dp))
                    Text(habitsState.message, style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                }
            }

            is UiState.Success -> {
                if (habits.isEmpty()) {
                    item {
                        LuxuryGlassCard {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.AutoAwesome,
                                    contentDescription = null,
                                    tint = palette.metallicStart,
                                    modifier = Modifier.size(34.dp),
                                )
                                Spacer(Modifier.height(10.dp))
                                Text(
                                    text = stringResource(id = R.string.empty_habits_title),
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = palette.textPrimary,
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = stringResource(id = R.string.empty_habits_body),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = palette.textSecondary,
                                )
                                Spacer(Modifier.height(16.dp))
                                Button(
                                    onClick = onLoadSignatureRituals,
                                    enabled = !isSeeding,
                                    shape = RoundedCornerShape(50),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("load_signature_rituals_button"),
                                ) {
                                    Text(if (isSeeding) "Curating…" else stringResource(id = R.string.load_signature_rituals))
                                }
                                Spacer(Modifier.height(8.dp))
                                OutlinedButton(
                                    onClick = onOpenNewHabit,
                                    shape = RoundedCornerShape(50),
                                    border = BorderStroke(1.dp, palette.cardBorder),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("empty_new_ritual_button"),
                                ) {
                                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(stringResource(id = R.string.create_ritual))
                                }
                            }
                        }
                    }
                } else {
                    items(habits, key = { it.id }) { habit ->
                        val isDone = habit.completedToday(todayKey)
                        val streak = habit.currentStreak()
                        val checkBg by animateColorAsState(
                            targetValue = if (isDone) MaterialTheme.colorScheme.primary else palette.cardElevated,
                            animationSpec = tween(250),
                            label = "check_bg",
                        )
                        LuxuryGlassCard(
                            onClick = { onToggleHabitToday(habit) },
                            modifier = Modifier.testTag("habit_card_${habit.id}"),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                // One-tap circular check-in button
                                Surface(
                                    shape = CircleShape,
                                    color = checkBg,
                                    border = BorderStroke(1.2.dp, if (isDone) palette.metallicStart else palette.cardBorder),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .size(44.dp),
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = if (isDone) Icons.Filled.Check else habitIconForKey(habit.iconKey),
                                            contentDescription = if (isDone) "Completed" else "Check in",
                                            tint = if (isDone) MaterialTheme.colorScheme.onPrimary else palette.metallicStart,
                                            modifier = Modifier.size(20.dp),
                                        )
                                    }
                                }

                                Spacer(Modifier.width(14.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = habit.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = palette.textPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Spacer(Modifier.height(3.dp))
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    ) {
                                        Text(
                                            text = HabitCategory.fromRaw(habit.category).label,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = palette.textSecondary,
                                        )
                                        if (streak > 0) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(
                                                    imageVector = Icons.Outlined.LocalFireDepartment,
                                                    contentDescription = "Streak",
                                                    tint = palette.metallicStart,
                                                    modifier = Modifier.size(14.dp),
                                                )
                                                Spacer(Modifier.width(2.dp))
                                                Text(
                                                    text = "${streak}d",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = palette.metallicStart,
                                                )
                                            }
                                        }
                                    }
                                    Spacer(Modifier.height(8.dp))
                                    // Mini 7-day dot streak strip
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        weekKeys.forEach { key ->
                                            val doneDay = habit.completedDates.contains(key)
                                            Box(
                                                modifier = Modifier
                                                    .size(8.dp)
                                                    .clip(CircleShape)
                                                    .background(
                                                        if (doneDay) palette.metallicStart
                                                        else palette.cardBorder.copy(alpha = 0.28f),
                                                    ),
                                            )
                                        }
                                    }
                                }

                                IconButton(
                                    onClick = { onEditHabit(habit) },
                                    modifier = Modifier.testTag("edit_habit_${habit.id}"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Edit,
                                        contentDescription = "Edit ritual",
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
    }
}

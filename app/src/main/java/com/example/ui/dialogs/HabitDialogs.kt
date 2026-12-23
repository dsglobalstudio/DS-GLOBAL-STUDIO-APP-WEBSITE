package com.example.ui.dialogs

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.Habit
import com.example.data.HabitCategory
import com.example.data.ReminderKind
import com.example.data.ReminderSchedule
import com.example.ui.components.habitIconForKey
import com.example.ui.theme.LocalLuxuryPalette
import com.example.ui.theme.LuxuryTheme
import com.example.ui.theme.paletteFor

private val IconKeys = listOf("water_drop", "self_improvement", "fitness", "edit", "nights_stay", "brush", "spa", "sparkles")
private val WeekdayLabels = listOf(1 to "M", 2 to "T", 3 to "W", 4 to "T", 5 to "F", 6 to "S", 7 to "S")

@Composable
fun HabitEditorDialog(
    editingHabit: Habit?,
    onDismiss: () -> Unit,
    onSave: (title: String, category: HabitCategory, iconKey: String, targetPerWeek: Int, reminderTime: String?) -> Unit,
    onDelete: ((Habit) -> Unit)? = null,
) {
    val palette = LocalLuxuryPalette.current
    var title by remember(editingHabit) { mutableStateOf(editingHabit?.title ?: "") }
    var category by remember(editingHabit) { mutableStateOf(HabitCategory.fromRaw(editingHabit?.category)) }
    var iconKey by remember(editingHabit) { mutableStateOf(editingHabit?.iconKey ?: "sparkles") }
    var targetPerWeek by remember(editingHabit) { mutableIntStateOf(editingHabit?.targetPerWeek?.toInt() ?: 7) }
    var reminderTime by remember(editingHabit) { mutableStateOf(editingHabit?.reminderTime ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.cardElevated,
        title = {
            Text(
                text = if (editingHabit == null) "Curate New Ritual" else "Refine Ritual",
                style = MaterialTheme.typography.headlineMedium,
                color = palette.textPrimary,
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { if (it.length <= 80) title = it },
                    label = { Text("Ritual Name") },
                    placeholder = { Text("e.g., Morning Rose-Water Elixir") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("habit_title_input"),
                )

                Text("Pillar", style = MaterialTheme.typography.labelLarge, color = palette.textSecondary)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    HabitCategory.entries.forEach { item ->
                        FilterChip(
                            selected = category == item,
                            onClick = { category = item },
                            label = { Text(item.label) },
                        )
                    }
                }

                Text("Symbol", style = MaterialTheme.typography.labelLarge, color = palette.textSecondary)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    IconKeys.forEach { key ->
                        val active = iconKey == key
                        Surface(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(CircleShape)
                                .clickable { iconKey = key },
                            shape = CircleShape,
                            color = if (active) MaterialTheme.colorScheme.primaryContainer else palette.cardSurface,
                            border = BorderStroke(
                                if (active) 1.4.dp else 0.8.dp,
                                if (active) palette.metallicStart else palette.cardBorder.copy(alpha = 0.4f),
                            ),
                        ) {
                            Box(modifier = Modifier.size(44.dp), contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = habitIconForKey(key),
                                    contentDescription = key,
                                    tint = if (active) palette.metallicStart else palette.textSecondary,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    }
                }

                Column {
                    Text(
                        text = "Weekly Cadence · $targetPerWeek ${if (targetPerWeek == 1) "day" else "days"} / week",
                        style = MaterialTheme.typography.labelLarge,
                        color = palette.textSecondary,
                    )
                    Slider(
                        value = targetPerWeek.toFloat(),
                        onValueChange = { targetPerWeek = it.toInt().coerceIn(1, 7) },
                        valueRange = 1f..7f,
                        steps = 5,
                    )
                }

                OutlinedTextField(
                    value = reminderTime,
                    onValueChange = { if (it.length <= 8) reminderTime = it },
                    label = { Text("Preferred Time (optional)") },
                    placeholder = { Text("07:30") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        dismissButton = {
            Row {
                if (editingHabit != null && onDelete != null) {
                    TextButton(
                        onClick = { onDelete(editingHabit) },
                        modifier = Modifier.testTag("delete_habit_button"),
                    ) {
                        Text("Remove", color = palette.dangerTone)
                    }
                }
                TextButton(onClick = onDismiss) {
                    Text("Cancel")
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val trimmed = title.trim()
                    if (trimmed.isNotEmpty()) {
                        onSave(trimmed, category, iconKey, targetPerWeek, reminderTime.trim().ifBlank { null })
                    }
                },
                enabled = title.trim().isNotEmpty(),
                modifier = Modifier.testTag("save_habit_button"),
            ) {
                Text("Save Ritual")
            }
        },
    )
}

@Composable
fun CustomHydrationDialog(
    onDismiss: () -> Unit,
    onConfirm: (amountMl: Int, label: String) -> Unit,
) {
    val palette = LocalLuxuryPalette.current
    var amountText by remember { mutableStateOf("300") }
    var vesselLabel by remember { mutableStateOf("Bespoke Pour") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.cardElevated,
        title = {
            Text("Custom Pour", style = MaterialTheme.typography.headlineMedium, color = palette.textPrimary)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { v -> amountText = v.filter { it.isDigit() }.take(4) },
                    label = { Text("Volume (ml)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("custom_hydration_amount_input"),
                )
                OutlinedTextField(
                    value = vesselLabel,
                    onValueChange = { if (it.length <= 40) vesselLabel = it },
                    label = { Text("Vessel Note") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
        confirmButton = {
            val parsed = amountText.toIntOrNull() ?: 0
            Button(
                onClick = {
                    if (parsed in 25..3000) {
                        onConfirm(parsed, vesselLabel.trim().ifBlank { "Bespoke Pour" })
                    }
                },
                enabled = parsed in 25..3000,
                modifier = Modifier.testTag("save_custom_hydration_button"),
            ) {
                Text("Pour")
            }
        },
    )
}

@Composable
fun DailyGoalDialog(
    currentGoalMl: Int,
    onDismiss: () -> Unit,
    onSave: (Int) -> Unit,
) {
    val palette = LocalLuxuryPalette.current
    var sliderGoal by remember(currentGoalMl) { mutableIntStateOf(currentGoalMl.coerceIn(1000, 5000)) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.cardElevated,
        title = {
            Text("Daily Hydration Goal", style = MaterialTheme.typography.headlineMedium, color = palette.textPrimary)
        },
        text = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "$sliderGoal ml",
                    style = MaterialTheme.typography.displaySmall,
                    color = palette.metallicStart,
                )
                Text(
                    text = String.format("%.1f Liters per day", sliderGoal / 1000f),
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textSecondary,
                )
                Spacer(Modifier.height(12.dp))
                Slider(
                    value = sliderGoal.toFloat(),
                    onValueChange = { sliderGoal = ((it / 100f).toInt() * 100).coerceIn(1000, 5000) },
                    valueRange = 1000f..5000f,
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
        confirmButton = {
            Button(
                onClick = { onSave(sliderGoal) },
                modifier = Modifier.testTag("save_goal_button"),
            ) {
                Text("Update Goal")
            }
        },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReminderEditorSheet(
    editingReminder: ReminderSchedule?,
    onDismiss: () -> Unit,
    onSave: (
        label: String,
        kind: ReminderKind,
        hour: Int,
        minute: Int,
        daysOfWeek: List<Int>,
        enabled: Boolean,
        message: String,
    ) -> Unit,
) {
    val palette = LocalLuxuryPalette.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var label by remember(editingReminder) { mutableStateOf(editingReminder?.label ?: "Morning Hydration Chime") }
    var kind by remember(editingReminder) { mutableStateOf(ReminderKind.fromRaw(editingReminder?.kind)) }
    var message by remember(editingReminder) {
        mutableStateOf(editingReminder?.message ?: "Pause for a pure glass of water and mindful breath.")
    }
    val selectedDays = remember(editingReminder) {
        mutableStateListOf<Int>().apply {
            addAll(editingReminder?.daysOfWeek?.map { it.toInt() } ?: listOf(1, 2, 3, 4, 5, 6, 7))
        }
    }
    val timeState = rememberTimePickerState(
        initialHour = editingReminder?.hour?.toInt() ?: 9,
        initialMinute = editingReminder?.minute?.toInt() ?: 0,
        is24Hour = false,
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = palette.cardElevated,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                text = if (editingReminder == null) "Schedule Luxury Chime" else "Edit Reminder",
                style = MaterialTheme.typography.headlineMedium,
                color = palette.textPrimary,
            )

            OutlinedTextField(
                value = label,
                onValueChange = { if (it.length <= 60) label = it },
                label = { Text("Reminder Title") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("reminder_label_input"),
            )

            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ReminderKind.entries.forEach { item ->
                    FilterChip(
                        selected = kind == item,
                        onClick = { kind = item },
                        label = { Text(item.label) },
                    )
                }
            }

            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                TimePicker(state = timeState)
            }

            Text("Repeat Days", style = MaterialTheme.typography.labelLarge, color = palette.textSecondary)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                WeekdayLabels.forEach { (dayNum, letter) ->
                    val active = selectedDays.contains(dayNum)
                    Surface(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(CircleShape)
                            .clickable {
                                if (active) selectedDays.remove(dayNum) else selectedDays.add(dayNum)
                            },
                        shape = CircleShape,
                        color = if (active) MaterialTheme.colorScheme.primary else palette.cardSurface,
                        border = BorderStroke(0.9.dp, if (active) palette.metallicStart else palette.cardBorder),
                    ) {
                        Box(modifier = Modifier.size(40.dp), contentAlignment = Alignment.Center) {
                            Text(
                                text = letter,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (active) MaterialTheme.colorScheme.onPrimary else palette.textSecondary,
                            )
                        }
                    }
                }
            }

            OutlinedTextField(
                value = message,
                onValueChange = { if (it.length <= 120) message = it },
                label = { Text("Custom Message") },
                modifier = Modifier.fillMaxWidth(),
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f),
                ) { Text("Cancel") }
                Button(
                    onClick = {
                        onSave(
                            label.trim().ifBlank { "Sanctuary Reminder" },
                            kind,
                            timeState.hour,
                            timeState.minute,
                            selectedDays.toList().sorted(),
                            editingReminder?.enabled ?: true,
                            message.trim(),
                        )
                    },
                    enabled = selectedDays.isNotEmpty() && label.trim().isNotEmpty(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("save_reminder_button"),
                ) {
                    Text("Save Schedule")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ThemeGallerySheet(
    selectedTheme: LuxuryTheme,
    onSelectTheme: (LuxuryTheme) -> Unit,
    onDismiss: () -> Unit,
) {
    val activePalette = LocalLuxuryPalette.current
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = activePalette.cardElevated,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = "Morphing Luxury Palettes",
                style = MaterialTheme.typography.headlineMedium,
                color = activePalette.textPrimary,
            )
            Text(
                text = "Select an atmosphere to seamlessly morph liquid metals, silk ribbons, and light rays across the sanctuary.",
                style = MaterialTheme.typography.bodyMedium,
                color = activePalette.textSecondary,
            )
            Spacer(Modifier.height(4.dp))
            LuxuryTheme.entries.forEach { theme ->
                val p = paletteFor(theme)
                val isSelected = theme == selectedTheme
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .clickable { onSelectTheme(theme) }
                        .testTag("sheet_theme_${theme.id.lowercase()}"),
                    shape = RoundedCornerShape(20.dp),
                    color = p.bgMid,
                    border = BorderStroke(if (isSelected) 2.dp else 1.dp, if (isSelected) p.metallicStart else p.cardBorder),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(Brush.linearGradient(listOf(p.metallicStart, p.metallicMid, p.metallicEnd))),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Filled.Check,
                                    contentDescription = "Selected theme",
                                    tint = p.bgTop,
                                )
                            }
                        }
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(theme.title, style = MaterialTheme.typography.titleMedium, color = p.textPrimary)
                            Text(theme.subtitle, style = MaterialTheme.typography.bodySmall, color = p.textSecondary)
                        }
                    }
                }
            }
        }
    }
}

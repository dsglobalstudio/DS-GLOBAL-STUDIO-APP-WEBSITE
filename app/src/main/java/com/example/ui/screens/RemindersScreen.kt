package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.outlined.Alarm
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.data.ReminderKind
import com.example.data.ReminderSchedule
import com.example.notifications.ReminderScheduler
import com.example.ui.UiState
import com.example.ui.components.LuxuryGlassCard
import com.example.ui.components.MetallicPillBadge
import com.example.ui.theme.LocalLuxuryPalette

@Composable
fun RemindersScreen(
    remindersState: UiState<List<ReminderSchedule>>,
    onToggleReminder: (ReminderSchedule, Boolean) -> Unit,
    onEditReminder: (ReminderSchedule) -> Unit,
    onDeleteReminder: (ReminderSchedule) -> Unit,
    onOpenNewReminder: () -> Unit,
    onShowMessage: (String) -> Unit,
) {
    val palette = LocalLuxuryPalette.current
    val context = LocalContext.current

    var hasNotifPermission by remember {
        mutableStateOf(
            Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED,
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        hasNotifPermission = granted
        onShowMessage(
            if (granted) "Notifications enabled for your sanctuary chimes."
            else "Enable notifications in system settings to receive reminder chimes.",
        )
    }

    val reminders = (remindersState as? UiState.Success)?.data.orEmpty()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 108.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Column {
                Text("Reminder Schedules", style = MaterialTheme.typography.headlineLarge, color = palette.textPrimary)
                Text(
                    text = "Customizable chimes to preserve calm hydration and daily ritual rhythm.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textSecondary,
                )
            }
        }

        if (!hasNotifPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            item {
                LuxuryGlassCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.NotificationsNone,
                            contentDescription = null,
                            tint = palette.metallicStart,
                            modifier = Modifier.size(28.dp),
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Enable Chime Alerts", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                            Text(
                                "Allow notifications so DS Global Studio can gently remind you on schedule.",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.textSecondary,
                            )
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = { permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) },
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("grant_notifications_button"),
                    ) {
                        Text("Allow Notifications")
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Button(
                    onClick = onOpenNewReminder,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("add_reminder_button"),
                ) {
                    Text("New Schedule")
                }
                OutlinedButton(
                    onClick = {
                        if (!hasNotifPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            ReminderScheduler.sendPreviewNotification(context)
                            onShowMessage("Sent a preview sanctuary chime.")
                        }
                    },
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, palette.cardBorder),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("test_notification_button"),
                ) {
                    Icon(Icons.Outlined.NotificationsActive, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Test Chime")
                }
            }
        }

        item {
            Text(
                text = "ACTIVE SCHEDULES (${reminders.count { it.enabled }} / ${reminders.size})",
                style = MaterialTheme.typography.labelMedium,
                color = palette.textSecondary,
            )
        }

        if (reminders.isEmpty()) {
            item {
                LuxuryGlassCard {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Alarm,
                            contentDescription = null,
                            tint = palette.metallicStart,
                            modifier = Modifier.size(34.dp),
                        )
                        Spacer(Modifier.height(10.dp))
                        Text("No Chimes Scheduled Yet", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Create morning hydration cues or evening wind-down rituals tailored to your week.",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.textSecondary,
                        )
                    }
                }
            }
        } else {
            items(reminders, key = { it.id }) { reminder ->
                LuxuryGlassCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = palette.metallicMid.copy(alpha = if (reminder.enabled) 0.22f else 0.08f),
                            modifier = Modifier.size(44.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Outlined.Alarm,
                                    contentDescription = null,
                                    tint = if (reminder.enabled) palette.metallicStart else palette.textSecondary,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = reminder.formattedTime(),
                                style = MaterialTheme.typography.headlineMedium,
                                color = if (reminder.enabled) palette.textPrimary else palette.textSecondary,
                            )
                            Text(reminder.label, style = MaterialTheme.typography.titleSmall, color = palette.textPrimary)
                        }
                        Switch(
                            checked = reminder.enabled,
                            onCheckedChange = { onToggleReminder(reminder, it) },
                            modifier = Modifier.testTag("toggle_reminder_${reminder.id}"),
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            MetallicPillBadge(text = ReminderKind.fromRaw(reminder.kind).label)
                            Text(
                                text = reminder.formattedDays(),
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.textSecondary,
                            )
                        }
                        Row {
                            IconButton(
                                onClick = { onEditReminder(reminder) },
                                modifier = Modifier.testTag("edit_reminder_${reminder.id}"),
                            ) {
                                Icon(Icons.Outlined.Edit, contentDescription = "Edit reminder", tint = palette.textSecondary, modifier = Modifier.size(19.dp))
                            }
                            IconButton(
                                onClick = { onDeleteReminder(reminder) },
                                modifier = Modifier.testTag("delete_reminder_${reminder.id}"),
                            ) {
                                Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete reminder", tint = palette.dangerTone, modifier = Modifier.size(19.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

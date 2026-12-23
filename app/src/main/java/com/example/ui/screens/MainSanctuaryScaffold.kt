package com.example.ui.screens

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.TrackChanges
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.R
import com.example.auth.signOutUser
import com.example.data.Habit
import com.example.data.ReminderSchedule
import com.example.data.SanctuaryRepository
import com.example.data.ThemePreferences
import com.example.ui.SanctuaryViewModel
import com.example.ui.UiState
import com.example.ui.components.AmbientLuxuryBackdrop
import com.example.ui.components.LiquidGoldWordmark
import com.example.ui.dialogs.CustomHydrationDialog
import com.example.ui.dialogs.DailyGoalDialog
import com.example.ui.dialogs.HabitEditorDialog
import com.example.ui.dialogs.ReminderEditorSheet
import com.example.ui.dialogs.ThemeGallerySheet
import com.example.ui.theme.LocalLuxuryPalette
import com.example.ui.theme.LuxuryTheme
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

private enum class SanctuaryTab(
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
) {
    TODAY(R.string.nav_today, Icons.Filled.Home, Icons.Outlined.Home, "nav_today"),
    HYDRATE(R.string.nav_hydrate, Icons.Filled.WaterDrop, Icons.Outlined.WaterDrop, "nav_hydrate"),
    STREAKS(R.string.nav_streaks, Icons.Filled.TrackChanges, Icons.Outlined.TrackChanges, "nav_streaks"),
    REMINDERS(R.string.nav_reminders, Icons.Filled.Notifications, Icons.Outlined.Notifications, "nav_reminders"),
    STUDIO(R.string.nav_studio, Icons.Filled.AutoAwesome, Icons.Outlined.AutoAwesome, "nav_studio"),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainSanctuaryScaffold(
    currentUserId: String,
    displayName: String,
    selectedTheme: LuxuryTheme,
    themePreferences: ThemePreferences,
    onThemeChanged: (LuxuryTheme) -> Unit,
    onLaunchBrandFilm: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }

    val viewModel: SanctuaryViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                SanctuaryViewModel(
                    repository = SanctuaryRepository(db),
                    currentUserId = currentUserId,
                    displayName = displayName,
                    themePreferences = themePreferences,
                    appContext = app.applicationContext,
                )
            }
        },
    )

    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val habitsState by viewModel.habitsState.collectAsStateWithLifecycle()
    val hydrationState by viewModel.hydrationState.collectAsStateWithLifecycle()
    val remindersState by viewModel.remindersState.collectAsStateWithLifecycle()
    val toastMessage by viewModel.toastMessage.collectAsStateWithLifecycle()
    val rippleTrigger by viewModel.rippleTrigger.collectAsStateWithLifecycle()
    val isSeeding by viewModel.isSeeding.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(toastMessage) {
        val msg = toastMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearToast()
        }
    }

    var currentTab by remember { mutableStateOf(SanctuaryTab.TODAY) }
    var showHabitDialog by remember { mutableStateOf(false) }
    var editingHabit by remember { mutableStateOf<Habit?>(null) }
    var showCustomPourDialog by remember { mutableStateOf(false) }
    var showGoalDialog by remember { mutableStateOf(false) }
    var showReminderSheet by remember { mutableStateOf(false) }
    var editingReminder by remember { mutableStateOf<ReminderSchedule?>(null) }
    var showThemeSheet by remember { mutableStateOf(false) }
    var showOverflowMenu by remember { mutableStateOf(false) }

    val palette = LocalLuxuryPalette.current
    val goalMl = (profileState as? UiState.Success)?.data?.dailyHydrationGoalMl?.toInt() ?: 2500

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isExpandedWidth = maxWidth >= 700.dp

        AmbientLuxuryBackdrop()

        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent,
                        titleContentColor = palette.textPrimary,
                    ),
                    title = {
                        LiquidGoldWordmark(
                            text = "DS GLOBAL STUDIO",
                            fontSize = 16f,
                            letterSpacing = 3.2f,
                        )
                    },
                    actions = {
                        IconButton(
                            onClick = { showThemeSheet = true },
                            modifier = Modifier.testTag("open_theme_gallery_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Palette,
                                contentDescription = "Switch luxury theme",
                                tint = palette.metallicStart,
                            )
                        }
                        Box {
                            IconButton(
                                onClick = { showOverflowMenu = true },
                                modifier = Modifier.testTag("account_menu_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Outlined.Logout,
                                    contentDescription = "Account menu",
                                    tint = palette.textSecondary,
                                )
                            }
                            DropdownMenu(
                                expanded = showOverflowMenu,
                                onDismissRequest = { showOverflowMenu = false },
                            ) {
                                DropdownMenuItem(
                                    text = { Text(stringResource(id = R.string.sign_out)) },
                                    onClick = {
                                        showOverflowMenu = false
                                        signOutUser(credentialManager, scope)
                                    },
                                )
                            }
                        }
                    },
                )
            },
            bottomBar = {
                if (!isExpandedWidth) {
                    NavigationBar(
                        containerColor = palette.navContainer,
                        tonalElevation = 0.dp,
                    ) {
                        SanctuaryTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = stringResource(id = tab.labelRes),
                                        modifier = Modifier.size(22.dp),
                                    )
                                },
                                label = {
                                    Text(
                                        text = stringResource(id = tab.labelRes),
                                        style = MaterialTheme.typography.labelSmall,
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.onPrimary,
                                    selectedTextColor = palette.metallicStart,
                                    indicatorColor = MaterialTheme.colorScheme.primary,
                                    unselectedIconColor = palette.textSecondary,
                                    unselectedTextColor = palette.textSecondary,
                                ),
                                modifier = Modifier.testTag(tab.testTag),
                            )
                        }
                    }
                }
            },
            floatingActionButton = {
                when (currentTab) {
                    SanctuaryTab.TODAY -> FloatingActionButton(
                        onClick = {
                            editingHabit = null
                            showHabitDialog = true
                        },
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.testTag("fab_add_habit"),
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = "Add new ritual")
                    }

                    SanctuaryTab.REMINDERS -> FloatingActionButton(
                        onClick = {
                            editingReminder = null
                            showReminderSheet = true
                        },
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.testTag("fab_add_reminder"),
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = "Add new reminder")
                    }

                    else -> Unit
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (isExpandedWidth) {
                    NavigationRail(
                        containerColor = palette.navContainer,
                        modifier = Modifier.fillMaxHeight(),
                    ) {
                        SanctuaryTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = stringResource(id = tab.labelRes),
                                    )
                                },
                                label = { Text(stringResource(id = tab.labelRes)) },
                                modifier = Modifier.testTag(tab.testTag),
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .widthIn(max = 680.dp),
                    ) {
                        Crossfade(
                            targetState = currentTab,
                            animationSpec = tween(durationMillis = 260),
                            label = "sanctuary_tab_switch",
                        ) { tab ->
                            when (tab) {
                                SanctuaryTab.TODAY -> SanctuaryHomeScreen(
                                    displayName = displayName,
                                    selectedTheme = selectedTheme,
                                    profileState = profileState,
                                    habitsState = habitsState,
                                    hydrationState = hydrationState,
                                    isSeeding = isSeeding,
                                    onSelectTheme = {
                                        onThemeChanged(it)
                                        viewModel.setTheme(it)
                                    },
                                    onToggleHabitToday = { viewModel.toggleHabitDate(it) },
                                    onEditHabit = {
                                        editingHabit = it
                                        showHabitDialog = true
                                    },
                                    onOpenNewHabit = {
                                        editingHabit = null
                                        showHabitDialog = true
                                    },
                                    onLoadSignatureRituals = { viewModel.loadSignatureRituals() },
                                    onQuickHydrate = { amt, label -> viewModel.logHydration(amt, label) },
                                    onOpenHydrationTab = { currentTab = SanctuaryTab.HYDRATE },
                                    onLaunchBrandFilm = onLaunchBrandFilm,
                                )

                                SanctuaryTab.HYDRATE -> HydrationScreen(
                                    profileState = profileState,
                                    hydrationState = hydrationState,
                                    rippleTrigger = rippleTrigger,
                                    onLogHydration = { amt, label -> viewModel.logHydration(amt, label) },
                                    onDeleteLog = { viewModel.deleteHydrationLog(it) },
                                    onOpenCustomPour = { showCustomPourDialog = true },
                                    onOpenGoalDialog = { showGoalDialog = true },
                                )

                                SanctuaryTab.STREAKS -> StreaksScreen(
                                    profileState = profileState,
                                    habitsState = habitsState,
                                    hydrationState = hydrationState,
                                    onToggleHabitDate = { habit, dateKey -> viewModel.toggleHabitDate(habit, dateKey) },
                                )

                                SanctuaryTab.REMINDERS -> RemindersScreen(
                                    remindersState = remindersState,
                                    onToggleReminder = { rem, enabled -> viewModel.toggleReminder(rem, enabled) },
                                    onEditReminder = {
                                        editingReminder = it
                                        showReminderSheet = true
                                    },
                                    onDeleteReminder = { viewModel.deleteReminder(it) },
                                    onOpenNewReminder = {
                                        editingReminder = null
                                        showReminderSheet = true
                                    },
                                    onShowMessage = { msg ->
                                        // Use local snackbar directly
                                        scope.launch { snackbarHostState.showSnackbar(msg) }
                                    },
                                )

                                SanctuaryTab.STUDIO -> StudioShowcaseScreen(
                                    selectedTheme = selectedTheme,
                                    onSelectTheme = {
                                        onThemeChanged(it)
                                        viewModel.setTheme(it)
                                    },
                                    onLaunchBrandFilm = onLaunchBrandFilm,
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showHabitDialog) {
        HabitEditorDialog(
            editingHabit = editingHabit,
            onDismiss = {
                showHabitDialog = false
                editingHabit = null
            },
            onSave = { title, category, iconKey, target, reminderTime ->
                val existing = editingHabit
                if (existing == null) {
                    viewModel.createHabit(title, category, iconKey, target, reminderTime)
                } else {
                    viewModel.updateHabit(existing.id, title, category, iconKey, target, reminderTime)
                }
                showHabitDialog = false
                editingHabit = null
            },
            onDelete = { habit ->
                viewModel.deleteHabit(habit)
                showHabitDialog = false
                editingHabit = null
            },
        )
    }

    if (showCustomPourDialog) {
        CustomHydrationDialog(
            onDismiss = { showCustomPourDialog = false },
            onConfirm = { amount, label ->
                viewModel.logHydration(amount, label)
                showCustomPourDialog = false
            },
        )
    }

    if (showGoalDialog) {
        DailyGoalDialog(
            currentGoalMl = goalMl,
            onDismiss = { showGoalDialog = false },
            onSave = { newGoal ->
                viewModel.updateDailyGoal(newGoal)
                showGoalDialog = false
            },
        )
    }

    if (showReminderSheet) {
        ReminderEditorSheet(
            editingReminder = editingReminder,
            onDismiss = {
                showReminderSheet = false
                editingReminder = null
            },
            onSave = { label, kind, hour, minute, days, enabled, message ->
                viewModel.saveReminder(editingReminder, label, kind, hour, minute, days, enabled, message)
                showReminderSheet = false
                editingReminder = null
            },
        )
    }

    if (showThemeSheet) {
        ThemeGallerySheet(
            selectedTheme = selectedTheme,
            onSelectTheme = { theme ->
                onThemeChanged(theme)
                viewModel.setTheme(theme)
            },
            onDismiss = { showThemeSheet = false },
        )
    }
}

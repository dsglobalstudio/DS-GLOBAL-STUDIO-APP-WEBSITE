package com.example.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.DateHelpers
import com.example.data.Habit
import com.example.data.HabitCategory
import com.example.data.HydrationLog
import com.example.data.ReminderKind
import com.example.data.ReminderSchedule
import com.example.data.SanctuaryRepository
import com.example.data.ThemePreferences
import com.example.data.UserProfile
import com.example.notifications.ReminderScheduler
import com.example.ui.theme.LuxuryTheme
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

class SanctuaryViewModel(
    private val repository: SanctuaryRepository,
    private val currentUserId: String,
    private val displayName: String,
    private val themePreferences: ThemePreferences,
    private val appContext: Context,
) : ViewModel() {

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private val _rippleTrigger = MutableStateFlow(0)
    val rippleTrigger: StateFlow<Int> = _rippleTrigger.asStateFlow()

    private val _isSeeding = MutableStateFlow(false)
    val isSeeding: StateFlow<Boolean> = _isSeeding.asStateFlow()

    val profileState: StateFlow<UiState<UserProfile?>> =
        repository.observeProfile(currentUserId)
            .map<UserProfile?, UiState<UserProfile?>> { profile ->
                if (profile != null) {
                    val theme = LuxuryTheme.fromId(profile.preferredTheme)
                    viewModelScope.launch { themePreferences.saveTheme(theme) }
                }
                UiState.Success(profile)
            }
            .catch { error -> handleStreamError(error, "Unable to load profile") { emit(UiState.Error(it)) } }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading,
            )

    val habitsState: StateFlow<UiState<List<Habit>>> =
        repository.observeHabits(currentUserId)
            .map<List<Habit>, UiState<List<Habit>>> { UiState.Success(it) }
            .catch { error -> handleStreamError(error, "Unable to load habits") { emit(UiState.Error(it)) } }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading,
            )

    val hydrationState: StateFlow<UiState<List<HydrationLog>>> =
        repository.observeHydrationLogs(currentUserId)
            .map<List<HydrationLog>, UiState<List<HydrationLog>>> { UiState.Success(it) }
            .catch { error -> handleStreamError(error, "Unable to load hydration logs") { emit(UiState.Error(it)) } }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading,
            )

    val remindersState: StateFlow<UiState<List<ReminderSchedule>>> =
        repository.observeReminders(currentUserId)
            .map<List<ReminderSchedule>, UiState<List<ReminderSchedule>>> { list ->
                list.forEach { ReminderScheduler.syncReminder(appContext, it) }
                UiState.Success(list)
            }
            .catch { error -> handleStreamError(error, "Unable to load reminders") { emit(UiState.Error(it)) } }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading,
            )

    init {
        viewModelScope.launch {
            repository.ensureProfile(currentUserId, displayName, LuxuryTheme.OBSIDIAN_GOLD)
        }
    }

    private suspend fun handleStreamError(
        error: Throwable,
        fallback: String,
        onError: suspend (String) -> Unit,
    ) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val root = firestoreError ?: error
        onError(root.localizedMessage ?: fallback)
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    fun setTheme(theme: LuxuryTheme) {
        viewModelScope.launch {
            themePreferences.saveTheme(theme)
            repository.updatePreferredTheme(currentUserId, theme).onFailure {
                _toastMessage.value = it.localizedMessage ?: "Couldn't sync theme preference."
            }
        }
    }

    fun toggleHabitDate(habit: Habit, dateKey: String = DateHelpers.todayKey()) {
        viewModelScope.launch {
            repository.toggleHabitDate(currentUserId, habit, dateKey)
                .onSuccess {
                    if (dateKey == DateHelpers.todayKey() && !habit.completedToday(dateKey)) {
                        _toastMessage.value = "Ritual sealed · ${habit.title}"
                    }
                }
                .onFailure {
                    _toastMessage.value = it.localizedMessage ?: "Couldn't update ritual."
                }
        }
    }

    fun createHabit(
        title: String,
        category: HabitCategory,
        iconKey: String,
        targetPerWeek: Int,
        reminderTime: String?,
    ) {
        val currentCount = (habitsState.value as? UiState.Success)?.data?.size ?: 0
        viewModelScope.launch {
            repository.createHabit(
                userId = currentUserId,
                title = title,
                category = category,
                iconKey = iconKey,
                targetPerWeek = targetPerWeek,
                reminderTime = reminderTime,
                sortOrder = currentCount,
            ).onSuccess {
                _toastMessage.value = "Added \"$title\" to your sanctuary."
            }.onFailure {
                _toastMessage.value = it.localizedMessage ?: "Couldn't create ritual."
            }
        }
    }

    fun updateHabit(
        habitId: String,
        title: String,
        category: HabitCategory,
        iconKey: String,
        targetPerWeek: Int,
        reminderTime: String?,
    ) {
        viewModelScope.launch {
            repository.updateHabit(
                userId = currentUserId,
                habitId = habitId,
                title = title,
                category = category,
                iconKey = iconKey,
                targetPerWeek = targetPerWeek,
                reminderTime = reminderTime,
            ).onSuccess {
                _toastMessage.value = "Updated \"$title\"."
            }.onFailure {
                _toastMessage.value = it.localizedMessage ?: "Couldn't update ritual."
            }
        }
    }

    fun deleteHabit(habit: Habit) {
        viewModelScope.launch {
            repository.deleteHabit(currentUserId, habit.id)
                .onSuccess { _toastMessage.value = "Removed \"${habit.title}\"." }
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Couldn't delete ritual." }
        }
    }

    fun loadSignatureRituals() {
        if (_isSeeding.value) return
        val existingCount = (habitsState.value as? UiState.Success)?.data?.size ?: 0
        viewModelScope.launch {
            _isSeeding.value = true
            repository.loadSignatureRituals(currentUserId, existingCount)
                .onSuccess { _toastMessage.value = "Signature rituals added to your sanctuary." }
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Couldn't load signature rituals." }
            _isSeeding.value = false
        }
    }

    fun logHydration(amountMl: Int, vesselLabel: String) {
        viewModelScope.launch {
            repository.logHydration(currentUserId, amountMl, vesselLabel)
                .onSuccess {
                    _rippleTrigger.value += 1
                    _toastMessage.value = "+${amountMl} ml · $vesselLabel"
                }
                .onFailure {
                    _toastMessage.value = it.localizedMessage ?: "Couldn't log hydration."
                }
        }
    }

    fun deleteHydrationLog(log: HydrationLog) {
        viewModelScope.launch {
            repository.deleteHydrationLog(currentUserId, log.id)
                .onSuccess { _toastMessage.value = "Removed ${log.amountMl} ml entry." }
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Couldn't remove entry." }
        }
    }

    fun updateDailyGoal(goalMl: Int) {
        viewModelScope.launch {
            repository.updateDailyGoal(currentUserId, goalMl)
                .onSuccess { _toastMessage.value = "Daily hydration goal set to $goalMl ml." }
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Couldn't update daily goal." }
        }
    }

    fun saveReminder(
        existing: ReminderSchedule?,
        label: String,
        kind: ReminderKind,
        hour: Int,
        minute: Int,
        daysOfWeek: List<Int>,
        enabled: Boolean,
        message: String,
    ) {
        viewModelScope.launch {
            repository.saveReminder(
                userId = currentUserId,
                existingId = existing?.id,
                label = label,
                kind = kind,
                hour = hour,
                minute = minute,
                daysOfWeek = daysOfWeek,
                enabled = enabled,
                message = message,
                existingRequestCode = existing?.requestCode,
            ).onSuccess { saved ->
                ReminderScheduler.syncReminder(appContext, saved)
                _toastMessage.value = if (saved.enabled) {
                    "Reminder scheduled for ${saved.formattedTime()}."
                } else {
                    "Reminder saved (paused)."
                }
            }.onFailure {
                _toastMessage.value = it.localizedMessage ?: "Couldn't save reminder."
            }
        }
    }

    fun toggleReminder(reminder: ReminderSchedule, enabled: Boolean) {
        viewModelScope.launch {
            repository.toggleReminderEnabled(currentUserId, reminder.id, enabled)
                .onSuccess {
                    ReminderScheduler.syncReminder(appContext, reminder.copy(enabled = enabled))
                }
                .onFailure {
                    _toastMessage.value = it.localizedMessage ?: "Couldn't update reminder."
                }
        }
    }

    fun deleteReminder(reminder: ReminderSchedule) {
        viewModelScope.launch {
            ReminderScheduler.cancel(appContext, reminder.requestCode.toInt())
            repository.deleteReminder(currentUserId, reminder.id)
                .onSuccess { _toastMessage.value = "Deleted \"${reminder.label}\"." }
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Couldn't delete reminder." }
        }
    }

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}

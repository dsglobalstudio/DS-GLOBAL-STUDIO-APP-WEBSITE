package com.example.data

import android.content.Context
import com.example.R
import com.example.ui.theme.LuxuryTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlin.math.abs

class SanctuaryRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth,
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id),
        ),
    )

    private fun requireMatchingUid(expectedUserId: String): String {
        val uid = auth.currentUser?.uid
            ?: throw IllegalStateException("Please sign in with Google to save your sanctuary data.")
        check(uid == expectedUserId) { "Account changed; please reload your sanctuary." }
        return uid
    }

    private fun profileDoc(userId: String) =
        db.collection("users").document(userId).collection("profile").document("settings")

    private fun habitsCol(userId: String) =
        db.collection("users").document(userId).collection("habits")

    private fun hydrationCol(userId: String) =
        db.collection("users").document(userId).collection("hydrationLogs")

    private fun remindersCol(userId: String) =
        db.collection("users").document(userId).collection("reminders")

    // --- Real-time Streams ---

    fun observeProfile(userId: String): Flow<UserProfile?> =
        profileDoc(userId)
            .snapshots()
            .map { snap ->
                if (!snap.exists()) null
                else snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
            .catch { error ->
                logIfStillSignedIn(error, OperationType.GET, "users/$userId/profile/settings", userId)
                throw error
            }

    fun observeHabits(userId: String): Flow<List<Habit>> =
        habitsCol(userId)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(Habit::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .filter { !it.archived }
                    .sortedWith(compareBy<Habit> { it.sortOrder }.thenBy { it.title.lowercase() })
            }
            .catch { error ->
                logIfStillSignedIn(error, OperationType.LIST, "users/$userId/habits", userId)
                throw error
            }

    fun observeHydrationLogs(userId: String): Flow<List<HydrationLog>> =
        hydrationCol(userId)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(HydrationLog::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .catch { error ->
                logIfStillSignedIn(error, OperationType.LIST, "users/$userId/hydrationLogs", userId)
                throw error
            }

    fun observeReminders(userId: String): Flow<List<ReminderSchedule>> =
        remindersCol(userId)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(ReminderSchedule::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedWith(compareBy<ReminderSchedule> { it.hour }.thenBy { it.minute })
            }
            .catch { error ->
                logIfStillSignedIn(error, OperationType.LIST, "users/$userId/reminders", userId)
                throw error
            }

    private fun logIfStillSignedIn(
        error: Throwable,
        operationType: OperationType,
        path: String,
        expectedUid: String,
    ) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val root = firestoreError ?: (error as? Exception)
        if (root != null && auth.currentUser?.uid == expectedUid) {
            handleFirestoreError(root, operationType, path)
        }
    }

    // --- Profile Mutations ---

    suspend fun ensureProfile(
        userId: String,
        displayName: String,
        defaultTheme: LuxuryTheme,
    ): Result<Unit> {
        val path = "users/$userId/profile/settings"
        return try {
            val uid = requireMatchingUid(userId)
            val docRef = profileDoc(uid)
            val existing = docRef.get().await()
            if (!existing.exists()) {
                val safeName = displayName.trim().ifBlank { "Guest" }.take(80)
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "displayName" to safeName,
                        "dailyHydrationGoalMl" to 2500L,
                        "preferredTheme" to defaultTheme.id,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateDailyGoal(userId: String, goalMl: Int): Result<Unit> {
        val path = "users/$userId/profile/settings"
        return try {
            val uid = requireMatchingUid(userId)
            val clamped = goalMl.coerceIn(500, 10000).toLong()
            val ref = profileDoc(uid)
            val snap = ref.get().await()
            if (snap.exists()) {
                ref.update(
                    mapOf(
                        "dailyHydrationGoalMl" to clamped,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                ).await()
            } else {
                ref.set(
                    mapOf(
                        "userId" to uid,
                        "displayName" to (auth.currentUser?.displayName?.take(80) ?: "Guest"),
                        "dailyHydrationGoalMl" to clamped,
                        "preferredTheme" to LuxuryTheme.OBSIDIAN_GOLD.id,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updatePreferredTheme(userId: String, theme: LuxuryTheme): Result<Unit> {
        val path = "users/$userId/profile/settings"
        return try {
            val uid = requireMatchingUid(userId)
            val ref = profileDoc(uid)
            val snap = ref.get().await()
            if (snap.exists()) {
                ref.update(
                    mapOf(
                        "preferredTheme" to theme.id,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                ).await()
            } else {
                ref.set(
                    mapOf(
                        "userId" to uid,
                        "displayName" to (auth.currentUser?.displayName?.take(80) ?: "Guest"),
                        "dailyHydrationGoalMl" to 2500L,
                        "preferredTheme" to theme.id,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- Habit Mutations ---

    suspend fun createHabit(
        userId: String,
        title: String,
        category: HabitCategory,
        iconKey: String,
        targetPerWeek: Int,
        reminderTime: String?,
        sortOrder: Int,
    ): Result<Unit> {
        val path = "users/$userId/habits"
        return try {
            val uid = requireMatchingUid(userId)
            val cleanTitle = title.trim().take(80)
            require(cleanTitle.isNotEmpty()) { "Habit title cannot be empty." }
            val safeReminder = reminderTime?.trim()?.take(8)?.ifBlank { null }
            val payload = mutableMapOf<String, Any?>(
                "userId" to uid,
                "title" to cleanTitle,
                "category" to category.name,
                "iconKey" to iconKey.take(40).ifBlank { "sparkles" },
                "targetPerWeek" to targetPerWeek.coerceIn(1, 7).toLong(),
                "reminderTime" to safeReminder,
                "completedDates" to emptyList<String>(),
                "archived" to false,
                "sortOrder" to sortOrder.coerceIn(0, 1000).toLong(),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            ).filterValues { it != null }
            habitsCol(uid).document().set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateHabit(
        userId: String,
        habitId: String,
        title: String,
        category: HabitCategory,
        iconKey: String,
        targetPerWeek: Int,
        reminderTime: String?,
    ): Result<Unit> {
        val path = "users/$userId/habits/$habitId"
        return try {
            val uid = requireMatchingUid(userId)
            require(habitId.isNotBlank()) { "Habit ID required." }
            val cleanTitle = title.trim().take(80)
            require(cleanTitle.isNotEmpty()) { "Habit title cannot be empty." }
            val safeReminder = reminderTime?.trim()?.take(8)?.ifBlank { null }
            val updates = mutableMapOf<String, Any>(
                "title" to cleanTitle,
                "category" to category.name,
                "iconKey" to iconKey.take(40).ifBlank { "sparkles" },
                "targetPerWeek" to targetPerWeek.coerceIn(1, 7).toLong(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            if (safeReminder != null) {
                updates["reminderTime"] = safeReminder
            }
            habitsCol(uid).document(habitId).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleHabitDate(userId: String, habit: Habit, dateKey: String): Result<Unit> {
        val path = "users/$userId/habits/${habit.id}"
        return try {
            val uid = requireMatchingUid(userId)
            require(habit.id.isNotBlank()) { "Habit ID required." }
            val current = habit.completedDates.toMutableList()
            if (current.contains(dateKey)) {
                current.remove(dateKey)
            } else {
                current.add(dateKey)
            }
            val bounded = current.distinct().sorted().takeLast(400)
            habitsCol(uid).document(habit.id).update(
                mapOf(
                    "completedDates" to bounded,
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteHabit(userId: String, habitId: String): Result<Unit> {
        val path = "users/$userId/habits/$habitId"
        return try {
            val uid = requireMatchingUid(userId)
            habitsCol(uid).document(habitId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun loadSignatureRituals(userId: String, existingCount: Int): Result<Unit> {
        val path = "users/$userId/habits"
        return try {
            val uid = requireMatchingUid(userId)
            val batch = db.batch()
            SignatureHabitTemplates.forEachIndexed { index, template ->
                val ref = habitsCol(uid).document()
                val payload = mutableMapOf<String, Any?>(
                    "userId" to uid,
                    "title" to template.title,
                    "category" to template.category.name,
                    "iconKey" to template.iconKey,
                    "targetPerWeek" to template.targetPerWeek.toLong(),
                    "reminderTime" to template.reminderTime,
                    "completedDates" to emptyList<String>(),
                    "archived" to false,
                    "sortOrder" to (existingCount + index).coerceIn(0, 1000).toLong(),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ).filterValues { it != null }
                batch.set(ref, payload)
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // --- Hydration Mutations ---

    suspend fun logHydration(
        userId: String,
        amountMl: Int,
        vesselLabel: String,
        dateKey: String = DateHelpers.todayKey(),
        timeLabel: String = DateHelpers.nowTimeLabel(),
    ): Result<Unit> {
        val path = "users/$userId/hydrationLogs"
        return try {
            val uid = requireMatchingUid(userId)
            val safeAmount = amountMl.coerceIn(25, 3000).toLong()
            val safeVessel = vesselLabel.trim().take(40).ifBlank { "Crystal Glass" }
            hydrationCol(uid).document().set(
                mapOf(
                    "userId" to uid,
                    "amountMl" to safeAmount,
                    "vesselLabel" to safeVessel,
                    "dateKey" to dateKey,
                    "timeLabel" to timeLabel.take(16),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteHydrationLog(userId: String, logId: String): Result<Unit> {
        val path = "users/$userId/hydrationLogs/$logId"
        return try {
            val uid = requireMatchingUid(userId)
            hydrationCol(uid).document(logId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- Reminder Mutations ---

    suspend fun saveReminder(
        userId: String,
        existingId: String?,
        label: String,
        kind: ReminderKind,
        hour: Int,
        minute: Int,
        daysOfWeek: List<Int>,
        enabled: Boolean,
        message: String,
        existingRequestCode: Long?,
    ): Result<ReminderSchedule> {
        val path = "users/$userId/reminders/${existingId ?: "new"}"
        return try {
            val uid = requireMatchingUid(userId)
            val cleanLabel = label.trim().take(60).ifBlank { "Sanctuary Reminder" }
            val cleanMsg = message.trim().take(120)
            val cleanDays = daysOfWeek.filter { it in 1..7 }.distinct().sorted().map { it.toLong() }
            val docRef = if (existingId.isNullOrBlank()) {
                remindersCol(uid).document()
            } else {
                remindersCol(uid).document(existingId)
            }
            val code = existingRequestCode ?: ((abs(docRef.id.hashCode()) % 900000) + 1000).toLong()
            if (existingId.isNullOrBlank()) {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "label" to cleanLabel,
                        "kind" to kind.name,
                        "hour" to hour.coerceIn(0, 23).toLong(),
                        "minute" to minute.coerceIn(0, 59).toLong(),
                        "daysOfWeek" to cleanDays,
                        "enabled" to enabled,
                        "message" to cleanMsg,
                        "requestCode" to code,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                ).await()
            } else {
                docRef.update(
                    mapOf(
                        "label" to cleanLabel,
                        "kind" to kind.name,
                        "hour" to hour.coerceIn(0, 23).toLong(),
                        "minute" to minute.coerceIn(0, 59).toLong(),
                        "daysOfWeek" to cleanDays,
                        "enabled" to enabled,
                        "message" to cleanMsg,
                        "requestCode" to code,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                ).await()
            }
            Result.success(
                ReminderSchedule(
                    id = docRef.id,
                    userId = uid,
                    label = cleanLabel,
                    kind = kind.name,
                    hour = hour.coerceIn(0, 23).toLong(),
                    minute = minute.coerceIn(0, 59).toLong(),
                    daysOfWeek = cleanDays,
                    enabled = enabled,
                    message = cleanMsg,
                    requestCode = code,
                ),
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (existingId == null) OperationType.CREATE else OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleReminderEnabled(
        userId: String,
        reminderId: String,
        enabled: Boolean,
    ): Result<Unit> {
        val path = "users/$userId/reminders/$reminderId"
        return try {
            val uid = requireMatchingUid(userId)
            remindersCol(uid).document(reminderId).update(
                mapOf(
                    "enabled" to enabled,
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteReminder(userId: String, reminderId: String): Result<Unit> {
        val path = "users/$userId/reminders/$reminderId"
        return try {
            val uid = requireMatchingUid(userId)
            remindersCol(uid).document(reminderId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }
}

package com.example.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.example.data.ReminderSchedule
import java.util.Calendar

object ReminderScheduler {

    fun syncReminder(context: Context, reminder: ReminderSchedule) {
        if (!reminder.enabled || reminder.daysOfWeek.isEmpty()) {
            cancel(context, reminder.requestCode.toInt())
            return
        }
        val body = reminder.message.ifBlank {
            when (reminder.kind) {
                "HYDRATION" -> "Take a serene pause for a crystalline glass of water."
                "HABIT" -> "Your daily DS Global Studio ritual is awaiting your check-in."
                else -> "Return to stillness inside your daily sanctuary."
            }
        }
        scheduleRaw(
            context = context,
            requestCode = reminder.requestCode.toInt(),
            title = reminder.label,
            message = body,
            hour = reminder.hour.toInt(),
            minute = reminder.minute.toInt(),
            daysOfWeek = reminder.daysOfWeek.map { it.toInt() },
        )
    }

    fun scheduleRaw(
        context: Context,
        requestCode: Int,
        title: String,
        message: String,
        hour: Int,
        minute: Int,
        daysOfWeek: List<Int>,
    ) {
        val alarmManager = context.getSystemService(AlarmManager::class.java) ?: return
        val nextTriggerMillis = computeNextTriggerMillis(hour, minute, daysOfWeek) ?: return

        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra(ReminderReceiver.EXTRA_TITLE, title)
            putExtra(ReminderReceiver.EXTRA_MESSAGE, message)
            putExtra(ReminderReceiver.EXTRA_REQUEST_CODE, requestCode)
            putExtra(ReminderReceiver.EXTRA_HOUR, hour)
            putExtra(ReminderReceiver.EXTRA_MINUTE, minute)
            putExtra(ReminderReceiver.EXTRA_DAYS, daysOfWeek.toIntArray())
        }
        val pending = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, nextTriggerMillis, pending)
    }

    fun cancel(context: Context, requestCode: Int) {
        val alarmManager = context.getSystemService(AlarmManager::class.java) ?: return
        val intent = Intent(context, ReminderReceiver::class.java)
        val pending = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE,
        ) ?: return
        alarmManager.cancel(pending)
        pending.cancel()
    }

    fun sendPreviewNotification(context: Context) {
        ReminderReceiver.showNotification(
            context = context,
            notificationId = 900900,
            title = "DS Global Studio",
            message = "A luminous moment of stillness — replenish with pure water and complete today's rituals.",
        )
    }

    private fun computeNextTriggerMillis(hour: Int, minute: Int, daysOfWeek: List<Int>): Long? {
        val validIsoDays = daysOfWeek.filter { it in 1..7 }.toSet()
        if (validIsoDays.isEmpty()) return null
        val nowMillis = System.currentTimeMillis() + 15_000L
        val safeHour = hour.coerceIn(0, 23)
        val safeMinute = minute.coerceIn(0, 59)

        for (offset in 0..7) {
            val cal = Calendar.getInstance().apply {
                add(Calendar.DAY_OF_YEAR, offset)
                set(Calendar.HOUR_OF_DAY, safeHour)
                set(Calendar.MINUTE, safeMinute)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            val isoDay = when (cal.get(Calendar.DAY_OF_WEEK)) {
                Calendar.MONDAY -> 1
                Calendar.TUESDAY -> 2
                Calendar.WEDNESDAY -> 3
                Calendar.THURSDAY -> 4
                Calendar.FRIDAY -> 5
                Calendar.SATURDAY -> 6
                Calendar.SUNDAY -> 7
                else -> 1
            }
            if (cal.timeInMillis > nowMillis && validIsoDays.contains(isoDay)) {
                return cal.timeInMillis
            }
        }
        return null
    }
}

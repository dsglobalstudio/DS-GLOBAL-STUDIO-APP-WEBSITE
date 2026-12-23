package com.example.data

import androidx.annotation.DrawableRes
import androidx.annotation.Keep
import com.example.R
import com.example.ui.theme.LuxuryTheme
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

enum class HabitCategory(val label: String) {
    RITUAL("Ritual"),
    MINDFULNESS("Mindfulness"),
    MOVEMENT("Movement"),
    CRAFT("Creative Craft"),
    REST("Evening Rest"),
    NUTRITION("Nourishment");

    companion object {
        fun fromRaw(raw: String?): HabitCategory =
            entries.firstOrNull { it.name == raw } ?: RITUAL
    }
}

enum class ReminderKind(val label: String) {
    HYDRATION("Hydration"),
    HABIT("Habit Ritual"),
    SANCTUARY("Sanctuary Pause");

    companion object {
        fun fromRaw(raw: String?): ReminderKind =
            entries.firstOrNull { it.name == raw } ?: HYDRATION
    }
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "Guest",
    val dailyHydrationGoalMl: Long = 2500L,
    val preferredTheme: String = LuxuryTheme.OBSIDIAN_GOLD.id,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class Habit(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val category: String = HabitCategory.RITUAL.name,
    val iconKey: String = "sparkles",
    val targetPerWeek: Long = 7L,
    val reminderTime: String? = null,
    val completedDates: List<String> = emptyList(),
    val archived: Boolean = false,
    val sortOrder: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    fun completedToday(todayKey: String = DateHelpers.todayKey()): Boolean =
        completedDates.contains(todayKey)

    fun currentStreak(todayKey: String = DateHelpers.todayKey()): Int {
        if (completedDates.isEmpty()) return 0
        val set = completedDates.toSet()
        val cal = DateHelpers.parseIsoCalendar(todayKey)
        if (!set.contains(DateHelpers.formatIso(cal))) {
            cal.add(Calendar.DAY_OF_YEAR, -1)
        }
        var count = 0
        while (set.contains(DateHelpers.formatIso(cal))) {
            count++
            cal.add(Calendar.DAY_OF_YEAR, -1)
        }
        return count
    }

    fun completedInWeek(weekKeys: List<String> = DateHelpers.currentWeekKeys()): Int {
        val set = completedDates.toSet()
        return weekKeys.count { set.contains(it) }
    }
}

@Keep
@IgnoreExtraProperties
data class HydrationLog(
    @DocumentId val id: String = "",
    val userId: String = "",
    val amountMl: Long = 250L,
    val vesselLabel: String = "Crystal Coupe",
    val dateKey: String = DateHelpers.todayKey(),
    val timeLabel: String = DateHelpers.nowTimeLabel(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class ReminderSchedule(
    @DocumentId val id: String = "",
    val userId: String = "",
    val label: String = "",
    val kind: String = ReminderKind.HYDRATION.name,
    val hour: Long = 9L,
    val minute: Long = 0L,
    val daysOfWeek: List<Long> = listOf(1L, 2L, 3L, 4L, 5L, 6L, 7L),
    val enabled: Boolean = true,
    val message: String = "",
    val requestCode: Long = 1001L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    fun formattedTime(): String {
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour.toInt().coerceIn(0, 23))
            set(Calendar.MINUTE, minute.toInt().coerceIn(0, 59))
        }
        return SimpleDateFormat("hh:mm a", Locale.getDefault()).format(cal.time)
    }

    fun formattedDays(): String {
        val sorted = daysOfWeek.map { it.toInt() }.distinct().sorted()
        val labels = mapOf(1 to "Mon", 2 to "Tue", 3 to "Wed", 4 to "Thu", 5 to "Fri", 6 to "Sat", 7 to "Sun")
        return when {
            sorted.size == 7 -> "Every day"
            sorted == listOf(1, 2, 3, 4, 5) -> "Weekdays"
            sorted == listOf(6, 7) -> "Weekends"
            sorted.isEmpty() -> "No days"
            else -> sorted.joinToString(" · ") { labels[it] ?: "" }
        }
    }
}

data class HydrationPreset(
    val label: String,
    val subtitle: String,
    val amountMl: Int,
)

val HydrationPresets = listOf(
    HydrationPreset("Crystal Coupe", "Delicate sip", 150),
    HydrationPreset("Fluted Glass", "Pure balance", 250),
    HydrationPreset("Atelier Carafe", "Afternoon pour", 350),
    HydrationPreset("Elixir Vessel", "Deep renewal", 500),
)

data class StarterHabitTemplate(
    val title: String,
    val category: HabitCategory,
    val iconKey: String,
    val targetPerWeek: Int,
    val reminderTime: String?,
)

val SignatureHabitTemplates = listOf(
    StarterHabitTemplate("Morning Rose-Water Elixir", HabitCategory.NUTRITION, "water_drop", 7, "07:30"),
    StarterHabitTemplate("Sunlit Breathwork Pause", HabitCategory.MINDFULNESS, "self_improvement", 7, "08:00"),
    StarterHabitTemplate("Sculptural Mobility Flow", HabitCategory.MOVEMENT, "fitness", 5, "12:30"),
    StarterHabitTemplate("Evening Design Journal", HabitCategory.CRAFT, "edit", 6, "21:00"),
    StarterHabitTemplate("Candlelit Digital Sunset", HabitCategory.REST, "nights_stay", 7, "22:00"),
)

enum class DepartmentMotif {
    ARCHES,
    FLUTED_RELIEF,
    JEWEL_PRISM,
    CALLIGRAPHY,
    HOLO_GLASS,
    KINETIC_RIBBONS,
    CLOUD_LIBRARY,
    ACOUSTIC_SPHERES,
    GALLERY_ORBIT,
}

data class StudioDepartment(
    val index: Int,
    val romanNumeral: String,
    val title: String,
    val poeticLine: String,
    val description: String,
    val motif: DepartmentMotif,
    val recommendedTheme: LuxuryTheme,
    @DrawableRes val backdropRes: Int,
)

val StudioDepartments = listOf(
    StudioDepartment(
        index = 1,
        romanNumeral = "I",
        title = "Architecture & Spatial Interiors",
        poeticLine = "Sculptural marble arches and sunlit floating pavilions.",
        description = "Timeless sanctuaries shaped by daylight, travertine geometry, and serene horizon proportions.",
        motif = DepartmentMotif.ARCHES,
        recommendedTheme = LuxuryTheme.PEARL_SILK,
        backdropRes = R.drawable.img_hero_sanctuary,
    ),
    StudioDepartment(
        index = 2,
        romanNumeral = "II",
        title = "3D Wall Art & Bespoke Surfaces",
        poeticLine = "Glowing golden fluted reliefs forming softly in mid-air.",
        description = "Tactile lime plaster, brushed brass waves, and shadow-sculpted feature surfaces crafted to order.",
        motif = DepartmentMotif.FLUTED_RELIEF,
        recommendedTheme = LuxuryTheme.OBSIDIAN_GOLD,
        backdropRes = R.drawable.img_dept_atelier,
    ),
    StudioDepartment(
        index = 3,
        romanNumeral = "III",
        title = "Fine Jewelry & Couture Accessories",
        poeticLine = "Macro floating diamond and emerald silhouettes in light beams.",
        description = "Heirloom-grade silhouettes illuminated by precision facet refraction and celestial warmth.",
        motif = DepartmentMotif.JEWEL_PRISM,
        recommendedTheme = LuxuryTheme.OBSIDIAN_GOLD,
        backdropRes = R.drawable.img_dept_atelier,
    ),
    StudioDepartment(
        index = 4,
        romanNumeral = "IV",
        title = "Graphic Design & Brand Identity",
        poeticLine = "Origami-like gilded stationery and flowing ink calligraphy.",
        description = "Embossed monograms, tactile paper stocks, and poetic typographic systems with unmistakable poise.",
        motif = DepartmentMotif.CALLIGRAPHY,
        recommendedTheme = LuxuryTheme.PEARL_SILK,
        backdropRes = R.drawable.img_dept_atelier,
    ),
    StudioDepartment(
        index = 5,
        romanNumeral = "V",
        title = "UI/UX & Digital Experiences",
        poeticLine = "Holographic frosted-glass interfaces glowing with pearl light.",
        description = "Effortless digital sanctuaries blending crystalline depth, tactile motion, and quiet elegance.",
        motif = DepartmentMotif.HOLO_GLASS,
        recommendedTheme = LuxuryTheme.PEARL_SILK,
        backdropRes = R.drawable.img_hero_sanctuary,
    ),
    StudioDepartment(
        index = 6,
        romanNumeral = "VI",
        title = "Motion Graphics & Visual Effects",
        poeticLine = "Surreal kinetic ribbons, stardust, and liquid-glass typography.",
        description = "Silky 60fps transitions, magnetic particle assemblies, and hypnotic atmospheric storytelling.",
        motif = DepartmentMotif.KINETIC_RIBBONS,
        recommendedTheme = LuxuryTheme.OBSIDIAN_GOLD,
        backdropRes = R.drawable.img_brand_finale,
    ),
    StudioDepartment(
        index = 7,
        romanNumeral = "VII",
        title = "E-Book & Publishing Arts",
        poeticLine = "Antique-meets-modern gilded pages turning in a cloud library.",
        description = "Collector-worthy digital monographs, editorial pacing, and illuminated archival typography.",
        motif = DepartmentMotif.CLOUD_LIBRARY,
        recommendedTheme = LuxuryTheme.SAPPHIRE_PLATINUM,
        backdropRes = R.drawable.img_dept_celestial,
    ),
    StudioDepartment(
        index = 8,
        romanNumeral = "VIII",
        title = "Audiobook & Sonic Production",
        poeticLine = "Rippling liquid-gold soundwaves and floating glass spheres.",
        description = "Spatial soundscapes, velvety vocal direction, and resonant compositions designed for stillness.",
        motif = DepartmentMotif.ACOUSTIC_SPHERES,
        recommendedTheme = LuxuryTheme.SAPPHIRE_PLATINUM,
        backdropRes = R.drawable.img_dept_celestial,
    ),
    StudioDepartment(
        index = 9,
        romanNumeral = "IX",
        title = "Social Media & Creative Strategy",
        poeticLine = "Prismatic gallery frames orbiting in harmonious balance.",
        description = "Curated visual narratives, editorial calendars, and elevated brand worlds built to linger.",
        motif = DepartmentMotif.GALLERY_ORBIT,
        recommendedTheme = LuxuryTheme.SAPPHIRE_PLATINUM,
        backdropRes = R.drawable.img_brand_finale,
    ),
)

object DateHelpers {
    private fun isoFormat() = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    private fun timeFormat() = SimpleDateFormat("hh:mm a", Locale.getDefault())
    private fun greetingFormat() = SimpleDateFormat("EEEE · MMMM d", Locale.getDefault())

    fun todayKey(): String = isoFormat().format(Date())

    fun formatIso(cal: Calendar): String = isoFormat().format(cal.time)

    fun parseIsoCalendar(key: String): Calendar {
        val cal = Calendar.getInstance()
        try {
            val parsed = isoFormat().parse(key)
            if (parsed != null) cal.time = parsed
        } catch (_: Exception) {
            // Keep today on malformed key
        }
        return cal
    }

    fun nowTimeLabel(): String = timeFormat().format(Date())

    fun greetingDateLabel(): String = greetingFormat().format(Date())

    fun currentWeekKeys(): List<String> {
        val cal = Calendar.getInstance()
        val dow = cal.get(Calendar.DAY_OF_WEEK)
        val deltaFromMonday = when (dow) {
            Calendar.SUNDAY -> -6
            else -> Calendar.MONDAY - dow
        }
        cal.add(Calendar.DAY_OF_YEAR, deltaFromMonday)
        return (0..6).map {
            val key = formatIso(cal)
            cal.add(Calendar.DAY_OF_YEAR, 1)
            key
        }
    }

    fun shortDayInitial(dateKey: String): String {
        val cal = parseIsoCalendar(dateKey)
        return when (cal.get(Calendar.DAY_OF_WEEK)) {
            Calendar.MONDAY -> "M"
            Calendar.TUESDAY -> "T"
            Calendar.WEDNESDAY -> "W"
            Calendar.THURSDAY -> "T"
            Calendar.FRIDAY -> "F"
            Calendar.SATURDAY -> "S"
            Calendar.SUNDAY -> "S"
            else -> "·"
        }
    }
}

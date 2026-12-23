package com.example.data.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.BlushMist
import com.example.ui.theme.BlushPink
import com.example.ui.theme.DeepPlum
import com.example.ui.theme.Lavender
import com.example.ui.theme.LavenderMist
import com.example.ui.theme.MauveMist
import com.example.ui.theme.MauveTired
import com.example.ui.theme.PeachMist
import com.example.ui.theme.SageDeep
import com.example.ui.theme.SageGreen
import com.example.ui.theme.SageMist
import com.example.ui.theme.SoftPeach
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

enum class GoalCategory(
    val displayName: String,
    val subtitle: String,
    val accentColor: Color,
    val containerColor: Color,
    val inkColor: Color
) {
    FEELINGS(
        displayName = "Feelings",
        subtitle = "Inner warmth & emotional presence",
        accentColor = BlushPink,
        containerColor = BlushMist,
        inkColor = Color(0xFF7B3345)
    ),
    THOUGHTS(
        displayName = "Thoughts",
        subtitle = "Clear beliefs & gentle mindset",
        accentColor = SoftPeach,
        containerColor = PeachMist,
        inkColor = Color(0xFF7A4E27)
    ),
    BEHAVIOR(
        displayName = "Behavior",
        subtitle = "Daily habits & aligned action",
        accentColor = SageGreen,
        containerColor = SageMist,
        inkColor = SageDeep
    ),
    EMOTIONS(
        displayName = "Emotions",
        subtitle = "Calm regulation & self-compassion",
        accentColor = Lavender,
        containerColor = LavenderMist,
        inkColor = DeepPlum
    );

    companion object {
        fun fromName(name: String): GoalCategory =
            entries.firstOrNull { it.name.equals(name, ignoreCase = true) } ?: FEELINGS
    }
}

enum class MoodType(
    val displayName: String,
    val description: String,
    val accentColor: Color,
    val containerColor: Color
) {
    RADIANT("Radiant", "Bright, open & energized", SoftPeach, PeachMist),
    PEACEFUL("Peaceful", "Grounded, calm & steady", SageGreen, SageMist),
    HOPEFUL("Hopeful", "Inspired & gently expectant", Lavender, LavenderMist),
    REFLECTIVE("Reflective", "Quietly thoughtful & aware", DeepPlum, LavenderMist),
    TENDER("Tender", "Soft-hearted & sensitive", BlushPink, BlushMist),
    TIRED("Restful", "Low energy, needing grace", MauveTired, MauveMist);

    companion object {
        fun fromName(name: String): MoodType =
            entries.firstOrNull { it.name.equals(name, ignoreCase = true) } ?: PEACEFUL
    }
}

enum class PracticeSection(val label: String) {
    GRATITUDE("Gratitude"),
    AFFIRMATIONS("Affirmations"),
    MANIFEST("Manifest")
}

object NiViDateUtils {
    private val keyFormat get() = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    private val displayDayFormat get() = SimpleDateFormat("EEEE, MMMM d", Locale.getDefault())
    private val shortDayFormat get() = SimpleDateFormat("EEE", Locale.getDefault())
    private val shortDateFormat get() = SimpleDateFormat("MMM d", Locale.getDefault())
    private val monthYearFormat get() = SimpleDateFormat("MMMM yyyy", Locale.getDefault())

    fun todayKey(): String = keyFormat.format(Date())

    fun daysAgoKey(daysAgo: Int): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -daysAgo)
        return keyFormat.format(cal.time)
    }

    fun shortDayLabel(daysAgo: Int): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -daysAgo)
        return shortDayFormat.format(cal.time).take(1).uppercase(Locale.getDefault())
    }

    fun formattedTodayHeader(): String = displayDayFormat.format(Date())

    fun formattedMonthYear(): String = monthYearFormat.format(Date())

    fun formattedShortDate(millis: Long): String = shortDateFormat.format(Date(millis))

    fun greetingForCurrentHour(): String {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        return when (hour) {
            in 4..11 -> "Good morning"
            in 12..16 -> "Good afternoon"
            in 17..20 -> "Good evening"
            else -> "Quiet night"
        }
    }

    fun formatTime(hour: Int, minute: Int): String {
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
        }
        return SimpleDateFormat("h:mm a", Locale.getDefault()).format(cal.time)
    }
}

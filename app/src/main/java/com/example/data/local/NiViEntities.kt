package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "daily_intentions")
data class DailyIntentionEntity(
    @PrimaryKey val dateKey: String,
    val intentionText: String,
    val affirmationText: String,
    val morningBreathDone: Boolean = false,
    val gratitudeDone: Boolean = false,
    val affirmationReadDone: Boolean = false,
    val visualizationDone: Boolean = false,
    val eveningCheckInDone: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
) {
    val completedCount: Int
        get() = listOf(
            morningBreathDone,
            gratitudeDone,
            affirmationReadDone,
            visualizationDone,
            eveningCheckInDone
        ).count { it }

    val progressFraction: Float
        get() = completedCount / 5f
}

@Entity(tableName = "gratitude_entries")
data class GratitudeEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val text: String,
    val category: String,
    val dateKey: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "affirmations")
data class AffirmationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val text: String,
    val category: String,
    val isFavorite: Boolean = false,
    val isCustom: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "manifestation_exercises")
data class ManifestationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val subtitle: String,
    val scriptPrompt: String,
    val sensoryFocus: String,
    val durationMinutes: Int,
    val visualizationNotes: String = "",
    val completedCount: Int = 0,
    val lastCompletedDate: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "goals")
data class GoalEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String,
    val category: String,
    val affirmationAnchor: String = "",
    val targetSteps: Int = 5,
    val completedSteps: Int = 0,
    val isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
) {
    val progressFraction: Float
        get() = if (targetSteps <= 0) 0f else (completedSteps.toFloat() / targetSteps).coerceIn(0f, 1f)
}

@Entity(tableName = "journal_entries")
data class JournalEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val content: String,
    val promptUsed: String = "",
    val mood: String,
    val energyLevel: Int = 3,
    val dateKey: String,
    val createdAt: Long = System.currentTimeMillis()
)

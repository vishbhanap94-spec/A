package com.example.data.repository

import com.example.data.local.AffirmationEntity
import com.example.data.local.DailyIntentionEntity
import com.example.data.local.GoalEntity
import com.example.data.local.GratitudeEntryEntity
import com.example.data.local.JournalEntryEntity
import com.example.data.local.ManifestationEntity
import com.example.data.local.NiViDatabase
import com.example.data.local.NiViSeedData
import com.example.data.local.UserPreferencesManager
import com.example.data.local.UserProfilePreferences
import com.example.data.model.GoalCategory
import com.example.data.model.MoodType
import com.example.data.model.NiViDateUtils
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class NiViRepository(
    private val database: NiViDatabase,
    private val preferencesManager: UserPreferencesManager
) {
    private val intentionDao = database.dailyIntentionDao()
    private val gratitudeDao = database.gratitudeDao()
    private val affirmationDao = database.affirmationDao()
    private val manifestationDao = database.manifestationDao()
    private val goalDao = database.goalDao()
    private val journalDao = database.journalDao()

    val userPreferences: Flow<UserProfilePreferences> = preferencesManager.preferencesFlow
    val todayIntention: Flow<DailyIntentionEntity?> = intentionDao.observeIntentionForDate(NiViDateUtils.todayKey())
    val recentIntentions: Flow<List<DailyIntentionEntity>> = intentionDao.observeRecentIntentions()
    val gratitudeEntries: Flow<List<GratitudeEntryEntity>> = gratitudeDao.observeAll()
    val affirmations: Flow<List<AffirmationEntity>> = affirmationDao.observeAll()
    val manifestations: Flow<List<ManifestationEntity>> = manifestationDao.observeAll()
    val goals: Flow<List<GoalEntity>> = goalDao.observeAll()
    val journalEntries: Flow<List<JournalEntryEntity>> = journalDao.observeAll()

    suspend fun seedIfNeeded() {
        val prefs = preferencesManager.preferencesFlow.first()
        if (!prefs.hasSeededDatabase) {
            if (affirmationDao.count() == 0) {
                affirmationDao.insertAll(NiViSeedData.defaultAffirmations)
            }
            if (manifestationDao.count() == 0) {
                manifestationDao.insertAll(NiViSeedData.defaultManifestations)
            }
            if (goalDao.count() == 0) {
                goalDao.insertAll(NiViSeedData.defaultGoals())
            }
            if (gratitudeDao.count() == 0) {
                NiViSeedData.defaultGratitude().forEach { gratitudeDao.insert(it) }
            }
            if (journalDao.count() == 0) {
                journalDao.insertAll(NiViSeedData.defaultJournalEntries())
            }
            if (intentionDao.getIntentionForDate(NiViDateUtils.todayKey()) == null) {
                intentionDao.upsert(NiViSeedData.defaultTodayIntention())
            }
            preferencesManager.markDatabaseSeeded()
        } else {
            // Ensure today always has an intention record ready
            if (intentionDao.getIntentionForDate(NiViDateUtils.todayKey()) == null) {
                intentionDao.upsert(
                    DailyIntentionEntity(
                        dateKey = NiViDateUtils.todayKey(),
                        intentionText = "Meet this day with gentle focus and open curiosity.",
                        affirmationText = NiViSeedData.defaultAffirmations.random().text
                    )
                )
            }
        }
    }

    suspend fun saveTodayIntention(text: String) {
        val today = NiViDateUtils.todayKey()
        val existing = intentionDao.getIntentionForDate(today) ?: NiViSeedData.defaultTodayIntention().copy(dateKey = today)
        intentionDao.upsert(
            existing.copy(
                intentionText = text.trim(),
                updatedAt = System.currentTimeMillis()
            )
        )
        preferencesManager.recordDailyCheckIn(today)
    }

    suspend fun setTodayAffirmation(text: String) {
        val today = NiViDateUtils.todayKey()
        val existing = intentionDao.getIntentionForDate(today) ?: NiViSeedData.defaultTodayIntention().copy(dateKey = today)
        intentionDao.upsert(
            existing.copy(
                affirmationText = text,
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun toggleRitual(ritualKey: String) {
        val today = NiViDateUtils.todayKey()
        val existing = intentionDao.getIntentionForDate(today) ?: NiViSeedData.defaultTodayIntention().copy(dateKey = today)
        val updated = when (ritualKey) {
            "breath" -> existing.copy(morningBreathDone = !existing.morningBreathDone)
            "gratitude" -> existing.copy(gratitudeDone = !existing.gratitudeDone)
            "affirmation" -> existing.copy(affirmationReadDone = !existing.affirmationReadDone)
            "visualization" -> existing.copy(visualizationDone = !existing.visualizationDone)
            "evening" -> existing.copy(eveningCheckInDone = !existing.eveningCheckInDone)
            else -> existing
        }.copy(updatedAt = System.currentTimeMillis())
        intentionDao.upsert(updated)
        preferencesManager.recordDailyCheckIn(today)
    }

    suspend fun markRitualCompleted(ritualKey: String) {
        val today = NiViDateUtils.todayKey()
        val existing = intentionDao.getIntentionForDate(today) ?: NiViSeedData.defaultTodayIntention().copy(dateKey = today)
        val updated = when (ritualKey) {
            "breath" -> existing.copy(morningBreathDone = true)
            "gratitude" -> existing.copy(gratitudeDone = true)
            "affirmation" -> existing.copy(affirmationReadDone = true)
            "visualization" -> existing.copy(visualizationDone = true)
            "evening" -> existing.copy(eveningCheckInDone = true)
            else -> existing
        }.copy(updatedAt = System.currentTimeMillis())
        intentionDao.upsert(updated)
    }

    suspend fun addGratitude(text: String, category: String) {
        gratitudeDao.insert(
            GratitudeEntryEntity(
                text = text.trim(),
                category = category,
                dateKey = NiViDateUtils.todayKey()
            )
        )
        markRitualCompleted("gratitude")
    }

    suspend fun deleteGratitude(entry: GratitudeEntryEntity) {
        gratitudeDao.delete(entry)
    }

    suspend fun toggleAffirmationFavorite(affirmation: AffirmationEntity) {
        affirmationDao.update(affirmation.copy(isFavorite = !affirmation.isFavorite))
    }

    suspend fun addCustomAffirmation(text: String, category: String) {
        affirmationDao.insert(
            AffirmationEntity(
                text = text.trim(),
                category = category,
                isFavorite = true,
                isCustom = true
            )
        )
    }

    suspend fun deleteAffirmation(affirmation: AffirmationEntity) {
        affirmationDao.delete(affirmation)
    }

    suspend fun saveManifestationPractice(item: ManifestationEntity, notes: String, markComplete: Boolean) {
        val today = NiViDateUtils.todayKey()
        val newCount = if (markComplete) item.completedCount + 1 else item.completedCount
        val completedDate = if (markComplete) today else item.lastCompletedDate
        manifestationDao.update(
            item.copy(
                visualizationNotes = notes.trim(),
                completedCount = newCount,
                lastCompletedDate = completedDate
            )
        )
        if (markComplete) {
            markRitualCompleted("visualization")
        }
    }

    suspend fun addGoal(
        title: String,
        description: String,
        category: GoalCategory,
        affirmationAnchor: String,
        targetSteps: Int
    ) {
        goalDao.insert(
            GoalEntity(
                title = title.trim(),
                description = description.trim(),
                category = category.name,
                affirmationAnchor = affirmationAnchor.trim(),
                targetSteps = targetSteps.coerceIn(1, 30)
            )
        )
    }

    suspend fun stepGoal(goal: GoalEntity, delta: Int) {
        val next = (goal.completedSteps + delta).coerceIn(0, goal.targetSteps)
        goalDao.update(
            goal.copy(
                completedSteps = next,
                isCompleted = next >= goal.targetSteps
            )
        )
    }

    suspend fun toggleGoalComplete(goal: GoalEntity) {
        val nowComplete = !goal.isCompleted
        goalDao.update(
            goal.copy(
                isCompleted = nowComplete,
                completedSteps = if (nowComplete) goal.targetSteps else (goal.targetSteps - 1).coerceAtLeast(0)
            )
        )
    }

    suspend fun deleteGoal(goal: GoalEntity) {
        goalDao.delete(goal)
    }

    suspend fun saveJournalEntry(
        existingId: Long?,
        title: String,
        content: String,
        promptUsed: String,
        mood: MoodType,
        energyLevel: Int
    ) {
        val today = NiViDateUtils.todayKey()
        if (existingId != null && existingId > 0L) {
            journalDao.update(
                JournalEntryEntity(
                    id = existingId,
                    title = title.trim().ifEmpty { "Daily Reflection" },
                    content = content.trim(),
                    promptUsed = promptUsed,
                    mood = mood.name,
                    energyLevel = energyLevel.coerceIn(1, 5),
                    dateKey = today
                )
            )
        } else {
            journalDao.insert(
                JournalEntryEntity(
                    title = title.trim().ifEmpty { "Daily Reflection" },
                    content = content.trim(),
                    promptUsed = promptUsed,
                    mood = mood.name,
                    energyLevel = energyLevel.coerceIn(1, 5),
                    dateKey = today
                )
            )
        }
        markRitualCompleted("evening")
    }

    suspend fun deleteJournalEntry(entry: JournalEntryEntity) {
        journalDao.delete(entry)
    }

    suspend fun updateProfile(name: String, mantra: String, seasonWord: String) {
        preferencesManager.updateProfile(name, mantra, seasonWord)
    }

    suspend fun updateHaptics(enabled: Boolean) {
        preferencesManager.updateHaptics(enabled)
    }

    suspend fun updateReminder(id: String, enabled: Boolean, hour: Int, minute: Int) {
        preferencesManager.updateReminder(id, enabled, hour, minute)
    }
}

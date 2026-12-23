package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.AffirmationEntity
import com.example.data.local.DailyIntentionEntity
import com.example.data.local.GoalEntity
import com.example.data.local.GratitudeEntryEntity
import com.example.data.local.JournalEntryEntity
import com.example.data.local.ManifestationEntity
import com.example.data.local.NiViSeedData
import com.example.data.local.UserProfilePreferences
import com.example.data.model.GoalCategory
import com.example.data.model.MoodType
import com.example.data.model.NiViDateUtils
import com.example.data.repository.NiViRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class NiViUiState(
    val isLoading: Boolean = true,
    val preferences: UserProfilePreferences = UserProfilePreferences(),
    val todayIntention: DailyIntentionEntity = NiViSeedData.defaultTodayIntention(),
    val gratitudeEntries: List<GratitudeEntryEntity> = emptyList(),
    val affirmations: List<AffirmationEntity> = emptyList(),
    val manifestations: List<ManifestationEntity> = emptyList(),
    val goals: List<GoalEntity> = emptyList(),
    val journalEntries: List<JournalEntryEntity> = emptyList()
) {
    val todayGratitudeCount: Int
        get() = gratitudeEntries.count { it.dateKey == NiViDateUtils.todayKey() }

    val completedGoalsCount: Int
        get() = goals.count { it.isCompleted }

    val overallGoalProgress: Float
        get() = if (goals.isEmpty()) 0f else goals.map { it.progressFraction }.average().toFloat()

    fun goalProgressFor(category: GoalCategory): Float {
        val subset = goals.filter { GoalCategory.fromName(it.category) == category }
        return if (subset.isEmpty()) 0f else subset.map { it.progressFraction }.average().toFloat()
    }
}

private data class CoreRecords(
    val preferences: UserProfilePreferences,
    val todayIntention: DailyIntentionEntity?,
    val gratitude: List<GratitudeEntryEntity>,
    val affirmations: List<AffirmationEntity>
)

class NiViViewModel(
    private val repository: NiViRepository
) : ViewModel() {

    private val coreFlow = combine(
        repository.userPreferences,
        repository.todayIntention,
        repository.gratitudeEntries,
        repository.affirmations
    ) { prefs, intention, gratitude, affirmations ->
        CoreRecords(prefs, intention, gratitude, affirmations)
    }

    val uiState: StateFlow<NiViUiState> = combine(
        coreFlow,
        repository.manifestations,
        repository.goals,
        repository.journalEntries
    ) { core, manifestations, goals, journal ->
        NiViUiState(
            isLoading = false,
            preferences = core.preferences,
            todayIntention = core.todayIntention ?: NiViSeedData.defaultTodayIntention(),
            gratitudeEntries = core.gratitude,
            affirmations = core.affirmations,
            manifestations = manifestations,
            goals = goals,
            journalEntries = journal
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = NiViUiState()
    )

    init {
        viewModelScope.launch {
            repository.seedIfNeeded()
        }
    }

    fun saveTodayIntention(text: String) {
        viewModelScope.launch {
            repository.saveTodayIntention(text)
        }
    }

    fun cycleDailyAffirmation() {
        val current = uiState.value.todayIntention.affirmationText
        val list = uiState.value.affirmations.ifEmpty { NiViSeedData.defaultAffirmations }
        val currentIndex = list.indexOfFirst { it.text == current }
        val next = list[(currentIndex + 1) % list.size]
        viewModelScope.launch {
            repository.setTodayAffirmation(next.text)
        }
    }

    fun setDailyAffirmation(text: String) {
        viewModelScope.launch {
            repository.setTodayAffirmation(text)
        }
    }

    fun toggleRitual(ritualKey: String) {
        viewModelScope.launch {
            repository.toggleRitual(ritualKey)
        }
    }

    fun addGratitude(text: String, category: String) {
        if (text.isBlank()) return
        viewModelScope.launch {
            repository.addGratitude(text, category)
        }
    }

    fun deleteGratitude(entry: GratitudeEntryEntity) {
        viewModelScope.launch {
            repository.deleteGratitude(entry)
        }
    }

    fun toggleAffirmationFavorite(affirmation: AffirmationEntity) {
        viewModelScope.launch {
            repository.toggleAffirmationFavorite(affirmation)
        }
    }

    fun addCustomAffirmation(text: String, category: String) {
        if (text.isBlank()) return
        viewModelScope.launch {
            repository.addCustomAffirmation(text, category)
        }
    }

    fun deleteAffirmation(affirmation: AffirmationEntity) {
        viewModelScope.launch {
            repository.deleteAffirmation(affirmation)
        }
    }

    fun saveManifestation(item: ManifestationEntity, notes: String, markComplete: Boolean) {
        viewModelScope.launch {
            repository.saveManifestationPractice(item, notes, markComplete)
        }
    }

    fun addGoal(
        title: String,
        description: String,
        category: GoalCategory,
        affirmationAnchor: String,
        targetSteps: Int
    ) {
        if (title.isBlank()) return
        viewModelScope.launch {
            repository.addGoal(title, description, category, affirmationAnchor, targetSteps)
        }
    }

    fun stepGoal(goal: GoalEntity, delta: Int) {
        viewModelScope.launch {
            repository.stepGoal(goal, delta)
        }
    }

    fun toggleGoalComplete(goal: GoalEntity) {
        viewModelScope.launch {
            repository.toggleGoalComplete(goal)
        }
    }

    fun deleteGoal(goal: GoalEntity) {
        viewModelScope.launch {
            repository.deleteGoal(goal)
        }
    }

    fun saveJournalEntry(
        existingId: Long?,
        title: String,
        content: String,
        promptUsed: String,
        mood: MoodType,
        energyLevel: Int
    ) {
        if (content.isBlank()) return
        viewModelScope.launch {
            repository.saveJournalEntry(existingId, title, content, promptUsed, mood, energyLevel)
        }
    }

    fun deleteJournalEntry(entry: JournalEntryEntity) {
        viewModelScope.launch {
            repository.deleteJournalEntry(entry)
        }
    }

    fun updateProfile(name: String, mantra: String, seasonWord: String) {
        viewModelScope.launch {
            repository.updateProfile(name, mantra, seasonWord)
        }
    }

    fun updateHaptics(enabled: Boolean) {
        viewModelScope.launch {
            repository.updateHaptics(enabled)
        }
    }

    fun updateReminder(id: String, enabled: Boolean, hour: Int, minute: Int) {
        viewModelScope.launch {
            repository.updateReminder(id, enabled, hour, minute)
        }
    }

    fun buildExportSummary(): String {
        val state = uiState.value
        val sb = StringBuilder()
        sb.appendLine("NiVi – Nurture Inner Vision")
        sb.appendLine("Think it. Feel it. Live it.")
        sb.appendLine("Date: ${NiViDateUtils.formattedTodayHeader()}")
        sb.appendLine("Profile: ${state.preferences.displayName} • Season: ${state.preferences.seasonWord}")
        sb.appendLine()
        sb.appendLine("Today's Intention:")
        sb.appendLine("  \"${state.todayIntention.intentionText}\"")
        sb.appendLine("Today's Affirmation:")
        sb.appendLine("  \"${state.todayIntention.affirmationText}\"")
        sb.appendLine("Daily Progress: ${state.todayIntention.completedCount}/5 rituals")
        sb.appendLine()
        sb.appendLine("Goals (${state.completedGoalsCount}/${state.goals.size} honored):")
        GoalCategory.entries.forEach { cat ->
            val catGoals = state.goals.filter { GoalCategory.fromName(it.category) == cat }
            if (catGoals.isNotEmpty()) {
                sb.appendLine("  [${cat.displayName}]")
                catGoals.forEach { g ->
                    sb.appendLine("   - ${g.title} (${g.completedSteps}/${g.targetSteps})")
                }
            }
        }
        sb.appendLine()
        sb.appendLine("Recent Gratitude Notes:")
        state.gratitudeEntries.take(5).forEach { g ->
            sb.appendLine("  • ${g.text}")
        }
        sb.appendLine()
        sb.appendLine("Recent Journal Reflections:")
        state.journalEntries.take(3).forEach { j ->
            sb.appendLine("  • ${j.title} [${MoodType.fromName(j.mood).displayName}]")
            sb.appendLine("    ${j.content}")
        }
        return sb.toString()
    }
}

class NiViViewModelFactory(
    private val repository: NiViRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(NiViViewModel::class.java)) {
            return NiViViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}

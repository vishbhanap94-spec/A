package com.example.data.local

import com.example.data.model.GoalCategory
import com.example.data.model.MoodType
import com.example.data.model.NiViDateUtils

object NiViSeedData {

    val gratitudePrompts = listOf(
        "What quiet comfort softened your morning?",
        "Name a small moment today that felt like exhale.",
        "Who reminded you of warmth or kindness recently?",
        "What part of your inner world feels steadier lately?",
        "Notice one sound, scent, or light that brought peace."
    )

    val journalPrompts = listOf(
        "What am I ready to gently release before tonight?",
        "Where did I feel most aligned with my vision today?",
        "What feeling is asking to be heard rather than fixed?",
        "If my future self wrote me a whisper today, what would it say?",
        "What small boundary honored my peace this week?"
    )

    val seasonWords = listOf(
        "Stillness", "Clarity", "Softness", "Expansion", "Grace", "Presence", "Bloom"
    )

    val defaultAffirmations = listOf(
        AffirmationEntity(
            text = "I give myself permission to unfold at a gentle, trusting pace.",
            category = "Calm",
            isFavorite = true
        ),
        AffirmationEntity(
            text = "My inner vision is luminous, grounded, and already taking shape.",
            category = "Confidence",
            isFavorite = true
        ),
        AffirmationEntity(
            text = "I welcome abundance that feels peaceful inside my nervous system.",
            category = "Abundance"
        ),
        AffirmationEntity(
            text = "I am worthy of softness, rest, and unhurried joy.",
            category = "Self-Love",
            isFavorite = true
        ),
        AffirmationEntity(
            text = "Every calm breath returns me to my center and clarity.",
            category = "Calm"
        ),
        AffirmationEntity(
            text = "I trust the quiet wisdom guiding my next aligned step.",
            category = "Confidence"
        ),
        AffirmationEntity(
            text = "Good things arrive gracefully when I stop forcing the timeline.",
            category = "Abundance"
        ),
        AffirmationEntity(
            text = "I honor my feelings as messengers rather than obstacles.",
            category = "Self-Love"
        ),
        AffirmationEntity(
            text = "My thoughts nurture peace, curiosity, and generous possibilities.",
            category = "Calm"
        )
    )

    val defaultManifestations = listOf(
        ManifestationEntity(
            title = "3-6-9 Intention Scripting",
            subtitle = "Anchor your desire in present-tense emotion",
            scriptPrompt = "Write one vision statement as if it has quietly unfolded. Describe how your shoulders feel, the light in the room, and the gratitude rising in your chest.",
            sensoryFocus = "Feeling",
            durationMinutes = 5,
            visualizationNotes = "I wake up feeling unhurried, deeply grateful for the creative space and calm connections surrounding my days.",
            completedCount = 2
        ),
        ManifestationEntity(
            title = "Future Self Letter",
            subtitle = "Dialogue gently with the you six months ahead",
            scriptPrompt = "Imagine sitting with your future self over warm tea. What did you choose to let go of? Which quiet habit changed everything?",
            sensoryFocus = "Sight",
            durationMinutes = 7,
            completedCount = 1
        ),
        ManifestationEntity(
            title = "Sensory Sanctuary Anchor",
            subtitle = "Feel the atmosphere of your ideal day",
            scriptPrompt = "Close your eyes and gather three vivid details: the first sound you hear, the texture beneath your hands, and the emotion you carry into noon.",
            sensoryFocus = "Presence",
            durationMinutes = 4,
            completedCount = 0
        ),
        ManifestationEntity(
            title = "Evening Release & Invite",
            subtitle = "Soften today's tension and plant tomorrow's seed",
            scriptPrompt = "Name one weight you are setting down tonight. In its open space, place one word describing how you wish to feel tomorrow morning.",
            sensoryFocus = "Sound",
            durationMinutes = 3,
            completedCount = 0
        )
    )

    fun defaultGoals(): List<GoalEntity> = listOf(
        GoalEntity(
            title = "Feel deeply rooted in morning calm",
            description = "Pause for three slow breaths before reaching for messages or news.",
            category = GoalCategory.FEELINGS.name,
            affirmationAnchor = "Calm is my natural morning rhythm.",
            targetSteps = 7,
            completedSteps = 4
        ),
        GoalEntity(
            title = "Cultivate warmth toward my body",
            description = "Speak with quiet appreciation during stretching or evening rest.",
            category = GoalCategory.FEELINGS.name,
            affirmationAnchor = "My body is a gentle home I listen to.",
            targetSteps = 5,
            completedSteps = 2
        ),
        GoalEntity(
            title = "Reframe one self-critical thought daily",
            description = "Replace harsh expectations with compassionate, realistic curiosity.",
            category = GoalCategory.THOUGHTS.name,
            affirmationAnchor = "I speak to myself like someone I cherish.",
            targetSteps = 6,
            completedSteps = 3
        ),
        GoalEntity(
            title = "Hold clear space for creative focus",
            description = "Notice mental clutter and write down one single priority each morning.",
            category = GoalCategory.THOUGHTS.name,
            affirmationAnchor = "Clarity blooms when I simplify.",
            targetSteps = 5,
            completedSteps = 5,
            isCompleted = true
        ),
        GoalEntity(
            title = "Take a 15-minute screen-free walk",
            description = "Step outside and observe sky color, breeze, and natural light.",
            category = GoalCategory.BEHAVIOR.name,
            affirmationAnchor = "Presence lives in simple movement.",
            targetSteps = 7,
            completedSteps = 5
        ),
        GoalEntity(
            title = "Honor an unhurried wind-down hour",
            description = "Dim lights, sip herbal tea, and read or journal before sleep.",
            category = GoalCategory.BEHAVIOR.name,
            affirmationAnchor = "Rest prepares me to bloom tomorrow.",
            targetSteps = 5,
            completedSteps = 2
        ),
        GoalEntity(
            title = "Name emotions without rushing to fix",
            description = "Check in with tenderness when tension rises and say what it feels like.",
            category = GoalCategory.EMOTIONS.name,
            affirmationAnchor = "Every feeling deserves gentle witnessing.",
            targetSteps = 6,
            completedSteps = 4
        ),
        GoalEntity(
            title = "Celebrate quiet emotional milestones",
            description = "Notice moments I responded with patience instead of urgency.",
            category = GoalCategory.EMOTIONS.name,
            affirmationAnchor = "My steadiness is growing every day.",
            targetSteps = 4,
            completedSteps = 1
        )
    )

    fun defaultGratitude(): List<GratitudeEntryEntity> {
        val today = NiViDateUtils.todayKey()
        val yesterday = NiViDateUtils.daysAgoKey(1)
        return listOf(
            GratitudeEntryEntity(
                text = "Soft morning sunlight slipping across the kitchen table while the house stayed quiet.",
                category = "Moment",
                dateKey = today,
                createdAt = System.currentTimeMillis() - 3_600_000L
            ),
            GratitudeEntryEntity(
                text = "A thoughtful voice note from a close friend asking how my heart is really doing.",
                category = "Person",
                dateKey = today,
                createdAt = System.currentTimeMillis() - 7_200_000L
            ),
            GratitudeEntryEntity(
                text = "Choosing to pause and breathe deeply instead of answering a rushed request immediately.",
                category = "Self",
                dateKey = yesterday,
                createdAt = System.currentTimeMillis() - 86_400_000L
            )
        )
    }

    fun defaultJournalEntries(): List<JournalEntryEntity> {
        val now = System.currentTimeMillis()
        return listOf(
            JournalEntryEntity(
                title = "Choosing a gentler pace",
                content = "Today reminded me that productivity feels completely different when it grows from calm rather than urgency. Writing my morning intention softened the whole afternoon.",
                promptUsed = "Where did I feel most aligned with my vision today?",
                mood = MoodType.PEACEFUL.name,
                energyLevel = 4,
                dateKey = NiViDateUtils.todayKey(),
                createdAt = now - 5_400_000L
            ),
            JournalEntryEntity(
                title = "Small sparks of clarity",
                content = "I noticed a quiet excitement returning when I let myself sketch out plans without judging whether they were perfect. It feels good to dream in soft focus.",
                promptUsed = "What am I ready to gently release before tonight?",
                mood = MoodType.HOPEFUL.name,
                energyLevel = 4,
                dateKey = NiViDateUtils.daysAgoKey(1),
                createdAt = now - 86_400_000L
            ),
            JournalEntryEntity(
                title = "A tender pause",
                content = "Energy felt lower this evening, so I listened instead of pushing. Warm tea, soft music, and early sleep felt like genuine self-respect.",
                promptUsed = "What feeling is asking to be heard rather than fixed?",
                mood = MoodType.TENDER.name,
                energyLevel = 2,
                dateKey = NiViDateUtils.daysAgoKey(2),
                createdAt = now - 172_800_000L
            ),
            JournalEntryEntity(
                title = "Morning glow",
                content = "Woke up rested and deeply thankful for the small rituals holding my weeks together. My inner voice felt kind and spacious.",
                promptUsed = "What small boundary honored my peace this week?",
                mood = MoodType.RADIANT.name,
                energyLevel = 5,
                dateKey = NiViDateUtils.daysAgoKey(4),
                createdAt = now - 345_600_000L
            )
        )
    }

    fun defaultTodayIntention(): DailyIntentionEntity = DailyIntentionEntity(
        dateKey = NiViDateUtils.todayKey(),
        intentionText = "Move gently through today, honoring stillness before action.",
        affirmationText = defaultAffirmations.first().text,
        morningBreathDone = true,
        gratitudeDone = true,
        affirmationReadDone = false,
        visualizationDone = false,
        eveningCheckInDone = false
    )
}

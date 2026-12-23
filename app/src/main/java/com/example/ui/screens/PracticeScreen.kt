package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.AffirmationEntity
import com.example.data.local.GratitudeEntryEntity
import com.example.data.local.ManifestationEntity
import com.example.data.model.PracticeSection
import com.example.ui.components.BreathingExerciseSheet
import com.example.ui.theme.CreamBorder
import com.example.ui.theme.CreamSurface
import com.example.ui.theme.DeepPlum
import com.example.ui.theme.PlumInk
import com.example.ui.theme.PlumMuted
import com.example.ui.theme.WarmCream
import com.example.ui.viewmodel.NiViUiState

@Composable
fun PracticeScreen(
    uiState: NiViUiState,
    initialSection: PracticeSection,
    onSectionChanged: (PracticeSection) -> Unit,
    onAddGratitude: (String, String) -> Unit,
    onDeleteGratitude: (GratitudeEntryEntity) -> Unit,
    onToggleAffirmationFavorite: (AffirmationEntity) -> Unit,
    onUseAffirmationToday: (String) -> Unit,
    onAddCustomAffirmation: (String, String) -> Unit,
    onDeleteAffirmation: (AffirmationEntity) -> Unit,
    onSaveManifestation: (ManifestationEntity, String, Boolean) -> Unit,
    onCompleteBreath: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedSection by remember(initialSection) { mutableStateOf(initialSection) }
    var showBreathingSheet by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(WarmCream)
    ) {
        // Header
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(top = 18.dp, bottom = 14.dp)
        ) {
            Text(
                text = "Practice",
                style = MaterialTheme.typography.displayMedium,
                color = PlumInk
            )
            Text(
                text = "Cultivate stillness, wonder & alignment",
                style = MaterialTheme.typography.bodyMedium,
                color = PlumMuted
            )
            Spacer(modifier = Modifier.height(16.dp))

            // Dreamy Segmented Pill Tabs
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(50),
                color = CreamSurface,
                border = BorderStroke(1.dp, CreamBorder),
                shadowElevation = 1.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    PracticeSection.entries.forEach { section ->
                        val active = selectedSection == section
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(50))
                                .background(if (active) DeepPlum else Color.Transparent)
                                .clickable {
                                    selectedSection = section
                                    onSectionChanged(section)
                                }
                                .testTag("practice_tab_${section.name.lowercase()}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = section.label,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium
                                ),
                                color = if (active) Color.White else PlumMuted
                            )
                        }
                    }
                }
            }
        }

        AnimatedContent(
            targetState = selectedSection,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "practice_section",
            modifier = Modifier.weight(1f)
        ) { section ->
            when (section) {
                PracticeSection.GRATITUDE -> GratitudeSectionContent(
                    entries = uiState.gratitudeEntries,
                    todayCount = uiState.todayGratitudeCount,
                    onAdd = onAddGratitude,
                    onDelete = onDeleteGratitude
                )
                PracticeSection.AFFIRMATIONS -> AffirmationsSectionContent(
                    affirmations = uiState.affirmations,
                    todayAffirmation = uiState.todayIntention.affirmationText,
                    onToggleFavorite = onToggleAffirmationFavorite,
                    onUseToday = onUseAffirmationToday,
                    onAddCustom = onAddCustomAffirmation,
                    onDelete = onDeleteAffirmation
                )
                PracticeSection.MANIFEST -> ManifestationSectionContent(
                    manifestations = uiState.manifestations,
                    onSavePractice = onSaveManifestation,
                    onOpenBreathing = { showBreathingSheet = true }
                )
            }
        }
    }

    if (showBreathingSheet) {
        BreathingExerciseSheet(
            onDismiss = { showBreathingSheet = false },
            onCompleted = {
                onCompleteBreath()
                showBreathingSheet = false
            }
        )
    }
}

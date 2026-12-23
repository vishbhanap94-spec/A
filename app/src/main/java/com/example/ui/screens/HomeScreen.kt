package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.NiViDateUtils
import com.example.data.model.PracticeSection
import com.example.ui.components.BreathingExerciseSheet
import com.example.ui.components.NiViCard
import com.example.ui.components.NiViGradientCard
import com.example.ui.components.NiViProgressRing
import com.example.ui.components.NiViSectionHeader
import com.example.ui.theme.BlushMist
import com.example.ui.theme.BlushPink
import com.example.ui.theme.CreamBorder
import com.example.ui.theme.CreamSurface
import com.example.ui.theme.DeepPlum
import com.example.ui.theme.Lavender
import com.example.ui.theme.LavenderMist
import com.example.ui.theme.PeachMist
import com.example.ui.theme.PlumInk
import com.example.ui.theme.PlumMuted
import com.example.ui.theme.SageDeep
import com.example.ui.theme.SageGreen
import com.example.ui.theme.SageMist
import com.example.ui.theme.SoftPeach
import com.example.ui.theme.WarmCream
import com.example.ui.viewmodel.NiViUiState

private data class RitualItem(
    val key: String,
    val title: String,
    val subtitle: String,
    val done: Boolean,
    val accent: Color,
    val tint: Color
)

@Composable
fun HomeScreen(
    uiState: NiViUiState,
    onSaveIntention: (String) -> Unit,
    onCycleAffirmation: () -> Unit,
    onToggleAffirmationFavorite: () -> Unit,
    onToggleRitual: (String) -> Unit,
    onOpenPractice: (PracticeSection) -> Unit,
    onOpenJournal: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current
    var showEditIntentionDialog by remember { mutableStateOf(false) }
    var showBreathingSheet by remember { mutableStateOf(false) }

    val intention = uiState.todayIntention
    val currentAffirmationEntity = uiState.affirmations.firstOrNull {
        it.text == intention.affirmationText
    }
    val isAffirmationFav = currentAffirmationEntity?.isFavorite == true

    val rituals = remember(intention) {
        listOf(
            RitualItem("breath", "Morning Breath", "3 slow calming cycles", intention.morningBreathDone, SageDeep, SageMist),
            RitualItem("gratitude", "Gratitude Note", "Notice a quiet light", intention.gratitudeDone, Color(0xFF8B5628), PeachMist),
            RitualItem("affirmation", "Read Affirmation", "Feel the words settle", intention.affirmationReadDone, DeepPlum, LavenderMist),
            RitualItem("visualization", "Inner Vision", "Manifestation pause", intention.visualizationDone, Color(0xFF8C3B4E), BlushMist),
            RitualItem("evening", "Evening Reflection", "Honor today's mood", intention.eveningCheckInDone, DeepPlum, LavenderMist)
        )
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(WarmCream),
        contentPadding = PaddingValues(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Dreamy Hero Sanctuary Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .padding(horizontal = 16.dp)
                    .padding(top = 12.dp)
                    .clip(RoundedCornerShape(30.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_home_sanctuary),
                    contentDescription = "Peaceful dawn sky sanctuary banner",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    WarmCream.copy(alpha = 0.55f),
                                    WarmCream.copy(alpha = 0.25f),
                                    DeepPlum.copy(alpha = 0.62f)
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(22.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "NiVi",
                                style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
                                color = DeepPlum
                            )
                            Text(
                                text = NiViDateUtils.formattedTodayHeader(),
                                style = MaterialTheme.typography.labelMedium,
                                color = PlumInk
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = CreamSurface.copy(alpha = 0.88f),
                            border = BorderStroke(1.dp, Color.White)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.LocalFireDepartment,
                                    contentDescription = "Streak",
                                    tint = DeepPlum,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "${uiState.preferences.streakDays}d flow",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = DeepPlum
                                )
                            }
                        }
                    }

                    Column {
                        Text(
                            text = "${NiViDateUtils.greetingForCurrentHour()}, ${uiState.preferences.displayName}",
                            style = MaterialTheme.typography.displayMedium,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Think it. Feel it. Live it.",
                            style = MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic),
                            color = WarmCream.copy(alpha = 0.94f)
                        )
                    }
                }
            }
        }

        // Daily Intention Card
        item {
            NiViCard(
                modifier = Modifier.padding(horizontal = 16.dp),
                containerColor = CreamSurface,
                onClick = { showEditIntentionDialog = true }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(PeachMist),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Spa,
                                contentDescription = null,
                                tint = Color(0xFF935A2B),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Text(
                            text = "DAILY INTENTION",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = PlumMuted
                        )
                    }
                    IconButton(
                        onClick = { showEditIntentionDialog = true },
                        modifier = Modifier.testTag("edit_intention_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = "Edit daily intention",
                            tint = DeepPlum,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "“${intention.intentionText}”",
                    style = MaterialTheme.typography.headlineSmall.copy(fontStyle = FontStyle.Italic),
                    color = PlumInk
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Season word: ${uiState.preferences.seasonWord} · Tap to refine",
                    style = MaterialTheme.typography.bodySmall,
                    color = PlumMuted
                )
            }
        }

        // Today's Affirmation Card
        item {
            NiViGradientCard(
                modifier = Modifier.padding(horizontal = 16.dp),
                gradientColors = listOf(LavenderMist, BlushMist, PeachMist)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = DeepPlum,
                            modifier = Modifier.size(17.dp)
                        )
                        Text(
                            text = "TODAY'S AFFIRMATION",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = DeepPlum
                        )
                    }
                    Row {
                        IconButton(
                            onClick = onToggleAffirmationFavorite,
                            modifier = Modifier.testTag("home_affirmation_fav_button")
                        ) {
                            Icon(
                                imageVector = if (isAffirmationFav) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                contentDescription = if (isAffirmationFav) "Remove favorite" else "Favorite affirmation",
                                tint = if (isAffirmationFav) BlushPink else DeepPlum,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        IconButton(
                            onClick = onCycleAffirmation,
                            modifier = Modifier.testTag("home_affirmation_next_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = "Next affirmation",
                                tint = DeepPlum,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = intention.affirmationText,
                    style = MaterialTheme.typography.headlineMedium,
                    color = DeepPlum
                )
                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (intention.affirmationReadDone) SageMist else CreamSurface.copy(alpha = 0.85f),
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable {
                                if (uiState.preferences.gentleHaptics) {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                }
                                onToggleRitual("affirmation")
                            }
                            .testTag("mark_affirmation_done")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = null,
                                tint = if (intention.affirmationReadDone) SageDeep else DeepPlum,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = if (intention.affirmationReadDone) "Absorbed today" else "I feel this",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (intention.affirmationReadDone) SageDeep else DeepPlum
                            )
                        }
                    }
                    TextButton(onClick = { showBreathingSheet = true }) {
                        Icon(
                            imageVector = Icons.Rounded.SelfImprovement,
                            contentDescription = null,
                            tint = DeepPlum,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Breathe", color = DeepPlum)
                    }
                }
            }
        }

        // Daily Progress Ring & Ritual Summary
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                NiViSectionHeader(
                    title = "Daily Progress",
                    subtitle = "Gentle rituals nurturing your inner vision"
                )
                Spacer(modifier = Modifier.height(12.dp))
                NiViCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(18.dp)
                    ) {
                        NiViProgressRing(
                            progress = intention.progressFraction,
                            centerTitle = "${(intention.progressFraction * 100).toInt()}%",
                            centerSubtitle = "${intention.completedCount} of 5"
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = when (intention.completedCount) {
                                    5 -> "Beautifully aligned today."
                                    in 3..4 -> "A steady, glowing rhythm."
                                    in 1..2 -> "You have softly begun."
                                    else -> "Begin with one slow breath."
                                },
                                style = MaterialTheme.typography.titleMedium,
                                color = PlumInk
                            )
                            Text(
                                text = "${uiState.todayGratitudeCount} gratitude notes · ${uiState.completedGoalsCount}/${uiState.goals.size} goals honored",
                                style = MaterialTheme.typography.bodySmall,
                                color = PlumMuted
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = LavenderMist,
                                    onClick = { onOpenPractice(PracticeSection.GRATITUDE) },
                                    modifier = Modifier.testTag("home_quick_gratitude")
                                ) {
                                    Text(
                                        text = "+ Gratitude",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = DeepPlum,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = SageMist,
                                    onClick = onOpenJournal,
                                    modifier = Modifier.testTag("home_quick_journal")
                                ) {
                                    Text(
                                        text = "Reflect",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = SageDeep,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        rituals.forEach { ritual ->
                            val rowBg by animateColorAsState(
                                targetValue = if (ritual.done) ritual.tint else WarmCream,
                                animationSpec = tween(220),
                                label = "ritual_bg"
                            )
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = rowBg,
                                border = BorderStroke(
                                    1.dp,
                                    if (ritual.done) ritual.accent.copy(alpha = 0.25f) else CreamBorder
                                ),
                                onClick = {
                                    if (uiState.preferences.gentleHaptics) {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    }
                                    onToggleRitual(ritual.key)
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("ritual_${ritual.key}")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(26.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    if (ritual.done) DeepPlum else CreamSurface
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            if (ritual.done) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Check,
                                                    contentDescription = "Completed",
                                                    tint = Color.White,
                                                    modifier = Modifier.size(15.dp)
                                                )
                                            }
                                        }
                                        Column {
                                            Text(
                                                text = ritual.title,
                                                style = MaterialTheme.typography.titleSmall.copy(
                                                    fontWeight = if (ritual.done) FontWeight.SemiBold else FontWeight.Medium
                                                ),
                                                color = PlumInk
                                            )
                                            Text(
                                                text = ritual.subtitle,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = PlumMuted
                                            )
                                        }
                                    }
                                    if (ritual.done) {
                                        Text(
                                            text = "Done",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                            color = DeepPlum
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Quick Sanctuary Shortcuts
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                NiViCard(
                    modifier = Modifier.weight(1f),
                    containerColor = PeachMist,
                    borderColor = SoftPeach.copy(alpha = 0.45f),
                    onClick = { onOpenPractice(PracticeSection.MANIFEST) },
                    contentPadding = PaddingValues(16.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SelfImprovement,
                        contentDescription = null,
                        tint = Color(0xFF8A5428),
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Manifestation",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = PlumInk
                    )
                    Text(
                        text = "Guided visualization",
                        style = MaterialTheme.typography.bodySmall,
                        color = PlumMuted
                    )
                }
                NiViCard(
                    modifier = Modifier.weight(1f),
                    containerColor = BlushMist,
                    borderColor = BlushPink.copy(alpha = 0.45f),
                    onClick = onOpenJournal,
                    contentPadding = PaddingValues(16.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MenuBook,
                        contentDescription = null,
                        tint = Color(0xFF8C3B4E),
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Evening Journal",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = PlumInk
                    )
                    Text(
                        text = "Mood & reflection",
                        style = MaterialTheme.typography.bodySmall,
                        color = PlumMuted
                    )
                }
            }
        }
    }

    if (showEditIntentionDialog) {
        EditIntentionDialog(
            initialText = intention.intentionText,
            onDismiss = { showEditIntentionDialog = false },
            onSave = {
                onSaveIntention(it)
                showEditIntentionDialog = false
            }
        )
    }

    if (showBreathingSheet) {
        BreathingExerciseSheet(
            onDismiss = { showBreathingSheet = false },
            onCompleted = {
                if (!intention.morningBreathDone) {
                    onToggleRitual("breath")
                }
                showBreathingSheet = false
            }
        )
    }
}

@Composable
private fun EditIntentionDialog(
    initialText: String,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    var draft by remember { mutableStateOf(initialText) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = WarmCream,
        shape = RoundedCornerShape(28.dp),
        title = {
            Text(
                text = "Set Daily Intention",
                style = MaterialTheme.typography.headlineSmall,
                color = PlumInk
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "How do you want to think, feel, and move through today?",
                    style = MaterialTheme.typography.bodySmall,
                    color = PlumMuted
                )
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    placeholder = { Text("Move gently with clarity and warmth...") },
                    minLines = 3,
                    maxLines = 5,
                    shape = RoundedCornerShape(18.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = DeepPlum,
                        unfocusedBorderColor = CreamBorder,
                        focusedContainerColor = CreamSurface,
                        unfocusedContainerColor = CreamSurface
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("intention_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { if (draft.isNotBlank()) onSave(draft) },
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(containerColor = DeepPlum),
                modifier = Modifier.testTag("save_intention_button")
            ) {
                Text("Save Intention")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = PlumMuted)
            }
        }
    )
}

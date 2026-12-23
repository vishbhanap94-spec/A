package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Book
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.JournalEntryEntity
import com.example.data.local.NiViSeedData
import com.example.data.model.MoodType
import com.example.data.model.NiViDateUtils
import com.example.ui.components.NiViCard
import com.example.ui.components.NiViEmptyState
import com.example.ui.components.NiViMoodBadge
import com.example.ui.components.NiViPillChip
import com.example.ui.components.NiViSectionHeader
import com.example.ui.theme.CreamBorder
import com.example.ui.theme.CreamSurface
import com.example.ui.theme.DeepPlum
import com.example.ui.theme.LavenderMist
import com.example.ui.theme.PlumInk
import com.example.ui.theme.PlumMuted
import com.example.ui.theme.WarmCream
import com.example.ui.viewmodel.NiViUiState

@Composable
fun JournalScreen(
    uiState: NiViUiState,
    onSaveEntry: (Long?, String, String, String, MoodType, Int) -> Unit,
    onDeleteEntry: (JournalEntryEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    var filterMood by remember { mutableStateOf<MoodType?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var showEditorSheet by remember { mutableStateOf(false) }
    var editingEntry by remember { mutableStateOf<JournalEntryEntity?>(null) }

    val filteredEntries = remember(uiState.journalEntries, filterMood, searchQuery) {
        uiState.journalEntries.filter { entry ->
            val moodMatches = filterMood == null || MoodType.fromName(entry.mood) == filterMood
            val queryMatches = searchQuery.isBlank() ||
                entry.title.contains(searchQuery, ignoreCase = true) ||
                entry.content.contains(searchQuery, ignoreCase = true)
            moodMatches && queryMatches
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(WarmCream)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 18.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Column {
                    Text(
                        text = "Journal",
                        style = MaterialTheme.typography.displayMedium,
                        color = PlumInk
                    )
                    Text(
                        text = "${NiViDateUtils.formattedMonthYear()} · ${uiState.journalEntries.size} reflections",
                        style = MaterialTheme.typography.bodyMedium,
                        color = PlumMuted
                    )
                }
            }

            // 7-Day Mood Rhythm Card
            item {
                NiViCard {
                    Text(
                        text = "7-Day Mood Rhythm",
                        style = MaterialTheme.typography.headlineSmall,
                        color = PlumInk
                    )
                    Text(
                        text = "A gentle snapshot of your emotional weather",
                        style = MaterialTheme.typography.bodySmall,
                        color = PlumMuted
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        (6 downTo 0).forEach { daysAgo ->
                            val key = NiViDateUtils.daysAgoKey(daysAgo)
                            val entryForDay = uiState.journalEntries.firstOrNull { it.dateKey == key }
                            val mood = entryForDay?.let { MoodType.fromName(it.mood) }
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(mood?.containerColor ?: WarmCream)
                                        .clickable {
                                            if (entryForDay != null) {
                                                editingEntry = entryForDay
                                                showEditorSheet = true
                                            } else {
                                                editingEntry = null
                                                showEditorSheet = true
                                            }
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(if (mood != null) 16.dp else 8.dp)
                                            .clip(CircleShape)
                                            .background(mood?.accentColor ?: CreamBorder)
                                    )
                                }
                                Text(
                                    text = NiViDateUtils.shortDayLabel(daysAgo),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = if (daysAgo == 0) FontWeight.Bold else FontWeight.Normal
                                    ),
                                    color = if (daysAgo == 0) DeepPlum else PlumMuted
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    val avgEnergy = if (uiState.journalEntries.isEmpty()) 0f
                    else uiState.journalEntries.take(7).map { it.energyLevel }.average().toFloat()
                    Text(
                        text = if (avgEnergy > 0f) {
                            "Average energy across recent entries: ${"%.1f".format(avgEnergy)} / 5"
                        } else {
                            "Log a reflection to reveal your mood rhythm"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = PlumMuted
                    )
                }
            }

            // Search bar
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search reflections...") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = PlumMuted
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(50),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = DeepPlum,
                        unfocusedBorderColor = CreamBorder,
                        focusedContainerColor = CreamSurface,
                        unfocusedContainerColor = CreamSurface
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Mood Filter Chips
            item {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    NiViPillChip(
                        label = "All Moods",
                        selected = filterMood == null,
                        onClick = { filterMood = null }
                    )
                    MoodType.entries.forEach { mood ->
                        NiViPillChip(
                            label = mood.displayName,
                            selected = filterMood == mood,
                            onClick = { filterMood = mood },
                            leadingDotColor = mood.accentColor
                        )
                    }
                }
            }

            item {
                NiViSectionHeader(
                    title = "Reflections",
                    subtitle = "${filteredEntries.size} saved privately on device"
                )
            }

            if (filteredEntries.isEmpty()) {
                item {
                    NiViEmptyState(
                        icon = Icons.Rounded.Book,
                        title = "No reflections found",
                        message = "Tap + to capture how today truly feels."
                    )
                }
            } else {
                items(filteredEntries, key = { it.id }) { entry ->
                    val mood = MoodType.fromName(entry.mood)
                    NiViCard(
                        onClick = {
                            editingEntry = entry
                            showEditorSheet = true
                        }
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
                                NiViMoodBadge(mood = mood)
                                Text(
                                    text = NiViDateUtils.formattedShortDate(entry.createdAt),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = PlumMuted
                                )
                            }
                            Row {
                                IconButton(
                                    onClick = {
                                        editingEntry = entry
                                        showEditorSheet = true
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Edit,
                                        contentDescription = "Edit reflection",
                                        tint = DeepPlum,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                IconButton(onClick = { onDeleteEntry(entry) }) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = "Delete reflection",
                                        tint = PlumMuted,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = entry.title,
                            style = MaterialTheme.typography.headlineSmall,
                            color = PlumInk
                        )
                        if (entry.promptUsed.isNotBlank()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = entry.promptUsed,
                                style = MaterialTheme.typography.labelSmall.copy(fontStyle = FontStyle.Italic),
                                color = DeepPlum
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = entry.content,
                            style = MaterialTheme.typography.bodyMedium,
                            color = PlumMuted,
                            maxLines = 4,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "Energy",
                                style = MaterialTheme.typography.labelSmall,
                                color = PlumMuted
                            )
                            (1..5).forEach { level ->
                                Box(
                                    modifier = Modifier
                                        .size(width = 18.dp, height = 5.dp)
                                        .clip(RoundedCornerShape(50))
                                        .background(if (level <= entry.energyLevel) mood.accentColor else CreamBorder)
                                )
                            }
                        }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = {
                editingEntry = null
                showEditorSheet = true
            },
            containerColor = DeepPlum,
            contentColor = WarmCream,
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 20.dp, bottom = 20.dp)
                .testTag("add_journal_fab")
        ) {
            Icon(Icons.Rounded.Add, contentDescription = "New journal reflection")
        }
    }

    if (showEditorSheet) {
        JournalEditorSheet(
            existing = editingEntry,
            onDismiss = { showEditorSheet = false },
            onSave = { id, title, content, prompt, mood, energy ->
                onSaveEntry(id, title, content, prompt, mood, energy)
                showEditorSheet = false
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun JournalEditorSheet(
    existing: JournalEntryEntity?,
    onDismiss: () -> Unit,
    onSave: (Long?, String, String, String, MoodType, Int) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var title by remember(existing) { mutableStateOf(existing?.title ?: "") }
    var content by remember(existing) { mutableStateOf(existing?.content ?: "") }
    var selectedMood by remember(existing) {
        mutableStateOf(existing?.let { MoodType.fromName(it.mood) } ?: MoodType.PEACEFUL)
    }
    var energy by remember(existing) { mutableIntStateOf(existing?.energyLevel ?: 3) }
    var promptIndex by remember { mutableIntStateOf(0) }
    var promptUsed by remember(existing) {
        mutableStateOf(existing?.promptUsed ?: NiViSeedData.journalPrompts[0])
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = WarmCream,
        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = if (existing == null) "New Reflection" else "Edit Reflection",
                style = MaterialTheme.typography.headlineMedium,
                color = PlumInk
            )

            // Mood Selector
            Text("How does your heart feel?", style = MaterialTheme.typography.labelMedium, color = PlumMuted)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MoodType.entries.forEach { mood ->
                    NiViPillChip(
                        label = mood.displayName,
                        selected = selectedMood == mood,
                        onClick = { selectedMood = mood },
                        selectedContainerColor = DeepPlum,
                        leadingDotColor = mood.accentColor
                    )
                }
            }

            // Energy Dots
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Energy level", style = MaterialTheme.typography.labelMedium, color = PlumMuted)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    (1..5).forEach { lvl ->
                        Surface(
                            shape = CircleShape,
                            color = if (lvl <= energy) selectedMood.accentColor else CreamSurface,
                            border = BorderStroke(1.dp, if (lvl <= energy) selectedMood.accentColor else CreamBorder),
                            onClick = { energy = lvl },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "$lvl",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = if (lvl <= energy) PlumInk else PlumMuted
                                )
                            }
                        }
                    }
                }
            }

            // Prompt card
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = LavenderMist,
                onClick = {
                    promptIndex = (promptIndex + 1) % NiViSeedData.journalPrompts.size
                    promptUsed = NiViSeedData.journalPrompts[promptIndex]
                }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "“$promptUsed”",
                        style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
                        color = DeepPlum,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Swap",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = DeepPlum
                    )
                }
            }

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Title (optional)") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = DeepPlum,
                    unfocusedBorderColor = CreamBorder,
                    focusedContainerColor = CreamSurface,
                    unfocusedContainerColor = CreamSurface
                ),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = content,
                onValueChange = { content = it },
                label = { Text("Write freely...") },
                minLines = 4,
                maxLines = 7,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = DeepPlum,
                    unfocusedBorderColor = CreamBorder,
                    focusedContainerColor = CreamSurface,
                    unfocusedContainerColor = CreamSurface
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("journal_content_input")
            )

            Button(
                onClick = { onSave(existing?.id, title, content, promptUsed, selectedMood, energy) },
                enabled = content.isNotBlank(),
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(containerColor = DeepPlum),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("save_journal_button")
            ) {
                Text(if (existing == null) "Save Reflection" else "Update Reflection")
            }
        }
    }
}

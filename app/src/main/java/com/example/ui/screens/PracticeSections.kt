package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.PlayArrow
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.AffirmationEntity
import com.example.data.local.GratitudeEntryEntity
import com.example.data.local.ManifestationEntity
import com.example.data.local.NiViSeedData
import com.example.data.model.NiViDateUtils
import com.example.ui.components.NiViCard
import com.example.ui.components.NiViEmptyState
import com.example.ui.components.NiViGradientCard
import com.example.ui.components.NiViPillChip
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

@Composable
fun GratitudeSectionContent(
    entries: List<GratitudeEntryEntity>,
    todayCount: Int,
    onAdd: (String, String) -> Unit,
    onDelete: (GratitudeEntryEntity) -> Unit
) {
    var draft by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Moment") }
    var promptIndex by remember { mutableIntStateOf(0) }
    val categories = listOf("Moment", "Person", "Self", "Nature")

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            NiViGradientCard(gradientColors = listOf(PeachMist, BlushMist)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "GRATITUDE PROMPT",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = Color(0xFF8A5428)
                    )
                    TextButton(
                        onClick = { promptIndex = (promptIndex + 1) % NiViSeedData.gratitudePrompts.size }
                    ) {
                        Text("New prompt", color = DeepPlum, style = MaterialTheme.typography.labelSmall)
                    }
                }
                Text(
                    text = "“${NiViSeedData.gratitudePrompts[promptIndex]}”",
                    style = MaterialTheme.typography.headlineSmall.copy(fontStyle = FontStyle.Italic),
                    color = PlumInk
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    placeholder = { Text("Today I am grateful for...") },
                    minLines = 2,
                    maxLines = 4,
                    shape = RoundedCornerShape(18.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = DeepPlum,
                        unfocusedBorderColor = Color.White,
                        focusedContainerColor = CreamSurface,
                        unfocusedContainerColor = CreamSurface.copy(alpha = 0.92f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("gratitude_input")
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    categories.forEach { cat ->
                        NiViPillChip(
                            label = cat,
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            selectedContainerColor = DeepPlum,
                            unselectedContainerColor = CreamSurface.copy(alpha = 0.85f)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = {
                        if (draft.isNotBlank()) {
                            onAdd(draft, selectedCategory)
                            draft = ""
                        }
                    },
                    enabled = draft.isNotBlank(),
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = DeepPlum),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("add_gratitude_button")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Save Gratitude")
                }
            }
        }

        item {
            NiViSectionHeader(
                title = "Gratitude Keepsakes",
                subtitle = "$todayCount added today · ${entries.size} total"
            )
        }

        if (entries.isEmpty()) {
            item {
                NiViEmptyState(
                    icon = Icons.Rounded.Spa,
                    title = "A quiet page awaits",
                    message = "Capture one tiny joy or warm memory above."
                )
            }
        } else {
            items(entries, key = { it.id }) { entry ->
                NiViCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = when (entry.category) {
                                        "Person" -> BlushMist
                                        "Self" -> LavenderMist
                                        "Nature" -> SageMist
                                        else -> PeachMist
                                    }
                                ) {
                                    Text(
                                        text = entry.category,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = PlumInk,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                                Text(
                                    text = NiViDateUtils.formattedShortDate(entry.createdAt),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = PlumMuted
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = entry.text,
                                style = MaterialTheme.typography.bodyLarge,
                                color = PlumInk
                            )
                        }
                        IconButton(onClick = { onDelete(entry) }) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = "Delete gratitude entry",
                                tint = PlumMuted,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AffirmationsSectionContent(
    affirmations: List<AffirmationEntity>,
    todayAffirmation: String,
    onToggleFavorite: (AffirmationEntity) -> Unit,
    onUseToday: (String) -> Unit,
    onAddCustom: (String, String) -> Unit,
    onDelete: (AffirmationEntity) -> Unit
) {
    var selectedFilter by remember { mutableStateOf("All") }
    var showAddDialog by remember { mutableStateOf(false) }
    val filters = listOf("All", "Saved", "Calm", "Confidence", "Abundance", "Self-Love")

    val filtered = remember(affirmations, selectedFilter) {
        when (selectedFilter) {
            "All" -> affirmations
            "Saved" -> affirmations.filter { it.isFavorite }
            else -> affirmations.filter { it.category.equals(selectedFilter, ignoreCase = true) }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                filters.forEach { filter ->
                    NiViPillChip(
                        label = filter,
                        selected = selectedFilter == filter,
                        onClick = { selectedFilter = filter }
                    )
                }
            }
        }

        item {
            NiViSectionHeader(
                title = "Affirmation Library",
                subtitle = "${filtered.size} gentle truths",
                trailingContent = {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = DeepPlum,
                        onClick = { showAddDialog = true },
                        modifier = Modifier.testTag("add_affirmation_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Text("Create", style = MaterialTheme.typography.labelMedium, color = Color.White)
                        }
                    }
                }
            )
        }

        if (filtered.isEmpty()) {
            item {
                NiViEmptyState(
                    icon = Icons.Rounded.AutoAwesome,
                    title = "No saved affirmations here",
                    message = "Tap the heart on any affirmation or write your own."
                )
            }
        } else {
            items(filtered, key = { it.id }) { item ->
                val isToday = item.text == todayAffirmation
                NiViCard(
                    containerColor = if (isToday) LavenderMist else CreamSurface,
                    borderColor = if (isToday) Lavender.copy(alpha = 0.6f) else CreamBorder
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (isToday) DeepPlum else CreamSurface,
                            border = if (isToday) null else BorderStroke(1.dp, CreamBorder)
                        ) {
                            Text(
                                text = if (isToday) "Active Today" else item.category,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = if (isToday) Color.White else PlumMuted,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        Row {
                            IconButton(onClick = { onToggleFavorite(item) }) {
                                Icon(
                                    imageVector = if (item.isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                    contentDescription = "Favorite affirmation",
                                    tint = if (item.isFavorite) BlushPink else PlumMuted,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            if (item.isCustom) {
                                IconButton(onClick = { onDelete(item) }) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = "Delete custom affirmation",
                                        tint = PlumMuted,
                                        modifier = Modifier.size(19.dp)
                                    )
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "“${item.text}”",
                        style = MaterialTheme.typography.headlineSmall,
                        color = PlumInk
                    )
                    if (!isToday) {
                        Spacer(modifier = Modifier.height(8.dp))
                        TextButton(
                            onClick = { onUseToday(item.text) },
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp)
                        ) {
                            Text(
                                text = "Pin to Home today",
                                style = MaterialTheme.typography.labelMedium,
                                color = DeepPlum
                            )
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        var text by remember { mutableStateOf("") }
        var category by remember { mutableStateOf("Calm") }
        val cats = listOf("Calm", "Confidence", "Abundance", "Self-Love")

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            containerColor = WarmCream,
            shape = RoundedCornerShape(28.dp),
            title = { Text("Create Affirmation", style = MaterialTheme.typography.headlineSmall) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = text,
                        onValueChange = { text = it },
                        placeholder = { Text("I welcome clarity and calm...") },
                        minLines = 3,
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = DeepPlum,
                            unfocusedBorderColor = CreamBorder,
                            focusedContainerColor = CreamSurface,
                            unfocusedContainerColor = CreamSurface
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        cats.forEach { cat ->
                            NiViPillChip(
                                label = cat,
                                selected = category == cat,
                                onClick = { category = cat }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (text.isNotBlank()) {
                            onAddCustom(text, category)
                            showAddDialog = false
                        }
                    },
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = DeepPlum)
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("Cancel", color = PlumMuted) }
            }
        )
    }
}

@Composable
fun ManifestationSectionContent(
    manifestations: List<ManifestationEntity>,
    onSavePractice: (ManifestationEntity, String, Boolean) -> Unit,
    onOpenBreathing: () -> Unit
) {
    var activePractice by remember { mutableStateOf<ManifestationEntity?>(null) }
    val todayKey = NiViDateUtils.todayKey()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Lotus Guided Visualization Hero Card
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(190.dp),
                shape = RoundedCornerShape(28.dp),
                shadowElevation = 4.dp,
                onClick = onOpenBreathing
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_practice_lotus),
                        contentDescription = "Serene glowing lotus on twilight lavender water",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        DeepPlum.copy(alpha = 0.78f),
                                        DeepPlum.copy(alpha = 0.28f),
                                        Color.Transparent
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = WarmCream.copy(alpha = 0.9f)
                        ) {
                            Text(
                                text = "4 · 4 · 6 · 2 BREATH",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = DeepPlum,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "Guided Stillness",
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color.White
                            )
                            Text(
                                text = "Quiet the mind before visualizing",
                                style = MaterialTheme.typography.bodySmall,
                                color = WarmCream.copy(alpha = 0.9f)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = WarmCream
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = DeepPlum, modifier = Modifier.size(16.dp))
                                    Text("Begin", style = MaterialTheme.typography.labelMedium, color = DeepPlum)
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            NiViSectionHeader(
                title = "Manifestation Exercises",
                subtitle = "Think it. Feel it. Live it."
            )
        }

        items(manifestations, key = { it.id }) { item ->
            val doneToday = item.lastCompletedDate == todayKey
            NiViCard(
                containerColor = if (doneToday) SageMist else CreamSurface,
                borderColor = if (doneToday) SageGreen.copy(alpha = 0.4f) else CreamBorder,
                onClick = { activePractice = item }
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
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(if (doneToday) SageGreen.copy(alpha = 0.35f) else LavenderMist),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (doneToday) Icons.Rounded.CheckCircle else Icons.Rounded.SelfImprovement,
                                contentDescription = null,
                                tint = if (doneToday) SageDeep else DeepPlum,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column {
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = PlumInk
                            )
                            Text(
                                text = "${item.durationMinutes} min · Focus: ${item.sensoryFocus}",
                                style = MaterialTheme.typography.labelSmall,
                                color = PlumMuted
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = PeachMist
                    ) {
                        Text(
                            text = "${item.completedCount}×",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = Color(0xFF7A4E27),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = item.subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = PlumMuted
                )
                if (item.visualizationNotes.isNotBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "“${item.visualizationNotes}”",
                        style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
                        color = DeepPlum,
                        maxLines = 2
                    )
                }
            }
        }
    }

    activePractice?.let { practice ->
        var notes by remember(practice.id) { mutableStateOf(practice.visualizationNotes) }
        AlertDialog(
            onDismissRequest = { activePractice = null },
            containerColor = WarmCream,
            shape = RoundedCornerShape(28.dp),
            title = {
                Column {
                    Text(practice.title, style = MaterialTheme.typography.headlineSmall, color = PlumInk)
                    Text(
                        "${practice.durationMinutes} min · Sensory Anchor: ${practice.sensoryFocus}",
                        style = MaterialTheme.typography.labelSmall,
                        color = PlumMuted
                    )
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = LavenderMist
                    ) {
                        Text(
                            text = practice.scriptPrompt,
                            style = MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic),
                            color = PlumInk,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("Your visualization script") },
                        placeholder = { Text("Describe it as if it already feels real...") },
                        minLines = 3,
                        maxLines = 5,
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = DeepPlum,
                            unfocusedBorderColor = CreamBorder,
                            focusedContainerColor = CreamSurface,
                            unfocusedContainerColor = CreamSurface
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSavePractice(practice, notes, true)
                        activePractice = null
                    },
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = DeepPlum)
                ) {
                    Text("Complete Practice")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    onSavePractice(practice, notes, false)
                    activePractice = null
                }) {
                    Text("Save Draft", color = PlumMuted)
                }
            }
        )
    }
}

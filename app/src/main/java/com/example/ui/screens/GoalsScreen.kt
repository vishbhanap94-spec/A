package com.example.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.data.local.GoalEntity
import com.example.data.model.GoalCategory
import com.example.ui.components.NiViCard
import com.example.ui.components.NiViEmptyState
import com.example.ui.components.NiViPillarBadge
import com.example.ui.components.NiViPillChip
import com.example.ui.components.NiViSectionHeader
import com.example.ui.theme.CreamBorder
import com.example.ui.theme.CreamSurface
import com.example.ui.theme.DeepPlum
import com.example.ui.theme.LavenderMist
import com.example.ui.theme.PlumInk
import com.example.ui.theme.PlumMuted
import com.example.ui.theme.SageDeep
import com.example.ui.theme.SageMist
import com.example.ui.theme.WarmCream
import com.example.ui.viewmodel.NiViUiState

@Composable
fun GoalsScreen(
    uiState: NiViUiState,
    onAddGoal: (String, String, GoalCategory, String, Int) -> Unit,
    onStepGoal: (GoalEntity, Int) -> Unit,
    onToggleComplete: (GoalEntity) -> Unit,
    onDeleteGoal: (GoalEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedCategory by remember { mutableStateOf<GoalCategory?>(null) }
    var showAddSheet by remember { mutableStateOf(false) }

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
            // Header
            item {
                Column {
                    Text(
                        text = "Goals",
                        style = MaterialTheme.typography.displayMedium,
                        color = PlumInk
                    )
                    Text(
                        text = "Organized under Feelings, Thoughts, Behavior & Emotions",
                        style = MaterialTheme.typography.bodyMedium,
                        color = PlumMuted
                    )
                }
            }

            // Four Pillars Overview Card
            item {
                NiViCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Inner Alignment",
                                style = MaterialTheme.typography.headlineSmall,
                                color = PlumInk
                            )
                            Text(
                                text = "${uiState.completedGoalsCount} of ${uiState.goals.size} goals honored",
                                style = MaterialTheme.typography.bodySmall,
                                color = PlumMuted
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = LavenderMist
                        ) {
                            Text(
                                text = "${(uiState.overallGoalProgress * 100).toInt()}%",
                                style = MaterialTheme.typography.titleMedium,
                                color = DeepPlum,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        GoalCategory.entries.forEach { cat ->
                            val prog by animateFloatAsState(
                                targetValue = uiState.goalProgressFor(cat),
                                animationSpec = spring(stiffness = Spring.StiffnessLow),
                                label = "pillar_${cat.name}"
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = cat.displayName,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = cat.inkColor,
                                    maxLines = 1
                                )
                                LinearProgressIndicator(
                                    progress = { prog },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(7.dp)
                                        .clip(RoundedCornerShape(50)),
                                    color = cat.accentColor,
                                    trackColor = cat.containerColor,
                                    strokeCap = StrokeCap.Round
                                )
                                Text(
                                    text = "${(prog * 100).toInt()}%",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = PlumMuted
                                )
                            }
                        }
                    }
                }
            }

            // Filter Pills
            item {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    NiViPillChip(
                        label = "All Pillars",
                        selected = selectedCategory == null,
                        onClick = { selectedCategory = null },
                        modifier = Modifier.testTag("goal_filter_all")
                    )
                    GoalCategory.entries.forEach { cat ->
                        NiViPillChip(
                            label = cat.displayName,
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            selectedContainerColor = cat.inkColor,
                            leadingDotColor = cat.accentColor,
                            modifier = Modifier.testTag("goal_filter_${cat.name.lowercase()}")
                        )
                    }
                }
            }

            // Grouped Sections or Filtered List
            val categoriesToShow = if (selectedCategory != null) {
                listOf(selectedCategory!!)
            } else {
                GoalCategory.entries
            }

            val totalVisible = uiState.goals.count {
                selectedCategory == null || GoalCategory.fromName(it.category) == selectedCategory
            }

            if (totalVisible == 0) {
                item {
                    NiViEmptyState(
                        icon = Icons.Rounded.TrackChanges,
                        title = "Plant a gentle goal",
                        message = "Tap + to add an aligned intention under this pillar."
                    )
                }
            } else {
                categoriesToShow.forEach { category ->
                    val sectionGoals = uiState.goals.filter {
                        GoalCategory.fromName(it.category) == category
                    }
                    if (sectionGoals.isNotEmpty()) {
                        item(key = "header_${category.name}") {
                            NiViSectionHeader(
                                title = category.displayName,
                                subtitle = category.subtitle,
                                trailingContent = {
                                    NiViPillarBadge(category = category)
                                }
                            )
                        }
                        items(sectionGoals, key = { it.id }) { goal ->
                            GoalCard(
                                goal = goal,
                                category = category,
                                onStep = { delta -> onStepGoal(goal, delta) },
                                onToggleComplete = { onToggleComplete(goal) },
                                onDelete = { onDeleteGoal(goal) }
                            )
                        }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = { showAddSheet = true },
            containerColor = DeepPlum,
            contentColor = WarmCream,
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 20.dp, bottom = 20.dp)
                .testTag("add_goal_fab")
        ) {
            Icon(Icons.Rounded.Add, contentDescription = "Add new goal")
        }
    }

    if (showAddSheet) {
        AddGoalBottomSheet(
            initialCategory = selectedCategory ?: GoalCategory.FEELINGS,
            onDismiss = { showAddSheet = false },
            onSave = { title, desc, cat, anchor, steps ->
                onAddGoal(title, desc, cat, anchor, steps)
                showAddSheet = false
            }
        )
    }
}

@Composable
private fun GoalCard(
    goal: GoalEntity,
    category: GoalCategory,
    onStep: (Int) -> Unit,
    onToggleComplete: () -> Unit,
    onDelete: () -> Unit
) {
    val progress by animateFloatAsState(
        targetValue = goal.progressFraction,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "goal_progress"
    )

    NiViCard(
        containerColor = if (goal.isCompleted) SageMist.copy(alpha = 0.72f) else CreamSurface,
        borderColor = if (goal.isCompleted) SageDeep.copy(alpha = 0.25f) else CreamBorder
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            IconButton(
                onClick = onToggleComplete,
                modifier = Modifier.testTag("toggle_goal_${goal.id}")
            ) {
                Icon(
                    imageVector = if (goal.isCompleted) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                    contentDescription = if (goal.isCompleted) "Mark incomplete" else "Mark complete",
                    tint = if (goal.isCompleted) SageDeep else category.accentColor,
                    modifier = Modifier.size(24.dp)
                )
            }
            Column(modifier = Modifier.weight(1f).padding(top = 8.dp)) {
                Text(
                    text = goal.title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        textDecoration = if (goal.isCompleted) TextDecoration.LineThrough else TextDecoration.None
                    ),
                    color = if (goal.isCompleted) PlumMuted else PlumInk
                )
                if (goal.description.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = goal.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = PlumMuted
                    )
                }
                if (goal.affirmationAnchor.isNotBlank()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "“${goal.affirmationAnchor}”",
                        style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
                        color = category.inkColor
                    )
                }
            }
            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = "Delete goal",
                    tint = PlumMuted,
                    modifier = Modifier.size(19.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .weight(1f)
                    .height(8.dp)
                    .clip(RoundedCornerShape(50)),
                color = if (goal.isCompleted) SageDeep else category.accentColor,
                trackColor = category.containerColor,
                strokeCap = StrokeCap.Round
            )
            IconButton(
                onClick = { onStep(-1) },
                enabled = goal.completedSteps > 0
            ) {
                Icon(
                    imageVector = Icons.Rounded.Remove,
                    contentDescription = "Decrease step",
                    tint = if (goal.completedSteps > 0) DeepPlum else CreamBorder,
                    modifier = Modifier.size(18.dp)
                )
            }
            Text(
                text = "${goal.completedSteps}/${goal.targetSteps}",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = PlumInk
            )
            IconButton(
                onClick = { onStep(1) },
                enabled = goal.completedSteps < goal.targetSteps
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = "Increase step",
                    tint = if (goal.completedSteps < goal.targetSteps) DeepPlum else CreamBorder,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddGoalBottomSheet(
    initialCategory: GoalCategory,
    onDismiss: () -> Unit,
    onSave: (String, String, GoalCategory, String, Int) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var category by remember { mutableStateOf(initialCategory) }
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var anchor by remember { mutableStateOf("") }
    var steps by remember { mutableFloatStateOf(5f) }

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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "New Inner Goal",
                style = MaterialTheme.typography.headlineMedium,
                color = PlumInk
            )
            Text(
                text = "Choose a pillar:",
                style = MaterialTheme.typography.labelMedium,
                color = PlumMuted
            )
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                GoalCategory.entries.forEach { cat ->
                    NiViPillChip(
                        label = cat.displayName,
                        selected = category == cat,
                        onClick = { category = cat },
                        selectedContainerColor = cat.inkColor,
                        leadingDotColor = cat.accentColor
                    )
                }
            }
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Goal title") },
                placeholder = { Text("e.g., Welcome mornings without rushing") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = DeepPlum,
                    unfocusedBorderColor = CreamBorder,
                    focusedContainerColor = CreamSurface,
                    unfocusedContainerColor = CreamSurface
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("goal_title_input")
            )
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Gentle action step (optional)") },
                minLines = 2,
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
                value = anchor,
                onValueChange = { anchor = it },
                label = { Text("Affirmation anchor (optional)") },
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
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Target steps", style = MaterialTheme.typography.labelMedium, color = PlumMuted)
                    Text("${steps.toInt()} steps", style = MaterialTheme.typography.labelMedium, color = DeepPlum)
                }
                Slider(
                    value = steps,
                    onValueChange = { steps = it },
                    valueRange = 1f..14f,
                    steps = 12,
                    colors = SliderDefaults.colors(
                        thumbColor = DeepPlum,
                        activeTrackColor = DeepPlum,
                        inactiveTrackColor = LavenderMist
                    )
                )
            }
            Button(
                onClick = { onSave(title, description, category, anchor, steps.toInt()) },
                enabled = title.isNotBlank(),
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(containerColor = DeepPlum),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("save_goal_button")
            ) {
                Text("Save Goal")
            }
        }
    }
}

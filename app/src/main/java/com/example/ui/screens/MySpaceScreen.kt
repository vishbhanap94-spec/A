package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDefaults
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.data.local.NiViSeedData
import com.example.data.local.ReminderSetting
import com.example.data.model.NiViDateUtils
import com.example.reminders.ReminderScheduler
import com.example.ui.components.NiViCard
import com.example.ui.components.NiViGradientCard
import com.example.ui.components.NiViPillChip
import com.example.ui.components.NiViSectionHeader
import com.example.ui.theme.BlushMist
import com.example.ui.theme.CreamBorder
import com.example.ui.theme.CreamSurface
import com.example.ui.theme.DeepPlum
import com.example.ui.theme.Lavender
import com.example.ui.theme.LavenderMist
import com.example.ui.theme.PeachMist
import com.example.ui.theme.PlumInk
import com.example.ui.theme.PlumMuted
import com.example.ui.theme.SageDeep
import com.example.ui.theme.SageMist
import com.example.ui.theme.WarmCream
import com.example.ui.viewmodel.NiViUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MySpaceScreen(
    uiState: NiViUiState,
    onUpdateProfile: (String, String, String) -> Unit,
    onUpdateHaptics: (Boolean) -> Unit,
    onUpdateReminder: (String, Boolean, Int, Int) -> Unit,
    onBuildExportSummary: () -> String,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val prefs = uiState.preferences
    var showEditProfile by remember { mutableStateOf(false) }
    var timePickerTarget by remember { mutableStateOf<ReminderSetting?>(null) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            ReminderScheduler.sendPreviewNotification(context)
            Toast.makeText(context, "Gentle reminders enabled", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(context, "Notification permission declined — times saved locally", Toast.LENGTH_LONG).show()
        }
    }

    fun ensureNotificationPermission(onGranted: () -> Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val status = ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
            if (status == PackageManager.PERMISSION_GRANTED) {
                onGranted()
            } else {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        } else {
            onGranted()
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(WarmCream),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 18.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            Column {
                Text(
                    text = "My Space",
                    style = MaterialTheme.typography.displayMedium,
                    color = PlumInk
                )
                Text(
                    text = "Your personal sanctuary & gentle rhythms",
                    style = MaterialTheme.typography.bodyMedium,
                    color = PlumMuted
                )
            }
        }

        // Profile Sanctuary Card
        item {
            NiViGradientCard(gradientColors = listOf(LavenderMist, BlushMist, PeachMist)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_profile_avatar),
                        contentDescription = "Profile celestial emblem avatar",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(76.dp)
                            .clip(CircleShape)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = prefs.displayName,
                            style = MaterialTheme.typography.headlineMedium,
                            color = DeepPlum
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = CreamSurface.copy(alpha = 0.88f)
                        ) {
                            Text(
                                text = "Season · ${prefs.seasonWord}",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = DeepPlum,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                    IconButton(
                        onClick = { showEditProfile = true },
                        modifier = Modifier.testTag("edit_profile_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = "Edit profile",
                            tint = DeepPlum
                        )
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "“${prefs.mantra}”",
                    style = MaterialTheme.typography.bodyLarge.copy(fontStyle = FontStyle.Italic),
                    color = PlumInk
                )
            }
        }

        // Journey Snapshot Stats
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                NiViSectionHeader(title = "Inner Journey", subtitle = "Quiet progress kept locally")
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatTile(
                        value = "${prefs.streakDays}d",
                        label = "Flow Streak",
                        containerColor = PeachMist,
                        modifier = Modifier.weight(1f)
                    )
                    StatTile(
                        value = "${uiState.gratitudeEntries.size}",
                        label = "Gratitudes",
                        containerColor = BlushMist,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatTile(
                        value = "${uiState.completedGoalsCount}/${uiState.goals.size}",
                        label = "Goals Honored",
                        containerColor = SageMist,
                        modifier = Modifier.weight(1f)
                    )
                    StatTile(
                        value = "${uiState.journalEntries.size}",
                        label = "Reflections",
                        containerColor = LavenderMist,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Daily Reminders Card
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                NiViSectionHeader(
                    title = "Daily Reminders",
                    subtitle = "Tap any time to customize your rhythm"
                )
                NiViCard(contentPadding = PaddingValues(vertical = 6.dp, horizontal = 16.dp)) {
                    val reminders = prefs.remindersList()
                    reminders.forEachIndexed { idx, setting ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(if (setting.enabled) LavenderMist else WarmCream),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (setting.enabled) Icons.Rounded.NotificationsActive else Icons.Rounded.NotificationsNone,
                                        contentDescription = null,
                                        tint = if (setting.enabled) DeepPlum else PlumMuted,
                                        modifier = Modifier.size(19.dp)
                                    )
                                }
                                Column {
                                    Text(
                                        text = setting.title,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = PlumInk
                                    )
                                    TextButton(
                                        onClick = { timePickerTarget = setting },
                                        contentPadding = PaddingValues(0.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Schedule,
                                            contentDescription = null,
                                            tint = DeepPlum,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = NiViDateUtils.formatTime(setting.hour, setting.minute),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = DeepPlum
                                        )
                                    }
                                }
                            }
                            Switch(
                                checked = setting.enabled,
                                onCheckedChange = { checked ->
                                    val updated = setting.copy(enabled = checked)
                                    onUpdateReminder(setting.id, checked, setting.hour, setting.minute)
                                    if (checked) {
                                        ensureNotificationPermission {
                                            ReminderScheduler.scheduleReminder(context, updated)
                                        }
                                    } else {
                                        ReminderScheduler.scheduleReminder(context, updated)
                                    }
                                },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = DeepPlum,
                                    uncheckedThumbColor = PlumMuted,
                                    uncheckedTrackColor = LavenderMist
                                ),
                                modifier = Modifier.testTag("reminder_switch_${setting.id}")
                            )
                        }
                        if (idx < reminders.lastIndex) {
                            HorizontalDivider(color = CreamBorder)
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedButton(
                        onClick = {
                            ensureNotificationPermission {
                                ReminderScheduler.sendPreviewNotification(context)
                                Toast.makeText(context, "Gentle reminder preview sent", Toast.LENGTH_SHORT).show()
                            }
                        },
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, Lavender),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp)
                            .height(48.dp)
                            .testTag("preview_reminder_button")
                    ) {
                        Text("Send Gentle Preview Reminder", color = DeepPlum)
                    }
                }
            }
        }

        // Preferences & Local Privacy
        item {
            NiViCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Vibration,
                            contentDescription = null,
                            tint = DeepPlum,
                            modifier = Modifier.size(20.dp)
                        )
                        Column {
                            Text(
                                text = "Gentle Haptics",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = PlumInk
                            )
                            Text(
                                text = "Soft feedback when completing rituals",
                                style = MaterialTheme.typography.bodySmall,
                                color = PlumMuted
                            )
                        }
                    }
                    Switch(
                        checked = prefs.gentleHaptics,
                        onCheckedChange = onUpdateHaptics,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = DeepPlum,
                            uncheckedThumbColor = PlumMuted,
                            uncheckedTrackColor = LavenderMist
                        )
                    )
                }
                Spacer(modifier = Modifier.height(14.dp))
                HorizontalDivider(color = CreamBorder)
                Spacer(modifier = Modifier.height(14.dp))
                Button(
                    onClick = {
                        val summary = onBuildExportSummary()
                        val sendIntent = Intent(Intent.ACTION_SEND).apply {
                            putExtra(Intent.EXTRA_SUBJECT, "My NiVi Inner Vision Summary")
                            putExtra(Intent.EXTRA_TEXT, summary)
                            type = "text/plain"
                        }
                        context.startActivity(Intent.createChooser(sendIntent, "Share Reflection Summary"))
                    },
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = DeepPlum),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("export_summary_button")
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Export Reflection Summary")
                }
                Spacer(modifier = Modifier.height(12.dp))
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = SageMist
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = SageDeep,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "All intentions, goals, and journal reflections are stored privately on your device.",
                            style = MaterialTheme.typography.bodySmall,
                            color = SageDeep
                        )
                    }
                }
            }
        }

        // Brand Footer
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "NiVi – Nurture Inner Vision",
                    style = MaterialTheme.typography.headlineSmall,
                    color = DeepPlum,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Think it. Feel it. Live it.",
                    style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
                    color = PlumMuted,
                    textAlign = TextAlign.Center
                )
            }
        }
    }

    if (showEditProfile) {
        EditProfileDialog(
            initialName = prefs.displayName,
            initialMantra = prefs.mantra,
            initialSeason = prefs.seasonWord,
            onDismiss = { showEditProfile = false },
            onSave = { name, mantra, season ->
                onUpdateProfile(name, mantra, season)
                showEditProfile = false
            }
        )
    }

    timePickerTarget?.let { setting ->
        val pickerState = rememberTimePickerState(
            initialHour = setting.hour,
            initialMinute = setting.minute,
            is24Hour = false
        )
        AlertDialog(
            onDismissRequest = { timePickerTarget = null },
            containerColor = WarmCream,
            shape = RoundedCornerShape(28.dp),
            title = {
                Text(setting.title, style = MaterialTheme.typography.headlineSmall, color = PlumInk)
            },
            text = {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    TimePicker(
                        state = pickerState,
                        colors = TimePickerDefaults.colors(
                            selectorColor = DeepPlum,
                            clockDialSelectedContentColor = Color.White,
                            clockDialColor = LavenderMist
                        )
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val updated = setting.copy(
                            hour = pickerState.hour,
                            minute = pickerState.minute,
                            enabled = true
                        )
                        onUpdateReminder(setting.id, true, pickerState.hour, pickerState.minute)
                        ensureNotificationPermission {
                            ReminderScheduler.scheduleReminder(context, updated)
                        }
                        timePickerTarget = null
                    },
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = DeepPlum)
                ) {
                    Text("Set Time")
                }
            },
            dismissButton = {
                TextButton(onClick = { timePickerTarget = null }) {
                    Text("Cancel", color = PlumMuted)
                }
            }
        )
    }
}

@Composable
private fun StatTile(
    value: String,
    label: String,
    containerColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        color = containerColor,
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.7f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.SemiBold),
                color = PlumInk
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = PlumMuted
            )
        }
    }
}

@Composable
private fun EditProfileDialog(
    initialName: String,
    initialMantra: String,
    initialSeason: String,
    onDismiss: () -> Unit,
    onSave: (String, String, String) -> Unit
) {
    var name by remember { mutableStateOf(initialName) }
    var mantra by remember { mutableStateOf(initialMantra) }
    var season by remember { mutableStateOf(initialSeason) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = WarmCream,
        shape = RoundedCornerShape(28.dp),
        title = {
            Text("Edit Your Space", style = MaterialTheme.typography.headlineSmall, color = PlumInk)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Display name") },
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
                    value = mantra,
                    onValueChange = { mantra = it },
                    label = { Text("Personal mantra") },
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
                Text("Season word", style = MaterialTheme.typography.labelMedium, color = PlumMuted)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    NiViSeedData.seasonWords.forEach { word ->
                        NiViPillChip(
                            label = word,
                            selected = season == word,
                            onClick = { season = word }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(name, mantra, season) },
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(containerColor = DeepPlum)
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = PlumMuted)
            }
        }
    )
}

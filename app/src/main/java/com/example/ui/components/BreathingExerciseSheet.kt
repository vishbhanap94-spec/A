package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.ui.theme.BlushPink
import com.example.ui.theme.DeepPlum
import com.example.ui.theme.Lavender
import com.example.ui.theme.PlumInk
import com.example.ui.theme.PlumMuted
import com.example.ui.theme.SageGreen
import com.example.ui.theme.SoftPeach
import com.example.ui.theme.WarmCream
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BreathingExerciseSheet(
    onDismiss: () -> Unit,
    onCompleted: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var isRunning by remember { mutableStateOf(true) }
    var phaseLabel by remember { mutableStateOf("Inhale gently") }
    var secondsLeft by remember { mutableIntStateOf(4) }
    var cyclesCompleted by remember { mutableIntStateOf(0) }
    val orbScale = remember { Animatable(0.55f) }

    LaunchedEffect(isRunning) {
        if (!isRunning) return@LaunchedEffect
        val phases = listOf(
            Triple("Inhale gently", 4, 1.0f),
            Triple("Hold softly", 4, 1.0f),
            Triple("Exhale slowly", 6, 0.55f),
            Triple("Rest in stillness", 2, 0.55f)
        )
        while (isRunning) {
            for ((label, duration, targetScale) in phases) {
                phaseLabel = label
                secondsLeft = duration
                coroutineScope {
                    launch {
                        orbScale.animateTo(
                            targetValue = targetScale,
                            animationSpec = tween(
                                durationMillis = duration * 1000,
                                easing = FastOutSlowInEasing
                            )
                        )
                    }
                    for (s in duration downTo 1) {
                        secondsLeft = s
                        delay(1000)
                        if (!isRunning) break
                    }
                }
                if (!isRunning) break
            }
            if (isRunning) {
                cyclesCompleted++
            }
        }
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
                .padding(horizontal = 24.dp)
                .padding(bottom = 36.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Guided Breathing",
                        style = MaterialTheme.typography.headlineMedium,
                        color = PlumInk
                    )
                    Text(
                        text = "4 · 4 · 6 · 2 calming rhythm",
                        style = MaterialTheme.typography.bodySmall,
                        color = PlumMuted
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close breathing guide",
                        tint = PlumMuted
                    )
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            Box(
                modifier = Modifier.size(230.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.size(230.dp)) {
                    val maxRadius = size.minDimension / 2f
                    val scale = orbScale.value
                    // Outer dreamy halo
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Lavender.copy(alpha = 0.28f),
                                BlushPink.copy(alpha = 0.14f),
                                Color.Transparent
                            ),
                            radius = maxRadius * (0.75f + scale * 0.25f)
                        ),
                        radius = maxRadius * (0.75f + scale * 0.25f)
                    )
                    // Mid lotus layer
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                SoftPeach.copy(alpha = 0.45f),
                                Lavender.copy(alpha = 0.35f)
                            ),
                            radius = maxRadius * scale * 0.85f
                        ),
                        radius = maxRadius * scale * 0.85f
                    )
                    // Core orb
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                WarmCream,
                                BlushPink.copy(alpha = 0.55f),
                                DeepPlum.copy(alpha = 0.35f)
                            ),
                            radius = maxRadius * scale * 0.58f
                        ),
                        radius = maxRadius * scale * 0.58f
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "$secondsLeft",
                        style = MaterialTheme.typography.displayMedium,
                        color = DeepPlum
                    )
                    Text(
                        text = phaseLabel,
                        style = MaterialTheme.typography.labelLarge.copy(fontStyle = FontStyle.Italic),
                        color = PlumInk,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = if (cyclesCompleted == 0) {
                    "Soften your shoulders and let your jaw unclench."
                } else {
                    "$cyclesCompleted calm ${if (cyclesCompleted == 1) "cycle" else "cycles"} completed"
                },
                style = MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic),
                color = if (cyclesCompleted == 0) PlumMuted else SageGreen,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(24.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = { isRunning = !isRunning },
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("breathing_toggle_button"),
                    shape = RoundedCornerShape(50)
                ) {
                    Text(if (isRunning) "Pause" else "Resume", color = DeepPlum)
                }
                Button(
                    onClick = {
                        isRunning = false
                        onCompleted()
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("breathing_complete_button"),
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = DeepPlum)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.size(6.dp))
                    Text("Mark Done")
                }
            }
        }
    }
}

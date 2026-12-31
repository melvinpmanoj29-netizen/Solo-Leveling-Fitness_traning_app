package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.PulsingStatusChip
import com.example.ui.components.SystemActionButton
import com.example.ui.components.SystemBarMeter
import com.example.ui.components.SystemWindow
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.RajdhaniFontFamily
import com.example.ui.theme.SystemTheme
import com.example.viewmodel.ActiveRaidSession

@Composable
fun ActiveRaidPlayerScreen(
    session: ActiveRaidSession,
    onCompleteSet: () -> Unit,
    onSkipRest: () -> Unit,
    onSwapExercise: () -> Unit,
    onSkipExercise: () -> Unit,
    onTogglePause: () -> Unit,
    onFinishEarly: () -> Unit,
    onAbandon: () -> Unit
) {
    val palette = SystemTheme.palette
    var showExitConfirm by remember { mutableStateOf(false) }
    BackHandler { showExitConfirm = true }

    val ex = session.currentExercise
    val isSwapped = ex.id in session.swappedExercises && ex.alternativeName.isNotBlank()
    val displayName = if (isSwapped) ex.alternativeName else ex.name
    val isBoss = session.exerciseIndex == session.dungeon.exercises.lastIndex
    val accent = when {
        session.isResting -> palette.gold
        session.dungeon.isRedGate || isBoss -> palette.danger
        else -> palette.primary
    }

    val ringTarget = if (session.isResting) {
        (session.restSecondsLeft.toFloat() / session.restSecondsTotal.coerceAtLeast(1))
    } else {
        (session.currentSet.toFloat() / ex.sets.coerceAtLeast(1))
    }
    val ringProgress by animateFloatAsState(
        targetValue = ringTarget.coerceIn(0f, 1f),
        animationSpec = spring(dampingRatio = 0.8f, stiffness = 200f),
        label = "raid_ring"
    )

    val mins = session.elapsedSeconds / 60
    val secs = session.elapsedSeconds % 60
    val elapsedStr = "%02d:%02d".format(mins, secs)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        accent.copy(alpha = 0.14f),
                        palette.background,
                        palette.background
                    )
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { showExitConfirm = true }) {
                    Icon(Icons.Rounded.Close, contentDescription = "Exit raid", tint = palette.textPrimary)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = session.dungeon.title.uppercase(),
                        style = MaterialTheme.typography.titleLarge,
                        color = palette.textPrimary
                    )
                    Text(
                        text = "ELAPSED $elapsedStr · DRILL ${session.exerciseIndex + 1}/${session.dungeon.exercises.size}",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.textSecondary
                    )
                }
                IconButton(onClick = onTogglePause) {
                    Icon(
                        imageVector = if (session.timerPaused) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                        contentDescription = if (session.timerPaused) "Resume timer" else "Pause timer",
                        tint = accent
                    )
                }
            }

            Spacer(Modifier.height(10.dp))
            SystemBarMeter(
                progress = session.overallProgress,
                label = "RAID COMPLETION",
                valueText = "${(session.overallProgress * 100).toInt()}%",
                color = accent,
                height = 7.dp
            )

            Spacer(Modifier.height(28.dp))

            // Animated Progress Ring
            Box(
                modifier = Modifier.size(238.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val stroke = 14.dp.toPx()
                    val diameter = size.minDimension - stroke
                    val topLeft = Offset((size.width - diameter) / 2f, (size.height - diameter) / 2f)
                    drawArc(
                        color = Color.White.copy(alpha = 0.08f),
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = Size(diameter, diameter),
                        style = Stroke(width = stroke, cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = accent,
                        startAngle = -90f,
                        sweepAngle = ringProgress * 360f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = Size(diameter, diameter),
                        style = Stroke(width = stroke, cap = StrokeCap.Round)
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    PulsingStatusChip(
                        text = when {
                            session.timerPaused -> "PAUSED"
                            session.isResting -> "REST INTERVAL"
                            isBoss -> "BOSS FINISHER"
                            else -> "SET ACTIVE"
                        },
                        color = accent
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = if (session.isResting) "${session.restSecondsLeft}s" else "${session.currentSet}/${ex.sets}",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 48.sp,
                        color = palette.textPrimary
                    )
                    Text(
                        text = if (session.isResting) "BREATHE & RECOVER" else "SETS · ${ex.targetReps}",
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.textSecondary
                    )
                }
            }

            Spacer(Modifier.height(24.dp))

            // Exercise detail card
            SystemWindow(glowColor = accent, modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "${ex.statTag.code} FOCUS${if (ex.weightKg.isNotBlank()) " · ${ex.weightKg}" else ""}",
                        style = MaterialTheme.typography.labelSmall,
                        color = accent
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = displayName,
                        fontFamily = RajdhaniFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 28.sp,
                        color = palette.textPrimary,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Target: ${ex.targetReps}  ·  Rest: ${ex.restSeconds}s",
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.textSecondary
                    )
                }
            }

            Spacer(Modifier.height(22.dp))

            if (session.isResting) {
                SystemActionButton(
                    text = "SKIP REST & START SET ${session.currentSet}",
                    icon = Icons.Rounded.FastForward,
                    accent = palette.gold,
                    onClick = onSkipRest,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "skip_rest_button"
                )
            } else {
                SystemActionButton(
                    text = if (isBoss && session.currentSet >= ex.sets) "CLAIM VICTORY & FINISH RAID"
                    else "COMPLETE SET ${session.currentSet}",
                    icon = Icons.Rounded.CheckCircle,
                    accent = accent,
                    onClick = onCompleteSet,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "complete_set_button"
                )
            }

            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SystemActionButton(
                    text = if (isSwapped) "ORIGINAL" else "SWAP",
                    icon = Icons.Rounded.SwapHoriz,
                    filled = false,
                    accent = palette.tertiary,
                    enabled = ex.alternativeName.isNotBlank(),
                    onClick = onSwapExercise,
                    modifier = Modifier.weight(1f),
                    testTag = "swap_exercise_button"
                )
                SystemActionButton(
                    text = "SKIP DRILL",
                    icon = Icons.Rounded.FastForward,
                    filled = false,
                    accent = palette.textSecondary,
                    onClick = onSkipExercise,
                    modifier = Modifier.weight(1f),
                    testTag = "skip_exercise_button"
                )
            }

            Spacer(Modifier.height(12.dp))
            TextButton(onClick = onFinishEarly) {
                Text(
                    "FINISH RAID EARLY (+${session.dungeon.xpReward} XP)",
                    color = palette.primary,
                    style = MaterialTheme.typography.labelMedium
                )
            }
        }
    }

    if (showExitConfirm) {
        AlertDialog(
            onDismissRequest = { showExitConfirm = false },
            containerColor = palette.surfaceElevated,
            title = { Text("RETREAT FROM GATE?", style = MaterialTheme.typography.titleLarge, color = palette.danger) },
            text = { Text("Your current active timer session will close without claiming raid rewards.", color = palette.textSecondary) },
            confirmButton = {
                TextButton(onClick = { showExitConfirm = false; onAbandon() }) {
                    Text("RETREAT", color = palette.danger, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showExitConfirm = false }) {
                    Text("STAY", color = palette.primary)
                }
            }
        )
    }
}

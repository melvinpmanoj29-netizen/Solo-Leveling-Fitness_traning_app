package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DirectionsRun
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.DifficultyTier
import com.example.ui.components.AsyncDrawableBanner
import com.example.ui.components.HudSectionHeader
import com.example.ui.components.PulsingStatusChip
import com.example.ui.components.SystemActionButton
import com.example.ui.components.SystemBarMeter
import com.example.ui.components.SystemWindow
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.RajdhaniFontFamily
import com.example.ui.theme.SystemTheme
import com.example.viewmodel.SystemUiState
import kotlinx.coroutines.delay

@Composable
fun DailyQuestScreen(
    uiState: SystemUiState,
    onLogExercise: (String, Int, Float) -> Unit,
    onClaimRewards: () -> Unit,
    onClearPenalty: () -> Unit,
    onTriggerPenaltyPreview: () -> Unit,
    onUpdateTargets: (DifficultyTier, Int, Int, Int, Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = SystemTheme.palette
    val profile = uiState.profile
    val d = profile.daily
    val allDone = d.isComplete(
        profile.targetPushups, profile.targetSitups, profile.targetSquats, profile.targetRunKm
    )

    var showTargetDialog by remember { mutableStateOf(false) }
    var customInputKind by remember { mutableStateOf<String?>(null) }
    var customValueText by remember { mutableStateOf("") }

    // Built-in quick rest timer for sets
    var restLeft by remember { mutableIntStateOf(0) }
    LaunchedEffect(restLeft) {
        if (restLeft > 0) {
            delay(1000L)
            restLeft -= 1
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Penalty Zone Alert Banner (when active)
        if (d.penaltyActive) {
            item {
                SystemWindow(isDanger = true, cornerRadius = 16.dp, modifier = Modifier.fillMaxWidth()) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        AsyncDrawableBanner(
                            drawableRes = R.drawable.img_red_gate,
                            contentDescription = stringResource(R.string.red_gate_desc),
                            modifier = Modifier
                                .matchParentSize()
                                .clip(RoundedCornerShape(16.dp))
                        )
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .background(palette.background.copy(alpha = 0.72f))
                        )
                        Column(modifier = Modifier.padding(18.dp)) {
                            PulsingStatusChip(
                                text = "WARNING: PENALTY ZONE ACTIVE",
                                color = palette.danger,
                                reducedMotion = profile.reducedMotion
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = "PENALTY QUEST",
                                style = MaterialTheme.typography.headlineLarge,
                                color = palette.danger
                            )
                            Text(
                                text = "You missed a Hardcore daily reset. Complete the recovery challenge (20 burpees OR 5-min full stretch) to lift the debuff.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = palette.textPrimary
                            )
                            Spacer(Modifier.height(14.dp))
                            SystemActionButton(
                                text = "CLEAR PENALTY (+140 XP)",
                                icon = Icons.Rounded.CheckCircle,
                                accent = palette.danger,
                                filled = true,
                                onClick = onClearPenalty,
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "clear_penalty_button"
                            )
                        }
                    }
                }
            }
        }

        // Main Daily Quest Header Window
        item {
            SystemWindow(
                glowColor = if (allDone) palette.vitality else palette.primary,
                cornerRadius = 16.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        PulsingStatusChip(
                            text = when {
                                d.claimed -> "REWARD CLAIMED"
                                allDone -> "READY TO CLAIM"
                                else -> "QUEST AVAILABLE"
                            },
                            color = if (allDone) palette.vitality else palette.primary,
                            reducedMotion = profile.reducedMotion
                        )
                        IconButton(
                            onClick = { showTargetDialog = true },
                            modifier = Modifier.testTag("edit_targets_button")
                        ) {
                            Icon(
                                Icons.Outlined.Edit,
                                contentDescription = "Edit daily targets",
                                tint = palette.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "Daily Training",
                        style = MaterialTheme.typography.displayMedium,
                        color = palette.textPrimary
                    )
                    Text(
                        text = "${DifficultyTier.fromId(profile.difficultyId).label} tier · complete all four targets to earn rewards",
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.textSecondary
                    )
                    Spacer(Modifier.height(14.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(palette.background.copy(alpha = 0.6f))
                            .border(1.dp, palette.borderSubtle, RoundedCornerShape(10.dp))
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Outlined.Timer,
                                contentDescription = null,
                                tint = palette.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "RESET COUNTDOWN",
                                style = MaterialTheme.typography.labelMedium,
                                color = palette.textSecondary
                            )
                        }
                        Text(
                            text = uiState.midnightCountdown,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = if (profile.hardcoreMode) palette.gold else palette.primary
                        )
                    }
                }
            }
        }

        // 4 Iconic Daily Training Tasks
        item {
            DailyTaskCard(
                title = "Push-Ups",
                subtitle = "STR · Chest, Shoulders, Triceps",
                icon = Icons.Outlined.FitnessCenter,
                currentText = "${d.pushups} / ${profile.targetPushups}",
                progress = d.pushups.toFloat() / profile.targetPushups.coerceAtLeast(1),
                complete = d.pushups >= profile.targetPushups,
                quickA = "+10" to { onLogExercise("pushups", 10, 0f) },
                quickB = "+25" to { onLogExercise("pushups", 25, 0f) },
                onMinus = { onLogExercise("pushups", -10, 0f) },
                onCustom = {
                    customValueText = ""
                    customInputKind = "pushups"
                },
                tagPrefix = "pushups"
            )
        }

        item {
            DailyTaskCard(
                title = "Sit-Ups",
                subtitle = "VIT · Core & Trunk Stability",
                icon = Icons.Outlined.FitnessCenter,
                currentText = "${d.situps} / ${profile.targetSitups}",
                progress = d.situps.toFloat() / profile.targetSitups.coerceAtLeast(1),
                complete = d.situps >= profile.targetSitups,
                quickA = "+10" to { onLogExercise("situps", 10, 0f) },
                quickB = "+25" to { onLogExercise("situps", 25, 0f) },
                onMinus = { onLogExercise("situps", -10, 0f) },
                onCustom = {
                    customValueText = ""
                    customInputKind = "situps"
                },
                tagPrefix = "situps"
            )
        }

        item {
            DailyTaskCard(
                title = "Squats",
                subtitle = "STR / VIT · Legs & Power Base",
                icon = Icons.Outlined.FitnessCenter,
                currentText = "${d.squats} / ${profile.targetSquats}",
                progress = d.squats.toFloat() / profile.targetSquats.coerceAtLeast(1),
                complete = d.squats >= profile.targetSquats,
                quickA = "+10" to { onLogExercise("squats", 10, 0f) },
                quickB = "+25" to { onLogExercise("squats", 25, 0f) },
                onMinus = { onLogExercise("squats", -10, 0f) },
                onCustom = {
                    customValueText = ""
                    customInputKind = "squats"
                },
                tagPrefix = "squats"
            )
        }

        item {
            DailyTaskCard(
                title = "Running",
                subtitle = "AGI · Aerobic Engine & Speed",
                icon = Icons.Outlined.DirectionsRun,
                currentText = "${"%.1f".format(d.runKm)} / ${"%.1f".format(profile.targetRunKm)} km",
                progress = d.runKm / profile.targetRunKm.coerceAtLeast(0.1f),
                complete = d.runKm >= profile.targetRunKm - 0.01f,
                quickA = "+1 km" to { onLogExercise("run", 0, 1f) },
                quickB = "+2 km" to { onLogExercise("run", 0, 2f) },
                onMinus = { onLogExercise("run", 0, -0.5f) },
                onCustom = {
                    customValueText = ""
                    customInputKind = "run"
                },
                tagPrefix = "run"
            )
        }

        // Quick Set Rest Timer
        item {
            SystemWindow(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("SET REST TIMER", style = MaterialTheme.typography.labelLarge, color = palette.primary)
                        Text(
                            text = if (restLeft > 0) "Recovering · ${restLeft}s left" else "Tap to start interval",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (restLeft > 0) palette.gold else palette.textMuted
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(30, 60, 90).forEach { sec ->
                            Surface(
                                onClick = { restLeft = if (restLeft == sec) 0 else sec },
                                shape = RoundedCornerShape(8.dp),
                                color = if (restLeft > 0 && sec == 60) palette.primary.copy(alpha = 0.22f)
                                else palette.surfaceElevated,
                                modifier = Modifier.border(1.dp, palette.borderSubtle, RoundedCornerShape(8.dp))
                            ) {
                                Text(
                                    text = "${sec}s",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = palette.primary,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Claim Rewards Button
        item {
            SystemActionButton(
                text = when {
                    d.claimed -> "DAILY REWARDS CLAIMED"
                    allDone -> "CLAIM REWARDS (+360 XP · LOOT BOX)"
                    else -> "COMPLETE ALL 4 TASKS TO CLAIM"
                },
                icon = if (allDone && !d.claimed) Icons.Rounded.CardGiftcard else Icons.Rounded.CheckCircle,
                accent = if (allDone) palette.vitality else palette.primary,
                filled = allDone && !d.claimed,
                enabled = allDone && !d.claimed,
                onClick = onClaimRewards,
                modifier = Modifier.fillMaxWidth(),
                testTag = "claim_daily_rewards_button"
            )
        }

        // Optional Penalty Test Trigger (if Hardcore Mode enabled and not active)
        if (!d.penaltyActive) {
            item {
                SystemWindow(isDanger = true, showReticles = false, modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(
                                Icons.Outlined.WarningAmber,
                                contentDescription = null,
                                tint = palette.danger,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = if (profile.hardcoreMode) "HARDCORE MODE ON" else "PENALTY ZONE PREVIEW",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = palette.danger
                                )
                                Text(
                                    text = "Test the dramatic Penalty Quest recovery alert.",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.textMuted
                                )
                            }
                        }
                        TextButton(
                            onClick = onTriggerPenaltyPreview,
                            modifier = Modifier.testTag("preview_penalty_button")
                        ) {
                            Text("TRIGGER", color = palette.danger, fontFamily = RajdhaniFontFamily, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(12.dp)) }
    }

    // Custom Rep / Distance Input Dialog
    if (customInputKind != null) {
        val kind = customInputKind!!
        val isRun = kind == "run"
        AlertDialog(
            onDismissRequest = { customInputKind = null },
            containerColor = palette.surfaceElevated,
            title = {
                Text(
                    text = if (isRun) "LOG RUNNING KM" else "LOG ${kind.uppercase()}",
                    style = MaterialTheme.typography.titleLarge,
                    color = palette.primary
                )
            },
            text = {
                OutlinedTextField(
                    value = customValueText,
                    onValueChange = { customValueText = it },
                    label = { Text(if (isRun) "Distance (km)" else "Reps to add") },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = if (isRun) KeyboardType.Decimal else KeyboardType.Number
                    ),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    if (isRun) {
                        val km = customValueText.toFloatOrNull() ?: 0f
                        if (km > 0f) onLogExercise("run", 0, km)
                    } else {
                        val reps = customValueText.toIntOrNull() ?: 0
                        if (reps > 0) onLogExercise(kind, reps, 0f)
                    }
                    customInputKind = null
                }) {
                    Text("ADD", color = palette.primary, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { customInputKind = null }) {
                    Text("CANCEL", color = palette.textSecondary)
                }
            }
        )
    }

    // Difficulty Tier & Custom Target Editor Dialog
    if (showTargetDialog) {
        var selectedTier by remember { mutableStateOf(DifficultyTier.fromId(profile.difficultyId)) }
        var pText by remember { mutableStateOf(profile.targetPushups.toString()) }
        var siText by remember { mutableStateOf(profile.targetSitups.toString()) }
        var sqText by remember { mutableStateOf(profile.targetSquats.toString()) }
        var rText by remember { mutableStateOf(profile.targetRunKm.toString()) }

        AlertDialog(
            onDismissRequest = { showTargetDialog = false },
            containerColor = palette.surfaceElevated,
            title = {
                Text("DIFFICULTY & TARGETS", style = MaterialTheme.typography.titleLarge, color = palette.primary)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                        DifficultyTier.entries.forEach { tier ->
                            val sel = selectedTier == tier
                            Surface(
                                onClick = {
                                    selectedTier = tier
                                    pText = tier.pushups.toString()
                                    siText = tier.situps.toString()
                                    sqText = tier.squats.toString()
                                    rText = tier.runKm.toString()
                                },
                                shape = RoundedCornerShape(8.dp),
                                color = if (sel) palette.primary.copy(alpha = 0.22f) else palette.background,
                                modifier = Modifier
                                    .weight(1f)
                                    .border(1.dp, if (sel) palette.primary else palette.borderSubtle, RoundedCornerShape(8.dp))
                            ) {
                                Text(
                                    text = tier.label.take(4).uppercase(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (sel) palette.primary else palette.textSecondary,
                                    modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp)
                                )
                            }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(pText, { pText = it }, label = { Text("Push") }, singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(siText, { siText = it }, label = { Text("Sit") }, singleLine = true, modifier = Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(sqText, { sqText = it }, label = { Text("Squat") }, singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(rText, { rText = it }, label = { Text("Run km") }, singleLine = true, modifier = Modifier.weight(1f))
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    onUpdateTargets(
                        selectedTier,
                        pText.toIntOrNull() ?: selectedTier.pushups,
                        siText.toIntOrNull() ?: selectedTier.situps,
                        sqText.toIntOrNull() ?: selectedTier.squats,
                        rText.toFloatOrNull() ?: selectedTier.runKm
                    )
                    showTargetDialog = false
                }) {
                    Text("SAVE", color = palette.primary, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showTargetDialog = false }) {
                    Text("CANCEL", color = palette.textSecondary)
                }
            }
        )
    }
}

@Composable
private fun DailyTaskCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    currentText: String,
    progress: Float,
    complete: Boolean,
    quickA: Pair<String, () -> Unit>,
    quickB: Pair<String, () -> Unit>,
    onMinus: () -> Unit,
    onCustom: () -> Unit,
    tagPrefix: String
) {
    val palette = SystemTheme.palette
    val accent = if (complete) palette.vitality else palette.primary

    SystemWindow(glowColor = accent, showReticles = false, modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(accent.copy(alpha = 0.14f))
                        .border(1.dp, accent.copy(alpha = 0.4f), RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (complete) Icons.Rounded.CheckCircle else icon,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(title, style = MaterialTheme.typography.titleLarge, color = palette.textPrimary)
                    Text(subtitle, style = MaterialTheme.typography.labelSmall, color = palette.textMuted)
                }
                Text(
                    text = currentText,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = accent
                )
            }
            Spacer(Modifier.height(10.dp))
            SystemBarMeter(
                progress = progress,
                label = if (complete) "COMPLETE" else "IN PROGRESS",
                valueText = "${(progress.coerceIn(0f, 1f) * 100).toInt()}%",
                color = accent,
                height = 7.dp
            )
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onMinus,
                    modifier = Modifier.testTag("${tagPrefix}_minus")
                ) {
                    Icon(Icons.Rounded.Remove, contentDescription = "Decrease $title", tint = palette.textSecondary)
                }
                SystemActionButton(
                    text = quickA.first,
                    onClick = quickA.second,
                    filled = false,
                    accent = accent,
                    modifier = Modifier.weight(1f),
                    testTag = "${tagPrefix}_quick_a"
                )
                SystemActionButton(
                    text = quickB.first,
                    onClick = quickB.second,
                    filled = true,
                    accent = accent,
                    modifier = Modifier.weight(1f),
                    testTag = "${tagPrefix}_quick_b"
                )
                SystemActionButton(
                    text = "LOG",
                    onClick = onCustom,
                    filled = false,
                    accent = palette.tertiary,
                    modifier = Modifier.weight(0.85f),
                    testTag = "${tagPrefix}_custom"
                )
            }
        }
    }
}

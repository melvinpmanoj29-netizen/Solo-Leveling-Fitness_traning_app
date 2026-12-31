package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.DungeonRaid
import com.example.data.HunterRank
import com.example.data.RaidExercise
import com.example.data.StatType
import com.example.ui.components.SystemActionButton
import com.example.ui.components.SystemWindow
import com.example.ui.theme.SystemTheme

@Composable
fun WorkoutBuilderScreen(
    existing: DungeonRaid?,
    onSave: (DungeonRaid) -> Unit,
    onClose: () -> Unit
) {
    BackHandler { onClose() }
    val palette = SystemTheme.palette

    var title by remember { mutableStateOf(existing?.title ?: "") }
    var muscles by remember { mutableStateOf(existing?.muscles ?: "Push · Pull · Legs") }
    var bossFinisher by remember { mutableStateOf(existing?.bossFinisher ?: "60s Max Plank Hold") }
    var selectedRank by remember { mutableStateOf(existing?.rank ?: HunterRank.D) }
    var isRedGate by remember { mutableStateOf(existing?.isRedGate ?: false) }

    val exercises = remember {
        mutableStateListOf<RaidExercise>().apply {
            if (existing != null && existing.exercises.isNotEmpty()) {
                addAll(existing.exercises)
            } else {
                add(RaidExercise("ex_${System.currentTimeMillis()}_1", "Push-Ups", "12 reps", 3, 60, "", StatType.STR))
                add(RaidExercise("ex_${System.currentTimeMillis()}_2", "Goblet Squats", "15 reps", 3, 60, "", StatType.VIT))
            }
        }
    }

    var newExName by remember { mutableStateOf("") }
    var newExReps by remember { mutableStateOf("12 reps") }
    var newExSets by remember { mutableStateOf("3") }
    var newExRest by remember { mutableStateOf("60") }
    var newExWeight by remember { mutableStateOf("") }
    var newExStat by remember { mutableStateOf(StatType.STR) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onClose) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = palette.textPrimary)
            }
            Text(
                text = if (existing == null) "New Workout Split" else "Edit Workout Split",
                style = MaterialTheme.typography.headlineMedium,
                color = palette.textPrimary
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            SystemWindow(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Split / Gate Name") },
                        placeholder = { Text("e.g., Shadow Upper Body") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = muscles,
                        onValueChange = { muscles = it },
                        label = { Text("Target Focus") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = bossFinisher,
                        onValueChange = { bossFinisher = it },
                        label = { Text("Boss Finisher") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text("GATE RANK", style = MaterialTheme.typography.labelSmall, color = palette.primary)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                        listOf(HunterRank.E, HunterRank.D, HunterRank.C, HunterRank.B, HunterRank.A, HunterRank.S).forEach { r ->
                            val sel = selectedRank == r
                            Surface(
                                onClick = { selectedRank = r },
                                shape = RoundedCornerShape(8.dp),
                                color = if (sel) r.color.copy(alpha = 0.24f) else palette.background,
                                modifier = Modifier
                                    .weight(1f)
                                    .border(1.dp, if (sel) r.color else palette.borderSubtle, RoundedCornerShape(8.dp))
                            ) {
                                Text(
                                    text = r.code,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (sel) r.color else palette.textMuted,
                                    modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp)
                                )
                            }
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Mark as Red Gate", style = MaterialTheme.typography.titleMedium, color = palette.danger)
                            Text("High-intensity crimson styling & bonus XP", style = MaterialTheme.typography.labelSmall, color = palette.textMuted)
                        }
                        Switch(checked = isRedGate, onCheckedChange = { isRedGate = it })
                    }
                }
            }

            // Current exercises list
            Text("EXERCISES (${exercises.size})", style = MaterialTheme.typography.labelLarge, color = palette.primary)
            exercises.forEachIndexed { idx, ex ->
                SystemWindow(showReticles = false, modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${idx + 1}. ${ex.name}", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                            Text(
                                "${ex.sets} sets × ${ex.targetReps} · ${ex.restSeconds}s rest · ${ex.statTag.code}${if (ex.weightKg.isNotBlank()) " · ${ex.weightKg}" else ""}",
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.textSecondary
                            )
                        }
                        IconButton(onClick = { exercises.removeAt(idx) }) {
                            Icon(Icons.Outlined.Delete, contentDescription = "Remove exercise", tint = palette.danger, modifier = Modifier.size(20.dp))
                        }
                    }
                }
            }

            // Add Exercise Form
            SystemWindow(glowColor = palette.tertiary, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("ADD EXERCISE", style = MaterialTheme.typography.labelLarge, color = palette.tertiary)
                    OutlinedTextField(newExName, { newExName = it }, label = { Text("Exercise Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(newExReps, { newExReps = it }, label = { Text("Reps / Time") }, singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(newExSets, { newExSets = it }, label = { Text("Sets") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(0.6f))
                        OutlinedTextField(newExRest, { newExRest = it }, label = { Text("Rest s") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(0.6f))
                    }
                    OutlinedTextField(newExWeight, { newExWeight = it }, label = { Text("Weight (optional, e.g., 20kg)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        StatType.entries.forEach { st ->
                            val sel = newExStat == st
                            Surface(
                                onClick = { newExStat = st },
                                shape = RoundedCornerShape(6.dp),
                                color = if (sel) palette.tertiary.copy(alpha = 0.25f) else palette.background,
                                modifier = Modifier
                                    .weight(1f)
                                    .border(1.dp, if (sel) palette.tertiary else palette.borderSubtle, RoundedCornerShape(6.dp))
                            ) {
                                Text(st.code, style = MaterialTheme.typography.labelSmall, color = if (sel) palette.tertiary else palette.textMuted, modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp))
                            }
                        }
                    }
                    SystemActionButton(
                        text = "ADD DRILL",
                        icon = Icons.Rounded.Add,
                        accent = palette.tertiary,
                        filled = false,
                        enabled = newExName.isNotBlank(),
                        onClick = {
                            exercises.add(
                                RaidExercise(
                                    id = "ex_${System.currentTimeMillis()}",
                                    name = newExName.trim(),
                                    targetReps = newExReps.ifBlank { "10 reps" },
                                    sets = newExSets.toIntOrNull()?.coerceIn(1, 10) ?: 3,
                                    restSeconds = newExRest.toIntOrNull()?.coerceIn(10, 300) ?: 60,
                                    weightKg = newExWeight.trim(),
                                    statTag = newExStat
                                )
                            )
                            newExName = ""
                            newExWeight = ""
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Spacer(Modifier.height(10.dp))
            SystemActionButton(
                text = "SAVE CUSTOM SPLIT",
                icon = Icons.Rounded.Save,
                enabled = title.isNotBlank() && exercises.isNotEmpty(),
                onClick = {
                    val estMin = (exercises.sumOf { it.sets * (it.restSeconds + 40) } / 60).coerceAtLeast(10)
                    val xp = 180 + exercises.size * 45 + if (isRedGate) 140 else 0
                    val gold = 50 + exercises.size * 15
                    onSave(
                        DungeonRaid(
                            id = existing?.id ?: "custom_${System.currentTimeMillis()}",
                            title = title.trim(),
                            rank = selectedRank,
                            durationMinutes = estMin,
                            muscles = muscles.ifBlank { "Custom Split" },
                            xpReward = xp,
                            goldReward = gold,
                            bossFinisher = bossFinisher.ifBlank { "60s Finisher" },
                            isRedGate = isRedGate,
                            isCustom = true,
                            exercises = exercises.toList()
                        )
                    )
                },
                modifier = Modifier.fillMaxWidth(),
                testTag = "save_custom_workout_button"
            )
            Spacer(Modifier.height(20.dp))
        }
    }
}

package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Whatshot
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.DungeonRaid
import com.example.data.HunterRank
import com.example.ui.components.AsyncDrawableBanner
import com.example.ui.components.HudSectionHeader
import com.example.ui.components.PulsingStatusChip
import com.example.ui.components.RankCrestBadge
import com.example.ui.components.SystemActionButton
import com.example.ui.components.SystemWindow
import com.example.ui.theme.SystemTheme
import com.example.viewmodel.SystemUiState

@Composable
fun DungeonsScreen(
    uiState: SystemUiState,
    onEnterRaid: (DungeonRaid) -> Unit,
    onOpenBuilder: (DungeonRaid?) -> Unit,
    onDeleteCustom: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = SystemTheme.palette
    var filter by remember { mutableStateOf("ALL") }

    val filtered = remember(uiState.allDungeons, filter) {
        when (filter) {
            "E-D" -> uiState.allDungeons.filter { !it.isCustom && (it.rank == HunterRank.E || it.rank == HunterRank.D) }
            "C-B" -> uiState.allDungeons.filter { !it.isCustom && (it.rank == HunterRank.C || it.rank == HunterRank.B) }
            "RED" -> uiState.allDungeons.filter { it.isRedGate }
            "CUSTOM" -> uiState.allDungeons.filter { it.isCustom }
            else -> uiState.allDungeons
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Featured Gate Banner
        item {
            SystemWindow(cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    AsyncDrawableBanner(
                        drawableRes = R.drawable.img_dungeon_gate,
                        contentDescription = stringResource(R.string.dungeon_gate_desc),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(158.dp)
                            .clip(RoundedCornerShape(22.dp))
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        palette.background.copy(alpha = 0.45f),
                                        palette.cardGlass.copy(alpha = 0.95f)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(18.dp)
                    ) {
                        PulsingStatusChip(
                            text = "${uiState.profile.raidsCleared} Raids Cleared",
                            color = palette.primary,
                            reducedMotion = uiState.profile.reducedMotion
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Dungeon Raids",
                            style = MaterialTheme.typography.displayMedium,
                            color = palette.textPrimary
                        )
                        Text(
                            text = "Guided training sessions with rest timers and custom splits.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.textSecondary
                        )
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                HudSectionHeader(
                    kicker = "GATES",
                    title = "Select Raid",
                    modifier = Modifier.weight(1f)
                )
                SystemActionButton(
                    text = "NEW SPLIT",
                    icon = Icons.Rounded.Add,
                    filled = false,
                    onClick = { onOpenBuilder(null) },
                    testTag = "open_builder_button"
                )
            }
        }

        // Filter Chips
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    "ALL" to "All Gates",
                    "E-D" to "E–D Rank",
                    "C-B" to "C–B Rank",
                    "RED" to "Red Gates",
                    "CUSTOM" to "Custom (${uiState.customWorkouts.size})"
                ).forEach { (id, label) ->
                    val active = filter == id
                    val chipColor = if (id == "RED") palette.danger else palette.primary
                    Surface(
                        onClick = { filter = id },
                        shape = RoundedCornerShape(8.dp),
                        color = if (active) chipColor.copy(alpha = 0.22f) else palette.surfaceElevated.copy(alpha = 0.8f),
                        modifier = Modifier.border(
                            1.dp,
                            if (active) chipColor else palette.borderSubtle,
                            RoundedCornerShape(8.dp)
                        )
                    ) {
                        Text(
                            text = label.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (active) chipColor else palette.textSecondary,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                        )
                    }
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                SystemWindow(showReticles = false, modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("No Gates Match Filter", style = MaterialTheme.typography.titleLarge, color = palette.textPrimary)
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "Create your own custom workout split or switch back to All Gates.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.textSecondary
                        )
                    }
                }
            }
        } else {
            items(filtered, key = { it.id }) { dungeon ->
                DungeonGateCard(
                    dungeon = dungeon,
                    reducedMotion = uiState.profile.reducedMotion,
                    onEnter = { onEnterRaid(dungeon) },
                    onEdit = if (dungeon.isCustom) ({ onOpenBuilder(dungeon) }) else null,
                    onDelete = if (dungeon.isCustom) ({ onDeleteCustom(dungeon.id) }) else null
                )
            }
        }

        item { Spacer(Modifier.height(12.dp)) }
    }
}

@Composable
private fun DungeonGateCard(
    dungeon: DungeonRaid,
    reducedMotion: Boolean,
    onEnter: () -> Unit,
    onEdit: (() -> Unit)?,
    onDelete: (() -> Unit)?
) {
    val palette = SystemTheme.palette
    val accent = if (dungeon.isRedGate) palette.danger else dungeon.rank.color

    SystemWindow(
        isDanger = dungeon.isRedGate,
        glowColor = accent,
        cornerRadius = 14.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            if (dungeon.isRedGate) {
                AsyncDrawableBanner(
                    drawableRes = R.drawable.img_red_gate,
                    contentDescription = stringResource(R.string.red_gate_desc),
                    modifier = Modifier
                        .matchParentSize()
                        .clip(RoundedCornerShape(14.dp))
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(palette.background.copy(alpha = 0.80f))
                )
            }
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RankCrestBadge(rankCode = dungeon.rank.code, rankColor = accent, size = 54.dp)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (dungeon.isRedGate) {
                                PulsingStatusChip("RED GATE", palette.danger, reducedMotion = reducedMotion)
                            } else if (dungeon.isCustom) {
                                PulsingStatusChip("CUSTOM SPLIT", palette.tertiary, reducedMotion = true)
                            } else {
                                Text(
                                    text = dungeon.rank.title,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = accent
                                )
                            }
                        }
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = dungeon.title,
                            style = MaterialTheme.typography.headlineMedium,
                            color = palette.textPrimary
                        )
                        Text(
                            text = dungeon.muscles,
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.textSecondary
                        )
                    }
                    if (onEdit != null && onDelete != null) {
                        Row {
                            IconButton(onClick = onEdit) {
                                Icon(Icons.Outlined.Edit, contentDescription = "Edit split", tint = palette.primary, modifier = Modifier.size(20.dp))
                            }
                            IconButton(onClick = onDelete) {
                                Icon(Icons.Outlined.Delete, contentDescription = "Delete split", tint = palette.danger, modifier = Modifier.size(20.dp))
                            }
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.Schedule, contentDescription = null, tint = palette.textSecondary, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("${dungeon.durationMinutes} min", style = MaterialTheme.typography.labelMedium, color = palette.textSecondary)
                    }
                    Text("+${dungeon.xpReward} XP", style = MaterialTheme.typography.labelLarge, color = accent)
                    Text("+${dungeon.goldReward} G", style = MaterialTheme.typography.labelLarge, color = palette.gold)
                    Spacer(Modifier.weight(1f))
                    Text("${dungeon.exercises.size} drills", style = MaterialTheme.typography.labelSmall, color = palette.textMuted)
                }

                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(palette.background.copy(alpha = 0.6f))
                        .border(1.dp, accent.copy(alpha = 0.25f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Outlined.Whatshot, contentDescription = null, tint = accent, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "BOSS: ${dungeon.bossFinisher}",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.textPrimary
                    )
                }

                Spacer(Modifier.height(12.dp))
                SystemActionButton(
                    text = "ENTER RAID",
                    icon = Icons.Rounded.PlayArrow,
                    accent = accent,
                    onClick = onEnter,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "enter_raid_${dungeon.id}"
                )
            }
        }
    }
}

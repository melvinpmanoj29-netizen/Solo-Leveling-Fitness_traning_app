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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.example.data.SystemCatalog
import com.example.ui.components.HudSectionHeader
import com.example.ui.components.PulsingStatusChip
import com.example.ui.components.RankCrestBadge
import com.example.ui.components.SystemActionButton
import com.example.ui.components.SystemBarMeter
import com.example.ui.components.SystemWindow
import com.example.ui.theme.SystemTheme
import com.example.viewmodel.SystemUiState

@Composable
fun ShadowsScreen(
    uiState: SystemUiState,
    onOpenAnalytics: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = SystemTheme.palette
    val profile = uiState.profile
    val unlockedSet = profile.unlockedShadowIds.toSet()
    val totalPassiveBonus = SystemCatalog.shadows
        .filter { it.id in unlockedSet }
        .sumOf { it.xpBonusPercent }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SystemWindow(cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(20.dp)) {
                    PulsingStatusChip(
                        text = "Shadow Collection",
                        color = palette.tertiary,
                        reducedMotion = profile.reducedMotion
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "${unlockedSet.size} of ${SystemCatalog.shadows.size} Unlocked",
                        style = MaterialTheme.typography.displayMedium,
                        color = palette.textPrimary
                    )
                    Text(
                        text = "Milestone emblems earned through consistency, volume, and completed raids.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.textSecondary
                    )
                    Spacer(Modifier.height(16.dp))
                    SystemBarMeter(
                        progress = unlockedSet.size.toFloat() / SystemCatalog.shadows.size.coerceAtLeast(1),
                        label = "Passive XP bonus · +$totalPassiveBonus%",
                        valueText = "${((unlockedSet.size.toFloat() / SystemCatalog.shadows.size) * 100).toInt()}%",
                        color = palette.tertiary
                    )
                    Spacer(Modifier.height(14.dp))
                    SystemActionButton(
                        text = "View Analytics & Heatmap",
                        icon = Icons.Outlined.Analytics,
                        accent = palette.primary,
                        filled = false,
                        onClick = onOpenAnalytics,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        item {
            HudSectionHeader(kicker = "MILESTONES", title = "Extracted Shadows")
        }

        items(SystemCatalog.shadows, key = { it.id }) { shadow ->
            val unlocked = shadow.id in unlockedSet
            val color = if (unlocked) shadow.rank.color else palette.textMuted
            SystemWindow(
                glowColor = color,
                showReticles = unlocked,
                modifier = Modifier
                    .fillMaxWidth()
                    .alpha(if (unlocked) 1f else 0.72f)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (unlocked) {
                        RankCrestBadge(rankCode = shadow.rank.code, rankColor = color, size = 54.dp)
                    } else {
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(palette.surfaceElevated)
                                .border(1.dp, palette.borderSubtle, RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Outlined.Lock, contentDescription = "Locked shadow", tint = palette.textMuted, modifier = Modifier.size(22.dp))
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (unlocked) "${shadow.rank.title} · EXTRACTED" else "${shadow.rank.title} · SEALED",
                            style = MaterialTheme.typography.labelSmall,
                            color = color
                        )
                        Text(
                            text = shadow.name,
                            style = MaterialTheme.typography.titleLarge,
                            color = if (unlocked) palette.textPrimary else palette.textSecondary
                        )
                        Text(
                            text = shadow.requirementLabel,
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.textMuted
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(color.copy(alpha = 0.14f))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Icon(Icons.Rounded.Shield, contentDescription = null, tint = color, modifier = Modifier.size(12.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("+${shadow.xpBonusPercent}%", style = MaterialTheme.typography.labelSmall, color = color)
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(12.dp)) }
    }
}

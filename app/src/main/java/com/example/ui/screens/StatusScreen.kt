package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.Bedtime
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.HunterRank
import com.example.data.StatType
import com.example.ui.components.HudSectionHeader
import com.example.ui.components.HunterRadarChart
import com.example.ui.components.PulsingStatusChip
import com.example.ui.components.RadarAxis
import com.example.ui.components.RankCrestBadge
import com.example.ui.components.SystemActionButton
import com.example.ui.components.SystemBarMeter
import com.example.ui.components.SystemWindow
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.ui.theme.SystemTheme
import com.example.viewmodel.SystemUiState

@Composable
fun StatusScreen(
    uiState: SystemUiState,
    onAllocateStat: (StatType) -> Unit,
    onSelectRadarStat: (String) -> Unit,
    onOpenDaily: () -> Unit,
    onOpenAnalytics: () -> Unit,
    onOpenOnboarding: () -> Unit,
    onLogRecovery: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = SystemTheme.palette
    val profile = uiState.profile
    val rank = profile.rank
    val nextRank = HunterRank.nextRank(rank)
    val dailyDone = profile.daily.isComplete(
        profile.targetPushups, profile.targetSitups, profile.targetSquats, profile.targetRunKm
    )

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero Hunter Card — matte obsidian surface, circular emblem with delicate XP ring
        item {
            SystemWindow(
                cornerRadius = 24.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(22.dp)) {
                    // Metadata row: Rank chip & Gold balance
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        PulsingStatusChip(
                            text = rank.title,
                            color = palette.gold,
                            reducedMotion = true
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Rounded.MonetizationOn,
                                contentDescription = null,
                                tint = palette.gold,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = "${profile.gold} G",
                                style = MaterialTheme.typography.labelLarge,
                                color = palette.gold
                            )
                        }
                    }

                    Spacer(Modifier.height(20.dp))

                    // Emblem + Title + Name + Level + Streak
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RankCrestBadge(
                            rankCode = rank.code,
                            rankColor = palette.gold,
                            size = 68.dp,
                            ringProgress = profile.levelProgress()
                        )
                        Spacer(Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = profile.equippedTitle.uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(3.dp))
                            Text(
                                text = profile.name,
                                style = MaterialTheme.typography.headlineLarge,
                                color = palette.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(6.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = "LV. ${profile.level.toString().padStart(2, '0')}",
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 15.sp,
                                    letterSpacing = 0.4.sp,
                                    color = palette.gold
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(100.dp))
                                        .background(Color.White.copy(alpha = 0.06f))
                                        .padding(horizontal = 8.dp, vertical = 3.dp)
                                ) {
                                    Icon(
                                        Icons.Outlined.LocalFireDepartment,
                                        contentDescription = null,
                                        tint = palette.gold,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        text = "${profile.streakDays}D · ${profile.streakMultiplier}×",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = palette.textSecondary
                                    )
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(22.dp))

                    // XP bar — cool glacial slate-blue (#6FA8DC)
                    SystemBarMeter(
                        progress = profile.levelProgress(),
                        label = if (nextRank != null) "Next Rank · ${nextRank.title}" else "Peak Rank",
                        valueText = "${profile.xpIntoLevel()} / ${profile.xpNeededForNext()} XP",
                        color = palette.primary,
                        height = 5.dp
                    )

                    Spacer(Modifier.height(16.dp))

                    // HP / MP / Fatigue ultra-slim bars
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        SystemBarMeter(
                            progress = profile.hp.toFloat() / profile.maxHp.coerceAtLeast(1),
                            label = "HP",
                            valueText = "${profile.hp}/${profile.maxHp}",
                            color = palette.vitality,
                            modifier = Modifier.weight(1f),
                            height = 4.dp
                        )
                        SystemBarMeter(
                            progress = profile.mp.toFloat() / profile.maxMp.coerceAtLeast(1),
                            label = "MP",
                            valueText = "${profile.mp}/${profile.maxMp}",
                            color = palette.primary,
                            modifier = Modifier.weight(1f),
                            height = 4.dp
                        )
                        SystemBarMeter(
                            progress = profile.fatigue / 100f,
                            label = "Fatigue",
                            valueText = "${profile.fatigue}%",
                            color = if (profile.fatigue >= 65) palette.danger else palette.textSecondary,
                            modifier = Modifier.weight(1f),
                            height = 4.dp
                        )
                    }
                }
            }
        }

        // Inviting high-contrast Daily Training Action Card
        item {
            SystemWindow(
                isDanger = profile.daily.penaltyActive,
                cornerRadius = 20.dp,
                onClick = onOpenDaily,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("status_daily_banner")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = when {
                                profile.daily.penaltyActive -> "PENALTY ACTIVE"
                                dailyDone && !profile.daily.claimed -> "REWARD AVAILABLE"
                                profile.daily.claimed -> "COMPLETED"
                                else -> "QUEST AVAILABLE"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = when {
                                profile.daily.penaltyActive -> palette.danger
                                dailyDone -> palette.vitality
                                else -> palette.primary
                            }
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Player's Daily Training",
                            style = MaterialTheme.typography.titleLarge,
                            color = palette.textPrimary
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "Resets in ${uiState.midnightCountdown}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.textSecondary
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(
                                if (profile.daily.penaltyActive) palette.danger
                                else palette.textPrimary
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Rounded.ArrowForward,
                            contentDescription = "Open daily training",
                            tint = palette.background,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
            }
        }

        // Refined side-by-side Analytics & Tier/Start buttons
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SystemActionButton(
                    text = "Analytics",
                    icon = Icons.Outlined.Analytics,
                    filled = false,
                    accent = palette.textPrimary,
                    onClick = onOpenAnalytics,
                    modifier = Modifier.weight(1f),
                    testTag = "open_analytics_button"
                )
                SystemActionButton(
                    text = "Tier / Start",
                    icon = Icons.Outlined.Tune,
                    filled = false,
                    accent = palette.gold,
                    onClick = onOpenOnboarding,
                    modifier = Modifier.weight(1f),
                    testTag = "open_onboarding_button"
                )
            }
        }

        // Status Parameters Section
        item {
            HudSectionHeader(
                kicker = "Attributes",
                title = "Status Parameters",
                trailing = {
                    if (profile.freeStatPoints > 0) {
                        PulsingStatusChip(
                            text = "+${profile.freeStatPoints} Pts",
                            color = palette.gold,
                            reducedMotion = true
                        )
                    }
                }
            )
        }

        item {
            SystemWindow(cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                    StatType.entries.forEachIndexed { idx, stat ->
                        val valNum = profile.statValue(stat)
                        val isSelected = uiState.selectedRadarStat == stat.code
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (isSelected) Color.White.copy(alpha = 0.035f) else Color.Transparent
                                )
                                .clickable { onSelectRadarStat(stat.code) }
                                .padding(start = 6.dp, end = 2.dp, top = 8.dp, bottom = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Clean monochrome pill tag
                            Box(
                                modifier = Modifier
                                    .width(46.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color.White.copy(alpha = 0.06f))
                                    .border(1.dp, palette.borderSubtle, RoundedCornerShape(8.dp))
                                    .padding(vertical = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = stat.code,
                                    fontFamily = InterFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 11.sp,
                                    letterSpacing = 0.8.sp,
                                    color = palette.textPrimary
                                )
                            }

                            Spacer(Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stat.label,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = palette.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = stat.description,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp, lineHeight = 16.sp),
                                    color = palette.textMuted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Spacer(Modifier.width(8.dp))

                            // Right-aligned tabular figure
                            Text(
                                text = valNum.toString(),
                                fontFamily = PlusJakartaSansFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 20.sp,
                                color = palette.textPrimary,
                                modifier = Modifier.padding(end = 2.dp)
                            )

                            // Clean non-clipping 48dp IconButton holding minimal 30dp champagne circle
                            IconButton(
                                onClick = { onAllocateStat(stat) },
                                enabled = profile.freeStatPoints > 0,
                                modifier = Modifier.testTag("alloc_${stat.code.lowercase()}")
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (profile.freeStatPoints > 0) palette.gold.copy(alpha = 0.14f)
                                            else Color.White.copy(alpha = 0.04f)
                                        )
                                        .border(
                                            1.dp,
                                            if (profile.freeStatPoints > 0) palette.gold.copy(alpha = 0.55f)
                                            else palette.borderSubtle,
                                            CircleShape
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Rounded.Add,
                                        contentDescription = "Allocate point to ${stat.label}",
                                        tint = if (profile.freeStatPoints > 0) palette.gold else palette.textMuted,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                        if (idx < StatType.entries.lastIndex) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 6.dp)
                                    .height(1.dp)
                                    .background(palette.borderSubtle)
                            )
                        }
                    }
                }
            }
        }

        // Balance Radar Chart
        item {
            SystemWindow(cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "BALANCE PROFILE",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.textSecondary
                        )
                        val selectedEnum = StatType.entries.firstOrNull { it.code == uiState.selectedRadarStat }
                        if (selectedEnum != null) {
                            Text(
                                text = selectedEnum.label.uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.gold
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    HunterRadarChart(
                        axes = StatType.entries.map {
                            RadarAxis(it.code, it.label, profile.statValue(it))
                        },
                        selectedCode = uiState.selectedRadarStat,
                        onSelectAxis = onSelectRadarStat
                    )
                }
            }
        }

        // Recovery & Rest-Day Card
        item {
            SystemWindow(cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Outlined.Bedtime,
                            contentDescription = null,
                            tint = palette.vitality,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "RECOVERY",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.vitality
                        )
                        Spacer(Modifier.weight(1f))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(100.dp))
                                .background(Color.White.copy(alpha = 0.06f))
                                .padding(horizontal = 9.dp, vertical = 4.dp)
                        ) {
                            Icon(
                                Icons.Outlined.Shield,
                                contentDescription = null,
                                tint = palette.gold,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "${profile.restDayTokens} TOKENS",
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.textSecondary
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "Restore HP, lower fatigue, and earn INT XP via stretching, sleep, or breathwork.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.textSecondary
                    )
                    Spacer(Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        SystemActionButton(
                            text = "Log Recovery",
                            icon = Icons.Rounded.AutoAwesome,
                            accent = palette.vitality,
                            filled = false,
                            onClick = { onLogRecovery(false) },
                            modifier = Modifier.weight(1f),
                            testTag = "log_recovery_button"
                        )
                        SystemActionButton(
                            text = "Use Token",
                            icon = Icons.Outlined.Shield,
                            accent = palette.gold,
                            filled = true,
                            enabled = profile.restDayTokens > 0,
                            onClick = { onLogRecovery(true) },
                            modifier = Modifier.weight(1f),
                            testTag = "use_token_button"
                        )
                    }
                }
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}

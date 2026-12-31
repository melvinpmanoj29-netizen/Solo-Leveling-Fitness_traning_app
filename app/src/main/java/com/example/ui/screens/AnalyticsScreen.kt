package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.data.StatType
import com.example.ui.components.HudSectionHeader
import com.example.ui.components.HunterRadarChart
import com.example.ui.components.RadarAxis
import com.example.ui.components.SystemWindow
import com.example.ui.components.TrendSparklineChart
import com.example.ui.components.WeeklyHeatmapGrid
import com.example.ui.theme.SystemTheme
import com.example.viewmodel.SystemUiState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AnalyticsScreen(
    uiState: SystemUiState,
    onSelectRadarStat: (String) -> Unit,
    onClose: () -> Unit
) {
    BackHandler { onClose() }
    val palette = SystemTheme.palette
    val profile = uiState.profile
    val logs = uiState.logs

    // Build 70-day intensity map for heatmap
    val heatmapValues = remember(logs) {
        val byDate = logs.groupBy { it.dateKey }.mapValues { (_, list) ->
            (list.maxOfOrNull { it.intensity } ?: 0).coerceIn(0, 4)
        }
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val dayMs = 86_400_000L
        val now = System.currentTimeMillis()
        (69 downTo 0).map { offset ->
            byDate[sdf.format(Date(now - offset * dayMs))] ?: 0
        }
    }

    // Build 7-day XP trend
    val trendData = remember(logs) {
        val byDate = logs.groupBy { it.dateKey }.mapValues { (_, list) -> list.sumOf { it.xpEarned }.toFloat() }
        val keyFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val lblFmt = SimpleDateFormat("EEE", Locale.US)
        val dayMs = 86_400_000L
        val now = System.currentTimeMillis()
        val vals = mutableListOf<Float>()
        val lbls = mutableListOf<String>()
        for (i in 6 downTo 0) {
            val d = Date(now - i * dayMs)
            vals.add(byDate[keyFmt.format(d)] ?: 0f)
            lbls.add(lblFmt.format(d).uppercase())
        }
        vals to lbls
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onClose) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = palette.textPrimary)
            }
            Text("Analytics", style = MaterialTheme.typography.headlineMedium, color = palette.textPrimary)
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Personal Records Grid
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    PrMiniCard("PR PUSH-UPS", "${profile.prPushupsSession}", "reps/day", palette.primary, Modifier.weight(1f))
                    PrMiniCard("PR SQUATS", "${profile.prSquatsSession}", "reps/day", palette.tertiary, Modifier.weight(1f))
                    PrMiniCard("PR RUN", "${"%.1f".format(profile.prRunKmSession)}", "km/day", palette.gold, Modifier.weight(1f))
                }
            }

            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    PrMiniCard("TOTAL PUSH", "${profile.totalPushups}", "lifetime", palette.textPrimary, Modifier.weight(1f))
                    PrMiniCard("TOTAL RUN", "${"%.1f".format(profile.totalRunKm)}", "km total", palette.vitality, Modifier.weight(1f))
                    PrMiniCard("BEST STREAK", "${profile.bestStreak}D", "consecutive", palette.gold, Modifier.weight(1f))
                }
            }

            // 7-Day XP Trend
            item {
                SystemWindow(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("7-DAY XP VELOCITY", style = MaterialTheme.typography.labelLarge, color = palette.primary)
                        Spacer(Modifier.height(10.dp))
                        TrendSparklineChart(
                            values = trendData.first,
                            labels = trendData.second,
                            accentColor = palette.primary
                        )
                    }
                }
            }

            // 10-Week Heatmap Calendar
            item {
                SystemWindow(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("10-WEEK CONSISTENCY HEATMAP", style = MaterialTheme.typography.labelLarge, color = palette.primary)
                        Spacer(Modifier.height(12.dp))
                        WeeklyHeatmapGrid(intensities = heatmapValues)
                    }
                }
            }

            // Radar Snapshot
            item {
                SystemWindow(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("ATTRIBUTE BALANCE", style = MaterialTheme.typography.labelLarge, color = palette.primary)
                        HunterRadarChart(
                            axes = StatType.entries.map { RadarAxis(it.code, it.label, profile.statValue(it)) },
                            selectedCode = uiState.selectedRadarStat,
                            onSelectAxis = onSelectRadarStat
                        )
                    }
                }
            }

            item {
                HudSectionHeader(kicker = "HISTORY", title = "Recent Logs")
            }

            if (logs.isEmpty()) {
                item {
                    SystemWindow(showReticles = false, modifier = Modifier.fillMaxWidth()) {
                        Text(
                            "No workout logs yet. Complete a Daily Quest task or Dungeon Raid to populate your history.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.textSecondary,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            } else {
                items(logs.take(16)) { log ->
                    SystemWindow(showReticles = false, modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(log.label, style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                                Text("${log.dateKey} · ${log.category}", style = MaterialTheme.typography.labelSmall, color = palette.textMuted)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("+${log.xpEarned} XP", style = MaterialTheme.typography.labelLarge, color = palette.primary)
                                if (log.goldEarned > 0) {
                                    Text("+${log.goldEarned} G", style = MaterialTheme.typography.labelSmall, color = palette.gold)
                                }
                            }
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun PrMiniCard(
    label: String,
    value: String,
    unit: String,
    accent: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    val palette = SystemTheme.palette
    SystemWindow(glowColor = accent, showReticles = false, modifier = modifier) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = palette.textMuted, maxLines = 1)
            Spacer(Modifier.height(4.dp))
            Text(value, style = MaterialTheme.typography.headlineMedium, color = accent)
            Text(unit, style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
        }
    }
}

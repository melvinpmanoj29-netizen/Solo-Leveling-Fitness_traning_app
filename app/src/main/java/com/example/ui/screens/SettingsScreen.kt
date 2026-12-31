package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material.icons.outlined.Upload
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.components.SystemActionButton
import com.example.ui.components.SystemWindow
import com.example.ui.theme.SystemTheme
import com.example.viewmodel.SystemUiState
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(
    uiState: SystemUiState,
    onToggleHardcore: (Boolean) -> Unit,
    onToggleSound: (Boolean) -> Unit,
    onToggleReducedMotion: (Boolean) -> Unit,
    onToggleHighContrast: (Boolean) -> Unit,
    onExportJson: suspend () -> String,
    onImportJson: (String) -> Unit,
    onLoadDemo: () -> Unit,
    onResetFresh: () -> Unit,
    onReplayIntro: () -> Unit,
    onClose: () -> Unit
) {
    BackHandler { onClose() }
    val palette = SystemTheme.palette
    val profile = uiState.profile
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var showResetConfirm by remember { mutableStateOf(false) }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                val json = onExportJson()
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(json.toByteArray(Charsets.UTF_8))
                }
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            val content = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
            if (!content.isNullOrBlank()) {
                onImportJson(content)
            }
        }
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
            Text("Preferences", style = MaterialTheme.typography.headlineMedium, color = palette.textPrimary)
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            SystemWindow(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Text("Experience", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                    ToggleRow(
                        title = "Hardcore Mode",
                        subtitle = "Incomplete daily goals trigger a recovery penalty after midnight.",
                        checked = profile.hardcoreMode,
                        onCheckedChange = onToggleHardcore
                    )
                    ToggleRow(
                        title = "Sound Cues",
                        subtitle = "Subtle audio feedback for completions, timers, and milestones.",
                        checked = profile.soundEnabled,
                        onCheckedChange = onToggleSound
                    )
                    ToggleRow(
                        title = "Minimal Ambient Glow",
                        subtitle = "Turn on to disable subtle background lighting gradients.",
                        checked = profile.reducedMotion,
                        onCheckedChange = onToggleReducedMotion
                    )
                    ToggleRow(
                        title = "Elevated Contrast Surfaces",
                        subtitle = "Slightly lighter charcoal cards for bright daylight readability.",
                        checked = profile.highContrastDim,
                        onCheckedChange = onToggleHighContrast
                    )
                }
            }

            SystemWindow(glowColor = palette.tertiary, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("LOCAL BACKUP & RESTORE", style = MaterialTheme.typography.labelLarge, color = palette.tertiary)
                    Text(
                        "All progress, custom splits, stats, and shadows persist locally on this device. Export JSON anytime to back up.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.textSecondary
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        SystemActionButton(
                            text = "EXPORT JSON",
                            icon = Icons.Outlined.Download,
                            filled = false,
                            accent = palette.primary,
                            onClick = { exportLauncher.launch("system_awaken_backup.json") },
                            modifier = Modifier.weight(1f),
                            testTag = "export_json_button"
                        )
                        SystemActionButton(
                            text = "IMPORT JSON",
                            icon = Icons.Outlined.Upload,
                            filled = false,
                            accent = palette.tertiary,
                            onClick = { importLauncher.launch(arrayOf("application/json", "*/*")) },
                            modifier = Modifier.weight(1f),
                            testTag = "import_json_button"
                        )
                    }
                }
            }

            SystemWindow(isDanger = true, showReticles = false, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Profile & Intro", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                    SystemActionButton(
                        text = "Replay \"Arise\" Intro",
                        filled = false,
                        accent = palette.primary,
                        onClick = onReplayIntro,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "replay_intro_button"
                    )
                    SystemActionButton(
                        text = "Load Sample C-Rank Profile",
                        filled = false,
                        accent = palette.tertiary,
                        onClick = onLoadDemo,
                        modifier = Modifier.fillMaxWidth()
                    )
                    SystemActionButton(
                        text = "RESET ALL PROGRESS (LV. 1)",
                        icon = Icons.Outlined.RestartAlt,
                        accent = palette.danger,
                        filled = true,
                        onClick = { showResetConfirm = true },
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "reset_progress_button"
                    )
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            containerColor = palette.surfaceElevated,
            title = { Text("RESET SYSTEM DATA?", style = MaterialTheme.typography.titleLarge, color = palette.danger) },
            text = { Text("This clears all logs, custom workouts, stats, and gold and restarts at Level 1 (E-Rank). Consider exporting JSON first.", color = palette.textSecondary) },
            confirmButton = {
                TextButton(onClick = {
                    showResetConfirm = false
                    onResetFresh()
                }) {
                    Text("RESET NOW", color = palette.danger, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) {
                    Text("CANCEL", color = palette.primary)
                }
            }
        )
    }
}

@Composable
private fun ToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val palette = SystemTheme.palette
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

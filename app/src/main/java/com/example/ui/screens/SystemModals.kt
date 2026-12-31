package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.data.DifficultyTier
import com.example.data.LootReward
import com.example.ui.components.AsyncDrawableBanner
import com.example.ui.components.PulsingStatusChip
import com.example.ui.components.SystemActionButton
import com.example.ui.components.SystemWindow
import com.example.ui.theme.RajdhaniFontFamily
import com.example.ui.theme.SystemTheme

@Composable
fun LootBoxModal(
    reward: LootReward,
    onDismiss: () -> Unit
) {
    val palette = SystemTheme.palette
    val rarityColor = when (reward.rarity) {
        "LEGENDARY" -> palette.gold
        "EPIC" -> palette.tertiary
        else -> palette.primary
    }

    Dialog(onDismissRequest = onDismiss) {
        SystemWindow(glowColor = rarityColor, cornerRadius = 18.dp, modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                PulsingStatusChip(text = "${reward.rarity} LOOT BOX", color = rarityColor)
                Spacer(Modifier.height(14.dp))
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(rarityColor.copy(alpha = 0.16f))
                        .border(1.5.dp, rarityColor, RoundedCornerShape(16.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Rounded.CardGiftcard,
                        contentDescription = null,
                        tint = rarityColor,
                        modifier = Modifier.size(38.dp)
                    )
                }
                Spacer(Modifier.height(14.dp))
                Text(
                    text = reward.title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = palette.textPrimary,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = reward.detail,
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textSecondary,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(18.dp))
                SystemActionButton(
                    text = "STORE IN INVENTORY",
                    accent = rarityColor,
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "dismiss_loot_button"
                )
            }
        }
    }
}

@Composable
fun LevelUpModal(
    newLevel: Int,
    onDismiss: () -> Unit
) {
    val palette = SystemTheme.palette
    Dialog(onDismissRequest = onDismiss) {
        SystemWindow(glowColor = palette.primary, cornerRadius = 18.dp, modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                PulsingStatusChip(text = "SYSTEM NOTIFICATION", color = palette.primary)
                Spacer(Modifier.height(14.dp))
                Icon(
                    Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = palette.gold,
                    modifier = Modifier.size(44.dp)
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "LEVEL UP!",
                    fontFamily = RajdhaniFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 36.sp,
                    letterSpacing = 3.sp,
                    color = palette.primary
                )
                Text(
                    text = "You have reached Level $newLevel",
                    style = MaterialTheme.typography.titleLarge,
                    color = palette.textPrimary
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "+5 Free Stat Points awarded · HP & MP fully restored.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textSecondary,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(20.dp))
                SystemActionButton(
                    text = "ALLOCATE STATS",
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "dismiss_level_up_button"
                )
            }
        }
    }
}

@Composable
fun OnboardingTierScreen(
    currentName: String,
    currentTierId: String,
    onConfirm: (String, DifficultyTier, Boolean) -> Unit,
    onClose: () -> Unit
) {
    BackHandler { onClose() }
    val palette = SystemTheme.palette
    var name by remember { mutableStateOf(currentName) }
    var selectedTier by remember { mutableStateOf(DifficultyTier.fromId(currentTierId)) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
    ) {
        AsyncDrawableBanner(
            drawableRes = R.drawable.img_system_hero,
            contentDescription = stringResource(R.string.hero_banner_desc),
            modifier = Modifier
                .fillMaxWidth()
                .height(260.dp)
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            palette.background.copy(alpha = 0.65f),
                            palette.background.copy(alpha = 0.96f),
                            palette.background
                        )
                    )
                )
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp, vertical = 22.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                PulsingStatusChip(text = "Setup", color = palette.primary)
                IconButton(onClick = onClose) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close", tint = palette.textPrimary)
                }
            }
            Text(
                text = "Awaken",
                style = MaterialTheme.typography.displayLarge,
                color = palette.textPrimary
            )
            Text(
                text = "Personalize your profile and daily training tier. Start fresh at Level 1 or explore with a sample C-Rank profile.",
                style = MaterialTheme.typography.bodyLarge,
                color = palette.textSecondary
            )

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Hunter Name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Text("SELECT STARTING TIER", style = MaterialTheme.typography.labelLarge, color = palette.primary)
            DifficultyTier.entries.forEach { tier ->
                val isSelected = selectedTier == tier
                SystemWindow(
                    glowColor = if (isSelected) palette.primary else palette.textMuted,
                    showReticles = isSelected,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { selectedTier = tier }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = tier.label.uppercase(),
                                style = MaterialTheme.typography.titleLarge,
                                color = if (isSelected) palette.primary else palette.textPrimary
                            )
                            Text(
                                text = tier.subtitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = palette.textSecondary
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "${tier.pushups}/${tier.situps}/${tier.squats}\n${tier.runKm} km",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.gold,
                            textAlign = TextAlign.End
                        )
                    }
                }
            }

            Spacer(Modifier.height(6.dp))
            SystemActionButton(
                text = "START FRESH AT LEVEL 1 (E-RANK)",
                onClick = { onConfirm(name.trim(), selectedTier, false) },
                modifier = Modifier.fillMaxWidth(),
                testTag = "start_fresh_button"
            )
            SystemActionButton(
                text = "LOAD SHOWCASE C-RANK DEMO",
                filled = false,
                accent = palette.tertiary,
                onClick = { onConfirm(name.trim(), selectedTier, true) },
                modifier = Modifier.fillMaxWidth(),
                testTag = "load_demo_button"
            )
            Spacer(Modifier.height(20.dp))
        }
    }
}

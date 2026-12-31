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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.example.data.ShopItem
import com.example.data.ShopItemType
import com.example.data.SystemCatalog
import com.example.ui.components.HudSectionHeader
import com.example.ui.components.SystemActionButton
import com.example.ui.components.SystemWindow
import com.example.ui.theme.AccentTheme
import com.example.ui.theme.SystemTheme
import com.example.viewmodel.SystemUiState

@Composable
fun ShopInventoryScreen(
    uiState: SystemUiState,
    onBuyOrEquip: (ShopItem) -> Unit,
    onEquipAccent: (String) -> Unit,
    onEquipTitle: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = SystemTheme.palette
    val profile = uiState.profile

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Gold Balance & Tokens Header
        item {
            SystemWindow(cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Exchange", style = MaterialTheme.typography.labelSmall, color = palette.gold)
                        Text("Hunter Shop", style = MaterialTheme.typography.displayMedium, color = palette.textPrimary)
                        Text(
                            "${profile.restDayTokens} Rest-Day token(s) available",
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.textSecondary
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(palette.gold.copy(alpha = 0.16f))
                            .border(1.dp, palette.gold.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        Icon(Icons.Rounded.MonetizationOn, contentDescription = null, tint = palette.gold, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("${profile.gold}", style = MaterialTheme.typography.titleLarge, color = palette.gold)
                    }
                }
            }
        }

        // Equipped Loadout / Inventory Quick Switcher
        item {
            HudSectionHeader(kicker = "INVENTORY", title = "Unlocked Cosmetics")
        }

        item {
            SystemWindow(showReticles = false, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("HUD ACCENT THEMES", style = MaterialTheme.typography.labelSmall, color = palette.primary)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        AccentTheme.entries.filter { it.id in profile.unlockedAccents }.forEach { theme ->
                            val equipped = profile.activeAccentId == theme.id
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (equipped) theme.primary.copy(alpha = 0.22f) else palette.background)
                                    .border(1.dp, if (equipped) theme.primary else palette.borderSubtle, RoundedCornerShape(8.dp))
                                    .clickable { onEquipAccent(theme.id) }
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(12.dp)
                                        .clip(CircleShape)
                                        .background(theme.primary)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(theme.label.substringBefore(" "), style = MaterialTheme.typography.labelSmall, color = palette.textPrimary)
                            }
                        }
                    }

                    Spacer(Modifier.height(4.dp))
                    Text("HUNTER TITLES", style = MaterialTheme.typography.labelSmall, color = palette.primary)
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        profile.unlockedTitles.forEach { title ->
                            val equipped = profile.equippedTitle == title
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (equipped) palette.primary.copy(alpha = 0.14f) else palette.background.copy(alpha = 0.6f))
                                    .border(1.dp, if (equipped) palette.primary else palette.borderSubtle, RoundedCornerShape(8.dp))
                                    .clickable { onEquipTitle(title) }
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(title, style = MaterialTheme.typography.titleMedium, color = if (equipped) palette.primary else palette.textPrimary)
                                if (equipped) {
                                    Text("EQUIPPED", style = MaterialTheme.typography.labelSmall, color = palette.primary)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Shop Catalog
        item {
            HudSectionHeader(kicker = "EXCHANGE", title = "Available Goods")
        }

        items(SystemCatalog.shopItems, key = { it.id }) { item ->
            val owned = when (item.type) {
                ShopItemType.ACCENT -> item.payloadId in profile.unlockedAccents
                ShopItemType.TITLE -> item.payloadId in profile.unlockedTitles
                ShopItemType.TOKEN -> false
            }
            val equipped = when (item.type) {
                ShopItemType.ACCENT -> profile.activeAccentId == item.payloadId
                ShopItemType.TITLE -> profile.equippedTitle == item.payloadId
                ShopItemType.TOKEN -> false
            }
            val icon = when (item.type) {
                ShopItemType.ACCENT -> Icons.Outlined.Palette
                ShopItemType.TITLE -> Icons.Outlined.WorkspacePremium
                ShopItemType.TOKEN -> Icons.Outlined.Shield
            }
            val accentColor = when (item.type) {
                ShopItemType.ACCENT -> AccentTheme.fromId(item.payloadId).primary
                ShopItemType.TITLE -> palette.gold
                ShopItemType.TOKEN -> palette.tertiary
            }

            SystemWindow(glowColor = accentColor, showReticles = false, modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(accentColor.copy(alpha = 0.16f))
                            .border(1.dp, accentColor.copy(alpha = 0.5f), RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(icon, contentDescription = null, tint = accentColor, modifier = Modifier.size(22.dp))
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(item.title, style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                        Text(item.subtitle, style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
                    }
                    Spacer(Modifier.width(10.dp))
                    SystemActionButton(
                        text = when {
                            equipped -> "ACTIVE"
                            owned -> "EQUIP"
                            else -> "${item.priceGold} G"
                        },
                        icon = if (equipped) Icons.Rounded.CheckCircle else null,
                        accent = if (owned || equipped) palette.primary else palette.gold,
                        filled = !owned && !equipped && profile.gold >= item.priceGold,
                        enabled = equipped.not(),
                        onClick = { onBuyOrEquip(item) },
                        testTag = "shop_${item.id}"
                    )
                }
            }
        }

        item { Spacer(Modifier.height(12.dp)) }
    }
}

package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CheckBox
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckBox
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.ShadowParticleBackground
import com.example.ui.components.SystemAlertFlashOverlay
import com.example.ui.screens.ActiveRaidPlayerScreen
import com.example.ui.screens.AnalyticsScreen
import com.example.ui.screens.AriseSplashScreen
import com.example.ui.screens.DailyQuestScreen
import com.example.ui.screens.DungeonsScreen
import com.example.ui.screens.LevelUpModal
import com.example.ui.screens.LootBoxModal
import com.example.ui.screens.OnboardingTierScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.ShadowsScreen
import com.example.ui.screens.ShopInventoryScreen
import com.example.ui.screens.StatusScreen
import com.example.ui.screens.WorkoutBuilderScreen
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.RajdhaniFontFamily
import com.example.ui.theme.SystemAwakenTheme
import com.example.ui.theme.SystemTheme
import com.example.viewmodel.AppTab
import com.example.viewmodel.OverlayRoute
import com.example.viewmodel.SystemViewModel
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    private val viewModel: SystemViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            SystemAwakenTheme(
                accentTheme = uiState.accentTheme,
                highContrastDim = uiState.profile.highContrastDim
            ) {
                SystemAwakenApp(
                    uiState = uiState,
                    viewModel = viewModel
                )
            }
        }
    }
}

private data class NavDest(
    val tab: AppTab,
    val label: String,
    val iconOutline: ImageVector,
    val iconFilled: ImageVector
)

private val navDestinations = listOf(
    NavDest(AppTab.STATUS, "Status", Icons.Outlined.Person, Icons.Rounded.Person),
    NavDest(AppTab.DAILY, "Daily", Icons.Outlined.CheckBox, Icons.Rounded.CheckBox),
    NavDest(AppTab.DUNGEONS, "Dungeons", Icons.Outlined.Explore, Icons.Rounded.Explore),
    NavDest(AppTab.SHADOWS, "Shadows", Icons.Outlined.AutoAwesome, Icons.Rounded.AutoAwesome),
    NavDest(AppTab.SHOP, "Shop", Icons.Outlined.Storefront, Icons.Rounded.Storefront)
)

@Composable
private fun SystemAwakenApp(
    uiState: com.example.viewmodel.SystemUiState,
    viewModel: SystemViewModel
) {
    val palette = SystemTheme.palette

    LaunchedEffect(uiState.statusToast) {
        if (uiState.statusToast != null) {
            delay(2800L)
            viewModel.clearToast()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
    ) {
        ShadowParticleBackground(enabled = !uiState.profile.reducedMotion)

        if (uiState.isLoading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = palette.primary)
                    Spacer(Modifier.size(12.dp))
                    Text("INITIALIZING SYSTEM...", style = MaterialTheme.typography.labelLarge, color = palette.primary)
                }
            }
        } else if (uiState.activeRaid != null) {
            ActiveRaidPlayerScreen(
                session = uiState.activeRaid,
                onCompleteSet = viewModel::completeRaidSet,
                onSkipRest = viewModel::skipRaidRest,
                onSwapExercise = viewModel::swapCurrentExercise,
                onSkipExercise = viewModel::skipRaidExercise,
                onTogglePause = viewModel::toggleRaidPause,
                onFinishEarly = viewModel::finishRaid,
                onAbandon = viewModel::abandonRaid
            )
        } else when (uiState.overlayRoute) {
            OverlayRoute.ANALYTICS -> AnalyticsScreen(
                uiState = uiState,
                onSelectRadarStat = viewModel::selectRadarStat,
                onClose = viewModel::closeOverlay
            )
            OverlayRoute.SETTINGS -> SettingsScreen(
                uiState = uiState,
                onToggleHardcore = viewModel::toggleHardcoreMode,
                onToggleSound = viewModel::toggleSound,
                onToggleReducedMotion = viewModel::toggleReducedMotion,
                onToggleHighContrast = viewModel::toggleHighContrastDim,
                onExportJson = viewModel::exportBackupJson,
                onImportJson = viewModel::importBackupJson,
                onLoadDemo = viewModel::loadDemoProfile,
                onResetFresh = viewModel::resetProgressFresh,
                onReplayIntro = viewModel::replayIntro,
                onClose = viewModel::closeOverlay
            )
            OverlayRoute.BUILDER -> WorkoutBuilderScreen(
                existing = uiState.editingWorkout,
                onSave = viewModel::saveCustomWorkout,
                onClose = viewModel::closeOverlay
            )
            OverlayRoute.ONBOARDING -> OnboardingTierScreen(
                currentName = uiState.profile.name,
                currentTierId = uiState.profile.difficultyId,
                onConfirm = viewModel::completeOnboarding,
                onClose = viewModel::closeOverlay
            )
            OverlayRoute.NONE -> {
                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val useRail = maxWidth >= 720.dp

                    if (useRail) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .statusBarsPadding()
                                .navigationBarsPadding()
                        ) {
                            NavigationRail(
                                containerColor = palette.surface.copy(alpha = 0.92f),
                                contentColor = palette.textSecondary,
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .border(0.5.dp, palette.borderSubtle)
                            ) {
                                Spacer(Modifier.size(16.dp))
                                Text(
                                    text = "SYS",
                                    fontFamily = RajdhaniFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp,
                                    color = palette.primary
                                )
                                Spacer(Modifier.size(16.dp))
                                navDestinations.forEach { dest ->
                                    val selected = uiState.activeTab == dest.tab
                                    NavigationRailItem(
                                        selected = selected,
                                        onClick = { viewModel.selectTab(dest.tab) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) dest.iconFilled else dest.iconOutline,
                                                contentDescription = dest.label
                                            )
                                        },
                                        label = { Text(dest.label, style = MaterialTheme.typography.labelSmall) },
                                        colors = NavigationRailItemDefaults.colors(
                                            selectedIconColor = palette.primary,
                                            selectedTextColor = palette.primary,
                                            indicatorColor = palette.primary.copy(alpha = 0.16f),
                                            unselectedIconColor = palette.textMuted,
                                            unselectedTextColor = palette.textMuted
                                        ),
                                        modifier = Modifier.testTag("nav_${dest.tab.name.lowercase()}")
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                SystemTopBar(
                                    level = uiState.profile.level,
                                    rankCode = uiState.profile.rank.code,
                                    onAnalytics = { viewModel.openOverlay(OverlayRoute.ANALYTICS) },
                                    onSettings = { viewModel.openOverlay(OverlayRoute.SETTINGS) }
                                )
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxWidth(),
                                    contentAlignment = Alignment.TopCenter
                                ) {
                                    Box(modifier = Modifier.widthIn(max = 760.dp).fillMaxSize()) {
                                        TabContent(uiState, viewModel)
                                    }
                                }
                            }
                        }
                    } else {
                        Scaffold(
                            containerColor = Color.Transparent,
                            contentWindowInsets = WindowInsets(0, 0, 0, 0),
                            topBar = {
                                SystemTopBar(
                                    level = uiState.profile.level,
                                    rankCode = uiState.profile.rank.code,
                                    onAnalytics = { viewModel.openOverlay(OverlayRoute.ANALYTICS) },
                                    onSettings = { viewModel.openOverlay(OverlayRoute.SETTINGS) },
                                    modifier = Modifier.statusBarsPadding()
                                )
                            },
                            bottomBar = {
                                Column {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(1.dp)
                                            .background(palette.borderSubtle)
                                    )
                                    NavigationBar(
                                        containerColor = palette.surface.copy(alpha = 0.96f),
                                        contentColor = palette.textSecondary,
                                        tonalElevation = 0.dp
                                    ) {
                                        navDestinations.forEach { dest ->
                                            val selected = uiState.activeTab == dest.tab
                                            NavigationBarItem(
                                                selected = selected,
                                                onClick = { viewModel.selectTab(dest.tab) },
                                                icon = {
                                                    Icon(
                                                        imageVector = dest.iconOutline,
                                                        contentDescription = dest.label,
                                                        modifier = Modifier.size(21.dp)
                                                    )
                                                },
                                                label = {
                                                    Text(
                                                        text = dest.label,
                                                        style = MaterialTheme.typography.labelSmall.copy(
                                                            letterSpacing = 0.2.sp,
                                                            fontSize = 10.5.sp
                                                        ),
                                                        maxLines = 1
                                                    )
                                                },
                                                colors = NavigationBarItemDefaults.colors(
                                                    selectedIconColor = palette.textPrimary,
                                                    selectedTextColor = palette.textPrimary,
                                                    indicatorColor = Color.White.copy(alpha = 0.10f),
                                                    unselectedIconColor = palette.textMuted,
                                                    unselectedTextColor = palette.textMuted
                                                ),
                                                modifier = Modifier.testTag("nav_${dest.tab.name.lowercase()}")
                                            )
                                        }
                                    }
                                }
                            }
                        ) { innerPadding ->
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(innerPadding)
                            ) {
                                TabContent(uiState, viewModel)
                            }
                        }
                    }
                }
            }
        }

        // Subtle wash feedback for level-up or penalty
        SystemAlertFlashOverlay(
            levelUpFlashAlpha = uiState.levelUpFlashAlpha,
            penaltyVignetteAlpha = uiState.penaltyVignetteAlpha
        )

        // Refined floating toast pill
        AnimatedVisibility(
            visible = uiState.statusToast != null,
            enter = fadeIn() + slideInVertically { -it },
            exit = fadeOut() + slideOutVertically { -it },
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 64.dp, start = 20.dp, end = 20.dp)
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(100.dp))
                    .background(palette.surfaceElevated)
                    .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(100.dp))
                    .padding(horizontal = 18.dp, vertical = 10.dp)
            ) {
                Text(
                    text = uiState.statusToast ?: "",
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.textPrimary
                )
            }
        }

        // Loot Box & Level Up Modals
        if (uiState.pendingLootReward != null) {
            LootBoxModal(
                reward = uiState.pendingLootReward,
                onDismiss = viewModel::dismissLootModal
            )
        }
        if (uiState.showLevelUpBanner) {
            LevelUpModal(
                newLevel = uiState.lastLevelReached,
                onDismiss = {
                    viewModel.dismissLevelUpBanner()
                    viewModel.selectTab(AppTab.STATUS)
                }
            )
        }

        // Dramatic full-screen "Arise" splash / loading screen
        if (uiState.showSplash) {
            AriseSplashScreen(
                soundEnabled = uiState.profile.soundEnabled,
                reducedMotion = uiState.profile.reducedMotion,
                onToggleSound = viewModel::toggleSound,
                onTriggerAriseAudio = viewModel::playAriseAudio,
                onFinished = viewModel::dismissSplash
            )
        }
    }
}

@Composable
private fun SystemTopBar(
    level: Int,
    rankCode: String,
    onAnalytics: () -> Unit,
    onSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = SystemTheme.palette
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "Awaken",
                fontFamily = RajdhaniFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 21.sp,
                letterSpacing = (-0.5).sp,
                color = palette.textPrimary
            )
            Spacer(Modifier.width(10.dp))
            Text(
                text = "$rankCode · LV.${level.toString().padStart(2, '0')}",
                style = MaterialTheme.typography.labelSmall,
                color = palette.gold,
                modifier = Modifier
                    .clip(RoundedCornerShape(100.dp))
                    .background(palette.gold.copy(alpha = 0.11f))
                    .border(1.dp, palette.gold.copy(alpha = 0.24f), RoundedCornerShape(100.dp))
                    .padding(horizontal = 9.dp, vertical = 4.dp)
            )
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            IconButton(
                onClick = onAnalytics,
                modifier = Modifier.testTag("topbar_analytics_button")
            ) {
                Icon(
                    Icons.Outlined.Analytics,
                    contentDescription = "Analytics",
                    tint = palette.textPrimary.copy(alpha = 0.80f),
                    modifier = Modifier.size(20.dp)
                )
            }
            IconButton(
                onClick = onSettings,
                modifier = Modifier.testTag("topbar_settings_button")
            ) {
                Icon(
                    Icons.Outlined.Settings,
                    contentDescription = "Settings",
                    tint = palette.textPrimary.copy(alpha = 0.80f),
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun TabContent(
    uiState: com.example.viewmodel.SystemUiState,
    viewModel: SystemViewModel
) {
    when (uiState.activeTab) {
        AppTab.STATUS -> StatusScreen(
            uiState = uiState,
            onAllocateStat = viewModel::allocateStat,
            onSelectRadarStat = viewModel::selectRadarStat,
            onOpenDaily = { viewModel.selectTab(AppTab.DAILY) },
            onOpenAnalytics = { viewModel.openOverlay(OverlayRoute.ANALYTICS) },
            onOpenOnboarding = { viewModel.openOverlay(OverlayRoute.ONBOARDING) },
            onLogRecovery = viewModel::logRecoveryRest
        )
        AppTab.DAILY -> DailyQuestScreen(
            uiState = uiState,
            onLogExercise = viewModel::logDailyExercise,
            onClaimRewards = viewModel::claimDailyRewards,
            onClearPenalty = viewModel::clearPenaltyQuest,
            onTriggerPenaltyPreview = viewModel::triggerPenaltyPreview,
            onUpdateTargets = viewModel::updateDifficultyTargets
        )
        AppTab.DUNGEONS -> DungeonsScreen(
            uiState = uiState,
            onEnterRaid = viewModel::startRaid,
            onOpenBuilder = { viewModel.openOverlay(OverlayRoute.BUILDER, editWorkout = it) },
            onDeleteCustom = viewModel::deleteCustomWorkout
        )
        AppTab.SHADOWS -> ShadowsScreen(
            uiState = uiState,
            onOpenAnalytics = { viewModel.openOverlay(OverlayRoute.ANALYTICS) }
        )
        AppTab.SHOP -> ShopInventoryScreen(
            uiState = uiState,
            onBuyOrEquip = viewModel::buyOrEquipShopItem,
            onEquipAccent = viewModel::equipAccent,
            onEquipTitle = viewModel::equipTitle
        )
    }
}

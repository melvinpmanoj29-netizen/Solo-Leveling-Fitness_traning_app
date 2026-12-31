package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ActivityLogEntry
import com.example.data.DailyQuestProgress
import com.example.data.DifficultyTier
import com.example.data.DungeonRaid
import com.example.data.HunterProfile
import com.example.data.HunterRank
import com.example.data.LootReward
import com.example.data.RaidExercise
import com.example.data.ShopItem
import com.example.data.ShopItemType
import com.example.data.StatType
import com.example.data.SystemAudioEngine
import com.example.data.SystemCatalog
import com.example.data.SystemDatabase
import com.example.data.SystemRepository
import com.example.data.calculateLevelForXp
import com.example.data.todayDateKey
import com.example.ui.theme.AccentTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Calendar
import kotlin.math.roundToInt
import kotlin.random.Random

enum class AppTab(val label: String) {
    STATUS("Status"),
    DAILY("Daily"),
    DUNGEONS("Dungeons"),
    SHADOWS("Shadows"),
    SHOP("Shop")
}

enum class OverlayRoute {
    NONE,
    ANALYTICS,
    SETTINGS,
    BUILDER,
    ONBOARDING
}

data class ActiveRaidSession(
    val dungeon: DungeonRaid,
    val exerciseIndex: Int = 0,
    val currentSet: Int = 1,
    val isResting: Boolean = false,
    val restSecondsLeft: Int = 0,
    val restSecondsTotal: Int = 45,
    val timerPaused: Boolean = false,
    val elapsedSeconds: Int = 0,
    val completedSetsCount: Int = 0,
    val swappedExercises: Set<String> = emptySet()
) {
    val currentExercise: RaidExercise
        get() = dungeon.exercises.getOrElse(exerciseIndex) { dungeon.exercises.first() }
    val totalSetsAll: Int
        get() = dungeon.exercises.sumOf { it.sets }.coerceAtLeast(1)
    val overallProgress: Float
        get() = (completedSetsCount.toFloat() / totalSetsAll).coerceIn(0f, 1f)
}

data class SystemUiState(
    val isLoading: Boolean = true,
    val profile: HunterProfile = SystemCatalog.createFreshProfile(),
    val logs: List<ActivityLogEntry> = emptyList(),
    val customWorkouts: List<DungeonRaid> = emptyList(),
    val activeTab: AppTab = AppTab.STATUS,
    val overlayRoute: OverlayRoute = OverlayRoute.NONE,
    val activeRaid: ActiveRaidSession? = null,
    val editingWorkout: DungeonRaid? = null,
    val midnightCountdown: String = "00:00:00",
    val pendingLootReward: LootReward? = null,
    val showLevelUpBanner: Boolean = false,
    val lastLevelReached: Int = 1,
    val levelUpFlashAlpha: Float = 0f,
    val penaltyVignetteAlpha: Float = 0f,
    val statusToast: String? = null,
    val selectedRadarStat: String? = "STR",
    val showSplash: Boolean = true
) {
    val accentTheme: AccentTheme get() = AccentTheme.fromId(profile.activeAccentId)
    val allDungeons: List<DungeonRaid> get() = customWorkouts + SystemCatalog.dungeons
}

class SystemViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = SystemRepository(SystemDatabase.getInstance(application))
    private val audio = SystemAudioEngine(application)

    private val _uiState = MutableStateFlow(SystemUiState())
    val uiState: StateFlow<SystemUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureInitialized()
            launch {
                repository.profileFlow.collect { profile ->
                    if (profile != null) {
                        val synced = ensureDayRolledOver(profile)
                        if (synced !== profile) {
                            repository.saveProfile(synced)
                        }
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                profile = synced,
                                penaltyVignetteAlpha = if (synced.daily.penaltyActive) 0.72f else 0f
                            )
                        }
                    }
                }
            }
            launch {
                repository.logsFlow.collect { logs ->
                    _uiState.update { it.copy(logs = logs) }
                }
            }
            launch {
                repository.customWorkoutsFlow.collect { list ->
                    _uiState.update { it.copy(customWorkouts = list) }
                }
            }
        }

        // Midnight countdown + active raid timer loop (1 Hz)
        viewModelScope.launch {
            while (true) {
                delay(1000L)
                updateCountdownTick()
                tickActiveRaidTimer()
            }
        }
    }

    private fun updateCountdownTick() {
        val cal = Calendar.getInstance()
        val nowSec = cal.get(Calendar.HOUR_OF_DAY) * 3600 +
            cal.get(Calendar.MINUTE) * 60 +
            cal.get(Calendar.SECOND)
        val remain = (86400 - nowSec).coerceAtLeast(0)
        val h = remain / 3600
        val m = (remain % 3600) / 60
        val s = remain % 60
        val formatted = "%02d:%02d:%02d".format(h, m, s)
        _uiState.update { it.copy(midnightCountdown = formatted) }
    }

    private fun ensureDayRolledOver(profile: HunterProfile): HunterProfile {
        val today = todayDateKey()
        if (profile.daily.dateKey == today) return profile
        val yesterdayDone = profile.daily.isComplete(
            profile.targetPushups, profile.targetSitups, profile.targetSquats, profile.targetRunKm
        ) || profile.daily.claimed
        val triggerPenalty = profile.hardcoreMode && !yesterdayDone && !profile.daily.penaltyClearedToday
        val nextStreak = if (yesterdayDone) profile.streakDays else (if (profile.hardcoreMode) 0 else profile.streakDays)
        return profile.copy(
            streakDays = nextStreak,
            fatigue = (profile.fatigue - 25).coerceAtLeast(0),
            hp = (profile.hp + 20).coerceAtMost(profile.maxHp),
            daily = DailyQuestProgress(
                dateKey = today,
                penaltyActive = triggerPenalty
            )
        )
    }

    fun selectTab(tab: AppTab) {
        audio.playClick(_uiState.value.profile.soundEnabled)
        _uiState.update { it.copy(activeTab = tab, overlayRoute = OverlayRoute.NONE) }
    }

    fun openOverlay(route: OverlayRoute, editWorkout: DungeonRaid? = null) {
        audio.playClick(_uiState.value.profile.soundEnabled)
        _uiState.update { it.copy(overlayRoute = route, editingWorkout = editWorkout) }
    }

    fun closeOverlay() {
        _uiState.update { it.copy(overlayRoute = OverlayRoute.NONE, editingWorkout = null) }
    }

    fun selectRadarStat(code: String) {
        audio.playClick(_uiState.value.profile.soundEnabled)
        _uiState.update { it.copy(selectedRadarStat = code) }
    }

    fun clearToast() {
        _uiState.update { it.copy(statusToast = null) }
    }

    fun dismissSplash() {
        _uiState.update { it.copy(showSplash = false) }
    }

    fun replayIntro() {
        _uiState.update { it.copy(showSplash = true, overlayRoute = OverlayRoute.NONE) }
    }

    fun playAriseAudio() {
        audio.playArise(_uiState.value.profile.soundEnabled)
    }

    override fun onCleared() {
        super.onCleared()
        audio.release()
    }

    fun dismissLootModal() {
        _uiState.update { it.copy(pendingLootReward = null) }
    }

    fun dismissLevelUpBanner() {
        _uiState.update { it.copy(showLevelUpBanner = false) }
    }

    private fun showToast(msg: String) {
        _uiState.update { it.copy(statusToast = msg) }
    }

    private fun triggerLevelUpFlash() {
        viewModelScope.launch {
            _uiState.update { it.copy(levelUpFlashAlpha = 1f) }
            val steps = 16
            for (i in steps downTo 0) {
                delay(45L)
                _uiState.update { it.copy(levelUpFlashAlpha = i.toFloat() / steps) }
            }
        }
    }

    private suspend fun commitProfileWithProgression(
        base: HunterProfile,
        xpGain: Int = 0,
        goldGain: Int = 0
    ): HunterProfile {
        val multipliedXp = (xpGain * base.streakMultiplier).roundToInt()
        val newXp = base.totalXp + multipliedXp
        val newLevel = calculateLevelForXp(newXp)
        val leveledUp = newLevel > base.level
        val levelDelta = (newLevel - base.level).coerceAtLeast(0)
        val updatedMaxHp = 100 + (newLevel - 1) * 10
        val updatedMaxMp = 80 + (newLevel - 1) * 5

        var next = base.copy(
            totalXp = newXp,
            level = newLevel,
            gold = base.gold + goldGain,
            freeStatPoints = base.freeStatPoints + levelDelta * 5,
            maxHp = updatedMaxHp,
            maxMp = updatedMaxMp,
            hp = if (leveledUp) updatedMaxHp else base.hp.coerceAtMost(updatedMaxHp),
            mp = if (leveledUp) updatedMaxMp else base.mp.coerceAtMost(updatedMaxMp)
        )

        // Check Shadow Milestone unlocks
        val newlyUnlocked = mutableListOf<String>()
        val unlockedSet = next.unlockedShadowIds.toMutableSet()
        fun tryUnlock(id: String, cond: Boolean) {
            if (cond && unlockedSet.add(id)) newlyUnlocked.add(id)
        }
        tryUnlock("s_first_step", next.level >= 2)
        tryUnlock("s_streak_7", next.streakDays >= 7 || next.bestStreak >= 7)
        tryUnlock("s_pushups_1k", next.totalPushups >= 1000)
        tryUnlock("s_runner_10k", next.totalRunKm >= 10f)
        tryUnlock("s_runner_50k", next.totalRunKm >= 50f)
        tryUnlock("s_raids_5", next.raidsCleared >= 5)
        tryUnlock("s_red_gate", next.redGatesCleared >= 1)
        tryUnlock("s_monarch", next.streakDays >= 14 && next.level >= 10)

        if (newlyUnlocked.isNotEmpty()) {
            next = next.copy(unlockedShadowIds = unlockedSet.toList())
            val firstShadowName = SystemCatalog.shadows.firstOrNull { it.id == newlyUnlocked.first() }?.name ?: "Shadow"
            showToast("SHADOW EXTRACTED: $firstShadowName")
        }

        repository.saveProfile(next)

        if (leveledUp) {
            audio.playLevelUp(next.soundEnabled)
            triggerLevelUpFlash()
            _uiState.update { it.copy(showLevelUpBanner = true, lastLevelReached = newLevel) }
        }
        return next
    }

    fun logDailyExercise(kind: String, deltaReps: Int = 0, deltaKm: Float = 0f) {
        viewModelScope.launch {
            val p = _uiState.value.profile
            audio.playClick(p.soundEnabled)
            val d = p.daily
            val nextDaily = when (kind) {
                "pushups" -> d.copy(pushups = (d.pushups + deltaReps).coerceAtLeast(0))
                "situps" -> d.copy(situps = (d.situps + deltaReps).coerceAtLeast(0))
                "squats" -> d.copy(squats = (d.squats + deltaReps).coerceAtLeast(0))
                "run" -> d.copy(runKm = ((d.runKm + deltaKm) * 10f).roundToInt() / 10f)
                else -> d
            }
            val addPush = if (kind == "pushups" && deltaReps > 0) deltaReps else 0
            val addSit = if (kind == "situps" && deltaReps > 0) deltaReps else 0
            val addSq = if (kind == "squats" && deltaReps > 0) deltaReps else 0
            val addRun = if (kind == "run" && deltaKm > 0f) deltaKm else 0f

            val xpGain = when (kind) {
                "pushups", "situps", "squats" -> if (deltaReps > 0) deltaReps * 2 else 0
                "run" -> if (deltaKm > 0f) (deltaKm * 35).roundToInt() else 0
                else -> 0
            }
            val fatigueAdd = when {
                addRun >= 2f -> 5
                addPush + addSit + addSq >= 20 -> 3
                else -> 1
            }.takeIf { xpGain > 0 } ?: 0

            val updated = p.copy(
                daily = nextDaily,
                totalPushups = p.totalPushups + addPush,
                totalSitups = p.totalSitups + addSit,
                totalSquats = p.totalSquats + addSq,
                totalRunKm = ((p.totalRunKm + addRun) * 10f).roundToInt() / 10f,
                prPushupsSession = maxOf(p.prPushupsSession, nextDaily.pushups),
                prSquatsSession = maxOf(p.prSquatsSession, nextDaily.squats),
                prRunKmSession = maxOf(p.prRunKmSession, nextDaily.runKm),
                fatigue = (p.fatigue + fatigueAdd).coerceIn(0, 100),
                hp = (p.hp - if (fatigueAdd > 0) 1 else 0).coerceAtLeast(15)
            )
            commitProfileWithProgression(updated, xpGain = xpGain, goldGain = if (xpGain >= 20) 5 else 0)
            if (xpGain > 0) {
                repository.addLog(
                    ActivityLogEntry(
                        dateKey = todayDateKey(),
                        label = when (kind) {
                            "pushups" -> "+$deltaReps Push-Ups"
                            "situps" -> "+$deltaReps Sit-Ups"
                            "squats" -> "+$deltaReps Squats"
                            else -> "+${"%.1f".format(deltaKm)} km Run"
                        },
                        category = "Daily",
                        xpEarned = xpGain,
                        goldEarned = if (xpGain >= 20) 5 else 0,
                        intensity = 2,
                        distanceKm = addRun,
                        volumeReps = addPush + addSit + addSq
                    )
                )
            }
            val nowComplete = nextDaily.isComplete(p.targetPushups, p.targetSitups, p.targetSquats, p.targetRunKm)
            if (nowComplete && !d.claimed) {
                audio.playQuestComplete(p.soundEnabled)
                showToast("DAILY QUEST COMPLETE — Claim your rewards!")
            }
        }
    }

    fun claimDailyRewards() {
        viewModelScope.launch {
            val p = _uiState.value.profile
            if (p.daily.claimed) return@launch
            if (!p.daily.isComplete(p.targetPushups, p.targetSitups, p.targetSquats, p.targetRunKm)) return@launch

            val xpReward = 360
            val goldReward = 135
            val newStreak = p.streakDays + 1
            val loot = generateRandomLootBox(p)

            var next = p.copy(
                streakDays = newStreak,
                bestStreak = maxOf(p.bestStreak, newStreak),
                freeStatPoints = p.freeStatPoints + 3,
                gold = p.gold + loot.goldBonus,
                restDayTokens = p.restDayTokens + if (loot.addedToken) 1 else 0,
                unlockedTitles = if (loot.unlockedTitle != null && loot.unlockedTitle !in p.unlockedTitles) {
                    p.unlockedTitles + loot.unlockedTitle
                } else p.unlockedTitles,
                unlockedAccents = if (loot.unlockedAccent != null && loot.unlockedAccent.id !in p.unlockedAccents) {
                    p.unlockedAccents + loot.unlockedAccent.id
                } else p.unlockedAccents,
                daily = p.daily.copy(claimed = true, penaltyActive = false)
            )
            commitProfileWithProgression(next, xpGain = xpReward, goldGain = goldReward)
            repository.addLog(
                ActivityLogEntry(
                    dateKey = todayDateKey(),
                    label = "Daily Quest Reward Claimed",
                    category = "Daily",
                    xpEarned = xpReward,
                    goldEarned = goldReward + loot.goldBonus,
                    intensity = 4,
                    volumeReps = p.targetPushups + p.targetSitups + p.targetSquats,
                    distanceKm = p.targetRunKm
                )
            )
            audio.playQuestComplete(p.soundEnabled)
            _uiState.update { it.copy(pendingLootReward = loot) }
        }
    }

    private fun generateRandomLootBox(p: HunterProfile): LootReward {
        val roll = Random.nextInt(100)
        return when {
            roll < 35 -> LootReward(
                title = "BLESSED REST-DAY TOKEN",
                detail = "A glowing crystal that protects your streak on recovery days.",
                rarity = "RARE",
                addedToken = true
            )
            roll < 65 -> {
                val locked = SystemCatalog.lootTitles.firstOrNull { it !in p.unlockedTitles }
                if (locked != null) {
                    LootReward(
                        title = "TITLE: $locked",
                        detail = "New cosmetic Hunter Title added to your Status profile.",
                        rarity = "EPIC",
                        unlockedTitle = locked
                    )
                } else {
                    LootReward(
                        title = "GOLD CACHE",
                        detail = "Mana crystal satchel converted to bonus Hunter Gold.",
                        rarity = "RARE",
                        goldBonus = 110
                    )
                }
            }
            roll < 85 -> {
                val lockedAccent = AccentTheme.entries.firstOrNull { it.id !in p.unlockedAccents }
                if (lockedAccent != null) {
                    LootReward(
                        title = "HUD: ${lockedAccent.label}",
                        detail = "Rare cosmetic System accent unlocked for free!",
                        rarity = "LEGENDARY",
                        unlockedAccent = lockedAccent
                    )
                } else {
                    LootReward(
                        title = "SOVEREIGN TREASURY",
                        detail = "Massive bonus Gold drop from a hidden System chest.",
                        rarity = "EPIC",
                        goldBonus = 180
                    )
                }
            }
            else -> LootReward(
                title = "MANA GOLD CHEST",
                detail = "Recovered bonus Gold from clearing today's protocol.",
                rarity = "RARE",
                goldBonus = 95
            )
        }
    }

    fun allocateStat(stat: StatType) {
        viewModelScope.launch {
            val p = _uiState.value.profile
            if (p.freeStatPoints <= 0) return@launch
            audio.playClick(p.soundEnabled)
            val next = p.withStatIncremented(stat, 1).copy(freeStatPoints = p.freeStatPoints - 1)
            repository.saveProfile(next)
        }
    }

    fun logRecoveryRest(useToken: Boolean) {
        viewModelScope.launch {
            val p = _uiState.value.profile
            if (useToken && p.restDayTokens <= 0) return@launch
            val next = p.copy(
                hp = (p.hp + if (useToken) 35 else 20).coerceAtMost(p.maxHp),
                mp = (p.mp + 25).coerceAtMost(p.maxMp),
                fatigue = (p.fatigue - if (useToken) 45 else 25).coerceAtLeast(0),
                restDayTokens = if (useToken) p.restDayTokens - 1 else p.restDayTokens,
                intl = p.intl + 1
            )
            commitProfileWithProgression(next, xpGain = 85, goldGain = 20)
            repository.addLog(
                ActivityLogEntry(
                    dateKey = todayDateKey(),
                    label = if (useToken) "Rest-Day Token Recovery" else "Recovery & Mobility",
                    category = "Recovery",
                    xpEarned = 85,
                    goldEarned = 20,
                    intensity = 1
                )
            )
            audio.playQuestComplete(p.soundEnabled)
            showToast(if (useToken) "Token used! Streak shielded & +35 HP restored." else "Recovery logged! +20 HP & Fatigue reduced.")
        }
    }

    fun triggerPenaltyPreview() {
        viewModelScope.launch {
            val p = _uiState.value.profile
            audio.playPenalty(p.soundEnabled)
            repository.saveProfile(p.copy(daily = p.daily.copy(penaltyActive = true)))
        }
    }

    fun clearPenaltyQuest() {
        viewModelScope.launch {
            val p = _uiState.value.profile
            audio.playQuestComplete(p.soundEnabled)
            val next = p.copy(
                hp = (p.hp + 15).coerceAtMost(p.maxHp),
                per = p.per + 1,
                daily = p.daily.copy(penaltyActive = false, penaltyClearedToday = true)
            )
            commitProfileWithProgression(next, xpGain = 140, goldGain = 40)
            repository.addLog(
                ActivityLogEntry(
                    dateKey = todayDateKey(),
                    label = "Penalty Zone Cleared",
                    category = "Penalty",
                    xpEarned = 140,
                    goldEarned = 40,
                    intensity = 3
                )
            )
            showToast("PENALTY CLEARED! Debuff removed.")
        }
    }

    fun updateDifficultyTargets(tier: DifficultyTier, pushups: Int, situps: Int, squats: Int, runKm: Float) {
        viewModelScope.launch {
            val p = _uiState.value.profile
            val next = p.copy(
                difficultyId = tier.id,
                targetPushups = pushups.coerceIn(10, 500),
                targetSitups = situps.coerceIn(10, 500),
                targetSquats = squats.coerceIn(10, 500),
                targetRunKm = runKm.coerceIn(0.5f, 42.2f)
            )
            repository.saveProfile(next)
            audio.playClick(p.soundEnabled)
            showToast("Daily targets recalibrated to ${tier.label}.")
        }
    }

    fun completeOnboarding(name: String, tier: DifficultyTier, startDemo: Boolean) {
        viewModelScope.launch {
            if (startDemo) {
                repository.resetWithProfile(SystemCatalog.createPreSeededProfile(), SystemCatalog.createPreSeededLogs())
            } else {
                val fresh = SystemCatalog.createFreshProfile(tier, name)
                repository.resetWithProfile(fresh, emptyList())
            }
            _uiState.update { it.copy(overlayRoute = OverlayRoute.NONE, activeTab = AppTab.STATUS) }
            audio.playLevelUp(true)
        }
    }

    // Active Dungeon Raid Controls
    fun startRaid(dungeon: DungeonRaid) {
        audio.playClick(_uiState.value.profile.soundEnabled)
        _uiState.update {
            it.copy(
                activeRaid = ActiveRaidSession(
                    dungeon = dungeon,
                    exerciseIndex = 0,
                    currentSet = 1,
                    isResting = false,
                    restSecondsLeft = 0,
                    restSecondsTotal = dungeon.exercises.firstOrNull()?.restSeconds ?: 45
                )
            )
        }
    }

    private fun tickActiveRaidTimer() {
        val session = _uiState.value.activeRaid ?: return
        if (session.timerPaused) return
        val nextRest = if (session.isResting) (session.restSecondsLeft - 1).coerceAtLeast(0) else 0
        val finishedRest = session.isResting && session.restSecondsLeft == 1
        if (session.isResting && nextRest in 1..3) {
            audio.playTimerBeep(_uiState.value.profile.soundEnabled)
        } else if (finishedRest) {
            audio.playQuestComplete(_uiState.value.profile.soundEnabled)
        }
        _uiState.update {
            it.copy(
                activeRaid = session.copy(
                    elapsedSeconds = session.elapsedSeconds + 1,
                    restSecondsLeft = nextRest,
                    isResting = if (finishedRest) false else session.isResting
                )
            )
        }
    }

    fun toggleRaidPause() {
        audio.playClick(_uiState.value.profile.soundEnabled)
        _uiState.update { s ->
            s.copy(activeRaid = s.activeRaid?.copy(timerPaused = !s.activeRaid.timerPaused))
        }
    }

    fun skipRaidRest() {
        audio.playClick(_uiState.value.profile.soundEnabled)
        _uiState.update { s ->
            s.copy(activeRaid = s.activeRaid?.copy(isResting = false, restSecondsLeft = 0))
        }
    }

    fun swapCurrentExercise() {
        audio.playClick(_uiState.value.profile.soundEnabled)
        _uiState.update { s ->
            val r = s.activeRaid ?: return@update s
            val id = r.currentExercise.id
            val nextSet = if (id in r.swappedExercises) r.swappedExercises - id else r.swappedExercises + id
            s.copy(activeRaid = r.copy(swappedExercises = nextSet))
        }
    }

    fun completeRaidSet() {
        val r = _uiState.value.activeRaid ?: return
        audio.playClick(_uiState.value.profile.soundEnabled)
        val ex = r.currentExercise
        if (r.currentSet < ex.sets) {
            _uiState.update {
                it.copy(
                    activeRaid = r.copy(
                        currentSet = r.currentSet + 1,
                        completedSetsCount = r.completedSetsCount + 1,
                        isResting = true,
                        restSecondsLeft = ex.restSeconds,
                        restSecondsTotal = ex.restSeconds
                    )
                )
            }
        } else if (r.exerciseIndex < r.dungeon.exercises.lastIndex) {
            val nextIdx = r.exerciseIndex + 1
            val nextEx = r.dungeon.exercises[nextIdx]
            _uiState.update {
                it.copy(
                    activeRaid = r.copy(
                        exerciseIndex = nextIdx,
                        currentSet = 1,
                        completedSetsCount = r.completedSetsCount + 1,
                        isResting = true,
                        restSecondsLeft = nextEx.restSeconds,
                        restSecondsTotal = nextEx.restSeconds
                    )
                )
            }
        } else {
            finishRaid()
        }
    }

    fun skipRaidExercise() {
        val r = _uiState.value.activeRaid ?: return
        audio.playClick(_uiState.value.profile.soundEnabled)
        if (r.exerciseIndex < r.dungeon.exercises.lastIndex) {
            val remainingSetsInEx = (r.currentExercise.sets - r.currentSet + 1).coerceAtLeast(1)
            _uiState.update {
                it.copy(
                    activeRaid = r.copy(
                        exerciseIndex = r.exerciseIndex + 1,
                        currentSet = 1,
                        completedSetsCount = r.completedSetsCount + remainingSetsInEx,
                        isResting = false,
                        restSecondsLeft = 0
                    )
                )
            }
        } else {
            finishRaid()
        }
    }

    fun abandonRaid() {
        _uiState.update { it.copy(activeRaid = null) }
    }

    fun finishRaid() {
        val session = _uiState.value.activeRaid ?: return
        viewModelScope.launch {
            val d = session.dungeon
            val p = _uiState.value.profile
            val updated = p.copy(
                raidsCleared = p.raidsCleared + 1,
                redGatesCleared = p.redGatesCleared + if (d.isRedGate) 1 else 0,
                fatigue = (p.fatigue + if (d.isRedGate) 18 else 12).coerceIn(0, 100),
                hp = (p.hp - if (d.isRedGate) 8 else 4).coerceAtLeast(15),
                str = p.str + if (d.rank.ordinal >= HunterRank.C.ordinal) 1 else 0,
                vit = p.vit + 1
            )
            commitProfileWithProgression(updated, xpGain = d.xpReward, goldGain = d.goldReward)
            repository.addLog(
                ActivityLogEntry(
                    dateKey = todayDateKey(),
                    label = "Cleared: ${d.title}",
                    category = "Raid",
                    xpEarned = d.xpReward,
                    goldEarned = d.goldReward,
                    intensity = if (d.isRedGate) 4 else 3,
                    volumeReps = d.exercises.sumOf { it.sets * 10 }
                )
            )
            audio.playQuestComplete(p.soundEnabled)
            _uiState.update {
                it.copy(
                    activeRaid = null,
                    statusToast = "DUNGEON CLEARED! +${d.xpReward} XP · +${d.goldReward}G"
                )
            }
        }
    }

    // Custom Workout Builder
    fun saveCustomWorkout(workout: DungeonRaid) {
        viewModelScope.launch {
            repository.saveCustomWorkout(workout)
            audio.playQuestComplete(_uiState.value.profile.soundEnabled)
            _uiState.update { it.copy(overlayRoute = OverlayRoute.NONE, editingWorkout = null) }
            showToast("Saved split: ${workout.title}")
        }
    }

    fun deleteCustomWorkout(id: String) {
        viewModelScope.launch {
            repository.deleteCustomWorkout(id)
            audio.playClick(_uiState.value.profile.soundEnabled)
            showToast("Custom split deleted.")
        }
    }

    // Shop & Cosmetics
    fun buyOrEquipShopItem(item: ShopItem) {
        viewModelScope.launch {
            val p = _uiState.value.profile
            when (item.type) {
                ShopItemType.TOKEN -> {
                    if (p.gold < item.priceGold) {
                        showToast("Not enough Gold.")
                        return@launch
                    }
                    repository.saveProfile(p.copy(gold = p.gold - item.priceGold, restDayTokens = p.restDayTokens + 1))
                    audio.playPurchase(p.soundEnabled)
                    showToast("Purchased Rest-Day Token!")
                }
                ShopItemType.ACCENT -> {
                    if (item.payloadId in p.unlockedAccents) {
                        repository.saveProfile(p.copy(activeAccentId = item.payloadId))
                        audio.playClick(p.soundEnabled)
                        showToast("HUD switched to ${item.title}.")
                    } else if (p.gold >= item.priceGold) {
                        repository.saveProfile(
                            p.copy(
                                gold = p.gold - item.priceGold,
                                unlockedAccents = p.unlockedAccents + item.payloadId,
                                activeAccentId = item.payloadId
                            )
                        )
                        audio.playPurchase(p.soundEnabled)
                        showToast("Unlocked & equipped ${item.title}!")
                    } else {
                        showToast("Need ${item.priceGold - p.gold} more Gold.")
                    }
                }
                ShopItemType.TITLE -> {
                    if (item.payloadId in p.unlockedTitles) {
                        repository.saveProfile(p.copy(equippedTitle = item.payloadId))
                        audio.playClick(p.soundEnabled)
                        showToast("Title equipped: ${item.payloadId}")
                    } else if (p.gold >= item.priceGold) {
                        repository.saveProfile(
                            p.copy(
                                gold = p.gold - item.priceGold,
                                unlockedTitles = p.unlockedTitles + item.payloadId,
                                equippedTitle = item.payloadId
                            )
                        )
                        audio.playPurchase(p.soundEnabled)
                        showToast("Unlocked title: ${item.payloadId}")
                    } else {
                        showToast("Need ${item.priceGold - p.gold} more Gold.")
                    }
                }
            }
        }
    }

    fun equipTitle(title: String) {
        viewModelScope.launch {
            val p = _uiState.value.profile
            if (title in p.unlockedTitles) {
                repository.saveProfile(p.copy(equippedTitle = title))
                audio.playClick(p.soundEnabled)
            }
        }
    }

    fun equipAccent(accentId: String) {
        viewModelScope.launch {
            val p = _uiState.value.profile
            if (accentId in p.unlockedAccents) {
                repository.saveProfile(p.copy(activeAccentId = accentId))
                audio.playClick(p.soundEnabled)
            }
        }
    }

    // Settings
    fun toggleHardcoreMode(enabled: Boolean) = updateSettings { it.copy(hardcoreMode = enabled) }
    fun toggleSound(enabled: Boolean) = updateSettings { it.copy(soundEnabled = enabled) }
    fun toggleReducedMotion(enabled: Boolean) = updateSettings { it.copy(reducedMotion = enabled) }
    fun toggleHighContrastDim(enabled: Boolean) = updateSettings { it.copy(highContrastDim = enabled) }

    private fun updateSettings(transform: (HunterProfile) -> HunterProfile) {
        viewModelScope.launch {
            val next = transform(_uiState.value.profile)
            repository.saveProfile(next)
            audio.playClick(next.soundEnabled)
        }
    }

    fun resetProgressFresh() {
        viewModelScope.launch {
            val fresh = SystemCatalog.createFreshProfile(DifficultyTier.BEGINNER, "Hunter")
            repository.resetWithProfile(fresh, emptyList())
            showToast("Progress reset. Starting fresh at Level 1 (E-Rank).")
        }
    }

    fun loadDemoProfile() {
        viewModelScope.launch {
            repository.resetWithProfile(SystemCatalog.createPreSeededProfile(), SystemCatalog.createPreSeededLogs())
            showToast("Loaded demo C-Rank Hunter profile.")
        }
    }

    suspend fun exportBackupJson(): String = repository.exportBackupJson()

    fun importBackupJson(raw: String) {
        viewModelScope.launch {
            repository.importBackupJson(raw)
                .onSuccess {
                    audio.playQuestComplete(it.soundEnabled)
                    showToast("Backup restored successfully!")
                }
                .onFailure {
                    audio.playPenalty(_uiState.value.profile.soundEnabled)
                    showToast("Invalid backup JSON file.")
                }
        }
    }
}

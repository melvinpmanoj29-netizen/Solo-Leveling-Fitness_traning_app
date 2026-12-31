package com.example.data

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.AccentTheme
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.GlacialSlateBlue
import com.example.ui.theme.MutedCrimson
import com.example.ui.theme.MutedLavender
import com.example.ui.theme.MutedSage
import com.example.ui.theme.TitaniumSilver
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.floor
import kotlin.math.sqrt

enum class HunterRank(
    val code: String,
    val title: String,
    val defaultHunterTitle: String,
    val minXp: Int,
    val color: Color
) {
    E("E", "E-Rank", "The Weakest Hunter", 0, TitaniumSilver),
    D("D", "D-Rank", "Awakened Striker", 800, MutedSage),
    C("C", "C-Rank", "Wolf Slayer", 2200, ChampagneGold),
    B("B", "B-Rank", "Icefang Vanguard", 4500, GlacialSlateBlue),
    A("A", "A-Rank", "Red Gate Survivor", 8200, MutedLavender),
    S("S", "S-Rank", "Raid Sovereign", 13500, ChampagneGold),
    NATIONAL("NAT", "National", "Monarch's Disciple", 22000, ChampagneGold),
    MONARCH("MON", "Shadow Monarch", "Shadow Monarch", 36000, MutedCrimson);

    companion object {
        fun forXp(totalXp: Int): HunterRank {
            var current = E
            for (r in entries) {
                if (totalXp >= r.minXp) current = r
            }
            return current
        }

        fun nextRank(rank: HunterRank): HunterRank? {
            val idx = entries.indexOf(rank)
            return entries.getOrNull(idx + 1)
        }
    }
}

enum class DifficultyTier(
    val id: String,
    val label: String,
    val subtitle: String,
    val pushups: Int,
    val situps: Int,
    val squats: Int,
    val runKm: Float
) {
    BEGINNER("beginner", "Beginner", "Safe foundation protocol", 25, 25, 30, 2f),
    INTERMEDIATE("intermediate", "Intermediate", "Steady Hunter conditioning", 50, 50, 60, 5f),
    AWAKENED("awakened", "Awakened", "Classic Player Daily Training", 100, 100, 100, 10f),
    MONARCH("monarch", "Monarch", "Elite overload regimen", 150, 150, 200, 12f);

    companion object {
        fun fromId(id: String): DifficultyTier = entries.firstOrNull { it.id == id } ?: AWAKENED
    }
}

enum class StatType(val code: String, val label: String, val description: String) {
    STR("STR", "Strength", "Push-ups, pull-ups, weights & heavy compound lifts"),
    AGI("AGI", "Agility", "Running, sprinting, HIIT, jump rope & footwork"),
    VIT("VIT", "Vitality", "Endurance cardio, planks, holds & recovery"),
    INT("INT", "Intelligence", "Mobility flow, yoga, meditation & focus streaks"),
    PER("PER", "Perception", "Reflex drills, balance work, form & streak discipline")
}

data class DailyQuestProgress(
    val dateKey: String = todayDateKey(),
    val pushups: Int = 0,
    val situps: Int = 0,
    val squats: Int = 0,
    val runKm: Float = 0f,
    val claimed: Boolean = false,
    val penaltyActive: Boolean = false,
    val penaltyClearedToday: Boolean = false
) {
    fun isComplete(targetPushups: Int, targetSitups: Int, targetSquats: Int, targetRunKm: Float): Boolean {
        return pushups >= targetPushups &&
            situps >= targetSitups &&
            squats >= targetSquats &&
            runKm >= targetRunKm - 0.01f
    }
}

data class HunterProfile(
    val name: String = "Jin-Woo",
    val level: Int = 1,
    val totalXp: Int = 0,
    val gold: Int = 120,
    val hp: Int = 100,
    val maxHp: Int = 100,
    val mp: Int = 80,
    val maxMp: Int = 80,
    val fatigue: Int = 0,
    val streakDays: Int = 0,
    val bestStreak: Int = 0,
    val freeStatPoints: Int = 0,
    val str: Int = 10,
    val agi: Int = 10,
    val vit: Int = 10,
    val intl: Int = 10,
    val per: Int = 10,
    val equippedTitle: String = "The Weakest Hunter",
    val unlockedTitles: List<String> = listOf("The Weakest Hunter"),
    val activeAccentId: String = AccentTheme.CYAN.id,
    val unlockedAccents: List<String> = listOf(AccentTheme.CYAN.id),
    val restDayTokens: Int = 1,
    val difficultyId: String = DifficultyTier.AWAKENED.id,
    val targetPushups: Int = 100,
    val targetSitups: Int = 100,
    val targetSquats: Int = 100,
    val targetRunKm: Float = 10f,
    val hardcoreMode: Boolean = true,
    val soundEnabled: Boolean = true,
    val reducedMotion: Boolean = false,
    val highContrastDim: Boolean = false,
    val onboarded: Boolean = true,
    val isDemoData: Boolean = true,
    val totalPushups: Int = 0,
    val totalSitups: Int = 0,
    val totalSquats: Int = 0,
    val totalRunKm: Float = 0f,
    val raidsCleared: Int = 0,
    val redGatesCleared: Int = 0,
    val prPushupsSession: Int = 0,
    val prSquatsSession: Int = 0,
    val prRunKmSession: Float = 0f,
    val unlockedShadowIds: List<String> = emptyList(),
    val daily: DailyQuestProgress = DailyQuestProgress()
) {
    val rank: HunterRank get() = HunterRank.forXp(totalXp)
    val streakMultiplier: Float
        get() = when {
            streakDays >= 30 -> 1.5f
            streakDays >= 14 -> 1.35f
            streakDays >= 7 -> 1.2f
            streakDays >= 3 -> 1.1f
            else -> 1.0f
        }

    fun levelProgress(): Float {
        val currentBase = xpForLevel(level)
        val nextBase = xpForLevel(level + 1)
        val span = (nextBase - currentBase).coerceAtLeast(1)
        return ((totalXp - currentBase).toFloat() / span).coerceIn(0f, 1f)
    }

    fun xpIntoLevel(): Int = (totalXp - xpForLevel(level)).coerceAtLeast(0)
    fun xpNeededForNext(): Int = (xpForLevel(level + 1) - xpForLevel(level)).coerceAtLeast(1)

    fun statValue(type: StatType): Int = when (type) {
        StatType.STR -> str
        StatType.AGI -> agi
        StatType.VIT -> vit
        StatType.INT -> intl
        StatType.PER -> per
    }

    fun withStatIncremented(type: StatType, amount: Int = 1): HunterProfile = when (type) {
        StatType.STR -> copy(str = str + amount)
        StatType.AGI -> copy(agi = agi + amount)
        StatType.VIT -> copy(vit = vit + amount)
        StatType.INT -> copy(intl = intl + amount)
        StatType.PER -> copy(per = per + amount)
    }
}

fun calculateLevelForXp(totalXp: Int): Int {
    // Smooth quadratic RPG curve: lvl = floor(sqrt(xp / 110)) + 1
    return (floor(sqrt((totalXp.coerceAtLeast(0)) / 110.0)).toInt() + 1).coerceAtLeast(1)
}

fun xpForLevel(level: Int): Int {
    val lv = (level - 1).coerceAtLeast(0)
    return lv * lv * 110
}

fun todayDateKey(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

data class RaidExercise(
    val id: String,
    val name: String,
    val targetReps: String,
    val sets: Int,
    val restSeconds: Int,
    val weightKg: String = "",
    val statTag: StatType = StatType.STR,
    val alternativeName: String = ""
)

data class DungeonRaid(
    val id: String,
    val title: String,
    val rank: HunterRank,
    val durationMinutes: Int,
    val muscles: String,
    val xpReward: Int,
    val goldReward: Int,
    val bossFinisher: String,
    val isRedGate: Boolean = false,
    val isCustom: Boolean = false,
    val exercises: List<RaidExercise>
)

data class ShadowMilestone(
    val id: String,
    val name: String,
    val rank: HunterRank,
    val requirementLabel: String,
    val perkLabel: String,
    val xpBonusPercent: Int
)

enum class ShopItemType { ACCENT, TITLE, TOKEN }

data class ShopItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val priceGold: Int,
    val type: ShopItemType,
    val payloadId: String
)

data class ActivityLogEntry(
    val id: Long = 0,
    val dateKey: String,
    val label: String,
    val category: String,
    val xpEarned: Int,
    val goldEarned: Int,
    val intensity: Int, // 1..4 for heatmap
    val distanceKm: Float = 0f,
    val volumeReps: Int = 0,
    val timestamp: Long = System.currentTimeMillis()
)

data class LootReward(
    val title: String,
    val detail: String,
    val rarity: String,
    val goldBonus: Int = 0,
    val unlockedTitle: String? = null,
    val unlockedAccent: AccentTheme? = null,
    val addedToken: Boolean = false
)

object SystemCatalog {
    val dungeons: List<DungeonRaid> = listOf(
        DungeonRaid(
            id = "goblin_cavern",
            title = "Goblin Cavern",
            rank = HunterRank.E,
            durationMinutes = 20,
            muscles = "Full Body · Bodyweight",
            xpReward = 220,
            goldReward = 65,
            bossFinisher = "60s Max Tempo Mountain Climbers",
            exercises = listOf(
                RaidExercise("gc1", "Incline / Standard Push-Ups", "12 reps", 3, 45, "", StatType.STR, "Knee Push-Ups"),
                RaidExercise("gc2", "Air Squats", "15 reps", 3, 45, "", StatType.VIT, "Box Squats"),
                RaidExercise("gc3", "Hollow Body Hold", "30 sec", 3, 40, "", StatType.VIT, "Dead Bug Hold"),
                RaidExercise("gc4", "Shadow High Knees", "45 sec", 2, 30, "", StatType.AGI, "Fast March"),
                RaidExercise("gc5", "Boss: Mountain Climbers", "60 sec", 1, 30, "", StatType.AGI, "Plank Taps")
            )
        ),
        DungeonRaid(
            id = "lycan_crypt",
            title = "Lycan Fang Crypt",
            rank = HunterRank.D,
            durationMinutes = 28,
            muscles = "Lower Body · Core · Cardio",
            xpReward = 340,
            goldReward = 95,
            bossFinisher = "20 Alternating Jump Lunges",
            exercises = listOf(
                RaidExercise("lc1", "Walking Lunges", "16 reps", 3, 50, "", StatType.AGI, "Reverse Lunges"),
                RaidExercise("lc2", "Tempo Squats", "15 reps", 4, 60, "", StatType.STR, "Split Squats"),
                RaidExercise("lc3", "Glute Bridge March", "20 reps", 3, 40, "", StatType.VIT, "Single-Leg Bridge"),
                RaidExercise("lc4", "Bicycle Crunches", "24 reps", 3, 40, "", StatType.PER, "Russian Twists"),
                RaidExercise("lc5", "Boss: Jump Lunges", "20 reps", 2, 45, "", StatType.AGI, "Speed Squats")
            )
        ),
        DungeonRaid(
            id = "ice_elf_lair",
            title = "Ice Elf Lair",
            rank = HunterRank.C,
            durationMinutes = 35,
            muscles = "Upper Body · Mobility · Agility",
            xpReward = 480,
            goldReward = 140,
            bossFinisher = "100m Sprint / 45s Burpee Surge",
            exercises = listOf(
                RaidExercise("ie1", "Diamond Push-Ups", "12 reps", 4, 60, "", StatType.STR, "Wide Push-Ups"),
                RaidExercise("ie2", "Inverted Rows / Pull-Ups", "8-12 reps", 4, 75, "", StatType.STR, "Band Pull-Aparts"),
                RaidExercise("ie3", "Pike Shoulder Push-Ups", "10 reps", 3, 60, "", StatType.PER, "Wall Handstand Hold"),
                RaidExercise("ie4", "Thoracic Mobility Flow", "90 sec", 2, 30, "", StatType.INT, "Cat-Cow Stretch"),
                RaidExercise("ie5", "Boss: Burpee Surge", "45 sec", 2, 45, "", StatType.AGI, "Step-Back Burpees")
            )
        ),
        DungeonRaid(
            id = "red_gate_a",
            title = "Red Gate: Frost Wastes",
            rank = HunterRank.A,
            durationMinutes = 42,
            muscles = "HIIT · Compound Power · Endurance",
            xpReward = 760,
            goldReward = 220,
            bossFinisher = "3-Min EMOM Burpees & Plank",
            isRedGate = true,
            exercises = listOf(
                RaidExercise("rg1", "Explosive Clap Push-Ups", "10 reps", 4, 60, "", StatType.STR, "Power Push-Ups"),
                RaidExercise("rg2", "Bulgarian Split Squats", "12 / leg", 4, 75, "", StatType.VIT, "Goblet Squats"),
                RaidExercise("rg3", "Pull-Up Ladder", "6-10 reps", 4, 75, "", StatType.STR, "Negative Pull-Ups"),
                RaidExercise("rg4", "Side Plank Rotations", "12 / side", 3, 45, "", StatType.PER, "Weighted Plank"),
                RaidExercise("rg5", "Boss: 3-Min EMOM Burpee/Plank", "3 rounds", 1, 60, "", StatType.VIT, "High-Pace Climbers")
            )
        ),
        DungeonRaid(
            id = "jeju_island_s",
            title = "Jeju Island Raid",
            rank = HunterRank.S,
            durationMinutes = 52,
            muscles = "Peak Conditioning · Total Body",
            xpReward = 1150,
            goldReward = 350,
            bossFinisher = "Ant King Gauntlet: 50 Burpees",
            isRedGate = true,
            exercises = listOf(
                RaidExercise("ji1", "Weighted Pull-Ups / Chin-Ups", "8-10 reps", 4, 90, "+10kg", StatType.STR, "Max Bodyweight Pull-Ups"),
                RaidExercise("ji2", "Archer Push-Ups", "12 total", 4, 75, "", StatType.STR, "Decline Push-Ups"),
                RaidExercise("ji3", "Pistol Squat Progression", "8 / leg", 4, 75, "", StatType.PER, "Tempo Lunges"),
                RaidExercise("ji4", "Sprint Intervals", "4 × 30 sec", 4, 45, "", StatType.AGI, "Jump Rope Double-Unders"),
                RaidExercise("ji5", "Mobility & Breath Reset", "3 min", 1, 30, "", StatType.INT, "Box Breathing"),
                RaidExercise("ji6", "Boss: Ant King 50 Burpees", "50 reps", 1, 60, "", StatType.VIT, "50 Fast Squats + Climbers")
            )
        )
    )

    val shadows: List<ShadowMilestone> = listOf(
        ShadowMilestone("s_first_step", "Awakened Echo", HunterRank.E, "Reach Level 2", "+2% XP Resonance", 2),
        ShadowMilestone("s_streak_7", "Igris's Resolve", HunterRank.C, "7-Day Training Streak", "+5% XP Resonance", 5),
        ShadowMilestone("s_pushups_1k", "Iron Vanguard", HunterRank.B, "Log 1,000 Total Push-Ups", "+5% STR Training XP", 5),
        ShadowMilestone("s_runner_10k", "Phantom Strider", HunterRank.C, "Run 10 km Cumulative", "+4% AGI Training XP", 4),
        ShadowMilestone("s_runner_50k", "Kaisel's Wings", HunterRank.A, "Run 50 km Cumulative", "+6% Distance XP", 6),
        ShadowMilestone("s_raids_5", "Gate Breaker", HunterRank.B, "Clear 5 Dungeon Raids", "+5% Raid Rewards", 5),
        ShadowMilestone("s_red_gate", "Beru's Ember", HunterRank.S, "Survive a Red Gate Raid", "+8% Boss Finisher XP", 8),
        ShadowMilestone("s_monarch", "Shadow Sovereign", HunterRank.MONARCH, "Reach 14-Day Streak & Lv 10", "+12% Monarch Aura", 12)
    )

    val shopItems: List<ShopItem> = listOf(
        ShopItem("item_token", "Rest-Day Token", "Protects your streak and restores +35 HP on recovery days.", 120, ShopItemType.TOKEN, "token"),
        ShopItem("accent_violet", "Royal Amethyst Theme", "Muted lavender-indigo evening accent finish.", AccentTheme.SHADOW_VIOLET.priceGold, ShopItemType.ACCENT, AccentTheme.SHADOW_VIOLET.id),
        ShopItem("accent_frost", "Champagne Mist Theme", "Brushed watchmaker gold accent for dark surfaces.", AccentTheme.FROST_BLUE.priceGold, ShopItemType.ACCENT, AccentTheme.FROST_BLUE.id),
        ShopItem("accent_crimson", "Reserve Crimson Theme", "Refined deep burgundy highlight palette.", AccentTheme.CRIMSON_MONARCH.priceGold, ShopItemType.ACCENT, AccentTheme.CRIMSON_MONARCH.id),
        ShopItem("title_wolf", "Title: Wolf Slayer", "Display Hunter title earned by relentless volume.", 180, ShopItemType.TITLE, "Wolf Slayer"),
        ShopItem("title_monarch", "Title: Monarch's Disciple", "Prestigious title radiating shadow authority.", 320, ShopItemType.TITLE, "Monarch's Disciple"),
        ShopItem("title_arise", "Title: Commander of Shadows", "Reserve title for disciplined raid veterans.", 500, ShopItemType.TITLE, "Commander of Shadows")
    )

    val lootTitles = listOf("Silent Sprinter", "Steel Will", "Dungeon Diver", "Night Watch", "Dawn Breaker")

    fun createPreSeededProfile(): HunterProfile {
        val totalXp = 2940 // C-Rank Level 6!
        return HunterProfile(
            name = "Sung Jin-Woo",
            level = calculateLevelForXp(totalXp),
            totalXp = totalXp,
            gold = 420,
            hp = 88,
            maxHp = 100,
            mp = 76,
            maxMp = 95,
            fatigue = 22,
            streakDays = 8,
            bestStreak = 11,
            freeStatPoints = 5,
            str = 24,
            agi = 21,
            vit = 19,
            intl = 15,
            per = 18,
            equippedTitle = "Wolf Slayer",
            unlockedTitles = listOf("The Weakest Hunter", "Wolf Slayer"),
            activeAccentId = AccentTheme.CYAN.id,
            unlockedAccents = listOf(AccentTheme.CYAN.id),
            restDayTokens = 2,
            difficultyId = DifficultyTier.AWAKENED.id,
            targetPushups = 100,
            targetSitups = 100,
            targetSquats = 100,
            targetRunKm = 10f,
            hardcoreMode = true,
            soundEnabled = true,
            reducedMotion = false,
            highContrastDim = false,
            onboarded = true,
            isDemoData = true,
            totalPushups = 1240,
            totalSitups = 1080,
            totalSquats = 1320,
            totalRunKm = 46.5f,
            raidsCleared = 6,
            redGatesCleared = 1,
            prPushupsSession = 65,
            prSquatsSession = 80,
            prRunKmSession = 10.2f,
            unlockedShadowIds = listOf("s_first_step", "s_streak_7", "s_pushups_1k", "s_runner_10k", "s_raids_5"),
            daily = DailyQuestProgress(
                dateKey = todayDateKey(),
                pushups = 75,
                situps = 50,
                squats = 80,
                runKm = 6.5f,
                claimed = false,
                penaltyActive = false
            )
        )
    }

    fun createFreshProfile(tier: DifficultyTier = DifficultyTier.BEGINNER, name: String = "Hunter"): HunterProfile {
        return HunterProfile(
            name = name.ifBlank { "Hunter" },
            level = 1,
            totalXp = 0,
            gold = 100,
            hp = 100,
            maxHp = 100,
            mp = 80,
            maxMp = 80,
            fatigue = 0,
            streakDays = 0,
            bestStreak = 0,
            freeStatPoints = 0,
            str = 10,
            agi = 10,
            vit = 10,
            intl = 10,
            per = 10,
            equippedTitle = "The Weakest Hunter",
            unlockedTitles = listOf("The Weakest Hunter"),
            activeAccentId = AccentTheme.CYAN.id,
            unlockedAccents = listOf(AccentTheme.CYAN.id),
            restDayTokens = 1,
            difficultyId = tier.id,
            targetPushups = tier.pushups,
            targetSitups = tier.situps,
            targetSquats = tier.squats,
            targetRunKm = tier.runKm,
            hardcoreMode = false,
            onboarded = true,
            isDemoData = false,
            daily = DailyQuestProgress(dateKey = todayDateKey())
        )
    }

    fun createPreSeededLogs(): List<ActivityLogEntry> {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val dayMs = 86_400_000L
        val now = System.currentTimeMillis()
        val entries = mutableListOf<ActivityLogEntry>()
        val pattern = listOf(
            3, 2, 0, 4, 3, 2, 1,
            4, 3, 2, 0, 3, 4, 2,
            1, 3, 3, 4, 2, 3, 4,
            2, 4, 3, 2, 3, 4, 3
        )
        for (i in 27 downTo 0) {
            val intensity = pattern[27 - i]
            if (intensity == 0) continue
            val ts = now - i * dayMs
            val dateKey = sdf.format(Date(ts))
            entries += ActivityLogEntry(
                dateKey = dateKey,
                label = when (intensity) {
                    4 -> "Red Gate Conditioning"
                    3 -> "Daily Quest Complete"
                    2 -> "Dungeon Raid Clear"
                    else -> "Recovery Mobility"
                },
                category = when (intensity) {
                    4 -> "Raid"
                    3 -> "Daily"
                    2 -> "Raid"
                    else -> "Recovery"
                },
                xpEarned = intensity * 125 + 40,
                goldEarned = intensity * 28,
                intensity = intensity,
                distanceKm = if (intensity >= 2) (intensity * 1.8f) else 0f,
                volumeReps = intensity * 75,
                timestamp = ts
            )
        }
        return entries
    }
}

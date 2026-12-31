package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

class SystemRepository(private val db: SystemDatabase) {
    private val stateDao = db.hunterStateDao()
    private val logDao = db.activityLogDao()
    private val workoutDao = db.customWorkoutDao()

    val profileFlow: Flow<HunterProfile?> = stateDao.observeState().map { entity ->
        entity?.let { runCatching { decodeProfile(it.profileJson) }.getOrNull() }
    }

    val logsFlow: Flow<List<ActivityLogEntry>> = logDao.observeAll().map { list ->
        list.map {
            ActivityLogEntry(
                id = it.id,
                dateKey = it.dateKey,
                label = it.label,
                category = it.category,
                xpEarned = it.xpEarned,
                goldEarned = it.goldEarned,
                intensity = it.intensity,
                distanceKm = it.distanceKm,
                volumeReps = it.volumeReps,
                timestamp = it.timestamp
            )
        }
    }

    val customWorkoutsFlow: Flow<List<DungeonRaid>> = workoutDao.observeAll().map { list ->
        list.mapNotNull { runCatching { decodeDungeon(it.payloadJson) }.getOrNull() }
    }

    suspend fun ensureInitialized() {
        if (stateDao.getStateOnce() == null) {
            val seed = SystemCatalog.createPreSeededProfile()
            saveProfile(seed)
            val logs = SystemCatalog.createPreSeededLogs()
            logDao.insertAll(logs.map { it.toEntity() })
            val starterSplit = DungeonRaid(
                id = "custom_home_ppl",
                title = "Home Bodyweight Split",
                rank = HunterRank.D,
                durationMinutes = 25,
                muscles = "Push · Core · Legs",
                xpReward = 260,
                goldReward = 75,
                bossFinisher = "60s Max Tempo Squat Hold",
                isCustom = true,
                exercises = listOf(
                    RaidExercise("ch1", "Push-Ups", "15 reps", 3, 45, "", StatType.STR, "Incline Push-Ups"),
                    RaidExercise("ch2", "Sit-Ups", "20 reps", 3, 40, "", StatType.VIT, "Crunches"),
                    RaidExercise("ch3", "Bodyweight Squats", "20 reps", 3, 45, "", StatType.VIT, "Wall Sit")
                )
            )
            saveCustomWorkout(starterSplit)
        }
    }

    suspend fun saveProfile(profile: HunterProfile) {
        stateDao.upsertState(
            HunterStateEntity(
                id = 1,
                profileJson = encodeProfile(profile).toString(),
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun addLog(entry: ActivityLogEntry) {
        logDao.insert(entry.toEntity())
    }

    suspend fun saveCustomWorkout(workout: DungeonRaid) {
        workoutDao.upsert(
            CustomWorkoutEntity(
                id = workout.id,
                payloadJson = encodeDungeon(workout).toString(),
                createdAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun deleteCustomWorkout(id: String) {
        workoutDao.deleteById(id)
    }

    suspend fun resetWithProfile(profile: HunterProfile, seedLogs: List<ActivityLogEntry>) {
        stateDao.clearState()
        logDao.clearAll()
        workoutDao.clearAll()
        saveProfile(profile)
        if (seedLogs.isNotEmpty()) {
            logDao.insertAll(seedLogs.map { it.toEntity() })
        }
    }

    suspend fun exportBackupJson(): String {
        val profile = stateDao.getStateOnce()?.let { decodeProfile(it.profileJson) }
            ?: SystemCatalog.createFreshProfile()
        val logs = logDao.getAllOnce()
        val customs = workoutDao.getAllOnce()
        return JSONObject().apply {
            put("version", 1)
            put("app", "SYSTEM: AWAKEN")
            put("exportedAt", System.currentTimeMillis())
            put("profile", encodeProfile(profile))
            put("logs", JSONArray().apply {
                logs.forEach { l ->
                    put(JSONObject().apply {
                        put("dateKey", l.dateKey)
                        put("label", l.label)
                        put("category", l.category)
                        put("xpEarned", l.xpEarned)
                        put("goldEarned", l.goldEarned)
                        put("intensity", l.intensity)
                        put("distanceKm", l.distanceKm.toDouble())
                        put("volumeReps", l.volumeReps)
                        put("timestamp", l.timestamp)
                    })
                }
            })
            put("customWorkouts", JSONArray().apply {
                customs.forEach { cw -> put(JSONObject(cw.payloadJson)) }
            })
        }.toString(2)
    }

    suspend fun importBackupJson(rawJson: String): Result<HunterProfile> = runCatching {
        val root = JSONObject(rawJson)
        val profile = decodeProfile(root.getJSONObject("profile").toString())
        val logsArr = root.optJSONArray("logs") ?: JSONArray()
        val logs = buildList {
            for (i in 0 until logsArr.length()) {
                val o = logsArr.getJSONObject(i)
                add(
                    ActivityLogEntry(
                        dateKey = o.optString("dateKey", todayDateKey()),
                        label = o.optString("label", "Training"),
                        category = o.optString("category", "Daily"),
                        xpEarned = o.optInt("xpEarned", 0),
                        goldEarned = o.optInt("goldEarned", 0),
                        intensity = o.optInt("intensity", 1),
                        distanceKm = o.optDouble("distanceKm", 0.0).toFloat(),
                        volumeReps = o.optInt("volumeReps", 0),
                        timestamp = o.optLong("timestamp", System.currentTimeMillis())
                    )
                )
            }
        }
        resetWithProfile(profile, logs)
        val customsArr = root.optJSONArray("customWorkouts") ?: JSONArray()
        for (i in 0 until customsArr.length()) {
            val w = decodeDungeon(customsArr.getJSONObject(i).toString())
            saveCustomWorkout(w)
        }
        profile
    }

    private fun ActivityLogEntry.toEntity() = ActivityLogEntity(
        id = id,
        dateKey = dateKey,
        label = label,
        category = category,
        xpEarned = xpEarned,
        goldEarned = goldEarned,
        intensity = intensity,
        distanceKm = distanceKm,
        volumeReps = volumeReps,
        timestamp = timestamp
    )

    private fun encodeProfile(p: HunterProfile): JSONObject = JSONObject().apply {
        put("name", p.name)
        put("level", p.level)
        put("totalXp", p.totalXp)
        put("gold", p.gold)
        put("hp", p.hp)
        put("maxHp", p.maxHp)
        put("mp", p.mp)
        put("maxMp", p.maxMp)
        put("fatigue", p.fatigue)
        put("streakDays", p.streakDays)
        put("bestStreak", p.bestStreak)
        put("freeStatPoints", p.freeStatPoints)
        put("str", p.str)
        put("agi", p.agi)
        put("vit", p.vit)
        put("intl", p.intl)
        put("per", p.per)
        put("equippedTitle", p.equippedTitle)
        put("unlockedTitles", JSONArray(p.unlockedTitles))
        put("activeAccentId", p.activeAccentId)
        put("unlockedAccents", JSONArray(p.unlockedAccents))
        put("restDayTokens", p.restDayTokens)
        put("difficultyId", p.difficultyId)
        put("targetPushups", p.targetPushups)
        put("targetSitups", p.targetSitups)
        put("targetSquats", p.targetSquats)
        put("targetRunKm", p.targetRunKm.toDouble())
        put("hardcoreMode", p.hardcoreMode)
        put("soundEnabled", p.soundEnabled)
        put("reducedMotion", p.reducedMotion)
        put("highContrastDim", p.highContrastDim)
        put("onboarded", p.onboarded)
        put("isDemoData", p.isDemoData)
        put("totalPushups", p.totalPushups)
        put("totalSitups", p.totalSitups)
        put("totalSquats", p.totalSquats)
        put("totalRunKm", p.totalRunKm.toDouble())
        put("raidsCleared", p.raidsCleared)
        put("redGatesCleared", p.redGatesCleared)
        put("prPushupsSession", p.prPushupsSession)
        put("prSquatsSession", p.prSquatsSession)
        put("prRunKmSession", p.prRunKmSession.toDouble())
        put("unlockedShadowIds", JSONArray(p.unlockedShadowIds))
        put("daily", JSONObject().apply {
            put("dateKey", p.daily.dateKey)
            put("pushups", p.daily.pushups)
            put("situps", p.daily.situps)
            put("squats", p.daily.squats)
            put("runKm", p.daily.runKm.toDouble())
            put("claimed", p.daily.claimed)
            put("penaltyActive", p.daily.penaltyActive)
            put("penaltyClearedToday", p.daily.penaltyClearedToday)
        })
    }

    private fun decodeProfile(raw: String): HunterProfile {
        val o = JSONObject(raw)
        val d = o.optJSONObject("daily")
        return HunterProfile(
            name = o.optString("name", "Hunter"),
            level = o.optInt("level", 1),
            totalXp = o.optInt("totalXp", 0),
            gold = o.optInt("gold", 100),
            hp = o.optInt("hp", 100),
            maxHp = o.optInt("maxHp", 100),
            mp = o.optInt("mp", 80),
            maxMp = o.optInt("maxMp", 80),
            fatigue = o.optInt("fatigue", 0),
            streakDays = o.optInt("streakDays", 0),
            bestStreak = o.optInt("bestStreak", 0),
            freeStatPoints = o.optInt("freeStatPoints", 0),
            str = o.optInt("str", 10),
            agi = o.optInt("agi", 10),
            vit = o.optInt("vit", 10),
            intl = o.optInt("intl", 10),
            per = o.optInt("per", 10),
            equippedTitle = o.optString("equippedTitle", "The Weakest Hunter"),
            unlockedTitles = o.optJSONArray("unlockedTitles").toStringList().ifEmpty { listOf("The Weakest Hunter") },
            activeAccentId = o.optString("activeAccentId", "cyan"),
            unlockedAccents = o.optJSONArray("unlockedAccents").toStringList().ifEmpty { listOf("cyan") },
            restDayTokens = o.optInt("restDayTokens", 1),
            difficultyId = o.optString("difficultyId", DifficultyTier.AWAKENED.id),
            targetPushups = o.optInt("targetPushups", 100),
            targetSitups = o.optInt("targetSitups", 100),
            targetSquats = o.optInt("targetSquats", 100),
            targetRunKm = o.optDouble("targetRunKm", 10.0).toFloat(),
            hardcoreMode = o.optBoolean("hardcoreMode", false),
            soundEnabled = o.optBoolean("soundEnabled", true),
            reducedMotion = o.optBoolean("reducedMotion", false),
            highContrastDim = o.optBoolean("highContrastDim", false),
            onboarded = o.optBoolean("onboarded", true),
            isDemoData = o.optBoolean("isDemoData", false),
            totalPushups = o.optInt("totalPushups", 0),
            totalSitups = o.optInt("totalSitups", 0),
            totalSquats = o.optInt("totalSquats", 0),
            totalRunKm = o.optDouble("totalRunKm", 0.0).toFloat(),
            raidsCleared = o.optInt("raidsCleared", 0),
            redGatesCleared = o.optInt("redGatesCleared", 0),
            prPushupsSession = o.optInt("prPushupsSession", 0),
            prSquatsSession = o.optInt("prSquatsSession", 0),
            prRunKmSession = o.optDouble("prRunKmSession", 0.0).toFloat(),
            unlockedShadowIds = o.optJSONArray("unlockedShadowIds").toStringList(),
            daily = if (d != null) {
                DailyQuestProgress(
                    dateKey = d.optString("dateKey", todayDateKey()),
                    pushups = d.optInt("pushups", 0),
                    situps = d.optInt("situps", 0),
                    squats = d.optInt("squats", 0),
                    runKm = d.optDouble("runKm", 0.0).toFloat(),
                    claimed = d.optBoolean("claimed", false),
                    penaltyActive = d.optBoolean("penaltyActive", false),
                    penaltyClearedToday = d.optBoolean("penaltyClearedToday", false)
                )
            } else DailyQuestProgress()
        )
    }

    private fun encodeDungeon(w: DungeonRaid): JSONObject = JSONObject().apply {
        put("id", w.id)
        put("title", w.title)
        put("rank", w.rank.name)
        put("durationMinutes", w.durationMinutes)
        put("muscles", w.muscles)
        put("xpReward", w.xpReward)
        put("goldReward", w.goldReward)
        put("bossFinisher", w.bossFinisher)
        put("isRedGate", w.isRedGate)
        put("isCustom", w.isCustom)
        put("exercises", JSONArray().apply {
            w.exercises.forEach { ex ->
                put(JSONObject().apply {
                    put("id", ex.id)
                    put("name", ex.name)
                    put("targetReps", ex.targetReps)
                    put("sets", ex.sets)
                    put("restSeconds", ex.restSeconds)
                    put("weightKg", ex.weightKg)
                    put("statTag", ex.statTag.name)
                    put("alternativeName", ex.alternativeName)
                })
            }
        })
    }

    private fun decodeDungeon(raw: String): DungeonRaid {
        val o = JSONObject(raw)
        val arr = o.optJSONArray("exercises") ?: JSONArray()
        val list = buildList {
            for (i in 0 until arr.length()) {
                val e = arr.getJSONObject(i)
                add(
                    RaidExercise(
                        id = e.optString("id", "ex_$i"),
                        name = e.optString("name", "Exercise"),
                        targetReps = e.optString("targetReps", "10 reps"),
                        sets = e.optInt("sets", 3),
                        restSeconds = e.optInt("restSeconds", 45),
                        weightKg = e.optString("weightKg", ""),
                        statTag = runCatching { StatType.valueOf(e.optString("statTag", "STR")) }.getOrDefault(StatType.STR),
                        alternativeName = e.optString("alternativeName", "")
                    )
                )
            }
        }
        return DungeonRaid(
            id = o.optString("id", "custom_${System.currentTimeMillis()}"),
            title = o.optString("title", "Custom Split"),
            rank = runCatching { HunterRank.valueOf(o.optString("rank", "D")) }.getOrDefault(HunterRank.D),
            durationMinutes = o.optInt("durationMinutes", 25),
            muscles = o.optString("muscles", "Full Body"),
            xpReward = o.optInt("xpReward", 220),
            goldReward = o.optInt("goldReward", 60),
            bossFinisher = o.optString("bossFinisher", "60s Finisher"),
            isRedGate = o.optBoolean("isRedGate", false),
            isCustom = o.optBoolean("isCustom", true),
            exercises = list
        )
    }

    private fun JSONArray?.toStringList(): List<String> {
        if (this == null) return emptyList()
        return buildList {
            for (i in 0 until length()) add(optString(i))
        }
    }
}

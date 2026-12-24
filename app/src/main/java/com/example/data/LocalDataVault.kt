package com.example.data

import android.content.Context
import android.util.Log
import com.example.model.AnimationLevel
import com.example.model.BlockStyle
import com.example.model.BoardTheme
import com.example.model.CharacterSkin
import com.example.model.DifficultyMode
import com.example.model.LocalGameData
import com.example.model.PowerUpType
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import kotlin.random.Random

/**
 * Persists all game state (levels, scores, stars, coins, power-ups, skins, missions,
 * daily rewards, mid-game snapshot, alias, stats, and settings) as structured JSON
 * inside the app's private data directory: files/blixora_data.json
 */
class LocalDataVault(context: Context) {

    private val appContext = context.applicationContext
    private val dataFile = File(appContext.filesDir, FILE_NAME)
    private val tempFile = File(appContext.filesDir, "$FILE_NAME.tmp")
    private val lock = Any()

    companion object {
        const val FILE_NAME = "blixora_data.json"
        private const val TAG = "LocalDataVault"

        fun generateRandomAlias(): String {
            val number = Random.nextInt(100000, 999999)
            return "Jugador #$number"
        }
    }

    fun getFilePath(): String = dataFile.absolutePath

    fun getFileSizeBytes(): Long = synchronized(lock) {
        if (dataFile.exists()) dataFile.length() else 0L
    }

    fun exists(): Boolean = synchronized(lock) { dataFile.exists() }

    fun load(): LocalGameData = synchronized(lock) {
        if (!dataFile.exists()) {
            val initial = LocalGameData(playerAlias = generateRandomAlias())
            saveInternal(initial)
            return initial
        }
        return try {
            val raw = dataFile.readText(Charsets.UTF_8)
            val json = JSONObject(raw)
            val scoresMap = mutableMapOf<Int, Int>()
            val scoresJson = json.optJSONObject("levelScores")
            if (scoresJson != null) {
                val keys = scoresJson.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    val levelId = key.toIntOrNull()
                    if (levelId != null) {
                        scoresMap[levelId] = scoresJson.optInt(key, 0).coerceAtLeast(0)
                    }
                }
            }
            val starsMap = mutableMapOf<Int, Int>()
            val starsJson = json.optJSONObject("levelStars")
            if (starsJson != null) {
                val keys = starsJson.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    val levelId = key.toIntOrNull()
                    if (levelId != null) {
                        starsMap[levelId] = starsJson.optInt(key, 0).coerceIn(0, 3)
                    }
                }
            }

            val powerUpsMap = LocalGameData.defaultPowerUps().toMutableMap()
            val puJson = json.optJSONObject("powerUps")
            if (puJson != null) {
                PowerUpType.entries.forEach { p ->
                    if (puJson.has(p.name)) {
                        powerUpsMap[p.name] = puJson.optInt(p.name, 0).coerceAtLeast(0)
                    }
                }
            }

            val unlockedStyles = readStringSet(json.optJSONArray("unlockedBlockStyles"))
                .toMutableSet()
                .apply { add(BlockStyle.CARTOON_GEM.name) }

            val unlockedSkins = readStringSet(json.optJSONArray("unlockedSkins"))
                .toMutableSet()
                .apply { add(CharacterSkin.CLASSIC.name) }

            val safeBoardTheme = BoardTheme.fromNameSafe(json.optString("boardTheme"))
            val unlockedRealms = readStringSet(json.optJSONArray("unlockedRealms"))
                .toMutableSet()
                .apply {
                    add(BoardTheme.MAGIC_CASTLE.name)
                    add(safeBoardTheme.name)
                }

            val claimedMissions = readStringSet(json.optJSONArray("claimedMissions"))

            val rawAlias = json.optString("playerAlias", "").trim()
            val safeAlias = if (rawAlias.length in 3..32) rawAlias else generateRandomAlias()

            LocalGameData(
                schemaVersion = json.optInt("schemaVersion", 3),
                playerAlias = safeAlias,
                classicHighScore = json.optInt("classicHighScore", 0).coerceAtLeast(0),
                unlockedLevel = json.optInt("unlockedLevel", 1).coerceIn(1, 315),
                totalLinesCleared = json.optInt("totalLinesCleared", 0).coerceAtLeast(0),
                maxComboStreak = json.optInt("maxComboStreak", 0).coerceAtLeast(0),
                gamesPlayed = json.optInt("gamesPlayed", 0).coerceAtLeast(0),
                levelScores = scoresMap,
                levelStars = starsMap,
                soundEnabled = json.optBoolean("soundEnabled", true),
                musicEnabled = json.optBoolean("musicEnabled", true),
                musicVolume = json.optDouble("musicVolume", 0.75).toFloat().coerceIn(0f, 1f),
                hapticEnabled = json.optBoolean("hapticEnabled", true),
                difficultyMode = DifficultyMode.fromNameSafe(json.optString("difficultyMode")).name,
                boardTheme = safeBoardTheme.name,
                showGhostPreview = json.optBoolean("showGhostPreview", true),
                showGridCoords = json.optBoolean("showGridCoords", false),
                particlesEnabled = json.optBoolean("particlesEnabled", true),
                animationLevel = AnimationLevel.fromNameSafe(json.optString("animationLevel")).name,
                cloudLeaderboardPublic = json.optBoolean("cloudLeaderboardPublic", true),
                autoCloudSync = json.optBoolean("autoCloudSync", true),
                lastLocalSaveEpochMs = json.optLong("lastLocalSaveEpochMs", System.currentTimeMillis()),
                lastCloudSyncEpochMs = json.optLong("lastCloudSyncEpochMs", 0L),
                coins = json.optInt("coins", 150).coerceAtLeast(0),
                powerUps = powerUpsMap,
                selectedBlockStyle = BlockStyle.fromNameSafe(json.optString("selectedBlockStyle")).name,
                selectedCharacterSkin = CharacterSkin.fromNameSafe(json.optString("selectedCharacterSkin")).name,
                unlockedBlockStyles = unlockedStyles,
                unlockedSkins = unlockedSkins,
                unlockedRealms = unlockedRealms,
                dailyStreakDay = json.optInt("dailyStreakDay", 0).coerceAtLeast(0),
                lastDailyClaimEpochDay = json.optLong("lastDailyClaimEpochDay", -1L),
                lastDailyChallengeCompletedDay = json.optLong("lastDailyChallengeCompletedDay", -1L),
                dailyChallengeBestScore = json.optInt("dailyChallengeBestScore", 0).coerceAtLeast(0),
                claimedMissions = claimedMissions,
                totalCoinsCollected = json.optInt("totalCoinsCollected", 0).coerceAtLeast(0),
                totalIceBroken = json.optInt("totalIceBroken", 0).coerceAtLeast(0),
                totalPowerUpsUsed = json.optInt("totalPowerUpsUsed", 0).coerceAtLeast(0),
                totalBombsDefused = json.optInt("totalBombsDefused", 0).coerceAtLeast(0),
                totalGemsCollected = json.optInt("totalGemsCollected", 0).coerceAtLeast(0),
                tutorialCompleted = json.optBoolean("tutorialCompleted", false),
                savedGameJson = json.optString("savedGameJson", "")
            )
        } catch (e: Exception) {
            Log.w(TAG, "Failed to read local vault JSON, recreating clean state: ${e.message}")
            val fallback = LocalGameData(playerAlias = generateRandomAlias())
            saveInternal(fallback)
            fallback
        }
    }

    fun save(data: LocalGameData) = synchronized(lock) {
        saveInternal(data.copy(lastLocalSaveEpochMs = System.currentTimeMillis()))
    }

    fun exportPrettySummary(data: LocalGameData): String = synchronized(lock) {
        buildJson(data).toString(2)
    }

    private fun readStringSet(array: JSONArray?): Set<String> {
        if (array == null) return emptySet()
        val set = mutableSetOf<String>()
        for (i in 0 until array.length()) {
            val v = array.optString(i, "")
            if (v.isNotBlank()) set.add(v)
        }
        return set
    }

    private fun saveInternal(data: LocalGameData) {
        try {
            appContext.filesDir.mkdirs()
            val payload = buildJson(data).toString(2)
            tempFile.writeText(payload, Charsets.UTF_8)
            if (!tempFile.renameTo(dataFile)) {
                dataFile.writeText(payload, Charsets.UTF_8)
                tempFile.delete()
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to persist local data vault: ${e.message}", e)
        }
    }

    private fun buildJson(data: LocalGameData): JSONObject {
        val scoresJson = JSONObject()
        data.levelScores.toSortedMap().forEach { (k, v) -> scoresJson.put(k.toString(), v) }
        val starsJson = JSONObject()
        data.levelStars.toSortedMap().forEach { (k, v) -> starsJson.put(k.toString(), v) }
        val puJson = JSONObject()
        data.powerUps.forEach { (k, v) -> puJson.put(k, v) }
        return JSONObject().apply {
            put("schemaVersion", data.schemaVersion)
            put("playerAlias", data.playerAlias)
            put("classicHighScore", data.classicHighScore)
            put("unlockedLevel", data.unlockedLevel)
            put("totalStarsEarned", data.totalStarsEarned)
            put("totalLinesCleared", data.totalLinesCleared)
            put("maxComboStreak", data.maxComboStreak)
            put("gamesPlayed", data.gamesPlayed)
            put("difficultyMode", data.difficultyMode)
            put("boardTheme", data.boardTheme)
            put("soundEnabled", data.soundEnabled)
            put("musicEnabled", data.musicEnabled)
            put("musicVolume", data.musicVolume.toDouble())
            put("hapticEnabled", data.hapticEnabled)
            put("showGhostPreview", data.showGhostPreview)
            put("showGridCoords", data.showGridCoords)
            put("particlesEnabled", data.particlesEnabled)
            put("animationLevel", data.animationLevel)
            put("cloudLeaderboardPublic", data.cloudLeaderboardPublic)
            put("autoCloudSync", data.autoCloudSync)
            put("lastLocalSaveEpochMs", data.lastLocalSaveEpochMs)
            put("lastCloudSyncEpochMs", data.lastCloudSyncEpochMs)
            put("levelScores", scoresJson)
            put("levelStars", starsJson)
            put("coins", data.coins)
            put("powerUps", puJson)
            put("selectedBlockStyle", data.selectedBlockStyle)
            put("selectedCharacterSkin", data.selectedCharacterSkin)
            put("unlockedBlockStyles", JSONArray(data.unlockedBlockStyles.toList()))
            put("unlockedSkins", JSONArray(data.unlockedSkins.toList()))
            put("unlockedRealms", JSONArray(data.unlockedRealms.toList()))
            put("dailyStreakDay", data.dailyStreakDay)
            put("lastDailyClaimEpochDay", data.lastDailyClaimEpochDay)
            put("lastDailyChallengeCompletedDay", data.lastDailyChallengeCompletedDay)
            put("dailyChallengeBestScore", data.dailyChallengeBestScore)
            put("claimedMissions", JSONArray(data.claimedMissions.toList()))
            put("totalCoinsCollected", data.totalCoinsCollected)
            put("totalIceBroken", data.totalIceBroken)
            put("totalPowerUpsUsed", data.totalPowerUpsUsed)
            put("totalBombsDefused", data.totalBombsDefused)
            put("totalGemsCollected", data.totalGemsCollected)
            put("tutorialCompleted", data.tutorialCompleted)
            put("savedGameJson", data.savedGameJson)
        }
    }
}

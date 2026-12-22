package com.example.data

import android.content.Context
import android.content.SharedPreferences
import com.example.engine.AdventureLevels
import com.example.model.AnimationLevel
import com.example.model.BoardTheme
import com.example.model.DifficultyMode
import com.example.model.LocalGameData
import com.example.model.UserProgressDoc

/**
 * Primary local game repository backed by LocalDataVault
 * (structured JSON stored in app's internal data folder: files/block_blast_data.json).
 * Automatically migrates any legacy SharedPreferences progress on first launch.
 */
class GameRepository(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences("block_blast_prefs", Context.MODE_PRIVATE)
    private val vault = LocalDataVault(context.applicationContext)
    private var cache: LocalGameData

    companion object {
        private const val KEY_MIGRATED_TO_VAULT = "migrated_to_vault_v2"
        private const val KEY_CLASSIC_HIGH_SCORE = "classic_high_score"
        private const val KEY_UNLOCKED_LEVEL = "unlocked_level"
        private const val KEY_SOUND_ENABLED = "sound_enabled"
        private const val KEY_HAPTIC_ENABLED = "haptic_enabled"
        private const val PREFIX_LEVEL_STARS = "level_stars_"
        private const val PREFIX_LEVEL_SCORE = "level_score_"
    }

    init {
        val loaded = vault.load()
        cache = if (!prefs.getBoolean(KEY_MIGRATED_TO_VAULT, false)) {
            migrateLegacyPrefs(loaded)
        } else {
            loaded
        }
    }

    private fun migrateLegacyPrefs(base: LocalGameData): LocalGameData {
        val legacyHighScore = prefs.getInt(KEY_CLASSIC_HIGH_SCORE, 0)
        val legacyUnlocked = prefs.getInt(KEY_UNLOCKED_LEVEL, 1)
        val legacySound = prefs.getBoolean(KEY_SOUND_ENABLED, base.soundEnabled)
        val legacyHaptic = prefs.getBoolean(KEY_HAPTIC_ENABLED, base.hapticEnabled)

        val scores = base.levelScores.toMutableMap()
        val stars = base.levelStars.toMutableMap()
        for (i in 1..15) {
            val s = prefs.getInt("$PREFIX_LEVEL_SCORE$i", 0)
            if (s > (scores[i] ?: 0)) scores[i] = s
            val st = prefs.getInt("$PREFIX_LEVEL_STARS$i", 0)
            if (st > (stars[i] ?: 0)) stars[i] = st.coerceIn(0, 3)
        }

        val merged = base.copy(
            classicHighScore = maxOf(base.classicHighScore, legacyHighScore),
            unlockedLevel = maxOf(base.unlockedLevel, legacyUnlocked).coerceIn(1, AdventureLevels.TOTAL_LEVELS),
            levelScores = scores,
            levelStars = stars,
            soundEnabled = legacySound,
            hapticEnabled = legacyHaptic
        )
        vault.save(merged)
        prefs.edit().putBoolean(KEY_MIGRATED_TO_VAULT, true).apply()
        return merged
    }

    @Synchronized
    private fun updateAndSave(transform: (LocalGameData) -> LocalGameData): LocalGameData {
        val updated = transform(cache)
        cache = updated
        vault.save(updated)
        return updated
    }

    @Synchronized
    fun getSnapshot(): LocalGameData = cache

    fun getVaultFilePath(): String = vault.getFilePath()

    fun getVaultFileSizeBytes(): Long = vault.getFileSizeBytes()

    fun exportVaultJson(): String = vault.exportPrettySummary(getSnapshot())

    // Player alias (random anonymous identity)
    fun getPlayerAlias(): String = getSnapshot().playerAlias

    fun rerollPlayerAlias(): String {
        val newAlias = LocalDataVault.generateRandomAlias()
        updateAndSave { it.copy(playerAlias = newAlias) }
        return newAlias
    }

    // Scores & Levels
    fun getClassicHighScore(): Int = getSnapshot().classicHighScore

    fun saveClassicHighScore(score: Int): Boolean {
        var improved = false
        updateAndSave { data ->
            if (score > data.classicHighScore) {
                improved = true
                data.copy(classicHighScore = score)
            } else data
        }
        return improved
    }

    fun getUnlockedLevel(): Int = getSnapshot().unlockedLevel

    fun unlockNextLevel(completedLevel: Int) {
        val nextLevel = (completedLevel + 1).coerceAtMost(AdventureLevels.TOTAL_LEVELS)
        updateAndSave { data ->
            if (nextLevel > data.unlockedLevel) data.copy(unlockedLevel = nextLevel) else data
        }
    }

    fun getLevelStars(levelId: Int): Int = getSnapshot().levelStars[levelId] ?: 0

    fun getAllLevelStars(): Map<Int, Int> = getSnapshot().levelStars

    fun saveLevelStars(levelId: Int, stars: Int) {
        val clamped = stars.coerceIn(0, 3)
        updateAndSave { data ->
            val current = data.levelStars[levelId] ?: 0
            if (clamped > current) {
                val updated = data.levelStars.toMutableMap()
                updated[levelId] = clamped
                data.copy(levelStars = updated)
            } else data
        }
    }

    fun getLevelHighScore(levelId: Int): Int = getSnapshot().levelScores[levelId] ?: 0

    fun saveLevelScore(levelId: Int, score: Int) {
        updateAndSave { data ->
            val current = data.levelScores[levelId] ?: 0
            if (score > current) {
                val updated = data.levelScores.toMutableMap()
                updated[levelId] = score
                data.copy(levelScores = updated)
            } else data
        }
    }

    fun getTotalStarsEarned(): Int = getSnapshot().totalStarsEarned

    // Lifetime stats
    fun getTotalLinesCleared(): Int = getSnapshot().totalLinesCleared

    fun addLinesCleared(lines: Int) {
        if (lines <= 0) return
        updateAndSave { it.copy(totalLinesCleared = it.totalLinesCleared + lines) }
    }

    fun getMaxComboStreak(): Int = getSnapshot().maxComboStreak

    fun recordComboStreak(streak: Int) {
        updateAndSave { data ->
            if (streak > data.maxComboStreak) data.copy(maxComboStreak = streak) else data
        }
    }

    fun getGamesPlayed(): Int = getSnapshot().gamesPlayed

    fun incrementGamesPlayed() {
        updateAndSave { it.copy(gamesPlayed = it.gamesPlayed + 1) }
    }

    fun markCloudSynced(epochMs: Long = System.currentTimeMillis()) {
        updateAndSave { it.copy(lastCloudSyncEpochMs = epochMs) }
    }

    /**
     * Merges cloud backup into local vault keeping the highest progress values.
     */
    fun mergeFromCloud(
        progress: UserProgressDoc?,
        levelRecords: Map<Int, Pair<Int, Int>>
    ): LocalGameData {
        return updateAndSave { data ->
            val mergedScores = data.levelScores.toMutableMap()
            val mergedStars = data.levelStars.toMutableMap()
            levelRecords.forEach { (levelId, pair) ->
                if (levelId in 1..AdventureLevels.TOTAL_LEVELS) {
                    mergedScores[levelId] = maxOf(mergedScores[levelId] ?: 0, pair.first.coerceAtLeast(0))
                    mergedStars[levelId] = maxOf(mergedStars[levelId] ?: 0, pair.second.coerceIn(0, 3))
                }
            }
            data.copy(
                playerAlias = if (!progress?.playerAlias.isNullOrBlank() && progress!!.playerAlias.length in 3..32) {
                    progress.playerAlias
                } else data.playerAlias,
                classicHighScore = maxOf(data.classicHighScore, progress?.classicHighScore?.toInt() ?: 0),
                unlockedLevel = maxOf(data.unlockedLevel, progress?.unlockedLevel?.toInt() ?: 1)
                    .coerceIn(1, AdventureLevels.TOTAL_LEVELS),
                totalLinesCleared = maxOf(data.totalLinesCleared, progress?.totalLinesCleared?.toInt() ?: 0),
                maxComboStreak = maxOf(data.maxComboStreak, progress?.maxComboStreak?.toInt() ?: 0),
                gamesPlayed = maxOf(data.gamesPlayed, progress?.gamesPlayed?.toInt() ?: 0),
                levelScores = mergedScores,
                levelStars = mergedStars,
                lastCloudSyncEpochMs = System.currentTimeMillis()
            )
        }
    }

    // Settings
    fun isSoundEnabled(): Boolean = getSnapshot().soundEnabled
    fun setSoundEnabled(enabled: Boolean) { updateAndSave { it.copy(soundEnabled = enabled) } }

    fun isMusicEnabled(): Boolean = getSnapshot().musicEnabled
    fun setMusicEnabled(enabled: Boolean) { updateAndSave { it.copy(musicEnabled = enabled) } }

    fun getMusicVolume(): Float = getSnapshot().musicVolume
    fun setMusicVolume(volume: Float) { updateAndSave { it.copy(musicVolume = volume.coerceIn(0f, 1f)) } }

    fun isHapticEnabled(): Boolean = getSnapshot().hapticEnabled
    fun setHapticEnabled(enabled: Boolean) { updateAndSave { it.copy(hapticEnabled = enabled) } }

    fun getDifficultyMode(): DifficultyMode = DifficultyMode.fromNameSafe(getSnapshot().difficultyMode)
    fun setDifficultyMode(mode: DifficultyMode) { updateAndSave { it.copy(difficultyMode = mode.name) } }

    fun getBoardTheme(): BoardTheme = BoardTheme.fromNameSafe(getSnapshot().boardTheme)
    fun setBoardTheme(theme: BoardTheme) { updateAndSave { it.copy(boardTheme = theme.name) } }

    fun isGhostPreviewEnabled(): Boolean = getSnapshot().showGhostPreview
    fun setGhostPreviewEnabled(enabled: Boolean) { updateAndSave { it.copy(showGhostPreview = enabled) } }

    fun isGridCoordsEnabled(): Boolean = getSnapshot().showGridCoords
    fun setGridCoordsEnabled(enabled: Boolean) { updateAndSave { it.copy(showGridCoords = enabled) } }

    fun isParticlesEnabled(): Boolean = getSnapshot().particlesEnabled
    fun setParticlesEnabled(enabled: Boolean) { updateAndSave { it.copy(particlesEnabled = enabled) } }

    fun getAnimationLevel(): AnimationLevel = AnimationLevel.fromNameSafe(getSnapshot().animationLevel)
    fun setAnimationLevel(level: AnimationLevel) { updateAndSave { it.copy(animationLevel = level.name) } }

    fun isCloudLeaderboardPublic(): Boolean = getSnapshot().cloudLeaderboardPublic
    fun setCloudLeaderboardPublic(isPublic: Boolean) { updateAndSave { it.copy(cloudLeaderboardPublic = isPublic) } }

    fun isAutoCloudSyncEnabled(): Boolean = getSnapshot().autoCloudSync
    fun setAutoCloudSyncEnabled(enabled: Boolean) { updateAndSave { it.copy(autoCloudSync = enabled) } }

    fun resetProgressOnly() {
        updateAndSave { data ->
            data.copy(
                classicHighScore = 0,
                unlockedLevel = 1,
                totalLinesCleared = 0,
                maxComboStreak = 0,
                gamesPlayed = 0,
                levelScores = emptyMap(),
                levelStars = emptyMap()
            )
        }
        prefs.edit()
            .putInt(KEY_CLASSIC_HIGH_SCORE, 0)
            .putInt(KEY_UNLOCKED_LEVEL, 1)
            .apply()
    }
}

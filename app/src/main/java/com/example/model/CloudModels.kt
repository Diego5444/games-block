package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

/**
 * Private user progress document stored at /users/{userId}.
 * NEVER write "id" in raw maps because of @DocumentId.
 */
@Keep
@IgnoreExtraProperties
data class UserProgressDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val playerAlias: String = "",
    val classicHighScore: Long = 0L,
    val unlockedLevel: Long = 1L,
    val totalStars: Long = 0L,
    val totalLinesCleared: Long = 0L,
    val maxComboStreak: Long = 0L,
    val gamesPlayed: Long = 0L,
    val difficulty: String = DifficultyMode.NORMAL.name,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

/**
 * Per-level record stored at /users/{userId}/levelRecords/{levelId}.
 */
@Keep
@IgnoreExtraProperties
data class LevelRecordDoc(
    @DocumentId val id: String = "",
    val levelId: Long = 1L,
    val bestScore: Long = 0L,
    val stars: Long = 0L,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

/**
 * Anonymized public leaderboard entry stored at /leaderboard/{userId}.
 * Uses a random player alias; never stores email, phone, real name, or device IP address.
 */
@Keep
@IgnoreExtraProperties
data class LeaderboardEntryDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val playerAlias: String = "",
    val classicHighScore: Long = 0L,
    val unlockedLevel: Long = 1L,
    val totalStars: Long = 0L,
    val maxComboStreak: Long = 0L,
    val totalLinesCleared: Long = 0L,
    val difficulty: String = DifficultyMode.NORMAL.name,
    val visibility: String = "PUBLIC",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

/**
 * Full structured game state persisted inside the app's internal data directory:
 * context.filesDir/blixora_data.json
 */
data class LocalGameData(
    val schemaVersion: Int = 3,
    val playerAlias: String = "",
    val classicHighScore: Int = 0,
    val unlockedLevel: Int = 1,
    val totalLinesCleared: Int = 0,
    val maxComboStreak: Int = 0,
    val gamesPlayed: Int = 0,
    val levelScores: Map<Int, Int> = emptyMap(),
    val levelStars: Map<Int, Int> = emptyMap(),
    val soundEnabled: Boolean = true,
    val musicEnabled: Boolean = true,
    val musicVolume: Float = 0.75f,
    val hapticEnabled: Boolean = true,
    val difficultyMode: String = DifficultyMode.NORMAL.name,
    val boardTheme: String = BoardTheme.MAGIC_CASTLE.name,
    val showGhostPreview: Boolean = true,
    val showGridCoords: Boolean = false,
    val particlesEnabled: Boolean = true,
    val animationLevel: String = AnimationLevel.FULL.name,
    val cloudLeaderboardPublic: Boolean = true,
    val autoCloudSync: Boolean = true,
    val lastLocalSaveEpochMs: Long = System.currentTimeMillis(),
    val lastCloudSyncEpochMs: Long = 0L,
    // Economy, Power-ups, Cosmetics, Daily, Missions & Resume Save
    val coins: Int = 150,
    val powerUps: Map<String, Int> = defaultPowerUps(),
    val selectedBlockStyle: String = BlockStyle.CARTOON_GEM.name,
    val selectedCharacterSkin: String = CharacterSkin.CLASSIC.name,
    val unlockedBlockStyles: Set<String> = setOf(BlockStyle.CARTOON_GEM.name),
    val unlockedSkins: Set<String> = setOf(CharacterSkin.CLASSIC.name),
    val unlockedRealms: Set<String> = setOf(BoardTheme.MAGIC_CASTLE.name),
    val dailyStreakDay: Int = 0,
    val lastDailyClaimEpochDay: Long = -1L,
    val lastDailyChallengeCompletedDay: Long = -1L,
    val dailyChallengeBestScore: Int = 0,
    val claimedMissions: Set<String> = emptySet(),
    val totalCoinsCollected: Int = 0,
    val totalIceBroken: Int = 0,
    val totalPowerUpsUsed: Int = 0,
    val totalBombsDefused: Int = 0,
    val totalGemsCollected: Int = 0,
    val tutorialCompleted: Boolean = false,
    val savedGameJson: String = ""
) {
    val totalStarsEarned: Int
        get() = levelStars.values.sum()

    companion object {
        fun defaultPowerUps(): Map<String, Int> = mapOf(
            PowerUpType.HAMMER.name to 2,
            PowerUpType.BOMB.name to 2,
            PowerUpType.ROW_RAY.name to 2,
            PowerUpType.REROLL.name to 2
        )
    }
}

sealed class CloudSyncStatus {
    data object SignedOut : CloudSyncStatus()
    data object Syncing : CloudSyncStatus()
    data class Synced(val lastSyncEpochMs: Long) : CloudSyncStatus()
    data class Error(val message: String) : CloudSyncStatus()
}

sealed class RecordsUiState {
    data object Loading : RecordsUiState()
    data class Success(val entries: List<LeaderboardEntryDoc>) : RecordsUiState()
    data class Error(val message: String) : RecordsUiState()
}

package com.example.ui

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.BlixoraMetaCatalog
import com.example.data.CloudLeaderboardRepository
import com.example.data.GameRepository
import com.example.data.GiftCodeRedeemResult
import com.example.data.GiftCodeRepository
import com.example.engine.AdventureLevels
import com.example.engine.BoardLogic
import com.example.engine.LineClearOutcome
import com.example.engine.ShapeDefinitions
import com.example.model.*
import com.example.ui.theme.*
import com.example.util.BackgroundMusicPlayer
import com.example.util.SoundEffects
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.roundToInt
import kotlin.random.Random

data class GameUiState(
    val currentScreen: Screen = Screen.HOME,
    val gameMode: GameMode = GameMode.Classic,
    val board: List<List<BoardCell>> = emptyList(),
    val trayPieces: List<BlockPiece?> = emptyList(),
    val holdPiece: BlockPiece? = null,
    val score: Int = 0,
    val highScore: Int = 0,
    val comboStreak: Int = 0,
    val lastComboFeedback: ComboFeedback? = null,
    val movesLeft: Int? = null,
    val gemGoalCollected: Int = 0,
    val levelConfig: LevelConfig? = null,
    val isGameOver: Boolean = false,
    val isLevelComplete: Boolean = false,
    val roundOutcome: RoundOutcome = RoundOutcome.PLAYING,
    val lastDefeatReason: String = "No caben más piezas en el tablero",
    val lastEarnedCoins: Int = 0,
    val starsEarned: Int = 0,
    val isPaused: Boolean = false,
    val selectedTrayIndex: Int? = null,
    val draggedPieceIndex: Int? = null,
    val previewRow: Int? = null,
    val previewCol: Int? = null,
    val activePowerUp: PowerUpType? = null,
    val activePowerUpAnim: PowerUpAnimEvent? = null,
    val boardShakeEventId: Int = 0,
    val boardShakeIntensity: Float = 1f,
    val isClearingAnimation: Boolean = false,
    val particles: List<Particle> = emptyList(),
    // Tutorial guide (Level 1 first move)
    val showTutorialGuide: Boolean = false,
    val tutorialTargetCoord: Pair<Int, Int>? = null,
    // Progress & lifetime stats
    val playerAlias: String = "",
    val classicHighScore: Int = 0,
    val unlockedLevel: Int = 1,
    val totalStars: Int = 0,
    val levelStarsMap: Map<Int, Int> = emptyMap(),
    val levelScoresMap: Map<Int, Int> = emptyMap(),
    val totalLinesCleared: Int = 0,
    val maxComboStreak: Int = 0,
    val gamesPlayed: Int = 0,
    // Economy, cosmetics, daily & missions
    val coins: Int = 150,
    val powerUps: Map<PowerUpType, Int> = PowerUpType.entries.associateWith { 2 },
    val blockStyle: BlockStyle = BlockStyle.CARTOON_GEM,
    val characterSkin: CharacterSkin = CharacterSkin.CLASSIC,
    val unlockedBlockStyles: Set<String> = setOf(BlockStyle.CARTOON_GEM.name),
    val unlockedSkins: Set<String> = setOf(CharacterSkin.CLASSIC.name),
    val unlockedRealms: Set<String> = setOf(BoardTheme.MAGIC_CASTLE.name),
    val dailyStreakDay: Int = 0,
    val canClaimDaily: Boolean = false,
    val dailyChallengeCompletedToday: Boolean = false,
    val dailyChallengeBestScore: Int = 0,
    val claimedMissions: Set<String> = emptySet(),
    val hasClaimableMission: Boolean = false,
    val hasSavedMatch: Boolean = false,
    val leaderboardSort: LeaderboardSort = LeaderboardSort.CLASSIC,
    val metaSnapshot: LocalGameData = LocalGameData(),
    val lastRewardToast: String? = null,
    // Settings
    val soundEnabled: Boolean = true,
    val musicEnabled: Boolean = true,
    val musicVolume: Float = BackgroundMusicPlayer.DEFAULT_USER_VOLUME,
    val hapticEnabled: Boolean = true,
    val difficultyMode: DifficultyMode = DifficultyMode.NORMAL,
    val boardTheme: BoardTheme = BoardTheme.MAGIC_CASTLE,
    val spellDuelEventId: Int = 0,
    val showGhostPreview: Boolean = true,
    val showGridCoords: Boolean = false,
    val particlesEnabled: Boolean = true,
    val animationLevel: AnimationLevel = AnimationLevel.FULL,
    val cloudLeaderboardPublic: Boolean = true,
    val autoCloudSync: Boolean = true,
    val lastCloudSyncEpochMs: Long = 0L,
    // Cloud state
    val isSignedIn: Boolean = false,
    val cloudSyncStatus: CloudSyncStatus = CloudSyncStatus.SignedOut,
    val recordsState: RecordsUiState = RecordsUiState.Loading,
    // Gift code redemption state
    val isRedeemingGiftCode: Boolean = false,
    val giftCodeFeedback: String? = null,
    val giftCodeSuccess: Boolean = false,
    val pendingGiftCelebration: com.example.data.GiftCodeReward? = null
) {
    val totalAdventureScore: Int get() = levelScoresMap.values.sum()
    val bestLevelScore: Int get() = levelScoresMap.values.maxOrNull() ?: 0
    val completedLevelsCount: Int get() = levelStarsMap.count { it.value > 0 }
}

class BlixoraViewModel @JvmOverloads constructor(
    application: Application
) : AndroidViewModel(application) {

    private val repository = GameRepository(application)
    private val soundEffects = SoundEffects(application)
    private val backgroundMusic = BackgroundMusicPlayer(application)
    val lineClearViewModel = LineClearViewModel()

    private val cloudRepository: CloudLeaderboardRepository? = try {
        CloudLeaderboardRepository(application)
    } catch (e: Exception) {
        Log.w("BlixoraVM", "Cloud repository unavailable: ${e.message}")
        null
    }

    private val giftCodeRepository: GiftCodeRepository? = try {
        GiftCodeRepository(application)
    } catch (e: Exception) {
        Log.w("BlixoraVM", "GiftCode repository unavailable: ${e.message}")
        null
    }

    private var leaderboardJob: Job? = null
    private var activeCloudUid: String? = null

    private val _uiState = MutableStateFlow(buildInitialState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    init {
        val snap = _uiState.value
        backgroundMusic.updateSettings(enabled = snap.musicEnabled, volume = snap.musicVolume)
        backgroundMusic.setRealmPitch(snap.boardTheme.musicPitch)
        updateMusicMoodForState()
    }

    private fun mapPowerUps(raw: Map<String, Int>): Map<PowerUpType, Int> =
        PowerUpType.entries.associateWith { (raw[it.name] ?: 0).coerceAtLeast(0) }

    private fun buildInitialState(): GameUiState {
        val snap = repository.getSnapshot()
        val today = BlixoraMetaCatalog.currentEpochDay()
        val signedIn = try {
            Firebase.auth.currentUser != null
        } catch (_: Exception) {
            false
        }
        return GameUiState(
            playerAlias = snap.playerAlias,
            classicHighScore = snap.classicHighScore,
            highScore = snap.classicHighScore,
            unlockedLevel = snap.unlockedLevel,
            totalStars = snap.totalStarsEarned,
            levelStarsMap = snap.levelStars,
            levelScoresMap = snap.levelScores,
            totalLinesCleared = snap.totalLinesCleared,
            maxComboStreak = snap.maxComboStreak,
            gamesPlayed = snap.gamesPlayed,
            coins = snap.coins,
            powerUps = mapPowerUps(snap.powerUps),
            blockStyle = BlockStyle.fromNameSafe(snap.selectedBlockStyle),
            characterSkin = CharacterSkin.fromNameSafe(snap.selectedCharacterSkin),
            unlockedBlockStyles = snap.unlockedBlockStyles,
            unlockedSkins = snap.unlockedSkins,
            unlockedRealms = snap.unlockedRealms,
            dailyStreakDay = snap.dailyStreakDay,
            canClaimDaily = BlixoraMetaCatalog.canClaimDailyReward(snap, today),
            dailyChallengeCompletedToday = snap.lastDailyChallengeCompletedDay >= today,
            dailyChallengeBestScore = snap.dailyChallengeBestScore,
            claimedMissions = snap.claimedMissions,
            hasClaimableMission = BlixoraMetaCatalog.hasClaimableMission(snap),
            hasSavedMatch = snap.savedGameJson.isNotBlank(),
            metaSnapshot = snap,
            soundEnabled = snap.soundEnabled,
            musicEnabled = snap.musicEnabled,
            musicVolume = snap.musicVolume,
            hapticEnabled = snap.hapticEnabled,
            difficultyMode = DifficultyMode.fromNameSafe(snap.difficultyMode),
            boardTheme = BoardTheme.fromNameSafe(snap.boardTheme),
            showGhostPreview = snap.showGhostPreview,
            showGridCoords = snap.showGridCoords,
            particlesEnabled = snap.particlesEnabled,
            animationLevel = AnimationLevel.fromNameSafe(snap.animationLevel),
            cloudLeaderboardPublic = snap.cloudLeaderboardPublic,
            autoCloudSync = snap.autoCloudSync,
            lastCloudSyncEpochMs = snap.lastCloudSyncEpochMs,
            isSignedIn = signedIn,
            cloudSyncStatus = if (signedIn && snap.lastCloudSyncEpochMs > 0L) {
                CloudSyncStatus.Synced(snap.lastCloudSyncEpochMs)
            } else if (signedIn) {
                CloudSyncStatus.Syncing
            } else {
                CloudSyncStatus.SignedOut
            }
        )
    }

    private fun refreshLocalSnapshot() {
        val snap = repository.getSnapshot()
        val today = BlixoraMetaCatalog.currentEpochDay()
        _uiState.update {
            it.copy(
                playerAlias = snap.playerAlias,
                classicHighScore = snap.classicHighScore,
                unlockedLevel = snap.unlockedLevel,
                totalStars = snap.totalStarsEarned,
                levelStarsMap = snap.levelStars,
                levelScoresMap = snap.levelScores,
                totalLinesCleared = snap.totalLinesCleared,
                maxComboStreak = snap.maxComboStreak,
                gamesPlayed = snap.gamesPlayed,
                coins = snap.coins,
                powerUps = mapPowerUps(snap.powerUps),
                blockStyle = BlockStyle.fromNameSafe(snap.selectedBlockStyle),
                characterSkin = CharacterSkin.fromNameSafe(snap.selectedCharacterSkin),
                unlockedBlockStyles = snap.unlockedBlockStyles,
                unlockedSkins = snap.unlockedSkins,
                unlockedRealms = snap.unlockedRealms,
                boardTheme = BoardTheme.fromNameSafe(snap.boardTheme),
                dailyStreakDay = snap.dailyStreakDay,
                canClaimDaily = BlixoraMetaCatalog.canClaimDailyReward(snap, today),
                dailyChallengeCompletedToday = snap.lastDailyChallengeCompletedDay >= today,
                dailyChallengeBestScore = snap.dailyChallengeBestScore,
                claimedMissions = snap.claimedMissions,
                hasClaimableMission = BlixoraMetaCatalog.hasClaimableMission(snap),
                hasSavedMatch = snap.savedGameJson.isNotBlank(),
                metaSnapshot = snap,
                lastCloudSyncEpochMs = snap.lastCloudSyncEpochMs
            )
        }
    }

    private fun persistActiveMatch() {
        val s = _uiState.value
        if (s.isGameOver || s.isLevelComplete || s.board.isEmpty()) return
        val json = BlixoraMetaCatalog.serializeMatch(
            mode = s.gameMode,
            score = s.score,
            comboStreak = s.comboStreak,
            movesLeft = s.movesLeft,
            gemGoalCollected = s.gemGoalCollected,
            board = s.board,
            trayPieces = s.trayPieces,
            holdPiece = s.holdPiece
        )
        repository.saveActiveMatchJson(json)
        _uiState.update { it.copy(hasSavedMatch = true) }
    }

    fun clearRewardToast() {
        _uiState.update { it.copy(lastRewardToast = null) }
    }

    private fun emitToast(msg: String) {
        _uiState.update { it.copy(lastRewardToast = msg) }
        viewModelScope.launch {
            delay(2200)
            _uiState.update { if (it.lastRewardToast == msg) it.copy(lastRewardToast = null) else it }
        }
    }

    // Cloud auth & leaderboard
    fun onAuthStateChanged(uid: String?) {
        if (uid.isNullOrBlank()) {
            leaderboardJob?.cancel()
            leaderboardJob = null
            activeCloudUid = null
            _uiState.update {
                it.copy(
                    isSignedIn = false,
                    cloudSyncStatus = CloudSyncStatus.SignedOut,
                    recordsState = RecordsUiState.Success(emptyList())
                )
            }
            return
        }

        if (activeCloudUid == uid) return
        activeCloudUid = uid
        _uiState.update { it.copy(isSignedIn = true) }
        startLeaderboardObservation(uid)
        if (_uiState.value.autoCloudSync) {
            syncAndMergeCloudNow()
        }
    }

    private fun startLeaderboardObservation(uid: String) {
        val cloud = cloudRepository ?: run {
            _uiState.update { it.copy(recordsState = RecordsUiState.Error("Servicio de nube no disponible.")) }
            return
        }
        leaderboardJob?.cancel()
        leaderboardJob = viewModelScope.launch {
            _uiState.update { it.copy(recordsState = RecordsUiState.Loading) }
            cloud.observePublicLeaderboard(uid)
                .map<List<LeaderboardEntryDoc>, RecordsUiState> { RecordsUiState.Success(it) }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val rootError = firestoreError ?: error
                    emit(RecordsUiState.Error(rootError.message ?: "Error al cargar el ranking."))
                }
                .collect { state -> _uiState.update { it.copy(recordsState = state) } }
        }
    }

    fun detachCloudListenersBeforeSignOut() {
        leaderboardJob?.cancel()
        leaderboardJob = null
        activeCloudUid = null
    }

    fun syncAndMergeCloudNow() {
        val cloud = cloudRepository ?: return
        val uid = activeCloudUid ?: return
        if (uid.isBlank()) return

        viewModelScope.launch {
            _uiState.update { it.copy(cloudSyncStatus = CloudSyncStatus.Syncing) }
            val progressResult = cloud.fetchUserProgress()
            val levelsResult = cloud.fetchLevelRecords()
            if (progressResult.isSuccess) {
                repository.mergeFromCloud(
                    progress = progressResult.getOrNull(),
                    levelRecords = levelsResult.getOrNull().orEmpty()
                )
                refreshLocalSnapshot()
            }
            val pushResult = cloud.syncProgressAndLeaderboard(repository.getSnapshot())
            if (pushResult.isSuccess) {
                val now = System.currentTimeMillis()
                repository.markCloudSynced(now)
                refreshLocalSnapshot()
                _uiState.update { it.copy(cloudSyncStatus = CloudSyncStatus.Synced(now)) }
            } else {
                val message = pushResult.exceptionOrNull()?.localizedMessage ?: "No se pudo sincronizar."
                _uiState.update { it.copy(cloudSyncStatus = CloudSyncStatus.Error(message)) }
            }
        }
    }

    private fun autoSyncIfEnabled(completedLevelId: Int? = null, levelScore: Int = 0, levelStars: Int = 0) {
        if (!_uiState.value.isSignedIn || !_uiState.value.autoCloudSync) return
        val cloud = cloudRepository ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(cloudSyncStatus = CloudSyncStatus.Syncing) }
            if (completedLevelId != null) {
                cloud.syncLevelRecord(completedLevelId, levelScore, levelStars)
            }
            val result = cloud.syncProgressAndLeaderboard(repository.getSnapshot())
            if (result.isSuccess) {
                val now = System.currentTimeMillis()
                repository.markCloudSynced(now)
                refreshLocalSnapshot()
                _uiState.update { it.copy(cloudSyncStatus = CloudSyncStatus.Synced(now)) }
            } else {
                val message = result.exceptionOrNull()?.localizedMessage ?: "Sincronización pendiente."
                _uiState.update { it.copy(cloudSyncStatus = CloudSyncStatus.Error(message)) }
            }
        }
    }

    // Navigation & lifecycle
    fun navigateTo(screen: Screen) {
        soundEffects.playButtonTap(_uiState.value.soundEnabled)
        if (screen == Screen.RECORDS || screen == Screen.SETTINGS || screen == Screen.HOME) {
            refreshLocalSnapshot()
        }
        _uiState.update {
            it.copy(
                currentScreen = screen,
                activePowerUp = null,
                roundOutcome = if (screen == Screen.GAMEPLAY) it.roundOutcome else RoundOutcome.PLAYING
            )
        }
        updateMusicMoodForState()
    }

    fun onAppForeground() {
        updateMusicMoodForState()
        backgroundMusic.onAppForeground()
    }

    fun onAppBackground() {
        backgroundMusic.onAppBackground()
    }

    private fun updateMusicMoodForState() {
        val s = _uiState.value
        val mood = when {
            s.currentScreen != Screen.GAMEPLAY -> BackgroundMusicPlayer.PlaybackMood.MENU
            s.isPaused || s.isGameOver || s.isLevelComplete -> BackgroundMusicPlayer.PlaybackMood.DUCKED
            else -> BackgroundMusicPlayer.PlaybackMood.GAMEPLAY
        }
        backgroundMusic.setMood(mood)
    }

    // Game Launchers
    fun startClassicGame() {
        val diff = repository.getDifficultyMode()
        val board = BoardLogic.createInitialBoard(rows = 8, cols = 8)
        val pieces = ShapeDefinitions.generateThreePieces(difficulty = diff, levelId = null)
        val highScore = repository.getClassicHighScore()
        repository.incrementGamesPlayed()
        repository.clearActiveMatch()
        refreshLocalSnapshot()
        lineClearViewModel.resetScoreAndStreak()

        _uiState.update {
            it.copy(
                currentScreen = Screen.GAMEPLAY,
                gameMode = GameMode.Classic,
                board = board,
                trayPieces = pieces,
                holdPiece = null,
                score = 0,
                highScore = highScore,
                comboStreak = 0,
                lastComboFeedback = null,
                movesLeft = null,
                gemGoalCollected = 0,
                levelConfig = null,
                isGameOver = false,
                isLevelComplete = false,
                roundOutcome = RoundOutcome.PLAYING,
                lastDefeatReason = "No caben más piezas en el tablero",
                lastEarnedCoins = 0,
                starsEarned = 0,
                isPaused = false,
                activePowerUp = null,
                draggedPieceIndex = null,
                selectedTrayIndex = null,
                previewRow = null,
                previewCol = null,
                particles = emptyList(),
                showTutorialGuide = false,
                tutorialTargetCoord = null,
                hasSavedMatch = false
            )
        }
        backgroundMusic.setRealmPitch(_uiState.value.boardTheme.musicPitch)
        updateMusicMoodForState()
    }

    fun startAdventureLevel(levelId: Int) {
        val diff = repository.getDifficultyMode()
        val level = AdventureLevels.getLevel(levelId)
        val board = BoardLogic.createInitialBoard(
            rows = level.rows,
            cols = level.cols,
            obstacles = level.initialObstacles,
            gems = level.initialGems,
            doubleIceCoords = level.doubleIceCoords,
            coinCoords = level.coinCoords,
            bombCoords = level.bombCoords
        )
        val pieces = ShapeDefinitions.generateThreePieces(difficulty = diff, levelId = level.levelId)
        val levelHighScore = repository.getLevelHighScore(level.levelId)
        repository.incrementGamesPlayed()
        repository.clearActiveMatch()
        val snap = repository.getSnapshot()
        val showTut = level.levelId == 1 && !snap.tutorialCompleted
        val tutCoord = if (showTut && pieces.firstOrNull() != null) {
            BoardLogic.findFirstValidPlacement(board, pieces.first()!!)
        } else null
        refreshLocalSnapshot()
        lineClearViewModel.resetScoreAndStreak()

        _uiState.update {
            it.copy(
                currentScreen = Screen.GAMEPLAY,
                gameMode = GameMode.Adventure(level.levelId),
                board = board,
                trayPieces = pieces,
                holdPiece = null,
                score = 0,
                highScore = levelHighScore,
                comboStreak = 0,
                lastComboFeedback = null,
                movesLeft = level.maxMoves,
                gemGoalCollected = 0,
                levelConfig = level,
                isGameOver = false,
                isLevelComplete = false,
                roundOutcome = RoundOutcome.PLAYING,
                lastDefeatReason = "No caben más piezas en el tablero",
                lastEarnedCoins = 0,
                starsEarned = 0,
                isPaused = false,
                activePowerUp = null,
                draggedPieceIndex = null,
                selectedTrayIndex = if (showTut) 0 else null,
                previewRow = null,
                previewCol = null,
                particles = emptyList(),
                showTutorialGuide = showTut,
                tutorialTargetCoord = tutCoord,
                hasSavedMatch = false
            )
        }
        backgroundMusic.setRealmPitch(_uiState.value.boardTheme.musicPitch)
        updateMusicMoodForState()
    }

    fun startDailyChallenge() {
        val today = BlixoraMetaCatalog.currentEpochDay()
        val level = AdventureLevels.buildDailyChallengeLevel(today)
        val board = BoardLogic.createInitialBoard(
            rows = level.rows,
            cols = level.cols,
            obstacles = level.initialObstacles,
            gems = level.initialGems,
            doubleIceCoords = level.doubleIceCoords,
            coinCoords = level.coinCoords,
            bombCoords = level.bombCoords
        )
        val pieces = ShapeDefinitions.generateThreePieces(difficulty = repository.getDifficultyMode(), levelId = null)
        val dailyRealm = level.dailyRealm ?: _uiState.value.boardTheme
        repository.incrementGamesPlayed()
        repository.clearActiveMatch()
        refreshLocalSnapshot()
        lineClearViewModel.resetScoreAndStreak()

        _uiState.update {
            it.copy(
                currentScreen = Screen.GAMEPLAY,
                gameMode = GameMode.DailyChallenge(today),
                board = board,
                trayPieces = pieces,
                holdPiece = null,
                score = 0,
                highScore = it.dailyChallengeBestScore,
                comboStreak = 0,
                lastComboFeedback = null,
                movesLeft = level.maxMoves,
                gemGoalCollected = 0,
                levelConfig = level,
                boardTheme = dailyRealm,
                isGameOver = false,
                isLevelComplete = false,
                roundOutcome = RoundOutcome.PLAYING,
                lastDefeatReason = "No caben más piezas en el tablero",
                lastEarnedCoins = 0,
                starsEarned = 0,
                isPaused = false,
                activePowerUp = null,
                draggedPieceIndex = null,
                selectedTrayIndex = null,
                previewRow = null,
                previewCol = null,
                particles = emptyList(),
                showTutorialGuide = false,
                tutorialTargetCoord = null,
                hasSavedMatch = false
            )
        }
        backgroundMusic.setRealmPitch(dailyRealm.musicPitch)
        updateMusicMoodForState()
    }

    fun continueSavedGame() {
        val raw = repository.getSnapshot().savedGameJson
        val saved = BlixoraMetaCatalog.deserializeMatch(raw) ?: run {
            repository.clearActiveMatch()
            refreshLocalSnapshot()
            startClassicGame()
            return
        }
        val mode: GameMode = when (saved.modeType) {
            "ADVENTURE" -> GameMode.Adventure(saved.levelId.coerceAtLeast(1))
            "DAILY" -> GameMode.DailyChallenge(saved.epochDay)
            else -> GameMode.Classic
        }
        val levelCfg = when (mode) {
            is GameMode.Adventure -> AdventureLevels.getLevel(mode.levelId)
            is GameMode.DailyChallenge -> AdventureLevels.buildDailyChallengeLevel(mode.epochDay)
            else -> null
        }
        val hi = when (mode) {
            is GameMode.Classic -> repository.getClassicHighScore()
            is GameMode.Adventure -> repository.getLevelHighScore(mode.levelId)
            is GameMode.DailyChallenge -> repository.getSnapshot().dailyChallengeBestScore
        }
        val activeTheme = levelCfg?.dailyRealm ?: _uiState.value.boardTheme
        lineClearViewModel.resetScoreAndStreak()
        _uiState.update {
            it.copy(
                currentScreen = Screen.GAMEPLAY,
                gameMode = mode,
                board = saved.board,
                trayPieces = saved.trayPieces,
                holdPiece = saved.holdPiece,
                score = saved.score,
                highScore = hi,
                comboStreak = saved.comboStreak,
                lastComboFeedback = null,
                movesLeft = saved.movesLeft,
                gemGoalCollected = saved.gemGoalCollected,
                levelConfig = levelCfg,
                boardTheme = activeTheme,
                isGameOver = false,
                isLevelComplete = false,
                roundOutcome = RoundOutcome.PLAYING,
                isPaused = false,
                activePowerUp = null,
                draggedPieceIndex = null,
                selectedTrayIndex = null,
                previewRow = null,
                previewCol = null,
                particles = emptyList(),
                showTutorialGuide = false,
                tutorialTargetCoord = null
            )
        }
        backgroundMusic.setRealmPitch(activeTheme.musicPitch)
        updateMusicMoodForState()
    }

    fun restartCurrentGame() {
        when (val mode = _uiState.value.gameMode) {
            is GameMode.Classic -> startClassicGame()
            is GameMode.Adventure -> startAdventureLevel(mode.levelId)
            is GameMode.DailyChallenge -> startDailyChallenge()
        }
    }

    fun pauseGame() {
        _uiState.update { it.copy(isPaused = true) }
        updateMusicMoodForState()
    }

    fun resumeGame() {
        _uiState.update { it.copy(isPaused = false) }
        updateMusicMoodForState()
    }

    fun dismissTutorial() {
        repository.setTutorialCompleted()
        _uiState.update { it.copy(showTutorialGuide = false, tutorialTargetCoord = null) }
    }

    // Tray Rotate & Hold / Reserva
    fun rotateTrayPiece(index: Int) {
        val state = _uiState.value
        if (state.isClearingAnimation || state.isGameOver || state.isLevelComplete) return
        val piece = state.trayPieces.getOrNull(index) ?: return
        val rotated = BoardLogic.rotatePieceClockwise(piece)
        val newTray = state.trayPieces.toMutableList()
        newTray[index] = rotated
        soundEffects.playRotate(state.soundEnabled, state.hapticEnabled)
        _uiState.update { it.copy(trayPieces = newTray, previewRow = null, previewCol = null) }
        persistActiveMatch()
    }

    fun onHoldSlotClicked() {
        val state = _uiState.value
        if (state.isClearingAnimation || state.isGameOver || state.isLevelComplete) return
        val selectedIdx = state.selectedTrayIndex
        val held = state.holdPiece
        val newTray = state.trayPieces.toMutableList()

        if (selectedIdx != null && newTray.getOrNull(selectedIdx) != null) {
            val swapping = newTray[selectedIdx]
            newTray[selectedIdx] = held
            soundEffects.playRotate(state.soundEnabled, state.hapticEnabled)
            _uiState.update {
                it.copy(
                    trayPieces = newTray,
                    holdPiece = swapping,
                    selectedTrayIndex = null,
                    previewRow = null,
                    previewCol = null
                )
            }
        } else if (held != null) {
            val emptyIdx = newTray.indexOfFirst { it == null }
            if (emptyIdx >= 0) {
                newTray[emptyIdx] = held
                soundEffects.playPickUp(state.soundEnabled)
                _uiState.update {
                    it.copy(
                        trayPieces = newTray,
                        holdPiece = null,
                        selectedTrayIndex = emptyIdx
                    )
                }
            } else {
                // Swap with slot 0 so player can always pull their saved piece out
                val old0 = newTray[0]
                newTray[0] = held
                soundEffects.playPickUp(state.soundEnabled)
                _uiState.update {
                    it.copy(
                        trayPieces = newTray,
                        holdPiece = old0,
                        selectedTrayIndex = 0
                    )
                }
            }
        }
        persistActiveMatch()
    }

    // Power-Ups
    fun activatePowerUp(type: PowerUpType) {
        val state = _uiState.value
        if (state.isClearingAnimation || state.activePowerUpAnim != null || state.isGameOver || state.isLevelComplete) return
        val count = state.powerUps[type] ?: 0

        if (state.activePowerUp == type) {
            cancelPowerUp()
            return
        }
        if (count <= 0) return

        if (type == PowerUpType.REROLL) {
            if (!repository.consumePowerUp(PowerUpType.REROLL)) return
            val reduced = state.animationLevel == AnimationLevel.REDUCED
            val impactMs = if (reduced) 420L else 720L
            val durationMs = if (reduced) 980L else 1650L
            val animEvent = PowerUpAnimEvent(
                type = PowerUpType.REROLL,
                targetRow = -1,
                targetCol = -1,
                boardRows = state.board.size.coerceAtLeast(1),
                boardCols = (state.board.firstOrNull()?.size ?: 8).coerceAtLeast(1),
                impactMs = impactMs,
                durationMs = durationMs
            )
            soundEffects.playPickUp(state.soundEnabled)
            _uiState.update {
                it.copy(
                    selectedTrayIndex = null,
                    draggedPieceIndex = null,
                    activePowerUp = null,
                    activePowerUpAnim = animEvent,
                    isClearingAnimation = true
                )
            }
            viewModelScope.launch {
                delay(impactMs)
                val current = _uiState.value
                val levelId = (current.gameMode as? GameMode.Adventure)?.levelId
                val fresh = ShapeDefinitions.generateThreePieces(difficulty = current.difficultyMode, levelId = levelId)
                soundEffects.playRotate(current.soundEnabled, current.hapticEnabled)
                _uiState.update {
                    it.copy(
                        trayPieces = fresh,
                        spellDuelEventId = it.spellDuelEventId + 1
                    )
                }
                refreshLocalSnapshot()
                persistActiveMatch()
                emitToast("¡Nuevas piezas mágicas!")
                delay((durationMs - impactMs).coerceAtLeast(120L))
                _uiState.update {
                    if (it.activePowerUpAnim?.id == animEvent.id) {
                        it.copy(activePowerUpAnim = null, isClearingAnimation = false)
                    } else it
                }
            }
        } else {
            soundEffects.playPickUp(state.soundEnabled)
            _uiState.update {
                it.copy(
                    activePowerUp = type,
                    selectedTrayIndex = null,
                    draggedPieceIndex = null,
                    previewRow = null,
                    previewCol = null
                )
            }
        }
    }

    fun cancelPowerUp() {
        _uiState.update { it.copy(activePowerUp = null) }
    }

    private fun applyTargetedPowerUp(type: PowerUpType, row: Int, col: Int) {
        val state = _uiState.value
        if (state.isClearingAnimation || state.activePowerUpAnim != null) return

        val outcome: LineClearOutcome = when (type) {
            PowerUpType.HAMMER -> BoardLogic.applyHammer(state.board, row, col)
            PowerUpType.BOMB -> BoardLogic.applyBomb(state.board, row, col)
            PowerUpType.ROW_RAY -> BoardLogic.applyRowRay(state.board, row)
            PowerUpType.REROLL -> return
        }
        if (outcome.affectedCoords.isEmpty()) {
            _uiState.update { it.copy(activePowerUp = null) }
            return
        }
        if (!repository.consumePowerUp(type)) {
            _uiState.update { it.copy(activePowerUp = null) }
            return
        }

        val reduced = state.animationLevel == AnimationLevel.REDUCED
        val (impactMs, durationMs, shakeStrength) = when (type) {
            PowerUpType.BOMB -> Triple(
                if (reduced) 540L else 1100L,
                if (reduced) 1150L else 2100L,
                1.65f
            )
            PowerUpType.ROW_RAY -> Triple(
                if (reduced) 300L else 520L,
                if (reduced) 960L else 1650L,
                1.25f
            )
            PowerUpType.HAMMER -> Triple(
                if (reduced) 380L else 720L,
                if (reduced) 940L else 1600L,
                1.35f
            )
            PowerUpType.REROLL -> Triple(420L, 980L, 0.3f)
        }

        val rows = state.board.size.coerceAtLeast(1)
        val cols = (state.board.firstOrNull()?.size ?: 8).coerceAtLeast(1)
        val animEvent = PowerUpAnimEvent(
            type = type,
            targetRow = row,
            targetCol = col,
            affectedCoords = outcome.affectedCoords,
            boardRows = rows,
            boardCols = cols,
            impactMs = impactMs,
            durationMs = durationMs
        )

        // Subtle launch whistle / anticipation cue
        soundEffects.playPickUp(state.soundEnabled)
        _uiState.update {
            it.copy(
                activePowerUp = null,
                activePowerUpAnim = animEvent,
                isClearingAnimation = true,
                previewRow = null,
                previewCol = null
            )
        }

        viewModelScope.launch {
            // Wait until projectile/hammer/charge reaches the impact moment
            delay(impactMs)

            val snapState = _uiState.value
            when (type) {
                PowerUpType.HAMMER -> soundEffects.playHammer(snapState.soundEnabled, snapState.hapticEnabled)
                PowerUpType.BOMB -> soundEffects.playBomb(snapState.soundEnabled, snapState.hapticEnabled)
                PowerUpType.ROW_RAY -> soundEffects.playRowRay(snapState.soundEnabled, snapState.hapticEnabled)
                PowerUpType.REROLL -> {}
            }

            val coinsGain = outcome.coinsCollected * 15
            if (coinsGain > 0) {
                repository.addCoins(coinsGain)
                soundEffects.playCoin(snapState.soundEnabled, snapState.hapticEnabled)
            }
            if (outcome.iceBroken > 0) {
                repository.addIceBroken(outcome.iceBroken)
                soundEffects.playIceCrack(snapState.soundEnabled, snapState.hapticEnabled)
            }
            if (outcome.bombsDefused > 0) repository.addBombsDefused(outcome.bombsDefused)

            val goalGem = snapState.levelConfig?.gemGoal?.first
            val gemsDelta = if (goalGem != null) outcome.gemCountsCleared[goalGem] ?: 0 else 0
            if (gemsDelta > 0) repository.addGemsCollected(gemsDelta)

            if (snapState.particlesEnabled) {
                spawnParticlesAtCoords(outcome.affectedCoords, rows, cols)
            }

            val pts = outcome.affectedCoords.size * 25
            val newScore = snapState.score + pts
            _uiState.update {
                it.copy(
                    board = outcome.board,
                    score = newScore,
                    gemGoalCollected = it.gemGoalCollected + gemsDelta,
                    spellDuelEventId = it.spellDuelEventId + 1,
                    boardShakeEventId = it.boardShakeEventId + 1,
                    boardShakeIntensity = shakeStrength
                )
            }
            refreshLocalSnapshot()
            persistActiveMatch()

            // Let explosion/beam/shockwave play out cleanly before unlocking input
            delay((durationMs - impactMs).coerceAtLeast(120L))
            _uiState.update {
                if (it.activePowerUpAnim?.id == animEvent.id) {
                    it.copy(activePowerUpAnim = null, isClearingAnimation = false)
                } else it
            }

            val lvl = _uiState.value.levelConfig
            if (lvl != null && newScore >= lvl.targetScore) {
                val gemGoalOk = lvl.gemGoal == null || (_uiState.value.gemGoalCollected >= lvl.gemGoal.second)
                if (gemGoalOk) {
                    triggerVictory(lvl, newScore)
                }
            }
        }
    }

    // Drag & Placement
    fun setDragging(index: Int?, row: Int? = null, col: Int? = null) {
        val state = _uiState.value
        if (state.isClearingAnimation || state.isGameOver || state.isLevelComplete || state.activePowerUp != null) return

        if (index != null && state.draggedPieceIndex != index) {
            soundEffects.playPickUp(state.soundEnabled)
        }

        if (index == null || row == null || col == null) {
            _uiState.update { it.copy(draggedPieceIndex = index, previewRow = null, previewCol = null) }
            return
        }

        val piece = state.trayPieces.getOrNull(index)
        val isValid = piece != null && BoardLogic.canPlace(state.board, piece, row, col)
        _uiState.update {
            it.copy(
                draggedPieceIndex = index,
                previewRow = if (isValid) row else null,
                previewCol = if (isValid) col else null
            )
        }
    }

    fun selectPiece(index: Int?) {
        val state = _uiState.value
        if (state.isClearingAnimation || state.isGameOver || state.isLevelComplete) return
        val newSelection = if (state.selectedTrayIndex == index) null else index
        if (newSelection != null) soundEffects.playPickUp(state.soundEnabled)
        _uiState.update {
            it.copy(
                selectedTrayIndex = newSelection,
                activePowerUp = null,
                previewRow = null,
                previewCol = null
            )
        }
    }

    fun onBoardCellClick(row: Int, col: Int) {
        val armed = _uiState.value.activePowerUp
        if (armed != null) {
            applyTargetedPowerUp(armed, row, col)
            return
        }
        val selectedIdx = _uiState.value.selectedTrayIndex ?: return
        attemptPlacePiece(selectedIdx, row, col)
    }

    fun attemptPlacePiece(index: Int, targetRow: Int, targetCol: Int) {
        val state = _uiState.value
        if (state.isClearingAnimation || state.isGameOver || state.isLevelComplete) return

        val piece = state.trayPieces.getOrNull(index) ?: return
        if (!BoardLogic.canPlace(state.board, piece, targetRow, targetCol)) {
            _uiState.update {
                it.copy(draggedPieceIndex = null, selectedTrayIndex = null, previewRow = null, previewCol = null)
            }
            return
        }

        // Complete Level 1 tutorial automatically after first successful move
        if (state.showTutorialGuide) {
            repository.setTutorialCompleted()
        }

        viewModelScope.launch {
            val newBoard = BoardLogic.placePiece(state.board, piece, targetRow, targetCol)
            var currentScore = state.score
            val newTray = state.trayPieces.toMutableList()
            newTray[index] = null
            val remainingMoves = state.movesLeft?.let { (it - 1).coerceAtLeast(0) }

            soundEffects.playPlace(state.soundEnabled, state.hapticEnabled)

            _uiState.update {
                it.copy(
                    board = newBoard,
                    trayPieces = newTray,
                    score = currentScore,
                    movesLeft = remainingMoves,
                    draggedPieceIndex = null,
                    selectedTrayIndex = null,
                    previewRow = null,
                    previewCol = null,
                    showTutorialGuide = false,
                    tutorialTargetCoord = null
                )
            }

            val lineResult = lineClearViewModel.processBoardLines(newBoard)
            var collectedGemsNow = _uiState.value.gemGoalCollected

            if (lineResult.totalLines > 0) {
                val animDelay = when (state.animationLevel) {
                    AnimationLevel.FULL -> 280L
                    AnimationLevel.BALANCED -> 190L
                    AnimationLevel.REDUCED -> 100L
                }
                _uiState.update { it.copy(isClearingAnimation = true) }
                val markedBoard = BoardLogic.markLinesClearing(newBoard, lineResult.fullRows, lineResult.fullCols)
                _uiState.update { it.copy(board = markedBoard) }

                val multipliedPoints = (lineResult.pointsAwarded * state.difficultyMode.scoreMultiplier).roundToInt()
                currentScore += multipliedPoints

                repository.addLinesCleared(lineResult.totalLines)
                repository.recordComboStreak(lineResult.newStreak)

                if (lineResult.multiplier > 1) {
                    backgroundMusic.duckTemporarily(650L)
                    soundEffects.playCombo(lineResult.multiplier, state.soundEnabled, state.hapticEnabled)
                    repository.addCoins(lineResult.multiplier * 4)
                } else {
                    soundEffects.playLineClear(state.soundEnabled, state.hapticEnabled)
                }

                if (state.particlesEnabled) {
                    spawnParticles(lineResult.fullRows, lineResult.fullCols, newBoard.size, newBoard.firstOrNull()?.size ?: 8)
                }

                delay(animDelay)

                val detailed = BoardLogic.clearLinesDetailed(newBoard, lineResult.fullRows, lineResult.fullCols)
                if (detailed.coinsCollected > 0) {
                    repository.addCoins(detailed.coinsCollected * 15)
                    soundEffects.playCoin(state.soundEnabled, state.hapticEnabled)
                }
                if (detailed.iceBroken > 0) {
                    repository.addIceBroken(detailed.iceBroken)
                    soundEffects.playIceCrack(state.soundEnabled, state.hapticEnabled)
                }
                if (detailed.bombsDefused > 0) {
                    repository.addBombsDefused(detailed.bombsDefused)
                }
                val goalGem = state.levelConfig?.gemGoal?.first
                if (goalGem != null) {
                    val delta = detailed.gemCountsCleared[goalGem] ?: 0
                    if (delta > 0) {
                        collectedGemsNow += delta
                        repository.addGemsCollected(delta)
                    }
                }

                val boostedFeedback = lineResult.feedback?.copy(bonusPoints = multipliedPoints)
                _uiState.update {
                    it.copy(
                        board = detailed.board,
                        score = currentScore,
                        gemGoalCollected = collectedGemsNow,
                        comboStreak = lineResult.newStreak,
                        lastComboFeedback = boostedFeedback,
                        isClearingAnimation = false,
                        spellDuelEventId = it.spellDuelEventId + 1
                    )
                }
                refreshLocalSnapshot()
            } else {
                _uiState.update { it.copy(comboStreak = 0, lastComboFeedback = null) }
            }

            // Tick countdown bombs after lines clear (so clearing a bomb's line saves the player!)
            val tickResult = BoardLogic.tickCountdownBombs(_uiState.value.board)
            _uiState.update { it.copy(board = tickResult.board) }
            if (tickResult.explodedCount > 0) {
                triggerDefeat(reason = "¡La bomba mágica explotó!")
                return@launch
            }

            if (state.gameMode is GameMode.Classic) {
                if (repository.saveClassicHighScore(currentScore)) {
                    _uiState.update { it.copy(highScore = currentScore, classicHighScore = currentScore) }
                    refreshLocalSnapshot()
                    autoSyncIfEnabled()
                }
            } else if (state.gameMode is GameMode.Adventure && currentScore > 0) {
                val lvlId = state.gameMode.levelId
                if (currentScore > _uiState.value.highScore) {
                    repository.saveLevelScore(lvlId, currentScore)
                    _uiState.update { it.copy(highScore = currentScore) }
                    refreshLocalSnapshot()
                }
            }

            var activeTray = _uiState.value.trayPieces
            if (activeTray.all { it == null }) {
                val activeLevelId = (state.gameMode as? GameMode.Adventure)?.levelId
                activeTray = ShapeDefinitions.generateThreePieces(
                    difficulty = _uiState.value.difficultyMode,
                    levelId = activeLevelId
                )
                _uiState.update { it.copy(trayPieces = activeTray) }
            }

            val availablePieces = activeTray.filterNotNull()
            val currentLevel = state.levelConfig
            if (currentLevel != null) {
                val gemGoalMet = currentLevel.gemGoal == null || collectedGemsNow >= currentLevel.gemGoal.second
                if (currentScore >= currentLevel.targetScore && gemGoalMet) {
                    triggerVictory(currentLevel, currentScore)
                    return@launch
                } else if (remainingMoves != null && remainingMoves <= 0) {
                    triggerDefeat(reason = "¡Se agotaron los movimientos!")
                    return@launch
                }
            }

            val currentBoard = _uiState.value.board
            if (!BoardLogic.canAnyPieceBePlaced(currentBoard, availablePieces)) {
                triggerDefeat(reason = "No caben más piezas en el tablero")
            } else {
                persistActiveMatch()
            }
        }
    }

    private suspend fun triggerVictory(level: LevelConfig, finalScore: Int) {
        delay(380)
        repository.clearActiveMatch()
        val stars = when {
            finalScore >= level.star3Score -> 3
            finalScore >= level.star2Score -> 2
            else -> 1
        }
        val mode = _uiState.value.gameMode
        val coinReward = if (mode is GameMode.DailyChallenge) {
            repository.recordDailyChallengeComplete(mode.epochDay, finalScore)
        } else {
            val base = 25 + stars * 15
            repository.addCoins(base)
            repository.saveLevelScore(level.levelId, finalScore)
            repository.saveLevelStars(level.levelId, stars)
            repository.unlockNextLevel(level.levelId)
            base
        }
        refreshLocalSnapshot()
        if (mode is GameMode.Adventure) {
            autoSyncIfEnabled(level.levelId, finalScore, stars)
        } else {
            autoSyncIfEnabled()
        }
        backgroundMusic.duckTemporarily(1800L)
        soundEffects.playLevelWin(_uiState.value.soundEnabled, _uiState.value.hapticEnabled)
        _uiState.update {
            it.copy(
                isLevelComplete = true,
                roundOutcome = RoundOutcome.VICTORY,
                starsEarned = stars,
                lastEarnedCoins = coinReward,
                hasSavedMatch = false
            )
        }
        updateMusicMoodForState()
    }

    private suspend fun triggerDefeat(reason: String) {
        delay(240)
        repository.clearActiveMatch()
        val score = _uiState.value.score
        val consolation = if (score >= 400) 15 else 5
        repository.addCoins(consolation)
        refreshLocalSnapshot()
        autoSyncIfEnabled()
        backgroundMusic.duckTemporarily(1400L)
        soundEffects.playGameOver(_uiState.value.soundEnabled, _uiState.value.hapticEnabled)
        _uiState.update {
            it.copy(
                isGameOver = true,
                roundOutcome = RoundOutcome.DEFEAT,
                lastDefeatReason = reason,
                lastEarnedCoins = consolation,
                hasSavedMatch = false
            )
        }
        updateMusicMoodForState()
    }

    // Meta actions: Daily, Missions, Cosmetics, Shop, Leaderboard Sort
    fun claimDailyReward() {
        val tier = repository.claimDailyReward() ?: return
        soundEffects.playLevelWin(_uiState.value.soundEnabled, _uiState.value.hapticEnabled)
        refreshLocalSnapshot()
        val bonusText = tier.bonusPowerUp?.let { " + ${tier.bonusCount} ${it.label}" } ?: ""
        emitToast("¡+${tier.coins} monedas$bonusText!")
    }

    fun claimMission(missionId: String) {
        val reward = repository.claimMission(missionId)
        if (reward > 0) {
            soundEffects.playCoin(_uiState.value.soundEnabled, _uiState.value.hapticEnabled)
            refreshLocalSnapshot()
            emitToast("¡Misión completada! +$reward monedas")
        }
    }

    fun selectOrUnlockBlockStyle(style: BlockStyle) {
        if (repository.unlockOrSelectBlockStyle(style)) {
            soundEffects.playCoin(_uiState.value.soundEnabled, _uiState.value.hapticEnabled)
            refreshLocalSnapshot()
            emitToast("Bloques: ${style.label}")
        }
    }

    fun selectOrUnlockCharacterSkin(skin: CharacterSkin) {
        if (repository.unlockOrSelectCharacterSkin(skin)) {
            soundEffects.playCoin(_uiState.value.soundEnabled, _uiState.value.hapticEnabled)
            refreshLocalSnapshot()
            emitToast("Apariencia: ${skin.label}")
        } else if (skin.coinCost > 0) {
            emitToast("Necesitas ${skin.coinCost} monedas")
        }
    }

    fun selectOrUnlockBoardTheme(theme: BoardTheme) {
        val wasUnlocked = theme.name in _uiState.value.unlockedRealms || theme.coinCost == 0
        if (repository.unlockOrSelectRealm(theme)) {
            soundEffects.playCoin(_uiState.value.soundEnabled, _uiState.value.hapticEnabled)
            backgroundMusic.setRealmPitch(theme.musicPitch)
            refreshLocalSnapshot()
            emitToast(
                if (wasUnlocked) "Escenario: ${theme.label}"
                else "¡Desbloqueaste ${theme.label}!"
            )
        } else {
            emitToast("Necesitas ${theme.coinCost} monedas para ${theme.label}")
        }
    }

    fun buyPowerUp(type: PowerUpType) {
        if (repository.buyPowerUp(type)) {
            soundEffects.playCoin(_uiState.value.soundEnabled, _uiState.value.hapticEnabled)
            refreshLocalSnapshot()
            emitToast("+1 ${type.label}")
        }
    }

    fun setLeaderboardSort(sort: LeaderboardSort) {
        soundEffects.playButtonTap(_uiState.value.soundEnabled)
        _uiState.update { it.copy(leaderboardSort = sort) }
    }

    // Particles
    private fun spawnParticles(fullRows: List<Int>, fullCols: List<Int>, rows: Int, cols: Int) {
        val coords = mutableListOf<Pair<Int, Int>>()
        for (r in fullRows) for (c in 0 until cols) coords.add(r to c)
        for (c in fullCols) for (r in 0 until rows) coords.add(r to c)
        spawnParticlesAtCoords(coords, rows, cols)
    }

    private fun spawnParticlesAtCoords(coords: List<Pair<Int, Int>>, rows: Int, cols: Int) {
        val newParticles = mutableListOf<Particle>()
        val colors = listOf(RubyPrimary, SapphirePrimary, EmeraldPrimary, TopazPrimary, AmethystPrimary, DiamondPrimary, WoodGoldAccent)
        for ((r, c) in coords) {
            repeat(3) {
                val angle = Random.nextFloat() * 6.28f
                val speed = Random.nextFloat() * 250f + 50f
                newParticles.add(
                    Particle(
                        x = (c + 0.5f) / cols,
                        y = (r + 0.5f) / rows,
                        vx = kotlin.math.cos(angle) * speed,
                        vy = kotlin.math.sin(angle) * speed,
                        color = colors.random(),
                        size = Random.nextFloat() * 12f + 6f
                    )
                )
            }
        }
        val maxParticles = if (_uiState.value.animationLevel == AnimationLevel.FULL) 120 else 64
        _uiState.update { it.copy(particles = newParticles.take(maxParticles)) }
        viewModelScope.launch {
            delay(650)
            _uiState.update { it.copy(particles = emptyList()) }
        }
    }

    // Settings actions
    fun toggleSound() {
        val next = !_uiState.value.soundEnabled
        repository.setSoundEnabled(next)
        _uiState.update { it.copy(soundEnabled = next) }
    }

    fun toggleMusic() {
        val next = !_uiState.value.musicEnabled
        repository.setMusicEnabled(next)
        _uiState.update { it.copy(musicEnabled = next) }
        backgroundMusic.updateSettings(enabled = next, volume = _uiState.value.musicVolume)
    }

    fun setMusicVolume(volume: Float) {
        val clamped = volume.coerceIn(0f, 1f)
        repository.setMusicVolume(clamped)
        _uiState.update { it.copy(musicVolume = clamped) }
        backgroundMusic.updateSettings(enabled = _uiState.value.musicEnabled, volume = clamped)
    }

    fun toggleHaptic() {
        val next = !_uiState.value.hapticEnabled
        repository.setHapticEnabled(next)
        _uiState.update { it.copy(hapticEnabled = next) }
    }

    fun setDifficultyMode(mode: DifficultyMode) {
        repository.setDifficultyMode(mode)
        _uiState.update { it.copy(difficultyMode = mode) }
        autoSyncIfEnabled()
    }

    fun setBoardTheme(theme: BoardTheme) {
        selectOrUnlockBoardTheme(theme)
    }

    fun toggleGhostPreview() {
        val next = !_uiState.value.showGhostPreview
        repository.setGhostPreviewEnabled(next)
        _uiState.update { it.copy(showGhostPreview = next) }
    }

    fun toggleGridCoords() {
        val next = !_uiState.value.showGridCoords
        repository.setGridCoordsEnabled(next)
        _uiState.update { it.copy(showGridCoords = next) }
    }

    fun toggleParticles() {
        val next = !_uiState.value.particlesEnabled
        repository.setParticlesEnabled(next)
        _uiState.update { it.copy(particlesEnabled = next) }
    }

    fun setAnimationLevel(level: AnimationLevel) {
        repository.setAnimationLevel(level)
        _uiState.update { it.copy(animationLevel = level) }
    }

    fun toggleCloudLeaderboardPublic() {
        val next = !_uiState.value.cloudLeaderboardPublic
        repository.setCloudLeaderboardPublic(next)
        _uiState.update { it.copy(cloudLeaderboardPublic = next) }
        autoSyncIfEnabled()
    }

    fun toggleAutoCloudSync() {
        val next = !_uiState.value.autoCloudSync
        repository.setAutoCloudSyncEnabled(next)
        _uiState.update { it.copy(autoCloudSync = next) }
    }

    fun rerollPlayerAlias() {
        val newAlias = repository.rerollPlayerAlias()
        _uiState.update { it.copy(playerAlias = newAlias) }
        refreshLocalSnapshot()
        autoSyncIfEnabled()
    }

    fun resetProgress() {
        repository.resetProgressOnly()
        refreshLocalSnapshot()
        _uiState.update { it.copy(highScore = 0, classicHighScore = 0, hasSavedMatch = false) }
        autoSyncIfEnabled()
    }

    fun deleteCloudDataAndReset(onFinished: (success: Boolean, message: String) -> Unit) {
        detachCloudListenersBeforeSignOut()
        viewModelScope.launch {
            val repo = cloudRepository
            val cloudResult = if (repo != null) repo.deleteAllUserCloudData() else Result.success(Unit)
            repository.resetProgressOnly()
            refreshLocalSnapshot()
            _uiState.update {
                it.copy(
                    highScore = 0,
                    classicHighScore = 0,
                    hasSavedMatch = false,
                    cloudSyncStatus = CloudSyncStatus.SignedOut,
                    recordsState = RecordsUiState.Success(emptyList())
                )
            }
            if (cloudResult.isSuccess) {
                onFinished(true, "Tus datos locales y en la nube fueron eliminados.")
            } else {
                val err = cloudResult.exceptionOrNull()?.localizedMessage ?: "No se pudo completar el borrado en la nube."
                onFinished(false, "Progreso local borrado. Error en la nube: $err")
            }
        }
    }

    fun redeemGiftCode(rawCode: String) {
        if (_uiState.value.isRedeemingGiftCode) return
        val repo = giftCodeRepository
        if (repo == null) {
            _uiState.update {
                it.copy(
                    giftCodeFeedback = "Servicio de Firebase no disponible en este momento.",
                    giftCodeSuccess = false
                )
            }
            return
        }
        _uiState.update { it.copy(isRedeemingGiftCode = true, giftCodeFeedback = null, giftCodeSuccess = false) }
        viewModelScope.launch {
            when (val result = repo.redeemCode(rawCode)) {
                is GiftCodeRedeemResult.Success -> {
                    val reward = result.reward
                    repository.applyGiftCodeReward(reward)
                    refreshLocalSnapshot()
                    soundEffects.playCoin(_uiState.value.soundEnabled, _uiState.value.hapticEnabled)
                    soundEffects.playLevelWin(_uiState.value.soundEnabled, _uiState.value.hapticEnabled)
                    autoSyncIfEnabled()
                    val summary = buildString {
                        append("¡Canjeado! ")
                        append(reward.rewardLabel)
                        if (reward.rewardCoins > 0) append(" (+${reward.rewardCoins} monedas)")
                    }
                    _uiState.update {
                        it.copy(
                            isRedeemingGiftCode = false,
                            giftCodeFeedback = summary,
                            giftCodeSuccess = true,
                            pendingGiftCelebration = reward
                        )
                    }
                    emitToast(summary)
                }
                is GiftCodeRedeemResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isRedeemingGiftCode = false,
                            giftCodeFeedback = result.message,
                            giftCodeSuccess = false
                        )
                    }
                }
            }
        }
    }

    fun clearGiftCodeFeedback() {
        _uiState.update { it.copy(giftCodeFeedback = null, giftCodeSuccess = false) }
    }

    fun dismissGiftCelebration() {
        _uiState.update {
            it.copy(
                pendingGiftCelebration = null,
                giftCodeFeedback = null,
                giftCodeSuccess = false
            )
        }
    }

    fun playGiftSfx(cue: String) {
        val sound = _uiState.value.soundEnabled
        val haptic = _uiState.value.hapticEnabled
        when (cue) {
            "wizard_enter" -> soundEffects.playRotate(sound, haptic)
            "tap_1" -> soundEffects.playPlace(sound, haptic)
            "tap_2" -> soundEffects.playIceCrack(sound, haptic)
            "tap_3" -> soundEffects.playHammer(sound, haptic)
            "chest_open" -> {
                soundEffects.playBomb(sound, haptic)
                soundEffects.playLevelWin(sound, haptic)
            }
            "coins" -> soundEffects.playCoin(sound, haptic)
            "powerups" -> soundEffects.playRowRay(sound, haptic)
            "realms" -> soundEffects.playCombo(3, sound, haptic)
            "blocks" -> soundEffects.playPickUp(sound)
            "skins" -> soundEffects.playCombo(2, sound, haptic)
            "levels" -> soundEffects.playLevelWin(sound, haptic)
            "summary" -> soundEffects.playLevelWin(sound, haptic)
            else -> soundEffects.playButtonTap(sound)
        }
    }

    fun clearComboBanner() {
        _uiState.update { it.copy(lastComboFeedback = null) }
    }

    override fun onCleared() {
        super.onCleared()
        leaderboardJob?.cancel()
        backgroundMusic.release()
        soundEffects.release()
    }
}

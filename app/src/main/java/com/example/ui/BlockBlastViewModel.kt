package com.example.ui

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CloudLeaderboardRepository
import com.example.data.GameRepository
import com.example.engine.AdventureLevels
import com.example.engine.BoardLogic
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
    val score: Int = 0,
    val highScore: Int = 0,
    val comboStreak: Int = 0,
    val lastComboFeedback: ComboFeedback? = null,
    val movesLeft: Int? = null,
    val levelConfig: LevelConfig? = null,
    val isGameOver: Boolean = false,
    val isLevelComplete: Boolean = false,
    val starsEarned: Int = 0,
    val isPaused: Boolean = false,
    val selectedTrayIndex: Int? = null,
    val draggedPieceIndex: Int? = null,
    val previewRow: Int? = null,
    val previewCol: Int? = null,
    val isClearingAnimation: Boolean = false,
    val particles: List<Particle> = emptyList(),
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
    val recordsState: RecordsUiState = RecordsUiState.Loading
) {
    val totalAdventureScore: Int get() = levelScoresMap.values.sum()
    val bestLevelScore: Int get() = levelScoresMap.values.maxOrNull() ?: 0
    val completedLevelsCount: Int get() = levelStarsMap.count { it.value > 0 }
}

class BlockBlastViewModel @JvmOverloads constructor(
    application: Application
) : AndroidViewModel(application) {

    private val repository = GameRepository(application)
    private val soundEffects = SoundEffects(application)
    private val backgroundMusic = BackgroundMusicPlayer(application)
    val lineClearViewModel = LineClearViewModel()

    private val cloudRepository: CloudLeaderboardRepository? = try {
        CloudLeaderboardRepository(application)
    } catch (e: Exception) {
        Log.w("BlockBlastVM", "Cloud repository unavailable: ${e.message}")
        null
    }

    private var leaderboardJob: Job? = null
    private var activeCloudUid: String? = null

    private val _uiState = MutableStateFlow(buildInitialState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    init {
        val snap = _uiState.value
        backgroundMusic.updateSettings(enabled = snap.musicEnabled, volume = snap.musicVolume)
        updateMusicMoodForState()
    }

    private fun buildInitialState(): GameUiState {
        val snap = repository.getSnapshot()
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
                lastCloudSyncEpochMs = snap.lastCloudSyncEpochMs
            )
        }
    }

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
            _uiState.update {
                it.copy(recordsState = RecordsUiState.Error("Servicio de nube no disponible."))
            }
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
                .collect { state ->
                    _uiState.update { it.copy(recordsState = state) }
                }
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
            // 1. Pull higher cloud backup if present so progress never regresses across devices
            val progressResult = cloud.fetchUserProgress()
            val levelsResult = cloud.fetchLevelRecords()
            if (progressResult.isSuccess) {
                repository.mergeFromCloud(
                    progress = progressResult.getOrNull(),
                    levelRecords = levelsResult.getOrNull().orEmpty()
                )
                refreshLocalSnapshot()
            }

            // 2. Push merged local vault summary to Firestore (/users/{uid} & /leaderboard/{uid})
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

    fun navigateTo(screen: Screen) {
        if (screen == Screen.RECORDS || screen == Screen.SETTINGS) {
            refreshLocalSnapshot()
        }
        _uiState.update { it.copy(currentScreen = screen) }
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

    fun startClassicGame() {
        val diff = repository.getDifficultyMode()
        val board = BoardLogic.createInitialBoard(rows = 8, cols = 8)
        val pieces = ShapeDefinitions.generateThreePieces(difficulty = diff, levelId = null)
        val highScore = repository.getClassicHighScore()
        repository.incrementGamesPlayed()
        refreshLocalSnapshot()
        lineClearViewModel.resetScoreAndStreak()

        _uiState.update {
            it.copy(
                currentScreen = Screen.GAMEPLAY,
                gameMode = GameMode.Classic,
                board = board,
                trayPieces = pieces,
                score = 0,
                highScore = highScore,
                comboStreak = 0,
                lastComboFeedback = null,
                movesLeft = null,
                levelConfig = null,
                isGameOver = false,
                isLevelComplete = false,
                starsEarned = 0,
                isPaused = false,
                draggedPieceIndex = null,
                selectedTrayIndex = null,
                previewRow = null,
                previewCol = null,
                particles = emptyList()
            )
        }
        updateMusicMoodForState()
    }

    fun startAdventureLevel(levelId: Int) {
        val diff = repository.getDifficultyMode()
        val level = AdventureLevels.getLevel(levelId)
        val board = BoardLogic.createInitialBoard(
            rows = level.rows,
            cols = level.cols,
            obstacles = level.initialObstacles,
            gems = level.initialGems
        )
        val pieces = ShapeDefinitions.generateThreePieces(difficulty = diff, levelId = level.levelId)
        val levelHighScore = repository.getLevelHighScore(level.levelId)
        repository.incrementGamesPlayed()
        refreshLocalSnapshot()
        lineClearViewModel.resetScoreAndStreak()

        _uiState.update {
            it.copy(
                currentScreen = Screen.GAMEPLAY,
                gameMode = GameMode.Adventure(level.levelId),
                board = board,
                trayPieces = pieces,
                score = 0,
                highScore = levelHighScore,
                comboStreak = 0,
                lastComboFeedback = null,
                movesLeft = level.maxMoves,
                levelConfig = level,
                isGameOver = false,
                isLevelComplete = false,
                starsEarned = 0,
                isPaused = false,
                draggedPieceIndex = null,
                selectedTrayIndex = null,
                previewRow = null,
                previewCol = null,
                particles = emptyList()
            )
        }
        updateMusicMoodForState()
    }

    fun restartCurrentGame() {
        when (val mode = _uiState.value.gameMode) {
            is GameMode.Classic -> startClassicGame()
            is GameMode.Adventure -> startAdventureLevel(mode.levelId)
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

    fun setDragging(index: Int?, row: Int? = null, col: Int? = null) {
        val state = _uiState.value
        if (state.isClearingAnimation || state.isGameOver || state.isLevelComplete) return

        if (index != null && state.draggedPieceIndex != index) {
            soundEffects.playPickUp(state.soundEnabled)
        }

        if (index == null || row == null || col == null) {
            _uiState.update {
                it.copy(
                    draggedPieceIndex = index,
                    previewRow = null,
                    previewCol = null
                )
            }
            return
        }

        val piece = state.trayPieces.getOrNull(index)
        val isValid = if (piece != null) {
            BoardLogic.canPlace(state.board, piece, row, col)
        } else false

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
        if (newSelection != null) {
            soundEffects.playPickUp(state.soundEnabled)
        }
        _uiState.update {
            it.copy(
                selectedTrayIndex = newSelection,
                previewRow = null,
                previewCol = null
            )
        }
    }

    fun onBoardCellClick(row: Int, col: Int) {
        val selectedIdx = _uiState.value.selectedTrayIndex ?: return
        attemptPlacePiece(selectedIdx, row, col)
    }

    fun attemptPlacePiece(index: Int, targetRow: Int, targetCol: Int) {
        val state = _uiState.value
        if (state.isClearingAnimation || state.isGameOver || state.isLevelComplete) return

        val piece = state.trayPieces.getOrNull(index) ?: return
        if (!BoardLogic.canPlace(state.board, piece, targetRow, targetCol)) {
            _uiState.update {
                it.copy(
                    draggedPieceIndex = null,
                    selectedTrayIndex = null,
                    previewRow = null,
                    previewCol = null
                )
            }
            return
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
                    previewCol = null
                )
            }

            val lineResult = lineClearViewModel.processBoardLines(newBoard)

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
                } else {
                    soundEffects.playLineClear(state.soundEnabled, state.hapticEnabled)
                }

                if (state.particlesEnabled) {
                    spawnParticles(
                        lineResult.fullRows,
                        lineResult.fullCols,
                        newBoard.size,
                        newBoard.firstOrNull()?.size ?: 8
                    )
                }

                delay(animDelay)

                val cleanedBoard = BoardLogic.clearLines(newBoard, lineResult.fullRows, lineResult.fullCols)
                val boostedFeedback = lineResult.feedback?.copy(bonusPoints = multipliedPoints)
                _uiState.update {
                    it.copy(
                        board = cleanedBoard,
                        score = currentScore,
                        comboStreak = lineResult.newStreak,
                        lastComboFeedback = boostedFeedback,
                        isClearingAnimation = false,
                        spellDuelEventId = it.spellDuelEventId + 1
                    )
                }
                refreshLocalSnapshot()
            } else {
                _uiState.update {
                    it.copy(
                        comboStreak = 0,
                        lastComboFeedback = null
                    )
                }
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
                if (currentScore >= currentLevel.targetScore) {
                    delay(450)
                    val stars = when {
                        currentScore >= currentLevel.star3Score -> 3
                        currentScore >= currentLevel.star2Score -> 2
                        else -> 1
                    }
                    repository.saveLevelScore(currentLevel.levelId, currentScore)
                    repository.saveLevelStars(currentLevel.levelId, stars)
                    repository.unlockNextLevel(currentLevel.levelId)
                    refreshLocalSnapshot()
                    autoSyncIfEnabled(currentLevel.levelId, currentScore, stars)

                    backgroundMusic.duckTemporarily(1500L)
                    soundEffects.playLevelWin(state.soundEnabled, state.hapticEnabled)

                    _uiState.update {
                        it.copy(
                            isLevelComplete = true,
                            starsEarned = stars
                        )
                    }
                    updateMusicMoodForState()
                    return@launch
                } else if (remainingMoves != null && remainingMoves <= 0) {
                    delay(280)
                    autoSyncIfEnabled()
                    backgroundMusic.duckTemporarily(1300L)
                    soundEffects.playGameOver(state.soundEnabled, state.hapticEnabled)
                    _uiState.update { it.copy(isGameOver = true) }
                    updateMusicMoodForState()
                    return@launch
                }
            }

            val currentBoard = _uiState.value.board
            if (!BoardLogic.canAnyPieceBePlaced(currentBoard, availablePieces)) {
                autoSyncIfEnabled()
                backgroundMusic.duckTemporarily(1300L)
                soundEffects.playGameOver(state.soundEnabled, state.hapticEnabled)
                _uiState.update { it.copy(isGameOver = true) }
                updateMusicMoodForState()
            }
        }
    }

    private fun spawnParticles(fullRows: List<Int>, fullCols: List<Int>, rows: Int, cols: Int) {
        val newParticles = mutableListOf<Particle>()
        val colors = listOf(RubyPrimary, SapphirePrimary, EmeraldPrimary, TopazPrimary, AmethystPrimary, DiamondPrimary, WoodGoldAccent)

        for (r in fullRows) {
            for (c in 0 until cols) {
                for (p in 0..3) {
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
        }

        for (c in fullCols) {
            for (r in 0 until rows) {
                for (p in 0..3) {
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
        repository.setBoardTheme(theme)
        _uiState.update { it.copy(boardTheme = theme) }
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
        _uiState.update { it.copy(highScore = 0, classicHighScore = 0) }
        autoSyncIfEnabled()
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

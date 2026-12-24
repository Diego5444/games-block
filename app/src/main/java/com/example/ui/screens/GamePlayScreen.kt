package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.engine.BoardLogic
import com.example.model.BlockPiece
import com.example.model.GameMode
import com.example.model.Screen
import com.example.ui.BlixoraViewModel
import com.example.ui.components.*
import com.example.ui.theme.*
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun GamePlayScreen(
    viewModel: BlixoraViewModel,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsState()
    val density = LocalDensity.current

    var boardOffset by remember { mutableStateOf(Offset.Zero) }
    var boardSize by remember { mutableStateOf(Size.Zero) }
    var boardRows by remember { mutableIntStateOf(8) }
    var boardCols by remember { mutableIntStateOf(8) }

    var overlayOriginInRoot by remember { mutableStateOf(Offset.Zero) }
    var powerUpBarCenterInRoot by remember { mutableStateOf<Offset?>(null) }
    var trayCenterInRoot by remember { mutableStateOf<Offset?>(null) }
    var dragTouchPositionInRoot by remember { mutableStateOf<Offset?>(null) }

    // Damped camera shake driven by power-up impacts
    val shakeProgress = remember { Animatable(1f) }
    LaunchedEffect(state.boardShakeEventId) {
        if (state.boardShakeEventId > 0) {
            shakeProgress.snapTo(0f)
            shakeProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 360, easing = LinearEasing)
            )
        }
    }
    val shakeDecay = (1f - shakeProgress.value).coerceIn(0f, 1f)
    val shakeAmpPx = with(density) { 10.dp.toPx() } * state.boardShakeIntensity * shakeDecay * shakeDecay
    val shakeOffsetX = if (shakeProgress.value < 1f) sin(shakeProgress.value * 44f) * shakeAmpPx else 0f
    val shakeOffsetY = if (shakeProgress.value < 1f) sin(shakeProgress.value * 58f + 1.1f) * shakeAmpPx * 0.72f else 0f

    fun dragBlockCenterInRoot(touchInRoot: Offset): Offset {
        val cellHeight = if (boardRows > 0 && boardSize.height > 0f) {
            boardSize.height / boardRows
        } else {
            with(density) { 40.dp.toPx() }
        }
        val liftPx = (cellHeight * 0.52f).coerceAtMost(with(density) { 26.dp.toPx() })
        return Offset(touchInRoot.x, touchInRoot.y - liftPx)
    }

    fun calculateTargetCell(
        blockCenterInRoot: Offset,
        piece: BlockPiece
    ): Pair<Int?, Int?> {
        if (boardSize.width <= 0f || boardSize.height <= 0f || boardRows <= 0 || boardCols <= 0) {
            return Pair(null, null)
        }
        val cellWidth = boardSize.width / boardCols
        val cellHeight = boardSize.height / boardRows
        val pieceWidthPx = piece.cols * cellWidth
        val pieceHeightPx = piece.rows * cellHeight

        val exactLeftCol = ((blockCenterInRoot.x - pieceWidthPx / 2f) - boardOffset.x) / cellWidth
        val exactTopRow = ((blockCenterInRoot.y - pieceHeightPx / 2f) - boardOffset.y) / cellHeight

        val roundedRow = exactTopRow.roundToInt()
        val roundedCol = exactLeftCol.roundToInt()

        if (exactTopRow < -0.75f || exactTopRow > boardRows - 0.25f ||
            exactLeftCol < -0.75f || exactLeftCol > boardCols - 0.25f
        ) {
            return Pair(null, null)
        }

        if (roundedRow in 0 until boardRows && roundedCol in 0 until boardCols &&
            BoardLogic.canPlace(state.board, piece, roundedRow, roundedCol)
        ) {
            return Pair(roundedRow, roundedCol)
        }

        var bestRow: Int? = null
        var bestCol: Int? = null
        var bestDist = 0.62f

        for (dr in -1..1) {
            for (dc in -1..1) {
                if (dr == 0 && dc == 0) continue
                val candRow = roundedRow + dr
                val candCol = roundedCol + dc
                if (candRow in 0 until boardRows && candCol in 0 until boardCols &&
                    BoardLogic.canPlace(state.board, piece, candRow, candCol)
                ) {
                    val dist = hypot(candRow - exactTopRow, candCol - exactLeftCol)
                    if (dist < bestDist) {
                        bestDist = dist
                        bestRow = candRow
                        bestCol = candCol
                    }
                }
            }
        }
        return Pair(bestRow, bestCol)
    }

    BackHandler {
        if (state.activePowerUp != null) {
            viewModel.cancelPowerUp()
        } else if (!state.isGameOver && !state.isLevelComplete && !state.isPaused) {
            viewModel.pauseGame()
        } else if (state.isPaused) {
            viewModel.resumeGame()
        } else {
            viewModel.navigateTo(Screen.HOME)
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        state.boardTheme.panelBottom,
                        state.boardTheme.boardInner,
                        state.boardTheme.panelBottom
                    )
                )
            )
    ) {
        RealmBackdrop(
            boardTheme = state.boardTheme,
            animationLevel = state.animationLevel
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .onGloballyPositioned { coordinates ->
                    overlayOriginInRoot = coordinates.positionInRoot()
                }
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Top HUD
                TopGameHud(
                    score = state.score,
                    highScore = state.highScore,
                    gameMode = state.gameMode,
                    levelConfig = state.levelConfig,
                    movesLeft = state.movesLeft,
                    comboStreak = state.comboStreak,
                    soundEnabled = state.soundEnabled,
                    musicEnabled = state.musicEnabled,
                    boardTheme = state.boardTheme,
                    animationLevel = state.animationLevel,
                    coins = state.coins,
                    gemGoalCollected = state.gemGoalCollected,
                    onPauseClick = { viewModel.pauseGame() },
                    onSoundToggle = { viewModel.toggleSound() },
                    onMusicToggle = { viewModel.toggleMusic() }
                )

                // Center: Witch/Wizard Duel Stage + Game Board
                val activePiece = (state.draggedPieceIndex ?: state.selectedTrayIndex)?.let {
                    state.trayPieces.getOrNull(it)
                }

                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .fillMaxWidth()
                        .graphicsLayer {
                            translationX = shakeOffsetX
                            translationY = shakeOffsetY
                        },
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    MagicCastleDuelStage(
                        spellDuelEventId = state.spellDuelEventId,
                        animationLevel = state.animationLevel,
                        characterSkin = state.characterSkin,
                        roundOutcome = state.roundOutcome,
                        modifier = Modifier
                            .padding(horizontal = 6.dp)
                            .offset(y = 14.dp)
                            .zIndex(2f)
                    )

                    WoodenBoardView(
                        board = state.board,
                        draggedPiece = activePiece,
                        previewRow = state.previewRow,
                        previewCol = state.previewCol,
                        boardTheme = state.boardTheme,
                        blockStyle = state.blockStyle,
                        activePowerUp = state.activePowerUp,
                        tutorialTargetCoord = if (state.showTutorialGuide) state.tutorialTargetCoord else null,
                        showGhostPreview = state.showGhostPreview,
                        showGridCoords = state.showGridCoords,
                        onCellClick = { r, c -> viewModel.onBoardCellClick(r, c) },
                        onBoardBoundsChanged = { offset, size, rows, cols ->
                            boardOffset = offset
                            boardSize = size
                            boardRows = rows
                            boardCols = cols
                        },
                        modifier = Modifier
                            .padding(vertical = 2.dp)
                            .zIndex(1f)
                    )
                }

                // Active Power-Up Action Bar (Hammer, Bomb 3x3, Row Ray, Reroll)
                PowerUpActionBar(
                    powerUps = state.powerUps,
                    activePowerUp = state.activePowerUp,
                    boardTheme = state.boardTheme,
                    onPowerUpClick = { viewModel.activatePowerUp(it) },
                    onCancelArmed = { viewModel.cancelPowerUp() },
                    modifier = Modifier.onGloballyPositioned { coords ->
                        val pos = coords.positionInRoot()
                        val sz = coords.size
                        powerUpBarCenterInRoot = Offset(
                            pos.x + sz.width * 0.40f,
                            pos.y + sz.height * 0.50f
                        )
                    }
                )

                // Bottom: Piece Tray View (with Hold/Reserva & 90° Rotate!)
                PieceTrayView(
                    trayPieces = state.trayPieces,
                    selectedTrayIndex = state.selectedTrayIndex,
                    activeDragIndex = state.draggedPieceIndex,
                    boardTheme = state.boardTheme,
                    blockStyle = state.blockStyle,
                    holdPiece = state.holdPiece,
                    onHoldSlotClick = { viewModel.onHoldSlotClicked() },
                    onRotatePiece = { idx -> viewModel.rotateTrayPiece(idx) },
                    onPieceSelect = { idx -> viewModel.selectPiece(idx) },
                    onDragStart = { idx, touchPos ->
                        dragTouchPositionInRoot = touchPos
                        val piece = state.trayPieces.getOrNull(idx)
                        if (piece != null) {
                            val center = dragBlockCenterInRoot(touchPos)
                            val (r, c) = calculateTargetCell(center, piece)
                            viewModel.setDragging(idx, r, c)
                        } else {
                            viewModel.setDragging(idx, null, null)
                        }
                    },
                    onDragMove = { idx, touchPos ->
                        dragTouchPositionInRoot = touchPos
                        val piece = state.trayPieces.getOrNull(idx)
                        if (piece != null) {
                            val center = dragBlockCenterInRoot(touchPos)
                            val (r, c) = calculateTargetCell(center, piece)
                            viewModel.setDragging(idx, r, c)
                        }
                    },
                    onDragRelease = { idx, finalTouchPos ->
                        val piece = state.trayPieces.getOrNull(idx)
                        val dropPos = finalTouchPos ?: dragTouchPositionInRoot
                        val (targetRow, targetCol) = if (piece != null && dropPos != null) {
                            calculateTargetCell(dragBlockCenterInRoot(dropPos), piece)
                        } else {
                            Pair(state.previewRow, state.previewCol)
                        }
                        dragTouchPositionInRoot = null
                        if (targetRow != null && targetCol != null) {
                            viewModel.attemptPlacePiece(idx, targetRow, targetCol)
                        } else {
                            viewModel.setDragging(null, null, null)
                        }
                    },
                    modifier = Modifier
                        .padding(bottom = 6.dp)
                        .onGloballyPositioned { coords ->
                            val pos = coords.positionInRoot()
                            val sz = coords.size
                            trayCenterInRoot = Offset(
                                pos.x + sz.width * 0.50f,
                                pos.y + sz.height * 0.48f
                            )
                        }
                )
            }

            // Level 1 interactive guided tutorial tooltip
            if (state.showTutorialGuide && !state.isPaused && !state.isGameOver && !state.isLevelComplete) {
                val tutInf = rememberInfiniteTransition(label = "tut_hand")
                val pulse by tutInf.animateFloat(
                    initialValue = 0.96f,
                    targetValue = 1.04f,
                    animationSpec = infiniteRepeatable(tween(680, easing = FastOutSlowInEasing), RepeatMode.Reverse),
                    label = "tut_scale"
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 148.dp, start = 28.dp, end = 28.dp)
                        .scale(pulse)
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color(0xF02B0E4A))
                        .border(2.dp, BlixoraGoldHighlight, RoundedCornerShape(18.dp))
                        .clickable { viewModel.dismissTutorial() }
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                        .zIndex(50f),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.TouchApp,
                            contentDescription = "Instrucción táctil",
                            tint = BlixoraGoldHighlight,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = "¡Toca las casillas doradas o arrastra la pieza para comenzar!",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black,
                            color = BlixoraGoldBright,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            // Reward toast pill
            state.lastRewardToast?.let { toast ->
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 62.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color(0xE83A2404))
                        .border(1.5.dp, BlixoraGoldHighlight, RoundedCornerShape(18.dp))
                        .padding(horizontal = 16.dp, vertical = 7.dp)
                        .zIndex(90f)
                ) {
                    Text(toast, fontSize = 12.sp, fontWeight = FontWeight.Black, color = BlixoraGoldBright)
                }
            }

            // Global Floating Drag Overlay
            val draggedIdx = state.draggedPieceIndex
            val activeTouch = dragTouchPositionInRoot
            if (draggedIdx != null && activeTouch != null) {
                val draggedPiece = state.trayPieces.getOrNull(draggedIdx)
                if (draggedPiece != null) {
                    val cellWidth = if (boardCols > 0 && boardSize.width > 0f) {
                        boardSize.width / boardCols
                    } else with(density) { 40.dp.toPx() }
                    val cellHeight = if (boardRows > 0 && boardSize.height > 0f) {
                        boardSize.height / boardRows
                    } else with(density) { 40.dp.toPx() }

                    val pieceWidthPx = draggedPiece.cols * cellWidth
                    val pieceHeightPx = draggedPiece.rows * cellHeight
                    val blockCenterInRoot = dragBlockCenterInRoot(activeTouch)
                    val freeLeftRootX = blockCenterInRoot.x - (pieceWidthPx / 2f)
                    val freeTopRootY = blockCenterInRoot.y - (pieceHeightPx / 2f)

                    val pRow = state.previewRow
                    val pCol = state.previewCol
                    val hasValidSnap = pRow != null && pCol != null &&
                        BoardLogic.canPlace(state.board, draggedPiece, pRow, pCol)

                    val (renderRootX, renderRootY) = if (hasValidSnap) {
                        val gridSnappedRootX = boardOffset.x + pCol!! * cellWidth
                        val gridSnappedRootY = boardOffset.y + pRow!! * cellHeight
                        val distX = abs(freeLeftRootX - gridSnappedRootX)
                        val distY = abs(freeTopRootY - gridSnappedRootY)
                        if (distX < cellWidth * 0.7f && distY < cellHeight * 0.7f) {
                            Pair(
                                freeLeftRootX + (gridSnappedRootX - freeLeftRootX) * 0.4f,
                                freeTopRootY + (gridSnappedRootY - freeTopRootY) * 0.4f
                            )
                        } else Pair(freeLeftRootX, freeTopRootY)
                    } else Pair(freeLeftRootX, freeTopRootY)

                    val localX = renderRootX - overlayOriginInRoot.x
                    val localY = renderRootY - overlayOriginInRoot.y
                    val exactBoardCellSize = with(density) { cellWidth.toDp() }

                    Box(modifier = Modifier.fillMaxSize().zIndex(99f)) {
                        Box(modifier = Modifier.offset { IntOffset(localX.roundToInt(), localY.roundToInt()) }) {
                            PieceGrid(
                                piece = draggedPiece,
                                blockSize = exactBoardCellSize,
                                blockStyle = state.blockStyle
                            )
                        }
                    }
                }
            }

            ParticleOverlay(
                particles = state.particles,
                modifier = Modifier.fillMaxSize()
            )

            PowerUpVfxOverlay(
                event = state.activePowerUpAnim,
                overlayOriginInRoot = overlayOriginInRoot,
                boardOffset = boardOffset,
                boardSize = boardSize,
                launchOriginInRoot = powerUpBarCenterInRoot,
                trayCenterInRoot = trayCenterInRoot
            )

            ComboBannerOverlay(
                feedback = state.lastComboFeedback,
                onDismiss = { viewModel.clearComboBanner() },
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(bottom = 60.dp)
            )

            if (state.isPaused) {
                PauseDialog(
                    onResume = { viewModel.resumeGame() },
                    onRestart = { viewModel.restartCurrentGame() },
                    onHome = { viewModel.navigateTo(Screen.HOME) }
                )
            }

            if (state.isGameOver) {
                GameOverDialog(
                    score = state.score,
                    highScore = state.highScore,
                    isNewRecord = state.score >= state.highScore && state.score > 0,
                    isCloudSynced = state.isSignedIn && state.autoCloudSync,
                    defeatReason = state.lastDefeatReason,
                    coinsEarned = state.lastEarnedCoins,
                    characterSkin = state.characterSkin,
                    onRestart = { viewModel.restartCurrentGame() },
                    onHome = { viewModel.navigateTo(Screen.HOME) }
                )
            }

            if (state.isLevelComplete) {
                val isDaily = state.gameMode is GameMode.DailyChallenge
                val currentLevelId = (state.gameMode as? GameMode.Adventure)?.levelId ?: 1
                LevelCompleteDialog(
                    score = state.score,
                    starsEarned = state.starsEarned,
                    nextLevelId = if (isDaily) null else currentLevelId + 1,
                    isCloudSynced = state.isSignedIn && state.autoCloudSync,
                    isDailyChallenge = isDaily,
                    coinsEarned = state.lastEarnedCoins,
                    characterSkin = state.characterSkin,
                    onNextLevel = { viewModel.startAdventureLevel(currentLevelId + 1) },
                    onLevelMap = {
                        viewModel.navigateTo(if (isDaily) Screen.HOME else Screen.LEVEL_SELECT)
                    }
                )
            }
        }
    }
}

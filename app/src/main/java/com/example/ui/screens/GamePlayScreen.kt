package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.example.engine.BoardLogic
import com.example.model.BlockPiece
import com.example.model.BoardTheme
import com.example.model.GameMode
import com.example.model.Screen
import com.example.ui.BlockBlastViewModel
import com.example.ui.components.*
import com.example.ui.theme.*
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.roundToInt

@Composable
fun GamePlayScreen(
    viewModel: BlockBlastViewModel,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsState()
    val density = LocalDensity.current

    var boardOffset by remember { mutableStateOf(Offset.Zero) }
    var boardSize by remember { mutableStateOf(Size.Zero) }
    var boardRows by remember { mutableIntStateOf(8) }
    var boardCols by remember { mutableIntStateOf(8) }

    // Measure the exact root origin of the padded container so the floating drag overlay
    // aligns pixel-for-pixel with both the finger and the board regardless of status bar insets.
    var overlayOriginInRoot by remember { mutableStateOf(Offset.Zero) }
    var dragTouchPositionInRoot by remember { mutableStateOf<Offset?>(null) }

    // Consistent slight upward lift so the player's finger never covers the glowing drop cells.
    // Both the floating piece AND the drop target calculation use this exact same center!
    fun dragBlockCenterInRoot(touchInRoot: Offset): Offset {
        val cellHeight = if (boardRows > 0 && boardSize.height > 0f) {
            boardSize.height / boardRows
        } else {
            with(density) { 40.dp.toPx() }
        }
        val liftPx = (cellHeight * 0.52f).coerceAtMost(with(density) { 26.dp.toPx() })
        return Offset(touchInRoot.x, touchInRoot.y - liftPx)
    }

    // Finds the exact grid cell matching the floating block's top-left corner.
    // If that exact rounded cell is blocked, checks immediate neighboring cells within
    // a tight 0.45-cell tolerance so tight placements feel accurate and never jump far away.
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

        // First check if the piece is completely outside the board footprint
        if (exactTopRow < -0.75f || exactTopRow > boardRows - 0.25f ||
            exactLeftCol < -0.75f || exactLeftCol > boardCols - 0.25f
        ) {
            return Pair(null, null)
        }

        // Exact rounded cell takes top priority
        if (roundedRow in 0 until boardRows && roundedCol in 0 until boardCols &&
            BoardLogic.canPlace(state.board, piece, roundedRow, roundedCol)
        ) {
            return Pair(roundedRow, roundedCol)
        }

        // Otherwise check adjacent candidates only when very close to the exact drop position
        var bestRow: Int? = null
        var bestCol: Int? = null
        var bestDist = 0.62f // tight tolerance in cell units so blocks never snap to a far cell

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

    // Intercept hardware back button to show pause dialog
    BackHandler {
        if (!state.isGameOver && !state.isLevelComplete && !state.isPaused) {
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
                        .fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    MagicCastleDuelStage(
                        spellDuelEventId = state.spellDuelEventId,
                        animationLevel = state.animationLevel,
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
                        showGhostPreview = state.showGhostPreview,
                        showGridCoords = state.showGridCoords,
                        onCellClick = { r, c ->
                            viewModel.onBoardCellClick(r, c)
                        },
                        onBoardBoundsChanged = { offset, size, rows, cols ->
                            boardOffset = offset
                            boardSize = size
                            boardRows = rows
                            boardCols = cols
                        },
                        modifier = Modifier
                            .padding(vertical = 4.dp)
                            .zIndex(1f)
                    )
                }

                // Bottom: Piece Tray View
                PieceTrayView(
                    trayPieces = state.trayPieces,
                    selectedTrayIndex = state.selectedTrayIndex,
                    activeDragIndex = state.draggedPieceIndex,
                    boardTheme = state.boardTheme,
                    onPieceSelect = { idx ->
                        viewModel.selectPiece(idx)
                    },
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
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }

            // (Black witch cat now sits cleanly centered on the top golden rim inside MagicCastleDuelStage)

            // Global Floating Drag Overlay converted precisely from Root coords into local overlay coords
            val draggedIdx = state.draggedPieceIndex
            val activeTouch = dragTouchPositionInRoot
            if (draggedIdx != null && activeTouch != null) {
                val draggedPiece = state.trayPieces.getOrNull(draggedIdx)
                if (draggedPiece != null) {
                    val cellWidth = if (boardCols > 0 && boardSize.width > 0f) {
                        boardSize.width / boardCols
                    } else {
                        with(density) { 40.dp.toPx() }
                    }
                    val cellHeight = if (boardRows > 0 && boardSize.height > 0f) {
                        boardSize.height / boardRows
                    } else {
                        with(density) { 40.dp.toPx() }
                    }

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
                            // Subtle magnetic pull toward the exact valid cell where the piece will land
                            Pair(
                                freeLeftRootX + (gridSnappedRootX - freeLeftRootX) * 0.4f,
                                freeTopRootY + (gridSnappedRootY - freeTopRootY) * 0.4f
                            )
                        } else {
                            Pair(freeLeftRootX, freeTopRootY)
                        }
                    } else {
                        Pair(freeLeftRootX, freeTopRootY)
                    }

                    // CRITICAL FIX: Subtract overlayOriginInRoot so statusBarsPadding never shifts the dragged block
                    val localX = renderRootX - overlayOriginInRoot.x
                    val localY = renderRootY - overlayOriginInRoot.y
                    val exactBoardCellSize = with(density) { cellWidth.toDp() }

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .zIndex(99f)
                    ) {
                        Box(
                            modifier = Modifier.offset {
                                IntOffset(localX.roundToInt(), localY.roundToInt())
                            }
                        ) {
                            PieceGrid(
                                piece = draggedPiece,
                                blockSize = exactBoardCellSize
                            )
                        }
                    }
                }
            }

            // Particle Burst Overlay (Canvas)
            ParticleOverlay(
                particles = state.particles,
                modifier = Modifier.fillMaxSize()
            )

            // Floating Combo Banner
            ComboBannerOverlay(
                feedback = state.lastComboFeedback,
                onDismiss = { viewModel.clearComboBanner() },
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(bottom = 60.dp)
            )

            // Dialogs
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
                    onRestart = { viewModel.restartCurrentGame() },
                    onHome = { viewModel.navigateTo(Screen.HOME) }
                )
            }

            if (state.isLevelComplete) {
                val currentLevelId = (state.gameMode as? GameMode.Adventure)?.levelId ?: 1
                LevelCompleteDialog(
                    score = state.score,
                    starsEarned = state.starsEarned,
                    nextLevelId = currentLevelId + 1,
                    isCloudSynced = state.isSignedIn && state.autoCloudSync,
                    onNextLevel = {
                        viewModel.startAdventureLevel(currentLevelId + 1)
                    },
                    onLevelMap = {
                        viewModel.navigateTo(Screen.LEVEL_SELECT)
                    }
                )
            }
        }
    }
}

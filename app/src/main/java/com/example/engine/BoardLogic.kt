package com.example.engine

import com.example.model.BlockPiece
import com.example.model.BoardCell
import com.example.model.ComboFeedback
import com.example.model.GemType

data class LineClearOutcome(
    val board: List<List<BoardCell>>,
    val coinsCollected: Int = 0,
    val iceBroken: Int = 0,
    val bombsDefused: Int = 0,
    val gemCountsCleared: Map<GemType, Int> = emptyMap(),
    val affectedCoords: List<Pair<Int, Int>> = emptyList()
)

data class BombTickResult(
    val board: List<List<BoardCell>>,
    val explodedCount: Int
)

object BoardLogic {

    fun createInitialBoard(
        rows: Int = 8,
        cols: Int = 8,
        obstacles: List<Pair<Int, Int>> = emptyList(),
        gems: List<Triple<Int, Int, GemType>> = emptyList(),
        doubleIceCoords: List<Pair<Int, Int>> = emptyList(),
        coinCoords: List<Pair<Int, Int>> = emptyList(),
        bombCoords: List<Triple<Int, Int, Int>> = emptyList()
    ): List<List<BoardCell>> {
        val obstacleSet = obstacles.toSet()
        val gemMap = gems.associate { Pair(it.first, it.second) to it.third }
        val doubleIceSet = doubleIceCoords.toSet()
        val coinSet = coinCoords.toSet()
        val bombMap = bombCoords.associate { Pair(it.first, it.second) to it.third }

        return List(rows) { r ->
            List(cols) { c ->
                val coord = Pair(r, c)
                when {
                    obstacleSet.contains(coord) -> {
                        BoardCell(
                            occupied = true,
                            gemType = GemType.OBSTACLE,
                            isObstacle = true,
                            hasCoin = coinSet.contains(coord)
                        )
                    }
                    bombMap.containsKey(coord) -> {
                        BoardCell(
                            occupied = true,
                            gemType = GemType.RUBY,
                            bombCountdown = bombMap[coord]?.coerceAtLeast(3),
                            hasCoin = coinSet.contains(coord)
                        )
                    }
                    gemMap.containsKey(coord) -> {
                        val gem = gemMap[coord]!!
                        val iceLvl = when {
                            doubleIceSet.contains(coord) -> 2
                            gem == GemType.FROZEN -> 1
                            else -> 0
                        }
                        BoardCell(
                            occupied = true,
                            gemType = if (doubleIceSet.contains(coord)) GemType.FROZEN else gem,
                            isTargetGoal = gem == GemType.FROZEN || doubleIceSet.contains(coord),
                            iceLayers = iceLvl,
                            hasCoin = coinSet.contains(coord)
                        )
                    }
                    doubleIceSet.contains(coord) -> {
                        BoardCell(
                            occupied = true,
                            gemType = GemType.FROZEN,
                            isTargetGoal = true,
                            iceLayers = 2,
                            hasCoin = coinSet.contains(coord)
                        )
                    }
                    coinSet.contains(coord) -> {
                        BoardCell(hasCoin = true)
                    }
                    else -> BoardCell()
                }
            }
        }
    }

    /**
     * Rotates a polyomino piece 90° clockwise keeping its gem type and assigning a new ID
     * so pointer gestures & animations re-key cleanly.
     */
    fun rotatePieceClockwise(piece: BlockPiece): BlockPiece {
        val oldRows = piece.rows
        val oldCols = piece.cols
        if (oldRows == 0 || oldCols == 0) return piece
        val rotated = List(oldCols) { c ->
            List(oldRows) { r ->
                piece.matrix[oldRows - 1 - r][c]
            }
        }
        return BlockPiece(matrix = rotated, gemType = piece.gemType)
    }

    fun canPlace(
        board: List<List<BoardCell>>,
        piece: BlockPiece,
        targetRow: Int,
        targetCol: Int
    ): Boolean {
        val rows = board.size
        val cols = board.firstOrNull()?.size ?: return false

        for (r in 0 until piece.rows) {
            for (c in 0 until piece.cols) {
                if (piece.matrix[r][c]) {
                    val boardR = targetRow + r
                    val boardC = targetCol + c
                    if (boardR !in 0 until rows || boardC !in 0 until cols) {
                        return false
                    }
                    if (board[boardR][boardC].occupied) {
                        return false
                    }
                }
            }
        }
        return true
    }

    fun placePiece(
        board: List<List<BoardCell>>,
        piece: BlockPiece,
        targetRow: Int,
        targetCol: Int
    ): List<List<BoardCell>> {
        val mutable = board.map { it.toMutableList() }.toMutableList()
        for (r in 0 until piece.rows) {
            for (c in 0 until piece.cols) {
                if (piece.matrix[r][c]) {
                    val boardR = targetRow + r
                    val boardC = targetCol + c
                    val existingCoin = mutable[boardR][boardC].hasCoin
                    mutable[boardR][boardC] = BoardCell(
                        occupied = true,
                        gemType = piece.gemType,
                        hasCoin = existingCoin
                    )
                }
            }
        }
        return mutable.map { it.toList() }
    }

    fun detectFullLines(board: List<List<BoardCell>>): Pair<List<Int>, List<Int>> {
        val rows = board.size
        val cols = board.firstOrNull()?.size ?: return Pair(emptyList(), emptyList())

        val fullRows = mutableListOf<Int>()
        for (r in 0 until rows) {
            if (board[r].all { it.occupied }) {
                fullRows.add(r)
            }
        }

        val fullCols = mutableListOf<Int>()
        for (c in 0 until cols) {
            var full = true
            for (r in 0 until rows) {
                if (!board[r][c].occupied) {
                    full = false
                    break
                }
            }
            if (full) {
                fullCols.add(c)
            }
        }

        return Pair(fullRows, fullCols)
    }

    fun markLinesClearing(
        board: List<List<BoardCell>>,
        fullRows: List<Int>,
        fullCols: List<Int>
    ): List<List<BoardCell>> {
        val rowSet = fullRows.toSet()
        val colSet = fullCols.toSet()
        val rows = board.size
        val cols = board.firstOrNull()?.size ?: return board

        return List(rows) { r ->
            List(cols) { c ->
                val cell = board[r][c]
                if (cell.occupied && (rowSet.contains(r) || colSet.contains(c))) {
                    cell.copy(isClearing = true)
                } else {
                    cell
                }
            }
        }
    }

    /**
     * Backward-compatible simple line clear helper used by unit tests.
     */
    fun clearLines(
        board: List<List<BoardCell>>,
        fullRows: List<Int>,
        fullCols: List<Int>
    ): List<List<BoardCell>> = clearLinesDetailed(board, fullRows, fullCols).board

    /**
     * Rich line clear resolving double-layer ice cracking, coins, countdown bombs, and gem goals.
     */
    fun clearLinesDetailed(
        board: List<List<BoardCell>>,
        fullRows: List<Int>,
        fullCols: List<Int>
    ): LineClearOutcome {
        val rowSet = fullRows.toSet()
        val colSet = fullCols.toSet()
        val rows = board.size
        val cols = board.firstOrNull()?.size ?: return LineClearOutcome(board)

        var coins = 0
        var iceBroken = 0
        var bombsDefused = 0
        val gemCounts = mutableMapOf<GemType, Int>()
        val affected = mutableListOf<Pair<Int, Int>>()

        val newBoard = List(rows) { r ->
            List(cols) { c ->
                if (rowSet.contains(r) || colSet.contains(c)) {
                    val cell = board[r][c]
                    affected.add(r to c)
                    if (cell.hasCoin) coins++
                    if (cell.bombCountdown != null) bombsDefused++
                    cell.gemType?.let { g ->
                        gemCounts[g] = (gemCounts[g] ?: 0) + 1
                    }
                    if (cell.iceLayers > 1) {
                        iceBroken++
                        cell.copy(iceLayers = cell.iceLayers - 1, isClearing = false, hasCoin = false)
                    } else {
                        if (cell.iceLayers == 1 || cell.gemType == GemType.FROZEN) iceBroken++
                        BoardCell()
                    }
                } else {
                    board[r][c]
                }
            }
        }
        return LineClearOutcome(
            board = newBoard,
            coinsCollected = coins,
            iceBroken = iceBroken,
            bombsDefused = bombsDefused,
            gemCountsCleared = gemCounts,
            affectedCoords = affected
        )
    }

    fun applyHammer(board: List<List<BoardCell>>, row: Int, col: Int): LineClearOutcome {
        val cell = board.getOrNull(row)?.getOrNull(col) ?: return LineClearOutcome(board)
        if (!cell.occupied && !cell.hasCoin) return LineClearOutcome(board)

        var coins = 0
        var iceBroken = 0
        var bombsDefused = 0
        val gemCounts = mutableMapOf<GemType, Int>()

        val newBoard = board.mapIndexed { r, rowList ->
            rowList.mapIndexed { c, old ->
                if (r == row && c == col) {
                    if (old.hasCoin) coins++
                    if (old.bombCountdown != null) bombsDefused++
                    if (old.iceLayers > 0 || old.gemType == GemType.FROZEN) iceBroken++
                    old.gemType?.let { g -> gemCounts[g] = 1 }
                    BoardCell()
                } else old
            }
        }
        return LineClearOutcome(newBoard, coins, iceBroken, bombsDefused, gemCounts, listOf(row to col))
    }

    fun applyBomb(board: List<List<BoardCell>>, centerRow: Int, centerCol: Int): LineClearOutcome {
        val rows = board.size
        val cols = board.firstOrNull()?.size ?: return LineClearOutcome(board)
        var coins = 0
        var iceBroken = 0
        var bombsDefused = 0
        val gemCounts = mutableMapOf<GemType, Int>()
        val affected = mutableListOf<Pair<Int, Int>>()

        val newBoard = List(rows) { r ->
            List(cols) { c ->
                val inBlast = kotlin.math.abs(r - centerRow) <= 1 && kotlin.math.abs(c - centerCol) <= 1
                val old = board[r][c]
                if (inBlast && (old.occupied || old.hasCoin)) {
                    affected.add(r to c)
                    if (old.hasCoin) coins++
                    if (old.bombCountdown != null) bombsDefused++
                    if (old.iceLayers > 0 || old.gemType == GemType.FROZEN) iceBroken++
                    old.gemType?.let { g -> gemCounts[g] = (gemCounts[g] ?: 0) + 1 }
                    BoardCell()
                } else if (inBlast) {
                    BoardCell()
                } else old
            }
        }
        return LineClearOutcome(newBoard, coins, iceBroken, bombsDefused, gemCounts, affected)
    }

    fun applyRowRay(board: List<List<BoardCell>>, targetRow: Int): LineClearOutcome {
        val rows = board.size
        val cols = board.firstOrNull()?.size ?: return LineClearOutcome(board)
        if (targetRow !in 0 until rows) return LineClearOutcome(board)

        var coins = 0
        var iceBroken = 0
        var bombsDefused = 0
        val gemCounts = mutableMapOf<GemType, Int>()
        val affected = mutableListOf<Pair<Int, Int>>()

        val newBoard = List(rows) { r ->
            List(cols) { c ->
                val old = board[r][c]
                if (r == targetRow) {
                    if (old.occupied || old.hasCoin) {
                        affected.add(r to c)
                        if (old.hasCoin) coins++
                        if (old.bombCountdown != null) bombsDefused++
                        if (old.iceLayers > 0 || old.gemType == GemType.FROZEN) iceBroken++
                        old.gemType?.let { g -> gemCounts[g] = (gemCounts[g] ?: 0) + 1 }
                    }
                    BoardCell()
                } else old
            }
        }
        return LineClearOutcome(newBoard, coins, iceBroken, bombsDefused, gemCounts, affected)
    }

    fun tickCountdownBombs(board: List<List<BoardCell>>): BombTickResult {
        var exploded = 0
        val newBoard = board.map { row ->
            row.map { cell ->
                val countdown = cell.bombCountdown
                if (countdown != null) {
                    val next = countdown - 1
                    if (next <= 0) {
                        exploded++
                        cell.copy(bombCountdown = 0)
                    } else {
                        cell.copy(bombCountdown = next)
                    }
                } else cell
            }
        }
        return BombTickResult(newBoard, exploded)
    }

    fun findFirstValidPlacement(
        board: List<List<BoardCell>>,
        piece: BlockPiece
    ): Pair<Int, Int>? {
        val rows = board.size
        val cols = board.firstOrNull()?.size ?: return null
        for (r in 0 until rows) {
            for (c in 0 until cols) {
                if (canPlace(board, piece, r, c)) return r to c
            }
        }
        return null
    }

    fun calculatePlacementScore(piece: BlockPiece): Int {
        // En Blixora no se otorgan puntos por solo colocar piezas.
        // Los puntos se obtienen exclusivamente al completar líneas y combos.
        return 0
    }

    fun calculateLineClearFeedback(
        linesCleared: Int,
        currentStreak: Int
    ): ComboFeedback {
        val basePoints = when (linesCleared) {
            1 -> 100
            2 -> 300 // double line bonus
            3 -> 650 // triple line bonus
            4 -> 1200 // quad blast
            else -> 1200 + (linesCleared - 4) * 500
        }

        val multiplier = if (currentStreak > 0) currentStreak + 1 else 1
        val totalPoints = basePoints * multiplier

        val title = when {
            multiplier >= 5 -> "¡INCREÍBLE x$multiplier!"
            multiplier == 4 -> "¡MEGA COMBO x4!"
            multiplier == 3 -> "¡SUPER COMBO x3!"
            multiplier == 2 -> "¡COMBO x2!"
            linesCleared >= 3 -> "¡TRIPLE BLAST!"
            linesCleared == 2 -> "¡DOBLE BLAST!"
            else -> "¡LÍNEA LIMPIA!"
        }

        return ComboFeedback(
            linesCleared = linesCleared,
            streakCount = currentStreak,
            multiplier = multiplier,
            bonusPoints = totalPoints,
            title = title
        )
    }

    fun canAnyPieceBePlaced(
        board: List<List<BoardCell>>,
        pieces: List<BlockPiece>
    ): Boolean {
        if (pieces.isEmpty()) return true
        val rows = board.size
        val cols = board.firstOrNull()?.size ?: return false

        for (piece in pieces) {
            for (r in 0 until rows) {
                for (c in 0 until cols) {
                    if (canPlace(board, piece, r, c)) {
                        return true
                    }
                }
            }
        }
        return false
    }
}

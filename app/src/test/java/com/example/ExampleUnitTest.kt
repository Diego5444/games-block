package com.example

import com.example.engine.BoardLogic
import com.example.model.BlockPiece
import com.example.model.GemType
import com.example.ui.LineClearViewModel
import org.junit.Assert.*
import org.junit.Test

class ExampleUnitTest {

  @Test
  fun testBoardCreation() {
    val board = BoardLogic.createInitialBoard(8, 8)
    assertEquals(8, board.size)
    assertEquals(8, board[0].size)
    assertTrue(board.all { row -> row.all { !it.occupied } })
  }

  @Test
  fun testPiecePlacement() {
    val board = BoardLogic.createInitialBoard(8, 8)
    val dot = BlockPiece(matrix = listOf(listOf(true)), gemType = GemType.RUBY)

    assertTrue(BoardLogic.canPlace(board, dot, 0, 0))

    val newBoard = BoardLogic.placePiece(board, dot, 0, 0)
    assertTrue(newBoard[0][0].occupied)
    assertEquals(GemType.RUBY, newBoard[0][0].gemType)
    assertFalse(BoardLogic.canPlace(newBoard, dot, 0, 0))
  }

  @Test
  fun testLineClearDetection() {
    var board = BoardLogic.createInitialBoard(8, 8)
    val dot = BlockPiece(matrix = listOf(listOf(true)), gemType = GemType.EMERALD)

    // Fill row 3
    for (c in 0 until 8) {
      board = BoardLogic.placePiece(board, dot, 3, c)
    }

    val (fullRows, fullCols) = BoardLogic.detectFullLines(board)
    assertEquals(listOf(3), fullRows)
    assertTrue(fullCols.isEmpty())

    val clearedBoard = BoardLogic.clearLines(board, fullRows, fullCols)
    assertTrue(clearedBoard[3].all { !it.occupied })
  }

  @Test
  fun testComboCalculation() {
    val singleLineFeedback = BoardLogic.calculateLineClearFeedback(1, 0)
    assertEquals(100, singleLineFeedback.bonusPoints)
    assertEquals(1, singleLineFeedback.multiplier)

    val streakFeedback = BoardLogic.calculateLineClearFeedback(2, 2)
    // base 300 * multiplier 3 = 900
    assertEquals(900, streakFeedback.bonusPoints)
    assertEquals(3, streakFeedback.multiplier)
    assertEquals("¡SUPER COMBO x3!", streakFeedback.title)
  }

  @Test
  fun testLineClearViewModelConsecutiveCombos() {
    val viewModel = LineClearViewModel()
    val dot = BlockPiece(matrix = listOf(listOf(true)), gemType = GemType.SAPPHIRE)

    // Turn 1: Complete row 0
    var board1 = BoardLogic.createInitialBoard(8, 8)
    for (c in 0 until 8) {
      board1 = BoardLogic.placePiece(board1, dot, 0, c)
    }
    val result1 = viewModel.processBoardLines(board1)
    assertEquals(1, result1.totalLines)
    assertEquals(1, result1.newStreak)
    assertEquals(2, result1.multiplier) // Streak 1 -> Multiplier x2
    assertEquals(200, result1.pointsAwarded) // 100 base * 2
    assertEquals(200, viewModel.state.value.score)

    // Turn 2: Complete row 1 (Consecutive clear)
    var board2 = BoardLogic.createInitialBoard(8, 8)
    for (c in 0 until 8) {
      board2 = BoardLogic.placePiece(board2, dot, 1, c)
    }
    val result2 = viewModel.processBoardLines(board2)
    assertEquals(1, result2.totalLines)
    assertEquals(2, result2.newStreak)
    assertEquals(3, result2.multiplier) // Streak 2 -> Multiplier x3
    assertEquals(300, result2.pointsAwarded) // 100 base * 3
    assertEquals(500, viewModel.state.value.score) // 200 + 300

    // Turn 3: No lines cleared
    val emptyBoard = BoardLogic.createInitialBoard(8, 8)
    val result3 = viewModel.processBoardLines(emptyBoard)
    assertEquals(0, result3.totalLines)
    assertEquals(0, result3.newStreak) // Reset streak
    assertEquals(1, result3.multiplier)
    assertEquals(0, result3.pointsAwarded)
    assertEquals(500, viewModel.state.value.score)

    // Turn 4: Double line clear (row 0 and col 0)
    var board4 = BoardLogic.createInitialBoard(8, 8)
    for (i in 0 until 8) {
      board4 = BoardLogic.placePiece(board4, dot, 0, i)
      board4 = BoardLogic.placePiece(board4, dot, i, 0)
    }
    val result4 = viewModel.processBoardLines(board4)
    assertEquals(2, result4.totalLines)
    assertEquals(1, result4.newStreak)
    assertEquals(2, result4.multiplier)
    assertEquals(600, result4.pointsAwarded) // 300 base * 2
    assertEquals(1100, viewModel.state.value.score)
  }

  @Test
  fun testNoPointsOnPiecePlacement() {
    val piece = BlockPiece(
      matrix = listOf(
        listOf(true, true),
        listOf(true, true)
      ),
      gemType = GemType.RUBY
    )
    val score = BoardLogic.calculatePlacementScore(piece)
    assertEquals(0, score)
  }

  @Test
  fun testPieceRotationClockwise() {
    val barH = BlockPiece(
      matrix = listOf(listOf(true, true, true)),
      gemType = GemType.TOPAZ
    )
    val barV = BoardLogic.rotatePieceClockwise(barH)
    assertEquals(3, barV.rows)
    assertEquals(1, barV.cols)
    assertTrue(barV.matrix.all { it[0] })

    // Rotating an L-piece 4 times returns the original matrix
    val lPiece = BlockPiece(
      matrix = listOf(
        listOf(true, false),
        listOf(true, true)
      ),
      gemType = GemType.AMETHYST
    )
    var rotated = lPiece
    repeat(4) { rotated = BoardLogic.rotatePieceClockwise(rotated) }
    assertEquals(lPiece.matrix, rotated.matrix)
  }

  @Test
  fun testDoubleLayerIceAndCoinsInLineClear() {
    var board = BoardLogic.createInitialBoard(
      rows = 8,
      cols = 8,
      doubleIceCoords = listOf(0 to 0),
      coinCoords = listOf(0 to 1),
      bombCoords = listOf(Triple(0, 2, 5))
    )
    val dot = BlockPiece(matrix = listOf(listOf(true)), gemType = GemType.SAPPHIRE)
    for (c in 0 until 8) {
      if (!board[0][c].occupied) {
        board = BoardLogic.placePiece(board, dot, 0, c)
      }
    }

    val (fullRows, fullCols) = BoardLogic.detectFullLines(board)
    assertEquals(listOf(0), fullRows)

    val outcome = BoardLogic.clearLinesDetailed(board, fullRows, fullCols)
    assertEquals(1, outcome.coinsCollected)
    assertEquals(1, outcome.iceBroken)
    assertEquals(1, outcome.bombsDefused)
    // Double-layer ice should crack down to 1 layer and stay occupied until cleared again
    assertTrue(outcome.board[0][0].occupied)
    assertEquals(1, outcome.board[0][0].iceLayers)
    // Coin cell and bomb cell clear cleanly
    assertFalse(outcome.board[0][1].occupied)
    assertFalse(outcome.board[0][2].occupied)
    assertNull(outcome.board[0][2].bombCountdown)
  }

  @Test
  fun testPowerUpsHammerBombRowRayAndBombTick() {
    var board = BoardLogic.createInitialBoard(
      rows = 8,
      cols = 8,
      coinCoords = listOf(2 to 2),
      bombCoords = listOf(Triple(3, 3, 2))
    )
    val dot = BlockPiece(matrix = listOf(listOf(true)), gemType = GemType.RUBY)
    board = BoardLogic.placePiece(board, dot, 1, 1)
    board = BoardLogic.placePiece(board, dot, 5, 0)
    board = BoardLogic.placePiece(board, dot, 5, 7)

    // Hammer clears target cell
    val hammerRes = BoardLogic.applyHammer(board, 1, 1)
    assertFalse(hammerRes.board[1][1].occupied)

    // Bomb clears 3x3 area including coin and countdown bomb
    val bombRes = BoardLogic.applyBomb(hammerRes.board, 2, 2)
    assertEquals(1, bombRes.coinsCollected)
    assertEquals(1, bombRes.bombsDefused)
    assertFalse(bombRes.board[3][3].occupied)

    // Row Ray clears entire row 5
    val rayRes = BoardLogic.applyRowRay(bombRes.board, 5)
    assertTrue(rayRes.board[5].all { !it.occupied })

    // Countdown bomb is safely clamped to at least 3 turns and explodes on the 3rd tick
    val bombBoard = BoardLogic.createInitialBoard(8, 8, bombCoords = listOf(Triple(4, 4, 1)))
    assertEquals(3, bombBoard[4][4].bombCountdown)
    val tick1 = BoardLogic.tickCountdownBombs(bombBoard)
    assertEquals(0, tick1.explodedCount)
    val tick2 = BoardLogic.tickCountdownBombs(tick1.board)
    assertEquals(0, tick2.explodedCount)
    val tick3 = BoardLogic.tickCountdownBombs(tick2.board)
    assertEquals(1, tick3.explodedCount)
  }

  @Test
  fun testDailyChallengeDeterminism() {
    val dayA1 = com.example.engine.AdventureLevels.buildDailyChallengeLevel(20500L)
    val dayA2 = com.example.engine.AdventureLevels.buildDailyChallengeLevel(20500L)
    val dayB = com.example.engine.AdventureLevels.buildDailyChallengeLevel(20501L)

    assertEquals(dayA1.rows, dayA2.rows)
    assertEquals(dayA1.targetScore, dayA2.targetScore)
    assertEquals(dayA1.dailyRealm, dayA2.dailyRealm)
    assertEquals(dayA1.initialObstacles, dayA2.initialObstacles)
    assertTrue(dayA1.dailyRealm != dayB.dailyRealm || dayA1.targetScore != dayB.targetScore || dayA1.initialObstacles != dayB.initialObstacles)
  }
}

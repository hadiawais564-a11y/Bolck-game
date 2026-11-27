package com.blockblastmaster.game

import com.blockblastmaster.game.engine.BlockColor
import com.blockblastmaster.game.engine.BlockShape
import com.blockblastmaster.game.engine.GRID_SIZE
import com.blockblastmaster.game.engine.GameEngine
import com.blockblastmaster.game.engine.PraiseLabel
import com.blockblastmaster.game.engine.TRAY_SIZE
import com.blockblastmaster.game.engine.TrayPiece
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GameEngineTest {
    private val dot = BlockShape("dot-1", "Single", listOf(listOf(1)), BlockColor.AMBER, 1.0)
    private val line4H = BlockShape("line-4h", "Bar 4H", listOf(listOf(1, 1, 1, 1)), BlockColor.CYAN, 1.0)
    private val sq2x2 = BlockShape("sq-2x2", "Square 2x2", listOf(listOf(1, 1), listOf(1, 1)), BlockColor.EMERALD, 1.0)

    @Test
    fun createEmptyBoardHas8x8NullCells() {
        val board = GameEngine.createEmptyBoard()
        assertEquals(GRID_SIZE, board.size)
        board.forEach { row ->
            assertEquals(GRID_SIZE, row.size)
            assertTrue(row.all { it == null })
        }
    }

    @Test
    fun canPlacePieceBlocksOverlapAndOutOfBounds() {
        val board = GameEngine.createEmptyBoard().map { it.toMutableList() }
        assertTrue(GameEngine.canPlacePiece(board, line4H, 0, 4))
        assertFalse(GameEngine.canPlacePiece(board, line4H, 0, 5))
        assertFalse(GameEngine.canPlacePiece(board, line4H, -1, 0))

        board[0][5] = BlockColor.BLUE
        assertFalse(GameEngine.canPlacePiece(board, line4H, 0, 3))
        assertTrue(GameEngine.canPlacePiece(board, line4H, 0, 1))
    }

    @Test
    fun clearing1To4LinesAwardsExactScoresAndPraise() {
        // 1 line = 10 + 1
        val b1 = GameEngine.createEmptyBoard().map { it.toMutableList() }
        for (c in 0 until 7) b1[0][c] = BlockColor.BLUE
        val r1 = GameEngine.placePiece(b1, dot, 0, 7, 0)
        assertEquals(1, r1.linesCleared)
        assertEquals(11, r1.totalEarned)
        assertEquals(PraiseLabel.GOOD, r1.praise)

        // 2 lines = 40 + 1
        val b2 = GameEngine.createEmptyBoard().map { it.toMutableList() }
        for (c in 0 until GRID_SIZE) if (c != 3) b2[2][c] = BlockColor.CORAL
        for (r in 0 until GRID_SIZE) if (r != 2) b2[r][3] = BlockColor.CORAL
        val r2 = GameEngine.placePiece(b2, dot, 2, 3, 0)
        assertEquals(2, r2.linesCleared)
        assertEquals(41, r2.totalEarned)
        assertEquals(PraiseLabel.GREAT, r2.praise)

        // 3 lines = 90 + 4
        val b3 = GameEngine.createEmptyBoard().map { it.toMutableList() }
        for (c in 2 until GRID_SIZE) {
            b3[0][c] = BlockColor.CYAN
            b3[1][c] = BlockColor.CYAN
        }
        for (r in 2 until GRID_SIZE) b3[r][0] = BlockColor.CYAN
        val r3 = GameEngine.placePiece(b3, sq2x2, 0, 0, 0)
        assertEquals(3, r3.linesCleared)
        assertEquals(94, r3.totalEarned)
        assertEquals(PraiseLabel.EXCELLENT, r3.praise)

        // 4 lines = 160 + 4
        val b4 = GameEngine.createEmptyBoard().map { it.toMutableList() }
        for (c in 2 until GRID_SIZE) {
            b4[0][c] = BlockColor.VIOLET
            b4[1][c] = BlockColor.VIOLET
        }
        for (r in 2 until GRID_SIZE) {
            b4[r][0] = BlockColor.VIOLET
            b4[r][1] = BlockColor.VIOLET
        }
        val r4 = GameEngine.placePiece(b4, sq2x2, 0, 0, 0)
        assertEquals(4, r4.linesCleared)
        assertEquals(164, r4.totalEarned)
        assertEquals(PraiseLabel.AMAZING, r4.praise)
    }

    @Test
    fun comboMultiplierCapsAt8xAndResetsOnNonClear() {
        val b = GameEngine.createEmptyBoard().map { it.toMutableList() }
        for (c in 0 until 7) b[0][c] = BlockColor.AMBER
        val res8 = GameEngine.placePiece(b, dot, 0, 7, 7)
        assertEquals(8, res8.nextCombo)
        assertEquals(8, res8.multiplier)
        assertEquals(1 + 10 * 8 + 70, res8.totalEarned)

        val b2 = GameEngine.createEmptyBoard().map { it.toMutableList() }
        for (c in 0 until 7) b2[1][c] = BlockColor.AMBER
        val res9 = GameEngine.placePiece(b2, dot, 1, 7, 8)
        assertEquals(8, res9.multiplier)

        val nonClear = GameEngine.placePiece(GameEngine.createEmptyBoard(), dot, 3, 3, 5)
        assertEquals(0, nonClear.nextCombo)
        assertEquals(1, nonClear.totalEarned)
    }

    @Test
    fun canAnyPieceFitDetectsGameOver() {
        val board = GameEngine.createEmptyBoard().map { it.toMutableList() }
        for (r in 0 until GRID_SIZE) {
            for (c in 0 until GRID_SIZE) {
                if ((r + c) % 2 == 0) board[r][c] = BlockColor.BLUE
            }
        }
        assertFalse(GameEngine.canAnyPieceFit(board, listOf(TrayPiece("1", sq2x2), null, null)))
        assertTrue(GameEngine.canAnyPieceFit(board, listOf(TrayPiece("1", sq2x2), TrayPiece("2", dot), null)))
    }

    @Test
    fun generateTrayCreates3Pieces() {
        val tray = GameEngine.generateTray(GameEngine.createEmptyBoard())
        assertEquals(TRAY_SIZE, tray.size)
    }
}

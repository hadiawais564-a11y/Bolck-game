package com.blockblastmaster.game.engine

import androidx.compose.ui.graphics.Color
import java.util.UUID
import kotlin.math.min
import kotlin.random.Random

const val GRID_SIZE = 8
const val TRAY_SIZE = 3
const val MAX_COMBO_MULTIPLIER = 8

enum class BlockColor(
    val fill: Color,
    val highlight: Color,
    val shadow: Color,
    val ghostFill: Color,
    val ghostBorder: Color
) {
    CORAL(
        fill = Color(0xFFF43F5E),
        highlight = Color(0xFFFDA4AF),
        shadow = Color(0xFF9F1239),
        ghostFill = Color(0x59FB7185),
        ghostBorder = Color(0xB3FDA4AF)
    ),
    AMBER(
        fill = Color(0xFFFBBF24),
        highlight = Color(0xFFFEF08A),
        shadow = Color(0xFFB45309),
        ghostFill = Color(0x59FBBF24),
        ghostBorder = Color(0xB3FDE68A)
    ),
    EMERALD(
        fill = Color(0xFF10B981),
        highlight = Color(0xFF6EE7B7),
        shadow = Color(0xFF065F46),
        ghostFill = Color(0x5934D399),
        ghostBorder = Color(0xB36EE7B7)
    ),
    CYAN(
        fill = Color(0xFF22D3EE),
        highlight = Color(0xFFA5F3FC),
        shadow = Color(0xFF0E7490),
        ghostFill = Color(0x5922D3EE),
        ghostBorder = Color(0xB3A5F3FC)
    ),
    BLUE(
        fill = Color(0xFF3B82F6),
        highlight = Color(0xFF93C5FD),
        shadow = Color(0xFF1E40AF),
        ghostFill = Color(0x5960A5FA),
        ghostBorder = Color(0xB393C5FD)
    ),
    VIOLET(
        fill = Color(0xFF8B5CF6),
        highlight = Color(0xFFC4B5FD),
        shadow = Color(0xFF5B21B6),
        ghostFill = Color(0x59A78BFA),
        ghostBorder = Color(0xB3C4B5FD)
    ),
    ORANGE(
        fill = Color(0xFFF97316),
        highlight = Color(0xFFFDBA74),
        shadow = Color(0xFF9A3412),
        ghostFill = Color(0x59FB923C),
        ghostBorder = Color(0xB3FDBA74)
    )
}

data class CellCoord(val r: Int, val c: Int)

data class BlockShape(
    val id: String,
    val name: String,
    val matrix: List<List<Int>>,
    val color: BlockColor,
    val weight: Double
) {
    val rows: Int get() = matrix.size
    val cols: Int get() = matrix.firstOrNull()?.size ?: 0
    val cellCount: Int get() = matrix.sumOf { row -> row.count { it == 1 } }
}

data class TrayPiece(
    val instanceId: String,
    val shape: BlockShape
)

enum class PraiseLabel {
    GOOD,
    GREAT,
    EXCELLENT,
    AMAZING;

    fun displayText(): String = when (this) {
        GOOD -> "Good!"
        GREAT -> "Great!"
        EXCELLENT -> "Excellent!"
        AMAZING -> "Amazing!"
    }
}

data class PlacementPreview(
    val valid: Boolean,
    val anchorRow: Int,
    val anchorCol: Int,
    val targetCells: List<CellCoord>,
    val clearedRows: List<Int>,
    val clearedCols: List<Int>
)

data class PlacementResult(
    val valid: Boolean,
    val nextBoard: List<List<BlockColor?>>,
    val placedCells: List<CellCoord>,
    val clearedRows: List<Int>,
    val clearedCols: List<Int>,
    val linesCleared: Int,
    val nextCombo: Int,
    val multiplier: Int,
    val placementScore: Int,
    val baseLineScore: Int,
    val comboBonus: Int,
    val totalEarned: Int,
    val praise: PraiseLabel?
)

object GameEngine {
    val shapeCatalog: List<BlockShape> = listOf(
        BlockShape("dot-1", "Single", listOf(listOf(1)), BlockColor.AMBER, 0.8),
        BlockShape("line-2h", "Domino H", listOf(listOf(1, 1)), BlockColor.CYAN, 1.2),
        BlockShape("line-2v", "Domino V", listOf(listOf(1), listOf(1)), BlockColor.CYAN, 1.2),
        BlockShape("line-3h", "Bar 3H", listOf(listOf(1, 1, 1)), BlockColor.BLUE, 1.4),
        BlockShape("line-3v", "Bar 3V", listOf(listOf(1), listOf(1), listOf(1)), BlockColor.BLUE, 1.4),
        BlockShape("line-4h", "Bar 4H", listOf(listOf(1, 1, 1, 1)), BlockColor.VIOLET, 1.0),
        BlockShape("line-4v", "Bar 4V", listOf(listOf(1), listOf(1), listOf(1), listOf(1)), BlockColor.VIOLET, 1.0),
        BlockShape("line-5h", "Bar 5H", listOf(listOf(1, 1, 1, 1, 1)), BlockColor.CORAL, 0.65),
        BlockShape("line-5v", "Bar 5V", listOf(listOf(1), listOf(1), listOf(1), listOf(1), listOf(1)), BlockColor.CORAL, 0.65),
        BlockShape("sq-2x2", "Square 2x2", listOf(listOf(1, 1), listOf(1, 1)), BlockColor.AMBER, 1.5),
        BlockShape("sq-3x3", "Square 3x3", listOf(listOf(1, 1, 1), listOf(1, 1, 1), listOf(1, 1, 1)), BlockColor.CORAL, 0.75),
        BlockShape("rect-2x3", "Block 2x3", listOf(listOf(1, 1, 1), listOf(1, 1, 1)), BlockColor.EMERALD, 0.8),
        BlockShape("rect-3x2", "Block 3x2", listOf(listOf(1, 1), listOf(1, 1), listOf(1, 1)), BlockColor.EMERALD, 0.8),
        BlockShape("corner-2-tl", "Corner TL", listOf(listOf(1, 1), listOf(1, 0)), BlockColor.ORANGE, 1.1),
        BlockShape("corner-2-tr", "Corner TR", listOf(listOf(1, 1), listOf(0, 1)), BlockColor.ORANGE, 1.1),
        BlockShape("corner-2-bl", "Corner BL", listOf(listOf(1, 0), listOf(1, 1)), BlockColor.ORANGE, 1.1),
        BlockShape("corner-2-br", "Corner BR", listOf(listOf(0, 1), listOf(1, 1)), BlockColor.ORANGE, 1.1),
        BlockShape("corner-3-tl", "Big L TL", listOf(listOf(1, 1, 1), listOf(1, 0, 0), listOf(1, 0, 0)), BlockColor.EMERALD, 0.85),
        BlockShape("corner-3-tr", "Big L TR", listOf(listOf(1, 1, 1), listOf(0, 0, 1), listOf(0, 0, 1)), BlockColor.EMERALD, 0.85),
        BlockShape("corner-3-bl", "Big L BL", listOf(listOf(1, 0, 0), listOf(1, 0, 0), listOf(1, 1, 1)), BlockColor.EMERALD, 0.85),
        BlockShape("corner-3-br", "Big L BR", listOf(listOf(0, 0, 1), listOf(0, 0, 1), listOf(1, 1, 1)), BlockColor.EMERALD, 0.85),
        BlockShape("l-up", "L Up", listOf(listOf(1, 0), listOf(1, 0), listOf(1, 1)), BlockColor.BLUE, 1.05),
        BlockShape("j-up", "J Up", listOf(listOf(0, 1), listOf(0, 1), listOf(1, 1)), BlockColor.BLUE, 1.05),
        BlockShape("l-right", "L Right", listOf(listOf(1, 1, 1), listOf(1, 0, 0)), BlockColor.CYAN, 1.05),
        BlockShape("j-left", "J Left", listOf(listOf(1, 1, 1), listOf(0, 0, 1)), BlockColor.CYAN, 1.05),
        BlockShape("t-down", "T Down", listOf(listOf(1, 1, 1), listOf(0, 1, 0)), BlockColor.VIOLET, 1.0),
        BlockShape("t-up", "T Up", listOf(listOf(0, 1, 0), listOf(1, 1, 1)), BlockColor.VIOLET, 1.0),
        BlockShape("t-right", "T Right", listOf(listOf(1, 0), listOf(1, 1), listOf(1, 0)), BlockColor.VIOLET, 1.0),
        BlockShape("t-left", "T Left", listOf(listOf(0, 1), listOf(1, 1), listOf(0, 1)), BlockColor.VIOLET, 1.0),
        BlockShape("s-h", "S Horizontal", listOf(listOf(0, 1, 1), listOf(1, 1, 0)), BlockColor.CORAL, 0.95),
        BlockShape("z-h", "Z Horizontal", listOf(listOf(1, 1, 0), listOf(0, 1, 1)), BlockColor.CORAL, 0.95),
        BlockShape("s-v", "S Vertical", listOf(listOf(1, 0), listOf(1, 1), listOf(0, 1)), BlockColor.AMBER, 0.95),
        BlockShape("z-v", "Z Vertical", listOf(listOf(0, 1), listOf(1, 1), listOf(1, 0)), BlockColor.AMBER, 0.95)
    )

    fun createEmptyBoard(): List<List<BlockColor?>> =
        List(GRID_SIZE) { List(GRID_SIZE) { null } }

    fun canPlacePiece(
        board: List<List<BlockColor?>>,
        shape: BlockShape,
        anchorRow: Int,
        anchorCol: Int
    ): Boolean {
        for (r in 0 until shape.rows) {
            for (c in 0 until shape.cols) {
                if (shape.matrix[r][c] != 1) continue
                val targetR = anchorRow + r
                val targetC = anchorCol + c
                if (targetR !in 0 until GRID_SIZE || targetC !in 0 until GRID_SIZE) {
                    return false
                }
                if (board[targetR][targetC] != null) {
                    return false
                }
            }
        }
        return true
    }

    fun getShapeTargetCells(
        shape: BlockShape,
        anchorRow: Int,
        anchorCol: Int
    ): List<CellCoord> {
        val cells = mutableListOf<CellCoord>()
        for (r in 0 until shape.rows) {
            for (c in 0 until shape.cols) {
                if (shape.matrix[r][c] == 1) {
                    cells.add(CellCoord(anchorRow + r, anchorCol + c))
                }
            }
        }
        return cells
    }

    fun findCompletedLines(board: List<List<BlockColor?>>): Pair<List<Int>, List<Int>> {
        val clearedRows = mutableListOf<Int>()
        val clearedCols = mutableListOf<Int>()

        for (r in 0 until GRID_SIZE) {
            if ((0 until GRID_SIZE).all { c -> board[r][c] != null }) {
                clearedRows.add(r)
            }
        }

        for (c in 0 until GRID_SIZE) {
            if ((0 until GRID_SIZE).all { r -> board[r][c] != null }) {
                clearedCols.add(c)
            }
        }

        return clearedRows to clearedCols
    }

    fun getPlacementPreview(
        board: List<List<BlockColor?>>,
        shape: BlockShape,
        anchorRow: Int,
        anchorCol: Int
    ): PlacementPreview {
        if (!canPlacePiece(board, shape, anchorRow, anchorCol)) {
            return PlacementPreview(
                valid = false,
                anchorRow = anchorRow,
                anchorCol = anchorCol,
                targetCells = emptyList(),
                clearedRows = emptyList(),
                clearedCols = emptyList()
            )
        }

        val mutable = board.map { it.toMutableList() }
        val targetCells = getShapeTargetCells(shape, anchorRow, anchorCol)
        for (cell in targetCells) {
            mutable[cell.r][cell.c] = shape.color
        }
        val (rows, cols) = findCompletedLines(mutable)

        return PlacementPreview(
            valid = true,
            anchorRow = anchorRow,
            anchorCol = anchorCol,
            targetCells = targetCells,
            clearedRows = rows,
            clearedCols = cols
        )
    }

    fun getBaseLineScore(linesCleared: Int): Int {
        if (linesCleared <= 0) return 0
        return 10 * linesCleared * linesCleared
    }

    fun getPraiseLabel(linesCleared: Int, comboStreak: Int): PraiseLabel? {
        if (linesCleared <= 0) return null
        return when {
            linesCleared >= 4 || comboStreak >= 6 -> PraiseLabel.AMAZING
            linesCleared == 3 || comboStreak >= 4 -> PraiseLabel.EXCELLENT
            linesCleared == 2 || comboStreak >= 2 -> PraiseLabel.GREAT
            else -> PraiseLabel.GOOD
        }
    }

    fun buildBoardWithPlacedPiece(
        board: List<List<BlockColor?>>,
        shape: BlockShape,
        placedCells: List<CellCoord>
    ): List<List<BlockColor?>> {
        val mutable = board.map { it.toMutableList() }
        for (cell in placedCells) {
            mutable[cell.r][cell.c] = shape.color
        }
        return mutable.map { it.toList() }
    }

    fun placePiece(
        board: List<List<BlockColor?>>,
        shape: BlockShape,
        anchorRow: Int,
        anchorCol: Int,
        currentCombo: Int
    ): PlacementResult {
        if (!canPlacePiece(board, shape, anchorRow, anchorCol)) {
            return PlacementResult(
                valid = false,
                nextBoard = board,
                placedCells = emptyList(),
                clearedRows = emptyList(),
                clearedCols = emptyList(),
                linesCleared = 0,
                nextCombo = currentCombo,
                multiplier = 1,
                placementScore = 0,
                baseLineScore = 0,
                comboBonus = 0,
                totalEarned = 0,
                praise = null
            )
        }

        val mutable = board.map { it.toMutableList() }
        val placedCells = getShapeTargetCells(shape, anchorRow, anchorCol)
        for (cell in placedCells) {
            mutable[cell.r][cell.c] = shape.color
        }

        val (clearedRows, clearedCols) = findCompletedLines(mutable)
        val linesCleared = clearedRows.size + clearedCols.size

        for (r in clearedRows) {
            for (c in 0 until GRID_SIZE) {
                mutable[r][c] = null
            }
        }
        for (c in clearedCols) {
            for (r in 0 until GRID_SIZE) {
                mutable[r][c] = null
            }
        }

        val placementScore = placedCells.size
        val baseLineScore = getBaseLineScore(linesCleared)
        var nextCombo = 0
        var multiplier = 1
        var comboBonus = 0
        var praise: PraiseLabel? = null

        if (linesCleared > 0) {
            nextCombo = currentCombo + 1
            multiplier = min(nextCombo, MAX_COMBO_MULTIPLIER)
            comboBonus = if (nextCombo > 1) (nextCombo - 1) * 10 else 0
            praise = getPraiseLabel(linesCleared, nextCombo)
        }

        val totalEarned = placementScore + baseLineScore * multiplier + comboBonus

        return PlacementResult(
            valid = true,
            nextBoard = mutable.map { it.toList() },
            placedCells = placedCells,
            clearedRows = clearedRows,
            clearedCols = clearedCols,
            linesCleared = linesCleared,
            nextCombo = nextCombo,
            multiplier = multiplier,
            placementScore = placementScore,
            baseLineScore = baseLineScore,
            comboBonus = comboBonus,
            totalEarned = totalEarned,
            praise = praise
        )
    }

    fun canPieceFitAnywhere(
        board: List<List<BlockColor?>>,
        shape: BlockShape
    ): Boolean {
        for (r in 0..(GRID_SIZE - shape.rows)) {
            for (c in 0..(GRID_SIZE - shape.cols)) {
                if (canPlacePiece(board, shape, r, c)) {
                    return true
                }
            }
        }
        return false
    }

    fun canAnyPieceFit(
        board: List<List<BlockColor?>>,
        tray: List<TrayPiece?>
    ): Boolean = tray.any { piece -> piece != null && canPieceFitAnywhere(board, piece.shape) }

    private fun pickWeightedShape(pool: List<BlockShape>): BlockShape {
        val totalWeight = pool.sumOf { it.weight }
        var roll = Random.nextDouble() * totalWeight
        for (shape in pool) {
            roll -= shape.weight
            if (roll <= 0.0) return shape
        }
        return pool.last()
    }

    private fun createTrayPiece(shape: BlockShape): TrayPiece {
        val randomColor = BlockColor.entries[Random.nextInt(BlockColor.entries.size)]
        return TrayPiece(
            instanceId = UUID.randomUUID().toString(),
            shape = shape.copy(color = randomColor)
        )
    }

    fun generateTray(board: List<List<BlockColor?>>? = null): List<TrayPiece> {
        val generated = MutableList(TRAY_SIZE) {
            createTrayPiece(pickWeightedShape(shapeCatalog))
        }

        if (board != null && !canAnyPieceFit(board, generated)) {
            val fittingPool = shapeCatalog.filter { canPieceFitAnywhere(board, it) }
            if (fittingPool.isNotEmpty()) {
                val safeShape = pickWeightedShape(fittingPool)
                val replaceIndex = Random.nextInt(TRAY_SIZE)
                generated[replaceIndex] = createTrayPiece(safeShape)
            }
        }

        return generated
    }
}

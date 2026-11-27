export const GRID_SIZE = 8;
export const TRAY_SIZE = 3;
export const MAX_COMBO_MULTIPLIER = 8;

export type BlockColor =
  | 'coral'
  | 'amber'
  | 'emerald'
  | 'cyan'
  | 'blue'
  | 'violet'
  | 'orange';

export interface CellCoord {
  r: number;
  c: number;
}

export interface BlockShape {
  id: string;
  name: string;
  matrix: number[][]; // 1 = occupied, 0 = empty
  rows: number;
  cols: number;
  cellCount: number;
  color: BlockColor;
  weight: number;
}

export interface TrayPiece {
  instanceId: string;
  shape: BlockShape;
}

export type BoardGrid = (BlockColor | null)[][];

export type PraiseLabel = 'Good' | 'Great' | 'Excellent' | 'Amazing';

export interface PlacementPreview {
  valid: boolean;
  anchorRow: number;
  anchorCol: number;
  targetCells: CellCoord[];
  clearedRows: number[];
  clearedCols: number[];
}

export interface PlacementResult {
  valid: boolean;
  nextBoard: BoardGrid;
  placedCells: CellCoord[];
  clearedRows: number[];
  clearedCols: number[];
  linesCleared: number;
  nextCombo: number;
  multiplier: number;
  placementScore: number;
  baseLineScore: number;
  comboBonus: number;
  totalEarned: number;
  praise: PraiseLabel | null;
}

export const BLOCK_STYLES: Record<
  BlockColor,
  {
    bg: string;
    borderTop: string;
    borderBottom: string;
    innerGloss: string;
    ghostBg: string;
    ghostBorder: string;
    glow: string;
  }
> = {
  coral: {
    bg: 'bg-rose-500',
    borderTop: 'border-t-rose-300/90 border-l-rose-300/60',
    borderBottom: 'border-b-rose-800/90 border-r-rose-700/80',
    innerGloss: 'bg-rose-300/35',
    ghostBg: 'bg-rose-400/35',
    ghostBorder: 'border-rose-300/70',
    glow: 'shadow-[0_0_14px_rgba(244,63,94,0.45)]',
  },
  amber: {
    bg: 'bg-amber-400',
    borderTop: 'border-t-amber-200/95 border-l-amber-200/65',
    borderBottom: 'border-b-amber-700/90 border-r-amber-600/80',
    innerGloss: 'bg-amber-100/45',
    ghostBg: 'bg-amber-400/35',
    ghostBorder: 'border-amber-200/75',
    glow: 'shadow-[0_0_14px_rgba(251,191,36,0.45)]',
  },
  emerald: {
    bg: 'bg-emerald-500',
    borderTop: 'border-t-emerald-300/90 border-l-emerald-300/60',
    borderBottom: 'border-b-emerald-800/90 border-r-emerald-700/80',
    innerGloss: 'bg-emerald-200/35',
    ghostBg: 'bg-emerald-400/35',
    ghostBorder: 'border-emerald-300/70',
    glow: 'shadow-[0_0_14px_rgba(16,185,129,0.45)]',
  },
  cyan: {
    bg: 'bg-cyan-400',
    borderTop: 'border-t-cyan-200/95 border-l-cyan-200/65',
    borderBottom: 'border-b-cyan-700/90 border-r-cyan-600/80',
    innerGloss: 'bg-cyan-100/45',
    ghostBg: 'bg-cyan-400/35',
    ghostBorder: 'border-cyan-200/75',
    glow: 'shadow-[0_0_14px_rgba(34,211,238,0.45)]',
  },
  blue: {
    bg: 'bg-blue-500',
    borderTop: 'border-t-blue-300/90 border-l-blue-300/60',
    borderBottom: 'border-b-blue-800/90 border-r-blue-700/80',
    innerGloss: 'bg-blue-200/35',
    ghostBg: 'bg-blue-400/35',
    ghostBorder: 'border-blue-300/70',
    glow: 'shadow-[0_0_14px_rgba(59,130,246,0.45)]',
  },
  violet: {
    bg: 'bg-violet-500',
    borderTop: 'border-t-violet-300/90 border-l-violet-300/60',
    borderBottom: 'border-b-violet-800/90 border-r-violet-700/80',
    innerGloss: 'bg-violet-200/35',
    ghostBg: 'bg-violet-400/35',
    ghostBorder: 'border-violet-300/70',
    glow: 'shadow-[0_0_14px_rgba(139,92,246,0.45)]',
  },
  orange: {
    bg: 'bg-orange-500',
    borderTop: 'border-t-orange-300/90 border-l-orange-300/60',
    borderBottom: 'border-b-orange-800/90 border-r-orange-700/80',
    innerGloss: 'bg-orange-200/35',
    ghostBg: 'bg-orange-400/35',
    ghostBorder: 'border-orange-300/70',
    glow: 'shadow-[0_0_14px_rgba(249,115,22,0.45)]',
  },
};

export const ALL_COLORS: BlockColor[] = [
  'coral',
  'amber',
  'emerald',
  'cyan',
  'blue',
  'violet',
  'orange',
];

function defineShape(
  id: string,
  name: string,
  matrix: number[][],
  defaultColor: BlockColor,
  weight = 1
): BlockShape {
  const rows = matrix.length;
  const cols = matrix[0]?.length ?? 0;
  let cellCount = 0;
  for (const row of matrix) {
    for (const v of row) {
      if (v === 1) cellCount += 1;
    }
  }
  return { id, name, matrix, rows, cols, cellCount, color: defaultColor, weight };
}

export const SHAPE_CATALOG: BlockShape[] = [
  // Single & Line pieces
  defineShape('dot-1', 'Single', [[1]], 'amber', 0.8),
  defineShape('line-2h', 'Domino H', [[1, 1]], 'cyan', 1.2),
  defineShape('line-2v', 'Domino V', [[1], [1]], 'cyan', 1.2),
  defineShape('line-3h', 'Bar 3H', [[1, 1, 1]], 'blue', 1.4),
  defineShape('line-3v', 'Bar 3V', [[1], [1], [1]], 'blue', 1.4),
  defineShape('line-4h', 'Bar 4H', [[1, 1, 1, 1]], 'violet', 1.0),
  defineShape('line-4v', 'Bar 4V', [[1], [1], [1], [1]], 'violet', 1.0),
  defineShape('line-5h', 'Bar 5H', [[1, 1, 1, 1, 1]], 'coral', 0.65),
  defineShape('line-5v', 'Bar 5V', [[1], [1], [1], [1], [1]], 'coral', 0.65),

  // Squares & Rectangles
  defineShape(
    'sq-2x2',
    'Square 2x2',
    [
      [1, 1],
      [1, 1],
    ],
    'amber',
    1.5
  ),
  defineShape(
    'sq-3x3',
    'Square 3x3',
    [
      [1, 1, 1],
      [1, 1, 1],
      [1, 1, 1],
    ],
    'coral',
    0.75
  ),
  defineShape(
    'rect-2x3',
    'Block 2x3',
    [
      [1, 1, 1],
      [1, 1, 1],
    ],
    'emerald',
    0.8
  ),
  defineShape(
    'rect-3x2',
    'Block 3x2',
    [
      [1, 1],
      [1, 1],
      [1, 1],
    ],
    'emerald',
    0.8
  ),

  // Small 2x2 L-Corners
  defineShape(
    'corner-2-tl',
    'Corner TL',
    [
      [1, 1],
      [1, 0],
    ],
    'orange',
    1.1
  ),
  defineShape(
    'corner-2-tr',
    'Corner TR',
    [
      [1, 1],
      [0, 1],
    ],
    'orange',
    1.1
  ),
  defineShape(
    'corner-2-bl',
    'Corner BL',
    [
      [1, 0],
      [1, 1],
    ],
    'orange',
    1.1
  ),
  defineShape(
    'corner-2-br',
    'Corner BR',
    [
      [0, 1],
      [1, 1],
    ],
    'orange',
    1.1
  ),

  // Big 3x3 L-Corners
  defineShape(
    'corner-3-tl',
    'Big L TL',
    [
      [1, 1, 1],
      [1, 0, 0],
      [1, 0, 0],
    ],
    'emerald',
    0.85
  ),
  defineShape(
    'corner-3-tr',
    'Big L TR',
    [
      [1, 1, 1],
      [0, 0, 1],
      [0, 0, 1],
    ],
    'emerald',
    0.85
  ),
  defineShape(
    'corner-3-bl',
    'Big L BL',
    [
      [1, 0, 0],
      [1, 0, 0],
      [1, 1, 1],
    ],
    'emerald',
    0.85
  ),
  defineShape(
    'corner-3-br',
    'Big L BR',
    [
      [0, 0, 1],
      [0, 0, 1],
      [1, 1, 1],
    ],
    'emerald',
    0.85
  ),

  // Standard Tetromino L & J Shapes
  defineShape(
    'l-up',
    'L Up',
    [
      [1, 0],
      [1, 0],
      [1, 1],
    ],
    'blue',
    1.05
  ),
  defineShape(
    'j-up',
    'J Up',
    [
      [0, 1],
      [0, 1],
      [1, 1],
    ],
    'blue',
    1.05
  ),
  defineShape(
    'l-right',
    'L Right',
    [
      [1, 1, 1],
      [1, 0, 0],
    ],
    'cyan',
    1.05
  ),
  defineShape(
    'j-left',
    'J Left',
    [
      [1, 1, 1],
      [0, 0, 1],
    ],
    'cyan',
    1.05
  ),

  // T-Shapes
  defineShape(
    't-down',
    'T Down',
    [
      [1, 1, 1],
      [0, 1, 0],
    ],
    'violet',
    1.0
  ),
  defineShape(
    't-up',
    'T Up',
    [
      [0, 1, 0],
      [1, 1, 1],
    ],
    'violet',
    1.0
  ),
  defineShape(
    't-right',
    'T Right',
    [
      [1, 0],
      [1, 1],
      [1, 0],
    ],
    'violet',
    1.0
  ),
  defineShape(
    't-left',
    'T Left',
    [
      [0, 1],
      [1, 1],
      [0, 1],
    ],
    'violet',
    1.0
  ),

  // S & Z Shapes
  defineShape(
    's-h',
    'S Horizontal',
    [
      [0, 1, 1],
      [1, 1, 0],
    ],
    'coral',
    0.95
  ),
  defineShape(
    'z-h',
    'Z Horizontal',
    [
      [1, 1, 0],
      [0, 1, 1],
    ],
    'coral',
    0.95
  ),
  defineShape(
    's-v',
    'S Vertical',
    [
      [1, 0],
      [1, 1],
      [0, 1],
    ],
    'amber',
    0.95
  ),
  defineShape(
    'z-v',
    'Z Vertical',
    [
      [0, 1],
      [1, 1],
      [1, 0],
    ],
    'amber',
    0.95
  ),
];

export function createEmptyBoard(): BoardGrid {
  return Array.from({ length: GRID_SIZE }, () =>
    Array.from({ length: GRID_SIZE }, () => null)
  );
}

export function cloneBoard(board: BoardGrid): BoardGrid {
  return board.map((row) => [...row]);
}

export function canPlacePiece(
  board: BoardGrid,
  shape: BlockShape,
  anchorRow: number,
  anchorCol: number
): boolean {
  for (let r = 0; r < shape.rows; r++) {
    for (let c = 0; c < shape.cols; c++) {
      if (shape.matrix[r][c] !== 1) continue;
      const targetR = anchorRow + r;
      const targetC = anchorCol + c;
      if (
        targetR < 0 ||
        targetR >= GRID_SIZE ||
        targetC < 0 ||
        targetC >= GRID_SIZE
      ) {
        return false;
      }
      if (board[targetR][targetC] !== null) {
        return false;
      }
    }
  }
  return true;
}

export function getShapeTargetCells(
  shape: BlockShape,
  anchorRow: number,
  anchorCol: number
): CellCoord[] {
  const cells: CellCoord[] = [];
  for (let r = 0; r < shape.rows; r++) {
    for (let c = 0; c < shape.cols; c++) {
      if (shape.matrix[r][c] === 1) {
        cells.push({ r: anchorRow + r, c: anchorCol + c });
      }
    }
  }
  return cells;
}

export function findCompletedLines(board: BoardGrid): {
  clearedRows: number[];
  clearedCols: number[];
} {
  const clearedRows: number[] = [];
  const clearedCols: number[] = [];

  for (let r = 0; r < GRID_SIZE; r++) {
    let full = true;
    for (let c = 0; c < GRID_SIZE; c++) {
      if (board[r][c] === null) {
        full = false;
        break;
      }
    }
    if (full) clearedRows.push(r);
  }

  for (let c = 0; c < GRID_SIZE; c++) {
    let full = true;
    for (let r = 0; r < GRID_SIZE; r++) {
      if (board[r][c] === null) {
        full = false;
        break;
      }
    }
    if (full) clearedCols.push(c);
  }

  return { clearedRows, clearedCols };
}

export function getPlacementPreview(
  board: BoardGrid,
  shape: BlockShape,
  anchorRow: number,
  anchorCol: number
): PlacementPreview {
  const valid = canPlacePiece(board, shape, anchorRow, anchorCol);
  if (!valid) {
    return {
      valid: false,
      anchorRow,
      anchorCol,
      targetCells: [],
      clearedRows: [],
      clearedCols: [],
    };
  }

  const simulated = cloneBoard(board);
  const targetCells = getShapeTargetCells(shape, anchorRow, anchorCol);
  for (const cell of targetCells) {
    simulated[cell.r][cell.c] = shape.color;
  }

  const { clearedRows, clearedCols } = findCompletedLines(simulated);

  return {
    valid: true,
    anchorRow,
    anchorCol,
    targetCells,
    clearedRows,
    clearedCols,
  };
}

export function getBaseLineScore(linesCleared: number): number {
  if (linesCleared <= 0) return 0;
  // 1 line = 10, 2 lines = 40, 3 lines = 90, 4 lines = 160, n lines = 10 * n^2
  return 10 * linesCleared * linesCleared;
}

export function getPraiseLabel(
  linesCleared: number,
  comboStreak: number
): PraiseLabel | null {
  if (linesCleared <= 0) return null;
  if (linesCleared >= 4 || comboStreak >= 6) return 'Amazing';
  if (linesCleared === 3 || comboStreak >= 4) return 'Excellent';
  if (linesCleared === 2 || comboStreak >= 2) return 'Great';
  return 'Good';
}

export function placePiece(
  board: BoardGrid,
  shape: BlockShape,
  anchorRow: number,
  anchorCol: number,
  currentCombo: number
): PlacementResult {
  if (!canPlacePiece(board, shape, anchorRow, anchorCol)) {
    return {
      valid: false,
      nextBoard: board,
      placedCells: [],
      clearedRows: [],
      clearedCols: [],
      linesCleared: 0,
      nextCombo: currentCombo,
      multiplier: 1,
      placementScore: 0,
      baseLineScore: 0,
      comboBonus: 0,
      totalEarned: 0,
      praise: null,
    };
  }

  const nextBoard = cloneBoard(board);
  const placedCells = getShapeTargetCells(shape, anchorRow, anchorCol);
  for (const cell of placedCells) {
    nextBoard[cell.r][cell.c] = shape.color;
  }

  const { clearedRows, clearedCols } = findCompletedLines(nextBoard);
  const linesCleared = clearedRows.length + clearedCols.length;

  for (const r of clearedRows) {
    for (let c = 0; c < GRID_SIZE; c++) {
      nextBoard[r][c] = null;
    }
  }
  for (const c of clearedCols) {
    for (let r = 0; r < GRID_SIZE; r++) {
      nextBoard[r][c] = null;
    }
  }

  const placementScore = placedCells.length;
  const baseLineScore = getBaseLineScore(linesCleared);

  let nextCombo = 0;
  let multiplier = 1;
  let comboBonus = 0;
  let praise: PraiseLabel | null = null;

  if (linesCleared > 0) {
    nextCombo = currentCombo + 1;
    multiplier = Math.min(nextCombo, MAX_COMBO_MULTIPLIER);
    comboBonus = nextCombo > 1 ? (nextCombo - 1) * 10 : 0;
    praise = getPraiseLabel(linesCleared, nextCombo);
  }

  const totalEarned = placementScore + baseLineScore * multiplier + comboBonus;

  return {
    valid: true,
    nextBoard,
    placedCells,
    clearedRows,
    clearedCols,
    linesCleared,
    nextCombo,
    multiplier,
    placementScore,
    baseLineScore,
    comboBonus,
    totalEarned,
    praise,
  };
}

export function canPieceFitAnywhere(board: BoardGrid, shape: BlockShape): boolean {
  for (let r = 0; r <= GRID_SIZE - shape.rows; r++) {
    for (let c = 0; c <= GRID_SIZE - shape.cols; c++) {
      if (canPlacePiece(board, shape, r, c)) {
        return true;
      }
    }
  }
  return false;
}

export function canAnyPieceFit(
  board: BoardGrid,
  tray: (TrayPiece | null)[]
): boolean {
  for (const item of tray) {
    if (item && canPieceFitAnywhere(board, item.shape)) {
      return true;
    }
  }
  return false;
}

let pieceUidCounter = 0;

function pickWeightedShape(pool: BlockShape[]): BlockShape {
  const totalWeight = pool.reduce((sum, s) => sum + s.weight, 0);
  let roll = Math.random() * totalWeight;
  for (const s of pool) {
    roll -= s.weight;
    if (roll <= 0) {
      return s;
    }
  }
  return pool[pool.length - 1];
}

function randomizeShapeColor(shape: BlockShape): BlockShape {
  const color = ALL_COLORS[Math.floor(Math.random() * ALL_COLORS.length)];
  return { ...shape, color };
}

export function createTrayPiece(shape: BlockShape): TrayPiece {
  pieceUidCounter += 1;
  return {
    instanceId: `piece-${Date.now()}-${pieceUidCounter}-${Math.random().toString(36).slice(2, 6)}`,
    shape: randomizeShapeColor(shape),
  };
}

export function generateTray(board?: BoardGrid): TrayPiece[] {
  const tray: TrayPiece[] = [];

  for (let i = 0; i < TRAY_SIZE; i++) {
    const picked = pickWeightedShape(SHAPE_CATALOG);
    tray.push(createTrayPiece(picked));
  }

  // Fair play safeguard: if the board still has room for smaller shapes, ensure
  // at least 1 of the 3 freshly generated shapes is playable when possible.
  if (board && !canAnyPieceFit(board, tray)) {
    const fittingPool = SHAPE_CATALOG.filter((s) => canPieceFitAnywhere(board, s));
    if (fittingPool.length > 0) {
      const safeShape = pickWeightedShape(fittingPool);
      const replaceIndex = Math.floor(Math.random() * TRAY_SIZE);
      tray[replaceIndex] = createTrayPiece(safeShape);
    }
  }

  return tray;
}

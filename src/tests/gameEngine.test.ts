import test from 'node:test';
import assert from 'node:assert/strict';
import {
  BlockShape,
  GRID_SIZE,
  TRAY_SIZE,
  canAnyPieceFit,
  canPieceFitAnywhere,
  canPlacePiece,
  createEmptyBoard,
  generateTray,
  placePiece,
} from '../engine/gameEngine.ts';

const DOT: BlockShape = {
  id: 'dot-1',
  name: 'Single',
  matrix: [[1]],
  rows: 1,
  cols: 1,
  cellCount: 1,
  color: 'amber',
  weight: 1,
};

const LINE_4H: BlockShape = {
  id: 'line-4h',
  name: 'Bar 4H',
  matrix: [[1, 1, 1, 1]],
  rows: 1,
  cols: 4,
  cellCount: 4,
  color: 'cyan',
  weight: 1,
};

const SQ_2X2: BlockShape = {
  id: 'sq-2x2',
  name: 'Square 2x2',
  matrix: [
    [1, 1],
    [1, 1],
  ],
  rows: 2,
  cols: 2,
  cellCount: 4,
  color: 'emerald',
  weight: 1,
};

const SQ_3X3: BlockShape = {
  id: 'sq-3x3',
  name: 'Square 3x3',
  matrix: [
    [1, 1, 1],
    [1, 1, 1],
    [1, 1, 1],
  ],
  rows: 3,
  cols: 3,
  cellCount: 9,
  color: 'coral',
  weight: 1,
};

test('createEmptyBoard creates an 8x8 grid of nulls', () => {
  const board = createEmptyBoard();
  assert.equal(board.length, GRID_SIZE);
  for (const row of board) {
    assert.equal(row.length, GRID_SIZE);
    assert.ok(row.every((cell) => cell === null));
  }
});

test('canPlacePiece prevents out-of-bounds and overlapping placements', () => {
  const board = createEmptyBoard();
  assert.equal(canPlacePiece(board, LINE_4H, 0, 4), true);
  assert.equal(canPlacePiece(board, LINE_4H, 0, 5), false); // out of bounds right
  assert.equal(canPlacePiece(board, LINE_4H, -1, 0), false); // out of bounds top

  board[0][5] = 'blue';
  assert.equal(canPlacePiece(board, LINE_4H, 0, 3), false); // overlaps (0,5)
  assert.equal(canPlacePiece(board, LINE_4H, 0, 1), true);
});

test('1 line cleared awards 10 points plus placement points and Good praise', () => {
  const board = createEmptyBoard();
  for (let c = 0; c < 7; c++) {
    board[0][c] = 'blue';
  }
  const result = placePiece(board, DOT, 0, 7, 0);
  assert.equal(result.valid, true);
  assert.equal(result.linesCleared, 1);
  assert.equal(result.baseLineScore, 10);
  assert.equal(result.placementScore, 1);
  assert.equal(result.totalEarned, 11);
  assert.equal(result.nextCombo, 1);
  assert.equal(result.praise, 'Good');
  assert.ok(result.nextBoard[0].every((cell) => cell === null));
});

test('2 lines cleared simultaneously (row + col) awards 40 base points and Great praise', () => {
  const board = createEmptyBoard();
  for (let c = 0; c < GRID_SIZE; c++) {
    if (c !== 3) board[2][c] = 'coral';
  }
  for (let r = 0; r < GRID_SIZE; r++) {
    if (r !== 2) board[r][3] = 'coral';
  }

  const result = placePiece(board, DOT, 2, 3, 0);
  assert.equal(result.valid, true);
  assert.equal(result.linesCleared, 2);
  assert.equal(result.baseLineScore, 40);
  assert.equal(result.totalEarned, 41);
  assert.equal(result.praise, 'Great');
  assert.ok(result.nextBoard[2].every((cell) => cell === null));
  assert.ok(result.nextBoard.every((row) => row[3] === null));
});

test('3 lines cleared simultaneously awards 90 base points and Excellent praise', () => {
  const board = createEmptyBoard();
  // Fill rows 0 and 1 except cols 0..1, and col 0 except rows 0..1
  for (let c = 2; c < GRID_SIZE; c++) {
    board[0][c] = 'cyan';
    board[1][c] = 'cyan';
  }
  for (let r = 2; r < GRID_SIZE; r++) {
    board[r][0] = 'cyan';
  }

  const result = placePiece(board, SQ_2X2, 0, 0, 0);
  assert.equal(result.valid, true);
  assert.equal(result.linesCleared, 3);
  assert.equal(result.baseLineScore, 90);
  assert.equal(result.placementScore, 4);
  assert.equal(result.totalEarned, 94);
  assert.equal(result.praise, 'Excellent');
});

test('4 lines cleared simultaneously awards 160 base points and Amazing praise', () => {
  const board = createEmptyBoard();
  // Fill rows 0,1 and cols 0,1 except the top-left 2x2 corner
  for (let c = 2; c < GRID_SIZE; c++) {
    board[0][c] = 'violet';
    board[1][c] = 'violet';
  }
  for (let r = 2; r < GRID_SIZE; r++) {
    board[r][0] = 'violet';
    board[r][1] = 'violet';
  }

  const result = placePiece(board, SQ_2X2, 0, 0, 0);
  assert.equal(result.valid, true);
  assert.equal(result.linesCleared, 4);
  assert.equal(result.baseLineScore, 160);
  assert.equal(result.placementScore, 4);
  assert.equal(result.totalEarned, 164);
  assert.equal(result.praise, 'Amazing');
});

test('consecutive line clears scale combo multiplier up to 8x and reset when no line clears', () => {
  const board = createEmptyBoard();
  for (let c = 0; c < 7; c++) {
    board[0][c] = 'amber';
  }
  // Simulate already having a combo streak of 7 (next clear becomes 8x)
  const eighthClear = placePiece(board, DOT, 0, 7, 7);
  assert.equal(eighthClear.nextCombo, 8);
  assert.equal(eighthClear.multiplier, 8);
  assert.equal(eighthClear.comboBonus, 70);
  assert.equal(eighthClear.totalEarned, 1 + 10 * 8 + 70);

  // 9th consecutive clear stays capped at 8x multiplier
  const board2 = createEmptyBoard();
  for (let c = 0; c < 7; c++) {
    board2[1][c] = 'amber';
  }
  const ninthClear = placePiece(board2, DOT, 1, 7, 8);
  assert.equal(ninthClear.nextCombo, 9);
  assert.equal(ninthClear.multiplier, 8);

  // Non-clearing placement resets combo to 0
  const emptyBoard = createEmptyBoard();
  const nonClear = placePiece(emptyBoard, DOT, 3, 3, 5);
  assert.equal(nonClear.linesCleared, 0);
  assert.equal(nonClear.nextCombo, 0);
  assert.equal(nonClear.totalEarned, 1);
});

test('canAnyPieceFit accurately detects Game Over state', () => {
  const board = createEmptyBoard();
  // Checkerboard fill every even/odd pattern so no 2x2 or 3x3 fits, leaving isolated 1x1s
  for (let r = 0; r < GRID_SIZE; r++) {
    for (let c = 0; c < GRID_SIZE; c++) {
      if ((r + c) % 2 === 0) {
        board[r][c] = 'blue';
      }
    }
  }

  assert.equal(canPieceFitAnywhere(board, SQ_2X2), false);
  assert.equal(canPieceFitAnywhere(board, SQ_3X3), false);
  assert.equal(canPieceFitAnywhere(board, DOT), true);

  const stuckTray = [
    { instanceId: 'a', shape: SQ_2X2 },
    { instanceId: 'b', shape: SQ_3X3 },
    null,
  ];
  assert.equal(canAnyPieceFit(board, stuckTray), false);

  const playableTray = [
    { instanceId: 'a', shape: SQ_2X2 },
    { instanceId: 'b', shape: DOT },
    null,
  ];
  assert.equal(canAnyPieceFit(board, playableTray), true);
});

test('generateTray returns 3 valid pieces', () => {
  const board = createEmptyBoard();
  const tray = generateTray(board);
  assert.equal(tray.length, TRAY_SIZE);
  for (const piece of tray) {
    assert.ok(piece.instanceId.length > 0);
    assert.ok(piece.shape.cellCount >= 1);
  }
});

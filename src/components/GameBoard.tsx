import React from 'react';
import {
  BoardGrid,
  BlockColor,
  GRID_SIZE,
  PlacementPreview,
  PraiseLabel,
} from '../engine/gameEngine';
import { BlockTile } from './BlockTile';

export interface FloatingScoreEvent {
  id: number;
  points: number;
  praise: PraiseLabel | null;
  multiplier: number;
  xPercent: number;
  yPercent: number;
}

interface GameBoardProps {
  board: BoardGrid;
  boardRef: React.RefObject<HTMLDivElement | null>;
  preview: PlacementPreview | null;
  previewColor: BlockColor | null;
  clearingRows: number[];
  clearingCols: number[];
  justPlacedKeys: Set<string>;
  floatingEvents: FloatingScoreEvent[];
}

export const GameBoard: React.FC<GameBoardProps> = ({
  board,
  boardRef,
  preview,
  previewColor,
  clearingRows,
  clearingCols,
  justPlacedKeys,
  floatingEvents,
}) => {
  const previewCellSet = new Set<string>();
  if (preview?.valid) {
    for (const cell of preview.targetCells) {
      previewCellSet.add(`${cell.r}-${cell.c}`);
    }
  }

  const previewClearRowSet = new Set(preview?.clearedRows ?? []);
  const previewClearColSet = new Set(preview?.clearedCols ?? []);
  const activeClearRowSet = new Set(clearingRows);
  const activeClearColSet = new Set(clearingCols);

  return (
    <div className="relative w-full max-w-[420px] mx-auto px-3 flex items-center justify-center">
      <div className="relative w-full aspect-square rounded-2xl bg-[#162038] p-2 sm:p-2.5 border border-slate-700/70 shadow-xl">
        {/* 8x8 Grid */}
        <div
          ref={boardRef}
          role="grid"
          aria-label="8 by 8 puzzle board"
          className="grid grid-cols-8 grid-rows-8 gap-1 sm:gap-1.5 w-full h-full touch-none"
        >
          {board.map((row, r) =>
            row.map((cellColor, c) => {
              const key = `${r}-${c}`;
              const isGhost = previewCellSet.has(key);
              const isClearing =
                activeClearRowSet.has(r) || activeClearColSet.has(c);
              const isWillClear =
                Boolean(preview?.valid) &&
                (previewClearRowSet.has(r) || previewClearColSet.has(c));
              const isJustPlaced = justPlacedKeys.has(key);

              return (
                <div
                  key={key}
                  role="gridcell"
                  className={`relative w-full h-full rounded-[6px] sm:rounded-[7px] transition-colors duration-100 ${
                    cellColor
                      ? 'bg-transparent'
                      : isWillClear
                        ? 'bg-amber-400/15 border border-amber-300/35'
                        : 'bg-[#0C1324] border border-slate-800/90'
                  }`}
                >
                  {cellColor && (
                    <BlockTile
                      color={cellColor}
                      isClearing={isClearing}
                      isJustPlaced={isJustPlaced}
                      isWillClearHighlight={isWillClear}
                    />
                  )}
                  {!cellColor && isGhost && previewColor && (
                    <BlockTile color={previewColor} isGhost />
                  )}
                </div>
              );
            })
          )}
        </div>

        {/* Floating Score & Praise Feedback Layer */}
        <div
          aria-live="polite"
          className="pointer-events-none absolute inset-0 overflow-visible z-20"
        >
          {floatingEvents.map((ev) => (
            <React.Fragment key={ev.id}>
              <div
                style={{
                  left: `${Math.min(82, Math.max(18, ev.xPercent))}%`,
                  top: `${Math.min(82, Math.max(18, ev.yPercent))}%`,
                }}
                className="absolute animate-float-score flex flex-col items-center"
              >
                <span className="font-display text-xl sm:text-2xl font-extrabold text-white drop-shadow-[0_2px_6px_rgba(0,0,0,0.85)] tabular-nums whitespace-nowrap">
                  +{ev.points}
                </span>
                {ev.multiplier >= 2 && (
                  <span className="font-display text-xs sm:text-sm font-bold text-amber-300 drop-shadow-[0_2px_4px_rgba(0,0,0,0.85)] whitespace-nowrap">
                    {ev.multiplier}x Combo
                  </span>
                )}
              </div>

              {ev.praise && (
                <div
                  style={{ left: '50%', top: '42%' }}
                  className="absolute animate-praise-banner"
                >
                  <span
                    className={`font-display text-3xl sm:text-4xl font-extrabold tracking-tight drop-shadow-[0_4px_12px_rgba(0,0,0,0.85)] whitespace-nowrap ${
                      ev.praise === 'Amazing'
                        ? 'text-amber-300'
                        : ev.praise === 'Excellent'
                          ? 'text-cyan-300'
                          : ev.praise === 'Great'
                            ? 'text-emerald-300'
                            : 'text-white'
                    }`}
                  >
                    {ev.praise}!
                  </span>
                </div>
              )}
            </React.Fragment>
          ))}
        </div>
      </div>
    </div>
  );
};

export { GRID_SIZE };

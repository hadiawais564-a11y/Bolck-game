import React from 'react';
import {
  BoardGrid,
  TrayPiece,
  canPieceFitAnywhere,
} from '../engine/gameEngine';
import { BlockTile } from './BlockTile';

interface BlockTrayProps {
  tray: (TrayPiece | null)[];
  board: BoardGrid;
  activeDragInstanceId: string | null;
  trayGenerationKey: number;
  disabled: boolean;
  onStartDrag: (
    piece: TrayPiece,
    slotIndex: number,
    e: React.PointerEvent<HTMLDivElement>
  ) => void;
}

export const BlockTray: React.FC<BlockTrayProps> = ({
  tray,
  board,
  activeDragInstanceId,
  trayGenerationKey,
  disabled,
  onStartDrag,
}) => {
  return (
    <section
      aria-label="Available blocks"
      className="w-full max-w-[440px] mx-auto px-3 pb-3 pt-1"
    >
      <div className="grid grid-cols-3 gap-2.5 sm:gap-3 bg-slate-900/75 border border-slate-800/90 rounded-2xl p-2.5 sm:p-3 min-h-[108px] sm:min-h-[124px]">
        {tray.map((piece, idx) => {
          if (!piece) {
            return (
              <div
                key={`empty-${idx}`}
                className="flex items-center justify-center rounded-xl bg-slate-950/35 border border-slate-800/40"
              />
            );
          }

          const isBeingDragged = activeDragInstanceId === piece.instanceId;
          const canFit = canPieceFitAnywhere(board, piece.shape);
          const maxDim = Math.max(piece.shape.rows, piece.shape.cols);
          const previewCellPx =
            maxDim >= 5 ? 14 : maxDim === 4 ? 17 : maxDim === 3 ? 20 : 23;

          return (
            <div
              key={`${trayGenerationKey}-${piece.instanceId}`}
              role="button"
              tabIndex={disabled ? -1 : 0}
              aria-label={`${piece.shape.name} block${canFit ? '' : ' (no space available)'}`}
              onPointerDown={(e) => {
                if (disabled || isBeingDragged) return;
                onStartDrag(piece, idx, e);
              }}
              style={{ animationDelay: `${idx * 45}ms` }}
              className={`animate-tray-deal relative flex items-center justify-center rounded-xl bg-slate-950/45 border border-slate-800/70 min-h-[92px] sm:min-h-[104px] touch-none select-none transition-transform duration-150 ${
                disabled
                  ? 'opacity-50 cursor-not-allowed'
                  : 'cursor-grab active:cursor-grabbing hover:bg-slate-800/45'
              } ${isBeingDragged ? 'opacity-20 scale-95' : ''} ${
                !canFit ? 'opacity-45 grayscale-[40%]' : ''
              }`}
            >
              <div
                style={{
                  display: 'grid',
                  gridTemplateColumns: `repeat(${piece.shape.cols}, ${previewCellPx}px)`,
                  gridTemplateRows: `repeat(${piece.shape.rows}, ${previewCellPx}px)`,
                  gap: '2px',
                }}
              >
                {piece.shape.matrix.map((row, r) =>
                  row.map((val, c) => (
                    <div key={`${r}-${c}`} className="w-full h-full">
                      {val === 1 ? (
                        <BlockTile color={piece.shape.color} />
                      ) : null}
                    </div>
                  ))
                )}
              </div>
            </div>
          );
        })}
      </div>
    </section>
  );
};

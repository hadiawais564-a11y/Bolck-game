import React from 'react';
import { BLOCK_STYLES, BlockColor } from '../engine/gameEngine';

interface BlockTileProps {
  color: BlockColor;
  isGhost?: boolean;
  isClearing?: boolean;
  isJustPlaced?: boolean;
  isWillClearHighlight?: boolean;
  className?: string;
}

export const BlockTile: React.FC<BlockTileProps> = React.memo(
  ({
    color,
    isGhost = false,
    isClearing = false,
    isJustPlaced = false,
    isWillClearHighlight = false,
    className = '',
  }) => {
    const style = BLOCK_STYLES[color];

    if (isGhost) {
      return (
        <div
          className={`w-full h-full rounded-[6px] sm:rounded-[7px] border-2 ${style.ghostBg} ${style.ghostBorder} transition-transform duration-75 ${className}`}
        />
      );
    }

    return (
      <div
        className={`relative w-full h-full rounded-[6px] sm:rounded-[7px] border-t-[3px] border-l-[2px] border-b-[3px] border-r-[2px] ${style.bg} ${style.borderTop} ${style.borderBottom} ${
          isWillClearHighlight ? `${style.glow} brightness-125` : 'shadow-sm'
        } ${isJustPlaced ? 'animate-block-place' : ''} ${
          isClearing ? 'animate-line-clear' : ''
        } overflow-hidden ${className}`}
      >
        {/* Top specular bevel */}
        <div
          className={`absolute inset-x-[3px] top-[2px] h-[22%] rounded-full ${style.innerGloss} pointer-events-none`}
        />
        {/* Subtle inner square facet */}
        <div className="absolute inset-[24%] rounded-[3px] bg-white/10 pointer-events-none" />
      </div>
    );
  }
);

BlockTile.displayName = 'BlockTile';

import React from 'react';
import { Crown, RotateCcw, Home, Trophy } from 'lucide-react';

interface GameOverModalProps {
  score: number;
  highScore: number;
  isNewBest: boolean;
  linesClearedTotal: number;
  bestCombo: number;
  onPlayAgain: () => void;
  onMainMenu: () => void;
}

export const GameOverModal: React.FC<GameOverModalProps> = ({
  score,
  highScore,
  isNewBest,
  linesClearedTotal,
  bestCombo,
  onPlayAgain,
  onMainMenu,
}) => {
  return (
    <div
      role="dialog"
      aria-modal="true"
      aria-labelledby="game-over-title"
      className="fixed inset-0 z-50 flex items-center justify-center bg-slate-950/80 backdrop-blur-sm p-4"
    >
      <div className="w-full max-w-sm rounded-3xl bg-[#131D35] border border-slate-700/80 p-6 shadow-2xl flex flex-col items-center text-center">
        <div className="w-14 h-14 rounded-2xl bg-slate-800/90 border border-slate-700/80 flex items-center justify-center mb-4">
          {isNewBest ? (
            <Trophy className="w-7 h-7 text-amber-400" />
          ) : (
            <Crown className="w-7 h-7 text-amber-400" />
          )}
        </div>

        <p className="text-xs font-semibold tracking-wider text-slate-400 uppercase mb-1">
          BLOCK BLAST MASTER
        </p>
        <h2
          id="game-over-title"
          className="font-display text-3xl font-extrabold text-white tracking-tight"
        >
          No Moves Left
        </h2>

        {isNewBest && (
          <p className="mt-1.5 text-sm font-bold text-amber-300">
            New High Score!
          </p>
        )}

        {/* Score summary */}
        <div className="w-full mt-5 rounded-2xl bg-[#0B1120] border border-slate-800 p-4 flex flex-col gap-3">
          <div className="flex items-center justify-between">
            <span className="text-sm text-slate-400">Final Score</span>
            <span className="font-display text-2xl font-extrabold text-white tabular-nums">
              {score.toLocaleString()}
            </span>
          </div>
          <div className="h-px bg-slate-800" />
          <div className="flex items-center justify-between">
            <span className="text-sm text-slate-400 flex items-center gap-1.5">
              <Crown className="w-4 h-4 text-amber-400" />
              Highest Score
            </span>
            <span className="font-display text-xl font-bold text-amber-300 tabular-nums">
              {highScore.toLocaleString()}
            </span>
          </div>
        </div>

        <div className="mt-3 flex items-center justify-center gap-3 text-xs text-slate-400 tabular-nums">
          <span>{linesClearedTotal} lines cleared</span>
          <span aria-hidden="true">·</span>
          <span>Best combo {bestCombo > 1 ? `${Math.min(bestCombo, 8)}x` : '1x'}</span>
        </div>

        <div className="w-full mt-6 flex flex-col gap-2.5">
          <button
            type="button"
            onClick={onPlayAgain}
            className="w-full min-h-[48px] px-5 py-3 rounded-2xl bg-emerald-500 hover:bg-emerald-400 active:scale-[0.98] text-slate-950 font-display font-bold text-base flex items-center justify-center gap-2 shadow-lg shadow-emerald-500/20 transition whitespace-nowrap"
          >
            <RotateCcw className="w-5 h-5" />
            Play Again
          </button>

          <button
            type="button"
            onClick={onMainMenu}
            className="w-full min-h-[44px] px-5 py-2.5 rounded-2xl bg-slate-800 hover:bg-slate-700 active:scale-[0.98] text-slate-200 font-semibold text-sm flex items-center justify-center gap-2 border border-slate-700/70 transition whitespace-nowrap"
          >
            <Home className="w-4 h-4" />
            Main Menu
          </button>
        </div>
      </div>
    </div>
  );
};

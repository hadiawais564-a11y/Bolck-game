import React from 'react';
import {
  Crown,
  Pause,
  RotateCcw,
  Volume2,
  VolumeX,
  Music,
} from 'lucide-react';

interface ScoreHeaderProps {
  score: number;
  highScore: number;
  combo: number;
  soundEnabled: boolean;
  musicEnabled: boolean;
  onToggleSound: () => void;
  onToggleMusic: () => void;
  onPause: () => void;
  onRestart: () => void;
}

export const ScoreHeader: React.FC<ScoreHeaderProps> = ({
  score,
  highScore,
  combo,
  soundEnabled,
  musicEnabled,
  onToggleSound,
  onToggleMusic,
  onPause,
  onRestart,
}) => {
  const multiplier = combo > 1 ? Math.min(combo, 8) : 0;

  return (
    <header className="w-full max-w-[460px] mx-auto px-3 pt-2.5 pb-1.5 flex flex-col gap-2">
      {/* Top utility row: Title + Action controls */}
      <div className="flex items-center justify-between gap-2">
        <div className="flex items-center gap-2 min-w-0">
          <div
            aria-hidden="true"
            className="grid grid-cols-2 gap-0.5 w-6 h-6 p-0.5 rounded-md bg-slate-800/90 border border-slate-700/70 shrink-0"
          >
            <span className="rounded-[2px] bg-rose-500" />
            <span className="rounded-[2px] bg-amber-400" />
            <span className="rounded-[2px] bg-cyan-400" />
            <span className="rounded-[2px] bg-emerald-500" />
          </div>
          <h1 className="font-display text-sm sm:text-base font-extrabold tracking-wide text-white truncate">
            BLOCK BLAST MASTER
          </h1>
        </div>

        <div className="flex items-center gap-1.5 shrink-0">
          <button
            type="button"
            onClick={onToggleSound}
            aria-label={soundEnabled ? 'Mute sound effects' : 'Unmute sound effects'}
            title={soundEnabled ? 'Sound FX On' : 'Sound FX Off'}
            className="min-h-[44px] min-w-[44px] flex items-center justify-center rounded-xl bg-slate-800/80 hover:bg-slate-700/90 active:scale-95 text-slate-200 border border-slate-700/60 transition"
          >
            {soundEnabled ? (
              <Volume2 className="w-4 h-4 text-cyan-300" />
            ) : (
              <VolumeX className="w-4 h-4 text-slate-500" />
            )}
          </button>

          <button
            type="button"
            onClick={onToggleMusic}
            aria-label={musicEnabled ? 'Mute background music' : 'Unmute background music'}
            title={musicEnabled ? 'Music On' : 'Music Off'}
            className="min-h-[44px] min-w-[44px] flex items-center justify-center rounded-xl bg-slate-800/80 hover:bg-slate-700/90 active:scale-95 text-slate-200 border border-slate-700/60 transition relative"
          >
            <Music
              className={`w-4 h-4 ${musicEnabled ? 'text-amber-300' : 'text-slate-500'}`}
            />
            {!musicEnabled && (
              <span
                aria-hidden="true"
                className="absolute w-5 h-[2px] bg-slate-400 rotate-45 rounded-full"
              />
            )}
          </button>

          <button
            type="button"
            onClick={onRestart}
            aria-label="Restart Game"
            title="Restart Game"
            className="min-h-[44px] min-w-[44px] flex items-center justify-center rounded-xl bg-slate-800/80 hover:bg-slate-700/90 active:scale-95 text-slate-200 border border-slate-700/60 transition"
          >
            <RotateCcw className="w-4 h-4" />
          </button>

          <button
            type="button"
            onClick={onPause}
            aria-label="Pause Game"
            title="Pause Game"
            className="min-h-[44px] min-w-[44px] flex items-center justify-center rounded-xl bg-slate-800/80 hover:bg-slate-700/90 active:scale-95 text-slate-200 border border-slate-700/60 transition"
          >
            <Pause className="w-4 h-4" />
          </button>
        </div>
      </div>

      {/* Score & Best Score readout */}
      <div className="grid grid-cols-2 gap-3 bg-slate-900/85 border border-slate-800 rounded-2xl px-4 py-2.5 shadow-sm">
        <div className="flex flex-col justify-center">
          <span className="text-[11px] font-medium text-slate-400 tracking-wide">
            Score
          </span>
          <div className="flex items-baseline gap-2">
            <span className="font-display text-2xl sm:text-3xl font-extrabold text-white tabular-nums leading-tight">
              {score.toLocaleString()}
            </span>
            {multiplier >= 2 && (
              <span className="text-xs font-bold text-amber-400 tabular-nums whitespace-nowrap">
                {multiplier}x Combo
              </span>
            )}
          </div>
        </div>

        <div className="flex flex-col items-end justify-center border-l border-slate-800/90 pl-3">
          <span className="flex items-center gap-1 text-[11px] font-medium text-slate-400 tracking-wide">
            <Crown className="w-3.5 h-3.5 text-amber-400" />
            Best
          </span>
          <span className="font-display text-2xl sm:text-3xl font-extrabold text-amber-300 tabular-nums leading-tight">
            {highScore.toLocaleString()}
          </span>
        </div>
      </div>
    </header>
  );
};

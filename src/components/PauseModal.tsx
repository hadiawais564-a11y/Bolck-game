import React from 'react';
import { Play, RotateCcw, Home, Volume2, VolumeX, Music } from 'lucide-react';

interface PauseModalProps {
  score: number;
  highScore: number;
  soundEnabled: boolean;
  musicEnabled: boolean;
  onResume: () => void;
  onRestart: () => void;
  onMainMenu: () => void;
  onToggleSound: () => void;
  onToggleMusic: () => void;
}

export const PauseModal: React.FC<PauseModalProps> = ({
  score,
  highScore,
  soundEnabled,
  musicEnabled,
  onResume,
  onRestart,
  onMainMenu,
  onToggleSound,
  onToggleMusic,
}) => {
  return (
    <div
      role="dialog"
      aria-modal="true"
      aria-labelledby="pause-modal-title"
      className="fixed inset-0 z-50 flex items-center justify-center bg-slate-950/80 backdrop-blur-sm p-4"
    >
      <div className="w-full max-w-sm rounded-3xl bg-[#131D35] border border-slate-700/80 p-6 shadow-2xl flex flex-col items-center text-center">
        <p className="text-xs font-semibold tracking-wider text-slate-400 uppercase mb-1">
          BLOCK BLAST MASTER
        </p>
        <h2
          id="pause-modal-title"
          className="font-display text-2xl font-extrabold text-white"
        >
          Game Paused
        </h2>

        <div className="mt-2 flex items-center gap-3 text-xs text-slate-400 tabular-nums">
          <span>Score {score.toLocaleString()}</span>
          <span aria-hidden="true">·</span>
          <span>Best {highScore.toLocaleString()}</span>
        </div>

        {/* Audio Toggles */}
        <div className="w-full grid grid-cols-2 gap-2.5 mt-5">
          <button
            type="button"
            onClick={onToggleSound}
            className="min-h-[44px] px-3 py-2 rounded-xl bg-slate-800/90 hover:bg-slate-700/90 border border-slate-700/70 flex items-center justify-center gap-2 text-sm font-medium text-slate-200 transition whitespace-nowrap"
          >
            {soundEnabled ? (
              <Volume2 className="w-4 h-4 text-cyan-300" />
            ) : (
              <VolumeX className="w-4 h-4 text-slate-500" />
            )}
            <span>SFX {soundEnabled ? 'On' : 'Off'}</span>
          </button>

          <button
            type="button"
            onClick={onToggleMusic}
            className="min-h-[44px] px-3 py-2 rounded-xl bg-slate-800/90 hover:bg-slate-700/90 border border-slate-700/70 flex items-center justify-center gap-2 text-sm font-medium text-slate-200 transition whitespace-nowrap"
          >
            <Music
              className={`w-4 h-4 ${musicEnabled ? 'text-amber-300' : 'text-slate-500'}`}
            />
            <span>Music {musicEnabled ? 'On' : 'Off'}</span>
          </button>
        </div>

        {/* Primary Controls */}
        <div className="w-full mt-5 flex flex-col gap-2.5">
          <button
            type="button"
            onClick={onResume}
            className="w-full min-h-[48px] px-5 py-3 rounded-2xl bg-amber-400 hover:bg-amber-300 active:scale-[0.98] text-slate-950 font-display font-bold text-base flex items-center justify-center gap-2 shadow-lg shadow-amber-400/20 transition whitespace-nowrap"
          >
            <Play className="w-5 h-5 fill-current" />
            Resume Game
          </button>

          <button
            type="button"
            onClick={onRestart}
            className="w-full min-h-[44px] px-5 py-2.5 rounded-2xl bg-slate-800 hover:bg-slate-700 active:scale-[0.98] text-slate-100 font-semibold text-sm flex items-center justify-center gap-2 border border-slate-700/70 transition whitespace-nowrap"
          >
            <RotateCcw className="w-4 h-4" />
            New Game
          </button>

          <button
            type="button"
            onClick={onMainMenu}
            className="w-full min-h-[44px] px-5 py-2.5 rounded-2xl bg-transparent hover:bg-slate-800/70 active:scale-[0.98] text-slate-300 font-medium text-sm flex items-center justify-center gap-2 transition whitespace-nowrap"
          >
            <Home className="w-4 h-4" />
            Main Menu
          </button>
        </div>
      </div>
    </div>
  );
};

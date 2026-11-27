import React from 'react';
import { Crown, Play, RotateCcw, Volume2, VolumeX, Music } from 'lucide-react';
import { BlockTile } from './BlockTile';
import { PWAInstallButton } from './PWAInstallButton';
import { AndroidBuildsSection } from './AndroidBuildsModal';

interface MainMenuProps {
  highScore: number;
  hasSavedSession: boolean;
  savedScore: number;
  soundEnabled: boolean;
  musicEnabled: boolean;
  onStartNewGame: () => void;
  onResumeSavedGame: () => void;
  onToggleSound: () => void;
  onToggleMusic: () => void;
}

export const MainMenu: React.FC<MainMenuProps> = ({
  highScore,
  hasSavedSession,
  savedScore,
  soundEnabled,
  musicEnabled,
  onStartNewGame,
  onResumeSavedGame,
  onToggleSound,
  onToggleMusic,
}) => {
  return (
    <main className="min-h-[100dvh] w-full flex flex-col items-center justify-center px-4 py-6">
      <div className="w-full max-w-md lg:max-w-4xl grid grid-cols-1 lg:grid-cols-2 gap-6 lg:gap-10 items-center">
        {/* Brand & Emblem Column */}
        <section className="flex flex-col items-center lg:items-start text-center lg:text-left">
          <div className="grid grid-cols-3 gap-1.5 p-2.5 rounded-2xl bg-[#131D35] border border-slate-700/80 shadow-xl mb-5">
            <div className="w-9 h-9">
              <BlockTile color="coral" />
            </div>
            <div className="w-9 h-9">
              <BlockTile color="amber" />
            </div>
            <div className="w-9 h-9" />
            <div className="w-9 h-9">
              <BlockTile color="cyan" />
            </div>
            <div className="w-9 h-9">
              <BlockTile color="emerald" />
            </div>
            <div className="w-9 h-9">
              <BlockTile color="blue" />
            </div>
          </div>

          <h1 className="font-display text-4xl sm:text-5xl font-extrabold tracking-tight text-white leading-[1.05] text-balance">
            BLOCK BLAST
            <span className="block text-amber-400">MASTER</span>
          </h1>

          <p className="mt-3 text-sm sm:text-base text-slate-300 max-w-sm leading-relaxed">
            Drag blocks onto the 8x8 board, clear full rows or columns, and
            chain consecutive clears for up to 8x combo multipliers.
          </p>

          <div className="mt-5 flex items-center gap-3 text-sm text-slate-300">
            <Crown className="w-5 h-5 text-amber-400 shrink-0" />
            <span className="text-slate-400">Highest Score</span>
            <span className="font-display text-xl font-extrabold text-amber-300 tabular-nums">
              {highScore.toLocaleString()}
            </span>
          </div>
        </section>

        {/* Action & Controls Card */}
        <section className="w-full rounded-3xl bg-[#131D35] border border-slate-800 p-6 shadow-2xl flex flex-col gap-4">
          {hasSavedSession && (
            <button
              type="button"
              onClick={onResumeSavedGame}
              className="w-full min-h-[52px] px-6 py-3.5 rounded-2xl bg-amber-400 hover:bg-amber-300 active:scale-[0.98] text-slate-950 font-display font-extrabold text-lg flex items-center justify-center gap-2.5 shadow-lg shadow-amber-400/20 transition whitespace-nowrap"
            >
              <Play className="w-5 h-5 fill-current" />
              <span>Resume Game ({savedScore.toLocaleString()})</span>
            </button>
          )}

          <button
            type="button"
            onClick={onStartNewGame}
            className={`w-full min-h-[52px] px-6 py-3.5 rounded-2xl active:scale-[0.98] font-display font-extrabold text-lg flex items-center justify-center gap-2.5 transition whitespace-nowrap ${
              hasSavedSession
                ? 'bg-emerald-500 hover:bg-emerald-400 text-slate-950 shadow-lg shadow-emerald-500/15'
                : 'bg-amber-400 hover:bg-amber-300 text-slate-950 shadow-lg shadow-amber-400/20'
            }`}
          >
            {hasSavedSession ? (
              <RotateCcw className="w-5 h-5" />
            ) : (
              <Play className="w-5 h-5 fill-current" />
            )}
            <span>{hasSavedSession ? 'New Game' : 'Start Game'}</span>
          </button>

          {/* Audio Preferences */}
          <div className="grid grid-cols-2 gap-2.5 pt-1">
            <button
              type="button"
              onClick={onToggleSound}
              className="min-h-[44px] px-3 py-2 rounded-xl bg-[#0B1120] hover:bg-slate-800/80 border border-slate-800 flex items-center justify-center gap-2 text-sm font-medium text-slate-200 transition whitespace-nowrap"
            >
              {soundEnabled ? (
                <Volume2 className="w-4 h-4 text-cyan-300" />
              ) : (
                <VolumeX className="w-4 h-4 text-slate-500" />
              )}
              <span>Sound {soundEnabled ? 'On' : 'Off'}</span>
            </button>

            <button
              type="button"
              onClick={onToggleMusic}
              className="min-h-[44px] px-3 py-2 rounded-xl bg-[#0B1120] hover:bg-slate-800/80 border border-slate-800 flex items-center justify-center gap-2 text-sm font-medium text-slate-200 transition whitespace-nowrap"
            >
              <Music
                className={`w-4 h-4 ${musicEnabled ? 'text-amber-300' : 'text-slate-500'}`}
              />
              <span>Music {musicEnabled ? 'On' : 'Off'}</span>
            </button>
          </div>

          <PWAInstallButton />

          <AndroidBuildsSection />

          {/* Clean Scoring Guide */}
          <div className="mt-1 pt-4 border-t border-slate-800/90 flex flex-col gap-1.5 text-xs text-slate-400">
            <div className="flex items-center justify-between">
              <span>1 / 2 / 3 / 4 Lines</span>
              <span className="font-semibold text-slate-200 tabular-nums">
                10 / 40 / 90 / 160 pts
              </span>
            </div>
            <div className="flex items-center justify-between">
              <span>Consecutive Clears</span>
              <span className="font-semibold text-amber-300 tabular-nums">
                Up to 8x Combo Bonus
              </span>
            </div>
          </div>
        </section>
      </div>
    </main>
  );
};

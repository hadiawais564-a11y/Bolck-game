import React, { useEffect, useState } from 'react';
import { BlockTile } from './BlockTile';

interface SplashScreenProps {
  onComplete: () => void;
}

export const SplashScreen: React.FC<SplashScreenProps> = ({ onComplete }) => {
  const [progress, setProgress] = useState(18);

  useEffect(() => {
    const t1 = window.setTimeout(() => setProgress(64), 180);
    const t2 = window.setTimeout(() => setProgress(100), 520);
    const t3 = window.setTimeout(onComplete, 860);
    return () => {
      window.clearTimeout(t1);
      window.clearTimeout(t2);
      window.clearTimeout(t3);
    };
  }, [onComplete]);

  return (
    <div className="fixed inset-0 z-50 bg-[#0B1120] flex flex-col items-center justify-center px-6">
      <div className="grid grid-cols-2 gap-2 p-3 rounded-2xl bg-[#131D35] border border-slate-700/80 shadow-2xl mb-6">
        <div className="w-10 h-10">
          <BlockTile color="coral" isJustPlaced />
        </div>
        <div className="w-10 h-10">
          <BlockTile color="amber" isJustPlaced />
        </div>
        <div className="w-10 h-10">
          <BlockTile color="cyan" isJustPlaced />
        </div>
        <div className="w-10 h-10">
          <BlockTile color="emerald" isJustPlaced />
        </div>
      </div>

      <h1 className="font-display text-3xl sm:text-4xl font-extrabold tracking-tight text-white text-center">
        BLOCK BLAST <span className="text-amber-400">MASTER</span>
      </h1>

      <div className="w-56 h-2 rounded-full bg-slate-800 overflow-hidden mt-6">
        <div
          className="h-full bg-amber-400 rounded-full transition-all duration-300 ease-out"
          style={{ width: `${progress}%` }}
        />
      </div>

      <button
        type="button"
        onClick={onComplete}
        className="mt-5 text-xs font-medium text-slate-400 hover:text-slate-200 min-h-[44px] px-4"
      >
        Tap to continue
      </button>
    </div>
  );
};

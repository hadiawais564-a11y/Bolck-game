import React, { useCallback, useEffect, useRef, useState } from 'react';
import {
  BoardGrid,
  GRID_SIZE,
  MAX_COMBO_MULTIPLIER,
  PlacementPreview,
  TrayPiece,
  canAnyPieceFit,
  cloneBoard,
  createEmptyBoard,
  generateTray,
  getShapeTargetCells,
  placePiece,
} from './engine/gameEngine';
import {
  clearSavedSession,
  loadAudioSettings,
  loadHighScore,
  loadSavedSession,
  saveGameSession,
  saveHighScore,
  saveMusicEnabled,
  saveSoundEnabled,
} from './storage/gameStorage';
import { soundEngine } from './audio/soundEngine';
import { ScoreHeader } from './components/ScoreHeader';
import { FloatingScoreEvent, GameBoard } from './components/GameBoard';
import { BlockTray } from './components/BlockTray';
import { BlockTile } from './components/BlockTile';
import { GameOverModal } from './components/GameOverModal';
import { PauseModal } from './components/PauseModal';
import { MainMenu } from './components/MainMenu';
import { SplashScreen } from './components/SplashScreen';
import { OfflineIndicator } from './components/PWAInstallButton';

type ScreenState = 'SPLASH' | 'MENU' | 'PLAYING' | 'PAUSED' | 'GAME_OVER';

interface ActiveDrag {
  piece: TrayPiece;
  slotIndex: number;
  clientX: number;
  clientY: number;
  pointerType: string;
  pointerId: number;
  cellSize: number;
}

const TOUCH_LIFT_PX = -68;

export default function App() {
  const initialAudio = loadAudioSettings();
  const initialSaved = loadSavedSession();

  const [screen, setScreen] = useState<ScreenState>('SPLASH');
  const [board, setBoard] = useState<BoardGrid>(() => createEmptyBoard());
  const [displayBoard, setDisplayBoard] = useState<BoardGrid>(() =>
    createEmptyBoard()
  );
  const [tray, setTray] = useState<(TrayPiece | null)[]>(() => generateTray());
  const [trayGenerationKey, setTrayGenerationKey] = useState(1);

  const [score, setScore] = useState(0);
  const [highScore, setHighScore] = useState<number>(() => loadHighScore());
  const [isNewBest, setIsNewBest] = useState(false);
  const [combo, setCombo] = useState(0);
  const [bestCombo, setBestCombo] = useState(1);
  const [linesClearedTotal, setLinesClearedTotal] = useState(0);

  const [soundEnabled, setSoundEnabled] = useState(initialAudio.soundEnabled);
  const [musicEnabled, setMusicEnabled] = useState(initialAudio.musicEnabled);
  const [savedSessionSnapshot, setSavedSessionSnapshot] = useState(() =>
    initialSaved
  );

  const [activeDrag, setActiveDrag] = useState<ActiveDrag | null>(null);
  const [preview, setPreview] = useState<PlacementPreview | null>(null);
  const [clearingRows, setClearingRows] = useState<number[]>([]);
  const [clearingCols, setClearingCols] = useState<number[]>([]);
  const [justPlacedKeys, setJustPlacedKeys] = useState<Set<string>>(
    () => new Set()
  );
  const [floatingEvents, setFloatingEvents] = useState<FloatingScoreEvent[]>(
    []
  );

  const boardDomRef = useRef<HTMLDivElement | null>(null);
  const boardRef = useRef<BoardGrid>(board);
  const trayRef = useRef<(TrayPiece | null)[]>(tray);
  const scoreRef = useRef(score);
  const highScoreRef = useRef(highScore);
  const comboRef = useRef(combo);
  const bestComboRef = useRef(bestCombo);
  const linesTotalRef = useRef(linesClearedTotal);
  const activeDragRef = useRef<ActiveDrag | null>(null);
  const previewRef = useRef<PlacementPreview | null>(null);

  const clearAnimTimerRef = useRef<number | null>(null);
  const placeAnimTimerRef = useRef<number | null>(null);
  const gameOverTimerRef = useRef<number | null>(null);
  const floatingIdRef = useRef(0);

  boardRef.current = board;
  trayRef.current = tray;
  scoreRef.current = score;
  highScoreRef.current = highScore;
  comboRef.current = combo;
  bestComboRef.current = bestCombo;
  linesTotalRef.current = linesClearedTotal;
  activeDragRef.current = activeDrag;
  previewRef.current = preview;

  // Sync audio engine state on mount
  useEffect(() => {
    soundEngine.setSoundEnabled(soundEnabled);
    soundEngine.setMusicEnabled(musicEnabled);
  }, [soundEnabled, musicEnabled]);

  // Manage background music lifecycle based on screen and visibility
  useEffect(() => {
    const syncMusic = () => {
      if (
        !document.hidden &&
        screen === 'PLAYING' &&
        musicEnabled
      ) {
        soundEngine.startMusic();
      } else {
        soundEngine.stopMusic();
      }
    };

    syncMusic();
    document.addEventListener('visibilitychange', syncMusic);
    return () => {
      document.removeEventListener('visibilitychange', syncMusic);
    };
  }, [screen, musicEnabled]);

  const cancelPendingTimers = useCallback(() => {
    if (clearAnimTimerRef.current !== null) {
      window.clearTimeout(clearAnimTimerRef.current);
      clearAnimTimerRef.current = null;
    }
    if (placeAnimTimerRef.current !== null) {
      window.clearTimeout(placeAnimTimerRef.current);
      placeAnimTimerRef.current = null;
    }
    if (gameOverTimerRef.current !== null) {
      window.clearTimeout(gameOverTimerRef.current);
      gameOverTimerRef.current = null;
    }
  }, []);

  useEffect(() => cancelPendingTimers, [cancelPendingTimers]);

  const handleToggleSound = useCallback(() => {
    soundEngine.unlock();
    setSoundEnabled((prev) => {
      const next = !prev;
      soundEngine.setSoundEnabled(next);
      saveSoundEnabled(next);
      if (next) soundEngine.playButtonClick();
      return next;
    });
  }, []);

  const handleToggleMusic = useCallback(() => {
    soundEngine.unlock();
    setMusicEnabled((prev) => {
      const next = !prev;
      soundEngine.setMusicEnabled(next);
      saveMusicEnabled(next);
      soundEngine.playButtonClick();
      if (next && screen === 'PLAYING') {
        soundEngine.startMusic();
      }
      return next;
    });
  }, [screen]);

  const startFreshGame = useCallback(() => {
    soundEngine.unlock();
    soundEngine.playButtonClick();
    cancelPendingTimers();

    const freshBoard = createEmptyBoard();
    const freshTray = generateTray(freshBoard);

    setBoard(freshBoard);
    setDisplayBoard(freshBoard);
    setTray(freshTray);
    setTrayGenerationKey((k) => k + 1);
    setScore(0);
    setCombo(0);
    setBestCombo(1);
    setLinesClearedTotal(0);
    setIsNewBest(false);
    setClearingRows([]);
    setClearingCols([]);
    setJustPlacedKeys(new Set());
    setFloatingEvents([]);
    setActiveDrag(null);
    setPreview(null);

    saveGameSession({
      board: freshBoard,
      tray: freshTray,
      score: 0,
      combo: 0,
      linesClearedTotal: 0,
      bestCombo: 1,
      updatedAt: Date.now(),
    });
    setSavedSessionSnapshot(loadSavedSession());
    setScreen('PLAYING');
  }, [cancelPendingTimers]);

  const resumeSavedGame = useCallback(() => {
    soundEngine.unlock();
    soundEngine.playButtonClick();
    const saved = loadSavedSession();
    if (!saved) {
      startFreshGame();
      return;
    }
    cancelPendingTimers();
    setBoard(saved.board);
    setDisplayBoard(saved.board);
    setTray(saved.tray);
    setTrayGenerationKey((k) => k + 1);
    setScore(saved.score);
    setCombo(saved.combo);
    setBestCombo(saved.bestCombo ?? 1);
    setLinesClearedTotal(saved.linesClearedTotal ?? 0);
    setIsNewBest(false);
    setClearingRows([]);
    setClearingCols([]);
    setJustPlacedKeys(new Set());
    setFloatingEvents([]);
    setActiveDrag(null);
    setPreview(null);
    setScreen('PLAYING');
  }, [cancelPendingTimers, startFreshGame]);

  const goToMainMenu = useCallback(() => {
    soundEngine.playButtonClick();
    setActiveDrag(null);
    setPreview(null);
    setSavedSessionSnapshot(loadSavedSession());
    setScreen('MENU');
  }, []);

  const computeDragPreview = useCallback(
    (drag: ActiveDrag): PlacementPreview | null => {
      const el = boardDomRef.current;
      if (!el) return null;
      const rect = el.getBoundingClientRect();
      if (rect.width <= 0) return null;

      const cellSize = rect.width / GRID_SIZE;
      const liftY = drag.pointerType === 'touch' ? TOUCH_LIFT_PX : 0;

      const pieceWidthPx = drag.piece.shape.cols * cellSize;
      const pieceHeightPx = drag.piece.shape.rows * cellSize;

      const pieceLeft = drag.clientX - pieceWidthPx / 2;
      const pieceTop = drag.clientY + liftY - pieceHeightPx / 2;

      const anchorCol = Math.round((pieceLeft - rect.left) / cellSize);
      const anchorRow = Math.round((pieceTop - rect.top) / cellSize);

      // Ignore distant drags far outside board edges
      if (
        anchorRow < -2 ||
        anchorRow > GRID_SIZE + 1 ||
        anchorCol < -2 ||
        anchorCol > GRID_SIZE + 1
      ) {
        return null;
      }

      // Compute preview against authoritative boardRef
      const currentBoard = boardRef.current;
      const targetCells = getShapeTargetCells(
        drag.piece.shape,
        anchorRow,
        anchorCol
      );
      if (targetCells.length === 0) return null;

      // Check strict placement validity
      for (const cell of targetCells) {
        if (
          cell.r < 0 ||
          cell.r >= GRID_SIZE ||
          cell.c < 0 ||
          cell.c >= GRID_SIZE ||
          currentBoard[cell.r][cell.c] !== null
        ) {
          return {
            valid: false,
            anchorRow,
            anchorCol,
            targetCells: [],
            clearedRows: [],
            clearedCols: [],
          };
        }
      }

      // Simulate line completions for visual clear preview
      const sim = cloneBoard(currentBoard);
      for (const cell of targetCells) {
        sim[cell.r][cell.c] = drag.piece.shape.color;
      }

      const clearedRows: number[] = [];
      const clearedCols: number[] = [];
      for (let r = 0; r < GRID_SIZE; r++) {
        if (sim[r].every((v) => v !== null)) clearedRows.push(r);
      }
      for (let c = 0; c < GRID_SIZE; c++) {
        let full = true;
        for (let r = 0; r < GRID_SIZE; r++) {
          if (sim[r][c] === null) {
            full = false;
            break;
          }
        }
        if (full) clearedCols.push(c);
      }

      return {
        valid: true,
        anchorRow,
        anchorCol,
        targetCells,
        clearedRows,
        clearedCols,
      };
    },
    []
  );

  const commitDrop = useCallback(
    (drag: ActiveDrag, currentPreview: PlacementPreview | null) => {
      if (!currentPreview || !currentPreview.valid) {
        const el = boardDomRef.current;
        if (el) {
          const rect = el.getBoundingClientRect();
          const liftY = drag.pointerType === 'touch' ? TOUCH_LIFT_PX : 0;
          const cy = drag.clientY + liftY;
          if (
            drag.clientX >= rect.left &&
            drag.clientX <= rect.right &&
            cy >= rect.top &&
            cy <= rect.bottom
          ) {
            soundEngine.playInvalid();
          }
        }
        return;
      }

      const currentBoard = boardRef.current;
      const result = placePiece(
        currentBoard,
        drag.piece.shape,
        currentPreview.anchorRow,
        currentPreview.anchorCol,
        comboRef.current
      );

      if (!result.valid) {
        soundEngine.playInvalid();
        return;
      }

      // Build intermediate display board with newly placed cells before line clear burst
      const preClearBoard = cloneBoard(currentBoard);
      for (const cell of result.placedCells) {
        preClearBoard[cell.r][cell.c] = drag.piece.shape.color;
      }

      // Update authoritative board immediately so consecutive moves never collide
      setBoard(result.nextBoard);

      // Update placed animation keys
      const placedSet = new Set(
        result.placedCells.map((cell) => `${cell.r}-${cell.c}`)
      );
      setJustPlacedKeys(placedSet);
      if (placeAnimTimerRef.current !== null) {
        window.clearTimeout(placeAnimTimerRef.current);
      }
      placeAnimTimerRef.current = window.setTimeout(() => {
        setJustPlacedKeys(new Set());
      }, 220);

      // Handle line clear burst vs immediate display update
      if (result.linesCleared > 0) {
        if (clearAnimTimerRef.current !== null) {
          window.clearTimeout(clearAnimTimerRef.current);
        }
        setDisplayBoard(preClearBoard);
        setClearingRows(result.clearedRows);
        setClearingCols(result.clearedCols);
        soundEngine.playLineClear(result.linesCleared, result.nextCombo);

        clearAnimTimerRef.current = window.setTimeout(() => {
          setDisplayBoard(result.nextBoard);
          setClearingRows([]);
          setClearingCols([]);
          clearAnimTimerRef.current = null;
        }, 240);
      } else {
        if (clearAnimTimerRef.current !== null) {
          window.clearTimeout(clearAnimTimerRef.current);
          clearAnimTimerRef.current = null;
          setClearingRows([]);
          setClearingCols([]);
        }
        setDisplayBoard(result.nextBoard);
        soundEngine.playPlace();
      }

      // Update scores, combo, and stats
      const newScore = scoreRef.current + result.totalEarned;
      setScore(newScore);

      let newHigh = highScoreRef.current;
      if (newScore > newHigh) {
        newHigh = newScore;
        setHighScore(newHigh);
        setIsNewBest(true);
        saveHighScore(newHigh);
      }

      setCombo(result.nextCombo);
      const updatedBestCombo = Math.max(bestComboRef.current, result.nextCombo);
      setBestCombo(updatedBestCombo);

      const updatedLinesTotal = linesTotalRef.current + result.linesCleared;
      setLinesClearedTotal(updatedLinesTotal);

      // Floating score feedback centered over the placed piece
      const avgRow =
        currentPreview.anchorRow + drag.piece.shape.rows / 2;
      const avgCol =
        currentPreview.anchorCol + drag.piece.shape.cols / 2;
      floatingIdRef.current += 1;
      const evId = floatingIdRef.current;
      const newEvent: FloatingScoreEvent = {
        id: evId,
        points: result.totalEarned,
        praise: result.praise,
        multiplier: result.multiplier,
        xPercent: (avgCol / GRID_SIZE) * 100,
        yPercent: (avgRow / GRID_SIZE) * 100,
      };
      setFloatingEvents((prev) => [...prev.slice(-3), newEvent]);
      window.setTimeout(() => {
        setFloatingEvents((prev) => prev.filter((item) => item.id !== evId));
      }, 1050);

      // Update tray and generate 3 new pieces when empty
      const nextTray = [...trayRef.current];
      nextTray[drag.slotIndex] = null;
      const allUsed = nextTray.every((item) => item === null);
      const resolvedTray = allUsed
        ? generateTray(result.nextBoard)
        : nextTray;

      setTray(resolvedTray);
      if (allUsed) {
        setTrayGenerationKey((k) => k + 1);
        window.setTimeout(() => soundEngine.playTrayDeal(), 120);
      }

      // Check Game Over
      const hasMove = canAnyPieceFit(result.nextBoard, resolvedTray);
      if (!hasMove) {
        clearSavedSession();
        setSavedSessionSnapshot(null);
        if (gameOverTimerRef.current !== null) {
          window.clearTimeout(gameOverTimerRef.current);
        }
        gameOverTimerRef.current = window.setTimeout(() => {
          soundEngine.playGameOver();
          setScreen('GAME_OVER');
        }, 480);
      } else {
        saveGameSession({
          board: result.nextBoard,
          tray: resolvedTray,
          score: newScore,
          combo: result.nextCombo,
          linesClearedTotal: updatedLinesTotal,
          bestCombo: updatedBestCombo,
          updatedAt: Date.now(),
        });
      }
    },
    []
  );

  // Global pointer move & up listeners while dragging
  useEffect(() => {
    if (!activeDrag) return;

    const handlePointerMove = (e: PointerEvent) => {
      if (e.pointerId !== activeDragRef.current?.pointerId) return;
      const updated: ActiveDrag = {
        ...activeDragRef.current,
        clientX: e.clientX,
        clientY: e.clientY,
      };
      activeDragRef.current = updated;
      setActiveDrag(updated);
      const nextPrev = computeDragPreview(updated);
      previewRef.current = nextPrev;
      setPreview(nextPrev);
    };

    const handlePointerUp = (e: PointerEvent) => {
      const currentDrag = activeDragRef.current;
      if (!currentDrag || e.pointerId !== currentDrag.pointerId) return;

      const finalDrag: ActiveDrag = {
        ...currentDrag,
        clientX: e.clientX,
        clientY: e.clientY,
      };
      const finalPreview = computeDragPreview(finalDrag);

      activeDragRef.current = null;
      previewRef.current = null;
      setActiveDrag(null);
      setPreview(null);

      commitDrop(finalDrag, finalPreview);
    };

    window.addEventListener('pointermove', handlePointerMove, { passive: true });
    window.addEventListener('pointerup', handlePointerUp);
    window.addEventListener('pointercancel', handlePointerUp);

    return () => {
      window.removeEventListener('pointermove', handlePointerMove);
      window.removeEventListener('pointerup', handlePointerUp);
      window.removeEventListener('pointercancel', handlePointerUp);
    };
  }, [activeDrag?.pointerId, computeDragPreview, commitDrop]);

  const handleStartDrag = useCallback(
    (
      piece: TrayPiece,
      slotIndex: number,
      e: React.PointerEvent<HTMLDivElement>
    ) => {
      if (screen !== 'PLAYING') return;
      e.preventDefault();
      soundEngine.unlock();
      soundEngine.playPickup();

      const boardRect = boardDomRef.current?.getBoundingClientRect();
      const cellSize = boardRect && boardRect.width > 0 ? boardRect.width / GRID_SIZE : 42;

      const drag: ActiveDrag = {
        piece,
        slotIndex,
        clientX: e.clientX,
        clientY: e.clientY,
        pointerType: e.pointerType || 'mouse',
        pointerId: e.pointerId,
        cellSize,
      };

      activeDragRef.current = drag;
      setActiveDrag(drag);
      const initialPrev = computeDragPreview(drag);
      previewRef.current = initialPrev;
      setPreview(initialPrev);
    },
    [screen, computeDragPreview]
  );

  if (screen === 'SPLASH') {
    return <SplashScreen onComplete={() => setScreen('MENU')} />;
  }

  if (screen === 'MENU') {
    return (
      <>
        <MainMenu
          highScore={highScore}
          hasSavedSession={Boolean(savedSessionSnapshot)}
          savedScore={savedSessionSnapshot?.score ?? 0}
          soundEnabled={soundEnabled}
          musicEnabled={musicEnabled}
          onStartNewGame={startFreshGame}
          onResumeSavedGame={resumeSavedGame}
          onToggleSound={handleToggleSound}
          onToggleMusic={handleToggleMusic}
        />
        <OfflineIndicator />
      </>
    );
  }

  const activeMultiplier = combo > 1 ? Math.min(combo, MAX_COMBO_MULTIPLIER) : 1;

  return (
    <div className="min-h-[100dvh] w-full flex flex-col justify-between bg-[radial-gradient(ellipse_at_top,#172544_0%,#0B1120_65%)] overflow-hidden">
      <div className="w-full max-w-5xl mx-auto flex-1 flex flex-col lg:flex-row items-center justify-center lg:gap-10 px-0 sm:px-4 py-1 sm:py-3">
        {/* Primary Play Column */}
        <div className="w-full max-w-[460px] flex-1 lg:flex-none flex flex-col justify-between lg:justify-center gap-2 sm:gap-3 h-full lg:h-auto">
          <ScoreHeader
            score={score}
            highScore={highScore}
            combo={combo}
            soundEnabled={soundEnabled}
            musicEnabled={musicEnabled}
            onToggleSound={handleToggleSound}
            onToggleMusic={handleToggleMusic}
            onPause={() => {
              soundEngine.playButtonClick();
              setScreen('PAUSED');
            }}
            onRestart={startFreshGame}
          />

          <GameBoard
            board={displayBoard}
            boardRef={boardDomRef}
            preview={preview}
            previewColor={activeDrag?.piece.shape.color ?? null}
            clearingRows={clearingRows}
            clearingCols={clearingCols}
            justPlacedKeys={justPlacedKeys}
            floatingEvents={floatingEvents}
          />

          <BlockTray
            tray={tray}
            board={board}
            activeDragInstanceId={activeDrag?.piece.instanceId ?? null}
            trayGenerationKey={trayGenerationKey}
            disabled={screen !== 'PLAYING'}
            onStartDrag={handleStartDrag}
          />
        </div>

        {/* Desktop Strategy & Combo Panel (hidden on mobile to preserve 100dvh play space) */}
        <aside className="hidden lg:flex w-72 flex-col gap-4 rounded-3xl bg-[#131D35]/90 border border-slate-800 p-6 shadow-xl">
          <div>
            <h2 className="font-display text-lg font-bold text-white">
              Match &amp; Combo
            </h2>
            <p className="mt-1 text-xs text-slate-400 leading-relaxed">
              Place blocks anywhere on the 8x8 grid without rotating. Fill full
              rows or columns to clear them.
            </p>
          </div>

          <div className="h-px bg-slate-800" />

          <div className="flex flex-col gap-2.5 text-sm">
            <div className="flex items-center justify-between">
              <span className="text-slate-400">Combo Multiplier</span>
              <span className="font-display font-bold text-amber-300 tabular-nums">
                {activeMultiplier}x / 8x
              </span>
            </div>
            <div className="flex items-center justify-between">
              <span className="text-slate-400">Lines Cleared</span>
              <span className="font-display font-bold text-white tabular-nums">
                {linesClearedTotal}
              </span>
            </div>
            <div className="flex items-center justify-between">
              <span className="text-slate-400">Best Streak</span>
              <span className="font-display font-bold text-cyan-300 tabular-nums">
                {Math.min(bestCombo, 8)}x
              </span>
            </div>
          </div>

          <div className="h-px bg-slate-800" />

          <div className="flex flex-col gap-1.5 text-xs text-slate-400">
            <div className="flex justify-between">
              <span>1 Line</span>
              <span className="text-slate-200 font-semibold tabular-nums">10 pts</span>
            </div>
            <div className="flex justify-between">
              <span>2 Lines</span>
              <span className="text-slate-200 font-semibold tabular-nums">40 pts</span>
            </div>
            <div className="flex justify-between">
              <span>3 Lines</span>
              <span className="text-slate-200 font-semibold tabular-nums">90 pts</span>
            </div>
            <div className="flex justify-between">
              <span>4+ Lines</span>
              <span className="text-amber-300 font-semibold tabular-nums">160+ pts</span>
            </div>
          </div>

          <button
            type="button"
            onClick={goToMainMenu}
            className="mt-2 min-h-[44px] w-full rounded-xl bg-slate-800 hover:bg-slate-700 text-slate-200 text-sm font-semibold border border-slate-700/70 transition"
          >
            Back to Menu
          </button>
        </aside>
      </div>

      {/* Floating Dragged Block Overlay */}
      {activeDrag && (
        <div
          aria-hidden="true"
          style={{
            position: 'fixed',
            left: activeDrag.clientX,
            top:
              activeDrag.clientY +
              (activeDrag.pointerType === 'touch' ? TOUCH_LIFT_PX : 0),
            transform: 'translate(-50%, -50%) scale(0.98)',
            pointerEvents: 'none',
            zIndex: 60,
          }}
        >
          <div
            style={{
              display: 'grid',
              gridTemplateColumns: `repeat(${activeDrag.piece.shape.cols}, ${Math.max(24, activeDrag.cellSize - 4)}px)`,
              gridTemplateRows: `repeat(${activeDrag.piece.shape.rows}, ${Math.max(24, activeDrag.cellSize - 4)}px)`,
              gap: '4px',
              filter: 'drop-shadow(0 12px 18px rgba(0, 0, 0, 0.55))',
            }}
          >
            {activeDrag.piece.shape.matrix.map((row, r) =>
              row.map((val, c) => (
                <div key={`drag-${r}-${c}`} className="w-full h-full">
                  {val === 1 ? (
                    <BlockTile color={activeDrag.piece.shape.color} />
                  ) : null}
                </div>
              ))
            )}
          </div>
        </div>
      )}

      {screen === 'PAUSED' && (
        <PauseModal
          score={score}
          highScore={highScore}
          soundEnabled={soundEnabled}
          musicEnabled={musicEnabled}
          onResume={() => {
            soundEngine.playButtonClick();
            setScreen('PLAYING');
          }}
          onRestart={startFreshGame}
          onMainMenu={goToMainMenu}
          onToggleSound={handleToggleSound}
          onToggleMusic={handleToggleMusic}
        />
      )}

      {screen === 'GAME_OVER' && (
        <GameOverModal
          score={score}
          highScore={highScore}
          isNewBest={isNewBest}
          linesClearedTotal={linesClearedTotal}
          bestCombo={bestCombo}
          onPlayAgain={startFreshGame}
          onMainMenu={goToMainMenu}
        />
      )}

      <OfflineIndicator />
    </div>
  );
}

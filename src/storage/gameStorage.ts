import { BoardGrid, TrayPiece } from '../engine/gameEngine';

const STORAGE_KEYS = {
  HIGH_SCORE: 'bbm_high_score_v1',
  SOUND_ENABLED: 'bbm_sound_enabled_v1',
  MUSIC_ENABLED: 'bbm_music_enabled_v1',
  SAVED_SESSION: 'bbm_saved_session_v1',
} as const;

export interface SavedGameSession {
  board: BoardGrid;
  tray: (TrayPiece | null)[];
  score: number;
  combo: number;
  linesClearedTotal: number;
  bestCombo: number;
  updatedAt: number;
}

function safeGetItem(key: string): string | null {
  try {
    if (typeof window === 'undefined' || !window.localStorage) return null;
    return window.localStorage.getItem(key);
  } catch {
    return null;
  }
}

function safeSetItem(key: string, value: string): void {
  try {
    if (typeof window === 'undefined' || !window.localStorage) return;
    window.localStorage.setItem(key, value);
  } catch {
    // Ignore storage quota or private-mode errors gracefully
  }
}

function safeRemoveItem(key: string): void {
  try {
    if (typeof window === 'undefined' || !window.localStorage) return;
    window.localStorage.removeItem(key);
  } catch {
    // Ignore errors gracefully
  }
}

export function loadHighScore(): number {
  const raw = safeGetItem(STORAGE_KEYS.HIGH_SCORE);
  if (!raw) return 0;
  const parsed = Number.parseInt(raw, 10);
  return Number.isFinite(parsed) && parsed >= 0 ? parsed : 0;
}

export function saveHighScore(score: number): void {
  const current = loadHighScore();
  if (score > current) {
    safeSetItem(STORAGE_KEYS.HIGH_SCORE, String(Math.floor(score)));
  }
}

export function loadAudioSettings(): { soundEnabled: boolean; musicEnabled: boolean } {
  const soundRaw = safeGetItem(STORAGE_KEYS.SOUND_ENABLED);
  const musicRaw = safeGetItem(STORAGE_KEYS.MUSIC_ENABLED);
  return {
    soundEnabled: soundRaw === null ? true : soundRaw === 'true',
    musicEnabled: musicRaw === null ? true : musicRaw === 'true',
  };
}

export function saveSoundEnabled(enabled: boolean): void {
  safeSetItem(STORAGE_KEYS.SOUND_ENABLED, String(enabled));
}

export function saveMusicEnabled(enabled: boolean): void {
  safeSetItem(STORAGE_KEYS.MUSIC_ENABLED, String(enabled));
}

export function loadSavedSession(): SavedGameSession | null {
  const raw = safeGetItem(STORAGE_KEYS.SAVED_SESSION);
  if (!raw) return null;
  try {
    const parsed = JSON.parse(raw) as SavedGameSession;
    if (
      !parsed ||
      !Array.isArray(parsed.board) ||
      parsed.board.length !== 8 ||
      !Array.isArray(parsed.tray) ||
      parsed.tray.length !== 3 ||
      typeof parsed.score !== 'number'
    ) {
      return null;
    }
    return parsed;
  } catch {
    return null;
  }
}

export function saveGameSession(session: SavedGameSession): void {
  safeSetItem(STORAGE_KEYS.SAVED_SESSION, JSON.stringify(session));
}

export function clearSavedSession(): void {
  safeRemoveItem(STORAGE_KEYS.SAVED_SESSION);
}

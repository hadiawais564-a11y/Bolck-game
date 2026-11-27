// Pure Web Audio API synthesizer for zero-latency offline sound effects and background music

class SoundEngine {
  private ctx: AudioContext | null = null;
  private soundEnabled = true;
  private musicEnabled = true;
  private musicTimer: number | null = null;
  private musicStep = 0;
  private isMusicRunning = false;

  // Pleasant calm pentatonic puzzle melody (MIDI note frequencies)
  private readonly melodyNotes = [
    523.25, // C5
    659.25, // E5
    783.99, // G5
    659.25, // E5
    587.33, // D5
    783.99, // G5
    880.0,  // A5
    783.99, // G5
    523.25, // C5
    587.33, // D5
    659.25, // E5
    783.99, // G5
    659.25, // E5
    587.33, // D5
    523.25, // C5
    392.0,  // G4
  ];

  private readonly bassNotes = [
    130.81, // C3
    130.81,
    146.83, // D3
    146.83,
    164.81, // E3
    164.81,
    196.0,  // G3
    196.0,
  ];

  private ensureContext(): AudioContext | null {
    if (typeof window === 'undefined') return null;
    if (!this.ctx) {
      const AudioCtx =
        window.AudioContext ||
        (window as unknown as { webkitAudioContext?: typeof AudioContext })
          .webkitAudioContext;
      if (!AudioCtx) return null;
      this.ctx = new AudioCtx();
    }
    if (this.ctx.state === 'suspended') {
      this.ctx.resume().catch(() => undefined);
    }
    return this.ctx;
  }

  public unlock(): void {
    this.ensureContext();
  }

  public setSoundEnabled(enabled: boolean): void {
    this.soundEnabled = enabled;
  }

  public setMusicEnabled(enabled: boolean): void {
    this.musicEnabled = enabled;
    if (!enabled) {
      this.stopMusic();
    }
  }

  public isSoundEnabled(): boolean {
    return this.soundEnabled;
  }

  public isMusicEnabled(): boolean {
    return this.musicEnabled;
  }

  private playTone(
    freq: number,
    duration: number,
    type: OscillatorType = 'sine',
    volume = 0.14,
    delay = 0,
    slideToFreq?: number
  ): void {
    if (!this.soundEnabled) return;
    const ctx = this.ensureContext();
    if (!ctx) return;

    const now = ctx.currentTime + delay;
    const osc = ctx.createOscillator();
    const gain = ctx.createGain();

    osc.type = type;
    osc.frequency.setValueAtTime(freq, now);
    if (slideToFreq) {
      osc.frequency.exponentialRampToValueAtTime(
        Math.max(40, slideToFreq),
        now + duration
      );
    }

    gain.gain.setValueAtTime(0.001, now);
    gain.gain.exponentialRampToValueAtTime(volume, now + 0.015);
    gain.gain.exponentialRampToValueAtTime(0.001, now + duration);

    osc.connect(gain);
    gain.connect(ctx.destination);

    osc.start(now);
    osc.stop(now + duration + 0.02);
  }

  public playButtonClick(): void {
    this.playTone(620, 0.06, 'triangle', 0.09, 0, 760);
  }

  public playPickup(): void {
    this.playTone(420, 0.07, 'sine', 0.1, 0, 560);
  }

  public playPlace(): void {
    this.playTone(210, 0.09, 'triangle', 0.18, 0, 140);
    this.playTone(480, 0.06, 'sine', 0.08, 0.01, 520);
  }

  public playInvalid(): void {
    this.playTone(170, 0.12, 'sawtooth', 0.06, 0, 130);
  }

  public playTrayDeal(): void {
    this.playTone(392, 0.07, 'sine', 0.06, 0, 523);
    this.playTone(523, 0.08, 'sine', 0.06, 0.06, 659);
  }

  public playLineClear(linesCleared: number, combo: number): void {
    const baseScale = [523.25, 587.33, 659.25, 783.99, 880, 1046.5];
    const pitchBoost = 1 + Math.min(combo, 6) * 0.05;
    const noteCount = Math.min(6, 2 + linesCleared);

    for (let i = 0; i < noteCount; i++) {
      const freq = baseScale[i % baseScale.length] * pitchBoost;
      this.playTone(freq, 0.22, 'triangle', 0.14, i * 0.055);
    }

    if (linesCleared >= 2 || combo >= 2) {
      this.playTone(1046.5 * pitchBoost, 0.35, 'sine', 0.11, noteCount * 0.05);
    }
  }

  public playGameOver(): void {
    const notes = [440, 392, 349.23, 261.63];
    notes.forEach((n, idx) => {
      this.playTone(n, 0.28, 'triangle', 0.13, idx * 0.14);
    });
  }

  public startMusic(): void {
    if (!this.musicEnabled || this.isMusicRunning) return;
    const ctx = this.ensureContext();
    if (!ctx) return;

    this.isMusicRunning = true;
    this.musicTimer = window.setInterval(() => {
      if (!this.musicEnabled || !this.ctx || this.ctx.state !== 'running') {
        return;
      }

      const now = this.ctx.currentTime;
      const melodyFreq =
        this.melodyNotes[this.musicStep % this.melodyNotes.length];

      // Soft marimba pluck
      const osc = this.ctx.createOscillator();
      const gain = this.ctx.createGain();
      osc.type = 'sine';
      osc.frequency.setValueAtTime(melodyFreq, now);

      gain.gain.setValueAtTime(0.0001, now);
      gain.gain.exponentialRampToValueAtTime(0.032, now + 0.025);
      gain.gain.exponentialRampToValueAtTime(0.0001, now + 0.42);

      osc.connect(gain);
      gain.connect(this.ctx.destination);
      osc.start(now);
      osc.stop(now + 0.45);

      // Gentle bass pulse every 2 beats
      if (this.musicStep % 2 === 0) {
        const bassFreq =
          this.bassNotes[Math.floor(this.musicStep / 2) % this.bassNotes.length];
        const bOsc = this.ctx.createOscillator();
        const bGain = this.ctx.createGain();
        bOsc.type = 'triangle';
        bOsc.frequency.setValueAtTime(bassFreq, now);

        bGain.gain.setValueAtTime(0.0001, now);
        bGain.gain.exponentialRampToValueAtTime(0.028, now + 0.04);
        bGain.gain.exponentialRampToValueAtTime(0.0001, now + 0.72);

        bOsc.connect(bGain);
        bGain.connect(this.ctx.destination);
        bOsc.start(now);
        bOsc.stop(now + 0.75);
      }

      this.musicStep += 1;
    }, 440);
  }

  public stopMusic(): void {
    this.isMusicRunning = false;
    if (this.musicTimer !== null) {
      window.clearInterval(this.musicTimer);
      this.musicTimer = null;
    }
  }
}

export const soundEngine = new SoundEngine();

import {
  Achievement,
  AppSettings,
  PythonLesson,
  PythonLessonProgress,
  TestRecord,
  TypeNovaStorageState
} from '../types/typenova';

const STORAGE_KEY = 'typenova_web_state_v1';

export const DEFAULT_SETTINGS: AppSettings = {
  themeMode: 'dark',
  soundEnabled: true,
  showVirtualKeyboard: true,
  showFingerZones: true,
  typingFontSize: 'medium',
  defaultDuration: 30,
  reducedMotion: false
};

export function createDefaultStorageState(): TypeNovaStorageState {
  return {
    schemaVersion: 1,
    settings: { ...DEFAULT_SETTINGS },
    profile: {
      username: 'NovaPilot',
      avatarIndex: 0,
      xp: 0,
      dailyStreak: 0,
      lastPracticeEpochDay: -1,
      dailyChallengeCompletedDay: -1
    },
    records: [],
    lessonProgress: {},
    arcadeScores: {},
    pythonProgress: {},
    pythonMeta: {
      currentLessonId: 'py_01_print_comments',
      solvedChallengeIds: [],
      completedProjectIds: [],
      showHindiExplanation: false
    }
  };
}

export function currentEpochDay(): number {
  return Math.floor(Date.now() / 86_400_000);
}

export function computeGrossWpm(correctChars: number, elapsedMillis: number): number {
  if (correctChars <= 0 || elapsedMillis <= 0) return 0;
  const minutes = Math.max(elapsedMillis / 60_000, 1 / 60);
  return Math.max(0, Math.round(correctChars / 5 / minutes));
}

export function computeNetWpm(
  correctChars: number,
  uncorrectedErrors: number,
  elapsedMillis: number
): number {
  if (elapsedMillis <= 0) return 0;
  const minutes = Math.max(elapsedMillis / 60_000, 1 / 60);
  const gross = correctChars / 5 / minutes;
  const penalty = uncorrectedErrors / minutes;
  return Math.max(0, Math.round(gross - penalty));
}

export function computeAccuracy(correctKeystrokes: number, totalKeystrokes: number): number {
  if (totalKeystrokes <= 0) return 100;
  return Math.min(100, Math.max(0, (correctKeystrokes / totalKeystrokes) * 100));
}

export function loadStorageState(): TypeNovaStorageState {
  const fallback = createDefaultStorageState();
  try {
    if (typeof window === 'undefined' || !window.localStorage) {
      return fallback;
    }
    const raw = window.localStorage.getItem(STORAGE_KEY);
    if (!raw) return fallback;
    const parsed = JSON.parse(raw) as Partial<TypeNovaStorageState>;
    if (!parsed || typeof parsed !== 'object') return fallback;

    return {
      schemaVersion: 1,
      settings: { ...fallback.settings, ...(parsed.settings ?? {}) },
      profile: {
        ...fallback.profile,
        ...(parsed.profile ?? {}),
        xp: Math.max(0, Number(parsed.profile?.xp ?? 0) || 0),
        dailyStreak: Math.max(0, Number(parsed.profile?.dailyStreak ?? 0) || 0)
      },
      records: Array.isArray(parsed.records) ? parsed.records.slice(0, 200) : [],
      lessonProgress:
        parsed.lessonProgress && typeof parsed.lessonProgress === 'object'
          ? parsed.lessonProgress
          : {},
      arcadeScores:
        parsed.arcadeScores && typeof parsed.arcadeScores === 'object' ? parsed.arcadeScores : {},
      pythonProgress:
        parsed.pythonProgress && typeof parsed.pythonProgress === 'object'
          ? parsed.pythonProgress
          : {},
      pythonMeta: {
        ...fallback.pythonMeta,
        ...(parsed.pythonMeta ?? {}),
        solvedChallengeIds: Array.isArray(parsed.pythonMeta?.solvedChallengeIds)
          ? parsed.pythonMeta.solvedChallengeIds
          : [],
        completedProjectIds: Array.isArray(parsed.pythonMeta?.completedProjectIds)
          ? parsed.pythonMeta.completedProjectIds
          : []
      }
    };
  } catch {
    return fallback;
  }
}

export function saveStorageState(state: TypeNovaStorageState): void {
  try {
    if (typeof window !== 'undefined' && window.localStorage) {
      window.localStorage.setItem(STORAGE_KEY, JSON.stringify(state));
    }
  } catch {
    // Ignore quota / privacy mode write errors gracefully
  }
}

export function clearStorageState(): TypeNovaStorageState {
  const fresh = createDefaultStorageState();
  try {
    if (typeof window !== 'undefined' && window.localStorage) {
      window.localStorage.removeItem(STORAGE_KEY);
    }
  } catch {
    // Safe fallback
  }
  return fresh;
}

export function computeGlobalStats(records: TestRecord[]) {
  if (records.length === 0) {
    return {
      bestWpm: 0,
      averageWpm: 0,
      bestAccuracy: 0,
      totalWordsTyped: 0,
      totalPracticeSeconds: 0,
      testsCompleted: 0
    };
  }
  const bestWpm = Math.max(...records.map((r) => r.netWpm));
  const averageWpm = Math.round(records.reduce((a, r) => a + r.netWpm, 0) / records.length);
  const bestAccuracy = Math.max(...records.map((r) => r.accuracy));
  const totalWordsTyped = records.reduce((a, r) => a + r.wordsTyped, 0);
  const totalPracticeSeconds = records.reduce((a, r) => a + r.durationSeconds, 0);
  return {
    bestWpm,
    averageWpm,
    bestAccuracy,
    totalWordsTyped,
    totalPracticeSeconds,
    testsCompleted: records.length
  };
}

export function computeAchievements(
  state: TypeNovaStorageState,
  pythonLessons: PythonLesson[]
): Achievement[] {
  const bestWpm = state.records.length ? Math.max(...state.records.map((r) => r.netWpm)) : 0;
  const bestAcc = state.records.length ? Math.max(...state.records.map((r) => r.accuracy)) : 0;
  const learnDone = Object.values(state.lessonProgress).filter((l) => l.completed).length;
  const arcadeGames = Object.values(state.arcadeScores).reduce((s, a) => s + a.gamesPlayed, 0);
  const hasCode = state.records.some((r) => r.mode === 'Code Typing');

  const isPyDone = (id: string) => Boolean(state.pythonProgress[id]?.completed);
  const anyPyTyping = Object.values(state.pythonProgress).some(
    (p) => p.typingCompleted || p.completed
  );
  const intermediateIds = pythonLessons.filter((l) => l.track === 'intermediate').map((l) => l.id);

  return [
    {
      id: 'first_flight',
      title: 'First Ignition',
      description: 'Complete your first typing test',
      xpReward: 50,
      unlocked: state.records.length > 0
    },
    {
      id: 'speed_40',
      title: 'Mach 40',
      description: 'Reach 40+ Net WPM in any test',
      xpReward: 80,
      unlocked: bestWpm >= 40
    },
    {
      id: 'speed_70',
      title: 'Hyperdrive 70',
      description: 'Reach 70+ Net WPM in any test',
      xpReward: 140,
      unlocked: bestWpm >= 70
    },
    {
      id: 'precision_95',
      title: 'Laser Precision',
      description: 'Score 95%+ accuracy on a test',
      xpReward: 90,
      unlocked: bestAcc >= 95
    },
    {
      id: 'academy_cad',
      title: 'Academy Cadet',
      description: 'Complete 3 Learn Typing modules',
      xpReward: 100,
      unlocked: learnDone >= 3
    },
    {
      id: 'code_smith',
      title: 'Syntax Pilot',
      description: 'Finish a Code Typing challenge',
      xpReward: 75,
      unlocked: hasCode
    },
    {
      id: 'arcade_ace',
      title: 'Arcade Defender',
      description: 'Play 3 Arcade missions',
      xpReward: 80,
      unlocked: arcadeGames >= 3
    },
    {
      id: 'streak_3',
      title: 'Consistent Orbit',
      description: 'Reach a 3-day practice streak',
      xpReward: 120,
      unlocked: state.profile.dailyStreak >= 3
    },
    {
      id: 'py_first',
      title: 'First Python Code',
      description: 'Finish a Python Academy typing drill',
      xpReward: 60,
      unlocked: anyPyTyping
    },
    {
      id: 'py_vars',
      title: 'Variables Master',
      description: 'Complete the Python Variables lesson',
      xpReward: 70,
      unlocked: isPyDone('py_02_variables')
    },
    {
      id: 'py_loops',
      title: 'Loop Explorer',
      description: 'Complete for loops and while loops',
      xpReward: 90,
      unlocked: isPyDone('py_09_for_loops') && isPyDone('py_10_while_loops')
    },
    {
      id: 'py_funcs',
      title: 'Function Builder',
      description: 'Complete Functions & Return/Scope',
      xpReward: 110,
      unlocked: isPyDone('py_17_functions_parameters') && isPyDone('py_18_return_scope')
    },
    {
      id: 'py_ds',
      title: 'Data Structure Master',
      description: 'Master Lists, Tuples, Sets & Dicts',
      xpReward: 130,
      unlocked:
        isPyDone('py_13_lists') &&
        isPyDone('py_14_tuples') &&
        isPyDone('py_15_sets') &&
        isPyDone('py_16_dictionaries')
    },
    {
      id: 'py_inter',
      title: 'Python Intermediate',
      description: 'Complete all 12 Intermediate lessons',
      xpReward: 180,
      unlocked: intermediateIds.length > 0 && intermediateIds.every(isPyDone)
    },
    {
      id: 'py_grad',
      title: 'Python Academy Graduate',
      description: 'Complete all 33 Python Academy modules',
      xpReward: 300,
      unlocked: pythonLessons.length >= 33 && pythonLessons.every((l) => isPyDone(l.id))
    }
  ];
}

export function isPythonLessonEligible(p?: PythonLessonProgress): boolean {
  if (!p) return false;
  return p.typingCompleted && p.bestAccuracy >= 85 && (p.quizPassed || p.challengesSolved >= 1);
}

export function formatDuration(totalSeconds: number): string {
  if (totalSeconds < 60) return `${totalSeconds}s`;
  const mins = Math.floor(totalSeconds / 60);
  const secs = totalSeconds % 60;
  return mins < 60 ? `${mins}m ${secs}s` : `${Math.floor(mins / 60)}h ${mins % 60}m`;
}

// Lightweight Web Audio sound effects (no external assets required)
class SoundEngine {
  private ctx: AudioContext | null = null;
  enabled = true;

  private ensureCtx(): AudioContext | null {
    if (!this.enabled || typeof window === 'undefined') return null;
    const AudioCtx = window.AudioContext || (window as unknown as { webkitAudioContext?: typeof AudioContext }).webkitAudioContext;
    if (!AudioCtx) return null;
    if (!this.ctx) {
      this.ctx = new AudioCtx();
    }
    if (this.ctx.state === 'suspended') {
      this.ctx.resume().catch(() => undefined);
    }
    return this.ctx;
  }

  private tone(freq: number, durationSec: number, type: OscillatorType, gainVal = 0.04) {
    const ctx = this.ensureCtx();
    if (!ctx) return;
    try {
      const osc = ctx.createOscillator();
      const gain = ctx.createGain();
      osc.type = type;
      osc.frequency.setValueAtTime(freq, ctx.currentTime);
      gain.gain.setValueAtTime(gainVal, ctx.currentTime);
      gain.gain.exponentialRampToValueAtTime(0.001, ctx.currentTime + durationSec);
      osc.connect(gain);
      gain.connect(ctx.destination);
      osc.start();
      osc.stop(ctx.currentTime + durationSec);
    } catch {
      // Ignore audio autoplay blocks
    }
  }

  playKey() {
    this.tone(540, 0.03, 'triangle', 0.025);
  }
  playError() {
    this.tone(175, 0.07, 'sawtooth', 0.035);
  }
  playLaser() {
    this.tone(760, 0.045, 'square', 0.025);
  }
  playExplosion() {
    this.tone(110, 0.14, 'sawtooth', 0.05);
  }
  playSuccess() {
    this.tone(587, 0.08, 'sine', 0.04);
    setTimeout(() => this.tone(880, 0.14, 'sine', 0.04), 75);
  }
}

export const soundEngine = new SoundEngine();

import React, { useCallback, useEffect, useState } from 'react';
import {
  Code2,
  Gamepad2,
  Gauge,
  GraduationCap,
  Home,
  type LucideIcon,
  Menu,
  Settings,
  Terminal,
  Trophy,
  Type,
  X
} from 'lucide-react';
import { TypeNovaLogo } from './components/LogoAndCommon';
import { ArcadePage } from './pages/ArcadePage';
import { CodeTypingPage, LearnPage } from './pages/CodeTypingAndLearnPage';
import { DashboardPage } from './pages/DashboardPage';
import { LeaderboardPage, SettingsPage } from './pages/LeaderboardAndSettingsPage';
import { PythonAcademyPage } from './pages/PythonAcademyPage';
import { SpeedTestPage } from './pages/SpeedTestPage';
import { WordTestPage } from './pages/WordTestPage';
import {
  AppSettings,
  ArcadeHighScore,
  LessonProgress,
  NavRouteId,
  TestRecord,
  TypeNovaStorageState
} from './types/typenova';
import {
  clearStorageState,
  currentEpochDay,
  isPythonLessonEligible,
  loadStorageState,
  saveStorageState,
  soundEngine
} from './utils/typingMetrics';

const NAV_ITEMS: Array<{
  id: NavRouteId;
  path: string;
  label: string;
  shortLabel: string;
  icon: LucideIcon;
}> = [
  { id: 'dashboard', path: '/', label: 'Home Dashboard', shortLabel: 'Home', icon: Home },
  { id: 'speed-test', path: '/speed-test', label: 'Speed Test', shortLabel: 'Speed', icon: Gauge },
  { id: 'word-test', path: '/word-test', label: 'Word Test', shortLabel: 'Words', icon: Type },
  { id: 'arcade', path: '/arcade', label: 'Type Attack & Arcade', shortLabel: 'Arcade', icon: Gamepad2 },
  { id: 'python-academy', path: '/python-academy', label: 'Python Academy', shortLabel: 'Python', icon: Terminal },
  { id: 'code-typing', path: '/code-typing', label: 'Code Typing', shortLabel: 'Code', icon: Code2 },
  { id: 'learn', path: '/learn', label: 'Learn Typing', shortLabel: 'Learn', icon: GraduationCap },
  { id: 'leaderboard', path: '/leaderboard', label: 'Leaderboard', shortLabel: 'Ranks', icon: Trophy },
  { id: 'settings', path: '/settings', label: 'Settings', shortLabel: 'Settings', icon: Settings }
];

const MOBILE_BAR_IDS: NavRouteId[] = [
  'dashboard',
  'speed-test',
  'arcade',
  'python-academy',
  'settings'
];

function resolveRouteFromPathname(pathname: string): NavRouteId {
  const clean = pathname.replace(/\/+$/, '') || '/';
  const match = NAV_ITEMS.find((item) => item.path === clean);
  return match ? match.id : 'dashboard';
}

function awardStreakAndXp(prev: TypeNovaStorageState, xpGain: number): TypeNovaStorageState['profile'] {
  const today = currentEpochDay();
  const last = prev.profile.lastPracticeEpochDay;
  let dailyStreak = prev.profile.dailyStreak;
  if (last === -1) {
    dailyStreak = 1;
  } else if (today - last === 1) {
    dailyStreak += 1;
  } else if (today - last > 1) {
    dailyStreak = 1;
  }
  const dailyBonus = prev.profile.dailyChallengeCompletedDay === today ? 0 : 50;

  return {
    ...prev.profile,
    xp: prev.profile.xp + xpGain + dailyBonus,
    dailyStreak: Math.max(1, dailyStreak),
    lastPracticeEpochDay: today,
    dailyChallengeCompletedDay: today
  };
}

export const App: React.FC = () => {
  const [state, setState] = useState<TypeNovaStorageState>(() => loadStorageState());
  const [route, setRoute] = useState<NavRouteId>(() =>
    typeof window !== 'undefined' ? resolveRouteFromPathname(window.location.pathname) : 'dashboard'
  );
  const [drawerOpen, setDrawerOpen] = useState(false);

  // Sync theme & sound
  useEffect(() => {
    soundEngine.enabled = state.settings.soundEnabled;
    const applyTheme = () => {
      const mode = state.settings.themeMode;
      const isLight =
        mode === 'light' ||
        (mode === 'system' &&
          typeof window !== 'undefined' &&
          window.matchMedia('(prefers-color-scheme: light)').matches);
      document.documentElement.setAttribute('data-theme', isLight ? 'light' : 'dark');
    };
    applyTheme();

    if (state.settings.themeMode === 'system' && typeof window !== 'undefined') {
      const mq = window.matchMedia('(prefers-color-scheme: light)');
      mq.addEventListener('change', applyTheme);
      return () => mq.removeEventListener('change', applyTheme);
    }
    return undefined;
  }, [state.settings.themeMode, state.settings.soundEnabled]);

  // Persist every state change safely
  useEffect(() => {
    saveStorageState(state);
  }, [state]);

  // Handle browser back/forward navigation
  useEffect(() => {
    const onPopState = () => {
      setRoute(resolveRouteFromPathname(window.location.pathname));
    };
    window.addEventListener('popstate', onPopState);
    return () => window.removeEventListener('popstate', onPopState);
  }, []);

  const navigate = useCallback((nextRoute: NavRouteId) => {
    setRoute(nextRoute);
    setDrawerOpen(false);
    const target = NAV_ITEMS.find((n) => n.id === nextRoute)?.path ?? '/';
    if (window.location.pathname !== target) {
      window.history.pushState({}, '', target);
    }
    window.scrollTo({ top: 0, behavior: 'smooth' });
  }, []);

  const handleRecordComplete = useCallback((record: TestRecord, xpEarned: number) => {
    setState((prev) => ({
      ...prev,
      profile: awardStreakAndXp(prev, xpEarned),
      records: [record, ...prev.records].slice(0, 200)
    }));
  }, []);

  const handleArcadeComplete = useCallback(
    (scoreUpdate: ArcadeHighScore, record: TestRecord, xpEarned: number) => {
      setState((prev) => ({
        ...prev,
        profile: awardStreakAndXp(prev, xpEarned),
        arcadeScores: {
          ...prev.arcadeScores,
          [scoreUpdate.gameId]: scoreUpdate
        },
        records: [record, ...prev.records].slice(0, 200)
      }));
    },
    []
  );

  const handleLearnComplete = useCallback(
    (progress: LessonProgress, record: TestRecord, xpEarned: number) => {
      setState((prev) => ({
        ...prev,
        profile: awardStreakAndXp(prev, xpEarned),
        lessonProgress: {
          ...prev.lessonProgress,
          [progress.lessonId]: progress
        },
        records: [record, ...prev.records].slice(0, 200)
      }));
    },
    []
  );

  const handlePythonTyping = useCallback(
    (lessonId: string, title: string, wpm: number, accuracy: number, seconds: number) => {
      setState((prev) => {
        const existing = prev.pythonProgress[lessonId];
        const passedDrill = accuracy >= 85;
        const updated = {
          lessonId,
          completed: Boolean(existing?.completed),
          typingCompleted: Boolean(existing?.typingCompleted) || passedDrill,
          bestWpm: Math.max(existing?.bestWpm ?? 0, wpm),
          bestAccuracy: Math.max(existing?.bestAccuracy ?? 0, accuracy),
          bestQuizScore: existing?.bestQuizScore ?? 0,
          quizPassed: Boolean(existing?.quizPassed),
          challengesSolved: existing?.challengesSolved ?? 0,
          practiceSeconds: (existing?.practiceSeconds ?? 0) + seconds,
          attempts: (existing?.attempts ?? 0) + 1,
          lastUpdatedMillis: Date.now()
        };
        updated.completed = updated.completed || isPythonLessonEligible(updated);

        const rec: TestRecord = {
          id: `py_${Date.now()}_${Math.random().toString(36).slice(2, 6)}`,
          mode: 'Python Academy',
          subMode: title,
          grossWpm: wpm,
          netWpm: wpm,
          accuracy,
          errors: 0,
          wordsTyped: Math.max(5, Math.round((wpm * seconds) / 60)),
          durationSeconds: seconds,
          timestampMillis: Date.now()
        };

        return {
          ...prev,
          profile: awardStreakAndXp(prev, passedDrill ? 45 : 20),
          pythonProgress: {
            ...prev.pythonProgress,
            [lessonId]: updated
          },
          records: [rec, ...prev.records].slice(0, 200)
        };
      });
    },
    []
  );

  const handlePythonQuiz = useCallback((lessonId: string, score: number, passed: boolean) => {
    setState((prev) => {
      const existing = prev.pythonProgress[lessonId];
      const updated = {
        lessonId,
        completed: Boolean(existing?.completed),
        typingCompleted: Boolean(existing?.typingCompleted),
        bestWpm: existing?.bestWpm ?? 0,
        bestAccuracy: existing?.bestAccuracy ?? 0,
        bestQuizScore: Math.max(existing?.bestQuizScore ?? 0, score),
        quizPassed: Boolean(existing?.quizPassed) || passed,
        challengesSolved: existing?.challengesSolved ?? 0,
        practiceSeconds: existing?.practiceSeconds ?? 0,
        attempts: (existing?.attempts ?? 0) + 1,
        lastUpdatedMillis: Date.now()
      };
      updated.completed = updated.completed || isPythonLessonEligible(updated);
      return {
        ...prev,
        profile: awardStreakAndXp(prev, passed ? 40 : 10),
        pythonProgress: {
          ...prev.pythonProgress,
          [lessonId]: updated
        }
      };
    });
  }, []);

  const handlePythonChallenge = useCallback((lessonId: string, challengeId: string) => {
    setState((prev) => {
      const solvedSet = new Set(prev.pythonMeta.solvedChallengeIds);
      const isNew = !solvedSet.has(challengeId);
      solvedSet.add(challengeId);
      const existing = prev.pythonProgress[lessonId];
      const updated = {
        lessonId,
        completed: Boolean(existing?.completed),
        typingCompleted: Boolean(existing?.typingCompleted),
        bestWpm: existing?.bestWpm ?? 0,
        bestAccuracy: existing?.bestAccuracy ?? 0,
        bestQuizScore: existing?.bestQuizScore ?? 0,
        quizPassed: Boolean(existing?.quizPassed),
        challengesSolved: (existing?.challengesSolved ?? 0) + (isNew ? 1 : 0),
        practiceSeconds: existing?.practiceSeconds ?? 0,
        attempts: (existing?.attempts ?? 0) + 1,
        lastUpdatedMillis: Date.now()
      };
      updated.completed = updated.completed || isPythonLessonEligible(updated);
      return {
        ...prev,
        profile: awardStreakAndXp(prev, isNew ? 50 : 15),
        pythonProgress: {
          ...prev.pythonProgress,
          [lessonId]: updated
        },
        pythonMeta: {
          ...prev.pythonMeta,
          solvedChallengeIds: Array.from(solvedSet)
        }
      };
    });
  }, []);

  const handlePythonProject = useCallback(
    (projectId: string, title: string, wpm: number, accuracy: number, seconds: number) => {
      setState((prev) => {
        const doneSet = new Set(prev.pythonMeta.completedProjectIds);
        doneSet.add(projectId);
        const rec: TestRecord = {
          id: `pyproj_${Date.now()}`,
          mode: 'Python Academy',
          subMode: `Project: ${title}`,
          grossWpm: wpm,
          netWpm: wpm,
          accuracy,
          errors: 0,
          wordsTyped: Math.max(8, Math.round((wpm * seconds) / 60)),
          durationSeconds: seconds,
          timestampMillis: Date.now()
        };
        return {
          ...prev,
          profile: awardStreakAndXp(prev, 75),
          pythonMeta: {
            ...prev.pythonMeta,
            completedProjectIds: Array.from(doneSet)
          },
          records: [rec, ...prev.records].slice(0, 200)
        };
      });
    },
    []
  );

  const updateSettings = useCallback((patch: Partial<AppSettings>) => {
    setState((prev) => ({
      ...prev,
      settings: { ...prev.settings, ...patch }
    }));
  }, []);

  const renderNavButtons = () =>
    NAV_ITEMS.map((item) => {
      const Icon = item.icon;
      const active = route === item.id;
      return (
        <button
          key={item.id}
          type="button"
          className={`tn-nav-item ${active ? 'active' : ''}`}
          onClick={() => navigate(item.id)}
        >
          <Icon size={18} />
          <span>{item.label}</span>
        </button>
      );
    });

  return (
    <div className="tn-shell">
      {/* Desktop Sidebar */}
      <aside className="tn-sidebar" aria-label="Main Navigation">
        <div style={{ marginBottom: 14, padding: '4px 6px' }}>
          <TypeNovaLogo showTagline />
        </div>
        {renderNavButtons()}
      </aside>

      {/* Mobile Slide-Out Drawer */}
      {drawerOpen && (
        <div className="tn-drawer-backdrop" onClick={() => setDrawerOpen(false)}>
          <nav
            className="tn-drawer-panel"
            aria-label="Mobile Navigation"
            onClick={(e) => e.stopPropagation()}
          >
            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: 10 }}>
              <TypeNovaLogo compact />
              <button
                type="button"
                className="tn-btn tn-btn-outline"
                style={{ minHeight: 40, padding: '6px 10px' }}
                onClick={() => setDrawerOpen(false)}
                aria-label="Close navigation menu"
              >
                <X size={18} />
              </button>
            </div>
            {renderNavButtons()}
          </nav>
        </div>
      )}

      {/* Main Content Area */}
      <div className="tn-main">
        <header className="tn-topbar">
          <TypeNovaLogo compact />
          <button
            type="button"
            className="tn-btn tn-btn-outline"
            style={{ minHeight: 40, padding: '6px 10px' }}
            onClick={() => setDrawerOpen(true)}
            aria-label="Open navigation menu"
          >
            <Menu size={20} /> Menu
          </button>
        </header>

        <main className="tn-content">
          {route === 'dashboard' && <DashboardPage state={state} onNavigate={navigate} />}
          {route === 'speed-test' && (
            <SpeedTestPage state={state} onRecordComplete={handleRecordComplete} />
          )}
          {route === 'word-test' && (
            <WordTestPage state={state} onRecordComplete={handleRecordComplete} />
          )}
          {route === 'arcade' && (
            <ArcadePage state={state} onArcadeComplete={handleArcadeComplete} />
          )}
          {route === 'python-academy' && (
            <PythonAcademyPage
              state={state}
              onSelectLesson={(lessonId) =>
                setState((prev) => ({
                  ...prev,
                  pythonMeta: { ...prev.pythonMeta, currentLessonId: lessonId }
                }))
              }
              onToggleHindi={(show) =>
                setState((prev) => ({
                  ...prev,
                  pythonMeta: { ...prev.pythonMeta, showHindiExplanation: show }
                }))
              }
              onRecordTyping={handlePythonTyping}
              onRecordQuiz={handlePythonQuiz}
              onSolveChallenge={handlePythonChallenge}
              onCompleteProject={handlePythonProject}
            />
          )}
          {route === 'code-typing' && (
            <CodeTypingPage state={state} onRecordComplete={handleRecordComplete} />
          )}
          {route === 'learn' && (
            <LearnPage state={state} onLessonComplete={handleLearnComplete} />
          )}
          {route === 'leaderboard' && <LeaderboardPage state={state} />}
          {route === 'settings' && (
            <SettingsPage
              state={state}
              onUpdateSettings={updateSettings}
              onUpdateProfile={(username, avatarIndex) =>
                setState((prev) => ({
                  ...prev,
                  profile: { ...prev.profile, username, avatarIndex }
                }))
              }
              onImportState={(raw) => {
                try {
                  const parsed = JSON.parse(raw) as TypeNovaStorageState;
                  if (!parsed || typeof parsed !== 'object' || !parsed.profile) return false;
                  saveStorageState(parsed);
                  setState(loadStorageState());
                  return true;
                } catch {
                  return false;
                }
              }}
              onResetAll={() => setState(clearStorageState())}
            />
          )}
        </main>

        {/* Mobile Bottom Navigation */}
        <nav className="tn-bottom-bar" aria-label="Quick Navigation">
          {MOBILE_BAR_IDS.map((id) => {
            const item = NAV_ITEMS.find((n) => n.id === id)!;
            const Icon = item.icon;
            const active = route === id;
            return (
              <button
                key={id}
                type="button"
                onClick={() => navigate(id)}
                style={{
                  background: 'transparent',
                  border: 'none',
                  color: active ? 'var(--neon-cyan)' : 'var(--text-muted)',
                  display: 'flex',
                  flexDirection: 'column',
                  alignItems: 'center',
                  justifyContent: 'center',
                  gap: 3,
                  padding: '6px 4px',
                  fontSize: '0.7rem',
                  fontWeight: active ? 700 : 500,
                  cursor: 'pointer'
                }}
              >
                <Icon size={18} />
                <span>{item.shortLabel}</span>
              </button>
            );
          })}
        </nav>
      </div>
    </div>
  );
};
export default App;

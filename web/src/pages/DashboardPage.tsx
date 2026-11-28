import React, { useMemo } from 'react';
import {
  Award,
  Code2,
  Flame,
  Gamepad2,
  Gauge,
  GraduationCap,
  Terminal,
  Trophy,
  Type,
  Zap
} from 'lucide-react';
import { MetricPill } from '../components/LogoAndCommon';
import { PYTHON_LESSONS } from '../data/pythonCurriculum';
import { NavRouteId, TypeNovaStorageState } from '../types/typenova';
import {
  computeAchievements,
  computeGlobalStats,
  currentEpochDay,
  formatDuration
} from '../utils/typingMetrics';

interface DashboardPageProps {
  state: TypeNovaStorageState;
  onNavigate: (route: NavRouteId) => void;
}

const AVATARS = ['⚡', '🚀', '🛸', '🐍', '💎', '🎮'];

export const DashboardPage: React.FC<DashboardPageProps> = ({ state, onNavigate }) => {
  const stats = useMemo(() => computeGlobalStats(state.records), [state.records]);
  const achievements = useMemo(
    () => computeAchievements(state, PYTHON_LESSONS),
    [state]
  );

  const level = Math.floor(state.profile.xp / 250) + 1;
  const levelProgress = (state.profile.xp % 250) / 250;
  const pythonCompletedCount = Object.values(state.pythonProgress).filter((p) => p.completed).length;
  const dailyDoneToday = state.profile.dailyChallengeCompletedDay === currentEpochDay();

  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: 16 }}>
      {/* Hero Banner */}
      <section
        className="tn-card"
        style={{
          background:
            'linear-gradient(135deg, color-mix(in srgb, var(--neon-cyan) 14%, var(--bg-surface)), color-mix(in srgb, var(--electric-purple) 14%, var(--bg-surface)))'
        }}
      >
        <div
          style={{
            display: 'flex',
            alignItems: 'center',
            justifyContent: 'space-between',
            flexWrap: 'wrap',
            gap: 12
          }}
        >
          <div style={{ display: 'flex', alignItems: 'center', gap: 12 }}>
            <div
              style={{
                width: 48,
                height: 48,
                borderRadius: 14,
                background: 'var(--bg-elevated)',
                border: '1px solid var(--border-card)',
                display: 'flex',
                alignItems: 'center',
                justifyContent: 'center',
                fontSize: '1.5rem'
              }}
              aria-hidden="true"
            >
              {AVATARS[state.profile.avatarIndex % AVATARS.length]}
            </div>
            <div>
              <h1 className="tn-display" style={{ margin: 0, fontSize: '1.35rem' }}>
                Welcome back, {state.profile.username}
              </h1>
              <div style={{ fontSize: '0.84rem', color: 'var(--text-muted)', marginTop: 2 }}>
                Master Your Speed. Level Up Your Skills.
              </div>
            </div>
          </div>

          <div style={{ display: 'flex', alignItems: 'center', gap: 8, flexWrap: 'wrap' }}>
            <span className="tn-chip active">
              <Zap size={14} /> Level {level} • {state.profile.xp} XP
            </span>
            <span className="tn-chip">
              <Flame size={14} color="var(--amber)" /> {state.profile.dailyStreak}d Streak
            </span>
          </div>
        </div>

        <div style={{ marginTop: 12 }}>
          <div
            style={{
              height: 8,
              borderRadius: 999,
              background: 'var(--bg-void)',
              overflow: 'hidden',
              border: '1px solid var(--border-card)'
            }}
          >
            <div
              style={{
                width: `${Math.max(4, Math.round(levelProgress * 100))}%`,
                height: '100%',
                background: 'linear-gradient(90deg, var(--neon-cyan), var(--electric-purple))'
              }}
            />
          </div>
          <div style={{ fontSize: '0.75rem', color: 'var(--text-muted)', marginTop: 4 }}>
            {250 - (state.profile.xp % 250)} XP to Level {level + 1} •{' '}
            {dailyDoneToday ? 'Daily Challenge Complete (+50 XP)' : 'Daily Challenge Ready (+50 XP on any test)'}
          </div>
        </div>
      </section>

      {/* Core Telemetry */}
      <section className="tn-grid-3">
        <MetricPill label="Best Net WPM" value={stats.bestWpm} accent="var(--neon-cyan)" />
        <MetricPill label="Average WPM" value={stats.averageWpm} accent="var(--electric-blue)" />
        <MetricPill
          label="Best Accuracy"
          value={stats.testsCompleted > 0 ? `${Math.round(stats.bestAccuracy)}%` : '0%'}
          accent="var(--emerald)"
        />
        <MetricPill label="Words Typed" value={stats.totalWordsTyped} accent="var(--electric-purple)" />
        <MetricPill
          label="Practice Time"
          value={formatDuration(stats.totalPracticeSeconds)}
          accent="var(--amber)"
        />
        <MetricPill
          label="Python Modules"
          value={`${pythonCompletedCount}/${PYTHON_LESSONS.length}`}
          accent="var(--neon-cyan)"
        />
      </section>

      {/* Launch Modes */}
      <section>
        <h2 className="tn-display" style={{ margin: '0 0 10px', fontSize: '1.08rem' }}>
          Launch Training Mode
        </h2>
        <div className="tn-grid-2">
          <button
            type="button"
            className="tn-card tn-card-clickable"
            onClick={() => onNavigate('speed-test')}
            style={{ textAlign: 'left', color: 'inherit' }}
          >
            <div style={{ display: 'flex', alignItems: 'center', gap: 10 }}>
              <Gauge size={22} color="var(--neon-cyan)" />
              <div>
                <div className="tn-display" style={{ fontWeight: 700 }}>Typing Speed Test</div>
                <div style={{ fontSize: '0.82rem', color: 'var(--text-muted)' }}>
                  15s / 30s / 60s / 120s timed passages & practice certificate
                </div>
              </div>
            </div>
          </button>

          <button
            type="button"
            className="tn-card tn-card-clickable"
            onClick={() => onNavigate('word-test')}
            style={{ textAlign: 'left', color: 'inherit' }}
          >
            <div style={{ display: 'flex', alignItems: 'center', gap: 10 }}>
              <Type size={22} color="var(--electric-blue)" />
              <div>
                <div className="tn-display" style={{ fontWeight: 700 }}>Word-Only Test</div>
                <div style={{ fontSize: '0.82rem', color: 'var(--text-muted)' }}>
                  4 word categories with rapid Spacebar word submission
                </div>
              </div>
            </div>
          </button>

          <button
            type="button"
            className="tn-card tn-card-clickable"
            onClick={() => onNavigate('arcade')}
            style={{ textAlign: 'left', color: 'inherit' }}
          >
            <div style={{ display: 'flex', alignItems: 'center', gap: 10 }}>
              <Gamepad2 size={22} color="var(--electric-purple)" />
              <div>
                <div className="tn-display" style={{ fontWeight: 700 }}>Type Attack & Arcade</div>
                <div style={{ fontSize: '0.82rem', color: 'var(--text-muted)' }}>
                  5 playable HTML5 Canvas games with waves, lasers & bosses
                </div>
              </div>
            </div>
          </button>

          <button
            type="button"
            className="tn-card tn-card-clickable"
            onClick={() => onNavigate('python-academy')}
            style={{ textAlign: 'left', color: 'inherit' }}
          >
            <div style={{ display: 'flex', alignItems: 'center', gap: 10 }}>
              <Terminal size={22} color="var(--emerald)" />
              <div>
                <div className="tn-display" style={{ fontWeight: 700 }}>Python Coding Academy</div>
                <div style={{ fontSize: '0.82rem', color: 'var(--text-muted)' }}>
                  33 interactive lessons, quizzes, challenges & 9 projects
                </div>
              </div>
            </div>
          </button>

          <button
            type="button"
            className="tn-card tn-card-clickable"
            onClick={() => onNavigate('code-typing')}
            style={{ textAlign: 'left', color: 'inherit' }}
          >
            <div style={{ display: 'flex', alignItems: 'center', gap: 10 }}>
              <Code2 size={22} color="var(--amber)" />
              <div>
                <div className="tn-display" style={{ fontWeight: 700 }}>Code Typing Lab</div>
                <div style={{ fontSize: '0.82rem', color: 'var(--text-muted)' }}>
                  Python, JavaScript, HTML, CSS & Java indentation drills
                </div>
              </div>
            </div>
          </button>

          <button
            type="button"
            className="tn-card tn-card-clickable"
            onClick={() => onNavigate('learn')}
            style={{ textAlign: 'left', color: 'inherit' }}
          >
            <div style={{ display: 'flex', alignItems: 'center', gap: 10 }}>
              <GraduationCap size={22} color="var(--neon-cyan)" />
              <div>
                <div className="tn-display" style={{ fontWeight: 700 }}>Learn Touch Typing</div>
                <div style={{ fontSize: '0.82rem', color: 'var(--text-muted)' }}>
                  Guided Beginner to Advanced finger-zone lessons
                </div>
              </div>
            </div>
          </button>
        </div>
      </section>

      {/* Achievements */}
      <section className="tn-card">
        <div
          style={{
            display: 'flex',
            alignItems: 'center',
            justifyContent: 'space-between',
            marginBottom: 10,
            flexWrap: 'wrap',
            gap: 8
          }}
        >
          <div style={{ display: 'flex', alignItems: 'center', gap: 8 }}>
            <Award size={18} color="var(--amber)" />
            <h2 className="tn-display" style={{ margin: 0, fontSize: '1.05rem' }}>
              Achievements ({achievements.filter((a) => a.unlocked).length}/{achievements.length})
            </h2>
          </div>
          <button
            type="button"
            className="tn-chip"
            onClick={() => onNavigate('leaderboard')}
          >
            <Trophy size={14} /> View Leaderboard
          </button>
        </div>

        <div className="tn-grid-3">
          {achievements.slice(0, 6).map((ach) => (
            <div
              key={ach.id}
              style={{
                padding: 10,
                borderRadius: 12,
                border: `1px solid ${ach.unlocked ? 'var(--emerald)' : 'var(--border-card)'}`,
                background: 'var(--bg-elevated)',
                opacity: ach.unlocked ? 1 : 0.65
              }}
            >
              <div style={{ fontWeight: 700, fontSize: '0.86rem', color: ach.unlocked ? 'var(--emerald)' : 'var(--text-primary)' }}>
                {ach.unlocked ? '✓ ' : '🔒 '}
                {ach.title}
              </div>
              <div style={{ fontSize: '0.76rem', color: 'var(--text-muted)', marginTop: 2 }}>
                {ach.description}
              </div>
            </div>
          ))}
        </div>
      </section>

      {/* Recent Activity */}
      <section className="tn-card">
        <h2 className="tn-display" style={{ margin: '0 0 10px', fontSize: '1.05rem' }}>
          Recent Sessions
        </h2>
        {state.records.length === 0 ? (
          <div style={{ fontSize: '0.88rem', color: 'var(--text-muted)' }}>
            No completed sessions yet. Launch a Speed Test, Word Test, or Python Academy module to record real WPM & accuracy telemetry.
          </div>
        ) : (
          <div style={{ display: 'flex', flexDirection: 'column', gap: 8 }}>
            {state.records.slice(0, 6).map((rec) => (
              <div
                key={rec.id}
                style={{
                  display: 'flex',
                  justifyContent: 'space-between',
                  alignItems: 'center',
                  flexWrap: 'wrap',
                  gap: 8,
                  padding: '8px 12px',
                  borderRadius: 10,
                  background: 'var(--bg-elevated)',
                  border: '1px solid var(--border-card)'
                }}
              >
                <div>
                  <div style={{ fontWeight: 600, fontSize: '0.9rem' }}>
                    {rec.mode} • {rec.subMode}
                  </div>
                  <div style={{ fontSize: '0.76rem', color: 'var(--text-muted)' }}>
                    {new Date(rec.timestampMillis).toLocaleString()} • {rec.durationSeconds}s
                  </div>
                </div>
                <div style={{ display: 'flex', gap: 10, fontWeight: 700, fontSize: '0.88rem' }}>
                  <span style={{ color: 'var(--neon-cyan)' }}>{rec.netWpm} WPM</span>
                  <span style={{ color: 'var(--emerald)' }}>{Math.round(rec.accuracy)}%</span>
                </div>
              </div>
            ))}
          </div>
        )}
      </section>
    </div>
  );
};

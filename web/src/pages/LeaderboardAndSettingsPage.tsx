import React, { useMemo, useState } from 'react';
import { Award, Download, Trash2, Trophy, Upload } from 'lucide-react';
import { MetricPill } from '../components/LogoAndCommon';
import { PYTHON_LESSONS } from '../data/pythonCurriculum';
import {
  AppSettings,
  TestDuration,
  ThemeMode,
  TypeNovaStorageState,
  TypingFontSize
} from '../types/typenova';
import { computeAchievements, computeGlobalStats } from '../utils/typingMetrics';

interface LeaderboardPageProps {
  state: TypeNovaStorageState;
}

const DEMO_LEADERBOARD_ROWS: Record<
  'Daily' | 'Weekly' | 'All-Time',
  Array<{ name: string; wpm: number; accuracy: number; mode: string }>
> = {
  Daily: [
    { name: 'CyberFox', wpm: 94, accuracy: 98, mode: 'Speed Test' },
    { name: 'PyPulse', wpm: 86, accuracy: 96, mode: 'Python Academy' },
    { name: 'KeyStream', wpm: 79, accuracy: 97, mode: 'Word Test' },
    { name: 'SyntaxRay', wpm: 72, accuracy: 95, mode: 'Code Typing' }
  ],
  Weekly: [
    { name: 'NovaAce', wpm: 108, accuracy: 99, mode: 'Speed Test' },
    { name: 'QuantumKey', wpm: 97, accuracy: 97, mode: 'Type Attack' },
    { name: 'CyberFox', wpm: 94, accuracy: 98, mode: 'Speed Test' },
    { name: 'PyPulse', wpm: 88, accuracy: 96, mode: 'Python Academy' }
  ],
  'All-Time': [
    { name: 'TurboZero', wpm: 124, accuracy: 99, mode: 'Speed Test' },
    { name: 'NovaAce', wpm: 115, accuracy: 98, mode: 'Word Test' },
    { name: 'QuantumKey', wpm: 104, accuracy: 97, mode: 'Code Typing' },
    { name: 'CyberFox', wpm: 98, accuracy: 98, mode: 'Type Attack' }
  ]
};

export const LeaderboardPage: React.FC<LeaderboardPageProps> = ({ state }) => {
  const [period, setPeriod] = useState<'Daily' | 'Weekly' | 'All-Time'>('Weekly');
  const stats = useMemo(() => computeGlobalStats(state.records), [state.records]);
  const achievements = useMemo(() => computeAchievements(state, PYTHON_LESSONS), [state]);

  const combinedRows = useMemo(() => {
    const you = {
      name: `${state.profile.username} (You — Local)`,
      wpm: stats.bestWpm,
      accuracy: Math.round(stats.bestAccuracy),
      mode: state.records[0]?.mode ?? 'Ready'
    };
    return [...DEMO_LEADERBOARD_ROWS[period], you].sort((a, b) => b.wpm - a.wpm);
  }, [period, state.profile.username, stats.bestWpm, stats.bestAccuracy, state.records]);

  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: 14 }}>
      <div className="tn-card">
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', flexWrap: 'wrap', gap: 10 }}>
          <div>
            <h1 className="tn-display" style={{ margin: 0, fontSize: '1.3rem' }}>
              Leaderboard & Ranks
            </h1>
            <div style={{ fontSize: '0.84rem', color: 'var(--text-muted)' }}>
              Sample Demo Data ranks compared against your real local Personal Best stored in browser localStorage.
            </div>
          </div>
          <div style={{ display: 'flex', gap: 6 }}>
            {(['Daily', 'Weekly', 'All-Time'] as const).map((p) => (
              <button
                key={p}
                type="button"
                className={`tn-chip ${period === p ? 'active' : ''}`}
                onClick={() => setPeriod(p)}
              >
                {p}
              </button>
            ))}
          </div>
        </div>
      </div>

      <div className="tn-metrics-row">
        <MetricPill label="Your Best WPM" value={stats.bestWpm} accent="var(--neon-cyan)" />
        <MetricPill label="Your Best Acc" value={`${Math.round(stats.bestAccuracy)}%`} accent="var(--emerald)" />
        <MetricPill label="Tests Done" value={stats.testsCompleted} accent="var(--electric-purple)" />
      </div>

      <div className="tn-card">
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: 10 }}>
          <span className="tn-display" style={{ fontWeight: 700 }}>
            <Trophy size={16} color="var(--amber)" style={{ verticalAlign: 'middle', marginRight: 6 }} />
            {period} Rankings
          </span>
          <span style={{ fontSize: '0.75rem', color: 'var(--amber)' }}>Demo Data + Your Local Score</span>
        </div>

        <div style={{ display: 'flex', flexDirection: 'column', gap: 8 }}>
          {combinedRows.map((row, idx) => {
            const isYou = row.name.includes('(You — Local)');
            return (
              <div
                key={`${row.name}_${idx}`}
                style={{
                  display: 'flex',
                  justifyContent: 'space-between',
                  alignItems: 'center',
                  padding: '10px 12px',
                  borderRadius: 12,
                  border: `1px solid ${isYou ? 'var(--neon-cyan)' : 'var(--border-card)'}`,
                  background: isYou
                    ? 'color-mix(in srgb, var(--neon-cyan) 12%, var(--bg-elevated))'
                    : 'var(--bg-elevated)'
                }}
              >
                <div>
                  <span className="tn-display" style={{ fontWeight: 700, marginRight: 10, color: 'var(--neon-cyan)' }}>
                    #{idx + 1}
                  </span>
                  <span style={{ fontWeight: isYou ? 700 : 500 }}>{row.name}</span>
                  <span style={{ marginLeft: 8, fontSize: '0.75rem', color: 'var(--text-muted)' }}>
                    {row.mode}
                  </span>
                </div>
                <div style={{ display: 'flex', gap: 12, fontWeight: 700, fontSize: '0.88rem' }}>
                  <span style={{ color: 'var(--neon-cyan)' }}>{row.wpm} WPM</span>
                  <span style={{ color: 'var(--emerald)' }}>{row.accuracy}%</span>
                </div>
              </div>
            );
          })}
        </div>
      </div>

      <div className="tn-card">
        <div style={{ display: 'flex', alignItems: 'center', gap: 8, marginBottom: 10 }}>
          <Award size={18} color="var(--amber)" />
          <h2 className="tn-display" style={{ margin: 0, fontSize: '1.05rem' }}>
            All Achievements ({achievements.filter((a) => a.unlocked).length}/{achievements.length})
          </h2>
        </div>
        <div className="tn-grid-3">
          {achievements.map((a) => (
            <div
              key={a.id}
              style={{
                padding: 10,
                borderRadius: 12,
                background: 'var(--bg-elevated)',
                border: `1px solid ${a.unlocked ? 'var(--emerald)' : 'var(--border-card)'}`,
                opacity: a.unlocked ? 1 : 0.6
              }}
            >
              <div style={{ fontWeight: 700, fontSize: '0.86rem', color: a.unlocked ? 'var(--emerald)' : 'var(--text-primary)' }}>
                {a.unlocked ? '✓ ' : '🔒 '}
                {a.title} (+{a.xpReward} XP)
              </div>
              <div style={{ fontSize: '0.75rem', color: 'var(--text-muted)', marginTop: 2 }}>
                {a.description}
              </div>
            </div>
          ))}
        </div>
      </div>
    </div>
  );
};

interface SettingsPageProps {
  state: TypeNovaStorageState;
  onUpdateSettings: (patch: Partial<AppSettings>) => void;
  onUpdateProfile: (username: string, avatarIndex: number) => void;
  onImportState: (rawJson: string) => boolean;
  onResetAll: () => void;
}

const AVATARS = ['⚡', '🚀', '🛸', '🐍', '💎', '🎮'];

export const SettingsPage: React.FC<SettingsPageProps> = ({
  state,
  onUpdateSettings,
  onUpdateProfile,
  onImportState,
  onResetAll
}) => {
  const [nameInput, setNameInput] = useState(state.profile.username);
  const [importFeedback, setImportFeedback] = useState<string | null>(null);
  const [confirmReset, setConfirmReset] = useState(false);

  const exportJson = () => {
    const blob = new Blob([JSON.stringify(state, null, 2)], { type: 'application/json' });
    const url = URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = `typenova-backup-${new Date().toISOString().slice(0, 10)}.json`;
    a.click();
    URL.revokeObjectURL(url);
  };

  const handleFileUpload = (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    if (!file) return;
    const reader = new FileReader();
    reader.onload = () => {
      const ok = onImportState(String(reader.result ?? ''));
      setImportFeedback(
        ok ? 'Backup imported and saved to localStorage.' : 'Invalid backup file format.'
      );
    };
    reader.readAsText(file);
  };

  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: 14 }}>
      <div className="tn-card">
        <h1 className="tn-display" style={{ margin: 0, fontSize: '1.3rem' }}>
          Profile & Preferences
        </h1>
        <div style={{ fontSize: '0.84rem', color: 'var(--text-muted)', marginTop: 4 }}>
          All web preferences and records persist locally via browser localStorage.
        </div>

        <div style={{ display: 'flex', gap: 10, flexWrap: 'wrap', marginTop: 14, alignItems: 'center' }}>
          <input
            type="text"
            className="tn-input"
            style={{ maxWidth: 260 }}
            value={nameInput}
            maxLength={24}
            onChange={(e) => setNameInput(e.target.value)}
            aria-label="Pilot username"
          />
          <button
            type="button"
            className="tn-btn tn-btn-primary"
            onClick={() => onUpdateProfile(nameInput.trim() || 'NovaPilot', state.profile.avatarIndex)}
          >
            Save Name
          </button>
        </div>

        <div style={{ display: 'flex', gap: 8, marginTop: 12, flexWrap: 'wrap' }}>
          {AVATARS.map((icon, idx) => (
            <button
              key={icon}
              type="button"
              className={`tn-chip ${state.profile.avatarIndex === idx ? 'active' : ''}`}
              onClick={() => onUpdateProfile(state.profile.username, idx)}
            >
              {icon} Avatar {idx + 1}
            </button>
          ))}
        </div>
      </div>

      {/* Appearance & Typing Preferences */}
      <div className="tn-card" style={{ display: 'flex', flexDirection: 'column', gap: 14 }}>
        <div>
          <div style={{ fontWeight: 700, marginBottom: 6 }}>Theme Mode</div>
          <div style={{ display: 'flex', gap: 8, flexWrap: 'wrap' }}>
            {(['dark', 'light', 'system'] as ThemeMode[]).map((mode) => (
              <button
                key={mode}
                type="button"
                className={`tn-chip ${state.settings.themeMode === mode ? 'active' : ''}`}
                onClick={() => onUpdateSettings({ themeMode: mode })}
              >
                {mode.charAt(0).toUpperCase() + mode.slice(1)}
              </button>
            ))}
          </div>
        </div>

        <div>
          <div style={{ fontWeight: 700, marginBottom: 6 }}>Default Test Duration</div>
          <div style={{ display: 'flex', gap: 8, flexWrap: 'wrap' }}>
            {([15, 30, 60, 120] as TestDuration[]).map((dur) => (
              <button
                key={dur}
                type="button"
                className={`tn-chip ${state.settings.defaultDuration === dur ? 'active' : ''}`}
                onClick={() => onUpdateSettings({ defaultDuration: dur })}
              >
                {dur}s
              </button>
            ))}
          </div>
        </div>

        <div>
          <div style={{ fontWeight: 700, marginBottom: 6 }}>Typing Box Font Size</div>
          <div style={{ display: 'flex', gap: 8, flexWrap: 'wrap' }}>
            {(['small', 'medium', 'large'] as TypingFontSize[]).map((sz) => (
              <button
                key={sz}
                type="button"
                className={`tn-chip ${state.settings.typingFontSize === sz ? 'active' : ''}`}
                onClick={() => onUpdateSettings({ typingFontSize: sz })}
              >
                {sz.charAt(0).toUpperCase() + sz.slice(1)}
              </button>
            ))}
          </div>
        </div>

        <div style={{ display: 'flex', gap: 8, flexWrap: 'wrap' }}>
          <button
            type="button"
            className={`tn-chip ${state.settings.soundEnabled ? 'active' : ''}`}
            onClick={() => onUpdateSettings({ soundEnabled: !state.settings.soundEnabled })}
          >
            Sound Effects: {state.settings.soundEnabled ? 'ON' : 'OFF'}
          </button>
          <button
            type="button"
            className={`tn-chip ${state.settings.showVirtualKeyboard ? 'active' : ''}`}
            onClick={() =>
              onUpdateSettings({ showVirtualKeyboard: !state.settings.showVirtualKeyboard })
            }
          >
            Virtual Keyboard Default: {state.settings.showVirtualKeyboard ? 'ON' : 'OFF'}
          </button>
          <button
            type="button"
            className={`tn-chip ${state.settings.showFingerZones ? 'active' : ''}`}
            onClick={() => onUpdateSettings({ showFingerZones: !state.settings.showFingerZones })}
          >
            Finger-Zone Colors: {state.settings.showFingerZones ? 'ON' : 'OFF'}
          </button>
        </div>
      </div>

      {/* Backup & Reset */}
      <div className="tn-card">
        <div style={{ fontWeight: 700, marginBottom: 8 }}>Data Backup & Reset</div>
        <div style={{ display: 'flex', gap: 10, flexWrap: 'wrap', alignItems: 'center' }}>
          <button type="button" className="tn-btn tn-btn-outline" onClick={exportJson}>
            <Download size={16} /> Export Progress JSON
          </button>

          <label className="tn-btn tn-btn-outline" style={{ cursor: 'pointer' }}>
            <Upload size={16} /> Import Backup JSON
            <input
              type="file"
              accept="application/json"
              onChange={handleFileUpload}
              style={{ display: 'none' }}
            />
          </label>

          {!confirmReset ? (
            <button
              type="button"
              className="tn-btn tn-btn-outline"
              style={{ borderColor: 'var(--crimson)', color: 'var(--crimson)' }}
              onClick={() => setConfirmReset(true)}
            >
              <Trash2 size={16} /> Reset All Data
            </button>
          ) : (
            <div style={{ display: 'flex', gap: 8, alignItems: 'center' }}>
              <button
                type="button"
                className="tn-btn"
                style={{ background: 'var(--crimson)', color: '#fff' }}
                onClick={() => {
                  onResetAll();
                  setConfirmReset(false);
                  setImportFeedback('All local progress cleared.');
                }}
              >
                Confirm Wipe
              </button>
              <button
                type="button"
                className="tn-btn tn-btn-outline"
                onClick={() => setConfirmReset(false)}
              >
                Cancel
              </button>
            </div>
          )}
        </div>
        {importFeedback && (
          <div style={{ marginTop: 10, fontSize: '0.84rem', color: 'var(--neon-cyan)' }}>
            {importFeedback}
          </div>
        )}
      </div>
    </div>
  );
};

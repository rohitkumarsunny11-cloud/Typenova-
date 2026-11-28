import React, { useCallback, useEffect, useMemo, useRef, useState } from 'react';
import { Award, Pause, Play, Printer, RotateCcw } from 'lucide-react';
import { MetricPill } from '../components/LogoAndCommon';
import { TypingArea } from '../components/TypingArea';
import { PASSAGES_BY_DIFFICULTY } from '../data/content';
import { Difficulty, TestDuration, TestRecord, TypeNovaStorageState } from '../types/typenova';
import {
  computeAccuracy,
  computeGrossWpm,
  computeNetWpm,
  soundEngine
} from '../utils/typingMetrics';

interface SpeedTestPageProps {
  state: TypeNovaStorageState;
  onRecordComplete: (record: TestRecord, xpEarned: number) => void;
}

const DURATIONS: TestDuration[] = [15, 30, 60, 120];
const DIFFICULTIES: Difficulty[] = ['Easy', 'Medium', 'Hard'];

function pickPassage(diff: Difficulty, prev?: string): string {
  const list = PASSAGES_BY_DIFFICULTY[diff];
  const filtered = list.filter((p) => p !== prev);
  const pool = filtered.length > 0 ? filtered : list;
  const first = pool[Math.floor(Math.random() * pool.length)];
  const second = list[Math.floor(Math.random() * list.length)];
  return `${first} ${second}`;
}

export const SpeedTestPage: React.FC<SpeedTestPageProps> = ({ state, onRecordComplete }) => {
  const [duration, setDuration] = useState<TestDuration>(state.settings.defaultDuration);
  const [difficulty, setDifficulty] = useState<Difficulty>('Medium');
  const [passage, setPassage] = useState<string>(() => pickPassage('Medium'));
  const [typedText, setTypedText] = useState('');
  const [correctKeys, setCorrectKeys] = useState(0);
  const [totalKeys, setTotalKeys] = useState(0);
  const [remainingSeconds, setRemainingSeconds] = useState<number>(state.settings.defaultDuration);
  const [phase, setPhase] = useState<'ready' | 'running' | 'paused' | 'finished'>('ready');
  const [showCertificate, setShowCertificate] = useState(false);

  const savedResultRef = useRef(false);

  const metrics = useMemo(() => {
    const elapsedSec = Math.max(1, duration - remainingSeconds);
    const elapsedMillis = phase === 'ready' ? 0 : elapsedSec * 1000;
    let correctChars = 0;
    let uncorrectedErrors = 0;
    const len = Math.min(typedText.length, passage.length);
    for (let i = 0; i < len; i++) {
      if (typedText[i] === passage[i]) correctChars++;
      else uncorrectedErrors++;
    }
    const grossWpm = computeGrossWpm(correctChars, elapsedMillis);
    const netWpm = computeNetWpm(correctChars, uncorrectedErrors, elapsedMillis);
    const accuracy = computeAccuracy(correctKeys, totalKeys);
    const wordsTyped = typedText.trim() ? typedText.trim().split(/\s+/).length : 0;
    return { grossWpm, netWpm, accuracy, uncorrectedErrors, wordsTyped, elapsedSec };
  }, [duration, remainingSeconds, phase, typedText, passage, correctKeys, totalKeys]);

  const finishTest = useCallback(() => {
    setPhase('finished');
    if (savedResultRef.current) return;
    savedResultRef.current = true;
    soundEngine.playSuccess();

    const actualSecs = Math.max(1, duration - remainingSeconds);
    let correctChars = 0;
    let errors = 0;
    const len = Math.min(typedText.length, passage.length);
    for (let i = 0; i < len; i++) {
      if (typedText[i] === passage[i]) correctChars++;
      else errors++;
    }
    const grossWpm = computeGrossWpm(correctChars, actualSecs * 1000);
    const netWpm = computeNetWpm(correctChars, errors, actualSecs * 1000);
    const accuracy = computeAccuracy(correctKeys, totalKeys);
    const wordsTyped = typedText.trim() ? typedText.trim().split(/\s+/).length : 0;

    const record: TestRecord = {
      id: `speed_${Date.now()}_${Math.random().toString(36).slice(2, 6)}`,
      mode: 'Speed Test',
      subMode: `${difficulty} (${duration}s)`,
      grossWpm,
      netWpm,
      accuracy,
      errors,
      wordsTyped,
      durationSeconds: actualSecs,
      timestampMillis: Date.now()
    };
    const xpEarned = Math.max(20, Math.round(netWpm * 0.6 + accuracy * 0.2));
    onRecordComplete(record, xpEarned);
  }, [duration, remainingSeconds, typedText, passage, correctKeys, totalKeys, difficulty, onRecordComplete]);

  useEffect(() => {
    if (phase !== 'running') return;
    const timer = window.setInterval(() => {
      setRemainingSeconds((prev) => {
        if (prev <= 1) {
          return 0;
        }
        return prev - 1;
      });
    }, 1000);
    return () => window.clearInterval(timer);
  }, [phase]);

  useEffect(() => {
    if (phase === 'running' && remainingSeconds === 0) {
      finishTest();
    }
  }, [phase, remainingSeconds, finishTest]);

  const resetTest = (newDur: TestDuration = duration, newDiff: Difficulty = difficulty) => {
    savedResultRef.current = false;
    setPhase('ready');
    setTypedText('');
    setCorrectKeys(0);
    setTotalKeys(0);
    setRemainingSeconds(newDur);
    setShowCertificate(false);
    setPassage((prev) => pickPassage(newDiff, prev));
  };

  const handleTypeChar = (ch: string) => {
    if (phase === 'finished' || phase === 'paused') return;
    if (phase === 'ready') {
      setPhase('running');
    }
    if (typedText.length >= passage.length) {
      finishTest();
      return;
    }
    const expected = passage[typedText.length];
    const nextTyped = typedText + ch;
    setTypedText(nextTyped);
    setTotalKeys((k) => k + 1);
    if (ch === expected) {
      setCorrectKeys((k) => k + 1);
      soundEngine.playKey();
    } else {
      soundEngine.playError();
    }
    if (nextTyped.length >= passage.length) {
      window.setTimeout(() => finishTest(), 20);
    }
  };

  const handleBackspace = () => {
    if (phase !== 'running' || typedText.length === 0) return;
    setTypedText((t) => t.slice(0, -1));
  };

  const certificateEligible = phase === 'finished' && metrics.accuracy >= 90;

  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: 14 }}>
      <div className="tn-card">
        <div
          style={{
            display: 'flex',
            justifyContent: 'space-between',
            alignItems: 'center',
            flexWrap: 'wrap',
            gap: 10
          }}
        >
          <div>
            <h1 className="tn-display" style={{ margin: 0, fontSize: '1.3rem' }}>
              Typing Speed Test
            </h1>
            <div style={{ fontSize: '0.84rem', color: 'var(--text-muted)' }}>
              Timer starts automatically on your first keystroke. No paste allowed.
            </div>
          </div>

          <div style={{ display: 'flex', gap: 8, flexWrap: 'wrap' }}>
            {phase === 'running' && (
              <button
                type="button"
                className="tn-btn tn-btn-outline"
                onClick={() => setPhase('paused')}
              >
                <Pause size={16} /> Pause
              </button>
            )}
            {phase === 'paused' && (
              <button
                type="button"
                className="tn-btn tn-btn-primary"
                onClick={() => setPhase('running')}
              >
                <Play size={16} /> Resume
              </button>
            )}
            <button
              type="button"
              className="tn-btn tn-btn-outline"
              onClick={() => resetTest()}
            >
              <RotateCcw size={16} /> New Passage
            </button>
          </div>
        </div>

        {/* Duration & Difficulty Selectors */}
        <div style={{ display: 'flex', gap: 12, flexWrap: 'wrap', marginTop: 12 }}>
          <div style={{ display: 'flex', gap: 6, flexWrap: 'wrap', alignItems: 'center' }}>
            <span style={{ fontSize: '0.8rem', color: 'var(--text-muted)' }}>Time:</span>
            {DURATIONS.map((d) => (
              <button
                key={d}
                type="button"
                className={`tn-chip ${duration === d ? 'active' : ''}`}
                disabled={phase === 'running'}
                onClick={() => {
                  setDuration(d);
                  resetTest(d, difficulty);
                }}
              >
                {d}s
              </button>
            ))}
          </div>

          <div style={{ display: 'flex', gap: 6, flexWrap: 'wrap', alignItems: 'center' }}>
            <span style={{ fontSize: '0.8rem', color: 'var(--text-muted)' }}>Difficulty:</span>
            {DIFFICULTIES.map((diff) => (
              <button
                key={diff}
                type="button"
                className={`tn-chip ${difficulty === diff ? 'active' : ''}`}
                disabled={phase === 'running'}
                onClick={() => {
                  setDifficulty(diff);
                  resetTest(duration, diff);
                }}
              >
                {diff}
              </button>
            ))}
          </div>
        </div>
      </div>

      {/* Live Telemetry */}
      <div className="tn-metrics-row">
        <MetricPill label="Net WPM" value={metrics.netWpm} accent="var(--neon-cyan)" />
        <MetricPill label="Accuracy" value={`${Math.round(metrics.accuracy)}%`} accent="var(--emerald)" />
        <MetricPill
          label="Time Left"
          value={`${remainingSeconds}s`}
          accent={remainingSeconds <= 5 && phase === 'running' ? 'var(--crimson)' : 'var(--electric-purple)'}
        />
      </div>

      {phase === 'paused' ? (
        <div className="tn-card" style={{ textAlign: 'center', padding: 28 }}>
          <h2 className="tn-display" style={{ marginTop: 0 }}>Test Paused</h2>
          <p style={{ color: 'var(--text-muted)' }}>Resume when your hands are back on the home row.</p>
          <button
            type="button"
            className="tn-btn tn-btn-primary"
            onClick={() => setPhase('running')}
          >
            <Play size={16} /> Resume Typing
          </button>
        </div>
      ) : (
        <div className="tn-card">
          <TypingArea
            targetText={passage}
            typedText={typedText}
            fontSize={state.settings.typingFontSize}
            showVirtualKeyboard={state.settings.showVirtualKeyboard}
            showFingerZones={state.settings.showFingerZones}
            disabled={phase === 'finished'}
            onTypeChar={handleTypeChar}
            onBackspace={handleBackspace}
            onReset={() => resetTest()}
          />
        </div>
      )}

      {/* Results Card */}
      {phase === 'finished' && (
        <div
          className="tn-card"
          style={{
            borderColor: 'var(--emerald)',
            background: 'color-mix(in srgb, var(--emerald) 10%, var(--bg-surface))'
          }}
        >
          <h2 className="tn-display" style={{ margin: '0 0 8px' }}>
            Session Complete
          </h2>
          <div className="tn-metrics-row">
            <MetricPill label="Net WPM" value={metrics.netWpm} accent="var(--neon-cyan)" />
            <MetricPill label="Gross WPM" value={metrics.grossWpm} accent="var(--electric-blue)" />
            <MetricPill label="Errors" value={metrics.uncorrectedErrors} accent="var(--crimson)" />
          </div>
          <div style={{ display: 'flex', gap: 10, marginTop: 12, flexWrap: 'wrap' }}>
            <button
              type="button"
              className="tn-btn tn-btn-primary"
              onClick={() => resetTest()}
            >
              <RotateCcw size={16} /> Try Again
            </button>
            {certificateEligible ? (
              <button
                type="button"
                className="tn-btn tn-btn-purple"
                onClick={() => setShowCertificate((v) => !v)}
              >
                <Award size={16} /> {showCertificate ? 'Hide Certificate' : 'View Practice Certificate'}
              </button>
            ) : (
              <span style={{ alignSelf: 'center', fontSize: '0.84rem', color: 'var(--text-muted)' }}>
                Reach 90%+ accuracy to unlock a Printable Practice Certificate.
              </span>
            )}
          </div>
        </div>
      )}

      {/* Printable Certificate */}
      {showCertificate && certificateEligible && (
        <div
          className="tn-card"
          style={{
            border: '2px solid var(--neon-cyan)',
            padding: 24,
            textAlign: 'center'
          }}
        >
          <div style={{ fontSize: '0.78rem', letterSpacing: '0.16em', color: 'var(--neon-cyan)', fontWeight: 700 }}>
            TYPENOVA PRACTICE CERTIFICATE
          </div>
          <h2 className="tn-display" style={{ margin: '8px 0 4px', fontSize: '1.6rem' }}>
            {state.profile.username}
          </h2>
          <p style={{ color: 'var(--text-muted)', margin: '0 0 14px' }}>
            Completed a {duration}s {difficulty} Typing Speed Test with verified precision.
          </p>
          <div style={{ display: 'flex', justifyContent: 'center', gap: 24, flexWrap: 'wrap', fontWeight: 700 }}>
            <span>Speed: {metrics.netWpm} Net WPM</span>
            <span>Accuracy: {Math.round(metrics.accuracy)}%</span>
            <span>Date: {new Date().toLocaleDateString()}</span>
          </div>
          <div className="no-print" style={{ marginTop: 14 }}>
            <button
              type="button"
              className="tn-btn tn-btn-outline"
              onClick={() => window.print()}
            >
              <Printer size={16} /> Print / Save PDF
            </button>
          </div>
        </div>
      )}
    </div>
  );
};

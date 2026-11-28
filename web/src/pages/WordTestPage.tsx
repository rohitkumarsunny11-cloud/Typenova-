import React, { useCallback, useEffect, useRef, useState } from 'react';
import { RotateCcw } from 'lucide-react';
import { MetricPill } from '../components/LogoAndCommon';
import { generateWordQueue } from '../data/content';
import { TestDuration, TestRecord, TypeNovaStorageState, WordCategory } from '../types/typenova';
import {
  computeAccuracy,
  computeGrossWpm,
  computeNetWpm,
  soundEngine
} from '../utils/typingMetrics';

interface WordTestPageProps {
  state: TypeNovaStorageState;
  onRecordComplete: (record: TestRecord, xpEarned: number) => void;
}

const CATEGORIES: WordCategory[] = ['Easy Common', 'Medium Everyday', 'Advanced', 'Academic'];
const DURATIONS: TestDuration[] = [15, 30, 60, 120];

export const WordTestPage: React.FC<WordTestPageProps> = ({ state, onRecordComplete }) => {
  const [category, setCategory] = useState<WordCategory>('Medium Everyday');
  const [duration, setDuration] = useState<TestDuration>(state.settings.defaultDuration);
  const [words, setWords] = useState<string[]>(() => generateWordQueue('Medium Everyday', 50));
  const [wordIndex, setWordIndex] = useState(0);
  const [currentInput, setCurrentInput] = useState('');
  const [correctWords, setCorrectWords] = useState(0);
  const [wrongWords, setWrongWords] = useState(0);
  const [correctChars, setCorrectChars] = useState(0);
  const [totalChars, setTotalChars] = useState(0);
  const [remainingSeconds, setRemainingSeconds] = useState<number>(state.settings.defaultDuration);
  const [phase, setPhase] = useState<'ready' | 'running' | 'finished'>('ready');

  const inputRef = useRef<HTMLInputElement | null>(null);
  const savedRef = useRef(false);

  const elapsedSecs = Math.max(1, duration - remainingSeconds);
  const elapsedMs = phase === 'ready' ? 0 : elapsedSecs * 1000;
  const netWpm = computeNetWpm(correctChars, wrongWords, elapsedMs);
  const grossWpm = computeGrossWpm(correctChars, elapsedMs);
  const accuracy = computeAccuracy(correctChars, totalChars);

  const finishSession = useCallback(() => {
    setPhase('finished');
    if (savedRef.current) return;
    savedRef.current = true;
    soundEngine.playSuccess();

    const actualSecs = Math.max(1, duration - remainingSeconds);
    const finalNet = computeNetWpm(correctChars, wrongWords, actualSecs * 1000);
    const finalGross = computeGrossWpm(correctChars, actualSecs * 1000);
    const finalAcc = computeAccuracy(correctChars, totalChars);

    const record: TestRecord = {
      id: `word_${Date.now()}_${Math.random().toString(36).slice(2, 6)}`,
      mode: 'Word Test',
      subMode: `${category} (${duration}s)`,
      grossWpm: finalGross,
      netWpm: finalNet,
      accuracy: finalAcc,
      errors: wrongWords,
      wordsTyped: correctWords + wrongWords,
      durationSeconds: actualSecs,
      timestampMillis: Date.now()
    };
    onRecordComplete(record, Math.max(18, correctWords * 3));
  }, [duration, remainingSeconds, correctChars, wrongWords, totalChars, category, correctWords, onRecordComplete]);

  useEffect(() => {
    if (phase !== 'running') return;
    const t = window.setInterval(() => {
      setRemainingSeconds((prev) => (prev <= 1 ? 0 : prev - 1));
    }, 1000);
    return () => window.clearInterval(t);
  }, [phase]);

  useEffect(() => {
    if (phase === 'running' && remainingSeconds === 0) {
      finishSession();
    }
  }, [phase, remainingSeconds, finishSession]);

  const resetTest = (newCat: WordCategory = category, newDur: TestDuration = duration) => {
    savedRef.current = false;
    setPhase('ready');
    setWords(generateWordQueue(newCat, 55));
    setWordIndex(0);
    setCurrentInput('');
    setCorrectWords(0);
    setWrongWords(0);
    setCorrectChars(0);
    setTotalChars(0);
    setRemainingSeconds(newDur);
    inputRef.current?.focus();
  };

  const submitCurrentWord = (typedWord: string) => {
    const clean = typedWord.trim();
    if (!clean) return; // Block blank Spacebar skipping!
    const target = words[wordIndex] ?? '';
    const isMatch = clean === target;

    setTotalChars((c) => c + clean.length + 1);
    if (isMatch) {
      setCorrectWords((w) => w + 1);
      setCorrectChars((c) => c + target.length + 1);
      soundEngine.playKey();
    } else {
      setWrongWords((w) => w + 1);
      soundEngine.playError();
    }

    setCurrentInput('');
    const nextIdx = wordIndex + 1;
    setWordIndex(nextIdx);
    if (nextIdx >= words.length - 12) {
      setWords((prev) => [...prev, ...generateWordQueue(category, 30)]);
    }
  };

  const handleInputChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    if (phase === 'finished') return;
    const val = e.target.value;
    if (phase === 'ready' && val.trim().length > 0) {
      setPhase('running');
    }
    if (val.endsWith(' ')) {
      const stripped = val.slice(0, -1);
      if (stripped.trim().length > 0) {
        submitCurrentWord(stripped);
      } else {
        setCurrentInput('');
      }
      return;
    }
    setCurrentInput(val);
  };

  const activeWord = words[wordIndex] ?? '';

  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: 14 }}>
      <div className="tn-card">
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', flexWrap: 'wrap', gap: 10 }}>
          <div>
            <h1 className="tn-display" style={{ margin: 0, fontSize: '1.3rem' }}>
              Word-Only Typing Test
            </h1>
            <div style={{ fontSize: '0.84rem', color: 'var(--text-muted)' }}>
              Type each highlighted word and press Space to submit. Empty skips are blocked.
            </div>
          </div>
          <button type="button" className="tn-btn tn-btn-outline" onClick={() => resetTest()}>
            <RotateCcw size={16} /> Restart
          </button>
        </div>

        <div style={{ display: 'flex', gap: 8, flexWrap: 'wrap', marginTop: 12 }}>
          {CATEGORIES.map((cat) => (
            <button
              key={cat}
              type="button"
              className={`tn-chip ${category === cat ? 'active' : ''}`}
              disabled={phase === 'running'}
              onClick={() => {
                setCategory(cat);
                resetTest(cat, duration);
              }}
            >
              {cat}
            </button>
          ))}
        </div>

        <div style={{ display: 'flex', gap: 6, flexWrap: 'wrap', marginTop: 8 }}>
          {DURATIONS.map((d) => (
            <button
              key={d}
              type="button"
              className={`tn-chip ${duration === d ? 'active' : ''}`}
              disabled={phase === 'running'}
              onClick={() => {
                setDuration(d);
                resetTest(category, d);
              }}
            >
              {d}s
            </button>
          ))}
        </div>
      </div>

      <div className="tn-metrics-row">
        <MetricPill label="Net WPM" value={netWpm} accent="var(--neon-cyan)" />
        <MetricPill label="Accuracy" value={`${Math.round(accuracy)}%`} accent="var(--emerald)" />
        <MetricPill label="Time Left" value={`${remainingSeconds}s`} accent="var(--electric-purple)" />
      </div>

      {/* Upcoming Words Strip */}
      <div className="tn-card">
        <div
          style={{
            display: 'flex',
            flexWrap: 'wrap',
            gap: 10,
            padding: 14,
            borderRadius: 14,
            background: 'var(--bg-void)',
            border: '1px solid var(--border-card)',
            marginBottom: 12
          }}
        >
          {words.slice(wordIndex, wordIndex + 14).map((word, idx) => {
            const isCurrent = idx === 0;
            const mismatch =
              isCurrent && currentInput.length > 0 && !word.startsWith(currentInput);
            return (
              <span
                key={`${wordIndex + idx}_${word}`}
                className="tn-mono"
                style={{
                  padding: '4px 10px',
                  borderRadius: 8,
                  fontSize: '1.05rem',
                  fontWeight: isCurrent ? 700 : 500,
                  border: isCurrent
                    ? `1px solid ${mismatch ? 'var(--crimson)' : 'var(--neon-cyan)'}`
                    : '1px solid transparent',
                  background: isCurrent
                    ? mismatch
                      ? 'color-mix(in srgb, var(--crimson) 20%, transparent)'
                      : 'var(--cursor-bg)'
                    : 'transparent',
                  color: isCurrent
                    ? mismatch
                      ? 'var(--crimson)'
                      : 'var(--neon-cyan)'
                    : 'var(--text-muted)'
                }}
              >
                {word}
              </span>
            );
          })}
        </div>

        <input
          ref={inputRef}
          type="text"
          className="tn-input tn-mono"
          value={currentInput}
          disabled={phase === 'finished'}
          onChange={handleInputChange}
          onPaste={(e) => e.preventDefault()}
          autoCapitalize="none"
          autoComplete="off"
          autoCorrect="off"
          spellCheck={false}
          placeholder={
            phase === 'finished'
              ? 'Session finished — press Restart'
              : `Type "${activeWord}" + Space...`
          }
        />
      </div>

      {phase === 'finished' && (
        <div
          className="tn-card"
          style={{
            borderColor: 'var(--emerald)',
            background: 'color-mix(in srgb, var(--emerald) 10%, var(--bg-surface))'
          }}
        >
          <h2 className="tn-display" style={{ margin: '0 0 8px' }}>Word Test Summary</h2>
          <div className="tn-metrics-row">
            <MetricPill label="Correct Words" value={correctWords} accent="var(--emerald)" />
            <MetricPill label="Missed Words" value={wrongWords} accent="var(--crimson)" />
            <MetricPill label="Gross WPM" value={grossWpm} accent="var(--neon-cyan)" />
          </div>
        </div>
      )}
    </div>
  );
};

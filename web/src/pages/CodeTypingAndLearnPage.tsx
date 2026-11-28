import React, { useMemo, useState } from 'react';
import { CheckCircle2, Code2, GraduationCap, RotateCcw } from 'lucide-react';
import { MetricPill } from '../components/LogoAndCommon';
import { TypingArea } from '../components/TypingArea';
import { CODE_SNIPPETS, LEARN_LESSONS } from '../data/content';
import {
  CodeLanguage,
  LessonProgress,
  TestRecord,
  TypeNovaStorageState
} from '../types/typenova';
import {
  computeAccuracy,
  computeGrossWpm,
  computeNetWpm,
  soundEngine
} from '../utils/typingMetrics';

interface CodeTypingPageProps {
  state: TypeNovaStorageState;
  onRecordComplete: (record: TestRecord, xpEarned: number) => void;
}

const CODE_LANGS: CodeLanguage[] = ['Python', 'JavaScript', 'HTML', 'CSS', 'Java'];

export const CodeTypingPage: React.FC<CodeTypingPageProps> = ({ state, onRecordComplete }) => {
  const [selectedLang, setSelectedLang] = useState<CodeLanguage>('Python');
  const filteredSnippets = useMemo(
    () => CODE_SNIPPETS.filter((s) => s.language === selectedLang),
    [selectedLang]
  );
  const [snippetId, setSnippetId] = useState<string>(CODE_SNIPPETS[0].id);

  const activeSnippet =
    filteredSnippets.find((s) => s.id === snippetId) ?? filteredSnippets[0];

  const [typedText, setTypedText] = useState('');
  const [startedAt, setStartedAt] = useState<number | null>(null);
  const [correctKeys, setCorrectKeys] = useState(0);
  const [totalKeys, setTotalKeys] = useState(0);
  const [completed, setCompleted] = useState(false);

  const resetSnippet = (nextId?: string) => {
    if (nextId) setSnippetId(nextId);
    setTypedText('');
    setStartedAt(null);
    setCorrectKeys(0);
    setTotalKeys(0);
    setCompleted(false);
  };

  const elapsedMs = startedAt ? Math.max(1000, Date.now() - startedAt) : 0;
  let correctChars = 0;
  let errors = 0;
  for (let i = 0; i < typedText.length && i < activeSnippet.code.length; i++) {
    if (typedText[i] === activeSnippet.code[i]) correctChars++;
    else errors++;
  }
  const netWpm = computeNetWpm(correctChars, errors, elapsedMs);
  const accuracy = computeAccuracy(correctKeys, totalKeys);

  const finishSnippet = (nextTyped: string, finalCorrect: number, finalTotal: number) => {
    setCompleted(true);
    soundEngine.playSuccess();
    const secs = Math.max(1, Math.round((Date.now() - (startedAt ?? Date.now())) / 1000));
    let cChars = 0;
    let errs = 0;
    for (let i = 0; i < nextTyped.length && i < activeSnippet.code.length; i++) {
      if (nextTyped[i] === activeSnippet.code[i]) cChars++;
      else errs++;
    }
    const finalNet = computeNetWpm(cChars, errs, secs * 1000);
    const finalGross = computeGrossWpm(cChars, secs * 1000);
    const finalAcc = computeAccuracy(finalCorrect, finalTotal);

    const record: TestRecord = {
      id: `code_${Date.now()}_${Math.random().toString(36).slice(2, 6)}`,
      mode: 'Code Typing',
      subMode: `${activeSnippet.language} • ${activeSnippet.title}`,
      grossWpm: finalGross,
      netWpm: finalNet,
      accuracy: finalAcc,
      errors: errs,
      wordsTyped: activeSnippet.code.split(/\s+/).length,
      durationSeconds: secs,
      timestampMillis: Date.now()
    };
    onRecordComplete(record, Math.max(25, Math.round(finalAcc * 0.4)));
  };

  const handleChar = (ch: string) => {
    if (completed) return;
    if (!startedAt) setStartedAt(Date.now());
    const idx = typedText.length;
    if (idx >= activeSnippet.code.length) return;
    const expected = activeSnippet.code[idx];
    const nextTyped = typedText + ch;
    const nextCorrect = correctKeys + (ch === expected ? 1 : 0);
    const nextTotal = totalKeys + 1;

    setTypedText(nextTyped);
    setCorrectKeys(nextCorrect);
    setTotalKeys(nextTotal);
    if (ch === expected) soundEngine.playKey();
    else soundEngine.playError();

    if (nextTyped.length >= activeSnippet.code.length) {
      finishSnippet(nextTyped, nextCorrect, nextTotal);
    }
  };

  const handleSmartTab = () => {
    if (completed) return;
    if (!startedAt) setStartedAt(Date.now());
    let spaces = 0;
    while (
      typedText.length + spaces < activeSnippet.code.length &&
      activeSnippet.code[typedText.length + spaces] === ' ' &&
      spaces < 4
    ) {
      spaces++;
    }
    const insert = ' '.repeat(Math.max(1, spaces));
    let nextTyped = typedText;
    let nextCorrect = correctKeys;
    let nextTotal = totalKeys;
    for (const ch of insert) {
      if (nextTyped.length >= activeSnippet.code.length) break;
      const exp = activeSnippet.code[nextTyped.length];
      nextTyped += ch;
      nextTotal += 1;
      if (ch === exp) nextCorrect += 1;
    }
    setTypedText(nextTyped);
    setCorrectKeys(nextCorrect);
    setTotalKeys(nextTotal);
    soundEngine.playKey();
    if (nextTyped.length >= activeSnippet.code.length) {
      finishSnippet(nextTyped, nextCorrect, nextTotal);
    }
  };

  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: 14 }}>
      <div className="tn-card">
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', flexWrap: 'wrap', gap: 10 }}>
          <div>
            <h1 className="tn-display" style={{ margin: 0, fontSize: '1.3rem' }}>
              Code Typing Lab
            </h1>
            <div style={{ fontSize: '0.84rem', color: 'var(--text-muted)' }}>
              Practice punctuation, brackets, Enter newlines, and Tab indentation across 5 languages.
            </div>
          </div>
          <button type="button" className="tn-btn tn-btn-outline" onClick={() => resetSnippet()}>
            <RotateCcw size={16} /> Restart Snippet
          </button>
        </div>

        <div style={{ display: 'flex', gap: 8, flexWrap: 'wrap', marginTop: 12 }}>
          {CODE_LANGS.map((lang) => (
            <button
              key={lang}
              type="button"
              className={`tn-chip ${selectedLang === lang ? 'active' : ''}`}
              onClick={() => {
                setSelectedLang(lang);
                const first = CODE_SNIPPETS.find((s) => s.language === lang);
                if (first) resetSnippet(first.id);
              }}
            >
              <Code2 size={14} /> {lang}
            </button>
          ))}
        </div>

        <div style={{ display: 'flex', gap: 8, flexWrap: 'wrap', marginTop: 8 }}>
          {filteredSnippets.map((snip) => (
            <button
              key={snip.id}
              type="button"
              className={`tn-chip ${activeSnippet.id === snip.id ? 'active' : ''}`}
              onClick={() => resetSnippet(snip.id)}
            >
              {snip.level}: {snip.title}
            </button>
          ))}
        </div>
      </div>

      <div className="tn-metrics-row">
        <MetricPill label="Net WPM" value={netWpm} accent="var(--neon-cyan)" />
        <MetricPill label="Accuracy" value={`${Math.round(accuracy)}%`} accent="var(--emerald)" />
        <MetricPill
          label="Progress"
          value={`${Math.round((typedText.length / activeSnippet.code.length) * 100)}%`}
          accent="var(--electric-purple)"
        />
      </div>

      <div className="tn-card">
        <TypingArea
          targetText={activeSnippet.code}
          typedText={typedText}
          isCodeMode
          fontSize={state.settings.typingFontSize}
          showVirtualKeyboard={state.settings.showVirtualKeyboard}
          showFingerZones={state.settings.showFingerZones}
          disabled={completed}
          onTypeChar={handleChar}
          onBackspace={() => {
            if (!completed && typedText.length > 0) setTypedText((t) => t.slice(0, -1));
          }}
          onSmartTab={handleSmartTab}
          onReset={() => resetSnippet()}
        />
      </div>

      {completed && (
        <div
          className="tn-card"
          style={{
            borderColor: 'var(--emerald)',
            background: 'color-mix(in srgb, var(--emerald) 10%, var(--bg-surface))'
          }}
        >
          <div style={{ fontWeight: 700, color: 'var(--emerald)' }}>
            ✓ {activeSnippet.language} Snippet Completed — {netWpm} WPM at {Math.round(accuracy)}% accuracy
          </div>
        </div>
      )}
    </div>
  );
};

interface LearnPageProps {
  state: TypeNovaStorageState;
  onLessonComplete: (progress: LessonProgress, record: TestRecord, xpEarned: number) => void;
}

export const LearnPage: React.FC<LearnPageProps> = ({ state, onLessonComplete }) => {
  const [selectedId, setSelectedId] = useState(LEARN_LESSONS[0].id);
  const activeLesson = LEARN_LESSONS.find((l) => l.id === selectedId) ?? LEARN_LESSONS[0];

  const [typedText, setTypedText] = useState('');
  const [startedAt, setStartedAt] = useState<number | null>(null);
  const [correctKeys, setCorrectKeys] = useState(0);
  const [totalKeys, setTotalKeys] = useState(0);
  const [finished, setFinished] = useState(false);

  const resetDrill = (nextId?: string) => {
    if (nextId) setSelectedId(nextId);
    setTypedText('');
    setStartedAt(null);
    setCorrectKeys(0);
    setTotalKeys(0);
    setFinished(false);
  };

  const elapsedMs = startedAt ? Math.max(1000, Date.now() - startedAt) : 0;
  let correctChars = 0;
  let errors = 0;
  for (let i = 0; i < typedText.length && i < activeLesson.drillText.length; i++) {
    if (typedText[i] === activeLesson.drillText[i]) correctChars++;
    else errors++;
  }
  const netWpm = computeNetWpm(correctChars, errors, elapsedMs);
  const accuracy = computeAccuracy(correctKeys, totalKeys);

  const handleChar = (ch: string) => {
    if (finished) return;
    if (!startedAt) setStartedAt(Date.now());
    const idx = typedText.length;
    if (idx >= activeLesson.drillText.length) return;
    const expected = activeLesson.drillText[idx];
    const nextTyped = typedText + ch;
    const nextCorrect = correctKeys + (ch === expected ? 1 : 0);
    const nextTotal = totalKeys + 1;

    setTypedText(nextTyped);
    setCorrectKeys(nextCorrect);
    setTotalKeys(nextTotal);
    if (ch === expected) soundEngine.playKey();
    else soundEngine.playError();

    if (nextTyped.length >= activeLesson.drillText.length) {
      setFinished(true);
      soundEngine.playSuccess();
      const secs = Math.max(1, Math.round((Date.now() - (startedAt ?? Date.now())) / 1000));
      let cChars = 0;
      let errs = 0;
      for (let i = 0; i < nextTyped.length && i < activeLesson.drillText.length; i++) {
        if (nextTyped[i] === activeLesson.drillText[i]) cChars++;
        else errs++;
      }
      const fNet = computeNetWpm(cChars, errs, secs * 1000);
      const fGross = computeGrossWpm(cChars, secs * 1000);
      const fAcc = computeAccuracy(nextCorrect, nextTotal);
      const prev = state.lessonProgress[activeLesson.id];
      const passed = fAcc >= activeLesson.targetAccuracy && fNet >= activeLesson.targetWpm * 0.7;

      onLessonComplete(
        {
          lessonId: activeLesson.id,
          completed: Boolean(prev?.completed) || passed,
          bestWpm: Math.max(prev?.bestWpm ?? 0, fNet),
          bestAccuracy: Math.max(prev?.bestAccuracy ?? 0, fAcc),
          attempts: (prev?.attempts ?? 0) + 1
        },
        {
          id: `learn_${Date.now()}`,
          mode: 'Learn Typing',
          subMode: activeLesson.title,
          grossWpm: fGross,
          netWpm: fNet,
          accuracy: fAcc,
          errors: errs,
          wordsTyped: activeLesson.drillText.split(/\s+/).length,
          durationSeconds: secs,
          timestampMillis: Date.now()
        },
        passed ? 45 : 20
      );
    }
  };

  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: 14 }}>
      <div className="tn-card">
        <h1 className="tn-display" style={{ margin: 0, fontSize: '1.3rem' }}>
          Learn Touch Typing
        </h1>
        <p style={{ margin: '4px 0 12px', fontSize: '0.84rem', color: 'var(--text-muted)' }}>
          Follow color-coded finger zones from Home Row anchors to high-cadence sprints.
        </p>

        <div className="tn-grid-2">
          {LEARN_LESSONS.map((lesson) => {
            const p = state.lessonProgress[lesson.id];
            const isSelected = lesson.id === activeLesson.id;
            return (
              <button
                key={lesson.id}
                type="button"
                className="tn-card tn-card-clickable"
                onClick={() => resetDrill(lesson.id)}
                style={{
                  textAlign: 'left',
                  color: 'inherit',
                  padding: 12,
                  borderColor: isSelected ? 'var(--neon-cyan)' : undefined
                }}
              >
                <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
                  <span style={{ fontSize: '0.74rem', color: 'var(--neon-cyan)', fontWeight: 700 }}>
                    {lesson.track}
                  </span>
                  {p?.completed && <CheckCircle2 size={16} color="var(--emerald)" />}
                </div>
                <div className="tn-display" style={{ fontWeight: 700, marginTop: 2 }}>
                  <GraduationCap size={15} style={{ verticalAlign: 'middle', marginRight: 6 }} />
                  {lesson.title}
                </div>
                <div style={{ fontSize: '0.76rem', color: 'var(--text-muted)', marginTop: 3 }}>
                  Target: {lesson.targetWpm} WPM • {lesson.targetAccuracy}% Acc
                  {p ? ` • Best: ${p.bestWpm} WPM` : ''}
                </div>
              </button>
            );
          })}
        </div>
      </div>

      <div className="tn-metrics-row">
        <MetricPill label="Net WPM" value={netWpm} accent="var(--neon-cyan)" />
        <MetricPill label="Accuracy" value={`${Math.round(accuracy)}%`} accent="var(--emerald)" />
        <MetricPill label="Goal WPM" value={activeLesson.targetWpm} accent="var(--amber)" />
      </div>

      <div className="tn-card">
        <div style={{ fontSize: '0.86rem', color: 'var(--text-muted)', marginBottom: 10 }}>
          {activeLesson.instructions}
        </div>
        <TypingArea
          targetText={activeLesson.drillText}
          typedText={typedText}
          fontSize={state.settings.typingFontSize}
          showVirtualKeyboard
          showFingerZones={state.settings.showFingerZones}
          disabled={finished}
          onTypeChar={handleChar}
          onBackspace={() => {
            if (!finished && typedText.length > 0) setTypedText((t) => t.slice(0, -1));
          }}
          onReset={() => resetDrill()}
        />
      </div>
    </div>
  );
};

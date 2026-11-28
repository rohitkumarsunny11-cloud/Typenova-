import React, { useMemo, useState } from 'react';
import {
  ArrowLeft,
  Award,
  BookOpen,
  CheckCircle2,
  Code2,
  FolderGit2,
  HelpCircle,
  Play,
  RotateCcw,
  Sparkles,
  Terminal
} from 'lucide-react';
import { MetricPill } from '../components/LogoAndCommon';
import { TypingArea } from '../components/TypingArea';
import {
  evaluatePythonChallenge,
  getWeakPythonLessons,
  PYTHON_LESSONS,
  PYTHON_PROJECTS,
  simulatePredefinedPython
} from '../data/pythonCurriculum';
import {
  PythonLesson,
  PythonProject,
  PythonTrackId,
  TypeNovaStorageState
} from '../types/typenova';
import {
  computeAccuracy,
  computeAchievements,
  computeNetWpm,
  isPythonLessonEligible,
  soundEngine
} from '../utils/typingMetrics';

interface PythonAcademyPageProps {
  state: TypeNovaStorageState;
  onSelectLesson: (lessonId: string) => void;
  onToggleHindi: (show: boolean) => void;
  onRecordTyping: (
    lessonId: string,
    title: string,
    wpm: number,
    accuracy: number,
    seconds: number
  ) => void;
  onRecordQuiz: (lessonId: string, score: number, passed: boolean) => void;
  onSolveChallenge: (lessonId: string, challengeId: string) => void;
  onCompleteProject: (
    projectId: string,
    title: string,
    wpm: number,
    accuracy: number,
    seconds: number
  ) => void;
}

type AcademySection = 'path' | 'lesson' | 'projects' | 'playground';
type LessonTab = 'learn' | 'type' | 'quiz' | 'challenge';

const TRACK_LABELS: Record<PythonTrackId | 'all', string> = {
  all: 'All (33)',
  beginner: 'Beginner (16)',
  intermediate: 'Intermediate (12)',
  data_science: 'Data Science (5)'
};

export const PythonAcademyPage: React.FC<PythonAcademyPageProps> = ({
  state,
  onSelectLesson,
  onToggleHindi,
  onRecordTyping,
  onRecordQuiz,
  onSolveChallenge,
  onCompleteProject
}) => {
  const [section, setSection] = useState<AcademySection>('path');
  const [trackFilter, setTrackFilter] = useState<PythonTrackId | 'all'>('all');
  const [lessonTab, setLessonTab] = useState<LessonTab>('learn');

  const activeLesson: PythonLesson = useMemo(
    () =>
      PYTHON_LESSONS.find((l) => l.id === state.pythonMeta.currentLessonId) ??
      PYTHON_LESSONS[0],
    [state.pythonMeta.currentLessonId]
  );

  // Typing drill state inside Lesson Studio
  const [exerciseIndex, setExerciseIndex] = useState(0);
  const [typedCode, setTypedCode] = useState('');
  const [startedAt, setStartedAt] = useState<number | null>(null);
  const [correctKeys, setCorrectKeys] = useState(0);
  const [totalKeys, setTotalKeys] = useState(0);
  const [drillDone, setDrillDone] = useState(false);

  // Quiz state
  const [quizAnswers, setQuizAnswers] = useState<Record<string, number>>({});
  const [quizSubmitted, setQuizSubmitted] = useState(false);

  // Challenge state
  const [challengeInputs, setChallengeInputs] = useState<Record<string, string>>({});
  const [challengeFeedback, setChallengeFeedback] = useState<
    Record<string, { passed: boolean; message: string }>
  >({});
  const [shownHints, setShownHints] = useState<Record<string, boolean>>({});

  // Guided Project state
  const [activeProject, setActiveProject] = useState<PythonProject | null>(null);
  const [projTyped, setProjTyped] = useState('');
  const [projStart, setProjStart] = useState<number | null>(null);
  const [projCorrect, setProjCorrect] = useState(0);
  const [projTotal, setProjTotal] = useState(0);
  const [projDone, setProjDone] = useState(false);

  // Safe Simulator state
  const [playgroundCode, setPlaygroundCode] = useState<string>(PYTHON_LESSONS[0].exampleCode);
  const [simResult, setSimResult] = useState(() =>
    simulatePredefinedPython(PYTHON_LESSONS[0].exampleCode)
  );

  const completedCount = useMemo(
    () => PYTHON_LESSONS.filter((l) => state.pythonProgress[l.id]?.completed).length,
    [state.pythonProgress]
  );
  const weakLessons = useMemo(
    () => getWeakPythonLessons(state.pythonProgress),
    [state.pythonProgress]
  );
  const pythonBadges = useMemo(
    () => computeAchievements(state, PYTHON_LESSONS).filter((a) => a.id.startsWith('py_')),
    [state]
  );
  const filteredLessons = useMemo(
    () =>
      trackFilter === 'all'
        ? PYTHON_LESSONS
        : PYTHON_LESSONS.filter((l) => l.track === trackFilter),
    [trackFilter]
  );

  const activeProgress = state.pythonProgress[activeLesson.id];
  const activeExercise = activeLesson.exercises[exerciseIndex] ?? activeLesson.exercises[0];

  const resetLessonTyping = (exIdx = exerciseIndex) => {
    setExerciseIndex(exIdx);
    setTypedCode('');
    setStartedAt(null);
    setCorrectKeys(0);
    setTotalKeys(0);
    setDrillDone(false);
  };

  const openLesson = (lessonId: string, initialTab: LessonTab = 'learn') => {
    onSelectLesson(lessonId);
    setSection('lesson');
    setLessonTab(initialTab);
    setExerciseIndex(0);
    setTypedCode('');
    setStartedAt(null);
    setCorrectKeys(0);
    setTotalKeys(0);
    setDrillDone(false);
    setQuizAnswers({});
    setQuizSubmitted(false);
    setChallengeFeedback({});
  };

  const openProject = (proj: PythonProject) => {
    setActiveProject(proj);
    setProjTyped('');
    setProjStart(null);
    setProjCorrect(0);
    setProjTotal(0);
    setProjDone(false);
  };

  // Typing logic for Lesson Studio
  const typingElapsedMs = startedAt ? Math.max(1000, Date.now() - startedAt) : 0;
  let cChars = 0;
  let cErrs = 0;
  for (let i = 0; i < typedCode.length && i < activeExercise.code.length; i++) {
    if (typedCode[i] === activeExercise.code[i]) cChars++;
    else cErrs++;
  }
  const typingWpm = computeNetWpm(cChars, cErrs, typingElapsedMs);
  const typingAcc = computeAccuracy(correctKeys, totalKeys);

  const handleLessonChar = (ch: string) => {
    if (drillDone) return;
    if (!startedAt) setStartedAt(Date.now());
    const idx = typedCode.length;
    if (idx >= activeExercise.code.length) return;
    const expected = activeExercise.code[idx];
    const nextTyped = typedCode + ch;
    const nextCorrect = correctKeys + (ch === expected ? 1 : 0);
    const nextTotal = totalKeys + 1;

    setTypedCode(nextTyped);
    setCorrectKeys(nextCorrect);
    setTotalKeys(nextTotal);
    if (ch === expected) soundEngine.playKey();
    else soundEngine.playError();

    if (nextTyped.length >= activeExercise.code.length) {
      setDrillDone(true);
      soundEngine.playSuccess();
      const secs = Math.max(1, Math.round((Date.now() - (startedAt ?? Date.now())) / 1000));
      let cc = 0;
      let ce = 0;
      for (let i = 0; i < nextTyped.length && i < activeExercise.code.length; i++) {
        if (nextTyped[i] === activeExercise.code[i]) cc++;
        else ce++;
      }
      const fWpm = computeNetWpm(cc, ce, secs * 1000);
      const fAcc = computeAccuracy(nextCorrect, nextTotal);
      onRecordTyping(activeLesson.id, activeLesson.title, fWpm, fAcc, secs);
    }
  };

  const handleLessonTabKey = () => {
    if (drillDone) return;
    if (!startedAt) setStartedAt(Date.now());
    let spaces = 0;
    while (
      typedCode.length + spaces < activeExercise.code.length &&
      activeExercise.code[typedCode.length + spaces] === ' ' &&
      spaces < 4
    ) {
      spaces++;
    }
    const insert = ' '.repeat(Math.max(1, spaces));
    let nextTyped = typedCode;
    let nextCorrect = correctKeys;
    let nextTotal = totalKeys;
    for (const ch of insert) {
      if (nextTyped.length >= activeExercise.code.length) break;
      const exp = activeExercise.code[nextTyped.length];
      nextTyped += ch;
      nextTotal += 1;
      if (ch === exp) nextCorrect += 1;
    }
    setTypedCode(nextTyped);
    setCorrectKeys(nextCorrect);
    setTotalKeys(nextTotal);
    soundEngine.playKey();
    if (nextTyped.length >= activeExercise.code.length) {
      setDrillDone(true);
      soundEngine.playSuccess();
      const secs = Math.max(1, Math.round((Date.now() - (startedAt ?? Date.now())) / 1000));
      onRecordTyping(
        activeLesson.id,
        activeLesson.title,
        computeNetWpm(nextTyped.length, 0, secs * 1000),
        computeAccuracy(nextCorrect, nextTotal),
        secs
      );
    }
  };

  // Typing logic for Guided Project
  const handleProjectChar = (ch: string) => {
    if (!activeProject || projDone) return;
    if (!projStart) setProjStart(Date.now());
    const idx = projTyped.length;
    if (idx >= activeProject.typingCode.length) return;
    const exp = activeProject.typingCode[idx];
    const nextTyped = projTyped + ch;
    const nextCorrect = projCorrect + (ch === exp ? 1 : 0);
    const nextTotal = projTotal + 1;
    setProjTyped(nextTyped);
    setProjCorrect(nextCorrect);
    setProjTotal(nextTotal);
    if (ch === exp) soundEngine.playKey();
    else soundEngine.playError();

    if (nextTyped.length >= activeProject.typingCode.length) {
      setProjDone(true);
      soundEngine.playSuccess();
      const secs = Math.max(1, Math.round((Date.now() - (projStart ?? Date.now())) / 1000));
      let cc = 0;
      let ce = 0;
      for (let i = 0; i < nextTyped.length && i < activeProject.typingCode.length; i++) {
        if (nextTyped[i] === activeProject.typingCode[i]) cc++;
        else ce++;
      }
      onCompleteProject(
        activeProject.id,
        activeProject.title,
        computeNetWpm(cc, ce, secs * 1000),
        computeAccuracy(nextCorrect, nextTotal),
        secs
      );
    }
  };

  const handleProjectTabKey = () => {
    if (!activeProject || projDone) return;
    if (!projStart) setProjStart(Date.now());
    let spaces = 0;
    while (
      projTyped.length + spaces < activeProject.typingCode.length &&
      activeProject.typingCode[projTyped.length + spaces] === ' ' &&
      spaces < 4
    ) {
      spaces++;
    }
    const insert = ' '.repeat(Math.max(1, spaces));
    let nextTyped = projTyped;
    let nextCorrect = projCorrect;
    let nextTotal = projTotal;
    for (const ch of insert) {
      if (nextTyped.length >= activeProject.typingCode.length) break;
      const exp = activeProject.typingCode[nextTyped.length];
      nextTyped += ch;
      nextTotal += 1;
      if (ch === exp) nextCorrect += 1;
    }
    setProjTyped(nextTyped);
    setProjCorrect(nextCorrect);
    setProjTotal(nextTotal);
    soundEngine.playKey();
    if (nextTyped.length >= activeProject.typingCode.length) {
      setProjDone(true);
      soundEngine.playSuccess();
      const secs = Math.max(1, Math.round((Date.now() - (projStart ?? Date.now())) / 1000));
      onCompleteProject(
        activeProject.id,
        activeProject.title,
        computeNetWpm(nextTyped.length, 0, secs * 1000),
        computeAccuracy(nextCorrect, nextTotal),
        secs
      );
    }
  };

  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: 14 }}>
      {/* Academy Header & Navigation Tabs */}
      <div className="tn-card">
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', flexWrap: 'wrap', gap: 10 }}>
          <div>
            <h1 className="tn-display" style={{ margin: 0, fontSize: '1.35rem' }}>
              <Terminal size={20} color="var(--neon-cyan)" style={{ verticalAlign: 'middle', marginRight: 8 }} />
              Python Coding Academy
            </h1>
            <div style={{ fontSize: '0.84rem', color: 'var(--text-muted)', marginTop: 2 }}>
              Learn Python syntax, type real programs, answer quizzes, and build 9 guided projects.
            </div>
          </div>
          <span className="tn-chip active">
            {completedCount}/{PYTHON_LESSONS.length} Modules Mastered
          </span>
        </div>

        <div style={{ display: 'flex', gap: 8, flexWrap: 'wrap', marginTop: 12 }}>
          <button
            type="button"
            className={`tn-chip ${section === 'path' ? 'active' : ''}`}
            onClick={() => setSection('path')}
          >
            <BookOpen size={14} /> Learning Path (33)
          </button>
          <button
            type="button"
            className={`tn-chip ${section === 'lesson' ? 'active' : ''}`}
            onClick={() => setSection('lesson')}
          >
            <Code2 size={14} /> Studio: #{activeLesson.order}
          </button>
          <button
            type="button"
            className={`tn-chip ${section === 'projects' ? 'active' : ''}`}
            onClick={() => setSection('projects')}
          >
            <FolderGit2 size={14} /> Guided Projects (9)
          </button>
          <button
            type="button"
            className={`tn-chip ${section === 'playground' ? 'active' : ''}`}
            onClick={() => setSection('playground')}
          >
            <Play size={14} /> Safe Output Simulator
          </button>
        </div>
      </div>

      {/* SECTION 1: LEARNING PATH */}
      {section === 'path' && (
        <>
          <div className="tn-metrics-row">
            <MetricPill label="Completed" value={`${completedCount}/33`} accent="var(--emerald)" />
            <MetricPill
              label="Challenges Solved"
              value={state.pythonMeta.solvedChallengeIds.length}
              accent="var(--neon-cyan)"
            />
            <MetricPill
              label="Projects Done"
              value={`${state.pythonMeta.completedProjectIds.length}/9`}
              accent="var(--electric-purple)"
            />
          </div>

          {/* Python Badges */}
          <div className="tn-card">
            <div style={{ display: 'flex', alignItems: 'center', gap: 8, marginBottom: 8 }}>
              <Award size={17} color="var(--amber)" />
              <span className="tn-display" style={{ fontWeight: 700 }}>Python Academy Badges</span>
            </div>
            <div style={{ display: 'flex', gap: 8, flexWrap: 'wrap' }}>
              {pythonBadges.map((b) => (
                <span
                  key={b.id}
                  className={`tn-chip ${b.unlocked ? 'active' : ''}`}
                  style={{ opacity: b.unlocked ? 1 : 0.6 }}
                  title={b.description}
                >
                  {b.unlocked ? '✓ ' : '🔒 '}
                  {b.title}
                </span>
              ))}
            </div>
          </div>

          {weakLessons.length > 0 && (
            <div className="tn-card" style={{ borderColor: 'var(--amber)' }}>
              <div style={{ fontWeight: 700, color: 'var(--amber)', marginBottom: 6 }}>
                Recommended Review (Weak Topics)
              </div>
              <div style={{ display: 'flex', gap: 8, flexWrap: 'wrap' }}>
                {weakLessons.map((wl) => (
                  <button
                    key={wl.id}
                    type="button"
                    className="tn-chip"
                    onClick={() => openLesson(wl.id, 'type')}
                  >
                    #{wl.order} {wl.title}
                  </button>
                ))}
              </div>
            </div>
          )}

          {/* Track Filter */}
          <div style={{ display: 'flex', gap: 8, flexWrap: 'wrap' }}>
            {(['all', 'beginner', 'intermediate', 'data_science'] as const).map((tr) => (
              <button
                key={tr}
                type="button"
                className={`tn-chip ${trackFilter === tr ? 'active' : ''}`}
                onClick={() => setTrackFilter(tr)}
              >
                {TRACK_LABELS[tr]}
              </button>
            ))}
          </div>

          <div className="tn-grid-2">
            {filteredLessons.map((lesson) => {
              const p = state.pythonProgress[lesson.id];
              const isCurrent = lesson.id === activeLesson.id;
              return (
                <button
                  key={lesson.id}
                  type="button"
                  className="tn-card tn-card-clickable"
                  onClick={() => openLesson(lesson.id, 'learn')}
                  style={{
                    textAlign: 'left',
                    color: 'inherit',
                    borderColor: p?.completed
                      ? 'var(--emerald)'
                      : isCurrent
                        ? 'var(--neon-cyan)'
                        : undefined
                  }}
                >
                  <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
                    <span style={{ fontSize: '0.74rem', fontWeight: 700, color: 'var(--neon-cyan)' }}>
                      MODULE {lesson.order} • {lesson.difficulty.toUpperCase()}
                    </span>
                    {p?.completed && <CheckCircle2 size={16} color="var(--emerald)" />}
                  </div>
                  <div className="tn-display" style={{ fontWeight: 700, fontSize: '1rem', marginTop: 4 }}>
                    {lesson.title}
                  </div>
                  <div style={{ fontSize: '0.8rem', color: 'var(--text-muted)', marginTop: 3 }}>
                    {lesson.whatItMeans}
                  </div>
                  {p && (
                    <div style={{ fontSize: '0.74rem', color: 'var(--emerald)', marginTop: 6 }}>
                      Best: {p.bestWpm} WPM • {Math.round(p.bestAccuracy)}% Acc • Quiz {p.bestQuizScore}/3
                    </div>
                  )}
                </button>
              );
            })}
          </div>
        </>
      )}

      {/* SECTION 2: LESSON STUDIO */}
      {section === 'lesson' && (
        <>
          <div className="tn-card">
            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', flexWrap: 'wrap', gap: 10 }}>
              <button
                type="button"
                className="tn-chip"
                onClick={() => setSection('path')}
              >
                <ArrowLeft size={14} /> All 33 Modules
              </button>

              <div style={{ display: 'flex', gap: 8, flexWrap: 'wrap', alignItems: 'center' }}>
                <button
                  type="button"
                  className={`tn-chip ${state.pythonMeta.showHindiExplanation ? 'active' : ''}`}
                  onClick={() => onToggleHindi(!state.pythonMeta.showHindiExplanation)}
                >
                  Hindi Mode: {state.pythonMeta.showHindiExplanation ? 'ON' : 'OFF'}
                </button>
                <span className="tn-chip">
                  {activeProgress?.completed
                    ? '✓ Module Mastered'
                    : isPythonLessonEligible(activeProgress)
                      ? 'Ready'
                      : 'Req: Drill >=85% + Quiz/Challenge'}
                </span>
              </div>
            </div>

            <h2 className="tn-display" style={{ margin: '10px 0 4px', fontSize: '1.25rem' }}>
              #{activeLesson.order} — {activeLesson.title}
            </h2>
            <div style={{ fontSize: '0.84rem', color: 'var(--text-muted)' }}>
              {activeLesson.difficulty} • {activeLesson.objectives.join(' • ')}
            </div>

            <div style={{ display: 'flex', gap: 8, flexWrap: 'wrap', marginTop: 12 }}>
              <button
                type="button"
                className={`tn-chip ${lessonTab === 'learn' ? 'active' : ''}`}
                onClick={() => setLessonTab('learn')}
              >
                <BookOpen size={14} /> 1. Learn Concept
              </button>
              <button
                type="button"
                className={`tn-chip ${lessonTab === 'type' ? 'active' : ''}`}
                onClick={() => setLessonTab('type')}
              >
                <Code2 size={14} /> 2. Type Code
              </button>
              <button
                type="button"
                className={`tn-chip ${lessonTab === 'quiz' ? 'active' : ''}`}
                onClick={() => setLessonTab('quiz')}
              >
                <HelpCircle size={14} /> 3. Quiz (3)
              </button>
              <button
                type="button"
                className={`tn-chip ${lessonTab === 'challenge' ? 'active' : ''}`}
                onClick={() => setLessonTab('challenge')}
              >
                <Sparkles size={14} /> 4. Challenges (2)
              </button>
            </div>
          </div>

          {lessonTab === 'learn' && (
            <div className="tn-card" style={{ display: 'flex', flexDirection: 'column', gap: 12 }}>
              <div>
                <div style={{ fontWeight: 700, color: 'var(--neon-cyan)' }}>Concept Overview</div>
                <p style={{ margin: '4px 0' }}>{activeLesson.explanationEn}</p>
                <div style={{ fontSize: '0.84rem', color: 'var(--text-muted)' }}>
                  Why used: {activeLesson.whyUsed}
                </div>
              </div>

              {state.pythonMeta.showHindiExplanation && (
                <div
                  style={{
                    padding: 12,
                    borderRadius: 12,
                    background: 'var(--bg-elevated)',
                    border: '1px solid var(--electric-purple)'
                  }}
                >
                  <div style={{ fontWeight: 700, color: 'var(--electric-purple)' }}>
                    Hindi Explanation
                  </div>
                  <div style={{ marginTop: 4 }}>{activeLesson.explanationHi}</div>
                </div>
              )}

              <div className="tn-grid-2">
                <div style={{ padding: 12, borderRadius: 12, background: 'var(--bg-void)', border: '1px solid var(--border-card)' }}>
                  <div style={{ fontWeight: 700, marginBottom: 6 }}>Python Example</div>
                  <pre className="tn-mono" style={{ margin: 0, whiteSpace: 'pre-wrap', fontSize: '0.88rem', color: 'var(--neon-cyan)' }}>
                    {activeLesson.exampleCode}
                  </pre>
                </div>
                <div style={{ padding: 12, borderRadius: 12, background: 'var(--bg-void)', border: '1px solid var(--border-card)' }}>
                  <div style={{ fontWeight: 700, marginBottom: 6 }}>Expected Output</div>
                  <pre className="tn-mono" style={{ margin: 0, whiteSpace: 'pre-wrap', fontSize: '0.88rem', color: 'var(--emerald)' }}>
                    {activeLesson.expectedOutput}
                  </pre>
                </div>
              </div>

              <div className="tn-grid-2">
                <div>
                  <div style={{ fontWeight: 700, marginBottom: 4 }}>Syntax & Rules</div>
                  <ul style={{ margin: 0, paddingLeft: 18, color: 'var(--text-muted)', fontSize: '0.88rem' }}>
                    {activeLesson.syntaxRules.map((r) => (
                      <li key={r}>{r}</li>
                    ))}
                  </ul>
                </div>
                <div>
                  <div style={{ fontWeight: 700, marginBottom: 4 }}>Common Mistakes</div>
                  <ul style={{ margin: 0, paddingLeft: 18, color: 'var(--crimson)', fontSize: '0.88rem' }}>
                    {activeLesson.commonMistakes.map((m) => (
                      <li key={m}>{m}</li>
                    ))}
                  </ul>
                </div>
              </div>

              <div>
                <div style={{ fontWeight: 700, marginBottom: 4 }}>Line-by-Line Walkthrough</div>
                <ul style={{ margin: 0, paddingLeft: 18, color: 'var(--text-muted)', fontSize: '0.88rem' }}>
                  {activeLesson.lineByLine.map((line) => (
                    <li key={line}>{line}</li>
                  ))}
                </ul>
              </div>

              <div style={{ display: 'flex', gap: 10, flexWrap: 'wrap' }}>
                <button
                  type="button"
                  className="tn-btn tn-btn-primary"
                  onClick={() => setLessonTab('type')}
                >
                  Practice Typing This Code →
                </button>
                <button
                  type="button"
                  className="tn-btn tn-btn-outline"
                  onClick={() => {
                    setPlaygroundCode(activeLesson.exampleCode);
                    setSimResult(simulatePredefinedPython(activeLesson.exampleCode));
                    setSection('playground');
                  }}
                >
                  Open in Simulator
                </button>
              </div>
            </div>
          )}

          {lessonTab === 'type' && (
            <>
              <div className="tn-card">
                <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', flexWrap: 'wrap', gap: 8 }}>
                  <div style={{ display: 'flex', gap: 8, flexWrap: 'wrap' }}>
                    {activeLesson.exercises.map((ex, i) => (
                      <button
                        key={ex.title}
                        type="button"
                        className={`tn-chip ${exerciseIndex === i ? 'active' : ''}`}
                        onClick={() => resetLessonTyping(i)}
                      >
                        {ex.level}: {ex.title}
                      </button>
                    ))}
                  </div>
                  <button
                    type="button"
                    className="tn-chip"
                    onClick={() => resetLessonTyping(exerciseIndex)}
                  >
                    <RotateCcw size={14} /> Reset
                  </button>
                </div>
                <div style={{ marginTop: 8, fontSize: '0.86rem', color: 'var(--text-muted)' }}>
                  {activeExercise.prompt}
                </div>
              </div>

              <div className="tn-metrics-row">
                <MetricPill label="Net WPM" value={typingWpm} accent="var(--neon-cyan)" />
                <MetricPill label="Accuracy" value={`${Math.round(typingAcc)}%`} accent="var(--emerald)" />
                <MetricPill
                  label="Progress"
                  value={`${Math.round((typedCode.length / activeExercise.code.length) * 100)}%`}
                  accent="var(--electric-purple)"
                />
              </div>

              <div className="tn-card">
                <TypingArea
                  targetText={activeExercise.code}
                  typedText={typedCode}
                  isCodeMode
                  fontSize={state.settings.typingFontSize}
                  showVirtualKeyboard={state.settings.showVirtualKeyboard}
                  showFingerZones={state.settings.showFingerZones}
                  disabled={drillDone}
                  onTypeChar={handleLessonChar}
                  onBackspace={() => {
                    if (!drillDone && typedCode.length > 0) setTypedCode((t) => t.slice(0, -1));
                  }}
                  onSmartTab={handleLessonTabKey}
                  onReset={() => resetLessonTyping(exerciseIndex)}
                />

                {drillDone && (
                  <div
                    style={{
                      marginTop: 12,
                      padding: 12,
                      borderRadius: 12,
                      background: 'color-mix(in srgb, var(--emerald) 12%, var(--bg-void))',
                      border: '1px solid var(--emerald)'
                    }}
                  >
                    <div style={{ fontWeight: 700, color: 'var(--emerald)' }}>
                      ✓ Drill Complete! Expected Output:
                    </div>
                    <pre className="tn-mono" style={{ margin: '6px 0 0', whiteSpace: 'pre-wrap' }}>
                      {activeExercise.expectedOutput}
                    </pre>
                  </div>
                )}
              </div>
            </>
          )}

          {lessonTab === 'quiz' && (
            <div className="tn-card" style={{ display: 'flex', flexDirection: 'column', gap: 14 }}>
              {activeLesson.quizQuestions.map((q, qIdx) => {
                const chosen = quizAnswers[q.id];
                return (
                  <div
                    key={q.id}
                    style={{
                      padding: 12,
                      borderRadius: 12,
                      background: 'var(--bg-elevated)',
                      border: '1px solid var(--border-card)'
                    }}
                  >
                    <div style={{ fontWeight: 700 }}>
                      Q{qIdx + 1}. {q.question}
                    </div>
                    {q.codeSnippet && (
                      <pre className="tn-mono" style={{ margin: '8px 0', padding: 10, borderRadius: 8, background: 'var(--bg-void)', fontSize: '0.84rem' }}>
                        {q.codeSnippet}
                      </pre>
                    )}
                    <div style={{ display: 'flex', flexDirection: 'column', gap: 6, marginTop: 8 }}>
                      {q.options.map((opt, optIdx) => {
                        const isPicked = chosen === optIdx;
                        const isCorrect = q.correctIndex === optIdx;
                        let borderColor = isPicked ? 'var(--neon-cyan)' : 'var(--border-card)';
                        if (quizSubmitted) {
                          if (isCorrect) borderColor = 'var(--emerald)';
                          else if (isPicked) borderColor = 'var(--crimson)';
                        }
                        return (
                          <button
                            key={opt}
                            type="button"
                            className="tn-nav-item"
                            style={{
                              borderColor,
                              background: isPicked ? 'var(--cursor-bg)' : 'var(--bg-surface)',
                              color: 'var(--text-primary)'
                            }}
                            onClick={() => {
                              if (!quizSubmitted) {
                                setQuizAnswers((prev) => ({ ...prev, [q.id]: optIdx }));
                              }
                            }}
                          >
                            {opt}
                          </button>
                        );
                      })}
                    </div>
                    {quizSubmitted && (
                      <div style={{ marginTop: 8, fontSize: '0.82rem', color: 'var(--text-muted)' }}>
                        {q.explanation}
                      </div>
                    )}
                  </div>
                );
              })}

              <div style={{ display: 'flex', gap: 10, alignItems: 'center', flexWrap: 'wrap' }}>
                {!quizSubmitted ? (
                  <button
                    type="button"
                    className="tn-btn tn-btn-primary"
                    disabled={Object.keys(quizAnswers).length < activeLesson.quizQuestions.length}
                    onClick={() => {
                      const score = activeLesson.quizQuestions.reduce(
                        (acc, q) => acc + (quizAnswers[q.id] === q.correctIndex ? 1 : 0),
                        0
                      );
                      setQuizSubmitted(true);
                      if (score >= 2) soundEngine.playSuccess();
                      onRecordQuiz(activeLesson.id, score, score >= 2);
                    }}
                  >
                    Submit Quiz
                  </button>
                ) : (
                  <button
                    type="button"
                    className="tn-btn tn-btn-outline"
                    onClick={() => {
                      setQuizAnswers({});
                      setQuizSubmitted(false);
                    }}
                  >
                    Retake Quiz
                  </button>
                )}
              </div>
            </div>
          )}

          {lessonTab === 'challenge' && (
            <div style={{ display: 'flex', flexDirection: 'column', gap: 12 }}>
              {activeLesson.codingChallenges.map((ch) => {
                const currentVal = challengeInputs[ch.id] ?? ch.starterCode;
                const fb = challengeFeedback[ch.id];
                const solved = state.pythonMeta.solvedChallengeIds.includes(ch.id);
                return (
                  <div key={ch.id} className="tn-card">
                    <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
                      <div className="tn-display" style={{ fontWeight: 700 }}>{ch.title}</div>
                      {solved && <span style={{ color: 'var(--emerald)', fontWeight: 700 }}>✓ Solved</span>}
                    </div>
                    <div style={{ fontSize: '0.86rem', color: 'var(--text-muted)', margin: '4px 0 10px' }}>
                      {ch.prompt}
                    </div>
                    <textarea
                      className="tn-textarea tn-mono"
                      rows={4}
                      value={currentVal}
                      onChange={(e) =>
                        setChallengeInputs((prev) => ({ ...prev, [ch.id]: e.target.value }))
                      }
                    />
                    <div style={{ display: 'flex', gap: 8, marginTop: 10, flexWrap: 'wrap' }}>
                      <button
                        type="button"
                        className="tn-btn tn-btn-primary"
                        onClick={() => {
                          const res = evaluatePythonChallenge(ch, currentVal);
                          setChallengeFeedback((prev) => ({
                            ...prev,
                            [ch.id]: { passed: res.passed, message: res.feedback }
                          }));
                          if (res.passed) {
                            soundEngine.playSuccess();
                            onSolveChallenge(activeLesson.id, ch.id);
                          } else {
                            soundEngine.playError();
                          }
                        }}
                      >
                        Check Solution
                      </button>
                      <button
                        type="button"
                        className="tn-btn tn-btn-outline"
                        onClick={() =>
                          setShownHints((prev) => ({ ...prev, [ch.id]: !prev[ch.id] }))
                        }
                      >
                        {shownHints[ch.id] ? 'Hide Hint' : 'Show Hint'}
                      </button>
                    </div>
                    {shownHints[ch.id] && (
                      <div style={{ marginTop: 8, fontSize: '0.82rem', color: 'var(--amber)' }}>
                        Hint: {ch.hint}
                      </div>
                    )}
                    {fb && (
                      <div
                        style={{
                          marginTop: 8,
                          fontSize: '0.85rem',
                          color: fb.passed ? 'var(--emerald)' : 'var(--crimson)',
                          fontWeight: 600
                        }}
                      >
                        {fb.message}
                      </div>
                    )}
                  </div>
                );
              })}
            </div>
          )}
        </>
      )}

      {/* SECTION 3: GUIDED PROJECTS */}
      {section === 'projects' && (
        <>
          {!activeProject ? (
            <div className="tn-grid-2">
              {PYTHON_PROJECTS.map((proj) => {
                const done = state.pythonMeta.completedProjectIds.includes(proj.id);
                return (
                  <button
                    key={proj.id}
                    type="button"
                    className="tn-card tn-card-clickable"
                    onClick={() => openProject(proj)}
                    style={{
                      textAlign: 'left',
                      color: 'inherit',
                      borderColor: done ? 'var(--emerald)' : undefined
                    }}
                  >
                    <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
                      <span style={{ fontSize: '0.75rem', fontWeight: 700, color: 'var(--electric-purple)' }}>
                        PROJECT {proj.order} • {proj.difficulty.toUpperCase()}
                      </span>
                      {done && <CheckCircle2 size={16} color="var(--emerald)" />}
                    </div>
                    <div className="tn-display" style={{ fontWeight: 700, fontSize: '1.02rem', marginTop: 4 }}>
                      {proj.title}
                    </div>
                    <div style={{ fontSize: '0.82rem', color: 'var(--text-muted)', marginTop: 4 }}>
                      {proj.summary}
                    </div>
                  </button>
                );
              })}
            </div>
          ) : (
            <div className="tn-card" style={{ display: 'flex', flexDirection: 'column', gap: 12 }}>
              <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', flexWrap: 'wrap', gap: 8 }}>
                <button
                  type="button"
                  className="tn-chip"
                  onClick={() => setActiveProject(null)}
                >
                  <ArrowLeft size={14} /> All Projects
                </button>
                <span className="tn-chip active">{activeProject.difficulty}</span>
              </div>

              <h2 className="tn-display" style={{ margin: 0 }}>
                Project {activeProject.order}: {activeProject.title}
              </h2>
              <div style={{ fontSize: '0.86rem', color: 'var(--text-muted)' }}>
                {activeProject.summary}
              </div>

              <TypingArea
                targetText={activeProject.typingCode}
                typedText={projTyped}
                isCodeMode
                fontSize={state.settings.typingFontSize}
                showVirtualKeyboard={state.settings.showVirtualKeyboard}
                showFingerZones={state.settings.showFingerZones}
                disabled={projDone}
                onTypeChar={handleProjectChar}
                onBackspace={() => {
                  if (!projDone && projTyped.length > 0) setProjTyped((t) => t.slice(0, -1));
                }}
                onSmartTab={handleProjectTabKey}
                onReset={() => openProject(activeProject)}
              />

              {projDone && (
                <div
                  style={{
                    padding: 12,
                    borderRadius: 12,
                    background: 'color-mix(in srgb, var(--emerald) 12%, var(--bg-void))',
                    border: '1px solid var(--emerald)'
                  }}
                >
                  <div style={{ fontWeight: 700, color: 'var(--emerald)' }}>
                    ✓ Project Built & Verified! Expected Output:
                  </div>
                  <pre className="tn-mono" style={{ margin: '6px 0 0', whiteSpace: 'pre-wrap' }}>
                    {activeProject.expectedOutput}
                  </pre>
                </div>
              )}
            </div>
          )}
        </>
      )}

      {/* SECTION 4: SAFE OUTPUT SIMULATOR */}
      {section === 'playground' && (
        <div className="tn-card" style={{ display: 'flex', flexDirection: 'column', gap: 12 }}>
          <div>
            <h2 className="tn-display" style={{ margin: 0, fontSize: '1.15rem' }}>
              Safe Python Output Simulator
            </h2>
            <div style={{ fontSize: '0.84rem', color: 'var(--text-muted)', marginTop: 2 }}>
              Verifies and displays reference outputs for all 33 lesson snippets, exercises, and 9 guided projects offline. Arbitrary custom execution is safely disabled in browser mode.
            </div>
          </div>

          <div style={{ display: 'flex', gap: 8, flexWrap: 'wrap' }}>
            {PYTHON_LESSONS.slice(0, 6).map((l) => (
              <button
                key={l.id}
                type="button"
                className="tn-chip"
                onClick={() => {
                  setPlaygroundCode(l.exampleCode);
                  setSimResult(simulatePredefinedPython(l.exampleCode));
                }}
              >
                Load #{l.order}: {l.title}
              </button>
            ))}
          </div>

          <textarea
            className="tn-textarea tn-mono"
            rows={7}
            value={playgroundCode}
            onChange={(e) => setPlaygroundCode(e.target.value)}
            aria-label="Python simulator editor"
          />

          <div style={{ display: 'flex', gap: 10 }}>
            <button
              type="button"
              className="tn-btn tn-btn-primary"
              onClick={() => setSimResult(simulatePredefinedPython(playgroundCode))}
            >
              <Play size={16} /> Simulate Verified Output
            </button>
          </div>

          <div
            style={{
              padding: 12,
              borderRadius: 12,
              background: 'var(--bg-void)',
              border: `1px solid ${simResult.executed ? 'var(--emerald)' : 'var(--amber)'}`
            }}
          >
            <div
              style={{
                fontWeight: 700,
                color: simResult.executed ? 'var(--emerald)' : 'var(--amber)',
                fontSize: '0.86rem'
              }}
            >
              {simResult.matchedLabel ?? simResult.message}
            </div>
            {simResult.output ? (
              <pre className="tn-mono" style={{ margin: '8px 0 0', whiteSpace: 'pre-wrap' }}>
                {simResult.output}
              </pre>
            ) : simResult.matchedLabel ? (
              <div style={{ fontSize: '0.84rem', color: 'var(--text-muted)', marginTop: 4 }}>
                {simResult.message}
              </div>
            ) : null}
          </div>
        </div>
      )}
    </div>
  );
};

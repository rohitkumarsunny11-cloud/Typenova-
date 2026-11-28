export type NavRouteId =
  | 'dashboard'
  | 'speed-test'
  | 'word-test'
  | 'arcade'
  | 'python-academy'
  | 'code-typing'
  | 'learn'
  | 'leaderboard'
  | 'settings';

export type ThemeMode = 'dark' | 'light' | 'system';
export type Difficulty = 'Easy' | 'Medium' | 'Hard';
export type TestDuration = 15 | 30 | 60 | 120;
export type TypingFontSize = 'small' | 'medium' | 'large';
export type WordCategory = 'Easy Common' | 'Medium Everyday' | 'Advanced' | 'Academic';
export type CodeLanguage = 'Python' | 'JavaScript' | 'HTML' | 'CSS' | 'Java';
export type ArcadeGameId =
  | 'type_attack'
  | 'word_defender'
  | 'meteor_typing'
  | 'speed_challenge'
  | 'survival';

export interface AppSettings {
  themeMode: ThemeMode;
  soundEnabled: boolean;
  showVirtualKeyboard: boolean;
  showFingerZones: boolean;
  typingFontSize: TypingFontSize;
  defaultDuration: TestDuration;
  reducedMotion: boolean;
}

export interface UserProfile {
  username: string;
  avatarIndex: number;
  xp: number;
  dailyStreak: number;
  lastPracticeEpochDay: number;
  dailyChallengeCompletedDay: number;
}

export interface TestRecord {
  id: string;
  mode: string;
  subMode: string;
  grossWpm: number;
  netWpm: number;
  accuracy: number;
  errors: number;
  wordsTyped: number;
  durationSeconds: number;
  timestampMillis: number;
}

export interface LessonProgress {
  lessonId: string;
  completed: boolean;
  bestWpm: number;
  bestAccuracy: number;
  attempts: number;
}

export interface ArcadeHighScore {
  gameId: ArcadeGameId;
  highScore: number;
  bestWave: number;
  bestWpm: number;
  gamesPlayed: number;
}

export type PythonTrackId = 'beginner' | 'intermediate' | 'data_science';

export interface PythonExercise {
  level: 'Beginner' | 'Intermediate' | 'Advanced';
  title: string;
  prompt: string;
  code: string;
  expectedOutput: string;
}

export interface PythonQuizQuestion {
  id: string;
  type: 'output' | 'find_error' | 'concept';
  question: string;
  codeSnippet?: string;
  options: string[];
  correctIndex: number;
  explanation: string;
}

export interface PythonCodingChallenge {
  id: string;
  type: 'fill_blank' | 'logic';
  title: string;
  prompt: string;
  starterCode: string;
  solutionCode: string;
  acceptedPatterns: string[];
  hint: string;
  expectedOutput: string;
}

export interface PythonLesson {
  id: string;
  order: number;
  title: string;
  track: PythonTrackId;
  difficulty: string;
  objectives: string[];
  whatItMeans: string;
  whyUsed: string;
  explanationEn: string;
  explanationHi: string;
  syntaxRules: string[];
  exampleCode: string;
  expectedOutput: string;
  lineByLine: string[];
  commonMistakes: string[];
  exercises: PythonExercise[];
  quizQuestions: PythonQuizQuestion[];
  codingChallenges: PythonCodingChallenge[];
}

export interface PythonProject {
  id: string;
  order: number;
  title: string;
  difficulty: string;
  summary: string;
  requirements: string[];
  hints: string[];
  starterCode: string;
  typingCode: string;
  expectedOutput: string;
  explanation: string;
}

export interface PythonLessonProgress {
  lessonId: string;
  completed: boolean;
  typingCompleted: boolean;
  bestWpm: number;
  bestAccuracy: number;
  bestQuizScore: number;
  quizPassed: boolean;
  challengesSolved: number;
  practiceSeconds: number;
  attempts: number;
  lastUpdatedMillis: number;
}

export interface PythonUserMeta {
  currentLessonId: string;
  solvedChallengeIds: string[];
  completedProjectIds: string[];
  showHindiExplanation: boolean;
}

export interface TypeNovaStorageState {
  schemaVersion: number;
  settings: AppSettings;
  profile: UserProfile;
  records: TestRecord[];
  lessonProgress: Record<string, LessonProgress>;
  arcadeScores: Record<string, ArcadeHighScore>;
  pythonProgress: Record<string, PythonLessonProgress>;
  pythonMeta: PythonUserMeta;
}

export interface Achievement {
  id: string;
  title: string;
  description: string;
  xpReward: number;
  unlocked: boolean;
}

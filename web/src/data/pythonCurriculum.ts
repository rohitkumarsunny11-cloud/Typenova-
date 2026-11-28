import { PythonCodingChallenge, PythonLesson, PythonLessonProgress, PythonProject } from '../types/typenova';
import { PYTHON_BEGINNER_LESSONS } from './pythonBeginnerLessons';
import { PYTHON_INTERMEDIATE_AND_DS_LESSONS } from './pythonIntermediateAndDs';

export const PYTHON_LESSONS: PythonLesson[] = [
  ...PYTHON_BEGINNER_LESSONS,
  ...PYTHON_INTERMEDIATE_AND_DS_LESSONS
].sort((a, b) => a.order - b.order);

export const PYTHON_PROJECTS: PythonProject[] = [
  {
    id: 'proj_01_calculator',
    order: 1,
    title: 'CLI Calculator',
    difficulty: 'Beginner',
    summary: 'Build a clean four-operation calculator function with zero-division protection.',
    requirements: ['Support +, -, *, / in calculate(a, b, op)', 'Return safe message on zero division', 'Print formatted results'],
    hints: ['Branch with if/elif/else on op', 'Guard b == 0 before a / b'],
    starterCode: 'def calculate(a, b, op):\n    pass\nprint(calculate(12, 4, "/"))',
    typingCode: 'def calculate(a, b, op):\n    if op == "+":\n        return a + b\n    elif op == "-":\n        return a - b\n    elif op == "*":\n        return a * b\n    elif op == "/":\n        return "Zero error" if b == 0 else a / b\n    return "Unknown op"\n\nprint(calculate(12, 4, "/"))\nprint(calculate(10, 0, "/"))',
    expectedOutput: '3.0\nZero error',
    explanation: 'Multi-branch dispatcher function with explicit zero-division protection.'
  },
  {
    id: 'proj_02_guessing_game',
    order: 2,
    title: 'Number Guessing Game',
    difficulty: 'Beginner',
    summary: 'Check player guesses against a secret number inside a loop.',
    requirements: ['Track attempt count', 'Print Too low, Too high, or Correct!', 'Stop with break on match'],
    hints: ['Use enumerate(guesses, 1)', 'break when g == secret'],
    starterCode: 'secret = 7\nguesses = [4, 9, 7]\n',
    typingCode: 'secret = 7\nguesses = [4, 9, 7]\nfor attempt, g in enumerate(guesses, 1):\n    if g < secret:\n        print(f"#{attempt}: Too low")\n    elif g > secret:\n        print(f"#{attempt}: Too high")\n    else:\n        print(f"#{attempt}: Correct!")\n        break',
    expectedOutput: '#1: Too low\n#2: Too high\n#3: Correct!',
    explanation: 'Uses enumerate(..., 1) for attempts and if/elif/else + break to stop on win.'
  },
  {
    id: 'proj_03_student_marks',
    order: 3,
    title: 'Student Marks Manager',
    difficulty: 'Beginner',
    summary: 'Store marks in a dict and compute class average, topper, and pass count.',
    requirements: ['Store student marks in dictionary', 'Compute average and top scorer', 'Count passes >= 50'],
    hints: ['max(marks, key=marks.get)', 'sum(1 for m in marks.values() if m >= 50)'],
    starterCode: 'marks = {"Asha": 88, "Dev": 42, "Riya": 95}\n',
    typingCode: 'marks = {"Asha": 88, "Dev": 42, "Riya": 95}\navg = sum(marks.values()) / len(marks)\ntopper = max(marks, key=marks.get)\npassed = sum(1 for m in marks.values() if m >= 50)\nprint(f"Avg: {avg:.1f}, Top: {topper}, Passed: {passed}")',
    expectedOutput: 'Avg: 75.0, Top: Riya, Passed: 2',
    explanation: 'Combines dicts, generator counts, and max(key=...) for clean gradebook stats.'
  },
  {
    id: 'proj_04_todo_list',
    order: 4,
    title: 'To-do List Manager',
    difficulty: 'Beginner',
    summary: 'Manage tasks with add_task(), mark_done(), and formatted checklist display.',
    requirements: ['Store task dicts with title & done flag', 'Guard index bounds in mark_done', 'Render [x]/[ ] rows'],
    hints: ['Use list of dicts', 'Check 0 <= index < len(tasks)'],
    starterCode: 'tasks = []\ndef add_task(title):\n    pass\n',
    typingCode: 'tasks = []\ndef add_task(title):\n    tasks.append({"title": title, "done": False})\n\ndef mark_done(index):\n    if 0 <= index < len(tasks):\n        tasks[index]["done"] = True\n\nadd_task("Practice Python")\nadd_task("Solve 2 Quizzes")\nmark_done(0)\nfor t in tasks:\n    box = "x" if t["done"] else " "\n    print(f"[{box}] {t[\'title\']}")',
    expectedOutput: '[x] Practice Python\n[ ] Solve 2 Quizzes',
    explanation: 'Structured task dictionaries with safe index bounds checking.'
  },
  {
    id: 'proj_05_expense_tracker',
    order: 5,
    title: 'Expense Tracker',
    difficulty: 'Intermediate',
    summary: 'Group expenses by category and compute grand total.',
    requirements: ['Read (category, amount) tuples', 'Aggregate with dict.get(cat, 0)', 'Print category & total'],
    hints: ['Unpack for cat, amt in expenses:', 'sum(totals.values())'],
    starterCode: 'expenses = [("Food", 120), ("Books", 300), ("Food", 80)]\n',
    typingCode: 'expenses = [("Food", 120), ("Books", 300), ("Food", 80)]\ntotals = {}\nfor cat, amt in expenses:\n    totals[cat] = totals.get(cat, 0) + amt\n\nprint("By category:", totals)\nprint("Grand total:", sum(totals.values()))',
    expectedOutput: "By category: {'Food': 200, 'Books': 300}\nGrand total: 500",
    explanation: 'Tuple unpacking with dict.get() safely aggregates spend per category.'
  },
  {
    id: 'proj_06_contact_book',
    order: 6,
    title: 'Contact Book',
    difficulty: 'Intermediate',
    summary: 'Build a case-insensitive searchable phonebook.',
    requirements: ['Strip whitespace on save', 'Case-insensitive substring search', 'Return matching dict'],
    hints: ['Compare q in k.lower()', 'Use dict comprehension'],
    starterCode: 'contacts = {}\ndef add_contact(name, phone):\n    pass\n',
    typingCode: 'contacts = {}\ndef add_contact(name, phone):\n    contacts[name.strip()] = phone\n\ndef find_contact(query):\n    q = query.lower()\n    return {k: v for k, v in contacts.items() if q in k.lower()}\n\nadd_contact("Ananya", "98100-1122")\nadd_contact("Arjun", "98220-4455")\nprint(find_contact("an"))',
    expectedOutput: "{'Ananya': '98100-1122'}",
    explanation: 'Uses string normalization and dict comprehension filtering.'
  },
  {
    id: 'proj_07_quiz_app',
    order: 7,
    title: 'Quiz Application',
    difficulty: 'Intermediate',
    summary: 'Grade user answers against a question bank using zip().',
    requirements: ['Pair questions and user responses', 'Normalize whitespace/casing', 'Print score & percentage'],
    hints: ['zip(bank, answers)', 'user_ans.strip().lower()'],
    starterCode: 'bank = [("Keyword for function?", "def"), ("2 ** 3?", "8")]\n',
    typingCode: 'bank = [("Keyword for function?", "def"), ("2 ** 3?", "8")]\nanswers = ["def", "8"]\nscore = 0\nfor (q, ans), user_ans in zip(bank, answers):\n    if user_ans.strip().lower() == ans:\n        score += 1\npct = int((score / len(bank)) * 100)\nprint(f"Score: {score}/{len(bank)} ({pct}%)")',
    expectedOutput: 'Score: 2/2 (100%)',
    explanation: 'Zips question pairs with answers and calculates normalized accuracy.'
  },
  {
    id: 'proj_08_file_notes',
    order: 8,
    title: 'File-based Notes Manager',
    difficulty: 'Intermediate',
    summary: 'Append notes to disk and read them safely with FileNotFoundError handling.',
    requirements: ['Append lines via with open(..., "a")', 'Read lines stripping newlines', 'Handle missing files safely'],
    hints: ['try/except FileNotFoundError', '[line.strip() for line in f]'],
    starterCode: 'def save_note(path, text):\n    pass\n',
    typingCode: 'def save_note(path, text):\n    with open(path, "a") as f:\n        f.write(text + "\\n")\n\ndef load_notes(path):\n    try:\n        with open(path, "r") as f:\n            return [line.strip() for line in f]\n    except FileNotFoundError:\n        return []\n\nsave_note("study.txt", "Mastered Python files")\nprint(load_notes("study.txt"))',
    expectedOutput: "['Mastered Python files']",
    explanation: 'Combines context-managed file I/O with exception handling.'
  },
  {
    id: 'proj_09_pandas_analysis',
    order: 9,
    title: 'Basic Data Analysis with Pandas',
    difficulty: 'Data Science',
    summary: 'Clean missing WPM data, filter high accuracy sessions, and group by track.',
    requirements: ['Fill missing WPM using mean()', 'Filter acc >= 92%', 'Group WPM mean by track'],
    hints: ['fillna(df["wpm"].mean())', 'df.groupby("track")["wpm"].mean()'],
    starterCode: 'import pandas as pd\ndf = pd.DataFrame({"track": ["Beginner", "Beginner", "DS"], "wpm": [48.0, None, 66.0], "acc": [94, 89, 97]})\n',
    typingCode: 'import pandas as pd\ndf = pd.DataFrame({\n    "track": ["Beginner", "Beginner", "DS"],\n    "wpm": [48.0, None, 66.0],\n    "acc": [94, 89, 97]\n})\ndf["wpm"] = df["wpm"].fillna(df["wpm"].mean())\nhigh_acc = df[df["acc"] >= 92]\nprint("Avg by track:", df.groupby("track")["wpm"].mean().to_dict())\nprint("Clean count:", len(high_acc))',
    expectedOutput: "Avg by track: {'Beginner': 52.5, 'DS': 66.0}\nClean count: 2",
    explanation: 'End-to-end Pandas workflow: imputation, filtering, and grouped summary.'
  }
];

function normWs(raw: string): string {
  return raw.trim().replace(/\s+/g, ' ');
}

function normCode(raw: string): string {
  return raw
    .split('\n')
    .map((l) => l.trimEnd())
    .filter((l) => l.trim().length > 0)
    .join('\n')
    .trim();
}

export function evaluatePythonChallenge(
  challenge: PythonCodingChallenge,
  userInput: string
): { passed: boolean; feedback: string } {
  const trimmed = userInput.trim();
  if (!trimmed) {
    return { passed: false, feedback: 'Type your Python solution before checking.' };
  }
  const u = normWs(trimmed);
  const sol = normWs(challenge.solutionCode);
  const exact = u === sol;
  const pattern =
    challenge.type === 'fill_blank'
      ? challenge.acceptedPatterns.some((p) => {
          const np = normWs(p);
          return u.includes(np) || np === u;
        })
      : challenge.acceptedPatterns.every((p) => u.includes(normWs(p)));

  if (exact || pattern) {
    return { passed: true, feedback: `Verified! Expected output: ${challenge.expectedOutput}` };
  }
  return { passed: false, feedback: 'Not quite right yet. Check syntax, colons, quotes, or Show Hint.' };
}

export function simulatePredefinedPython(code: string): {
  executed: boolean;
  matchedLabel?: string;
  output: string;
  message: string;
} {
  const clean = normCode(code);
  if (!clean) {
    return {
      executed: false,
      output: '',
      message: 'Load a lesson example, exercise, or guided project to simulate verified output.'
    };
  }
  for (const lesson of PYTHON_LESSONS) {
    if (normCode(lesson.exampleCode) === clean) {
      return {
        executed: true,
        matchedLabel: `Lesson #${lesson.order}: ${lesson.title} (Example)`,
        output: lesson.expectedOutput,
        message: 'Verified output simulation (safe reference output).'
      };
    }
    for (const ex of lesson.exercises) {
      if (normCode(ex.code) === clean) {
        return {
          executed: true,
          matchedLabel: `Lesson #${lesson.order}: ${ex.title} (${ex.level})`,
          output: ex.expectedOutput,
          message: `Verified output simulation for ${ex.level} exercise.`
        };
      }
    }
  }
  for (const proj of PYTHON_PROJECTS) {
    if (normCode(proj.typingCode) === clean) {
      return {
        executed: true,
        matchedLabel: `Project ${proj.order}: ${proj.title}`,
        output: proj.expectedOutput,
        message: 'Verified output simulation for guided project.'
      };
    }
  }
  return {
    executed: false,
    output: '',
    message:
      'Arbitrary custom Python execution is safely disabled in browser/offline mode because no isolated server sandbox is configured. Use verified lesson examples or guided projects above.'
  };
}

export function getWeakPythonLessons(
  progressMap: Record<string, PythonLessonProgress>
): PythonLesson[] {
  return PYTHON_LESSONS.filter((l) => {
    const p = progressMap[l.id];
    return Boolean(
      p && (p.attempts > 0 || p.typingCompleted) && (p.bestAccuracy < 88 || (!p.quizPassed && p.attempts > 0 && p.bestQuizScore < 2))
    );
  }).slice(0, 5);
}

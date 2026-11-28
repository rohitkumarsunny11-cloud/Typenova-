import { CodeLanguage, Difficulty, WordCategory } from '../types/typenova';

export const PASSAGES_BY_DIFFICULTY: Record<Difficulty, string[]> = {
  Easy: [
    'Focus on steady rhythm and clean finger placement before chasing raw speed on the keyboard.',
    'Daily typing sessions build muscle memory that helps every email note and project flow smoothly.',
    'Keep your wrists relaxed and eyes focused ahead on the next word rather than looking down at keys.'
  ],
  Medium: [
    'Modern software teams value clear communication, thoughtful keyboard shortcuts, and accurate code entry over rushed edits.',
    'Developing rhythmic cadence across home row letters reduces backspace corrections and raises net words per minute.',
    'Consistent deliberate practice turns awkward punctuation combinations into effortless automated hand movements.'
  ],
  Hard: [
    'High-velocity precision requires balancing cognitive lookahead with zero-hesitation transitions across numeric symbols and shifting syntax.',
    'Optimizing ergonomic posture, minimizing micro-pauses between multi-syllable technical terms, and sustaining 97% accuracy unlocks elite speed.',
    'Latency drops dramatically when each finger independently covers its dedicated zone without drifting away from neutral anchor keys.'
  ]
};

export const WORD_BANKS: Record<WordCategory, string[]> = {
  'Easy Common': [
    'time', 'work', 'play', 'fast', 'code', 'type', 'home', 'line', 'hand', 'word',
    'read', 'note', 'plan', 'game', 'star', 'beam', 'grid', 'path', 'next', 'open',
    'flow', 'step', 'mind', 'true', 'move', 'team', 'good', 'make', 'keep', 'turn'
  ],
  'Medium Everyday': [
    'keyboard', 'practice', 'rhythm', 'speed', 'accuracy', 'project', 'screen', 'system',
    'balance', 'signal', 'modern', 'future', 'launch', 'energy', 'focus', 'pattern',
    'browser', 'window', 'memory', 'button', 'profile', 'record', 'custom', 'layout'
  ],
  Advanced: [
    'precision', 'velocity', 'algorithm', 'architecture', 'synchronization', 'framework',
    'optimization', 'telemetry', 'ergonomics', 'resilience', 'concurrent', 'deterministic',
    'acceleration', 'calibration', 'abstraction', 'diagnostic', 'responsive', 'persistent'
  ],
  Academic: [
    'hypothesis', 'methodology', 'empirical', 'quantitative', 'synthesis', 'correlation',
    'inference', 'paradigm', 'theoretical', 'evaluation', 'distribution', 'significance',
    'observation', 'variable', 'validation', 'analytical', 'taxonomy', 'curriculum'
  ]
};

export function generateWordQueue(category: WordCategory, count = 45): string[] {
  const bank = WORD_BANKS[category];
  const result: string[] = [];
  for (let i = 0; i < count; i++) {
    result.push(bank[Math.floor(Math.random() * bank.length)]);
  }
  return result;
}

export interface CodeSnippetItem {
  id: string;
  language: CodeLanguage;
  level: 'Beginner' | 'Advanced';
  title: string;
  code: string;
}

export const CODE_SNIPPETS: CodeSnippetItem[] = [
  {
    id: 'code_py_easy',
    language: 'Python',
    level: 'Beginner',
    title: 'Greeting Helper',
    code: 'def greet(name):\n    print(f"Welcome, {name}!")\n\ngreet("TypeNova")'
  },
  {
    id: 'code_py_adv',
    language: 'Python',
    level: 'Advanced',
    title: 'List Filter & Comprehension',
    code: 'scores = [42, 68, 91, 55, 74]\nelite = [s for s in scores if s >= 65]\nprint(f"Count: {len(elite)} | Max: {max(elite)}")'
  },
  {
    id: 'code_js_easy',
    language: 'JavaScript',
    level: 'Beginner',
    title: 'Arrow Sum',
    code: 'const add = (a, b) => a + b;\nconsole.log("Total:", add(12, 8));'
  },
  {
    id: 'code_js_adv',
    language: 'JavaScript',
    level: 'Advanced',
    title: 'Async Fetch Guard',
    code: 'async function loadUser(id) {\n  const res = await fetch(`/api/users/${id}`);\n  return res.ok ? res.json() : null;\n}'
  },
  {
    id: 'code_html_easy',
    language: 'HTML',
    level: 'Beginner',
    title: 'Hero Card',
    code: '<section class="hero">\n  <h1>TypeNova</h1>\n  <p>Master Your Speed.</p>\n</section>'
  },
  {
    id: 'code_html_adv',
    language: 'HTML',
    level: 'Advanced',
    title: 'Accessible Form',
    code: '<form action="/submit" method="post">\n  <label for="pilot">Pilot Name</label>\n  <input id="pilot" type="text" required />\n</form>'
  },
  {
    id: 'code_css_easy',
    language: 'CSS',
    level: 'Beginner',
    title: 'Neon Card Border',
    code: '.nova-card {\n  background: #0d1428;\n  border: 1px solid #00f0ff;\n  border-radius: 16px;\n}'
  },
  {
    id: 'code_css_adv',
    language: 'CSS',
    level: 'Advanced',
    title: 'Responsive Grid',
    code: '.grid-shell {\n  display: grid;\n  grid-template-columns: repeat(auto-fit, minmax(220px, 1fr));\n  gap: 1rem;\n}'
  },
  {
    id: 'code_java_easy',
    language: 'Java',
    level: 'Beginner',
    title: 'Main Output',
    code: 'public class Main {\n    public static void main(String[] args) {\n        System.out.println("TypeNova Ready");\n    }\n}'
  },
  {
    id: 'code_java_adv',
    language: 'Java',
    level: 'Advanced',
    title: 'Stream Filter',
    code: 'List<Integer> top = scores.stream()\n    .filter(n -> n >= 80)\n    .sorted()\n    .toList();'
  }
];

export interface LearnLessonItem {
  id: string;
  track: 'Beginner' | 'Intermediate' | 'Advanced';
  title: string;
  instructions: string;
  targetWpm: number;
  targetAccuracy: number;
  drillText: string;
}

export const LEARN_LESSONS: LearnLessonItem[] = [
  {
    id: 'learn_home_row',
    track: 'Beginner',
    title: 'Home Row Anchor',
    instructions: 'Rest left fingers on A S D F and right fingers on J K L ;. Return to anchors after every reach.',
    targetWpm: 25,
    targetAccuracy: 92,
    drillText: 'asdf jkl; fjdk slaj a lad asks dad; all falls as a flask lads'
  },
  {
    id: 'learn_top_row',
    track: 'Beginner',
    title: 'Top Row Reach',
    instructions: 'Extend fingers cleanly upward to Q W E R T and Y U I O P without lifting your palm.',
    targetWpm: 30,
    targetAccuracy: 92,
    drillText: 'quite power write route type quiet quote tower poet your wire'
  },
  {
    id: 'learn_bottom_row',
    track: 'Beginner',
    title: 'Bottom Row Precision',
    instructions: 'Curl fingers downward to Z X C V B N M while keeping thumb poised over Space.',
    targetWpm: 30,
    targetAccuracy: 92,
    drillText: 'zoom cabin mix next calm box moon van zero branch combine'
  },
  {
    id: 'learn_common_words',
    track: 'Intermediate',
    title: 'High-Frequency Words',
    instructions: 'Read two words ahead so transitions between short words stay smooth and uninterrupted.',
    targetWpm: 40,
    targetAccuracy: 94,
    drillText: 'there would about which their could other these first after'
  },
  {
    id: 'learn_sentences',
    track: 'Intermediate',
    title: 'Clean Capitalization & Flow',
    instructions: 'Use the opposite-hand Shift key for crisp capitals and steady sentence punctuation.',
    targetWpm: 45,
    targetAccuracy: 94,
    drillText: 'TypeNova measures net speed. Focus on clean strokes before pushing pace.'
  },
  {
    id: 'learn_speed_sprint',
    track: 'Advanced',
    title: 'Elite Cadence Sprint',
    instructions: 'Sustain 96%+ accuracy across technical vocabulary and symbol shifts at full tempo.',
    targetWpm: 58,
    targetAccuracy: 95,
    drillText: 'Async telemetry pipelines transform raw keystrokes into real-time velocity graphs.'
  }
];

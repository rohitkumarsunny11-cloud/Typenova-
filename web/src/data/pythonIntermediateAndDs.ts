import { PythonLesson } from '../types/typenova';

export const PYTHON_INTERMEDIATE_AND_DS_LESSONS: PythonLesson[] = [
  {
    id: 'py_17_functions_parameters',
    order: 17,
    title: 'Functions and parameters',
    track: 'intermediate',
    difficulty: 'Intermediate',
    objectives: ['Define reusable functions with def', 'Pass positional, keyword, and default parameters'],
    whatItMeans: 'A function is a named block of reusable code created with def. Parameters are input placeholders inside parentheses.',
    whyUsed: 'Functions avoid copy-pasting logic and organize large programs into small testable units.',
    explanationEn: 'Start with def name(params): and indent the body. Default parameters must follow non-default parameters.',
    explanationHi: 'def keyword se function banta hai jise bar-bar call kar sakte ho.',
    syntaxRules: ['def function_name(param1, param2="default"):', 'Indent body by 4 spaces', 'Defaults follow required params'],
    exampleCode: 'def greet(name, role="Coder"):\n    print(f"Hello {name}, {role}!")\n\ngreet("Aarav")\ngreet("Maya", "Analyst")',
    expectedOutput: 'Hello Aarav, Coder!\nHello Maya, Analyst!',
    lineByLine: ['Line 1: Defines greet.', 'Line 2: Prints formatted text.', 'Line 4-5: Calls with default and explicit role.'],
    commonMistakes: ['Missing colon :', 'Defining function but forgetting () when calling'],
    exercises: [
      { level: 'Beginner', title: 'Simple Welcome', prompt: 'Define and call welcome(user).', code: 'def welcome(user):\n    print("Hi", user)\n\nwelcome("Riya")', expectedOutput: 'Hi Riya' },
      { level: 'Intermediate', title: 'Default Tax Parameter', prompt: 'Use a default tax rate.', code: 'def show_price(amount, tax=0.1):\n    print(amount + amount * tax)\n\nshow_price(100)', expectedOutput: '110.0' },
      { level: 'Advanced', title: 'Keyword Arguments', prompt: 'Call using explicit keywords.', code: 'def log_run(mode, wpm, acc=95):\n    print(f"{mode}: {wpm} WPM ({acc}%)")\n\nlog_run(wpm=64, mode="Python")', expectedOutput: 'Python: 64 WPM (95%)' }
    ],
    quizQuestions: [
      { id: 'py_17_q1', type: 'output', question: 'What prints?', codeSnippet: 'def power(base, exp=2):\n    print(base ** exp)\npower(4)', options: ['4', '8', '16', 'TypeError'], correctIndex: 2, explanation: '4 ** 2 = 16.' },
      { id: 'py_17_q2', type: 'find_error', question: 'Why does def calc(tax=5, price): fail?', options: ['price invalid', 'Default param appears before non-default price', 'Needs return', 'Too many args'], correctIndex: 1, explanation: 'Non-default params must come first.' },
      { id: 'py_17_q3', type: 'concept', question: 'Which keyword begins a function definition?', options: ['func', 'function', 'def', 'define'], correctIndex: 2, explanation: 'Python uses def.' }
    ],
    codingChallenges: [
      { id: 'py_17_c1', type: 'fill_blank', title: 'Define Square Printer', prompt: 'Complete header so square(5) prints 25.', starterCode: '___ square(n):\n    print(n * n)\nsquare(5)', solutionCode: 'def square(n):\n    print(n * n)\nsquare(5)', acceptedPatterns: ['def square(n):'], hint: 'Use def.', expectedOutput: '25' },
      { id: 'py_17_c2', type: 'logic', title: 'Greeting with Default', prompt: 'Write hi(name="Pilot") printing "Hi Pilot" when called empty.', starterCode: '# Define hi\n', solutionCode: 'def hi(name="Pilot"):\n    print("Hi", name)\nhi()', acceptedPatterns: ['def hi(name=', 'print(', 'hi()'], hint: 'Default name="Pilot".', expectedOutput: 'Hi Pilot' }
    ]
  },
  {
    id: 'py_18_return_scope',
    order: 18,
    title: 'Return values and scope',
    track: 'intermediate',
    difficulty: 'Intermediate',
    objectives: ['Send computed values back using return', 'Distinguish local scope from global scope'],
    whatItMeans: 'return exits a function and hands a value back. Scope controls where variables are visible.',
    whyUsed: 'Returning values lets functions feed into further math while local variables avoid accidental side effects.',
    explanationEn: 'Without return, a function returns None. Variables assigned inside a function stay local.',
    explanationHi: 'return function se value wapas bhejta hai. Function ke variables local hote hain.',
    syntaxRules: ['return value stops function immediately', 'Can return multiple values: return a, b', 'Local variables stay inside function'],
    exampleCode: 'bonus = 10\ndef net_score(points):\n    total = points + bonus\n    return total\n\nprint(net_score(40))',
    expectedOutput: '50',
    lineByLine: ['Line 1: Global bonus.', 'Line 2-4: Local total returned.', 'Line 6: Prints 50.'],
    commonMistakes: ['Using print() instead of return', 'Expecting local variables outside the function'],
    exercises: [
      { level: 'Beginner', title: 'Return Sum', prompt: 'Return sum of two numbers.', code: 'def add(a, b):\n    return a + b\n\nprint(add(12, 8))', expectedOutput: '20' },
      { level: 'Intermediate', title: 'Multiple Returns', prompt: 'Unpack min and max tuple.', code: 'def bounds(nums):\n    return min(nums), max(nums)\n\nlo, hi = bounds([4, 9, 2])\nprint(lo, hi)', expectedOutput: '2 9' },
      { level: 'Advanced', title: 'Local vs Global', prompt: 'Local assignment keeps global x untouched.', code: 'x = 50\ndef test():\n    x = 12\n    return x\n\nprint(test(), x)', expectedOutput: '12 50' }
    ],
    quizQuestions: [
      { id: 'py_18_q1', type: 'output', question: 'What does print(f(3)) output without return?', codeSnippet: 'def f(n):\n    x = n * 2\nprint(f(3))', options: ['6', '3', 'None', 'Error'], correctIndex: 2, explanation: 'Missing return returns None.' },
      { id: 'py_18_q2', type: 'find_error', question: 'Why does reading secret outside make() fail?', options: ['secret is local to make()', '99 invalid', 'No args', 'print error'], correctIndex: 0, explanation: 'Local variables do not exist globally.' },
      { id: 'py_18_q3', type: 'concept', question: 'What happens to lines after return in the same branch?', options: ['Run twice', 'Never executed', 'Run after print', 'SyntaxError'], correctIndex: 1, explanation: 'return exits immediately.' }
    ],
    codingChallenges: [
      { id: 'py_18_c1', type: 'fill_blank', title: 'Return Double', prompt: 'Make double(7) return 14.', starterCode: 'def double(x):\n    ___ x * 2', solutionCode: 'def double(x):\n    return x * 2', acceptedPatterns: ['return x * 2'], hint: 'Use return.', expectedOutput: '14' },
      { id: 'py_18_c2', type: 'logic', title: 'Area Function', prompt: 'Write area(w, h) returning w * h.', starterCode: 'def area(w, h):\n    ', solutionCode: 'def area(w, h):\n    return w * h', acceptedPatterns: ['return w * h'], hint: 'return w * h.', expectedOutput: '20' }
    ]
  },
  {
    id: 'py_19_lambda_map_filter',
    order: 19,
    title: 'Lambda, map and filter',
    track: 'intermediate',
    difficulty: 'Intermediate',
    objectives: ['Create single-expression lambdas', 'Transform and filter lists with map() and filter()'],
    whatItMeans: 'A lambda is a small nameless one-line function. map() transforms items and filter() selects matching items.',
    whyUsed: 'Ideal for quick callbacks, sorting keys, and functional transformations.',
    explanationEn: 'Wrap map() and filter() with list(...) to materialize items.',
    explanationHi: 'lambda one-line function hai. map() har item badalta hai, filter() matching items rakhta hai.',
    syntaxRules: ['lambda x: x * 2', 'list(map(fn, seq))', 'list(filter(pred, seq))'],
    exampleCode: 'nums = [1, 2, 3, 4]\nsquared = list(map(lambda n: n * n, nums))\nevens = list(filter(lambda n: n % 2 == 0, nums))\nprint(squared, evens)',
    expectedOutput: '[1, 4, 9, 16] [2, 4]',
    lineByLine: ['Line 1: Input list.', 'Line 2: Squares items.', 'Line 3: Keeps evens.', 'Line 4: Prints both.'],
    commonMistakes: ['Writing return inside lambda', 'Printing map() without list()'],
    exercises: [
      { level: 'Beginner', title: 'Basic Lambda', prompt: 'Assign and call lambda.', code: 'plus_ten = lambda x: x + 10\nprint(plus_ten(5))', expectedOutput: '15' },
      { level: 'Intermediate', title: 'Map Uppercase', prompt: 'Uppercase list strings.', code: 'words = ["py", "code"]\nprint(list(map(lambda w: w.upper(), words)))', expectedOutput: "['PY', 'CODE']" },
      { level: 'Advanced', title: 'Filter + Map', prompt: 'Keep >= 50 and add 5.', code: 'scores = [35, 50, 75]\npassed = list(map(lambda s: s + 5, filter(lambda s: s >= 50, scores)))\nprint(passed)', expectedOutput: '[55, 80]' }
    ],
    quizQuestions: [
      { id: 'py_19_q1', type: 'output', question: 'What does list(filter(lambda x: x > 4, [2, 5, 8])) output?', options: ['[2]', '[5, 8]', '[True]', '[False]'], correctIndex: 1, explanation: 'Retains 5 and 8.' },
      { id: 'py_19_q2', type: 'find_error', question: 'Why is lambda a, b: return a + b invalid?', options: ['2 args invalid', 'return is invalid in lambda', 'Comma invalid', 'fn reserved'], correctIndex: 1, explanation: 'Lambdas implicitly return their expression.' },
      { id: 'py_19_q3', type: 'concept', question: 'What does map() return directly in Python 3?', options: ['A list', 'A lazy map iterator', 'A tuple', 'An int'], correctIndex: 1, explanation: 'Returns a lazy iterator.' }
    ],
    codingChallenges: [
      { id: 'py_19_c1', type: 'fill_blank', title: 'Filter Words', prompt: 'Keep words with len > 3.', starterCode: 'long_w = list(___(lambda w: len(w) > 3, words))', solutionCode: 'long_w = list(filter(lambda w: len(w) > 3, words))', acceptedPatterns: ['filter(lambda w:'], hint: 'Use filter.', expectedOutput: "['nova', 'code']" },
      { id: 'py_19_c2', type: 'logic', title: 'Cube Map', prompt: 'Use list(map(...)) to cube [1, 2, 3].', starterCode: 'nums = [1, 2, 3]\ncubes = ', solutionCode: 'nums = [1, 2, 3]\ncubes = list(map(lambda x: x ** 3, nums))', acceptedPatterns: ['map(', 'lambda', '** 3'], hint: 'list(map(lambda x: x ** 3, nums)).', expectedOutput: '[1, 8, 27]' }
    ]
  },
  {
    id: 'py_20_recursion',
    order: 20,
    title: 'Recursion',
    track: 'intermediate',
    difficulty: 'Intermediate',
    objectives: ['Break problems into self-similar subproblems', 'Write base cases to avoid infinite recursion'],
    whatItMeans: 'Recursion is when a function calls itself on a smaller input until reaching a stopping base case.',
    whyUsed: 'Trees, factorials, and divide-and-conquer logic map naturally to recursion.',
    explanationEn: 'Always check the base case first, then make a recursive step moving toward that base case.',
    explanationHi: 'Recursion me function khud ko chhote input ke sath call karta hai base case tak.',
    syntaxRules: ['Base case returns directly', 'Recursive call shrinks input', 'Missing base case raises RecursionError'],
    exampleCode: 'def factorial(n):\n    if n <= 1:\n        return 1\n    return n * factorial(n - 1)\n\nprint(factorial(5))',
    expectedOutput: '120',
    lineByLine: ['Line 2-3: Base case returns 1.', 'Line 4: Multiplies n * factorial(n-1).', 'Line 6: Prints 120.'],
    commonMistakes: ['Missing base case', 'Forgetting return on recursive call'],
    exercises: [
      { level: 'Beginner', title: 'Countdown', prompt: 'Print n down to 1.', code: 'def countdown(n):\n    if n == 0:\n        return\n    print(n)\n    countdown(n - 1)\n\ncountdown(3)', expectedOutput: '3\n2\n1' },
      { level: 'Intermediate', title: 'Recursive Sum', prompt: 'Compute 1..n recursively.', code: 'def sum_to(n):\n    if n <= 0:\n        return 0\n    return n + sum_to(n - 1)\n\nprint(sum_to(4))', expectedOutput: '10' },
      { level: 'Advanced', title: 'Fibonacci', prompt: 'Return nth Fibonacci number.', code: 'def fib(n):\n    if n <= 1:\n        return n\n    return fib(n - 1) + fib(n - 2)\n\nprint(fib(6))', expectedOutput: '8' }
    ],
    quizQuestions: [
      { id: 'py_20_q1', type: 'output', question: 'What does sum_to(3) print?', options: ['3', '5', '6', '0'], correctIndex: 2, explanation: '3 + 2 + 1 = 6.' },
      { id: 'py_20_q2', type: 'find_error', question: 'Why does loop(n) crash without an if check?', options: ['No base case to stop calls', 'n - 1 invalid', 'print invalid', 'loop reserved'], correctIndex: 0, explanation: 'Causes RecursionError.' },
      { id: 'py_20_q3', type: 'concept', question: 'What happens if recursive steps move away from base case?', options: ['Reverses', 'RecursionError', 'Returns None', 'Faster compile'], correctIndex: 1, explanation: 'Exceeds max recursion depth.' }
    ],
    codingChallenges: [
      { id: 'py_20_c1', type: 'fill_blank', title: 'Base Case', prompt: 'Return base case value for factorial(1).', starterCode: 'def fact(n):\n    if n <= 1:\n        return ___\n    return n * fact(n - 1)', solutionCode: 'def fact(n):\n    if n <= 1:\n        return 1\n    return n * fact(n - 1)', acceptedPatterns: ['return 1'], hint: '1! = 1.', expectedOutput: '1' },
      { id: 'py_20_c2', type: 'logic', title: 'Recursive Power', prompt: 'Complete power(a, b).', starterCode: 'def power(a, b):\n    if b == 0:\n        return 1\n    return ', solutionCode: 'def power(a, b):\n    if b == 0:\n        return 1\n    return a * power(a, b - 1)', acceptedPatterns: ['a * power(a, b - 1)'], hint: 'a * power(a, b - 1).', expectedOutput: '8' }
    ]
  },
  {
    id: 'py_21_list_comprehensions',
    order: 21,
    title: 'List comprehensions',
    track: 'intermediate',
    difficulty: 'Intermediate',
    objectives: ['Build lists concisely in one bracketed expression', 'Filter items inline'],
    whatItMeans: 'A list comprehension builds a new list by combining a loop and optional filter condition inside [].',
    whyUsed: 'Replaces verbose loop + append() boilerplate with faster Pythonic expressions.',
    explanationEn: 'Write [expr for item in iterable] or add if condition at the end.',
    explanationHi: 'List comprehension ek line me nayi list banata hai: [expr for item in seq if cond].',
    syntaxRules: ['[expr for var in iterable]', 'Filter if goes at the end', 'Ternary if-else goes before for'],
    exampleCode: 'nums = [1, 2, 3, 4, 5]\neven_squares = [n * n for n in nums if n % 2 == 0]\nprint(even_squares)',
    expectedOutput: '[4, 16]',
    lineByLine: ['Line 1: Input list.', 'Line 2: Squares even nums.', 'Line 3: Prints [4, 16].'],
    commonMistakes: ['Putting filter if before for', 'Over-nesting multiple loops'],
    exercises: [
      { level: 'Beginner', title: 'Double Values', prompt: 'Double range(1, 5).', code: 'doubled = [x * 2 for x in range(1, 5)]\nprint(doubled)', expectedOutput: '[2, 4, 6, 8]' },
      { level: 'Intermediate', title: 'Filtered Names', prompt: 'Uppercase names starting with A.', code: 'names = ["Asha", "Ben", "Arjun"]\nprint([n.upper() for n in names if n.startswith("A")])', expectedOutput: "['ASHA', 'ARJUN']" },
      { level: 'Advanced', title: 'Dict Comprehension', prompt: 'Map words to lengths.', code: 'words = ["cat", "python"]\nprint({w: len(w) for w in words})', expectedOutput: "{'cat': 3, 'python': 6}" }
    ],
    quizQuestions: [
      { id: 'py_21_q1', type: 'output', question: 'What is [x + 1 for x in [10, 20, 30] if x >= 20]?', options: ['[11, 21, 31]', '[21, 31]', '[20, 30]', '[10]'], correctIndex: 1, explanation: '20+1 and 30+1.' },
      { id: 'py_21_q2', type: 'find_error', question: 'Why does [x if x > 0 for x in [-1, 2]] fail?', options: ['Filter if must come AFTER for', 'Negative invalid', 'Braces needed', 'No for allowed'], correctIndex: 0, explanation: 'Put filter if at the end.' },
      { id: 'py_21_q3', type: 'concept', question: 'Which creates a list comprehension?', options: ['[len(s) for s in items]', '{len(s) for s in items}', '(len(s) in items)', 'for s: [len(s)]'], correctIndex: 0, explanation: 'Square brackets build a list.' }
    ],
    codingChallenges: [
      { id: 'py_21_c1', type: 'fill_blank', title: 'Filter Positives', prompt: 'Keep numbers > 0.', starterCode: 'pos = [n for n in nums ___ n > 0]', solutionCode: 'pos = [n for n in nums if n > 0]', acceptedPatterns: ['if n > 0]'], hint: 'Add if.', expectedOutput: '[4, 7]' },
      { id: 'py_21_c2', type: 'logic', title: 'Squares 1 to 4', prompt: 'Build squares over range(1, 5).', starterCode: 'squares = ', solutionCode: 'squares = [n * n for n in range(1, 5)]', acceptedPatterns: ['for ', 'in range(1, 5)', ']'], hint: '[n * n for n in range(1, 5)].', expectedOutput: '[1, 4, 9, 16]' }
    ]
  },
  {
    id: 'py_22_exception_handling',
    order: 22,
    title: 'Exception handling',
    track: 'intermediate',
    difficulty: 'Intermediate',
    objectives: ['Catch errors safely using try/except', 'Use else and finally'],
    whatItMeans: 'Exceptions are runtime errors like ZeroDivisionError. try/except catches them safely.',
    whyUsed: 'Turns potential crashes into graceful recovery and helpful messages.',
    explanationEn: 'Catch specific exception types in except and put guaranteed cleanup in finally.',
    explanationHi: 'try ke andar risky code aur except me error handling likhte hain.',
    syntaxRules: ['try: ... except ValueError:', 'else runs when no exception occurred', 'finally always runs'],
    exampleCode: 'try:\n    num = int("abc")\nexcept ValueError:\n    print("Please enter a valid number")\nfinally:\n    print("Check finished")',
    expectedOutput: 'Please enter a valid number\nCheck finished',
    lineByLine: ['Line 1-2: ValueError raised.', 'Line 3-4: Caught gracefully.', 'Line 5-6: Cleanup runs.'],
    commonMistakes: ['Using bare except: hiding bugs', 'Catching wrong exception type'],
    exercises: [
      { level: 'Beginner', title: 'Safe Division', prompt: 'Handle ZeroDivisionError.', code: 'try:\n    print(10 / 0)\nexcept ZeroDivisionError:\n    print("Cannot divide by zero")', expectedOutput: 'Cannot divide by zero' },
      { level: 'Intermediate', title: 'try-except-else', prompt: 'Print parsed integer on success.', code: 'try:\n    val = int("42")\nexcept ValueError:\n    print("Bad")\nelse:\n    print("Parsed:", val)', expectedOutput: 'Parsed: 42' },
      { level: 'Advanced', title: 'Raise ValueError', prompt: 'Validate negative age.', code: 'def set_age(age):\n    if age < 0:\n        raise ValueError("Age cannot be negative")\n\ntry:\n    set_age(-2)\nexcept ValueError as err:\n    print("Error:", err)', expectedOutput: 'Error: Age cannot be negative' }
    ],
    quizQuestions: [
      { id: 'py_22_q1', type: 'output', question: 'What prints for 8 / 2 with try/except/else/finally?', options: ['Err\nDone', 'OK\nDone', 'Done', 'OK'], correctIndex: 1, explanation: 'else + finally run.' },
      { id: 'py_22_q2', type: 'find_error', question: 'Why is int("x") uncaught by except IndexError:?', options: ['int("x") raises ValueError', 'try forbids int()', 'IndexError runs first', 'Needs parens'], correctIndex: 0, explanation: 'Must catch ValueError.' },
      { id: 'py_22_q3', type: 'concept', question: 'Which block ALWAYS runs?', options: ['except', 'else', 'finally', 'catch'], correctIndex: 2, explanation: 'finally always executes.' }
    ],
    codingChallenges: [
      { id: 'py_22_c1', type: 'fill_blank', title: 'Catch Zero', prompt: 'Fill exception class name.', starterCode: 'try:\n    print(5 / 0)\nexcept ___:\n    print("Zero!")', solutionCode: 'try:\n    print(5 / 0)\nexcept ZeroDivisionError:\n    print("Zero!")', acceptedPatterns: ['ZeroDivisionError'], hint: 'ZeroDivisionError.', expectedOutput: 'Zero!' },
      { id: 'py_22_c2', type: 'logic', title: 'Safe Int Parser', prompt: 'Wrap int(text) returning 0 on ValueError.', starterCode: 'def to_int(text):\n    ', solutionCode: 'def to_int(text):\n    try:\n        return int(text)\n    except ValueError:\n        return 0', acceptedPatterns: ['try:', 'return int(text)', 'except ValueError:', 'return 0'], hint: 'try return int(text) except ValueError return 0.', expectedOutput: '0' }
    ]
  },
  {
    id: 'py_23_file_handling',
    order: 23,
    title: 'File handling',
    track: 'intermediate',
    difficulty: 'Intermediate',
    objectives: ['Open, read, and write text files with with open()', 'Understand r, w, and a modes'],
    whatItMeans: 'File handling persists data on disk using open() and context managers.',
    whyUsed: 'Preserves logs, notes, and datasets beyond program exit.',
    explanationEn: 'Use with open(...) as f: so files close automatically.',
    explanationHi: 'with open(...) file ko safely open aur auto-close karta hai.',
    syntaxRules: ['"r": read | "w": overwrite | "a": append', 'with open(path, mode) as f:'],
    exampleCode: 'with open("notes.txt", "w") as file:\n    file.write("Day 1: Learned Python\\n")\n\nwith open("notes.txt", "r") as file:\n    print(file.read().strip())',
    expectedOutput: 'Day 1: Learned Python',
    lineByLine: ['Line 1-2: Writes note.', 'Line 4-5: Reads back and trims newline.'],
    commonMistakes: ['Using "w" instead of "a" erasing data', 'Forgetting close() without with'],
    exercises: [
      { level: 'Beginner', title: 'Write File', prompt: 'Write text with context manager.', code: 'with open("log.txt", "w") as f:\n    f.write("System Ready")', expectedOutput: 'Created log.txt' },
      { level: 'Intermediate', title: 'Append & Read', prompt: 'Append and read lines.', code: 'with open("log.txt", "a") as f:\n    f.write("\\nScore: 95")\nwith open("log.txt", "r") as f:\n    print(f.read())', expectedOutput: 'System Ready\nScore: 95' },
      { level: 'Advanced', title: 'Missing File Guard', prompt: 'Catch FileNotFoundError.', code: 'try:\n    with open("missing.txt", "r") as f:\n        print(f.read())\nexcept FileNotFoundError:\n    print("File not found")', expectedOutput: 'File not found' }
    ],
    quizQuestions: [
      { id: 'py_23_q1', type: 'concept', question: 'Why prefer with open(...)?', options: ['Twice as fast', 'Automatically closes file on block exit', 'Encrypts file', 'Stops syntax errors'], correctIndex: 1, explanation: 'Auto-closes cleanly.' },
      { id: 'py_23_q2', type: 'find_error', question: 'What does open("notes.txt", "w") do to existing content?', options: ['Erases old content before writing', 'Appends cleanly', 'Raises error', 'No change'], correctIndex: 0, explanation: 'Write mode truncates existing file.' },
      { id: 'py_23_q3', type: 'output', question: 'Which mode reads only?', options: ['"r"', '"w"', '"a"', '"x"'], correctIndex: 0, explanation: '"r" is read mode.' }
    ],
    codingChallenges: [
      { id: 'py_23_c1', type: 'fill_blank', title: 'Append Mode', prompt: 'Preserve existing text and append.', starterCode: 'with open("data.txt", ___) as f:\n    f.write("\\nMore")', solutionCode: 'with open("data.txt", "a") as f:\n    f.write("\\nMore")', acceptedPatterns: ['"a"', "'a'"], hint: 'Use "a".', expectedOutput: 'Appended' },
      { id: 'py_23_c2', type: 'logic', title: 'Read File', prompt: 'Open "info.txt" in read mode with with and print f.read().', starterCode: '# Read info.txt\n', solutionCode: 'with open("info.txt", "r") as f:\n    print(f.read())', acceptedPatterns: ['with open(', 'read()'], hint: 'with open("info.txt", "r") as f:.', expectedOutput: 'File content' }
    ]
  },
  {
    id: 'py_24_modules_packages',
    order: 24,
    title: 'Modules and packages',
    track: 'intermediate',
    difficulty: 'Intermediate',
    objectives: ['Import modules with import and from ... import', 'Organize code into packages'],
    whatItMeans: 'A module is a .py file of reusable definitions; a package is a folder of modules.',
    whyUsed: 'Enables reusing math, datetime, NumPy, and modular team code.',
    explanationEn: 'Use import mod, import mod as alias, or from mod import item.',
    explanationHi: 'Module ek .py file hoti hai. import se built-in aur third-party code use karte hain.',
    syntaxRules: ['import math', 'import math as m', 'from datetime import date'],
    exampleCode: 'import math\nfrom datetime import date\nprint(int(math.sqrt(81)), date(2026, 1, 15).year)',
    expectedOutput: '9 2026',
    lineByLine: ['Line 1-2: Imports math & date.', 'Line 3: Prints sqrt(81)=9 and year 2026.'],
    commonMistakes: ['Naming own file math.py shadowing stdlib', 'Wildcard import * collisions'],
    exercises: [
      { level: 'Beginner', title: 'Math Functions', prompt: 'Use math.ceil and math.sqrt.', code: 'import math\nprint(math.ceil(4.2), int(math.sqrt(25)))', expectedOutput: '5 5' },
      { level: 'Intermediate', title: 'Module Alias', prompt: 'Compute mean via statistics as st.', code: 'import statistics as st\nprint(st.mean([10, 20, 30]))', expectedOutput: '20' },
      { level: 'Advanced', title: 'Main Guard', prompt: 'Guard top-level script execution.', code: 'def helper():\n    return "Ready"\n\nif __name__ == "__main__":\n    print(helper())', expectedOutput: 'Ready' }
    ],
    quizQuestions: [
      { id: 'py_24_q1', type: 'output', question: 'What does from math import pow as p; print(int(p(2, 4))) print?', options: ['8', '16', '6', 'NameError'], correctIndex: 1, explanation: '2**4 = 16.' },
      { id: 'py_24_q2', type: 'find_error', question: 'Why does naming your file random.py break import random?', options: ['Your local file shadows stdlib random', 'No randint', 'Needs 3 args', 'Line 2 invalid'], correctIndex: 0, explanation: 'Local filenames shadow stdlib.' },
      { id: 'py_24_q3', type: 'concept', question: 'Why use if __name__ == "__main__":?', options: ['Runs code only when executed directly', 'Private module', 'Makes package', 'Imports subpackages'], correctIndex: 0, explanation: 'Skips main block on import.' }
    ],
    codingChallenges: [
      { id: 'py_24_c1', type: 'fill_blank', title: 'Aliased Import', prompt: 'Import math as m.', starterCode: 'import math ___ m\nprint(m.pi > 3)', solutionCode: 'import math as m\nprint(m.pi > 3)', acceptedPatterns: ['import math as m'], hint: 'Use as.', expectedOutput: 'True' },
      { id: 'py_24_c2', type: 'logic', title: 'Direct Import', prompt: 'Import sqrt directly from math and print int(sqrt(49)).', starterCode: '# Import sqrt\n', solutionCode: 'from math import sqrt\nprint(int(sqrt(49)))', acceptedPatterns: ['from math import sqrt', 'sqrt(49)'], hint: 'from math import sqrt.', expectedOutput: '7' }
    ]
  },
  {
    id: 'py_25_oop_intro',
    order: 25,
    title: 'Object-oriented programming',
    track: 'intermediate',
    difficulty: 'Intermediate',
    objectives: ['Understand OOP encapsulation & abstraction', 'Bundle attributes and methods together'],
    whatItMeans: 'OOP models software around objects holding both state and behavior.',
    whyUsed: 'Keeps complex applications modular and state protected.',
    explanationEn: 'A class is a blueprint; methods take self as their first parameter.',
    explanationHi: 'OOP me data aur methods ko objects ke andar ek sath rakha jata hai.',
    syntaxRules: ['class Wallet:', '    def __init__(self, balance):', '    def add(self, amt):'],
    exampleCode: 'class Wallet:\n    def __init__(self, balance):\n        self.balance = balance\n    def add(self, amt):\n        self.balance += amt\n\nw = Wallet(100)\nw.add(50)\nprint(w.balance)',
    expectedOutput: '150',
    lineByLine: ['Line 1-5: Defines Wallet with add().', 'Line 7-9: Instantiates at 100, adds 50, prints 150.'],
    commonMistakes: ['Confusing class with object', 'Omitting self in methods'],
    exercises: [
      { level: 'Beginner', title: 'Counter Class', prompt: 'Encapsulate value and inc().', code: 'class Counter:\n    def __init__(self):\n        self.value = 0\n    def inc(self):\n        self.value += 1\nc = Counter()\nc.inc()\nprint(c.value)', expectedOutput: '1' },
      { level: 'Intermediate', title: 'Guarded Account', prompt: 'Check balance before withdraw.', code: 'class Account:\n    def __init__(self, b):\n        self._b = b\n    def withdraw(self, a):\n        if a <= self._b:\n            self._b -= a\n        return self._b\nprint(Account(80).withdraw(30))', expectedOutput: '50' },
      { level: 'Advanced', title: '__str__ Format', prompt: 'Define custom string output.', code: 'class Player:\n    def __init__(self, n, xp):\n        self.n, self.xp = n, xp\n    def __str__(self):\n        return f"{self.n} ({self.xp} XP)"\nprint(Player("Nova", 250))', expectedOutput: 'Nova (250 XP)' }
    ],
    quizQuestions: [
      { id: 'py_25_q1', type: 'concept', question: 'Which OOP pillar bundles data and methods while hiding internals?', options: ['Recursion', 'Encapsulation', 'Concatenation', 'Slicing'], correctIndex: 1, explanation: 'Encapsulation.' },
      { id: 'py_25_q2', type: 'output', question: 'What prints for Box(5) storing n * 2?', options: ['5', '10', 'Box(5)', 'Error'], correctIndex: 1, explanation: '5 * 2 = 10.' },
      { id: 'py_25_q3', type: 'find_error', question: 'What is missing from def reset(): inside class Score?', options: ['self parameter', 'return statement', 'class parens', 'quotes'], correctIndex: 0, explanation: 'Methods require self.' }
    ],
    codingChallenges: [
      { id: 'py_25_c1', type: 'fill_blank', title: 'Bind Attribute', prompt: 'Assign title to instance.', starterCode: 'class Task:\n    def __init__(self, title):\n        ___.title = title', solutionCode: 'class Task:\n    def __init__(self, title):\n        self.title = title', acceptedPatterns: ['self.title = title'], hint: 'Use self.', expectedOutput: 'Code' },
      { id: 'py_25_c2', type: 'logic', title: 'Lamp Toggle', prompt: 'Add toggle(self) flipping self.on.', starterCode: 'class Lamp:\n    def __init__(self):\n        self.on = False\n    ', solutionCode: 'class Lamp:\n    def __init__(self):\n        self.on = False\n    def toggle(self):\n        self.on = not self.on', acceptedPatterns: ['def toggle(self):', 'not self.on'], hint: 'self.on = not self.on.', expectedOutput: 'Toggles lamp' }
    ]
  },
  {
    id: 'py_26_classes_objects',
    order: 26,
    title: 'Classes and objects',
    track: 'intermediate',
    difficulty: 'Intermediate',
    objectives: ['Create multiple independent instances', 'Distinguish class vs instance attributes'],
    whatItMeans: 'A class is the template; each object created via ClassName() owns independent instance attributes.',
    whyUsed: 'Models users, items, or game entities cleanly.',
    explanationEn: 'Assign per-object data onto self inside __init__.',
    explanationHi: 'Ek class se kai alag objects bante hain jinke paas apna self data hota hai.',
    syntaxRules: ['PascalCase class names', '__init__(self, ...) initializes objects', 'Avoid mutable lists as class attributes'],
    exampleCode: 'class Student:\n    school = "TypeNova Academy"\n    def __init__(self, name, score):\n        self.name, self.score = name, score\n\ns1 = Student("Kiran", 92)\nprint(s1.name, s1.school)',
    expectedOutput: 'Kiran TypeNova Academy',
    lineByLine: ['Line 2: Shared school attr.', 'Line 3-4: Per-instance attrs.', 'Line 6-7: Prints Kiran TypeNova Academy.'],
    commonMistakes: ['Spelling _init_ with single underscore', 'Shared mutable class list'],
    exercises: [
      { level: 'Beginner', title: 'Two Car Objects', prompt: 'Create two distinct Car objects.', code: 'class Car:\n    def __init__(self, brand):\n        self.brand = brand\nprint(Car("Tata").brand, Car("Honda").brand)', expectedOutput: 'Tata Honda' },
      { level: 'Intermediate', title: 'Rectangle Area', prompt: 'Compute area via method.', code: 'class Rect:\n    def __init__(self, w, h):\n        self.w, self.h = w, h\n    def area(self):\n        return self.w * self.h\nprint(Rect(6, 5).area())', expectedOutput: '30' },
      { level: 'Advanced', title: 'Safe Instance List', prompt: 'Separate carts per object.', code: 'class Cart:\n    def __init__(self):\n        self.items = []\nc1, c2 = Cart(), Cart()\nc1.items.append("Book")\nprint(c1.items, c2.items)', expectedOutput: "['Book'] []" }
    ],
    quizQuestions: [
      { id: 'py_26_q1', type: 'output', question: 'What does a.kind, b.name print?', codeSnippet: 'class Tag:\n    kind = "label"\n    def __init__(self, name):\n        self.name = name\na, b = Tag("v1"), Tag("v2")\nprint(a.kind, b.name)', options: ['label v2', 'v1 v2', 'label label', 'Error'], correctIndex: 0, explanation: 'Shared kind + instance name.' },
      { id: 'py_26_q2', type: 'find_error', question: 'Why does _init_ fail to receive arguments?', options: ['Needs double underscores __init__', 'No strings', 'self last', 'Class parens'], correctIndex: 0, explanation: 'Must be __init__.' },
      { id: 'py_26_q3', type: 'concept', question: 'When does __init__ run?', options: ['Only manually', 'Automatically when instantiating an object', 'On import', 'On delete'], correctIndex: 1, explanation: 'Runs at object creation.' }
    ],
    codingChallenges: [
      { id: 'py_26_c1', type: 'fill_blank', title: 'Instantiate User', prompt: 'Create User object "Rohan".', starterCode: 'u = ___\nprint(u.name)', solutionCode: 'u = User("Rohan")\nprint(u.name)', acceptedPatterns: ['User("Rohan")', "User('Rohan')"], hint: 'Call User("Rohan").', expectedOutput: 'Rohan' },
      { id: 'py_26_c2', type: 'logic', title: 'Book Class', prompt: 'Write Book.__init__(self, title, author).', starterCode: 'class Book:\n    ', solutionCode: 'class Book:\n    def __init__(self, title, author):\n        self.title = title\n        self.author = author', acceptedPatterns: ['def __init__(self, title, author):', 'self.title = title', 'self.author = author'], hint: 'Assign self.title and self.author.', expectedOutput: 'Book initialized' }
    ]
  },
  {
    id: 'py_27_inheritance_polymorphism',
    order: 27,
    title: 'Inheritance and polymorphism',
    track: 'intermediate',
    difficulty: 'Intermediate',
    objectives: ['Inherit methods from parent class', 'Override methods and use super()'],
    whatItMeans: 'Inheritance lets child classes reuse parent code; polymorphism lets different classes share a method name.',
    whyUsed: 'Avoids repeating shared logic across specialized classes.',
    explanationEn: 'Write class Child(Parent): and call super().__init__(...) when extending parent state.',
    explanationHi: 'Inheritance me child class parent ke features leti hai. Polymorphism me ek hi method alag behavior deta hai.',
    syntaxRules: ['class Sub(Base):', 'super().__init__(...)', 'Same method interface across subclasses'],
    exampleCode: 'class Dog:\n    def speak(self): return "Woof!"\nclass Cat:\n    def speak(self): return "Meow!"\nfor pet in [Dog(), Cat()]:\n    print(pet.speak())',
    expectedOutput: 'Woof!\nMeow!',
    lineByLine: ['Line 1-4: Two classes sharing speak().', 'Line 5-6: Polymorphic loop calls speak().'],
    commonMistakes: ['Overriding __init__ without calling super().__init__()', 'Deep inheritance hierarchies'],
    exercises: [
      { level: 'Beginner', title: 'Override Method', prompt: 'Override greet() in subclass.', code: 'class Bot:\n    def greet(self): print("Beep")\nclass SmartBot(Bot):\n    def greet(self): print("Hello Human")\nSmartBot().greet()', expectedOutput: 'Hello Human' },
      { level: 'Intermediate', title: 'super().__init__', prompt: 'Extend Person constructor.', code: 'class Person:\n    def __init__(self, name): self.name = name\nclass Coder(Person):\n    def __init__(self, name, lang):\n        super().__init__(name)\n        self.lang = lang\nc = Coder("Dev", "Python")\nprint(c.name, c.lang)', expectedOutput: 'Dev Python' },
      { level: 'Advanced', title: 'Polymorphic Shapes', prompt: 'Call area() on different classes.', code: 'class Sq:\n    def __init__(self, s): self.s = s\n    def area(self): return self.s * self.s\nfor sh in [Sq(4)]:\n    print(sh.area())', expectedOutput: '16' }
    ],
    quizQuestions: [
      { id: 'py_27_q1', type: 'output', question: 'If Vehicle has wheels=2 and Bike(Vehicle): pass, what is Bike().wheels?', options: ['0', '2', 'None', 'Error'], correctIndex: 1, explanation: 'Inherited from Vehicle.' },
      { id: 'py_27_q2', type: 'find_error', question: 'Why does Sub().name raise AttributeError if Sub overrides __init__?', options: ['Did not call super().__init__()', 'Base needs attr', 'No init allowed', 'print error'], correctIndex: 0, explanation: 'Parent __init__ never ran.' },
      { id: 'py_27_q3', type: 'concept', question: 'What is polymorphism?', options: ['Private fields', 'Different classes implementing the same method interface differently', 'Deleting objects', 'Two imports'], correctIndex: 1, explanation: 'Shared interface, distinct implementations.' }
    ],
    codingChallenges: [
      { id: 'py_27_c1', type: 'fill_blank', title: 'Inherit Parent', prompt: 'Make Admin inherit from User.', starterCode: 'class Admin(___):\n    pass', solutionCode: 'class Admin(User):\n    pass', acceptedPatterns: ['class Admin(User):'], hint: 'Put User in parens.', expectedOutput: 'member' },
      { id: 'py_27_c2', type: 'logic', title: 'super() Init', prompt: 'Call super().__init__(uid) inside ProUser.', starterCode: 'class ProUser(BaseUser):\n    def __init__(self, uid, tier):\n        \n        self.tier = tier', solutionCode: 'class ProUser(BaseUser):\n    def __init__(self, uid, tier):\n        super().__init__(uid)\n        self.tier = tier', acceptedPatterns: ['super().__init__(uid)'], hint: 'super().__init__(uid).', expectedOutput: 'Sets uid and tier' }
    ]
  },
  {
    id: 'py_28_iterators_generators',
    order: 28,
    title: 'Iterators and generators',
    track: 'intermediate',
    difficulty: 'Intermediate',
    objectives: ['Use iter() and next()', 'Write memory-efficient generators with yield'],
    whatItMeans: 'An iterator yields one item at a time; a generator uses yield to produce values lazily on demand.',
    whyUsed: 'Processes large streams or ranges using minimal memory.',
    explanationEn: 'Replace return with yield inside a generator function.',
    explanationHi: 'Generator yield use karta hai taaki values demand par milein aur memory bache.',
    syntaxRules: ['yield pauses and emits value', 'next(gen) gets next item', '(x*x for x in range(5)) generator expr'],
    exampleCode: 'def count_up(limit):\n    n = 1\n    while n <= limit:\n        yield n\n        n += 1\nfor num in count_up(3):\n    print(num)',
    expectedOutput: '1\n2\n3',
    lineByLine: ['Line 1-5: Yields 1..3 lazily.', 'Line 6-7: Iterates generator.'],
    commonMistakes: ['Reusing an exhausted generator', 'Using return instead of yield'],
    exercises: [
      { level: 'Beginner', title: 'Manual next()', prompt: 'Advance an iterator twice.', code: 'it = iter(["A", "B"])\nprint(next(it))\nprint(next(it))', expectedOutput: 'A\nB' },
      { level: 'Intermediate', title: 'Even Generator', prompt: 'Yield evens up to max_val.', code: 'def evens(m):\n    for i in range(2, m + 1, 2):\n        yield i\nprint(list(evens(6)))', expectedOutput: '[2, 4, 6]' },
      { level: 'Advanced', title: 'Generator Expression', prompt: 'Lazy sum of squares.', code: 'print(sum(x * x for x in range(1, 5)))', expectedOutput: '30' }
    ],
    quizQuestions: [
      { id: 'py_28_q1', type: 'output', question: 'If gen yields 10 then 20, what is next(g), next(g)?', options: ['10 10', '10 20', '20 10', '[10, 20]'], correctIndex: 1, explanation: 'Resumes after first yield.' },
      { id: 'py_28_q2', type: 'find_error', question: 'Why does the second list(g) print []?', options: ['Generators are single-pass and exhausted after first run', 'list() clears', 'Brackets needed', 'No yield'], correctIndex: 0, explanation: 'Generators exhaust once consumed.' },
      { id: 'py_28_q3', type: 'concept', question: 'Which keyword creates a generator function?', options: ['emit', 'yield', 'stream', 'next'], correctIndex: 1, explanation: 'yield creates a generator.' }
    ],
    codingChallenges: [
      { id: 'py_28_c1', type: 'fill_blank', title: 'Yield Steps', prompt: 'Emit values lazily.', starterCode: 'def steps():\n    ___ "one"\n    ___ "two"', solutionCode: 'def steps():\n    yield "one"\n    yield "two"', acceptedPatterns: ['yield "one"', 'yield "two"'], hint: 'Use yield.', expectedOutput: "['one', 'two']" },
      { id: 'py_28_c2', type: 'logic', title: 'Triple Generator', prompt: 'Yield i * 3 for i in range(1, n + 1).', starterCode: 'def gen_triples(n):\n    ', solutionCode: 'def gen_triples(n):\n    for i in range(1, n + 1):\n        yield i * 3', acceptedPatterns: ['for i in range(1, n + 1):', 'yield i * 3'], hint: 'for loop + yield i * 3.', expectedOutput: '[3, 6, 9]' }
    ]
  },
  {
    id: 'py_29_numpy_intro',
    order: 29,
    title: 'NumPy introduction',
    track: 'data_science',
    difficulty: 'Intermediate',
    objectives: ['Import NumPy with standard np alias', 'Create 1D/2D ndarrays and inspect shape & dtype'],
    whatItMeans: 'NumPy provides fast, contiguous C-backed multidimensional arrays (ndarray) for numerical Python.',
    whyUsed: '10x–100x faster than Python lists for numerical data & ML pipelines.',
    explanationEn: 'Import numpy as np and wrap a list inside np.array([...]).',
    explanationHi: 'NumPy fast numerical arrays deta hai. Standard practice: import numpy as np.',
    syntaxRules: ['import numpy as np', 'arr = np.array([10, 20, 30])', 'arr.shape and arr.dtype'],
    exampleCode: 'import numpy as np\ntemps = np.array([28.5, 30.0, 27.4, 31.2])\nprint(temps)\nprint("Shape:", temps.shape, "Type:", temps.dtype)',
    expectedOutput: '[28.5 30.  27.4 31.2]\nShape: (4,) Type: float64',
    lineByLine: ['Line 1: Import as np.', 'Line 2: Create float64 ndarray.', 'Line 3-4: Inspect values, shape, dtype.'],
    commonMistakes: ['Passing np.array(1, 2, 3) instead of list np.array([1, 2, 3])', 'Mixing strings and ints in one ndarray'],
    exercises: [
      { level: 'Beginner', title: 'Create ndarray', prompt: 'Print 1D WPM array.', code: 'import numpy as np\nwpm = np.array([45, 52, 60])\nprint(wpm)', expectedOutput: '[45 52 60]' },
      { level: 'Intermediate', title: 'Zeros Matrix', prompt: 'Create 2x3 zeros and print shape.', code: 'import numpy as np\ngrid = np.zeros((2, 3))\nprint(grid.shape)', expectedOutput: '(2, 3)' },
      { level: 'Advanced', title: 'Arange Reshape', prompt: 'Reshape 0..5 into 2x3.', code: 'import numpy as np\nmat = np.arange(6).reshape(2, 3)\nprint(mat)', expectedOutput: '[[0 1 2]\n [3 4 5]]' }
    ],
    quizQuestions: [
      { id: 'py_29_q1', type: 'output', question: 'What is shape of [[1, 2, 3], [4, 5, 6]]?', options: ['(3, 2)', '(2, 3)', '(6,)', '[2, 3]'], correctIndex: 1, explanation: '2 rows, 3 columns -> (2, 3).' },
      { id: 'py_29_q2', type: 'find_error', question: 'Why does np.array(10, 20, 30) raise TypeError?', options: ['Must wrap values in a list: np.array([10, 20, 30])', 'Floats only', 'Uppercase NP', 'Too big'], correctIndex: 0, explanation: 'Takes one sequence.' },
      { id: 'py_29_q3', type: 'concept', question: 'What happens with np.array([1, 2, "3"])?', options: ['All elements upcast to strings', 'Mixed types kept', '"3" dropped', 'Auto-summed'], correctIndex: 0, explanation: 'ndarrays are homogeneous.' }
    ],
    codingChallenges: [
      { id: 'py_29_c1', type: 'fill_blank', title: 'NumPy Alias', prompt: 'Import numpy as np.', starterCode: 'import numpy ___ np\na = np.array([5, 10, 15])\nprint(a.size)', solutionCode: 'import numpy as np\na = np.array([5, 10, 15])\nprint(a.size)', acceptedPatterns: ['import numpy as np'], hint: 'Use as np.', expectedOutput: '3' },
      { id: 'py_29_c2', type: 'logic', title: 'Ones Vector', prompt: 'Create four 1s with np.ones(4) and print shape.', starterCode: 'import numpy as np\nones_arr = ', solutionCode: 'import numpy as np\nones_arr = np.ones(4)\nprint(ones_arr.shape)', acceptedPatterns: ['np.ones(4)', '.shape'], hint: 'np.ones(4) and ones_arr.shape.', expectedOutput: '(4,)' }
    ]
  },
  {
    id: 'py_30_numpy_operations',
    order: 30,
    title: 'NumPy arrays and operations',
    track: 'data_science',
    difficulty: 'Intermediate',
    objectives: ['Run vectorized element-wise arithmetic', 'Use boolean masks and mean()/sum() aggregations'],
    whatItMeans: 'Vectorized ops apply math across every array element at once without loops.',
    whyUsed: 'Transforms and filters thousands of numeric records in one readable line.',
    explanationEn: 'Use & and | with parentheses when combining boolean masks on NumPy arrays.',
    explanationHi: 'NumPy arrays par bina for loop ke math aur filtering ek sath lagti hai.',
    syntaxRules: ['scores + 5 broadcasts across elements', 'arr[arr >= 80] filters', 'arr.mean(), arr.sum(axis=0)'],
    exampleCode: 'import numpy as np\nscores = np.array([65, 82, 91, 74])\nboosted = scores + 5\nprint("Avg:", scores.mean(), "High:", boosted[boosted >= 85])',
    expectedOutput: 'Avg: 78.0 High: [87 96]',
    lineByLine: ['Line 2: Scores array.', 'Line 3: Broadcasts +5.', 'Line 4: Prints mean and filtered values >= 85.'],
    commonMistakes: ['Using Python and/or instead of &/| on arrays', 'Expecting list join on a + b'],
    exercises: [
      { level: 'Beginner', title: 'Vectorized Scale', prompt: 'Convert km to meters.', code: 'import numpy as np\nkm = np.array([1.5, 3.0, 5.0])\nprint(km * 1000)', expectedOutput: '[1500. 3000. 5000.]' },
      { level: 'Intermediate', title: 'Boolean Mask', prompt: 'Filter temps > 30.', code: 'import numpy as np\ntemps = np.array([28, 33, 29, 36])\nprint(temps[temps > 30])', expectedOutput: '[33 36]' },
      { level: 'Advanced', title: 'Axis Sum', prompt: 'Sum down columns via axis=0.', code: 'import numpy as np\nsales = np.array([[10, 20], [30, 40]])\nprint(sales.sum(), sales.sum(axis=0))', expectedOutput: '100 [40 60]' }
    ],
    quizQuestions: [
      { id: 'py_30_q1', type: 'output', question: 'What is np.array([2, 4]) + np.array([10, 20])?', options: ['[2, 4, 10, 20]', '[12, 24]', '[36]', 'TypeError'], correctIndex: 1, explanation: 'Element-wise addition.' },
      { id: 'py_30_q2', type: 'find_error', question: 'Why does a > 2 and a < 8 fail on ndarrays?', options: ['Needs bitwise & with parens: (a > 2) & (a < 8)', 'No < allowed', 'mask reserved', 'No parens'], correctIndex: 0, explanation: 'Use & on boolean arrays.' },
      { id: 'py_30_q3', type: 'concept', question: 'What does axis=0 sum in a 2D matrix?', options: ['Down each column', 'Across each row', 'Diagonal only', 'Average'], correctIndex: 0, explanation: 'axis=0 collapses rows per column.' }
    ],
    codingChallenges: [
      { id: 'py_30_c1', type: 'fill_blank', title: 'Array Mean', prompt: 'Compute mean of x.', starterCode: 'import numpy as np\nx = np.array([10, 20, 30])\nprint(x.___())', solutionCode: 'import numpy as np\nx = np.array([10, 20, 30])\nprint(x.mean())', acceptedPatterns: ['x.mean()'], hint: 'Use .mean().', expectedOutput: '20.0' },
      { id: 'py_30_c2', type: 'logic', title: 'Boolean Mask Filter', prompt: 'Filter nums >= 10.', starterCode: 'import numpy as np\nnums = np.array([4, 12, 8, 25])\nbig = ', solutionCode: 'import numpy as np\nnums = np.array([4, 12, 8, 25])\nbig = nums[nums >= 10]', acceptedPatterns: ['nums[nums >= 10]'], hint: 'nums[nums >= 10].', expectedOutput: '[12 25]' }
    ]
  },
  {
    id: 'py_31_pandas_series_dataframe',
    order: 31,
    title: 'Pandas Series and DataFrames',
    track: 'data_science',
    difficulty: 'Intermediate',
    objectives: ['Build labeled Series and 2D DataFrames', 'Inspect columns, shape, head(), and describe()'],
    whatItMeans: 'Pandas provides Series (1D labeled column) and DataFrame (2D spreadsheet table).',
    whyUsed: 'Powers real-world CSV, analytics, and ML data prep in Python.',
    explanationEn: 'Import pandas as pd and construct DataFrames from equal-length column dicts.',
    explanationHi: 'Pandas me Series ek labeled column aur DataFrame ek poori table hoti hai.',
    syntaxRules: ['import pandas as pd', 'pd.DataFrame({"col": [...]})', 'df.shape, df.describe(), df.head()'],
    exampleCode: 'import pandas as pd\ndf = pd.DataFrame({"student": ["Asha", "Kabir"], "wpm": [54, 68]})\nprint(df)\nprint("Avg:", df["wpm"].mean())',
    expectedOutput: '  student  wpm\n0    Asha   54\n1   Kabir   68\nAvg: 61.0',
    lineByLine: ['Line 1: Import pd.', 'Line 2: Create DataFrame.', 'Line 3-4: Print table & mean WPM.'],
    commonMistakes: ['Unequal column lengths', 'Lowercase Dataframe typo'],
    exercises: [
      { level: 'Beginner', title: 'Labeled Series', prompt: 'Create Pandas Series.', code: 'import pandas as pd\npop = pd.Series([12, 18], index=["Pune", "Delhi"])\nprint(pop["Delhi"])', expectedOutput: '18' },
      { level: 'Intermediate', title: 'DataFrame Shape', prompt: 'Build DataFrame and inspect columns.', code: 'import pandas as pd\ndf = pd.DataFrame({"name": ["Avi", "Om"], "score": [88, 79]})\nprint(df.shape, list(df.columns))', expectedOutput: "(2, 2) ['name', 'score']" },
      { level: 'Advanced', title: 'Derived Column', prompt: 'Add tax column.', code: 'import pandas as pd\ndf = pd.DataFrame({"item": ["Pen"], "price": [20]})\ndf["with_tax"] = df["price"] * 1.1\nprint(df)', expectedOutput: '  item  price  with_tax\n0  Pen     20      22.0' }
    ],
    quizQuestions: [
      { id: 'py_31_q1', type: 'output', question: 'What is df["wpm"].sum() for [50, 60]?', options: ['DataFrame', 'Series summing to 110', 'Set', 'Error'], correctIndex: 1, explanation: 'Column selection returns a Series.' },
      { id: 'py_31_q2', type: 'find_error', question: 'Why does {"a": [1, 2], "b": [3]} fail in pd.DataFrame?', options: ['Column lists must have equal length', 'Int keys', 'No lists in dict', 'Bad import'], correctIndex: 0, explanation: 'Columns must align in length.' },
      { id: 'py_31_q3', type: 'concept', question: 'Which method shows summary statistics?', options: ['df.summary()', 'df.describe()', 'df.stats()', 'df.overview()'], correctIndex: 1, explanation: 'df.describe().' }
    ],
    codingChallenges: [
      { id: 'py_31_c1', type: 'fill_blank', title: 'Build DataFrame', prompt: 'Construct DataFrame.', starterCode: 'import pandas as pd\ndf = pd.___({"city": ["Kochi", "Jaipur"], "temp": [31, 35]})', solutionCode: 'import pandas as pd\ndf = pd.DataFrame({"city": ["Kochi", "Jaipur"], "temp": [31, 35]})', acceptedPatterns: ['pd.DataFrame('], hint: 'CamelCase DataFrame.', expectedOutput: '2' },
      { id: 'py_31_c2', type: 'logic', title: 'Column Sum', prompt: 'Compute total of sales column in df.', starterCode: 'total = ', solutionCode: 'total = df["sales"].sum()', acceptedPatterns: ['df["sales"].sum()', "df['sales'].sum()"], hint: 'df["sales"].sum().', expectedOutput: '300' }
    ]
  },
  {
    id: 'py_32_data_filtering_selection',
    order: 32,
    title: 'Data filtering and selection',
    track: 'data_science',
    difficulty: 'Intermediate',
    objectives: ['Select rows and columns with .loc[] and .iloc[]', 'Filter DataFrame rows using conditions'],
    whatItMeans: '.loc[] selects by label while .iloc[] selects by integer position. Boolean masks filter matching rows.',
    whyUsed: 'Extracts top segments, regions, or thresholds from large datasets.',
    explanationEn: 'Use double brackets df[["a", "b"]] for multi-column slices and parentheses with & / |.',
    explanationHi: '.loc[] label se aur .iloc[] index number se select karta hai.',
    syntaxRules: ['df.loc[row_label, col_label]', 'df.iloc[row_pos, col_pos]', 'df[(df["a"] > 10) & (df["b"] == "Y")]'],
    exampleCode: 'import pandas as pd\ndf = pd.DataFrame({"user": ["Mia", "Leo", "Ria"], "wpm": [48, 72, 81], "track": ["Py", "Py", "Py"]})\nprint(df[df["wpm"] >= 70][["user", "wpm"]])',
    expectedOutput: '  user  wpm\n1  Leo   72\n2  Ria   81',
    lineByLine: ['Line 2: Sample table.', 'Line 3: Filters wpm >= 70 and slices two columns.'],
    commonMistakes: ['Missing parens around & conditions', 'Single brackets for multiple columns'],
    exercises: [
      { level: 'Beginner', title: 'Slice Columns', prompt: 'Select two columns.', code: 'import pandas as pd\ndf = pd.DataFrame({"a": [1, 2], "b": [3, 4], "c": [5, 6]})\nprint(df[["a", "c"]])', expectedOutput: '   a  c\n0  1  5\n1  2  6' },
      { level: 'Intermediate', title: 'loc vs iloc', prompt: 'Fetch label and integer cells.', code: 'import pandas as pd\ndf = pd.DataFrame({"name": ["Ava", "Ben"], "xp": [200, 350]})\nprint(df.loc[0, "name"], df.iloc[1, 1])', expectedOutput: 'Ava 350' },
      { level: 'Advanced', title: 'Sort Filtered', prompt: 'Filter IT and sort pay descending.', code: 'import pandas as pd\ndf = pd.DataFrame({"dept": ["IT", "HR", "IT"], "pay": [70, 55, 90]})\nprint(df[df["dept"] == "IT"].sort_values("pay", ascending=False))', expectedOutput: '  dept  pay\n2   IT   90\n0   IT   70' }
    ],
    quizQuestions: [
      { id: 'py_32_q1', type: 'output', question: 'What is df.iloc[1, 0] for lang=["Py","JS"]?', options: ['Py', 'JS', '1991', '1995'], correctIndex: 1, explanation: 'Row 1 col 0 is JS.' },
      { id: 'py_32_q2', type: 'find_error', question: 'Why does df["a", "b"] fail?', options: ['Requires double brackets df[["a", "b"]]', 'Use semicolons', 'One col only', 'Needs .loc'], correctIndex: 0, explanation: 'Pass column list inside outer brackets.' },
      { id: 'py_32_q3', type: 'concept', question: 'Which accessor uses 0-based integer positions?', options: ['.loc[]', '.iloc[]', '.pos[]', '.find[]'], correctIndex: 1, explanation: '.iloc[] is integer-location indexing.' }
    ],
    codingChallenges: [
      { id: 'py_32_c1', type: 'fill_blank', title: 'Price Filter', prompt: 'Keep rows where price < 100.', starterCode: 'cheap = df[df["price"] ___ 100]', solutionCode: 'cheap = df[df["price"] < 100]', acceptedPatterns: ['< 100'], hint: 'Use <.', expectedOutput: "['Pen']" },
      { id: 'py_32_c2', type: 'logic', title: 'loc Lookup', prompt: 'Extract row 0, "city" using df.loc.', starterCode: 'first_city = ', solutionCode: 'first_city = df.loc[0, "city"]', acceptedPatterns: ['df.loc[0, "city"]', "df.loc[0, 'city']"], hint: 'df.loc[0, "city"].', expectedOutput: 'Mumbai' }
    ]
  },
  {
    id: 'py_33_data_cleaning_analysis',
    order: 33,
    title: 'Data cleaning and basic analysis',
    track: 'data_science',
    difficulty: 'Intermediate',
    objectives: ['Handle missing values with isna(), fillna(), dropna()', 'Deduplicate and summarize with groupby()'],
    whatItMeans: 'Data cleaning fixes blanks (NaN) and duplicates before aggregating insights with groupby().',
    whyUsed: 'Ensures accurate averages and clean dashboards from messy real-world datasets.',
    explanationEn: 'Assign back results of fillna() and drop_duplicates() before summarizing via groupby().',
    explanationHi: 'Asli data me NaN aur duplicates hote hain. fillna(), dropna() aur groupby() se analysis hoti hai.',
    syntaxRules: ['df.dropna()', 'df["col"] = df["col"].fillna(val)', 'df.groupby("group")["metric"].mean()'],
    exampleCode: 'import pandas as pd\ndf = pd.DataFrame({"dept": ["AI", "AI", "Web"], "score": [90.0, None, 80.0]})\ndf["score"] = df["score"].fillna(df["score"].mean())\nprint(df.groupby("dept")["score"].mean())',
    expectedOutput: 'dept\nAI     87.5\nWeb    80.0',
    lineByLine: ['Line 2: Missing None in score.', 'Line 3: Imputes mean 85.0.', 'Line 4: Summarizes per dept.'],
    commonMistakes: ['Calling fillna() without saving returned DataFrame', 'Dropping whole rows unnecessarily'],
    exercises: [
      { level: 'Beginner', title: 'Fill Missing', prompt: 'Replace None with 0.', code: 'import pandas as pd\ns = pd.Series([10, None, 30])\nprint(s.fillna(0).tolist())', expectedOutput: '[10.0, 0.0, 30.0]' },
      { level: 'Intermediate', title: 'Deduplicate', prompt: 'Remove duplicate rows.', code: 'import pandas as pd\ndf = pd.DataFrame({"id": [1, 1, 2], "val": [50, 50, 70]})\nprint(len(df.drop_duplicates()))', expectedOutput: '2' },
      { level: 'Advanced', title: 'Group Sum', prompt: 'Compute revenue per category.', code: 'import pandas as pd\nsales = pd.DataFrame({"cat": ["Books", "Tech", "Books"], "amt": [15, 200, 25]})\nprint(sales.groupby("cat")["amt"].sum())', expectedOutput: 'cat\nBooks     40\nTech     200' }
    ],
    quizQuestions: [
      { id: 'py_33_q1', type: 'output', question: 'What is int(pd.Series([5, None, 15]).fillna(10).sum())?', options: ['20', '30', '15', 'NaN'], correctIndex: 1, explanation: '5 + 10 + 15 = 30.' },
      { id: 'py_33_q2', type: 'find_error', question: 'Why does df still have NaN after df.fillna(0)?', options: ['Must assign back: df = df.fillna(0)', '0 invalid', 'isna ignores None', 'Strings only'], correctIndex: 0, explanation: 'fillna() returns a new DataFrame by default.' },
      { id: 'py_33_q3', type: 'concept', question: 'Which method aggregates metrics per category?', options: ['df.merge()', 'df.groupby()', 'df.pivot_row()', 'df.concat()'], correctIndex: 1, explanation: 'groupby() splits and aggregates.' }
    ],
    codingChallenges: [
      { id: 'py_33_c1', type: 'fill_blank', title: 'Deduplicate', prompt: 'Remove duplicate rows.', starterCode: 'unique_df = df.___()', solutionCode: 'unique_df = df.drop_duplicates()', acceptedPatterns: ['df.drop_duplicates()'], hint: 'drop_duplicates().', expectedOutput: '2' },
      { id: 'py_33_c2', type: 'logic', title: 'Group Sum', prompt: 'Group df by "team" and sum "pts".', starterCode: 'totals = ', solutionCode: 'totals = df.groupby("team")["pts"].sum()', acceptedPatterns: ['df.groupby(', '["pts"].sum()'], hint: 'df.groupby("team")["pts"].sum().', expectedOutput: 'Blue: 7, Red: 10' }
    ]
  }
];

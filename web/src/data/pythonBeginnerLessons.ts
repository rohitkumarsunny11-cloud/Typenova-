import { PythonLesson } from '../types/typenova';

export const PYTHON_BEGINNER_LESSONS: PythonLesson[] = [
  {
    id: 'py_01_print_comments',
    order: 1,
    title: 'print() and comments',
    track: 'beginner',
    difficulty: 'Easy',
    objectives: ['Display text and numbers using print()', 'Write single-line comments using # to document code'],
    whatItMeans: 'print() sends text or values to the output console. Comments starting with # are notes for humans that Python ignores when running.',
    whyUsed: 'Every program needs a way to show results and explain intent cleanly to teammates or your future self.',
    explanationEn: 'Put text inside single or double quotes inside print(...). Start any comment with # and Python skips the rest of that line.',
    explanationHi: 'print() screen par output dikhata hai. # se shuru hone wali line comment hoti hai jise Python run nahi karta.',
    syntaxRules: ['print("Hello") requires parentheses ()', 'Text literals need matching quotes: \'...\' or "..."', '# starts a comment anywhere on a line'],
    exampleCode: '# Greet the learner\nprint("Welcome to TypeNova!")\nprint(2026)',
    expectedOutput: 'Welcome to TypeNova!\n2026',
    lineByLine: ['Line 1: # Greet the learner is ignored by Python.', 'Line 2: Prints the string Welcome to TypeNova!.', 'Line 3: Prints the integer 2026 without quotes.'],
    commonMistakes: ['Forgetting parentheses like print "Hi" (invalid in Python 3)', 'Mixing quote types like print("Hi\')'],
    exercises: [
      { level: 'Beginner', title: 'Basic Greeting', prompt: 'Type a comment and two print statements.', code: '# First Python line\nprint("Hello Python")\nprint(100)', expectedOutput: 'Hello Python\n100' },
      { level: 'Intermediate', title: 'Multiple Arguments', prompt: 'Pass comma-separated values and a separator to print().', code: '# Print joined items\nprint("Speed", 65, "WPM", sep="-")', expectedOutput: 'Speed-65-WPM' },
      { level: 'Advanced', title: 'Inline Formatting', prompt: 'Control line endings with end and inline comments.', code: '# Stay on one line\nprint("Type", end="")\nprint("Nova")  # Output joined', expectedOutput: 'TypeNova' }
    ],
    quizQuestions: [
      { id: 'py_01_q1', type: 'output', question: 'What does this code print?', codeSnippet: '# print("Hidden")\nprint("Visible")', options: ['Hidden\nVisible', 'Visible', 'Error', 'Nothing'], correctIndex: 1, explanation: 'Lines starting with # are comments, so only print("Visible") executes.' },
      { id: 'py_01_q2', type: 'find_error', question: 'Which line has a syntax error in Python 3?', codeSnippet: 'A: print("OK")\nB: print(42)\nC: print "Hello"', options: ['Line A', 'Line B', 'Line C', 'No error'], correctIndex: 2, explanation: 'Python 3 requires parentheses around print arguments.' },
      { id: 'py_01_q3', type: 'concept', question: 'What symbol starts a Python comment?', options: ['//', '/*', '#', '--'], correctIndex: 2, explanation: 'Python uses the hash symbol # for single-line comments.' }
    ],
    codingChallenges: [
      { id: 'py_01_c1', type: 'fill_blank', title: 'Print Rocket Status', prompt: 'Complete the statement to print: Launch Ready', starterCode: '____("Launch Ready")', solutionCode: 'print("Launch Ready")', acceptedPatterns: ['print("Launch Ready")', "print('Launch Ready')"], hint: 'Use the print function name.', expectedOutput: 'Launch Ready' },
      { id: 'py_01_c2', type: 'logic', title: 'Comment & Output', prompt: 'Write a comment and print the number 7.', starterCode: '# Show lucky number\n', solutionCode: '# Show lucky number\nprint(7)', acceptedPatterns: ['print(7)'], hint: 'Call print(7) on the second line.', expectedOutput: '7' }
    ]
  },
  {
    id: 'py_02_variables',
    order: 2,
    title: 'Variables',
    track: 'beginner',
    difficulty: 'Easy',
    objectives: ['Store and update values using variable names', 'Follow Python snake_case naming rules'],
    whatItMeans: 'A variable is a named label that points to a value in memory so you can reuse and update it.',
    whyUsed: 'Programs track changing values like scores, usernames, and timers using variables.',
    explanationEn: 'Assign values with a single = sign: score = 10. Names can use letters, numbers, and underscores, and cannot start with a digit.',
    explanationHi: 'Variable ek naam hai jo data ko store karta hai, jaise score = 10. Variable ka naam number se shuru nahi ho sakta.',
    syntaxRules: ['name = value assigns right side into left side', 'Use lowercase_with_underscores (snake_case)', 'Variable names are case-sensitive'],
    exampleCode: 'pilot = "Nova"\nwpm = 58\nwpm = wpm + 4\nprint(pilot, wpm)',
    expectedOutput: 'Nova 62',
    lineByLine: ['Line 1: Stores string "Nova" in pilot.', 'Line 2: Stores integer 58 in wpm.', 'Line 3: Updates wpm to 62.', 'Line 4: Prints Nova 62.'],
    commonMistakes: ['Starting a name with a number like 1st_place = 10', 'Using spaces inside names like user name = "Ali"'],
    exercises: [
      { level: 'Beginner', title: 'Assign & Print', prompt: 'Create two variables and display them.', code: 'level = 3\nrank = "Cadet"\nprint(rank, level)', expectedOutput: 'Cadet 3' },
      { level: 'Intermediate', title: 'Reassign Counter', prompt: 'Update a variable value using +=.', code: 'xp = 100\nxp += 50\nprint("XP:", xp)', expectedOutput: 'XP: 150' },
      { level: 'Advanced', title: 'Tuple Unpacking Swap', prompt: 'Swap two variables cleanly in one line.', code: 'a, b = 10, 25\na, b = b, a\nprint(a, b)', expectedOutput: '25 10' }
    ],
    quizQuestions: [
      { id: 'py_02_q1', type: 'output', question: 'What is printed?', codeSnippet: 'x = 5\nx = x + 3\nprint(x)', options: ['5', '3', '8', 'x + 3'], correctIndex: 2, explanation: 'x starts at 5 and is reassigned to 5 + 3 = 8.' },
      { id: 'py_02_q2', type: 'find_error', question: 'Which variable name is INVALID in Python?', options: ['user_age', '_score', '2nd_score', 'totalXp'], correctIndex: 2, explanation: 'Variable names cannot begin with a digit.' },
      { id: 'py_02_q3', type: 'concept', question: 'Which operator assigns a value to a variable?', options: ['==', '=', '=>', ':='], correctIndex: 1, explanation: 'Single = assigns a value; == compares equality.' }
    ],
    codingChallenges: [
      { id: 'py_02_c1', type: 'fill_blank', title: 'Store Speed', prompt: 'Create variable wpm equal to 70 and print it.', starterCode: '____ = 70\nprint(wpm)', solutionCode: 'wpm = 70\nprint(wpm)', acceptedPatterns: ['wpm = 70', 'wpm=70'], hint: 'Assign 70 to wpm.', expectedOutput: '70' },
      { id: 'py_02_c2', type: 'logic', title: 'Double Score', prompt: 'Set score = 15, double it, and print score.', starterCode: 'score = 15\n', solutionCode: 'score = 15\nscore = score * 2\nprint(score)', acceptedPatterns: ['score * 2', 'score *= 2'], hint: 'Multiply score by 2 and print(score).', expectedOutput: '30' }
    ]
  },
  {
    id: 'py_03_data_types',
    order: 3,
    title: 'Data types',
    track: 'beginner',
    difficulty: 'Easy',
    objectives: ['Distinguish int, float, str, and bool values', 'Inspect types at runtime using type()'],
    whatItMeans: 'Data types define what kind of value a variable holds: whole numbers (int), decimals (float), text (str), or True/False (bool).',
    whyUsed: 'Different operations behave differently on numbers versus text, so knowing types prevents subtle bugs.',
    explanationEn: 'Python sets the type automatically when you assign a value. Capitalize True and False for booleans.',
    explanationHi: 'Python me main data types int (number), float (decimal), str (text) aur bool (True/False) hote hain.',
    syntaxRules: ['int: 42, -7 | float: 98.5, 3.0', 'str: "Python" | bool: True or False', 'type(value) returns the class of value'],
    exampleCode: 'wpm = 64\nacc = 96.5\nactive = True\nprint(type(wpm), type(acc), type(active))',
    expectedOutput: "<class 'int'> <class 'float'> <class 'bool'>",
    lineByLine: ['Line 1: wpm is an int.', 'Line 2: acc is a float.', 'Line 3: active is a bool.', 'Line 4: Prints all three runtime types.'],
    commonMistakes: ['Writing true instead of True', 'Putting quotes around numbers like "42" when math is needed'],
    exercises: [
      { level: 'Beginner', title: 'Four Core Types', prompt: 'Define one variable of each basic type.', code: 'count = 10\nratio = 0.95\ntag = "py"\nok = True\nprint(count, ratio, tag, ok)', expectedOutput: '10 0.95 py True' },
      { level: 'Intermediate', title: 'Check Types', prompt: 'Print type() results for string and float.', code: 'text = "99"\nnum = 99.0\nprint(type(text), type(num))', expectedOutput: "<class 'str'> <class 'float'>" },
      { level: 'Advanced', title: 'isinstance Validation', prompt: 'Verify types safely with isinstance().', code: 'value = 45.5\nprint(isinstance(value, float), isinstance(value, int))', expectedOutput: 'True False' }
    ],
    quizQuestions: [
      { id: 'py_03_q1', type: 'output', question: 'What is type("12.5")?', options: ['float', 'int', 'str', 'bool'], correctIndex: 2, explanation: 'Anything wrapped in quotes is a string (str).' },
      { id: 'py_03_q2', type: 'find_error', question: 'Why does flag = true fail?', options: ['Needs quotes', 'Must be capitalized as True', 'Needs semicolon', 'true is reserved for loops'], correctIndex: 1, explanation: 'Python booleans are strictly True and False.' },
      { id: 'py_03_q3', type: 'concept', question: 'Which value is a float?', options: ['10', '"10.0"', '10.0', 'True'], correctIndex: 2, explanation: '10.0 has a decimal point and no quotes, making it a float.' }
    ],
    codingChallenges: [
      { id: 'py_03_c1', type: 'fill_blank', title: 'Boolean Flag', prompt: 'Set is_ready to boolean True and print it.', starterCode: 'is_ready = ____\nprint(is_ready)', solutionCode: 'is_ready = True\nprint(is_ready)', acceptedPatterns: ['is_ready = True', 'is_ready=True'], hint: 'Capitalize T in True.', expectedOutput: 'True' },
      { id: 'py_03_c2', type: 'logic', title: 'Inspect Decimal', prompt: 'Store 3.14 in pi and print type(pi).', starterCode: 'pi = 3.14\n', solutionCode: 'pi = 3.14\nprint(type(pi))', acceptedPatterns: ['print(type(pi))'], hint: 'Call print(type(pi)).', expectedOutput: "<class 'float'>" }
    ]
  },
  {
    id: 'py_04_type_casting',
    order: 4,
    title: 'Type casting',
    track: 'beginner',
    difficulty: 'Easy',
    objectives: ['Convert values between str, int, and float', 'Combine numbers with text cleanly'],
    whatItMeans: 'Type casting explicitly converts a value from one data type to another using functions like int(), float(), and str().',
    whyUsed: 'User input arrives as strings, so you cast it to numbers before doing math—or cast numbers to str for concatenation.',
    explanationEn: 'Use int("12") to get 12, float("3.5") to get 3.5, and str(99) to get "99".',
    explanationHi: 'Type casting ek data type ko dusre me badalta hai, jaise int("10") string ko integer banata hai.',
    syntaxRules: ['int(x) converts numeric strings or truncates floats', 'float(x) converts ints or numeric strings', 'str(x) converts any value to text'],
    exampleCode: 'raw = "40"\nbonus = int(raw) + 15\nprint("Score: " + str(bonus))',
    expectedOutput: 'Score: 55',
    lineByLine: ['Line 1: raw is the text "40".', 'Line 2: int(raw) turns "40" into 40.', 'Line 3: str(bonus) allows string concatenation.'],
    commonMistakes: ['Calling int("3.14") directly raises ValueError', 'Concatenating str + int without str()'],
    exercises: [
      { level: 'Beginner', title: 'String to Int', prompt: 'Convert two numeric strings and add them.', code: 'a = int("12")\nb = int("8")\nprint(a + b)', expectedOutput: '20' },
      { level: 'Intermediate', title: 'Int to Float & Str', prompt: 'Cast between float, int, and str.', code: 'score = float("89.7")\nwhole = int(score)\nprint("Whole: " + str(whole))', expectedOutput: 'Whole: 89' },
      { level: 'Advanced', title: 'Mixed Precision', prompt: 'Compute average from string inputs.', code: 'n1, n2 = float("10.5"), int("5")\nprint(round((n1 + n2) / 2, 2))', expectedOutput: '7.75' }
    ],
    quizQuestions: [
      { id: 'py_04_q1', type: 'output', question: 'What does int(7.9) return?', options: ['8', '7', '7.9', 'Error'], correctIndex: 1, explanation: 'int() truncates toward zero, dropping .9 to return 7.' },
      { id: 'py_04_q2', type: 'find_error', question: 'Which expression causes TypeError?', options: ['"XP: " + str(50)', '"XP: " + 50', 'int("50") + 10', 'float(5)'], correctIndex: 1, explanation: 'Python does not implicitly concatenate a str and an int with +.' },
      { id: 'py_04_q3', type: 'concept', question: 'What does bool(0) evaluate to?', options: ['True', 'False', '0', 'Error'], correctIndex: 1, explanation: 'Zero casts to False in Python.' }
    ],
    codingChallenges: [
      { id: 'py_04_c1', type: 'fill_blank', title: 'Cast Before Add', prompt: 'Convert text "25" to int and add 5.', starterCode: 'total = ____("25") + 5\nprint(total)', solutionCode: 'total = int("25") + 5\nprint(total)', acceptedPatterns: ['int("25")', "int('25')"], hint: 'Use int() around "25".', expectedOutput: '30' },
      { id: 'py_04_c2', type: 'logic', title: 'Label + Number', prompt: 'Convert rank = 1 to string and print "#1".', starterCode: 'rank = 1\n', solutionCode: 'rank = 1\nprint("#" + str(rank))', acceptedPatterns: ['str(rank)'], hint: 'Wrap rank inside str(rank).', expectedOutput: '#1' }
    ]
  },
  {
    id: 'py_05_input_output',
    order: 5,
    title: 'input() and output',
    track: 'beginner',
    difficulty: 'Easy',
    objectives: ['Read text input with input() prompts', 'Format output cleanly using f-strings'],
    whatItMeans: 'input() pauses for keyboard text and returns a string. f-strings (f"...") embed variables right inside braces {}.',
    whyUsed: 'Interactive apps take user choices and print clear, formatted messages.',
    explanationEn: 'Always remember input() returns a str. Prefix a string with f to insert {variable} expressions cleanly.',
    explanationHi: 'input() user se text leta hai aur hamesha string return karta hai. f-string (f"Hi {name}") output ko clean format karta hai.',
    syntaxRules: ['name = input("Prompt: ")', 'Always cast numeric input: int(input(...))', 'f"Speed: {wpm} WPM" formats inline values'],
    exampleCode: 'user = "Aarav"\nwpm = 72\nprint(f"Pilot {user} reached {wpm} WPM!")',
    expectedOutput: 'Pilot Aarav reached 72 WPM!',
    lineByLine: ['Line 1: Sets username.', 'Line 2: Sets numeric speed.', 'Line 3: f-string injects both variables into one string.'],
    commonMistakes: ['Forgetting the f prefix before quotes in f-strings', 'Trying math directly on input() without int() or float()'],
    exercises: [
      { level: 'Beginner', title: 'f-String Greeting', prompt: 'Print a formatted welcome message.', code: 'name = "Mia"\nprint(f"Welcome, {name}!")', expectedOutput: 'Welcome, Mia!' },
      { level: 'Intermediate', title: 'Simulated Input Parse', prompt: 'Parse a user entry and compute next level.', code: 'raw = "4"  # from input()\nlvl = int(raw) + 1\nprint(f"Next level: {lvl}")', expectedOutput: 'Next level: 5' },
      { level: 'Advanced', title: 'Precision Format Spec', prompt: 'Format accuracy to 1 decimal place.', code: 'acc = 94.678\nprint(f"Accuracy: {acc:.1f}%")', expectedOutput: 'Accuracy: 94.7%' }
    ],
    quizQuestions: [
      { id: 'py_05_q1', type: 'output', question: 'What type does input("Age: ") ALWAYS return?', options: ['int', 'float', 'str', 'bool'], correctIndex: 2, explanation: 'input() always returns a string (str).' },
      { id: 'py_05_q2', type: 'output', question: 'What does print("Hi {name}") output when name = "Sam"?', options: ['Hi Sam', 'Hi {name}', 'Error', 'Sam'], correctIndex: 1, explanation: 'Without the leading f, {name} is literal text.' },
      { id: 'py_05_q3', type: 'concept', question: 'How do you read an integer from input()?', options: ['input.int()', 'int(input())', 'read_int()', 'str(input())'], correctIndex: 1, explanation: 'Wrap input() inside int().' }
    ],
    codingChallenges: [
      { id: 'py_05_c1', type: 'fill_blank', title: 'f-String Output', prompt: 'Fill the prefix to print: Level 9', starterCode: 'lvl = 9\nprint(__"Level {lvl}")', solutionCode: 'lvl = 9\nprint(f"Level {lvl}")', acceptedPatterns: ['f"Level {lvl}"', "f'Level {lvl}'"], hint: 'Put f immediately before the opening quote.', expectedOutput: 'Level 9' },
      { id: 'py_05_c2', type: 'logic', title: 'Formatted Summary', prompt: 'Use an f-string with mode = "Python" to print: Mode: Python', starterCode: 'mode = "Python"\n', solutionCode: 'mode = "Python"\nprint(f"Mode: {mode}")', acceptedPatterns: ['print(f"Mode: {mode}")', "print(f'Mode: {mode}')"], hint: 'Use print(f"Mode: {mode}").', expectedOutput: 'Mode: Python' }
    ]
  },
  {
    id: 'py_06_arithmetic_ops',
    order: 6,
    title: 'Arithmetic operators',
    track: 'beginner',
    difficulty: 'Easy',
    objectives: ['Use +, -, *, /, //, %, and ** operators', 'Understand floor division // vs true division /'],
    whatItMeans: 'Arithmetic operators perform math on numbers, including integer division (//), remainders (%), and exponents (**).',
    whyUsed: 'Games, WPM calculators, and financial tools rely on accurate math operators.',
    explanationEn: '/ always gives a float, // drops the fractional part, % gives remainder, and ** raises power.',
    explanationHi: '/ float division deta hai, // whole number division, % remainder aur ** power nikalta hai.',
    syntaxRules: ['a / b returns float | a // b returns floor integer', 'a % b returns remainder', 'a ** b computes a raised to power b'],
    exampleCode: 'chars = 250\nwords = chars // 5\nrem = 17 % 5\npower = 2 ** 4\nprint(words, rem, power)',
    expectedOutput: '50 2 16',
    lineByLine: ['Line 1: Total chars typed.', 'Line 2: 5-char word count using //.', 'Line 3: Remainder of 17/5 is 2.', 'Line 4: 2 to the 4th power is 16.'],
    commonMistakes: ['Using ^ for exponents (use **)', 'Dividing by zero raises ZeroDivisionError'],
    exercises: [
      { level: 'Beginner', title: 'Basic Math', prompt: 'Compute sum, product, and difference.', code: 'x, y = 12, 4\nprint(x + y, x - y, x * y)', expectedOutput: '16 8 48' },
      { level: 'Intermediate', title: 'Division & Modulo', prompt: 'Compare /, //, and %.', code: 'print(9 / 2, 9 // 2, 9 % 2)', expectedOutput: '4.5 4 1' },
      { level: 'Advanced', title: 'Minutes & Seconds', prompt: 'Split 135 seconds into minutes and leftover seconds.', code: 'total = 135\nmins = total // 60\nsecs = total % 60\nprint(f"{mins}m {secs}s")', expectedOutput: '2m 15s' }
    ],
    quizQuestions: [
      { id: 'py_06_q1', type: 'output', question: 'What does 11 // 3 output?', options: ['3.66', '3', '2', '4'], correctIndex: 1, explanation: 'Floor division // drops the remainder and returns 3.' },
      { id: 'py_06_q2', type: 'output', question: 'What is 3 ** 2?', options: ['6', '9', '5', '1'], correctIndex: 1, explanation: '3 squared equals 9.' },
      { id: 'py_06_q3', type: 'concept', question: 'Which operator checks evenness via n ___ 2 == 0?', options: ['/', '//', '%', '**'], correctIndex: 2, explanation: 'Modulo % gives the remainder.' }
    ],
    codingChallenges: [
      { id: 'py_06_c1', type: 'fill_blank', title: 'Cube Value', prompt: 'Compute 4 cubed using the exponent operator.', starterCode: 'res = 4 ____ 3\nprint(res)', solutionCode: 'res = 4 ** 3\nprint(res)', acceptedPatterns: ['4 ** 3', '4**3'], hint: 'Use ** for exponents.', expectedOutput: '64' },
      { id: 'py_06_c2', type: 'logic', title: 'Remainder Check', prompt: 'Print the remainder of 23 divided by 5.', starterCode: '# Print remainder\n', solutionCode: '# Print remainder\nprint(23 % 5)', acceptedPatterns: ['23 % 5', '23%5'], hint: 'Use 23 % 5 inside print().', expectedOutput: '3' }
    ]
  },
  {
    id: 'py_07_comparison_logical',
    order: 7,
    title: 'Comparison and logical operators',
    track: 'beginner',
    difficulty: 'Easy',
    objectives: ['Compare values with ==, !=, >, <, >=, <=', 'Combine conditions using and, or, and not'],
    whatItMeans: 'Comparison operators test relationships and return True or False. Logical operators combine boolean tests.',
    whyUsed: 'Decisions like unlocking certificates rely on comparisons and logical operators.',
    explanationEn: 'Use == to test equality (not =). Python also lets you chain comparisons like 10 <= x <= 20.',
    explanationHi: '== barabar check karta hai, != alag hone ko. and dono conditions sach hone par True deta hai.',
    syntaxRules: ['== equal | != not equal | >= greater or equal', 'A and B is True only if both are True', 'not A flips True to False'],
    exampleCode: 'acc = 94\nwpm = 48\neligible = acc >= 90 and wpm >= 40\nprint(eligible, not False)',
    expectedOutput: 'True True',
    lineByLine: ['Line 1-2: Test scores.', 'Line 3: Both conditions True -> True.', 'Line 4: not False is True.'],
    commonMistakes: ['Using && or || instead of and / or', 'Writing = instead of == inside a condition'],
    exercises: [
      { level: 'Beginner', title: 'Equality & Inequality', prompt: 'Test numeric comparisons.', code: 'a, b = 10, 20\nprint(a == b, a != b, a < b)', expectedOutput: 'False True True' },
      { level: 'Intermediate', title: 'Logical Gate', prompt: 'Combine two checks using and / or.', code: 'has_key = True\nis_admin = False\nprint(has_key and is_admin, has_key or is_admin)', expectedOutput: 'False True' },
      { level: 'Advanced', title: 'Chained Range', prompt: 'Use chained comparison for a valid percentage.', code: 'score = 88\nprint(0 <= score <= 100 and score != 0)', expectedOutput: 'True' }
    ],
    quizQuestions: [
      { id: 'py_07_q1', type: 'output', question: 'What does (5 > 3) and (2 > 8) return?', options: ['True', 'False', 'None', 'Error'], correctIndex: 1, explanation: 'and requires both sides to be True.' },
      { id: 'py_07_q2', type: 'find_error', question: 'Which syntax is INVALID in Python?', options: ['a and b', 'a or b', 'a && b', 'not a'], correctIndex: 2, explanation: 'Python uses words and, or, not.' },
      { id: 'py_07_q3', type: 'concept', question: 'What does != test?', options: ['Assignment', 'Not equal', 'Floor division', 'Identity'], correctIndex: 1, explanation: '!= returns True when values differ.' }
    ],
    codingChallenges: [
      { id: 'py_07_c1', type: 'fill_blank', title: 'Check Both True', prompt: 'Fill the operator so passed is True only when both pass.', starterCode: 'passed = (wpm >= 30) ____ (acc >= 90)', solutionCode: 'passed = (wpm >= 30) and (acc >= 90)', acceptedPatterns: ['and'], hint: 'Use logical AND.', expectedOutput: 'True' },
      { id: 'py_07_c2', type: 'logic', title: 'Range Test', prompt: 'Check if x = 15 is > 10 and != 20, then print result.', starterCode: 'x = 15\n', solutionCode: 'x = 15\nprint(x > 10 and x != 20)', acceptedPatterns: ['x > 10 and x != 20'], hint: 'Combine x > 10 and x != 20.', expectedOutput: 'True' }
    ]
  },
  {
    id: 'py_08_if_elif_else',
    order: 8,
    title: 'if, elif and else',
    track: 'beginner',
    difficulty: 'Easy',
    objectives: ['Branch execution based on conditions', 'Indent code blocks consistently with 4 spaces'],
    whatItMeans: 'if, elif, and else let your program pick different code paths depending on which condition is True first.',
    whyUsed: 'Assigning grades, checking passwords, or reacting to game HP require conditional branching.',
    explanationEn: 'End every if, elif, and else header with a colon (:), and indent the body by 4 spaces.',
    explanationHi: 'if-elif-else se program decision leta hai. Har condition ke baad colon (:) aur 4 spaces indentation zaroori hai.',
    syntaxRules: ['if condition:', '    indented_block (4 spaces)', 'elif other_condition: / else:'],
    exampleCode: 'wpm = 62\nif wpm >= 70:\n    print("Pro")\nelif wpm >= 45:\n    print("Fast")\nelse:\n    print("Steady")',
    expectedOutput: 'Fast',
    lineByLine: ['Line 1: wpm is 62.', 'Line 2-3: 62 >= 70 is False.', 'Line 4-5: 62 >= 45 is True, prints Fast.'],
    commonMistakes: ['Forgetting the colon :', 'Missing 4-space indentation under if'],
    exercises: [
      { level: 'Beginner', title: 'Pass or Retry', prompt: 'Type an if-else accuracy check.', code: 'acc = 92\nif acc >= 90:\n    print("Pass")\nelse:\n    print("Retry")', expectedOutput: 'Pass' },
      { level: 'Intermediate', title: 'Tier Classifier', prompt: 'Classify rank using if, elif, else.', code: 'score = 84\nif score >= 90:\n    tier = "Gold"\nelif score >= 75:\n    tier = "Silver"\nelse:\n    tier = "Bronze"\nprint(tier)', expectedOutput: 'Silver' },
      { level: 'Advanced', title: 'Nested Guard', prompt: 'Check active status before validating score.', code: 'active = True\npts = 120\nif active and pts > 100:\n    print("Bonus Unlocked")\nelse:\n    print("Keep Going")', expectedOutput: 'Bonus Unlocked' }
    ],
    quizQuestions: [
      { id: 'py_08_q1', type: 'output', question: 'What is printed?', codeSnippet: 'x = 10\nif x > 5:\n    print("A")\nelif x > 2:\n    print("B")', options: ['A', 'B', 'A\nB', 'Nothing'], correctIndex: 0, explanation: 'Once if matches, elif is skipped.' },
      { id: 'py_08_q2', type: 'find_error', question: 'What is missing from: if score >= 50', options: ['Parentheses', 'A trailing colon :', 'Semicolon ;', 'then keyword'], correctIndex: 1, explanation: 'Headers must end with a colon :' },
      { id: 'py_08_q3', type: 'concept', question: 'How does Python define an if block?', options: ['Curly braces {}', 'begin/end', 'Consistent indentation', 'Square brackets []'], correctIndex: 2, explanation: 'Python uses whitespace indentation.' }
    ],
    codingChallenges: [
      { id: 'py_08_c1', type: 'fill_blank', title: 'Else-If Branch', prompt: 'Complete the second condition keyword.', starterCode: 'if x > 10:\n    print("High")\n____ x == 10:\n    print("Exact")', solutionCode: 'if x > 10:\n    print("High")\nelif x == 10:\n    print("Exact")', acceptedPatterns: ['elif'], hint: 'Four letters: elif.', expectedOutput: 'Exact' },
      { id: 'py_08_c2', type: 'logic', title: 'Even Checker', prompt: 'Given n = 8, print "Even" if n % 2 == 0 else "Odd".', starterCode: 'n = 8\n', solutionCode: 'n = 8\nif n % 2 == 0:\n    print("Even")\nelse:\n    print("Odd")', acceptedPatterns: ['if n % 2 == 0:', 'print("Even")'], hint: 'Check n % 2 == 0.', expectedOutput: 'Even' }
    ]
  },
  {
    id: 'py_09_for_loops',
    order: 9,
    title: 'for loops',
    track: 'beginner',
    difficulty: 'Easy',
    objectives: ['Iterate over ranges, strings, and lists using for', 'Use range(start, stop, step) accurately'],
    whatItMeans: 'A for loop repeats a block of code once for each item in a sequence such as a list, string, or range().',
    whyUsed: 'Automating repetitive tasks takes just a couple lines.',
    explanationEn: 'range(5) generates 0, 1, 2, 3, 4 (stopping BEFORE 5). Remember the colon and 4-space indentation.',
    explanationHi: 'for loop kisi list, string ya range ke har item par chalta hai. range(5) 0 se 4 tak numbers deta hai.',
    syntaxRules: ['for item in sequence:', 'range(n) produces 0 .. n-1', 'range(start, stop, step) excludes stop'],
    exampleCode: 'total = 0\nfor n in range(1, 5):\n    total += n\nprint(total)',
    expectedOutput: '10',
    lineByLine: ['Line 1: Initialize total.', 'Line 2: n iterates 1..4.', 'Line 3: Adds n into total.', 'Line 4: Prints 10.'],
    commonMistakes: ['Expecting range(1, 5) to include 5', 'Putting print() inside loop when final sum was desired'],
    exercises: [
      { level: 'Beginner', title: 'Count Up', prompt: 'Loop from 0 to 2 and print each value.', code: 'for i in range(3):\n    print(i)', expectedOutput: '0\n1\n2' },
      { level: 'Intermediate', title: 'Loop Over Characters', prompt: 'Uppercase each letter in a word.', code: 'word = "nova"\nfor ch in word:\n    print(ch.upper(), end=" ")', expectedOutput: 'N O V A ' },
      { level: 'Advanced', title: 'Enumerate Index', prompt: 'Loop with both index and item via enumerate().', code: 'modes = ["Speed", "Word"]\nfor idx, m in enumerate(modes, start=1):\n    print(f"{idx}. {m}")', expectedOutput: '1. Speed\n2. Word' }
    ],
    quizQuestions: [
      { id: 'py_09_q1', type: 'output', question: 'How many times does for i in range(4): run?', options: ['3', '4', '5', '0'], correctIndex: 1, explanation: 'range(4) yields 0, 1, 2, 3.' },
      { id: 'py_09_q2', type: 'output', question: 'What does list(range(2, 8, 2)) produce?', options: ['[2, 4, 6, 8]', '[2, 4, 6]', '[2, 3, 4, 5, 6, 7]', '[4, 6, 8]'], correctIndex: 1, explanation: 'Stops before 8: [2, 4, 6].' },
      { id: 'py_09_q3', type: 'concept', question: 'Which built-in gives both index and value while looping?', options: ['index()', 'enumerate()', 'zip()', 'count()'], correctIndex: 1, explanation: 'enumerate() yields (index, element) pairs.' }
    ],
    codingChallenges: [
      { id: 'py_09_c1', type: 'fill_blank', title: 'Range Header', prompt: 'Loop over numbers 1, 2, 3.', starterCode: 'for n in ____(1, 4):\n    print(n)', solutionCode: 'for n in range(1, 4):\n    print(n)', acceptedPatterns: ['range(1, 4)', 'range(1,4)'], hint: 'Use range(1, 4).', expectedOutput: '1\n2\n3' },
      { id: 'py_09_c2', type: 'logic', title: 'Sum List', prompt: 'Use a for loop to sum nums = [2, 4, 6] into s and print s.', starterCode: 'nums = [2, 4, 6]\ns = 0\n', solutionCode: 'nums = [2, 4, 6]\ns = 0\nfor n in nums:\n    s += n\nprint(s)', acceptedPatterns: ['for ', 's += ', 's = s + '], hint: 'Loop over nums and add to s.', expectedOutput: '12' }
    ]
  },
  {
    id: 'py_10_while_loops',
    order: 10,
    title: 'while loops',
    track: 'beginner',
    difficulty: 'Easy',
    objectives: ['Repeat code while a condition remains True', 'Update loop variables to avoid infinite loops'],
    whatItMeans: 'A while loop keeps running as long as its condition evaluates to True.',
    whyUsed: 'Ideal for countdowns or game loops when iteration count is dynamic.',
    explanationEn: 'Make sure something inside the loop changes so the condition eventually becomes False.',
    explanationHi: 'while loop tab tak chalta hai jab tak condition True rahe. Variable update zaroori hai.',
    syntaxRules: ['while condition:', '    update_state()', 'Ensure the condition can become False'],
    exampleCode: 'timer = 3\nwhile timer > 0:\n    print(timer)\n    timer -= 1\nprint("Go!")',
    expectedOutput: '3\n2\n1\nGo!',
    lineByLine: ['Line 1: Start timer at 3.', 'Line 2: Continue while > 0.', 'Line 3-4: Print and decrement.', 'Line 5: Runs after loop ends.'],
    commonMistakes: ['Forgetting timer -= 1 causes an infinite loop', 'Off-by-one errors with > vs >='],
    exercises: [
      { level: 'Beginner', title: 'Simple Counter', prompt: 'Print 1, 2, 3 using a while loop.', code: 'n = 1\nwhile n <= 3:\n    print(n)\n    n += 1', expectedOutput: '1\n2\n3' },
      { level: 'Intermediate', title: 'Double Until Limit', prompt: 'Double x while it is under 20.', code: 'x = 2\nwhile x < 20:\n    x *= 2\nprint(x)', expectedOutput: '32' },
      { level: 'Advanced', title: 'Digits Sum', prompt: 'Sum digits of 427 with // and %.', code: 'num = 427\ntotal = 0\nwhile num > 0:\n    total += num % 10\n    num //= 10\nprint(total)', expectedOutput: '13' }
    ],
    quizQuestions: [
      { id: 'py_10_q1', type: 'output', question: 'What does this print?', codeSnippet: 'i = 4\nwhile i > 2:\n    print(i)\n    i -= 1', options: ['4\n3\n2', '4\n3', '3\n2', 'Infinite loop'], correctIndex: 1, explanation: 'Runs for i=4 and i=3.' },
      { id: 'py_10_q2', type: 'find_error', question: 'What happens if you omit n += 1 inside while n < 5:?', options: ['SyntaxError', 'Prints 1 once', 'Infinite loop printing 1', 'Prints 5'], correctIndex: 2, explanation: 'n stays 1 forever.' },
      { id: 'py_10_q3', type: 'concept', question: 'When is while preferred over for?', options: ['Iterating a known list', 'Repeating until a dynamic condition changes', 'Formatting strings', 'Importing modules'], correctIndex: 1, explanation: 'while fits dynamic conditions.' }
    ],
    codingChallenges: [
      { id: 'py_10_c1', type: 'fill_blank', title: 'Stop Condition', prompt: 'Finish the while header.', starterCode: 'count = 3\n____ count > 0:\n    count -= 1', solutionCode: 'count = 3\nwhile count > 0:\n    count -= 1', acceptedPatterns: ['while'], hint: 'Use while.', expectedOutput: '' },
      { id: 'py_10_c2', type: 'logic', title: 'Countdown', prompt: 'Start c = 2, loop while c > 0, print c and decrement c.', starterCode: 'c = 2\n', solutionCode: 'c = 2\nwhile c > 0:\n    print(c)\n    c -= 1', acceptedPatterns: ['while c > 0', 'c -= 1', 'c = c - 1'], hint: 'Decrement c inside loop.', expectedOutput: '2\n1' }
    ]
  },
  {
    id: 'py_11_break_continue_pass',
    order: 11,
    title: 'break, continue and pass',
    track: 'beginner',
    difficulty: 'Easy',
    objectives: ['Exit a loop early with break', 'Skip one iteration with continue and stub with pass'],
    whatItMeans: 'break exits the nearest loop immediately, continue jumps to the next iteration, and pass is a no-op placeholder.',
    whyUsed: 'Lets you stop searching once found, ignore invalid items, or draft empty blocks cleanly.',
    explanationEn: 'Use break to stop early, continue to skip the rest of the current cycle, and pass where Python expects an indented block.',
    explanationHi: 'break loop rokta hai, continue current step skip karta hai, aur pass khali block placeholder hai.',
    syntaxRules: ['break exits the loop immediately', 'continue skips remaining lines in current turn', 'pass does nothing without syntax error'],
    exampleCode: 'for n in range(1, 6):\n    if n == 2:\n        continue\n    if n == 5:\n        break\n    print(n)',
    expectedOutput: '1\n3\n4',
    lineByLine: ['Line 1: Loops 1..5.', 'Line 2-3: Skips 2.', 'Line 4-5: Stops at 5.', 'Line 6: Prints 1, 3, 4.'],
    commonMistakes: ['Confusing continue with break', 'Leaving empty if body without pass'],
    exercises: [
      { level: 'Beginner', title: 'Early Exit', prompt: 'Stop loop when target is found.', code: 'for x in [3, 7, 9, 12]:\n    if x == 9:\n        break\n    print(x)', expectedOutput: '3\n7' },
      { level: 'Intermediate', title: 'Skip Negatives', prompt: 'Use continue to sum only positives.', code: 'total = 0\nfor v in [5, -2, 8, -1]:\n    if v < 0:\n        continue\n    total += v\nprint(total)', expectedOutput: '13' },
      { level: 'Advanced', title: 'Placeholder Stub', prompt: 'Use pass inside a pending branch.', code: 'for ch in "ab":\n    if ch == "a":\n        pass\n    else:\n        print(ch)', expectedOutput: 'b' }
    ],
    quizQuestions: [
      { id: 'py_11_q1', type: 'output', question: 'What prints?', codeSnippet: 'for i in range(4):\n    if i == 2:\n        break\n    print(i)', options: ['0\n1', '0\n1\n3', '0\n1\n2', '2'], correctIndex: 0, explanation: 'break stops at i==2.' },
      { id: 'py_11_q2', type: 'concept', question: 'Which keyword skips only the current iteration?', options: ['break', 'pass', 'continue', 'skip'], correctIndex: 2, explanation: 'continue skips to the next turn.' },
      { id: 'py_11_q3', type: 'find_error', question: 'How do you make an intentionally empty function valid?', codeSnippet: 'def todo():\n    ____', options: ['break', 'continue', 'pass', 'empty'], correctIndex: 2, explanation: 'pass satisfies indentation.' }
    ],
    codingChallenges: [
      { id: 'py_11_c1', type: 'fill_blank', title: 'Skip Zero', prompt: 'Skip iteration when n == 0.', starterCode: 'for n in [1, 0, 2]:\n    if n == 0:\n        ____\n    print(n)', solutionCode: 'for n in [1, 0, 2]:\n    if n == 0:\n        continue\n    print(n)', acceptedPatterns: ['continue'], hint: 'Use continue.', expectedOutput: '1\n2' },
      { id: 'py_11_c2', type: 'logic', title: 'Stop At 4', prompt: 'Loop range(1, 10) and break if i == 4, printing before break.', starterCode: 'for i in range(1, 10):\n', solutionCode: 'for i in range(1, 10):\n    if i == 4:\n        break\n    print(i)', acceptedPatterns: ['break'], hint: 'if i == 4: break before print(i).', expectedOutput: '1\n2\n3' }
    ]
  },
  {
    id: 'py_12_strings',
    order: 12,
    title: 'Strings and string methods',
    track: 'beginner',
    difficulty: 'Easy',
    objectives: ['Index and slice strings with [start:stop]', 'Transform strings with strip(), lower(), upper(), split(), and replace()'],
    whatItMeans: 'A string (str) is an immutable sequence of characters with built-in formatting and search methods.',
    whyUsed: 'Cleaning user input, parsing CSV rows, and checking typed answers rely on string methods.',
    explanationEn: 'Because strings are immutable, methods like .upper() return a new string rather than modifying in place.',
    explanationHi: 'String immutable hota hai. strip(), lower(), split() nayi string return karte hain.',
    syntaxRules: ['s[0] is first char | s[-1] is last char', 's[start:stop] slices characters', 's.strip(), s.lower(), s.split(",")'],
    exampleCode: 'msg = "  TypeNova Python  "\nclean = msg.strip().upper()\nprint(clean[:8], len(clean))',
    expectedOutput: 'TYPENOVA 15',
    lineByLine: ['Line 1: String with outer spaces.', 'Line 2: strip() + upper().', 'Line 3: Slices 8 chars and prints length 15.'],
    commonMistakes: ['Trying s[0] = "X" (TypeError)', 'Forgetting to assign s.replace(...)'],
    exercises: [
      { level: 'Beginner', title: 'Slice & Case', prompt: 'Extract substring and lowercase.', code: 'word = "Python3"\nprint(word[:6].lower())', expectedOutput: 'python' },
      { level: 'Intermediate', title: 'Split & Join', prompt: 'Split words and rejoin with dashes.', code: 'tags = "fast clean python".split()\nprint("-".join(tags))', expectedOutput: 'fast-clean-python' },
      { level: 'Advanced', title: 'Palindrome Check', prompt: 'Reverse string with [::-1].', code: 's = "level"\nprint(s == s[::-1])', expectedOutput: 'True' }
    ],
    quizQuestions: [
      { id: 'py_12_q1', type: 'output', question: 'What does "nova"[1:3] evaluate to?', options: ['"no"', '"ov"', '"ova"', '"nv"'], correctIndex: 1, explanation: 'Indices 1 and 2 give "ov".' },
      { id: 'py_12_q2', type: 'find_error', question: 'What happens with s = "abc"; s[0] = "z"?', options: ['"zbc"', 'TypeError because strings are immutable', '"z"', 'Ignored'], correctIndex: 1, explanation: 'Strings are immutable.' },
      { id: 'py_12_q3', type: 'concept', question: 'Which method removes leading and trailing spaces?', options: ['trim()', 'clean()', 'strip()', 'cut()'], correctIndex: 2, explanation: 'Python uses .strip().' }
    ],
    codingChallenges: [
      { id: 'py_12_c1', type: 'fill_blank', title: 'Reverse Slice', prompt: 'Reverse text using slice notation.', starterCode: 'text = "code"\nprint(text[____])', solutionCode: 'text = "code"\nprint(text[::-1])', acceptedPatterns: ['::-1'], hint: 'Step by -1.', expectedOutput: 'edoc' },
      { id: 'py_12_c2', type: 'logic', title: 'Split Words', prompt: 'Split s = "a,b,c" by comma and print list.', starterCode: 's = "a,b,c"\n', solutionCode: 's = "a,b,c"\nprint(s.split(","))', acceptedPatterns: ['split(",")', "split(',')"], hint: 'Use s.split(",").', expectedOutput: "['a', 'b', 'c']" }
    ]
  },
  {
    id: 'py_13_lists',
    order: 13,
    title: 'Lists and list methods',
    track: 'beginner',
    difficulty: 'Easy',
    objectives: ['Create ordered, mutable lists with []', 'Use append(), pop(), sort(), and slicing'],
    whatItMeans: 'A list is an ordered, changeable collection of items written inside square brackets [].',
    whyUsed: 'Storing test scores, to-do tasks, or high-score tables dynamically.',
    explanationEn: 'Lists grow with .append(item), shrink with .pop(), and support 0 or -1 indexing.',
    explanationHi: 'List square brackets [] me banti hai. append() naya item jodta hai aur sort() order karta hai.',
    syntaxRules: ['items = [10, 20, 30]', 'items.append(40) mutates in place', 'len(items) gives element count'],
    exampleCode: 'scores = [45, 70]\nscores.append(62)\nscores.sort()\nprint(scores, scores[-1])',
    expectedOutput: '[45, 62, 70] 70',
    lineByLine: ['Line 1: Create list.', 'Line 2: Append 62.', 'Line 3: Sort in place.', 'Line 4: Print list and last item.'],
    commonMistakes: ['Writing x = scores.sort() (returns None)', 'Out-of-range IndexError'],
    exercises: [
      { level: 'Beginner', title: 'Append & Read', prompt: 'Add an item and print list length.', code: 'tasks = ["type", "quiz"]\ntasks.append("run")\nprint(len(tasks), tasks[0])', expectedOutput: '3 type' },
      { level: 'Intermediate', title: 'Pop & Remove', prompt: 'Remove items cleanly from a list.', code: 'nums = [10, 20, 30]\nlast = nums.pop()\nnums.remove(10)\nprint(nums, last)', expectedOutput: '[20] 30' },
      { level: 'Advanced', title: 'Sorted Copy', prompt: 'Sort descending without mutating original.', code: 'raw = [52, 81, 64]\ntop = sorted(raw, reverse=True)\nprint(top, raw)', expectedOutput: '[81, 64, 52] [52, 81, 64]' }
    ],
    quizQuestions: [
      { id: 'py_13_q1', type: 'output', question: 'What does x = [3, 1].sort(); print(x) print?', options: ['[1, 3]', '[3, 1]', 'None', 'Error'], correctIndex: 2, explanation: 'list.sort() returns None.' },
      { id: 'py_13_q2', type: 'output', question: 'What is [10, 20, 30][-1]?', options: ['10', '20', '30', 'IndexError'], correctIndex: 2, explanation: '-1 accesses the final element.' },
      { id: 'py_13_q3', type: 'concept', question: 'Which method adds one element to the end?', options: ['add()', 'push()', 'append()', 'insertLast()'], correctIndex: 2, explanation: 'Lists use .append().' }
    ],
    codingChallenges: [
      { id: 'py_13_c1', type: 'fill_blank', title: 'Append Element', prompt: 'Add 99 to the end of vals.', starterCode: 'vals = [10, 20]\nvals.____(99)\nprint(vals)', solutionCode: 'vals = [10, 20]\nvals.append(99)\nprint(vals)', acceptedPatterns: ['append(99)'], hint: 'Use append.', expectedOutput: '[10, 20, 99]' },
      { id: 'py_13_c2', type: 'logic', title: 'Top Score', prompt: 'Given nums = [40, 85, 60], print max(nums).', starterCode: 'nums = [40, 85, 60]\n', solutionCode: 'nums = [40, 85, 60]\nprint(max(nums))', acceptedPatterns: ['max(nums)', 'sorted(nums)'], hint: 'Use max(nums).', expectedOutput: '85' }
    ]
  },
  {
    id: 'py_14_tuples',
    order: 14,
    title: 'Tuples',
    track: 'beginner',
    difficulty: 'Easy',
    objectives: ['Create immutable tuples with parentheses ()', 'Unpack tuple values into multiple variables'],
    whatItMeans: 'A tuple is an ordered, unchangeable (immutable) sequence of items.',
    whyUsed: 'Great for fixed records like coordinates or returning multiple values.',
    explanationEn: 'For a 1-element tuple, always include a trailing comma: (5,).',
    explanationHi: 'Tuple banne ke baad change nahi hota. 1 item tuple me comma zaroori hai: (5,).',
    syntaxRules: ['point = (10, 20)', 'single = (42,) needs trailing comma', 'x, y = point unpacks values'],
    exampleCode: 'coord = (12, 34)\nx, y = coord\nprint(x + y, len(coord))',
    expectedOutput: '46 2',
    lineByLine: ['Line 1: 2-item tuple.', 'Line 2: Unpack x and y.', 'Line 3: Print sum and length.'],
    commonMistakes: ['Writing (5) instead of (5,)', 'Trying coord[0] = 99 (TypeError)'],
    exercises: [
      { level: 'Beginner', title: 'Create & Index', prompt: 'Create RGB tuple and print green.', code: 'rgb = (0, 240, 255)\nprint(rgb[1])', expectedOutput: '240' },
      { level: 'Intermediate', title: 'Single Item Tuple', prompt: 'Verify trailing comma creates a tuple.', code: 'solo = (99,)\nprint(type(solo), solo[0])', expectedOutput: "<class 'tuple'> 99" },
      { level: 'Advanced', title: 'Unpack Record', prompt: 'Unpack nested data cleanly.', code: 'record = ("Ada", 95, 80)\nname, acc, wpm = record\nprint(f"{name}: {wpm} WPM ({acc}%)")', expectedOutput: 'Ada: 80 WPM (95%)' }
    ],
    quizQuestions: [
      { id: 'py_14_q1', type: 'output', question: 'What is type((42)) without a comma?', options: ['tuple', 'int', 'list', 'str'], correctIndex: 1, explanation: 'Without comma, (42) is just an int.' },
      { id: 'py_14_q2', type: 'find_error', question: 'Why does t = (1, 2); t.append(3) fail?', options: ['SyntaxError', 'Tuples are immutable and have no append()', 'Wrong type 3', 'Needs braces'], correctIndex: 1, explanation: 'Tuples are immutable.' },
      { id: 'py_14_q3', type: 'concept', question: 'When is a tuple a better fit than a list?', options: ['In-place sorting', 'Fixed data that should not change', 'Key-value pairs', 'Removing duplicates'], correctIndex: 1, explanation: 'Tuples protect fixed structures.' }
    ],
    codingChallenges: [
      { id: 'py_14_c1', type: 'fill_blank', title: 'Single Tuple', prompt: 'Fix single so it is a tuple of one number.', starterCode: 'single = (7____)\nprint(type(single))', solutionCode: 'single = (7,)\nprint(type(single))', acceptedPatterns: ['(7,)', '7,'], hint: 'Add comma after 7.', expectedOutput: "<class 'tuple'>" },
      { id: 'py_14_c2', type: 'logic', title: 'Unpack Pair', prompt: 'Unpack pair = (3, 9) into a, b and print a * b.', starterCode: 'pair = (3, 9)\n', solutionCode: 'pair = (3, 9)\na, b = pair\nprint(a * b)', acceptedPatterns: ['= pair', 'pair[0]'], hint: 'a, b = pair then print(a * b).', expectedOutput: '27' }
    ]
  },
  {
    id: 'py_15_sets',
    order: 15,
    title: 'Sets',
    track: 'beginner',
    difficulty: 'Easy',
    objectives: ['Store unique unordered elements in a set', 'Perform union, intersection, and membership checks'],
    whatItMeans: 'A set is an unordered collection of strictly unique elements written with {} or set().',
    whyUsed: 'Instantly removes duplicates and tests membership in O(1) time.',
    explanationEn: 'Use set() for an empty set because {} creates an empty dict!',
    explanationHi: 'Set me sirf unique items rehte hain. Khali set ke liye set() use karein, {} nahi.',
    syntaxRules: ['tags = {"py", "ml"}', 'empty = set() (never {})', 'a | b union, a & b intersection'],
    exampleCode: 'keys = {"a", "s", "a", "d"}\nkeys.add("f")\nprint(len(keys), "f" in keys)',
    expectedOutput: '4 True',
    lineByLine: ['Line 1: Deduplicates "a".', 'Line 2: Adds "f".', 'Line 3: Prints 4 and True.'],
    commonMistakes: ['Using {} expecting an empty set', 'Indexing s[0]'],
    exercises: [
      { level: 'Beginner', title: 'Deduplicate List', prompt: 'Convert a list with duplicates into unique items.', code: 'raw = [1, 2, 2, 3, 1]\nunique = set(raw)\nprint(sorted(unique))', expectedOutput: '[1, 2, 3]' },
      { level: 'Intermediate', title: 'Set Operations', prompt: 'Find shared and combined skills.', code: 'a = {"py", "sql"}\nb = {"sql", "js"}\nprint(a & b, len(a | b))', expectedOutput: "{'sql'} 3" },
      { level: 'Advanced', title: 'Difference Filter', prompt: 'Find topics not yet completed.', code: 'all_ids = {1, 2, 3, 4}\ndone = {1, 3}\nprint(sorted(all_ids - done))', expectedOutput: '[2, 4]' }
    ],
    quizQuestions: [
      { id: 'py_15_q1', type: 'output', question: 'What is len({1, 1, 2, 3, 3})?', options: ['5', '3', '2', 'Error'], correctIndex: 1, explanation: 'Sets deduplicate elements automatically.' },
      { id: 'py_15_q2', type: 'find_error', question: 'What does x = {} create?', options: ['Empty set', 'Empty dict', 'Empty tuple', 'SyntaxError'], correctIndex: 1, explanation: '{} creates an empty dict.' },
      { id: 'py_15_q3', type: 'concept', question: 'Which operator gives intersection of two sets?', options: ['+', '&', '//', '*'], correctIndex: 1, explanation: 'a & b computes intersection.' }
    ],
    codingChallenges: [
      { id: 'py_15_c1', type: 'fill_blank', title: 'Empty Set', prompt: 'Initialize an empty set cleanly.', starterCode: 'seen = ____\nseen.add("py")\nprint(len(seen))', solutionCode: 'seen = set()\nseen.add("py")\nprint(len(seen))', acceptedPatterns: ['set()'], hint: 'Call set().', expectedOutput: '1' },
      { id: 'py_15_c2', type: 'logic', title: 'Common Items', prompt: 'Print the intersection of {1, 2, 3} and {2, 3, 4}.', starterCode: 'a, b = {1, 2, 3}, {2, 3, 4}\n', solutionCode: 'a, b = {1, 2, 3}, {2, 3, 4}\nprint(a & b)', acceptedPatterns: ['a & b', 'a.intersection(b)'], hint: 'Use a & b.', expectedOutput: '{2, 3}' }
    ]
  },
  {
    id: 'py_16_dictionaries',
    order: 16,
    title: 'Dictionaries',
    track: 'beginner',
    difficulty: 'Easy',
    objectives: ['Store key-value pairs with {}', 'Read safely with .get() and loop over .items()'],
    whatItMeans: 'A dictionary (dict) maps unique keys to values for fast lookup by name.',
    whyUsed: 'User profiles, JSON responses, and settings maps are modeled as dicts.',
    explanationEn: 'Use d[key] = value to insert/update, and d.get(key, default) to avoid KeyError.',
    explanationHi: 'Dictionary key-value pairs store karti hai. Safe lookup ke liye .get() use karein.',
    syntaxRules: ['user = {"name": "Nova", "xp": 120}', 'user.get("streak", 0) avoids KeyError', 'for k, v in user.items(): loops pairs'],
    exampleCode: 'stats = {"wpm": 60, "acc": 95}\nstats["wpm"] = 68\nprint(stats.get("streak", 0), stats["wpm"])',
    expectedOutput: '0 68',
    lineByLine: ['Line 1: Create dict.', 'Line 2: Update wpm.', 'Line 3: Safe fallback 0 + updated wpm 68.'],
    commonMistakes: ['Direct d["missing"] causes KeyError', 'Using mutable lists as keys'],
    exercises: [
      { level: 'Beginner', title: 'Create & Update', prompt: 'Add a key and print dictionary values.', code: 'pilot = {"name": "Zed"}\npilot["level"] = 4\nprint(pilot["name"], pilot["level"])', expectedOutput: 'Zed 4' },
      { level: 'Intermediate', title: 'Safe .get() Lookup', prompt: 'Read an optional key with a fallback.', code: 'cfg = {"theme": "dark"}\nprint(cfg.get("sound", True))', expectedOutput: 'True' },
      { level: 'Advanced', title: 'Word Frequency Counter', prompt: 'Count words in a list using a dict.', code: 'words = ["py", "go", "py"]\ncounts = {}\nfor w in words:\n    counts[w] = counts.get(w, 0) + 1\nprint(counts["py"])', expectedOutput: '2' }
    ],
    quizQuestions: [
      { id: 'py_16_q1', type: 'output', question: 'What does {"a": 1}.get("b", 9) return?', options: ['None', 'KeyError', '9', '1'], correctIndex: 2, explanation: 'Returns fallback 9.' },
      { id: 'py_16_q2', type: 'find_error', question: 'What happens on d = {"k": 1}; print(d["x"])?', options: ['None', '0', 'Raises KeyError', 'Adds "x"'], correctIndex: 2, explanation: 'Missing bracket lookup raises KeyError.' },
      { id: 'py_16_q3', type: 'concept', question: 'Which method iterates over both keys and values?', options: ['.keys()', '.values()', '.items()', '.entries()'], correctIndex: 2, explanation: '.items() yields (key, value) tuples.' }
    ],
    codingChallenges: [
      { id: 'py_16_c1', type: 'fill_blank', title: 'Safe Default Lookup', prompt: 'Return 0 if "bonus" is not in scores.', starterCode: 'scores = {"wpm": 50}\nprint(scores.____("bonus", 0))', solutionCode: 'scores = {"wpm": 50}\nprint(scores.get("bonus", 0))', acceptedPatterns: ['get("bonus", 0)', "get('bonus', 0)"], hint: 'Use .get().', expectedOutput: '0' },
      { id: 'py_16_c2', type: 'logic', title: 'Update Dict', prompt: 'Set d["lang"] = "Python" and print d["lang"].', starterCode: 'd = {}\n', solutionCode: 'd = {}\nd["lang"] = "Python"\nprint(d["lang"])', acceptedPatterns: ['d["lang"] = "Python"', "d['lang'] = 'Python'"], hint: 'Assign d["lang"] = "Python".', expectedOutput: 'Python' }
    ]
  }
];

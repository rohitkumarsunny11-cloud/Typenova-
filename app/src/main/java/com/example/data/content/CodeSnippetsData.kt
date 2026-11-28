package com.example.data.content

import com.example.model.CodeLanguage
import com.example.model.CodeSnippet
import com.example.model.Difficulty

object CodeSnippetsData {

    val snippets: List<CodeSnippet> = listOf(
        // Python
        CodeSnippet(
            id = "py_beg_1",
            title = "WPM Calculator Function",
            language = CodeLanguage.PYTHON,
            level = Difficulty.EASY,
            code = "def calc_wpm(chars, seconds):\n    minutes = seconds / 60\n    return round((chars / 5) / minutes)"
        ),
        CodeSnippet(
            id = "py_adv_1",
            title = "Async Stream Filter",
            language = CodeLanguage.PYTHON,
            level = Difficulty.HARD,
            code = "def filter_scores(records, min_acc=90.0):\n    valid = [r for r in records if r['accuracy'] >= min_acc]\n    return sorted(valid, key=lambda item: item['wpm'], reverse=True)"
        ),
        // JavaScript
        CodeSnippet(
            id = "js_beg_1",
            title = "Combo Multiplier Helper",
            language = CodeLanguage.JAVASCRIPT,
            level = Difficulty.EASY,
            code = "function getMultiplier(streak) {\n  if (streak >= 10) return 3;\n  return streak >= 5 ? 2 : 1;\n}"
        ),
        CodeSnippet(
            id = "js_adv_1",
            title = "Debounced Input Dispatcher",
            language = CodeLanguage.JAVASCRIPT,
            level = Difficulty.HARD,
            code = "const trackBurst = (events) => {\n  return events.reduce((acc, ev) => {\n    return ev.valid ? acc + ev.points : acc;\n  }, 0);\n};"
        ),
        // HTML
        CodeSnippet(
            id = "html_beg_1",
            title = "Arcade Status Header",
            language = CodeLanguage.HTML,
            level = Difficulty.EASY,
            code = "<header class=\"hud-bar\">\n  <h1>TypeNova</h1>\n  <span id=\"wpm-readout\">0 WPM</span>\n</header>"
        ),
        CodeSnippet(
            id = "html_adv_1",
            title = "Accessible Progress Card",
            language = CodeLanguage.HTML,
            level = Difficulty.HARD,
            code = "<section aria-label=\"Daily Goal\">\n  <progress value=\"75\" max=\"100\"></progress>\n  <button type=\"button\">Launch Drill</button>\n</section>"
        ),
        // CSS
        CodeSnippet(
            id = "css_beg_1",
            title = "Neon Glow Keycap",
            language = CodeLanguage.CSS,
            level = Difficulty.EASY,
            code = ".keycap {\n  border: 1px solid #00f0ff;\n  border-radius: 8px;\n  color: #f1f5f9;\n}"
        ),
        CodeSnippet(
            id = "css_adv_1",
            title = "Responsive Arena Grid",
            language = CodeLanguage.CSS,
            level = Difficulty.HARD,
            code = ".arena-grid {\n  display: grid;\n  grid-template-columns: repeat(auto-fit, minmax(240px, 1fr));\n  gap: 16px;\n}"
        ),
        // Java
        CodeSnippet(
            id = "java_beg_1",
            title = "Player Score Record",
            language = CodeLanguage.JAVA,
            level = Difficulty.EASY,
            code = "public int computeXp(int wpm, double acc) {\n    int bonus = acc >= 95.0 ? 25 : 10;\n    return wpm + bonus;\n}"
        ),
        CodeSnippet(
            id = "java_adv_1",
            title = "Safe Queue Poll",
            language = CodeLanguage.JAVA,
            level = Difficulty.HARD,
            code = "public Optional<String> nextWord(Queue<String> queue) {\n    if (queue == null || queue.isEmpty()) return Optional.empty();\n    return Optional.of(queue.poll().trim());\n}"
        )
    )

    fun findSnippet(language: CodeLanguage, level: Difficulty): CodeSnippet {
        return snippets.firstOrNull { it.language == language && it.level == level }
            ?: snippets.first { it.language == language }
    }
}

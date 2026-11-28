package com.example.python.engine

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import com.example.engine.CharStatus
import com.example.engine.PassageTypingState
import com.example.ui.theme.TypeNovaColors

enum class PythonTokenKind {
    KEYWORD,
    BUILTIN,
    STRING,
    COMMENT,
    NUMBER,
    OPERATOR,
    DEFAULT
}

object PythonSyntaxHighlighter {

    private val keywords = setOf(
        "def", "class", "if", "elif", "else", "for", "while", "break", "continue",
        "pass", "return", "import", "from", "as", "try", "except", "finally",
        "raise", "with", "lambda", "yield", "in", "not", "and", "or", "is",
        "True", "False", "None", "del", "global", "nonlocal", "assert"
    )

    private val builtins = setOf(
        "print", "input", "len", "range", "int", "float", "str", "bool",
        "list", "tuple", "set", "dict", "map", "filter", "sum", "min", "max",
        "abs", "round", "sorted", "enumerate", "zip", "open", "type", "super",
        "iter", "next", "np", "pd"
    )

    fun tokenizePerChar(code: String): List<PythonTokenKind> {
        val kinds = MutableList(code.length) { PythonTokenKind.DEFAULT }
        var i = 0
        val n = code.length

        while (i < n) {
            val ch = code[i]
            when {
                // Comment to end of line
                ch == '#' -> {
                    val start = i
                    while (i < n && code[i] != '\n') i++
                    for (k in start until i) kinds[k] = PythonTokenKind.COMMENT
                }
                // f-string prefix
                (ch == 'f' || ch == 'r') && i + 1 < n && (code[i + 1] == '"' || code[i + 1] == '\'') -> {
                    val quote = code[i + 1]
                    val start = i
                    i += 2
                    while (i < n && code[i] != quote && code[i] != '\n') {
                        if (code[i] == '\\' && i + 1 < n) i += 2 else i++
                    }
                    if (i < n && code[i] == quote) i++
                    for (k in start until i) kinds[k] = PythonTokenKind.STRING
                }
                // String literal
                ch == '"' || ch == '\'' -> {
                    val quote = ch
                    val start = i
                    i++
                    while (i < n && code[i] != quote && code[i] != '\n') {
                        if (code[i] == '\\' && i + 1 < n) i += 2 else i++
                    }
                    if (i < n && code[i] == quote) i++
                    for (k in start until i) kinds[k] = PythonTokenKind.STRING
                }
                // Numbers
                ch.isDigit() -> {
                    val start = i
                    while (i < n && (code[i].isDigit() || code[i] == '.')) i++
                    for (k in start until i) kinds[k] = PythonTokenKind.NUMBER
                }
                // Identifiers / keywords / builtins
                ch.isLetter() || ch == '_' -> {
                    val start = i
                    while (i < n && (code[i].isLetterOrDigit() || code[i] == '_')) i++
                    val word = code.substring(start, i)
                    val kind = when {
                        word in keywords -> PythonTokenKind.KEYWORD
                        word in builtins -> PythonTokenKind.BUILTIN
                        else -> PythonTokenKind.DEFAULT
                    }
                    for (k in start until i) kinds[k] = kind
                }
                // Operators & delimiters
                ch in "+-*/%=<>!&|:()[]{},." -> {
                    kinds[i] = PythonTokenKind.OPERATOR
                    i++
                }
                else -> i++
            }
        }
        return kinds
    }

    fun highlightCode(code: String, nova: TypeNovaColors): AnnotatedString {
        val tokenKinds = tokenizePerChar(code)
        return buildAnnotatedString {
            code.forEachIndexed { idx, ch ->
                val color = colorForKind(tokenKinds[idx], nova)
                val weight = if (tokenKinds[idx] == PythonTokenKind.KEYWORD) FontWeight.SemiBold else FontWeight.Normal
                withStyle(SpanStyle(color = color, fontWeight = weight)) {
                    append(ch)
                }
            }
        }
    }

    fun highlightTypingOverlay(
        session: PassageTypingState,
        nova: TypeNovaColors,
        showIndentGuides: Boolean = true
    ): AnnotatedString {
        val code = session.targetText
        val tokenKinds = tokenizePerChar(code)
        val lineLeadingIndices = computeLeadingSpaceIndices(code)

        return buildAnnotatedString {
            code.forEachIndexed { idx, ch ->
                val status = session.statuses.getOrElse(idx) { CharStatus.UNTYPED }
                val isCursor = idx == session.cursorIndex && !session.finished
                val isLeadingIndent = idx in lineLeadingIndices

                val displayChar = when {
                    ch == '\n' -> "↵\n"
                    showIndentGuides && ch == ' ' && (isLeadingIndent || isCursor) -> "·"
                    else -> ch.toString()
                }

                val style = when {
                    isCursor -> SpanStyle(
                        color = nova.neonCyan,
                        background = nova.cursorBg,
                        fontWeight = FontWeight.Bold,
                        textDecoration = TextDecoration.Underline
                    )
                    status == CharStatus.CORRECT -> SpanStyle(
                        color = nova.success,
                        fontWeight = if (tokenKinds[idx] == PythonTokenKind.KEYWORD) FontWeight.SemiBold else FontWeight.Normal
                    )
                    status == CharStatus.INCORRECT -> SpanStyle(
                        color = nova.danger,
                        background = nova.danger.copy(alpha = 0.25f),
                        fontWeight = FontWeight.Bold
                    )
                    else -> SpanStyle(
                        color = colorForKind(tokenKinds[idx], nova, muted = true)
                    )
                }
                withStyle(style) { append(displayChar) }
            }
        }
    }

    private fun computeLeadingSpaceIndices(code: String): Set<Int> {
        val set = mutableSetOf<Int>()
        var atLineStart = true
        code.forEachIndexed { idx, ch ->
            when {
                ch == '\n' -> atLineStart = true
                atLineStart && ch == ' ' -> set.add(idx)
                else -> atLineStart = false
            }
        }
        return set
    }

    private fun colorForKind(kind: PythonTokenKind, nova: TypeNovaColors, muted: Boolean = false): Color {
        val base = when (kind) {
            PythonTokenKind.KEYWORD -> nova.electricPurple
            PythonTokenKind.BUILTIN -> nova.neonCyan
            PythonTokenKind.STRING -> nova.warning
            PythonTokenKind.COMMENT -> nova.textMuted
            PythonTokenKind.NUMBER -> Color(0xFF38BDF8)
            PythonTokenKind.OPERATOR -> nova.electricBlue
            PythonTokenKind.DEFAULT -> if (nova.isDark) Color(0xFFE2E8F0) else Color(0xFF1E293B)
        }
        return if (muted) base.copy(alpha = 0.62f) else base
    }
}

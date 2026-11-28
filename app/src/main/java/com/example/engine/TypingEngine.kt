package com.example.engine

import kotlin.math.max
import kotlin.math.roundToInt

enum class CharStatus {
    UNTYPED,
    CORRECT,
    INCORRECT
}

object TypingMetricsCalculator {
    const val FORMULA_SUMMARY =
        "Gross WPM = (Correct Characters / 5) / Elapsed Minutes\n" +
        "Accuracy = (Correct Keystrokes / Total Attempted Keystrokes) × 100\n" +
        "Net WPM = max(0, Gross WPM − Uncorrected Errors / Elapsed Minutes)"

    fun computeGrossWpm(correctChars: Int, elapsedMillis: Long): Int {
        if (correctChars <= 0 || elapsedMillis <= 0L) return 0
        val minutes = max(elapsedMillis / 60_000.0, 1.0 / 60.0)
        return ((correctChars / 5.0) / minutes).roundToInt().coerceAtLeast(0)
    }

    fun computeNetWpm(correctChars: Int, uncorrectedErrors: Int, elapsedMillis: Long): Int {
        if (elapsedMillis <= 0L) return 0
        val minutes = max(elapsedMillis / 60_000.0, 1.0 / 60.0)
        val gross = (correctChars / 5.0) / minutes
        val penalty = uncorrectedErrors / minutes
        return max(0.0, gross - penalty).roundToInt()
    }

    fun computeAccuracy(correctKeystrokes: Int, totalKeystrokes: Int): Double {
        if (totalKeystrokes <= 0) return 100.0
        return ((correctKeystrokes.toDouble() / totalKeystrokes.toDouble()) * 100.0)
            .coerceIn(0.0, 100.0)
    }
}

data class PassageTypingState(
    val targetText: String = "",
    val cursorIndex: Int = 0,
    val statuses: List<CharStatus> = emptyList(),
    val correctKeystrokes: Int = 0,
    val totalKeystrokes: Int = 0,
    val errorCount: Int = 0,
    val started: Boolean = false,
    val paused: Boolean = false,
    val finished: Boolean = false,
    val elapsedMillis: Long = 0L,
    val remainingMillis: Long = 0L
) {
    val correctChars: Int get() = statuses.count { it == CharStatus.CORRECT }
    val uncorrectedErrors: Int get() = statuses.count { it == CharStatus.INCORRECT }
    val grossWpm: Int get() = TypingMetricsCalculator.computeGrossWpm(correctChars, elapsedMillis)
    val netWpm: Int get() = TypingMetricsCalculator.computeNetWpm(correctChars, uncorrectedErrors, elapsedMillis)
    val accuracy: Double get() = TypingMetricsCalculator.computeAccuracy(correctKeystrokes, totalKeystrokes)
    val expectedChar: Char? get() = targetText.getOrNull(cursorIndex)
    val wordsCompleted: Int
        get() = targetText.take(cursorIndex).trim().split(Regex("\\s+")).count { it.isNotEmpty() }

    companion object {
        fun create(text: String, durationSeconds: Int): PassageTypingState = PassageTypingState(
            targetText = text,
            statuses = List(text.length) { CharStatus.UNTYPED },
            remainingMillis = durationSeconds * 1000L
        )
    }
}

object PassageTypingReducer {
    fun onCharacter(state: PassageTypingState, char: Char): Pair<PassageTypingState, Boolean> {
        if (state.finished || state.paused || state.cursorIndex >= state.targetText.length) {
            return state to false
        }
        val expected = state.targetText[state.cursorIndex]
        val isCorrect = char == expected
        val nextStatuses = state.statuses.toMutableList().apply {
            this[state.cursorIndex] = if (isCorrect) CharStatus.CORRECT else CharStatus.INCORRECT
        }
        val nextCursor = state.cursorIndex + 1
        val completedAll = nextCursor >= state.targetText.length
        val updated = state.copy(
            cursorIndex = nextCursor,
            statuses = nextStatuses,
            correctKeystrokes = state.correctKeystrokes + if (isCorrect) 1 else 0,
            totalKeystrokes = state.totalKeystrokes + 1,
            errorCount = state.errorCount + if (isCorrect) 0 else 1,
            started = true,
            finished = completedAll
        )
        return updated to isCorrect
    }

    fun onBackspace(state: PassageTypingState): PassageTypingState {
        if (state.finished || state.paused || state.cursorIndex <= 0) return state
        val prevIndex = state.cursorIndex - 1
        val nextStatuses = state.statuses.toMutableList().apply {
            this[prevIndex] = CharStatus.UNTYPED
        }
        return state.copy(
            cursorIndex = prevIndex,
            statuses = nextStatuses
        )
    }
}

data class WordEntryResult(
    val word: String,
    val typed: String,
    val isCorrect: Boolean
)

data class WordTestState(
    val wordQueue: List<String> = emptyList(),
    val currentWordIndex: Int = 0,
    val currentInput: String = "",
    val completedWords: List<WordEntryResult> = emptyList(),
    val correctKeystrokes: Int = 0,
    val totalKeystrokes: Int = 0,
    val errorCount: Int = 0,
    val started: Boolean = false,
    val paused: Boolean = false,
    val finished: Boolean = false,
    val elapsedMillis: Long = 0L,
    val remainingMillis: Long = 0L
) {
    val activeWord: String get() = wordQueue.getOrElse(currentWordIndex) { "" }
    val correctWordsCount: Int get() = completedWords.count { it.isCorrect }
    val incorrectWordsCount: Int get() = completedWords.count { !it.isCorrect }
    val correctCharsTotal: Int
        get() {
            val pastChars = completedWords.filter { it.isCorrect }.sumOf { it.word.length + 1 }
            val currentCorrect = currentInput.indices.count { i ->
                i < activeWord.length && currentInput[i] == activeWord[i]
            }
            return pastChars + currentCorrect
        }
    val uncorrectedErrors: Int
        get() {
            val pastWrong = completedWords.count { !it.isCorrect }
            val currentWrong = currentInput.indices.count { i ->
                i >= activeWord.length || currentInput[i] != activeWord[i]
            }
            return pastWrong + currentWrong
        }

    val grossWpm: Int get() = TypingMetricsCalculator.computeGrossWpm(correctCharsTotal, elapsedMillis)
    val netWpm: Int get() = TypingMetricsCalculator.computeNetWpm(correctCharsTotal, uncorrectedErrors, elapsedMillis)
    val accuracy: Double get() = TypingMetricsCalculator.computeAccuracy(correctKeystrokes, totalKeystrokes)
    val expectedChar: Char?
        get() = if (currentInput.length < activeWord.length) activeWord[currentInput.length] else ' '

    companion object {
        fun create(words: List<String>, durationSeconds: Int): WordTestState = WordTestState(
            wordQueue = words,
            remainingMillis = durationSeconds * 1000L
        )
    }
}

object WordTestReducer {
    fun onCharacter(state: WordTestState, char: Char, moreWordsProvider: () -> List<String>): Pair<WordTestState, Boolean> {
        if (state.finished || state.paused) return state to false

        if (char == ' ') {
            // Prevent skipping empty words or double space submissions
            if (state.currentInput.isEmpty()) return state to false
            val target = state.activeWord
            val isCorrect = state.currentInput == target
            val updatedQueue = if (state.currentWordIndex + 10 >= state.wordQueue.size) {
                state.wordQueue + moreWordsProvider()
            } else {
                state.wordQueue
            }
            val next = state.copy(
                wordQueue = updatedQueue,
                currentWordIndex = state.currentWordIndex + 1,
                currentInput = "",
                completedWords = state.completedWords + WordEntryResult(target, state.currentInput, isCorrect),
                correctKeystrokes = state.correctKeystrokes + if (isCorrect) 1 else 0,
                totalKeystrokes = state.totalKeystrokes + 1,
                errorCount = state.errorCount + if (isCorrect) 0 else 1,
                started = true
            )
            return next to isCorrect
        }

        // Only allow letters for clean word-only mode
        if (!char.isLetter()) return state to false
        if (state.currentInput.length >= state.activeWord.length + 8) return state to false

        val expected = state.activeWord.getOrNull(state.currentInput.length)
        val isMatch = expected != null && char.lowercaseChar() == expected.lowercaseChar()
        val appended = char.lowercaseChar()
        val next = state.copy(
            currentInput = state.currentInput + appended,
            correctKeystrokes = state.correctKeystrokes + if (isMatch) 1 else 0,
            totalKeystrokes = state.totalKeystrokes + 1,
            errorCount = state.errorCount + if (isMatch) 0 else 1,
            started = true
        )
        return next to isMatch
    }

    fun onBackspace(state: WordTestState): WordTestState {
        if (state.finished || state.paused || state.currentInput.isEmpty()) return state
        return state.copy(currentInput = state.currentInput.dropLast(1))
    }
}

package com.example

import com.example.engine.CharStatus
import com.example.engine.PassageTypingReducer
import com.example.engine.PassageTypingState
import com.example.python.data.PythonCurriculumLoader
import com.example.python.data.PythonProgressCalculator
import com.example.python.engine.OfflinePythonAcademyBackend
import com.example.python.engine.PythonCodeSandboxService
import com.example.python.engine.PythonSyntaxHighlighter
import com.example.python.engine.PythonTokenKind
import com.example.python.engine.QuizSubmissionPayload
import com.example.python.engine.TypingSubmissionPayload
import com.example.python.model.PythonLessonProgress
import com.example.python.model.PythonTrack
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.TypeNovaColors
import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class PythonAcademyTest {

    private fun readAsset(name: String): String {
        val candidates = listOf(
            File("src/main/assets/$name"),
            File("app/src/main/assets/$name")
        )
        val file = candidates.firstOrNull { it.exists() }
            ?: error("Asset $name not found from ${File(".").absolutePath}")
        return file.readText()
    }

    private fun loadBundle() = PythonCurriculumLoader.parseAndValidate(
        lessonJsonPayloads = listOf(
            readAsset("python_lessons_beginner.json"),
            readAsset("python_lessons_intermediate.json"),
            readAsset("python_lessons_datascience.json")
        ),
        projectsJson = readAsset("python_projects.json")
    )

    private val testColors = TypeNovaColors(
        isDark = true,
        neonCyan = NeonCyan,
        electricBlue = Color.Blue,
        electricPurple = Color.Magenta,
        success = Color.Green,
        warning = Color.Yellow,
        danger = Color.Red,
        cardElevated = Color.DarkGray,
        cardBorder = Color.Gray,
        textMuted = Color.LightGray,
        untypedChar = Color.Gray,
        cursorBg = Color.Cyan
    )

    @Test
    fun `curriculum loads and validates all 33 topics and 9 projects`() {
        val bundle = loadBundle()
        assertEquals(33, bundle.lessons.size)
        assertEquals(9, bundle.projects.size)
        assertEquals(16, bundle.lessonsForTrack(PythonTrack.BEGINNER).size)
        assertEquals(12, bundle.lessonsForTrack(PythonTrack.INTERMEDIATE).size)
        assertEquals(5, bundle.lessonsForTrack(PythonTrack.DATA_SCIENCE).size)
    }

    @Test
    fun `syntax highlighter tokenizes keywords strings comments and preserves length`() {
        val code = "# greet\ndef hi(name):\n    print(f\"Hi {name}\")"
        val tokens = PythonSyntaxHighlighter.tokenizePerChar(code)
        assertEquals(code.length, tokens.size)
        assertEquals(PythonTokenKind.COMMENT, tokens[0])
        assertEquals(PythonTokenKind.KEYWORD, tokens[code.indexOf("def")])
        assertEquals(PythonTokenKind.BUILTIN, tokens[code.indexOf("print")])

        val state = PassageTypingState.create(code, 120)
        val (afterChar, hit) = PassageTypingReducer.onCharacter(state, '#')
        assertTrue(hit)
        assertEquals(CharStatus.CORRECT, afterChar.statuses[0])

        val overlay = PythonSyntaxHighlighter.highlightTypingOverlay(afterChar, testColors, showIndentGuides = true)
        assertTrue(overlay.text.contains("↵"))
        assertTrue(overlay.text.contains("·"))
    }

    @Test
    fun `typing metrics and restart behavior remain consistent`() {
        val code = "x = 10\nprint(x)"
        var state = PassageTypingState.create(code, 120)
        code.forEach { ch ->
            val (next, hit) = PassageTypingReducer.onCharacter(state, ch)
            assertTrue(hit)
            state = next
        }
        assertTrue(state.finished)
        val timed = state.copy(elapsedMillis = 15_000L)
        assertEquals(100.0, timed.accuracy, 0.01)
        assertTrue(timed.netWpm > 0)

        val restarted = PassageTypingState.create(code, 120)
        assertFalse(restarted.started)
        assertEquals(0, restarted.cursorIndex)
        assertEquals(0, restarted.errorCount)
    }

    @Test
    fun `challenge evaluation and safe sandbox simulation behave deterministically`() {
        val bundle = loadBundle()
        val lesson1 = bundle.lessons.first()
        val challenge = lesson1.codingChallenges.first()

        val failEval = PythonCodeSandboxService.evaluateChallenge(challenge, "wrong answer")
        assertFalse(failEval.passed)

        val passEval = PythonCodeSandboxService.evaluateChallenge(challenge, challenge.solutionCode)
        assertTrue(passEval.passed)

        val simOk = PythonCodeSandboxService.simulatePredefinedOutput(
            lesson1.exampleCode,
            bundle.lessons,
            bundle.projects
        )
        assertTrue(simOk.executed)
        assertEquals(lesson1.expectedOutput, simOk.output)

        val simBlocked = PythonCodeSandboxService.simulatePredefinedOutput(
            "import os\nprint(os.listdir())",
            bundle.lessons,
            bundle.projects
        )
        assertFalse(simBlocked.executed)
        assertTrue(simBlocked.message.contains("disabled", ignoreCase = true))
    }

    @Test
    fun `completion gating weak topics and python achievements compute accurately`() {
        val bundle = loadBundle()
        val incomplete = PythonLessonProgress(
            lessonId = "py_01_print_comments",
            typingCompleted = true,
            bestAccuracy = 72.0,
            quizPassed = false,
            challengesSolved = 0,
            attempts = 1
        )
        assertFalse(PythonProgressCalculator.isEligibleForCompletion(incomplete))

        val eligible = incomplete.copy(bestAccuracy = 92.0, quizPassed = true, bestQuizScore = 3, bestWpm = 48)
        assertTrue(PythonProgressCalculator.isEligibleForCompletion(eligible))

        val progressMap = mapOf(
            "py_01_print_comments" to eligible.copy(completed = true),
            "py_02_variables" to eligible.copy(lessonId = "py_02_variables", completed = true, bestAccuracy = 80.0)
        )

        val stats = PythonProgressCalculator.computeDashboardStats(bundle.lessons, progressMap, completedProjectsCount = 2)
        assertEquals(2, stats.completedTopics)
        assertEquals(2, stats.totalProjectsCompleted)
        assertTrue(stats.weakTopics.any { it.id == "py_02_variables" })
        assertNotNull(stats.recommendedNextLesson)

        val achievements = PythonProgressCalculator.computePythonAchievements(bundle.lessons, progressMap)
        assertEquals(7, achievements.size)
        assertTrue(achievements.first { it.id == "py_first_code" }.isUnlocked)
        assertTrue(achievements.first { it.id == "py_vars_master" }.isUnlocked)
        assertFalse(achievements.first { it.id == "py_graduate" }.isUnlocked)

        val backend = OfflinePythonAcademyBackend()
        assertTrue(backend.validateTypingSubmission(TypingSubmissionPayload("py_01", "Beginner", 45, 95.0, 1, 20)).isSuccess)
        assertTrue(backend.validateQuizSubmission(QuizSubmissionPayload("py_01", 3, 3)).isSuccess)
    }
}

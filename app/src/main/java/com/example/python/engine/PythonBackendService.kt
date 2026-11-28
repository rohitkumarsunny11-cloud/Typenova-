package com.example.python.engine

import com.example.python.model.PythonCodingChallengeDto
import com.example.python.model.PythonLessonDto
import com.example.python.model.PythonLessonProgress
import com.example.python.model.PythonProjectDto
import com.example.python.model.PythonTrack

data class PythonSandboxConfig(
    val runnerEnabled: Boolean = false,
    val backendBaseUrl: String? = null,
    val disabledReason: String =
        "Arbitrary Python execution is safely disabled in offline mode because no isolated server sandbox is configured. " +
            "Use verified output simulation for lesson examples and projects below."
)

data class PythonSimulationResult(
    val executed: Boolean,
    val isSandboxedSimulated: Boolean,
    val matchedLabel: String?,
    val output: String,
    val message: String
)

data class ChallengeEvaluationResult(
    val passed: Boolean,
    val feedback: String
)

data class TypingSubmissionPayload(
    val lessonId: String,
    val exerciseLevel: String,
    val netWpm: Int,
    val accuracy: Double,
    val errors: Int,
    val durationSeconds: Int
)

data class QuizSubmissionPayload(
    val lessonId: String,
    val correctCount: Int,
    val totalCount: Int
)

data class ChallengeSubmissionPayload(
    val lessonId: String,
    val challengeId: String,
    val submittedCode: String
)

data class ApiActionResponse(
    val accepted: Boolean,
    val xpAwarded: Int,
    val message: String
)

/**
 * Clean backend contract matching an optional FastAPI Python Academy service.
 * When no remote endpoint is configured, the app stays 100% functional offline via local Room persistence.
 */
interface PythonAcademyBackendClient {
    fun getTracks(lessons: List<PythonLessonDto>): Map<PythonTrack, List<PythonLessonDto>>
    fun getLessonDetails(lessons: List<PythonLessonDto>, lessonId: String): PythonLessonDto?
    fun getProgress(progressMap: Map<String, PythonLessonProgress>): List<PythonLessonProgress>
    fun getWeakTopics(
        lessons: List<PythonLessonDto>,
        progressMap: Map<String, PythonLessonProgress>
    ): List<PythonLessonDto>

    fun getRecommendedNextLesson(
        lessons: List<PythonLessonDto>,
        progressMap: Map<String, PythonLessonProgress>
    ): PythonLessonDto?

    fun validateTypingSubmission(payload: TypingSubmissionPayload): Result<ApiActionResponse>
    fun validateQuizSubmission(payload: QuizSubmissionPayload): Result<ApiActionResponse>
    fun validateChallengeSubmission(
        payload: ChallengeSubmissionPayload,
        challenge: PythonCodingChallengeDto
    ): Result<ApiActionResponse>
}

object PythonCodeSandboxService {

    val defaultConfig = PythonSandboxConfig()

    fun evaluateChallenge(
        challenge: PythonCodingChallengeDto,
        userInput: String
    ): ChallengeEvaluationResult {
        val trimmed = userInput.trim()
        if (trimmed.isEmpty()) {
            return ChallengeEvaluationResult(
                passed = false,
                feedback = "Type your Python solution before checking."
            )
        }

        val normalizedUser = normalizeWhitespace(trimmed)
        val normalizedSolution = normalizeWhitespace(challenge.solutionCode)

        val exactMatch = normalizedUser == normalizedSolution
        val patternMatch = if (challenge.type == "fill_blank") {
            // Accept either full code with blank filled or direct replacement snippet matching acceptedPatterns
            challenge.acceptedPatterns.any { pattern ->
                val normPattern = normalizeWhitespace(pattern)
                normalizedUser.contains(normPattern) || normPattern == normalizedUser
            }
        } else {
            challenge.acceptedPatterns.all { pattern ->
                normalizedUser.contains(normalizeWhitespace(pattern))
            }
        }

        return if (exactMatch || patternMatch) {
            ChallengeEvaluationResult(
                passed = true,
                feedback = "Verified! Expected output: ${challenge.expectedOutput}"
            )
        } else {
            ChallengeEvaluationResult(
                passed = false,
                feedback = "Not quite right yet. Check syntax, quotes, colons, or tap Show Hint."
            )
        }
    }

    /**
     * Safely simulates output ONLY for verified predefined lesson examples, lesson exercises,
     * and guided project programs. Arbitrary untrusted Python code is never executed in-process.
     */
    fun simulatePredefinedOutput(
        code: String,
        lessons: List<PythonLessonDto>,
        projects: List<PythonProjectDto>,
        config: PythonSandboxConfig = defaultConfig
    ): PythonSimulationResult {
        val normalizedInput = normalizeCodeForLookup(code)
        if (normalizedInput.isEmpty()) {
            return PythonSimulationResult(
                executed = false,
                isSandboxedSimulated = true,
                matchedLabel = null,
                output = "",
                message = "Select an example, exercise, or guided project to preview verified output."
            )
        }

        for (lesson in lessons) {
            if (normalizeCodeForLookup(lesson.exampleCode) == normalizedInput) {
                return PythonSimulationResult(
                    executed = true,
                    isSandboxedSimulated = true,
                    matchedLabel = "Lesson ${lesson.order}: ${lesson.title} (Example)",
                    output = lesson.expectedOutput,
                    message = "Verified output simulation (sandboxed reference execution)."
                )
            }
            for (ex in lesson.exercises) {
                if (normalizeCodeForLookup(ex.code) == normalizedInput) {
                    return PythonSimulationResult(
                        executed = true,
                        isSandboxedSimulated = true,
                        matchedLabel = "Lesson ${lesson.order}: ${ex.title} (${ex.level})",
                        output = ex.expectedOutput,
                        message = "Verified output simulation for ${ex.level} exercise."
                    )
                }
            }
        }

        for (project in projects) {
            if (normalizeCodeForLookup(project.typingCode) == normalizedInput) {
                return PythonSimulationResult(
                    executed = true,
                    isSandboxedSimulated = true,
                    matchedLabel = "Project ${project.order}: ${project.title}",
                    output = project.expectedOutput,
                    message = "Verified output simulation for guided project."
                )
            }
        }

        return PythonSimulationResult(
            executed = false,
            isSandboxedSimulated = false,
            matchedLabel = null,
            output = "",
            message = config.disabledReason
        )
    }

    private fun normalizeCodeForLookup(raw: String): String =
        raw.lines()
            .map { it.trimEnd() }
            .filter { it.isNotBlank() }
            .joinToString("\n")
            .trim()

    private fun normalizeWhitespace(raw: String): String =
        raw.trim().replace(Regex("\\s+"), " ")
}

class OfflinePythonAcademyBackend : PythonAcademyBackendClient {

    override fun getTracks(lessons: List<PythonLessonDto>): Map<PythonTrack, List<PythonLessonDto>> =
        PythonTrack.entries.associateWith { track ->
            lessons.filter { PythonTrack.fromId(it.track) == track }.sortedBy { it.order }
        }

    override fun getLessonDetails(lessons: List<PythonLessonDto>, lessonId: String): PythonLessonDto? =
        lessons.firstOrNull { it.id == lessonId }

    override fun getProgress(progressMap: Map<String, PythonLessonProgress>): List<PythonLessonProgress> =
        progressMap.values.sortedBy { it.lessonId }

    override fun getWeakTopics(
        lessons: List<PythonLessonDto>,
        progressMap: Map<String, PythonLessonProgress>
    ): List<PythonLessonDto> = lessons.filter { lesson ->
        val p = progressMap[lesson.id] ?: return@filter false
        p.attempts > 0 && (p.bestAccuracy < 88.0 || (p.attempts > 0 && p.bestQuizScore in 0..1))
    }

    override fun getRecommendedNextLesson(
        lessons: List<PythonLessonDto>,
        progressMap: Map<String, PythonLessonProgress>
    ): PythonLessonDto? {
        val weak = getWeakTopics(lessons, progressMap).firstOrNull()
        val firstIncomplete = lessons.sortedBy { it.order }.firstOrNull { progressMap[it.id]?.completed != true }
        return firstIncomplete ?: weak ?: lessons.firstOrNull()
    }

    override fun validateTypingSubmission(payload: TypingSubmissionPayload): Result<ApiActionResponse> =
        runCatching {
            require(payload.lessonId.isNotBlank()) { "lessonId cannot be blank" }
            require(payload.netWpm in 0..400) { "netWpm out of bounds" }
            require(payload.accuracy in 0.0..100.0) { "accuracy out of bounds" }
            require(payload.errors >= 0) { "errors must be non-negative" }
            require(payload.durationSeconds >= 1) { "durationSeconds must be >= 1" }
            ApiActionResponse(
                accepted = true,
                xpAwarded = if (payload.accuracy >= 85.0) 35 else 15,
                message = "Typing telemetry recorded."
            )
        }

    override fun validateQuizSubmission(payload: QuizSubmissionPayload): Result<ApiActionResponse> =
        runCatching {
            require(payload.lessonId.isNotBlank()) { "lessonId cannot be blank" }
            require(payload.totalCount > 0) { "totalCount must be positive" }
            require(payload.correctCount in 0..payload.totalCount) { "correctCount out of range" }
            val passed = payload.correctCount >= 2
            ApiActionResponse(
                accepted = true,
                xpAwarded = if (passed) 30 else 10,
                message = if (passed) "Concept quiz passed." else "Review explanations and retry quiz."
            )
        }

    override fun validateChallengeSubmission(
        payload: ChallengeSubmissionPayload,
        challenge: PythonCodingChallengeDto
    ): Result<ApiActionResponse> = runCatching {
        require(payload.lessonId.isNotBlank()) { "lessonId cannot be blank" }
        require(payload.challengeId == challenge.id) { "Challenge id mismatch" }
        val eval = PythonCodeSandboxService.evaluateChallenge(challenge, payload.submittedCode)
        ApiActionResponse(
            accepted = eval.passed,
            xpAwarded = if (eval.passed) 25 else 0,
            message = eval.feedback
        )
    }
}

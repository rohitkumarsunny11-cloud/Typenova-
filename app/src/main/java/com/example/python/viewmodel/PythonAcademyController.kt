package com.example.python.viewmodel

import android.content.Context
import com.example.data.local.PythonUserMeta
import com.example.data.local.TypeNovaRepository
import com.example.engine.PassageTypingReducer
import com.example.engine.PassageTypingState
import com.example.engine.SoundEffectsManager
import com.example.engine.TypingInputEvent
import com.example.model.Achievement
import com.example.python.data.PythonCurriculumBundle
import com.example.python.data.PythonCurriculumLoader
import com.example.python.data.PythonProgressCalculator
import com.example.python.engine.ChallengeEvaluationResult
import com.example.python.engine.OfflinePythonAcademyBackend
import com.example.python.engine.PythonCodeSandboxService
import com.example.python.engine.PythonSandboxConfig
import com.example.python.engine.PythonSimulationResult
import com.example.python.engine.QuizSubmissionPayload
import com.example.python.engine.TypingSubmissionPayload
import com.example.python.model.PythonDashboardStats
import com.example.python.model.PythonExerciseDto
import com.example.python.model.PythonLessonDto
import com.example.python.model.PythonLessonProgress
import com.example.python.model.PythonProjectDto
import com.example.python.model.PythonTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class PythonAcademySection(val label: String) {
    DASHBOARD("Path"),
    LESSON("Lesson Studio"),
    PROJECTS("Projects"),
    RUNNER("Run Code")
}

enum class PythonLessonTab(val label: String) {
    LEARN("Learn"),
    TYPE("Type Code"),
    QUIZ("Quiz"),
    CHALLENGE("Challenges")
}

enum class PythonExerciseLevel(val label: String) {
    BEGINNER("Beginner"),
    INTERMEDIATE("Intermediate"),
    ADVANCED("Advanced")
}

data class PythonAcademyUiState(
    val lessons: List<PythonLessonDto> = emptyList(),
    val projects: List<PythonProjectDto> = emptyList(),
    val activeSection: PythonAcademySection = PythonAcademySection.DASHBOARD,
    val activeTrack: PythonTrack = PythonTrack.BEGINNER,
    val currentLessonId: String = "py_01_print_comments",
    val lessonTab: PythonLessonTab = PythonLessonTab.LEARN,
    val showHindi: Boolean = false,
    val selectedExerciseLevel: PythonExerciseLevel = PythonExerciseLevel.BEGINNER,
    val typingSession: PassageTypingState = PassageTypingState(),
    val typingCompletedOnce: Boolean = false,
    val selectedQuizAnswers: Map<String, Int> = emptyMap(),
    val quizSubmitted: Boolean = false,
    val quizScore: Int = 0,
    val challengeInputs: Map<String, String> = emptyMap(),
    val challengeFeedbacks: Map<String, ChallengeEvaluationResult> = emptyMap(),
    val revealedHints: Set<String> = emptySet(),
    val activeProjectId: String? = null,
    val projectTypingSession: PassageTypingState? = null,
    val runnerCodeInput: String = "",
    val runnerResult: PythonSimulationResult? = null,
    val sandboxConfig: PythonSandboxConfig = PythonCodeSandboxService.defaultConfig,
    val progressMap: Map<String, PythonLessonProgress> = emptyMap(),
    val solvedChallengeIds: Set<String> = emptySet(),
    val completedProjectIds: Set<String> = emptySet(),
    val dashboardStats: PythonDashboardStats = PythonDashboardStats(),
    val pythonAchievements: List<Achievement> = emptyList()
) {
    val currentLesson: PythonLessonDto?
        get() = lessons.firstOrNull { it.id == currentLessonId } ?: lessons.firstOrNull()

    val activeExercise: PythonExerciseDto?
        get() {
            val lesson = currentLesson ?: return null
            return lesson.exercises.firstOrNull {
                it.level.equals(selectedExerciseLevel.label, ignoreCase = true)
            } ?: lesson.exercises.firstOrNull()
        }

    val activeProject: PythonProjectDto?
        get() = activeProjectId?.let { id -> projects.firstOrNull { it.id == id } }

    val currentLessonProgress: PythonLessonProgress?
        get() = progressMap[currentLesson?.id]

    val canMarkCurrentLessonComplete: Boolean
        get() = PythonProgressCalculator.isEligibleForCompletion(currentLessonProgress)
}

private data class PythonTransientState(
    val activeSection: PythonAcademySection = PythonAcademySection.DASHBOARD,
    val activeTrack: PythonTrack = PythonTrack.BEGINNER,
    val currentLessonId: String = "py_01_print_comments",
    val lessonTab: PythonLessonTab = PythonLessonTab.LEARN,
    val selectedExerciseLevel: PythonExerciseLevel = PythonExerciseLevel.BEGINNER,
    val typingSession: PassageTypingState = PassageTypingState(),
    val typingCompletedOnce: Boolean = false,
    val selectedQuizAnswers: Map<String, Int> = emptyMap(),
    val quizSubmitted: Boolean = false,
    val quizScore: Int = 0,
    val challengeInputs: Map<String, String> = emptyMap(),
    val challengeFeedbacks: Map<String, ChallengeEvaluationResult> = emptyMap(),
    val revealedHints: Set<String> = emptySet(),
    val activeProjectId: String? = null,
    val projectTypingSession: PassageTypingState? = null,
    val runnerCodeInput: String = "",
    val runnerResult: PythonSimulationResult? = null
)

class PythonAcademyController(
    context: Context,
    private val repository: TypeNovaRepository,
    private val scope: CoroutineScope,
    private val soundManager: SoundEffectsManager,
    private val onFlashKey: (Char) -> Unit,
    private val onNotifyBanner: (String) -> Unit
) {
    val bundle: PythonCurriculumBundle = PythonCurriculumLoader.loadFromAssets(context)
    private val backend = OfflinePythonAcademyBackend()

    private val initialLesson = bundle.lessons.first()
    private val initialExerciseCode = initialLesson.exercises.firstOrNull()?.code ?: initialLesson.exampleCode

    private val _transient = MutableStateFlow(
        PythonTransientState(
            currentLessonId = initialLesson.id,
            typingSession = PassageTypingState.create(initialExerciseCode, durationSeconds = 240),
            challengeInputs = initialLesson.codingChallenges.associate { it.id to it.starterCode },
            runnerCodeInput = initialLesson.exampleCode
        )
    )

    private var lessonTimerJob: Job? = null
    private var projectTimerJob: Job? = null
    private var typingSaved = false
    private var projectSaved = false
    private var syncedInitialLesson = false

    val uiState: StateFlow<PythonAcademyUiState> = combine(
        _transient,
        repository.pythonProgressFlow,
        repository.pythonMetaFlow
    ) { transient, progressMap, meta ->
        if (!syncedInitialLesson && meta.currentLessonId.isNotBlank()) {
            syncedInitialLesson = true
            if (meta.currentLessonId != transient.currentLessonId) {
                openLessonInternal(meta.currentLessonId, switchSection = false)
            }
        }
        val stats = PythonProgressCalculator.computeDashboardStats(
            lessons = bundle.lessons,
            progressMap = progressMap,
            completedProjectsCount = meta.completedProjectIds.size
        )
        val achievements = PythonProgressCalculator.computePythonAchievements(
            lessons = bundle.lessons,
            progressMap = progressMap
        )
        PythonAcademyUiState(
            lessons = bundle.lessons,
            projects = bundle.projects,
            activeSection = transient.activeSection,
            activeTrack = transient.activeTrack,
            currentLessonId = transient.currentLessonId,
            lessonTab = transient.lessonTab,
            showHindi = meta.showHindiExplanation,
            selectedExerciseLevel = transient.selectedExerciseLevel,
            typingSession = transient.typingSession,
            typingCompletedOnce = transient.typingCompletedOnce,
            selectedQuizAnswers = transient.selectedQuizAnswers,
            quizSubmitted = transient.quizSubmitted,
            quizScore = transient.quizScore,
            challengeInputs = transient.challengeInputs,
            challengeFeedbacks = transient.challengeFeedbacks,
            revealedHints = transient.revealedHints,
            activeProjectId = transient.activeProjectId,
            projectTypingSession = transient.projectTypingSession,
            runnerCodeInput = transient.runnerCodeInput,
            runnerResult = transient.runnerResult,
            sandboxConfig = PythonCodeSandboxService.defaultConfig,
            progressMap = progressMap,
            solvedChallengeIds = meta.solvedChallengeIds,
            completedProjectIds = meta.completedProjectIds,
            dashboardStats = stats,
            pythonAchievements = achievements
        )
    }.stateIn(
        scope = scope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = PythonAcademyUiState(
            lessons = bundle.lessons,
            projects = bundle.projects,
            currentLessonId = initialLesson.id,
            typingSession = PassageTypingState.create(initialExerciseCode, durationSeconds = 240),
            runnerCodeInput = initialLesson.exampleCode,
            dashboardStats = PythonProgressCalculator.computeDashboardStats(bundle.lessons, emptyMap(), 0),
            pythonAchievements = PythonProgressCalculator.computePythonAchievements(bundle.lessons, emptyMap())
        )
    )

    fun selectSection(section: PythonAcademySection) {
        _transient.update { it.copy(activeSection = section) }
    }

    fun selectTrack(track: PythonTrack) {
        _transient.update { it.copy(activeTrack = track) }
    }

    fun openLesson(lessonId: String, tab: PythonLessonTab = PythonLessonTab.LEARN) {
        openLessonInternal(lessonId, switchSection = true, initialTab = tab)
        scope.launch { repository.setCurrentPythonLesson(lessonId) }
    }

    private fun openLessonInternal(
        lessonId: String,
        switchSection: Boolean,
        initialTab: PythonLessonTab = PythonLessonTab.LEARN
    ) {
        val lesson = bundle.lessonById(lessonId) ?: bundle.lessons.first()
        lessonTimerJob?.cancel()
        typingSaved = false
        val exercise = lesson.exercises.firstOrNull()
        val code = exercise?.code ?: lesson.exampleCode
        _transient.update {
            it.copy(
                activeSection = if (switchSection) PythonAcademySection.LESSON else it.activeSection,
                activeTrack = PythonTrack.fromId(lesson.track),
                currentLessonId = lesson.id,
                lessonTab = initialTab,
                selectedExerciseLevel = PythonExerciseLevel.BEGINNER,
                typingSession = PassageTypingState.create(code, durationSeconds = 240),
                typingCompletedOnce = false,
                selectedQuizAnswers = emptyMap(),
                quizSubmitted = false,
                quizScore = 0,
                challengeInputs = it.challengeInputs + lesson.codingChallenges.associate { c ->
                    c.id to (it.challengeInputs[c.id] ?: c.starterCode)
                },
                runnerCodeInput = lesson.exampleCode
            )
        }
    }

    fun selectLessonTab(tab: PythonLessonTab) {
        _transient.update { it.copy(lessonTab = tab) }
    }

    fun toggleHindiExplanation(currentEnabled: Boolean) {
        scope.launch { repository.setShowHindiExplanation(!currentEnabled) }
    }

    fun selectExerciseLevel(level: PythonExerciseLevel) {
        val lesson = bundle.lessonById(_transient.value.currentLessonId) ?: bundle.lessons.first()
        val exercise = lesson.exercises.firstOrNull {
            it.level.equals(level.label, ignoreCase = true)
        } ?: lesson.exercises.first()
        lessonTimerJob?.cancel()
        typingSaved = false
        _transient.update {
            it.copy(
                selectedExerciseLevel = level,
                typingSession = PassageTypingState.create(exercise.code, durationSeconds = 240),
                typingCompletedOnce = false
            )
        }
    }

    fun restartPythonTyping() {
        selectExerciseLevel(_transient.value.selectedExerciseLevel)
    }

    fun handlePythonTypingInput(event: TypingInputEvent) {
        val cur = _transient.value.typingSession
        if (cur.finished || cur.paused) return
        val wasStarted = cur.started

        val updated = reduceCodeTypingEvent(cur, event) ?: return
        _transient.update { it.copy(typingSession = updated) }

        if (!wasStarted && updated.started) {
            startLessonTypingTimer()
        }
        if (updated.finished) {
            finalizeLessonTypingOnce()
        }
    }

    private fun reduceCodeTypingEvent(cur: PassageTypingState, event: TypingInputEvent): PassageTypingState? {
        return when (event) {
            is TypingInputEvent.Character -> {
                onFlashKey(event.char)
                val (next, hit) = PassageTypingReducer.onCharacter(cur, event.char)
                if (hit) soundManager.playKeyHit() else soundManager.playKeyError()
                next
            }
            TypingInputEvent.Enter -> {
                val (next, hit) = PassageTypingReducer.onCharacter(cur, '\n')
                if (hit) soundManager.playKeyHit() else soundManager.playKeyError()
                next
            }
            TypingInputEvent.Tab -> {
                var temp = cur
                repeat(4) {
                    if (temp.expectedChar == ' ') {
                        temp = PassageTypingReducer.onCharacter(temp, ' ').first
                    }
                }
                if (temp == cur) {
                    temp = PassageTypingReducer.onCharacter(cur, ' ').first
                }
                soundManager.playKeyHit()
                temp
            }
            TypingInputEvent.Backspace -> PassageTypingReducer.onBackspace(cur)
        }
    }

    private fun startLessonTypingTimer() {
        lessonTimerJob?.cancel()
        lessonTimerJob = scope.launch {
            var lastTick = System.currentTimeMillis()
            while (true) {
                delay(100L)
                val now = System.currentTimeMillis()
                val delta = now - lastTick
                lastTick = now
                val cur = _transient.value.typingSession
                if (cur.finished) break
                if (cur.started && !cur.paused) {
                    _transient.update {
                        it.copy(
                            typingSession = it.typingSession.copy(
                                elapsedMillis = it.typingSession.elapsedMillis + delta,
                                remainingMillis = (it.typingSession.remainingMillis - delta).coerceAtLeast(0L)
                            )
                        )
                    }
                }
            }
        }
    }

    private fun finalizeLessonTypingOnce() {
        if (typingSaved) return
        typingSaved = true
        lessonTimerJob?.cancel()
        val snap = _transient.value
        val lesson = bundle.lessonById(snap.currentLessonId) ?: return
        val s = snap.typingSession
        val durationSec = (s.elapsedMillis / 1000L).toInt().coerceAtLeast(1)

        val validation = backend.validateTypingSubmission(
            TypingSubmissionPayload(
                lessonId = lesson.id,
                exerciseLevel = snap.selectedExerciseLevel.label,
                netWpm = s.netWpm,
                accuracy = s.accuracy,
                errors = s.errorCount,
                durationSeconds = durationSec
            )
        )
        if (validation.isFailure) return

        soundManager.playSuccess()
        _transient.update { it.copy(typingCompletedOnce = true) }

        scope.launch {
            repository.recordPythonTypingResult(
                lessonId = lesson.id,
                lessonTitle = lesson.title,
                exerciseLevel = snap.selectedExerciseLevel.label,
                grossWpm = s.grossWpm,
                netWpm = s.netWpm,
                accuracy = s.accuracy,
                errors = s.errorCount,
                wordsTyped = s.wordsCompleted.coerceAtLeast(1),
                durationSeconds = durationSec
            )
        }
    }

    fun selectQuizOption(questionId: String, optionIndex: Int) {
        if (_transient.value.quizSubmitted) return
        _transient.update {
            it.copy(selectedQuizAnswers = it.selectedQuizAnswers + (questionId to optionIndex))
        }
    }

    fun submitQuiz() {
        val snap = _transient.value
        val lesson = bundle.lessonById(snap.currentLessonId) ?: return
        val score = lesson.quizQuestions.count { q ->
            snap.selectedQuizAnswers[q.id] == q.correctIndex
        }
        val check = backend.validateQuizSubmission(
            QuizSubmissionPayload(lesson.id, score, lesson.quizQuestions.size)
        )
        if (check.isFailure) return
        if (score >= 2) soundManager.playSuccess() else soundManager.playKeyError()
        _transient.update { it.copy(quizSubmitted = true, quizScore = score) }
        scope.launch {
            repository.recordPythonQuizResult(lesson.id, score, lesson.quizQuestions.size)
        }
    }

    fun resetQuiz() {
        _transient.update {
            it.copy(
                selectedQuizAnswers = emptyMap(),
                quizSubmitted = false,
                quizScore = 0
            )
        }
    }

    fun updateChallengeInput(challengeId: String, code: String) {
        _transient.update {
            it.copy(challengeInputs = it.challengeInputs + (challengeId to code))
        }
    }

    fun toggleChallengeHint(challengeId: String) {
        _transient.update {
            val next = if (challengeId in it.revealedHints) {
                it.revealedHints - challengeId
            } else {
                it.revealedHints + challengeId
            }
            it.copy(revealedHints = next)
        }
    }

    fun checkChallenge(challengeId: String) {
        val lesson = bundle.lessonById(_transient.value.currentLessonId) ?: return
        val challenge = lesson.codingChallenges.firstOrNull { it.id == challengeId } ?: return
        val code = _transient.value.challengeInputs[challengeId] ?: ""
        val eval = PythonCodeSandboxService.evaluateChallenge(challenge, code)
        _transient.update {
            it.copy(challengeFeedbacks = it.challengeFeedbacks + (challengeId to eval))
        }
        if (eval.passed) {
            soundManager.playSuccess()
            scope.launch {
                val newlySolved = repository.recordPythonChallengeSolved(lesson.id, challenge.id)
                if (newlySolved) {
                    onNotifyBanner("Challenge solved! +30 XP awarded.")
                }
            }
        } else {
            soundManager.playKeyError()
        }
    }

    fun completeCurrentLesson(advanceToNext: Boolean = true) {
        val lesson = bundle.lessonById(_transient.value.currentLessonId) ?: return
        scope.launch {
            val res = repository.markPythonLessonCompleted(lesson.id)
            res.onSuccess { xp ->
                soundManager.playSuccess()
                val msg = if (xp > 0) "Completed '${lesson.title}'! +$xp XP" else "Lesson already completed — advancing!"
                onNotifyBanner(msg)
                if (advanceToNext) {
                    bundle.nextLessonAfter(lesson.id)?.let { next ->
                        openLesson(next.id, PythonLessonTab.LEARN)
                    } ?: selectSection(PythonAcademySection.DASHBOARD)
                }
            }.onFailure { err ->
                onNotifyBanner(err.message ?: "Complete typing (85%+ acc) and quiz/challenge first.")
            }
        }
    }

    fun goToNextLesson() {
        val next = bundle.nextLessonAfter(_transient.value.currentLessonId)
        if (next != null) {
            openLesson(next.id, PythonLessonTab.LEARN)
        } else {
            selectSection(PythonAcademySection.DASHBOARD)
            onNotifyBanner("You reached the final Python Academy module!")
        }
    }

    // -------- GUIDED PROJECTS --------
    fun openProjectForTyping(projectId: String) {
        val project = bundle.projects.firstOrNull { it.id == projectId } ?: return
        projectTimerJob?.cancel()
        projectSaved = false
        _transient.update {
            it.copy(
                activeSection = PythonAcademySection.PROJECTS,
                activeProjectId = project.id,
                projectTypingSession = PassageTypingState.create(project.typingCode, durationSeconds = 360)
            )
        }
    }

    fun restartProjectTyping() {
        _transient.value.activeProjectId?.let { openProjectForTyping(it) }
    }

    fun closeProjectTyping() {
        projectTimerJob?.cancel()
        _transient.update { it.copy(activeProjectId = null, projectTypingSession = null) }
    }

    fun handleProjectTypingInput(event: TypingInputEvent) {
        val cur = _transient.value.projectTypingSession ?: return
        if (cur.finished || cur.paused) return
        val wasStarted = cur.started
        val updated = reduceCodeTypingEvent(cur, event) ?: return
        _transient.update { it.copy(projectTypingSession = updated) }
        if (!wasStarted && updated.started) {
            startProjectTimer()
        }
        if (updated.finished) {
            finalizeProjectTypingOnce()
        }
    }

    private fun startProjectTimer() {
        projectTimerJob?.cancel()
        projectTimerJob = scope.launch {
            var lastTick = System.currentTimeMillis()
            while (true) {
                delay(100L)
                val now = System.currentTimeMillis()
                val delta = now - lastTick
                lastTick = now
                val cur = _transient.value.projectTypingSession ?: break
                if (cur.finished) break
                if (cur.started && !cur.paused) {
                    _transient.update {
                        it.copy(
                            projectTypingSession = cur.copy(
                                elapsedMillis = cur.elapsedMillis + delta,
                                remainingMillis = (cur.remainingMillis - delta).coerceAtLeast(0L)
                            )
                        )
                    }
                }
            }
        }
    }

    private fun finalizeProjectTypingOnce() {
        if (projectSaved) return
        projectSaved = true
        projectTimerJob?.cancel()
        val snap = _transient.value
        val project = bundle.projects.firstOrNull { it.id == snap.activeProjectId } ?: return
        val session = snap.projectTypingSession ?: return
        soundManager.playSuccess()
        scope.launch {
            val firstClear = repository.recordPythonProjectCompleted(
                projectId = project.id,
                projectTitle = project.title,
                grossWpm = session.grossWpm,
                netWpm = session.netWpm,
                accuracy = session.accuracy,
                errors = session.errorCount,
                wordsTyped = session.wordsCompleted.coerceAtLeast(1),
                durationSeconds = (session.elapsedMillis / 1000L).toInt().coerceAtLeast(1)
            )
            val xpMsg = if (firstClear) "+75 XP!" else "+20 XP practice run."
            onNotifyBanner("Project '${project.title}' completed! $xpMsg")
        }
    }

    // -------- SANDBOXED RUN CODE --------
    fun updateRunnerCode(code: String) {
        _transient.update { it.copy(runnerCodeInput = code) }
    }

    fun loadPredefinedIntoRunner(code: String) {
        val result = PythonCodeSandboxService.simulatePredefinedOutput(
            code = code,
            lessons = bundle.lessons,
            projects = bundle.projects
        )
        _transient.update {
            it.copy(
                activeSection = PythonAcademySection.RUNNER,
                runnerCodeInput = code,
                runnerResult = result
            )
        }
    }

    fun runSandboxedSimulation() {
        val code = _transient.value.runnerCodeInput
        val result = PythonCodeSandboxService.simulatePredefinedOutput(
            code = code,
            lessons = bundle.lessons,
            projects = bundle.projects
        )
        _transient.update { it.copy(runnerResult = result) }
    }

    fun resetLocalTransientState() {
        lessonTimerJob?.cancel()
        projectTimerJob?.cancel()
        typingSaved = false
        projectSaved = false
        openLessonInternal(initialLesson.id, switchSection = false)
        _transient.update {
            it.copy(
                activeSection = PythonAcademySection.DASHBOARD,
                activeProjectId = null,
                projectTypingSession = null,
                challengeFeedbacks = emptyMap(),
                revealedHints = emptySet(),
                runnerResult = null
            )
        }
    }
}

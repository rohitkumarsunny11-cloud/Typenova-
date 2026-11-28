package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.content.AcademyData
import com.example.data.content.CodeSnippetsData
import com.example.data.content.PassagesData
import com.example.data.content.VocabularyData
import com.example.data.local.SettingsDataStore
import com.example.data.local.TypeNovaDatabase
import com.example.data.local.TypeNovaRepository
import com.example.engine.ArcadeEngineReducer
import com.example.engine.ArcadeGameState
import com.example.engine.CentralInputManager
import com.example.engine.PassageTypingReducer
import com.example.engine.PassageTypingState
import com.example.engine.SoundEffectsManager
import com.example.engine.TypingInputEvent
import com.example.engine.WordTestReducer
import com.example.engine.WordTestState
import com.example.model.Achievement
import com.example.model.AppSettings
import com.example.model.ArcadeGameType
import com.example.model.ArcadeHighScore
import com.example.model.CodeLanguage
import com.example.model.CodeSnippet
import com.example.model.DailyChallengeInfo
import com.example.model.Difficulty
import com.example.model.LessonItem
import com.example.model.LessonProgress
import com.example.model.TestDuration
import com.example.model.TestRecord
import com.example.model.ThemeMode
import com.example.model.TypingFontSize
import com.example.model.TypingStats
import com.example.model.UserProfile
import com.example.model.WordCategory
import com.example.python.viewmodel.PythonAcademyController
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SpeedTestUiState(
    val duration: TestDuration = TestDuration.SEC_30,
    val difficulty: Difficulty = Difficulty.MEDIUM,
    val session: PassageTypingState = PassageTypingState.create(
        PassagesData.randomPassage(Difficulty.MEDIUM),
        TestDuration.SEC_30.seconds
    )
)

data class WordTestUiState(
    val duration: TestDuration = TestDuration.SEC_30,
    val category: WordCategory = WordCategory.EASY,
    val session: WordTestState = WordTestState.create(
        VocabularyData.generateWordQueue(WordCategory.EASY),
        TestDuration.SEC_30.seconds
    )
)

data class CodeTypingUiState(
    val language: CodeLanguage = CodeLanguage.PYTHON,
    val level: Difficulty = Difficulty.EASY,
    val snippet: CodeSnippet = CodeSnippetsData.findSnippet(CodeLanguage.PYTHON, Difficulty.EASY),
    val session: PassageTypingState = PassageTypingState.create(
        CodeSnippetsData.findSnippet(CodeLanguage.PYTHON, Difficulty.EASY).code,
        durationSeconds = 180
    )
)

data class LearnUiState(
    val activeLesson: LessonItem = AcademyData.lessons.first(),
    val session: PassageTypingState = PassageTypingState.create(
        AcademyData.lessons.first().drillText,
        durationSeconds = 180
    ),
    val lastLessonPassed: Boolean? = null
)

data class AppDashboardState(
    val settings: AppSettings = AppSettings(),
    val profile: UserProfile = UserProfile(),
    val records: List<TestRecord> = emptyList(),
    val stats: TypingStats = TypingStats(),
    val lessonProgress: Map<String, LessonProgress> = emptyMap(),
    val arcadeScores: Map<String, ArcadeHighScore> = emptyMap(),
    val achievements: List<Achievement> = emptyList(),
    val dailyChallenge: DailyChallengeInfo = DailyChallengeInfo("", "", 35, 92, 100, false)
)

class TypeNovaViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = TypeNovaRepository(
        database = TypeNovaDatabase.getInstance(application),
        dataStore = SettingsDataStore(application)
    )

    val soundManager = SoundEffectsManager()
    val inputManager = CentralInputManager()

    private val _lastPressedKey = MutableStateFlow<Char?>(null)
    val lastPressedKey: StateFlow<Char?> = _lastPressedKey.asStateFlow()

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    val pythonAcademy = PythonAcademyController(
        context = application,
        repository = repository,
        scope = viewModelScope,
        soundManager = soundManager,
        onFlashKey = ::flashKey,
        onNotifyBanner = ::notifyBanner
    )

    private val baseDashboardTupleFlow = combine(
        repository.settingsFlow,
        repository.profileFlow,
        repository.testRecordsFlow,
        repository.lessonProgressFlow,
        repository.arcadeScoresFlow
    ) { settings, profile, records, lessons, arcade ->
        DashboardInputs(settings, profile, records, lessons, arcade)
    }

    val dashboardState: StateFlow<AppDashboardState> = combine(
        baseDashboardTupleFlow,
        repository.pythonProgressFlow
    ) { base, pythonProgress ->
        soundManager.enabled = base.settings.soundEnabled
        AppDashboardState(
            settings = base.settings,
            profile = base.profile,
            records = base.records,
            stats = repository.computeStats(base.records),
            lessonProgress = base.lessonProgress,
            arcadeScores = base.arcadeScores,
            achievements = repository.computeAchievements(
                records = base.records,
                lessons = base.lessonProgress,
                arcadeScores = base.arcadeScores,
                profile = base.profile,
                pythonLessons = pythonAcademy.bundle.lessons,
                pythonProgress = pythonProgress
            ),
            dailyChallenge = repository.currentDailyChallenge(base.profile)
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = AppDashboardState()
    )

    private data class DashboardInputs(
        val settings: AppSettings,
        val profile: UserProfile,
        val records: List<TestRecord>,
        val lessonProgress: Map<String, LessonProgress>,
        val arcadeScores: Map<String, ArcadeHighScore>
    )

    private val _speedTest = MutableStateFlow(SpeedTestUiState())
    val speedTest: StateFlow<SpeedTestUiState> = _speedTest.asStateFlow()

    private val _wordTest = MutableStateFlow(WordTestUiState())
    val wordTest: StateFlow<WordTestUiState> = _wordTest.asStateFlow()

    private val _codeTyping = MutableStateFlow(CodeTypingUiState())
    val codeTyping: StateFlow<CodeTypingUiState> = _codeTyping.asStateFlow()

    private val _learnState = MutableStateFlow(LearnUiState())
    val learnState: StateFlow<LearnUiState> = _learnState.asStateFlow()

    private val _arcadeState = MutableStateFlow(ArcadeGameState())
    val arcadeState: StateFlow<ArcadeGameState> = _arcadeState.asStateFlow()

    private var speedTimerJob: Job? = null
    private var wordTimerJob: Job? = null
    private var codeTimerJob: Job? = null
    private var learnTimerJob: Job? = null

    private var speedSaved = false
    private var wordSaved = false
    private var codeSaved = false
    private var learnSaved = false
    private var arcadeSaved = false

    init {
        viewModelScope.launch {
            val savedSettings = repository.settingsFlow.first()
            soundManager.enabled = savedSettings.soundEnabled
            if (!_speedTest.value.session.started && _speedTest.value.duration != savedSettings.defaultDuration) {
                restartSpeedTest(duration = savedSettings.defaultDuration)
            }
            if (!_wordTest.value.session.started && _wordTest.value.duration != savedSettings.defaultDuration) {
                restartWordTest(duration = savedSettings.defaultDuration)
            }
        }
    }

    // -------- SPEED TEST --------
    fun setSpeedConfig(duration: TestDuration? = null, difficulty: Difficulty? = null) {
        val cur = _speedTest.value
        val newDur = duration ?: cur.duration
        val newDiff = difficulty ?: cur.difficulty
        restartSpeedTest(newDur, newDiff)
    }

    fun restartSpeedTest(
        duration: TestDuration = _speedTest.value.duration,
        difficulty: Difficulty = _speedTest.value.difficulty
    ) {
        speedTimerJob?.cancel()
        speedSaved = false
        val passage = PassagesData.randomPassage(difficulty, exclude = _speedTest.value.session.targetText)
        _speedTest.value = SpeedTestUiState(
            duration = duration,
            difficulty = difficulty,
            session = PassageTypingState.create(passage, duration.seconds)
        )
    }

    fun toggleSpeedPause() {
        val cur = _speedTest.value.session
        if (!cur.started || cur.finished) return
        _speedTest.update { it.copy(session = cur.copy(paused = !cur.paused)) }
    }

    fun handleSpeedInput(event: TypingInputEvent) {
        val cur = _speedTest.value.session
        if (cur.finished || cur.paused) return

        val wasStarted = cur.started
        val updated = when (event) {
            is TypingInputEvent.Character -> {
                flashKey(event.char)
                val (next, hit) = PassageTypingReducer.onCharacter(cur, event.char)
                if (hit) soundManager.playKeyHit() else soundManager.playKeyError()
                next
            }
            TypingInputEvent.Backspace -> {
                PassageTypingReducer.onBackspace(cur)
            }
            else -> return
        }

        _speedTest.update { it.copy(session = updated) }
        if (!wasStarted && updated.started) {
            startSpeedTimer()
        }
        if (updated.finished) {
            finalizeSpeedTestOnce()
        }
    }

    private fun startSpeedTimer() {
        speedTimerJob?.cancel()
        speedTimerJob = viewModelScope.launch {
            var lastTick = System.currentTimeMillis()
            while (true) {
                delay(100L)
                val now = System.currentTimeMillis()
                val delta = now - lastTick
                lastTick = now
                val cur = _speedTest.value.session
                if (cur.finished) break
                if (cur.started && !cur.paused) {
                    val newRemaining = (cur.remainingMillis - delta).coerceAtLeast(0L)
                    val newElapsed = cur.elapsedMillis + delta
                    val done = newRemaining == 0L
                    _speedTest.update {
                        it.copy(
                            session = it.session.copy(
                                elapsedMillis = newElapsed,
                                remainingMillis = newRemaining,
                                finished = done
                            )
                        )
                    }
                    if (done) {
                        finalizeSpeedTestOnce()
                        break
                    }
                }
            }
        }
    }

    private fun finalizeSpeedTestOnce() {
        if (speedSaved) return
        speedSaved = true
        speedTimerJob?.cancel()
        val snap = _speedTest.value
        val s = snap.session
        if (s.totalKeystrokes > 0) {
            soundManager.playSuccess()
            viewModelScope.launch {
                repository.recordCompletedTest(
                    mode = "Speed Test",
                    subMode = "${snap.difficulty.label} • ${snap.duration.label}",
                    grossWpm = s.grossWpm,
                    netWpm = s.netWpm,
                    accuracy = s.accuracy,
                    errors = s.errorCount,
                    wordsTyped = s.wordsCompleted.coerceAtLeast(1),
                    durationSeconds = (s.elapsedMillis / 1000L).toInt().coerceAtLeast(1)
                )
            }
        }
    }

    // -------- WORD-ONLY TEST --------
    fun setWordConfig(duration: TestDuration? = null, category: WordCategory? = null) {
        val cur = _wordTest.value
        restartWordTest(duration ?: cur.duration, category ?: cur.category)
    }

    fun restartWordTest(
        duration: TestDuration = _wordTest.value.duration,
        category: WordCategory = _wordTest.value.category
    ) {
        wordTimerJob?.cancel()
        wordSaved = false
        val words = VocabularyData.generateWordQueue(category)
        _wordTest.value = WordTestUiState(
            duration = duration,
            category = category,
            session = WordTestState.create(words, duration.seconds)
        )
    }

    fun toggleWordPause() {
        val cur = _wordTest.value.session
        if (!cur.started || cur.finished) return
        _wordTest.update { it.copy(session = cur.copy(paused = !cur.paused)) }
    }

    fun handleWordInput(event: TypingInputEvent) {
        val state = _wordTest.value
        val cur = state.session
        if (cur.finished || cur.paused) return

        val wasStarted = cur.started
        val updated = when (event) {
            is TypingInputEvent.Character -> {
                flashKey(event.char)
                val (next, hit) = WordTestReducer.onCharacter(cur, event.char) {
                    VocabularyData.generateWordQueue(state.category, 40)
                }
                if (next != cur) {
                    if (hit) soundManager.playKeyHit() else soundManager.playKeyError()
                }
                next
            }
            TypingInputEvent.Backspace -> WordTestReducer.onBackspace(cur)
            else -> return
        }

        _wordTest.update { it.copy(session = updated) }
        if (!wasStarted && updated.started) {
            startWordTimer()
        }
    }

    private fun startWordTimer() {
        wordTimerJob?.cancel()
        wordTimerJob = viewModelScope.launch {
            var lastTick = System.currentTimeMillis()
            while (true) {
                delay(100L)
                val now = System.currentTimeMillis()
                val delta = now - lastTick
                lastTick = now
                val cur = _wordTest.value.session
                if (cur.finished) break
                if (cur.started && !cur.paused) {
                    val newRemaining = (cur.remainingMillis - delta).coerceAtLeast(0L)
                    val newElapsed = cur.elapsedMillis + delta
                    val done = newRemaining == 0L
                    _wordTest.update {
                        it.copy(
                            session = it.session.copy(
                                elapsedMillis = newElapsed,
                                remainingMillis = newRemaining,
                                finished = done
                            )
                        )
                    }
                    if (done) {
                        finalizeWordTestOnce()
                        break
                    }
                }
            }
        }
    }

    private fun finalizeWordTestOnce() {
        if (wordSaved) return
        wordSaved = true
        wordTimerJob?.cancel()
        val snap = _wordTest.value
        val s = snap.session
        if (s.totalKeystrokes > 0) {
            soundManager.playSuccess()
            viewModelScope.launch {
                repository.recordCompletedTest(
                    mode = "Word Test",
                    subMode = "${snap.category.label} • ${snap.duration.label}",
                    grossWpm = s.grossWpm,
                    netWpm = s.netWpm,
                    accuracy = s.accuracy,
                    errors = s.errorCount,
                    wordsTyped = s.correctWordsCount,
                    durationSeconds = snap.duration.seconds
                )
            }
        }
    }

    // -------- CODE TYPING --------
    fun setCodeConfig(language: CodeLanguage? = null, level: Difficulty? = null) {
        val cur = _codeTyping.value
        val lang = language ?: cur.language
        val lvl = level ?: cur.level
        restartCodeTyping(lang, lvl)
    }

    fun restartCodeTyping(
        language: CodeLanguage = _codeTyping.value.language,
        level: Difficulty = _codeTyping.value.level
    ) {
        codeTimerJob?.cancel()
        codeSaved = false
        val snippet = CodeSnippetsData.findSnippet(language, level)
        _codeTyping.value = CodeTypingUiState(
            language = language,
            level = level,
            snippet = snippet,
            session = PassageTypingState.create(snippet.code, 180)
        )
    }

    fun handleCodeInput(event: TypingInputEvent) {
        val cur = _codeTyping.value.session
        if (cur.finished || cur.paused) return
        val wasStarted = cur.started

        var updated = cur
        when (event) {
            is TypingInputEvent.Character -> {
                flashKey(event.char)
                val (next, hit) = PassageTypingReducer.onCharacter(cur, event.char)
                if (hit) soundManager.playKeyHit() else soundManager.playKeyError()
                updated = next
            }
            TypingInputEvent.Enter -> {
                val (next, hit) = PassageTypingReducer.onCharacter(cur, '\n')
                if (hit) soundManager.playKeyHit() else soundManager.playKeyError()
                updated = next
            }
            TypingInputEvent.Tab -> {
                // Insert up to 4 spaces matching upcoming indentation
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
                updated = temp
            }
            TypingInputEvent.Backspace -> {
                updated = PassageTypingReducer.onBackspace(cur)
            }
        }

        _codeTyping.update { it.copy(session = updated) }
        if (!wasStarted && updated.started) {
            startCodeTimer()
        }
        if (updated.finished) {
            finalizeCodeOnce()
        }
    }

    private fun startCodeTimer() {
        codeTimerJob?.cancel()
        codeTimerJob = viewModelScope.launch {
            var lastTick = System.currentTimeMillis()
            while (true) {
                delay(100L)
                val now = System.currentTimeMillis()
                val delta = now - lastTick
                lastTick = now
                val cur = _codeTyping.value.session
                if (cur.finished) break
                if (cur.started && !cur.paused) {
                    _codeTyping.update {
                        it.copy(
                            session = it.session.copy(
                                elapsedMillis = it.session.elapsedMillis + delta,
                                remainingMillis = (it.session.remainingMillis - delta).coerceAtLeast(0L)
                            )
                        )
                    }
                }
            }
        }
    }

    private fun finalizeCodeOnce() {
        if (codeSaved) return
        codeSaved = true
        codeTimerJob?.cancel()
        val snap = _codeTyping.value
        val s = snap.session
        soundManager.playSuccess()
        viewModelScope.launch {
            repository.recordCompletedTest(
                mode = "Code Typing",
                subMode = "${snap.language.label} • ${snap.level.label}",
                grossWpm = s.grossWpm,
                netWpm = s.netWpm,
                accuracy = s.accuracy,
                errors = s.errorCount,
                wordsTyped = s.wordsCompleted.coerceAtLeast(1),
                durationSeconds = (s.elapsedMillis / 1000L).toInt().coerceAtLeast(1)
            )
        }
    }

    // -------- LEARNING ACADEMY --------
    fun selectLesson(lesson: LessonItem) {
        learnTimerJob?.cancel()
        learnSaved = false
        _learnState.value = LearnUiState(
            activeLesson = lesson,
            session = PassageTypingState.create(lesson.drillText, 180),
            lastLessonPassed = null
        )
    }

    fun restartLesson() {
        selectLesson(_learnState.value.activeLesson)
    }

    fun handleLearnInput(event: TypingInputEvent) {
        val cur = _learnState.value.session
        if (cur.finished) return
        val wasStarted = cur.started

        val updated = when (event) {
            is TypingInputEvent.Character -> {
                flashKey(event.char)
                val (next, hit) = PassageTypingReducer.onCharacter(cur, event.char)
                if (hit) soundManager.playKeyHit() else soundManager.playKeyError()
                next
            }
            TypingInputEvent.Backspace -> PassageTypingReducer.onBackspace(cur)
            else -> return
        }

        _learnState.update { it.copy(session = updated) }
        if (!wasStarted && updated.started) {
            startLearnTimer()
        }
        if (updated.finished) {
            finalizeLessonOnce()
        }
    }

    private fun startLearnTimer() {
        learnTimerJob?.cancel()
        learnTimerJob = viewModelScope.launch {
            var lastTick = System.currentTimeMillis()
            while (true) {
                delay(100L)
                val now = System.currentTimeMillis()
                val delta = now - lastTick
                lastTick = now
                val cur = _learnState.value.session
                if (cur.finished) break
                if (cur.started) {
                    _learnState.update {
                        it.copy(
                            session = it.session.copy(elapsedMillis = it.session.elapsedMillis + delta)
                        )
                    }
                }
            }
        }
    }

    private fun finalizeLessonOnce() {
        if (learnSaved) return
        learnSaved = true
        learnTimerJob?.cancel()
        val snap = _learnState.value
        val s = snap.session
        val passed = s.accuracy >= snap.activeLesson.targetAccuracy && s.netWpm >= (snap.activeLesson.targetWpm * 0.7)
        if (passed) soundManager.playSuccess()
        _learnState.update { it.copy(lastLessonPassed = passed) }
        viewModelScope.launch {
            repository.recordLessonAttempt(
                lessonId = snap.activeLesson.id,
                wpm = s.netWpm,
                accuracy = s.accuracy,
                passed = passed
            )
        }
    }

    // -------- ARCADE ENGINE --------
    fun startArcade(mode: ArcadeGameType) {
        arcadeSaved = false
        _arcadeState.value = ArcadeEngineReducer.start(mode)
    }

    fun pauseArcade(paused: Boolean? = null) {
        val cur = _arcadeState.value
        if (!cur.isRunning || cur.isGameOver) return
        _arcadeState.value = cur.copy(isPaused = paused ?: !cur.isPaused)
    }

    fun stepArcade(dtSec: Float) {
        val cur = _arcadeState.value
        if (!cur.isRunning || cur.isPaused || cur.isGameOver) return
        val next = ArcadeEngineReducer.step(cur, dtSec)
        _arcadeState.value = next
        if (next.isGameOver) {
            finalizeArcadeOnce(next)
        }
    }

    fun handleArcadeInput(event: TypingInputEvent) {
        if (event !is TypingInputEvent.Character) return
        val cur = _arcadeState.value
        if (!cur.isRunning || cur.isPaused || cur.isGameOver) return
        flashKey(event.char)
        val outcome = ArcadeEngineReducer.onCharTyped(cur, event.char)
        _arcadeState.value = outcome.state
        when {
            outcome.destroyedEnemy -> soundManager.playExplosion()
            outcome.hit -> soundManager.playLaser()
            else -> soundManager.playKeyError()
        }
    }

    fun stopArcade() {
        _arcadeState.value = ArcadeGameState()
    }

    private fun finalizeArcadeOnce(finalState: ArcadeGameState) {
        if (arcadeSaved) return
        arcadeSaved = true
        soundManager.playExplosion()
        viewModelScope.launch {
            repository.recordArcadeResult(
                gameId = finalState.mode.id,
                score = finalState.score,
                wave = finalState.level,
                wpm = finalState.wpm
            )
        }
    }

    // -------- SETTINGS / PROFILE / BACKUP --------
    fun updateThemeMode(mode: ThemeMode) = viewModelScope.launch {
        repository.updateSettings { it.copy(themeMode = mode) }
    }

    fun toggleSound() = viewModelScope.launch {
        repository.updateSettings { it.copy(soundEnabled = !it.soundEnabled) }
    }

    fun toggleVirtualKeyboard() = viewModelScope.launch {
        repository.updateSettings { it.copy(showVirtualKeyboard = !it.showVirtualKeyboard) }
    }

    fun toggleFingerZones() = viewModelScope.launch {
        repository.updateSettings { it.copy(showFingerZones = !it.showFingerZones) }
    }

    fun updateFontSize(size: TypingFontSize) = viewModelScope.launch {
        repository.updateSettings { it.copy(typingFontSize = size) }
    }

    fun updateDefaultDuration(duration: TestDuration) = viewModelScope.launch {
        repository.updateSettings { it.copy(defaultDuration = duration) }
        if (!_speedTest.value.session.started) {
            restartSpeedTest(duration = duration)
        }
        if (!_wordTest.value.session.started) {
            restartWordTest(duration = duration)
        }
    }

    fun toggleReducedMotion() = viewModelScope.launch {
        repository.updateSettings { it.copy(reducedMotion = !it.reducedMotion) }
    }

    fun updateProfile(username: String, avatarIndex: Int) = viewModelScope.launch {
        repository.updateUsernameAndAvatar(username, avatarIndex)
        _statusBanner.value = "Profile saved locally."
    }

    suspend fun buildExportJson(): String = repository.exportJson()

    fun importBackupJson(raw: String) = viewModelScope.launch {
        val result = repository.importJson(raw)
        _statusBanner.value = result.fold(
            onSuccess = { it },
            onFailure = { "Import failed: ${it.message ?: "Invalid JSON"}" }
        )
    }

    fun resetAllProgress() = viewModelScope.launch {
        repository.resetAllProgress()
        restartSpeedTest()
        restartWordTest()
        restartCodeTyping()
        restartLesson()
        stopArcade()
        pythonAcademy.resetLocalTransientState()
        _statusBanner.value = "All local progress has been reset."
    }

    fun notifyBanner(message: String) {
        _statusBanner.value = message
    }

    fun clearBanner() {
        _statusBanner.value = null
    }

    private fun flashKey(ch: Char) {
        _lastPressedKey.value = ch.lowercaseChar()
        viewModelScope.launch {
            delay(130L)
            if (_lastPressedKey.value == ch.lowercaseChar()) {
                _lastPressedKey.value = null
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        soundManager.release()
    }
}

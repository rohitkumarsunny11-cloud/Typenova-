package com.example

import com.example.engine.ArcadeEngineReducer
import com.example.engine.CertificateGenerator
import com.example.engine.CharStatus
import com.example.engine.PassageTypingReducer
import com.example.engine.PassageTypingState
import com.example.engine.TypingMetricsCalculator
import com.example.engine.WordTestReducer
import com.example.engine.WordTestState
import com.example.model.ArcadeGameType
import com.example.model.TestRecord
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TypeNovaEngineTest {

    @Test
    fun `gross net wpm and accuracy follow documented rules`() {
        // 50 correct chars in 1 minute (60_000 ms) => 10.0 Gross WPM
        val gross = TypingMetricsCalculator.computeGrossWpm(correctChars = 50, elapsedMillis = 60_000L)
        assertEquals(10, gross)

        // 2 uncorrected errors in 1 minute => 10 - 2 = 8 Net WPM
        val net = TypingMetricsCalculator.computeNetWpm(correctChars = 50, uncorrectedErrors = 2, elapsedMillis = 60_000L)
        assertEquals(8, net)

        // 45 / 50 keystrokes => 90%
        val acc = TypingMetricsCalculator.computeAccuracy(correctKeystrokes = 45, totalKeystrokes = 50)
        assertEquals(90.0, acc, 0.01)
    }

    @Test
    fun `passage engine tracks correct incorrect and backspace cleanly`() {
        var state = PassageTypingState.create("abc", durationSeconds = 30)
        assertFalse(state.started)

        val (s1, hit1) = PassageTypingReducer.onCharacter(state, 'a')
        assertTrue(hit1)
        assertTrue(s1.started)
        assertEquals(CharStatus.CORRECT, s1.statuses[0])

        val (s2, hit2) = PassageTypingReducer.onCharacter(s1, 'z')
        assertFalse(hit2)
        assertEquals(CharStatus.INCORRECT, s2.statuses[1])

        val s3 = PassageTypingReducer.onBackspace(s2)
        assertEquals(1, s3.cursorIndex)
        assertEquals(CharStatus.UNTYPED, s3.statuses[1])
    }

    @Test
    fun `word test blocks empty space skip and advances only on valid space submit`() {
        var state = WordTestState.create(listOf("nova", "type"), durationSeconds = 30)
        // Pressing space when nothing typed must NOT skip word
        val (skipped, _) = WordTestReducer.onCharacter(state, ' ') { emptyList() }
        assertEquals(0, skipped.currentWordIndex)
        assertFalse(skipped.started)

        // Type "nova" + Space
        for (ch in "nova") {
            state = WordTestReducer.onCharacter(state, ch) { emptyList() }.first
        }
        val (submitted, hit) = WordTestReducer.onCharacter(state, ' ') { emptyList() }
        assertTrue(hit)
        assertEquals(1, submitted.currentWordIndex)
        assertEquals(1, submitted.correctWordsCount)
        assertEquals("type", submitted.activeWord)
    }

    @Test
    fun `arcade engine locks target destroys enemy and updates score`() {
        var game = ArcadeEngineReducer.start(ArcadeGameType.TYPE_ATTACK)
        assertTrue(game.isRunning)
        assertEquals(1, game.enemies.size)

        val word = game.enemies.first().word
        word.forEach { ch ->
            game = ArcadeEngineReducer.onCharTyped(game, ch).state
        }
        assertEquals(1, game.enemiesDestroyed)
        assertTrue(game.score > 0)
        assertEquals(1, game.combo)
    }

    @Test
    fun `certificate eligibility requires 90 percent accuracy`() {
        val low = TestRecord(1, "Speed Test", "Easy • 30s", 55, 50, 89.5, 4, 25, 30, 1000L)
        val high = TestRecord(2, "Speed Test", "Easy • 30s", 55, 54, 92.0, 2, 27, 30, 2000L)
        assertFalse(CertificateGenerator.isEligible(low))
        assertTrue(CertificateGenerator.isEligible(high))
    }
}

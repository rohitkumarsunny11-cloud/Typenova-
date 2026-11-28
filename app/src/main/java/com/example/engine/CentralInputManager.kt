package com.example.engine

import android.view.KeyEvent as AndroidKeyEvent
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.type

sealed interface TypingInputEvent {
    data class Character(val char: Char) : TypingInputEvent
    data object Backspace : TypingInputEvent
    data object Enter : TypingInputEvent
    data object Tab : TypingInputEvent
}

/**
 * Single central input coordinator preventing duplicate processing across physical keyboards,
 * soft IME bridges, and the built-in virtual QWERTY keyboard.
 */
class CentralInputManager {
    private var lastEventSignature: String = ""
    private var lastEventTimeMs: Long = 0L

    fun translateHardwareKeyEvent(event: KeyEvent): TypingInputEvent? {
        if (event.type != KeyEventType.KeyDown) return null
        val native = event.nativeKeyEvent
        val code = native.keyCode

        val mapped: TypingInputEvent? = when (code) {
            AndroidKeyEvent.KEYCODE_DEL -> TypingInputEvent.Backspace
            AndroidKeyEvent.KEYCODE_ENTER, AndroidKeyEvent.KEYCODE_NUMPAD_ENTER -> TypingInputEvent.Enter
            AndroidKeyEvent.KEYCODE_TAB -> TypingInputEvent.Tab
            AndroidKeyEvent.KEYCODE_SPACE -> TypingInputEvent.Character(' ')
            else -> {
                val unicode = native.unicodeChar
                if (unicode > 0 && !Character.isISOControl(unicode)) {
                    TypingInputEvent.Character(unicode.toChar())
                } else {
                    null
                }
            }
        }

        val sig = "hw:$code:${native.unicodeChar}:${native.repeatCount}"
        return mapped?.takeIf { acceptWithDedupe(sig, native.eventTime) }
    }

    fun translateVirtualKey(event: TypingInputEvent): TypingInputEvent? {
        return event
    }

    /**
     * Processes diff from a mobile soft IME text field while rejecting multi-char paste bursts.
     */
    fun translateImeDiff(previous: String, updated: String): TypingInputEvent? {
        if (updated == previous) return null
        if (updated.length < previous.length) {
            return TypingInputEvent.Backspace.takeIf { acceptWithDedupe("ime:del:${updated.length}", System.currentTimeMillis()) }
        }
        val added = updated.removePrefix(previous)
        if (added.length != 1) {
            // Reject pasted chunks to prevent skipping passages
            return null
        }
        val ch = added.first()
        val ev = when (ch) {
            '\n' -> TypingInputEvent.Enter
            '\t' -> TypingInputEvent.Tab
            else -> TypingInputEvent.Character(ch)
        }
        return ev.takeIf { acceptWithDedupe("ime:ch:$ch:${updated.length}", System.currentTimeMillis()) }
    }

    private fun acceptWithDedupe(signature: String, timestampMs: Long): Boolean {
        if (signature == lastEventSignature && timestampMs == lastEventTimeMs) {
            return false
        }
        lastEventSignature = signature
        lastEventTimeMs = timestampMs
        return true
    }
}

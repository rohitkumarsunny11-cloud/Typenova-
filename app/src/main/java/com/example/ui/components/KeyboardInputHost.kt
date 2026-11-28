package com.example.ui.components

import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import com.example.engine.CentralInputManager
import com.example.engine.TypingInputEvent

/**
 * Unifies physical hardware keyboard input + Android Soft IME input into a single
 * CentralInputManager callback, preventing duplicate processing and paste cheating.
 * Uses a single-space sentinel in the hidden BasicTextField so Backspace and IME characters
 * always report clean deltas on Android devices.
 */
@Composable
fun KeyboardCaptureContainer(
    inputManager: CentralInputManager,
    onInput: (TypingInputEvent) -> Unit,
    modifier: Modifier = Modifier,
    requestFocusKey: Any? = Unit,
    content: @Composable (openSystemKeyboard: () -> Unit, focusHardwareCapture: () -> Unit) -> Unit
) {
    val hwFocusRequester = remember { FocusRequester() }
    val imeFocusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current
    var imeSentinel by remember {
        mutableStateOf(TextFieldValue(text = " ", selection = TextRange(1)))
    }

    LaunchedEffect(requestFocusKey) {
        kotlinx.coroutines.delay(80L)
        runCatching { hwFocusRequester.requestFocus() }
        kotlinx.coroutines.delay(270L)
        runCatching { hwFocusRequester.requestFocus() }
    }

    Box(
        modifier = modifier
            .focusRequester(hwFocusRequester)
            .focusable()
            .onPreviewKeyEvent { keyEvent ->
                val translated = inputManager.translateHardwareKeyEvent(keyEvent)
                if (translated != null) {
                    onInput(translated)
                    true
                } else {
                    false
                }
            }
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            BasicTextField(
                value = imeSentinel,
                onValueChange = { updated ->
                    val newText = updated.text
                    when {
                        newText.isEmpty() -> {
                            onInput(TypingInputEvent.Backspace)
                        }
                        newText.length == 2 && (newText.startsWith(" ") || newText.endsWith(" ")) -> {
                            val ch = if (newText.startsWith(" ")) newText[1] else newText[0]
                            val ev = when (ch) {
                                '\n' -> TypingInputEvent.Enter
                                '\t' -> TypingInputEvent.Tab
                                else -> TypingInputEvent.Character(ch)
                            }
                            onInput(ev)
                        }
                        newText.length == 1 && newText != " " -> {
                            val ch = newText[0]
                            val ev = when (ch) {
                                '\n' -> TypingInputEvent.Enter
                                '\t' -> TypingInputEvent.Tab
                                else -> TypingInputEvent.Character(ch)
                            }
                            onInput(ev)
                        }
                        // Multi-char pasted text (> 2 chars) is intentionally ignored to prevent cheating
                    }
                    imeSentinel = TextFieldValue(text = " ", selection = TextRange(1))
                },
                keyboardOptions = KeyboardOptions(
                    autoCorrectEnabled = false,
                    keyboardType = KeyboardType.Ascii,
                    imeAction = ImeAction.None
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .alpha(0f)
                    .focusRequester(imeFocusRequester)
                    .testTag("hidden_ime_bridge")
            )

            content(
                /* openSystemKeyboard */ {
                    imeSentinel = TextFieldValue(text = " ", selection = TextRange(1))
                    runCatching {
                        imeFocusRequester.requestFocus()
                        keyboardController?.show()
                    }
                },
                /* focusHardwareCapture */ {
                    runCatching { hwFocusRequester.requestFocus() }
                }
            )
        }
    }
}

@Composable
fun SystemKeyboardFallbackButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier
            .padding(vertical = 2.dp)
            .testTag("open_system_ime_button")
    ) {
        Text("Use Device Keyboard")
    }
}

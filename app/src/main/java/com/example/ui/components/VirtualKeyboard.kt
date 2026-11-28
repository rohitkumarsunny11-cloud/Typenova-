package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.engine.TypingInputEvent
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalTypeNovaColors
import com.example.ui.theme.ZoneIndexLeft
import com.example.ui.theme.ZoneIndexRight
import com.example.ui.theme.ZoneMiddleLeft
import com.example.ui.theme.ZoneMiddleRight
import com.example.ui.theme.ZonePinkyLeft
import com.example.ui.theme.ZonePinkyRight
import com.example.ui.theme.ZoneRingLeft
import com.example.ui.theme.ZoneRingRight
import com.example.ui.theme.ZoneThumb

private enum class FingerZone(val color: Color) {
    L_PINKY(ZonePinkyLeft),
    L_RING(ZoneRingLeft),
    L_MIDDLE(ZoneMiddleLeft),
    L_INDEX(ZoneIndexLeft),
    R_INDEX(ZoneIndexRight),
    R_MIDDLE(ZoneMiddleRight),
    R_RING(ZoneRingRight),
    R_PINKY(ZonePinkyRight),
    THUMB(ZoneThumb)
}

private fun fingerZoneForChar(ch: Char): FingerZone = when (ch.lowercaseChar()) {
    '1', 'q', 'a', 'z', '!' -> FingerZone.L_PINKY
    '2', 'w', 's', 'x', '@' -> FingerZone.L_RING
    '3', 'e', 'd', 'c', '#' -> FingerZone.L_MIDDLE
    '4', '5', 'r', 't', 'f', 'g', 'v', 'b', '$', '%' -> FingerZone.L_INDEX
    '6', '7', 'y', 'u', 'h', 'j', 'n', 'm', '^', '&' -> FingerZone.R_INDEX
    '8', 'i', 'k', ',', '<', '*' -> FingerZone.R_MIDDLE
    '9', 'o', 'l', '.', '>', '(' -> FingerZone.R_RING
    ' ' -> FingerZone.THUMB
    else -> FingerZone.R_PINKY
}

@Composable
fun VirtualKeyboard(
    expectedChar: Char?,
    lastPressedChar: Char?,
    showFingerZones: Boolean,
    includeCodeKeys: Boolean = false,
    onInput: (TypingInputEvent) -> Unit,
    modifier: Modifier = Modifier
) {
    val nova = LocalTypeNovaColors.current
    var shiftActive by remember { mutableStateOf(false) }

    val row1 = if (shiftActive) {
        listOf('Q', 'W', 'E', 'R', 'T', 'Y', 'U', 'I', 'O', 'P')
    } else {
        listOf('q', 'w', 'e', 'r', 't', 'y', 'u', 'i', 'o', 'p')
    }
    val row2 = if (shiftActive) {
        listOf('A', 'S', 'D', 'F', 'G', 'H', 'J', 'K', 'L', ':')
    } else {
        listOf('a', 's', 'd', 'f', 'g', 'h', 'j', 'k', 'l', ';')
    }
    val row3 = if (shiftActive) {
        listOf('Z', 'X', 'C', 'V', 'B', 'N', 'M', '?', '"')
    } else {
        listOf('z', 'x', 'c', 'v', 'b', 'n', 'm', '-', '\'')
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("virtual_keyboard"),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, nova.cardBorder)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 5.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            if (includeCodeKeys) {
                val numberKeys = listOf('1', '2', '3', '4', '5', '6', '7', '8', '9', '0')
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    numberKeys.forEach { num ->
                        KeyCap(
                            label = num.toString(),
                            isExpected = expectedChar == num,
                            isPressed = lastPressedChar == num,
                            zoneColor = if (showFingerZones) fingerZoneForChar(num).color else null,
                            keyHeightDp = 30,
                            modifier = Modifier.weight(1f),
                            onClick = { onInput(TypingInputEvent.Character(num)) }
                        )
                    }
                }
                val codeSymbols = listOf('(', ')', '{', '}', '[', ']', '=', '+', '<', '>', '#', '_', '/', '|')
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    codeSymbols.forEach { sym ->
                        KeyCap(
                            label = sym.toString(),
                            isExpected = expectedChar == sym,
                            isPressed = lastPressedChar == sym,
                            zoneColor = if (showFingerZones) fingerZoneForChar(sym).color else null,
                            keyHeightDp = 30,
                            modifier = Modifier.weight(1f),
                            onClick = { onInput(TypingInputEvent.Character(sym)) }
                        )
                    }
                }
            }

            // Row 1
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                row1.forEach { ch ->
                    KeyCap(
                        label = ch.toString(),
                        isExpected = expectedChar == ch,
                        isPressed = lastPressedChar == ch.lowercaseChar(),
                        zoneColor = if (showFingerZones) fingerZoneForChar(ch).color else null,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            onInput(TypingInputEvent.Character(ch))
                            if (shiftActive) shiftActive = false
                        }
                    )
                }
            }

            // Row 2
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                row2.forEach { ch ->
                    KeyCap(
                        label = ch.toString(),
                        isExpected = expectedChar == ch,
                        isPressed = lastPressedChar == ch.lowercaseChar(),
                        zoneColor = if (showFingerZones) fingerZoneForChar(ch).color else null,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            onInput(TypingInputEvent.Character(ch))
                            if (shiftActive) shiftActive = false
                        }
                    )
                }
            }

            // Row 3 + Shift + Backspace
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                val needShift = expectedChar != null && (expectedChar.isUpperCase() || expectedChar in listOf(':', '?', '"'))
                ActionKeyCap(
                    label = if (shiftActive) "SHF*" else "SHF",
                    highlighted = needShift || shiftActive,
                    modifier = Modifier.weight(1.3f),
                    testTag = "vk_shift",
                    onClick = { shiftActive = !shiftActive }
                )
                row3.forEach { ch ->
                    KeyCap(
                        label = ch.toString(),
                        isExpected = expectedChar == ch,
                        isPressed = lastPressedChar == ch.lowercaseChar(),
                        zoneColor = if (showFingerZones) fingerZoneForChar(ch).color else null,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            onInput(TypingInputEvent.Character(ch))
                            if (shiftActive) shiftActive = false
                        }
                    )
                }
                ActionKeyCap(
                    label = "DEL",
                    highlighted = false,
                    modifier = Modifier.weight(1.3f),
                    testTag = "vk_backspace",
                    onClick = { onInput(TypingInputEvent.Backspace) }
                )
            }

            // Row 4: Tab + comma + Spacebar + period + Enter
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (includeCodeKeys) {
                    ActionKeyCap(
                        label = "TAB",
                        highlighted = false,
                        modifier = Modifier.weight(1.1f),
                        testTag = "vk_tab",
                        onClick = { onInput(TypingInputEvent.Tab) }
                    )
                }
                KeyCap(
                    label = ",",
                    isExpected = expectedChar == ',',
                    isPressed = lastPressedChar == ',',
                    zoneColor = if (showFingerZones) fingerZoneForChar(',').color else null,
                    modifier = Modifier.weight(0.9f),
                    onClick = { onInput(TypingInputEvent.Character(',')) }
                )

                KeyCap(
                    label = "SPACE",
                    isExpected = expectedChar == ' ',
                    isPressed = lastPressedChar == ' ',
                    zoneColor = if (showFingerZones) ZoneThumb else null,
                    modifier = Modifier.weight(if (includeCodeKeys) 3.8f else 5.2f),
                    testTag = "vk_space",
                    onClick = { onInput(TypingInputEvent.Character(' ')) }
                )

                KeyCap(
                    label = ".",
                    isExpected = expectedChar == '.',
                    isPressed = lastPressedChar == '.',
                    zoneColor = if (showFingerZones) fingerZoneForChar('.').color else null,
                    modifier = Modifier.weight(0.9f),
                    onClick = { onInput(TypingInputEvent.Character('.')) }
                )
                if (includeCodeKeys) {
                    ActionKeyCap(
                        label = "ENT",
                        highlighted = expectedChar == '\n',
                        modifier = Modifier.weight(1.2f),
                        testTag = "vk_enter",
                        onClick = { onInput(TypingInputEvent.Enter) }
                    )
                }
            }

            if (showFingerZones) {
                Text(
                    text = "Finger-zone colors: touch-typing learning guidance",
                    style = MaterialTheme.typography.labelSmall,
                    color = nova.textMuted,
                    maxLines = 1,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun KeyCap(
    label: String,
    isExpected: Boolean,
    isPressed: Boolean,
    zoneColor: Color?,
    modifier: Modifier = Modifier,
    keyHeightDp: Int = 33,
    testTag: String = "vk_key_$label",
    onClick: () -> Unit
) {
    val nova = LocalTypeNovaColors.current
    val bgColor by animateColorAsState(
        targetValue = when {
            isPressed -> nova.neonCyan.copy(alpha = 0.35f)
            isExpected -> nova.neonCyan.copy(alpha = 0.24f)
            else -> nova.cardElevated
        },
        label = "keyBg"
    )
    val borderColor = when {
        isExpected -> nova.neonCyan
        zoneColor != null -> zoneColor.copy(alpha = 0.55f)
        else -> nova.cardBorder
    }

    Box(
        modifier = modifier
            .height(keyHeightDp.dp)
            .clip(RoundedCornerShape(7.dp))
            .background(bgColor)
            .border(if (isExpected) 1.5.dp else 1.dp, borderColor, RoundedCornerShape(7.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
            .semantics { contentDescription = "Key $label" },
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = label,
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = if (label.length > 2) 11.sp else 13.sp,
                fontWeight = if (isExpected) FontWeight.Bold else FontWeight.Medium,
                color = if (isExpected) nova.neonCyan else MaterialTheme.colorScheme.onSurface
            )
            if (zoneColor != null && label.length == 1) {
                Spacer(modifier = Modifier.height(1.dp))
                Box(
                    modifier = Modifier
                        .width(12.dp)
                        .height(2.dp)
                        .background(zoneColor, RoundedCornerShape(1.dp))
                )
            }
        }
    }
}

@Composable
private fun ActionKeyCap(
    label: String,
    highlighted: Boolean,
    modifier: Modifier = Modifier,
    testTag: String,
    onClick: () -> Unit
) {
    val nova = LocalTypeNovaColors.current
    Box(
        modifier = modifier
            .height(33.dp)
            .clip(RoundedCornerShape(7.dp))
            .background(if (highlighted) nova.electricPurple.copy(alpha = 0.28f) else nova.cardElevated)
            .border(
                width = if (highlighted) 1.5.dp else 1.dp,
                color = if (highlighted) nova.electricPurple else nova.cardBorder,
                shape = RoundedCornerShape(7.dp)
            )
            .clickable(onClick = onClick)
            .testTag(testTag)
            .semantics { contentDescription = "$label key" },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = if (highlighted) nova.neonCyan else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

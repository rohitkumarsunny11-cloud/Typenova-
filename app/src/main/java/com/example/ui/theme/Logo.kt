package com.example.ui.theme

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun TypeNovaMark(
    modifier: Modifier = Modifier,
    size: Dp = 38.dp
) {
    val nova = LocalTypeNovaColors.current
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height

        // Outer keycap frame
        drawRoundRect(
            brush = Brush.linearGradient(
                colors = listOf(nova.neonCyan, nova.electricBlue, nova.electricPurple),
                start = Offset.Zero,
                end = Offset(w, h)
            ),
            topLeft = Offset(w * 0.06f, h * 0.06f),
            size = Size(w * 0.88f, h * 0.88f),
            cornerRadius = CornerRadius(w * 0.24f, h * 0.24f),
            style = Stroke(width = w * 0.075f)
        )

        // Inner keycap bevel
        drawRoundRect(
            color = nova.neonCyan.copy(alpha = 0.14f),
            topLeft = Offset(w * 0.14f, h * 0.14f),
            size = Size(w * 0.72f, h * 0.72f),
            cornerRadius = CornerRadius(w * 0.16f, h * 0.16f)
        )

        // Spacecraft cursor chevron inside keycap
        val chevron = Path().apply {
            moveTo(w * 0.50f, h * 0.24f)
            lineTo(w * 0.72f, h * 0.68f)
            lineTo(w * 0.50f, h * 0.57f)
            lineTo(w * 0.28f, h * 0.68f)
            close()
        }
        drawPath(
            path = chevron,
            brush = Brush.verticalGradient(
                colors = listOf(nova.neonCyan, nova.electricPurple)
            )
        )

        // Blinking cursor bar at bottom of keycap
        drawLine(
            color = nova.neonCyan,
            start = Offset(w * 0.36f, h * 0.77f),
            end = Offset(w * 0.64f, h * 0.77f),
            strokeWidth = w * 0.065f,
            cap = StrokeCap.Round
        )
    }
}

@Composable
fun TypeNovaLogo(
    modifier: Modifier = Modifier,
    showTagline: Boolean = false,
    compact: Boolean = false,
    onDarkSurface: Boolean = false
) {
    val nova = LocalTypeNovaColors.current
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        TypeNovaMark(size = if (compact) 32.dp else 40.dp)
        Spacer(modifier = Modifier.width(10.dp))
        Column(verticalArrangement = Arrangement.Center) {
            Text(
                text = buildAnnotatedString {
                    withStyle(
                        SpanStyle(
                            color = if (onDarkSurface) androidx.compose.ui.graphics.Color.White else MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold
                        )
                    ) {
                        append("Type")
                    }
                    withStyle(
                        SpanStyle(
                            color = nova.neonCyan,
                            fontWeight = FontWeight.Bold
                        )
                    ) {
                        append("Nova")
                    }
                },
                fontFamily = SpaceGroteskFontFamily,
                fontSize = if (compact) 18.sp else 22.sp,
                lineHeight = if (compact) 20.sp else 24.sp
            )
            if (showTagline) {
                Text(
                    text = "Master Your Speed. Level Up Your Skills.",
                    style = MaterialTheme.typography.labelSmall,
                    color = nova.textMuted
                )
            }
        }
    }
}

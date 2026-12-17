package com.vedic.clock.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.drawText
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vedic.clock.data.Nakshatras
import com.vedic.clock.ui.theme.AccentCyan
import com.vedic.clock.ui.theme.NakshatraHighlight
import com.vedic.clock.ui.theme.TextMuted
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.sin

/**
 * Compose Canvas drawing of the classical 27-Nakshatra wheel, with the
 * current Nakshatra highlighted. Tick marks + short labels are drawn for
 * all 27 positions.
 *
 * TIER 1 3D: the wheel is rendered on a [graphicsLayer] with perspective
 * (rotationX/rotationY + cameraDistance), so it reads as a disc tilted in
 * space rather than a flat 2D drawing. The user can drag to "spin" the
 * tilt; it eases back to a resting tilt when released.
 */
@Composable
fun NakshatraWheel(
    currentNakshatraIndex: Int,
    moonDegreeInWheel: Double, // 0..360, absolute sidereal moon longitude, for the pointer
    modifier: Modifier = Modifier
) {
    val textMeasurer = rememberTextMeasurer()
    val scope = rememberCoroutineScope()

    // Resting tilt gives the disc a subtle "viewed from above" perspective
    // even without user interaction.
    val restTiltX = -18f
    val tiltX = remember { Animatable(restTiltX) }
    val tiltY = remember { Animatable(0f) }
    var isDragging by remember { mutableStateOf(false) }

    LaunchedEffect(isDragging) {
        if (!isDragging) {
            launch { tiltX.animateTo(restTiltX, tween(600)) }
            launch { tiltY.animateTo(0f, tween(600)) }
        }
    }

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .padding(16.dp)
            .graphicsLayer {
                rotationX = tiltX.value
                rotationY = tiltY.value
                cameraDistance = 24f * density // higher = subtler perspective
                shadowElevation = 24f
            }
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragStart = { isDragging = true },
                    onDragEnd = { isDragging = false },
                    onDragCancel = { isDragging = false }
                ) { change, dragAmount ->
                    change.consume()
                    scope.launch {
                        tiltX.snapTo((tiltX.value - dragAmount.y * 0.25f).coerceIn(-55f, 35f))
                        tiltY.snapTo((tiltY.value + dragAmount.x * 0.25f).coerceIn(-45f, 45f))
                    }
                }
            }
    ) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val outerRadius = size.minDimension / 2f * 0.92f
        val tickInnerRadius = outerRadius * 0.86f
        val labelRadius = outerRadius * 1.02f
        val ringRadius = outerRadius * 0.78f

        // Base ring
        drawCircle(
            color = Color.White.copy(alpha = 0.12f),
            radius = ringRadius,
            center = center,
            style = Stroke(width = 2f)
        )

        // 27 sector ticks + labels
        for (i in 0 until 27) {
            val startDeg = i * Nakshatras.SPAN_DEGREES
            val angleRad = Math.toRadians(startDeg - 90.0) // -90 so index 0 starts at top

            val tickStart = Offset(
                x = center.x + (tickInnerRadius * cos(angleRad)).toFloat(),
                y = center.y + (tickInnerRadius * sin(angleRad)).toFloat()
            )
            val tickEnd = Offset(
                x = center.x + (outerRadius * cos(angleRad)).toFloat(),
                y = center.y + (outerRadius * sin(angleRad)).toFloat()
            )

            val isCurrent = i == currentNakshatraIndex
            drawLine(
                color = if (isCurrent) NakshatraHighlight else Color.White.copy(alpha = 0.35f),
                start = tickStart,
                end = tickEnd,
                strokeWidth = if (isCurrent) 5f else 2f
            )

            if (isCurrent) {
                // Highlight arc segment for the current Nakshatra's full span
                drawArc(
                    color = NakshatraHighlight.copy(alpha = 0.18f),
                    startAngle = (startDeg - 90.0).toFloat(),
                    sweepAngle = Nakshatras.SPAN_DEGREES.toFloat(),
                    useCenter = true,
                    topLeft = Offset(center.x - ringRadius, center.y - ringRadius),
                    size = androidx.compose.ui.geometry.Size(ringRadius * 2, ringRadius * 2)
                )
            }

            // Label (short 3-letter-ish abbreviation to avoid clutter) every position
            val midAngleRad = Math.toRadians(startDeg + Nakshatras.SPAN_DEGREES / 2.0 - 90.0)
            val labelPos = Offset(
                x = center.x + (labelRadius * cos(midAngleRad)).toFloat(),
                y = center.y + (labelRadius * sin(midAngleRad)).toFloat()
            )
            val name = Nakshatras.names[i]
            val abbrev = if (name.length > 4) name.take(4) else name

            val textLayout = textMeasurer.measure(
                text = abbrev,
                style = androidx.compose.ui.text.TextStyle(
                    color = if (isCurrent) NakshatraHighlight else TextMuted,
                    fontSize = 8.sp,
                    textAlign = TextAlign.Center
                )
            )
            drawText(
                textLayoutResult = textLayout,
                topLeft = Offset(
                    x = labelPos.x - textLayout.size.width / 2f,
                    y = labelPos.y - textLayout.size.height / 2f
                )
            )
        }

        // Moon pointer — a small dot at the exact sidereal degree
        val moonAngleRad = Math.toRadians(moonDegreeInWheel - 90.0)
        val moonPos = Offset(
            x = center.x + (ringRadius * cos(moonAngleRad)).toFloat(),
            y = center.y + (ringRadius * sin(moonAngleRad)).toFloat()
        )
        drawCircle(color = AccentCyan, radius = 8f, center = moonPos)
        drawCircle(color = AccentCyan.copy(alpha = 0.3f), radius = 16f, center = moonPos)
    }
}

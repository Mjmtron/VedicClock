package com.vedic.clock.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import com.vedic.clock.ui.theme.AccentCyan
import com.vedic.clock.ui.theme.BackgroundNavy
import com.vedic.clock.ui.theme.PrimaryGold
import kotlin.random.Random

private data class Star(val x: Float, val y: Float, val radius: Float, val alpha: Float)

/**
 * TIER 2: a layered parallax starfield. Three star layers at different
 * "depths" drift by different amounts as [rememberDeviceTilt] changes,
 * giving a sense of 3D depth purely from 2D Canvas drawing + differential
 * motion — no 3D engine required. Meant to sit behind all screen content.
 */
@Composable
fun ParallaxStarfield(modifier: Modifier = Modifier) {
    val tilt = rememberDeviceTilt()

    // Layers: far (small, dim, barely moves) -> near (bigger, brighter, moves more)
    val farStars = remember { generateStars(seed = 1, count = 90, minR = 0.6f, maxR = 1.2f, minA = 0.15f, maxA = 0.35f) }
    val midStars = remember { generateStars(seed = 2, count = 50, minR = 1.0f, maxR = 1.8f, minA = 0.25f, maxA = 0.5f) }
    val nearStars = remember { generateStars(seed = 3, count = 22, minR = 1.6f, maxR = 2.6f, minA = 0.4f, maxA = 0.75f) }

    Canvas(modifier = modifier.fillMaxSize()) {
        // Base radial gradient for depth instead of a flat fill.
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(
                    BackgroundNavy.copy(alpha = 1f).let { lighten(it, 0.06f) },
                    BackgroundNavy
                ),
                center = Offset(size.width * 0.5f, size.height * 0.35f),
                radius = size.maxDimension * 0.8f
            )
        )

        drawStarLayer(farStars, parallaxX = tilt.x * 6f, parallaxY = tilt.y * 6f, color = Color.White)
        drawStarLayer(midStars, parallaxX = tilt.x * 16f, parallaxY = tilt.y * 16f, color = AccentCyan)
        drawStarLayer(nearStars, parallaxX = tilt.x * 32f, parallaxY = tilt.y * 32f, color = PrimaryGold)
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawStarLayer(
    stars: List<Star>,
    parallaxX: Float,
    parallaxY: Float,
    color: Color
) {
    for (star in stars) {
        val cx = ((star.x * size.width) + parallaxX).mod(size.width)
        val cy = ((star.y * size.height) + parallaxY).mod(size.height)
        drawCircle(
            color = color.copy(alpha = star.alpha),
            radius = star.radius.dpToPx(this),
            center = Offset(cx, cy)
        )
    }
}

private fun Float.dpToPx(scope: androidx.compose.ui.graphics.drawscope.DrawScope): Float =
    with(scope) { this@dpToPx.dp.toPx() }

private val Float.dp: androidx.compose.ui.unit.Dp
    get() = androidx.compose.ui.unit.Dp(this)

private fun generateStars(
    seed: Int,
    count: Int,
    minR: Float,
    maxR: Float,
    minA: Float,
    maxA: Float
): List<Star> {
    val rnd = Random(seed)
    return List(count) {
        Star(
            x = rnd.nextFloat(),
            y = rnd.nextFloat(),
            radius = minR + rnd.nextFloat() * (maxR - minR),
            alpha = minA + rnd.nextFloat() * (maxA - minA)
        )
    }
}

private fun lighten(color: Color, amount: Float): Color = Color(
    red = (color.red + amount).coerceIn(0f, 1f),
    green = (color.green + amount).coerceIn(0f, 1f),
    blue = (color.blue + amount).coerceIn(0f, 1f),
    alpha = color.alpha
)

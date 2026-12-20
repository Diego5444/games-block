package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import com.example.model.AnimationLevel
import com.example.ui.theme.AmethystPrimary
import com.example.ui.theme.DiamondPrimary
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.RubyPrimary
import com.example.ui.theme.SapphirePrimary
import com.example.ui.theme.TopazPrimary
import com.example.ui.theme.WoodGoldAccent
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private data class FloatingSquareSpec(
    val xFraction: Float,
    val startYFraction: Float,
    val sizeDp: Float,
    val speedFactor: Float,
    val driftAmplitude: Float,
    val driftFreq: Float,
    val baseRotation: Float,
    val rotSpeed: Float,
    val alpha: Float,
    val color: Color,
    val phaseOffset: Float
)

private data class AmbientBurstSpec(
    val centerXFraction: Float,
    val centerYFraction: Float,
    val cycleOffset: Float,
    val maxRadiusDp: Float,
    val color: Color,
    val shardCount: Int
)

private data class TwinkleStarSpec(
    val xFraction: Float,
    val yFraction: Float,
    val sizeDp: Float,
    val color: Color,
    val phaseOffset: Float,
    val speedMultiplier: Float
)

/**
 * AnimatedGemBackdrop renders clearly visible, detailed faceted gem squares,
 * ambient glowing light orbs, twinkling 4-point sparkles, and periodic
 * multi-ring explosion bursts with flying mini-block shards behind screens.
 */
@Composable
fun AnimatedGemBackdrop(
    modifier: Modifier = Modifier,
    animationLevel: AnimationLevel = AnimationLevel.FULL,
    intensity: Float = 1f
) {
    val palette = remember {
        listOf(
            WoodGoldAccent,
            RubyPrimary,
            SapphirePrimary,
            EmeraldPrimary,
            TopazPrimary,
            AmethystPrimary,
            DiamondPrimary
        )
    }

    val squareCount = when (animationLevel) {
        AnimationLevel.FULL -> 22
        AnimationLevel.BALANCED -> 14
        AnimationLevel.REDUCED -> 8
    }

    val squares = remember(squareCount) {
        val rng = Random(4207)
        List(squareCount) { idx ->
            FloatingSquareSpec(
                xFraction = rng.nextFloat().coerceIn(0.04f, 0.96f),
                startYFraction = rng.nextFloat(),
                sizeDp = 22f + rng.nextFloat() * 34f,
                speedFactor = 0.28f + rng.nextFloat() * 0.58f,
                driftAmplitude = 0.018f + rng.nextFloat() * 0.036f,
                driftFreq = 1f + rng.nextInt(3).toFloat(),
                baseRotation = rng.nextFloat() * 360f,
                rotSpeed = (if (idx % 2 == 0) 1f else -1f) * (22f + rng.nextFloat() * 38f),
                alpha = 0.20f + rng.nextFloat() * 0.16f,
                color = palette[idx % palette.size],
                phaseOffset = rng.nextFloat() * (2f * PI.toFloat())
            )
        }
    }

    val bursts = remember(animationLevel) {
        when (animationLevel) {
            AnimationLevel.FULL -> listOf(
                AmbientBurstSpec(0.16f, 0.19f, 0.02f, 96f, WoodGoldAccent, 10),
                AmbientBurstSpec(0.84f, 0.22f, 0.20f, 88f, SapphirePrimary, 8),
                AmbientBurstSpec(0.18f, 0.58f, 0.38f, 82f, AmethystPrimary, 8),
                AmbientBurstSpec(0.82f, 0.72f, 0.56f, 102f, RubyPrimary, 10),
                AmbientBurstSpec(0.26f, 0.84f, 0.74f, 86f, EmeraldPrimary, 8),
                AmbientBurstSpec(0.70f, 0.42f, 0.88f, 78f, TopazPrimary, 8)
            )
            AnimationLevel.BALANCED -> listOf(
                AmbientBurstSpec(0.18f, 0.22f, 0.08f, 90f, WoodGoldAccent, 8),
                AmbientBurstSpec(0.82f, 0.74f, 0.45f, 92f, RubyPrimary, 8),
                AmbientBurstSpec(0.78f, 0.26f, 0.75f, 82f, SapphirePrimary, 6)
            )
            AnimationLevel.REDUCED -> emptyList()
        }
    }

    val starCount = when (animationLevel) {
        AnimationLevel.FULL -> 18
        AnimationLevel.BALANCED -> 10
        AnimationLevel.REDUCED -> 5
    }

    val stars = remember(starCount) {
        val rng = Random(9183)
        List(starCount) { idx ->
            TwinkleStarSpec(
                xFraction = rng.nextFloat().coerceIn(0.05f, 0.95f),
                yFraction = rng.nextFloat().coerceIn(0.05f, 0.95f),
                sizeDp = 5f + rng.nextFloat() * 7f,
                color = if (idx % 3 == 0) Color.White else palette[idx % palette.size],
                phaseOffset = rng.nextFloat() * (2f * PI.toFloat()),
                speedMultiplier = 1f + rng.nextInt(3).toFloat()
            )
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "gem_backdrop_transition")
    val clock by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = if (animationLevel == AnimationLevel.REDUCED) 26000 else 14000,
                easing = LinearEasing
            ),
            repeatMode = RepeatMode.Restart
        ),
        label = "backdrop_clock"
    )

    val burstClock by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "burst_clock"
    )

    val clampedIntensity = intensity.coerceIn(0.25f, 1.35f)

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val density = this.density

        // 1. Subtle drifting geometric block grid in the deep background
        val gridStepPx = 56f * density
        val gridShiftY = (clock * gridStepPx) % gridStepPx
        val gridColor = WoodGoldAccent.copy(alpha = (0.045f * clampedIntensity).coerceAtMost(0.08f))
        var gx = 0f
        while (gx <= w) {
            drawLine(
                color = gridColor,
                start = Offset(gx, 0f),
                end = Offset(gx, h),
                strokeWidth = 1f * density
            )
            gx += gridStepPx
        }
        var gy = -gridStepPx + gridShiftY
        while (gy <= h + gridStepPx) {
            drawLine(
                color = gridColor,
                start = Offset(0f, gy),
                end = Offset(w, gy),
                strokeWidth = 1f * density
            )
            gy += gridStepPx
        }

        // 2. Warm luminous ambient orbs with subtle breathing motion
        val orbPulse = 0.88f + 0.16f * sin(clock * 2f * PI.toFloat() * 2f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    WoodGoldAccent.copy(alpha = (0.16f * clampedIntensity * orbPulse).coerceAtMost(0.26f)),
                    WoodGoldAccent.copy(alpha = (0.06f * clampedIntensity).coerceAtMost(0.12f)),
                    Color.Transparent
                ),
                center = Offset(w * 0.20f, h * 0.18f),
                radius = w * 0.62f
            ),
            radius = w * 0.62f,
            center = Offset(w * 0.20f, h * 0.18f)
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    SapphirePrimary.copy(alpha = (0.15f * clampedIntensity * orbPulse).coerceAtMost(0.24f)),
                    AmethystPrimary.copy(alpha = (0.05f * clampedIntensity).coerceAtMost(0.10f)),
                    Color.Transparent
                ),
                center = Offset(w * 0.84f, h * 0.80f),
                radius = w * 0.60f
            ),
            radius = w * 0.60f,
            center = Offset(w * 0.84f, h * 0.80f)
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    RubyPrimary.copy(alpha = (0.10f * clampedIntensity).coerceAtMost(0.18f)),
                    Color.Transparent
                ),
                center = Offset(w * 0.82f, h * 0.22f),
                radius = w * 0.45f
            ),
            radius = w * 0.45f,
            center = Offset(w * 0.82f, h * 0.22f)
        )

        // 3. Detailed faceted gem squares drifting upward with glow & bevel edges
        squares.forEach { sq ->
            val progress = (sq.startYFraction - clock * sq.speedFactor).let { raw ->
                ((raw % 1f) + 1f) % 1f
            }
            val px = (sq.xFraction + sin(clock * 2f * PI.toFloat() * sq.driftFreq + sq.phaseOffset) * sq.driftAmplitude) * w
            val py = -0.10f * h + progress * (1.20f * h)
            val squarePx = sq.sizeDp * density
            val angle = sq.baseRotation + clock * sq.rotSpeed
            val edgeFade = sin(progress * PI.toFloat()).coerceIn(0f, 1f)
            val finalAlpha = (sq.alpha * clampedIntensity * (0.45f + edgeFade * 0.55f)).coerceIn(0f, 0.42f)

            drawFacetedGemSquare(
                center = Offset(px, py),
                sizePx = squarePx,
                angleDeg = angle,
                color = sq.color,
                alpha = finalAlpha,
                density = density
            )
        }

        // 4. Twinkling 4-point star sparkles scattered across the scene
        stars.forEach { st ->
            val wave = sin(clock * 2f * PI.toFloat() * st.speedMultiplier + st.phaseOffset)
            val twinkle = ((wave + 1f) * 0.5f).coerceIn(0f, 1f)
            val alpha = (twinkle * twinkle * 0.62f * clampedIntensity).coerceIn(0f, 0.72f)
            if (alpha > 0.04f) {
                val r = st.sizeDp * density * (0.65f + twinkle * 0.55f)
                drawFourPointStar(
                    center = Offset(st.xFraction * w, st.yFraction * h),
                    outerRadius = r,
                    innerRadius = r * 0.28f,
                    color = st.color.copy(alpha = alpha)
                )
            }
        }

        // 5. Multi-ring gem explosion bursts with radial trails & flying faceted shards
        bursts.forEach { burst ->
            val phase = (burstClock + burst.cycleOffset) % 1f
            // Active for 55% of the cycle so multiple soft explosions stay visible across the screen
            if (phase < 0.55f) {
                val t = phase / 0.55f
                val eased = 1f - (1f - t) * (1f - t) * (1f - t) // crisp pop then smooth slow-down
                val fade = (1f - t).coerceIn(0f, 1f)
                val burstAlpha = (fade * clampedIntensity).coerceIn(0f, 1f)
                val cx = w * burst.centerXFraction
                val cy = h * burst.centerYFraction
                val maxR = burst.maxRadiusDp * density
                val ringR = maxR * eased

                // Soft glowing center bloom
                if (t < 0.50f) {
                    val flashT = t / 0.50f
                    val flashAlpha = ((1f - flashT) * 0.42f * clampedIntensity).coerceIn(0f, 0.50f)
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color.White.copy(alpha = flashAlpha),
                                burst.color.copy(alpha = flashAlpha * 0.7f),
                                Color.Transparent
                            ),
                            center = Offset(cx, cy),
                            radius = maxR * 0.48f * (0.35f + flashT)
                        ),
                        radius = maxR * 0.48f * (0.35f + flashT),
                        center = Offset(cx, cy)
                    )
                }

                // Primary expanding shockwave ring
                drawCircle(
                    color = burst.color.copy(alpha = (burstAlpha * 0.58f).coerceAtMost(0.68f)),
                    radius = ringR,
                    center = Offset(cx, cy),
                    style = Stroke(width = ((4.0f - 2.6f * t) * density).coerceAtLeast(1f))
                )

                // Secondary crisp inner white/gold shockwave ring
                val innerR = ringR * 0.74f
                if (innerR > 4f) {
                    drawCircle(
                        color = Color.White.copy(alpha = (burstAlpha * 0.36f).coerceAtMost(0.45f)),
                        radius = innerR,
                        center = Offset(cx, cy),
                        style = Stroke(width = ((2.2f - 1.4f * t) * density).coerceAtLeast(0.8f))
                    )
                }

                // Flying faceted square shards with glowing radial trails
                val shardSize = (11.5f - 5.5f * t) * density
                for (i in 0 until burst.shardCount) {
                    val angleRad = (i.toFloat() / burst.shardCount) * (2f * PI.toFloat()) + burst.cycleOffset * 6f
                    val dirX = cos(angleRad)
                    val dirY = sin(angleRad)
                    val dist = maxR * (0.16f + 1.05f * eased)
                    val tailDist = (dist - maxR * 0.24f * (1f - t)).coerceAtLeast(0f)

                    val sx = cx + dirX * dist
                    val sy = cy + dirY * dist
                    val tx = cx + dirX * tailDist
                    val ty = cy + dirY * tailDist

                    // Speed trail line
                    drawLine(
                        color = burst.color.copy(alpha = (burstAlpha * 0.42f).coerceAtMost(0.52f)),
                        start = Offset(tx, ty),
                        end = Offset(sx, sy),
                        strokeWidth = ((2.2f - 1.2f * t) * density).coerceAtLeast(0.8f)
                    )

                    // Mini beveled gem shard
                    val shardAlpha = (burstAlpha * 0.72f).coerceAtMost(0.78f)
                    val corner = CornerRadius(shardSize * 0.22f, shardSize * 0.22f)
                    val topLeft = Offset(sx - shardSize / 2f, sy - shardSize / 2f)
                    rotate(degrees = t * 190f + i * 32f, pivot = Offset(sx, sy)) {
                        drawRoundRect(
                            color = burst.color.copy(alpha = shardAlpha),
                            topLeft = topLeft,
                            size = Size(shardSize, shardSize),
                            cornerRadius = corner
                        )
                        drawRoundRect(
                            color = Color.White.copy(alpha = shardAlpha * 0.65f),
                            topLeft = topLeft,
                            size = Size(shardSize, shardSize),
                            cornerRadius = corner,
                            style = Stroke(width = 1f * density)
                        )
                    }

                    // Companion tiny bright spark dot slightly offset
                    val sparkDist = maxR * (0.10f + 0.78f * eased)
                    val sparkAngle = angleRad + 0.22f
                    drawCircle(
                        color = Color.White.copy(alpha = (burstAlpha * 0.55f).coerceAtMost(0.62f)),
                        radius = (2.4f - 1.2f * t).coerceAtLeast(0.8f) * density,
                        center = Offset(cx + cos(sparkAngle) * sparkDist, cy + sin(sparkAngle) * sparkDist)
                    )
                }
            }
        }
    }
}

private fun DrawScope.drawFacetedGemSquare(
    center: Offset,
    sizePx: Float,
    angleDeg: Float,
    color: Color,
    alpha: Float,
    density: Float
) {
    val half = sizePx / 2f
    val topLeft = Offset(center.x - half, center.y - half)
    val outerCorner = CornerRadius(sizePx * 0.20f, sizePx * 0.20f)
    val innerSize = sizePx * 0.54f
    val innerHalf = innerSize / 2f
    val innerTopLeft = Offset(center.x - innerHalf, center.y - innerHalf)
    val innerCorner = CornerRadius(innerSize * 0.16f, innerSize * 0.16f)

    // Soft ambient halo glow behind each floating block
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                color.copy(alpha = (alpha * 0.45f).coerceAtMost(0.24f)),
                Color.Transparent
            ),
            center = center,
            radius = sizePx * 0.95f
        ),
        radius = sizePx * 0.95f,
        center = center
    )

    rotate(degrees = angleDeg, pivot = center) {
        // Gradient block body
        drawRoundRect(
            brush = Brush.linearGradient(
                colors = listOf(
                    Color.White.copy(alpha = (alpha * 0.72f).coerceAtMost(0.30f)),
                    color.copy(alpha = alpha),
                    color.copy(alpha = (alpha * 0.55f).coerceAtMost(0.22f))
                ),
                start = topLeft,
                end = Offset(center.x + half, center.y + half)
            ),
            topLeft = topLeft,
            size = Size(sizePx, sizePx),
            cornerRadius = outerCorner
        )

        // Bevel diagonal facet lines connecting outer corners to inner table facet
        val bevelColor = Color.White.copy(alpha = (alpha * 0.65f).coerceAtMost(0.35f))
        val bevelStroke = 1.1f * density
        val inset = sizePx * 0.08f
        drawLine(bevelColor, Offset(topLeft.x + inset, topLeft.y + inset), Offset(innerTopLeft.x, innerTopLeft.y), bevelStroke)
        drawLine(bevelColor, Offset(topLeft.x + sizePx - inset, topLeft.y + inset), Offset(innerTopLeft.x + innerSize, innerTopLeft.y), bevelStroke)
        drawLine(color.copy(alpha = (alpha * 0.85f).coerceAtMost(0.40f)), Offset(topLeft.x + inset, topLeft.y + sizePx - inset), Offset(innerTopLeft.x, innerTopLeft.y + innerSize), bevelStroke)
        drawLine(color.copy(alpha = (alpha * 0.85f).coerceAtMost(0.40f)), Offset(topLeft.x + sizePx - inset, topLeft.y + sizePx - inset), Offset(innerTopLeft.x + innerSize, innerTopLeft.y + innerSize), bevelStroke)

        // Inner raised facet square
        drawRoundRect(
            color = Color.White.copy(alpha = (alpha * 0.34f).coerceAtMost(0.20f)),
            topLeft = innerTopLeft,
            size = Size(innerSize, innerSize),
            cornerRadius = innerCorner
        )
        drawRoundRect(
            color = Color.White.copy(alpha = (alpha * 0.72f).coerceAtMost(0.38f)),
            topLeft = innerTopLeft,
            size = Size(innerSize, innerSize),
            cornerRadius = innerCorner,
            style = Stroke(width = 1.0f * density)
        )

        // Crisp luminous outer border
        drawRoundRect(
            color = color.copy(alpha = (alpha * 1.55f).coerceAtMost(0.62f)),
            topLeft = topLeft,
            size = Size(sizePx, sizePx),
            cornerRadius = outerCorner,
            style = Stroke(width = 1.6f * density)
        )

        // Specular gleam bar at top-left edge
        drawRoundRect(
            color = Color.White.copy(alpha = (alpha * 1.15f).coerceAtMost(0.55f)),
            topLeft = Offset(innerTopLeft.x + innerSize * 0.14f, innerTopLeft.y + innerSize * 0.14f),
            size = Size(innerSize * 0.44f, innerSize * 0.18f),
            cornerRadius = CornerRadius(innerSize * 0.09f, innerSize * 0.09f)
        )
    }
}

private fun DrawScope.drawFourPointStar(
    center: Offset,
    outerRadius: Float,
    innerRadius: Float,
    color: Color
) {
    val path = Path().apply {
        moveTo(center.x, center.y - outerRadius)
        quadraticTo(center.x + innerRadius * 0.4f, center.y - innerRadius * 0.4f, center.x + outerRadius, center.y)
        quadraticTo(center.x + innerRadius * 0.4f, center.y + innerRadius * 0.4f, center.x, center.y + outerRadius)
        quadraticTo(center.x - innerRadius * 0.4f, center.y + innerRadius * 0.4f, center.x - outerRadius, center.y)
        quadraticTo(center.x - innerRadius * 0.4f, center.y - innerRadius * 0.4f, center.x, center.y - outerRadius)
        close()
    }
    drawPath(path = path, color = color)
}

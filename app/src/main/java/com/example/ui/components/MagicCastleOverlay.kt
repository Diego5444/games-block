package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AnimationLevel
import com.example.model.BoardTheme
import com.example.model.CharacterSkin
import com.example.model.RoundOutcome
import com.example.ui.theme.BlixoraGoldBright
import com.example.ui.theme.BlixoraGoldHighlight
import com.example.ui.theme.BlixoraGoldMain
import com.example.ui.theme.BlixoraMagentaGlow
import com.example.ui.theme.BlixoraNightDeep
import com.example.ui.theme.BlixoraVioletAura
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private fun BoardTheme.backdropDrawableRes(): Int = when (this) {
    BoardTheme.MAGIC_CASTLE -> R.drawable.bg_map_castle
    BoardTheme.ENCHANTED_FOREST -> R.drawable.bg_map_forest
    BoardTheme.CRYSTAL_CAVERN -> R.drawable.bg_map_crystal
    BoardTheme.VOLCANO_FORGE -> R.drawable.bg_map_volcano
    BoardTheme.GOLDEN_DESERT -> R.drawable.bg_map_desert
    BoardTheme.SKY_CITADEL -> R.drawable.bg_map_sky
}

/**
 * Full-screen animated backdrop for all 6 Blixora realms.
 * Renders the realm illustration plus custom atmospheric particles & lighting:
 * glowing moon halo, lantern flicker, potion pulse, and unique drifting effects per realm.
 */
@Composable
fun RealmBackdrop(
    boardTheme: BoardTheme,
    animationLevel: AnimationLevel = AnimationLevel.FULL,
    modifier: Modifier = Modifier
) {
    val amp = when (animationLevel) {
        AnimationLevel.FULL -> 1f
        AnimationLevel.BALANCED -> 0.65f
        AnimationLevel.REDUCED -> 0.30f
    }
    val loop = rememberInfiniteTransition(label = "realm_bg_loop")
    // Continuous 0..1 linear progress for seamless falling snow, rising embers, and drifting particles
    val particleProgress by loop.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(16000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "realm_particle_progress"
    )
    // Smooth back-and-forth sway for 3D-like parallax camera drift on the castle/realm background
    val cameraPhase by loop.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(14000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "realm_camera_phase"
    )
    // Fast pulse phase for glowing moon, lantern, potion & twinkles
    val glowPhase by loop.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(5200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "realm_glow_phase"
    )

    // Precompute deterministic particle seeds so nothing allocates per frame
    val snowFlakes = remember {
        List(30) { i ->
            ParticleSeed(
                xFrac = ((i * 37 + 13) % 97) / 97f,
                yOffset = ((i * 53 + 7) % 100) / 100f,
                speed = if (i % 5 == 0) 3f else if (i % 2 == 0) 2f else 1f,
                sizePx = if (i % 5 == 0) 11f + (i % 4) * 2.2f else if (i % 2 == 0) 6.5f + (i % 3) * 1.4f else 3.6f + (i % 3) * 0.9f,
                swayAmp = 14f + (i % 5) * 6f,
                swayFreq = 1f + (i % 3) * 0.5f,
                rotSpeed = if (i % 2 == 0) 1f else -1f,
                phaseOffset = i * 0.73f,
                depthLayer = if (i % 5 == 0) 2 else if (i % 2 == 0) 1 else 0
            )
        }
    }
    val ambientParticles = remember {
        List(28) { i ->
            ParticleSeed(
                xFrac = ((i * 41 + 19) % 97) / 97f,
                yOffset = ((i * 61 + 11) % 100) / 100f,
                speed = if (i % 4 == 0) 3f else if (i % 2 == 0) 2f else 1f,
                sizePx = 3.2f + (i % 5) * 1.5f,
                swayAmp = 10f + (i % 4) * 5f,
                swayFreq = 1f + (i % 3) * 0.6f,
                rotSpeed = if (i % 2 == 0) 1f else -1f,
                phaseOffset = i * 0.89f,
                depthLayer = i % 3
            )
        }
    }

    // Gentle 3D diorama camera pan & subtle perspective tilt (edges always covered by overscale)
    val camSwayX = sin(cameraPhase) * amp
    val camSwayY = cos(cameraPhase * 2f) * amp

    Box(modifier = modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = boardTheme.backdropDrawableRes()),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    val overscale = 1.16f + (sin(cameraPhase * 0.5f) * 0.015f * amp)
                    scaleX = overscale
                    scaleY = overscale
                    translationX = camSwayX * 18.dp.toPx()
                    translationY = camSwayY * 7.dp.toPx()
                    rotationY = camSwayX * 2.6f
                    rotationZ = camSwayX * 0.5f
                    cameraDistance = 18f * density
                }
        )

        Canvas(modifier = Modifier.fillMaxSize()) {
            // Subtle foreground parallax offset opposite to slight background tilt for real 3D depth
            val bgParallaxX = camSwayX * 14.dp.toPx()
            val fgParallaxX = camSwayX * 28.dp.toPx()

            val moonPulse = 0.88f + sin(glowPhase * 1.4f) * 0.14f * amp
            val moonCenter = Offset(
                size.width * 0.50f + bgParallaxX * 0.7f,
                size.height * boardTheme.moonPosY + camSwayY * 4.dp.toPx()
            )
            val moonOuterRadius = size.minDimension * 0.46f * moonPulse

            // Radiant pulsing moon / centerpiece halo
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        boardTheme.moonColor.copy(alpha = 0.40f),
                        boardTheme.glowColor.copy(alpha = 0.18f),
                        Color.Transparent
                    ),
                    center = moonCenter,
                    radius = moonOuterRadius
                ),
                radius = moonOuterRadius,
                center = moonCenter
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.28f),
                        Color.Transparent
                    ),
                    center = moonCenter,
                    radius = size.minDimension * 0.21f * moonPulse
                ),
                radius = size.minDimension * 0.21f * moonPulse,
                center = moonCenter
            )

            // Left hanging lantern soft flicker (moves with parallax)
            val lanternPulse = 0.65f + (sin(glowPhase * 2.6f) * 0.5f + 0.5f) * 0.35f * amp
            val lanternCenter = Offset(
                size.width * 0.065f + bgParallaxX,
                size.height * 0.415f + camSwayY * 5.dp.toPx()
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        boardTheme.lanternGlow.copy(alpha = 0.28f * lanternPulse),
                        Color.Transparent
                    ),
                    center = lanternCenter,
                    radius = size.minDimension * 0.20f
                ),
                radius = size.minDimension * 0.20f,
                center = lanternCenter
            )

            // Right glowing potion pulse
            val potionPulse = 0.60f + (sin(glowPhase * 2.1f + 1.2f) * 0.5f + 0.5f) * 0.40f * amp
            val potionCenter = Offset(
                size.width * 0.92f + bgParallaxX,
                size.height * 0.56f + camSwayY * 5.dp.toPx()
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        boardTheme.potionGlow.copy(alpha = 0.34f * potionPulse),
                        boardTheme.glowColor.copy(alpha = 0.12f * potionPulse),
                        Color.Transparent
                    ),
                    center = potionCenter,
                    radius = size.minDimension * 0.21f
                ),
                radius = size.minDimension * 0.21f,
                center = potionCenter
            )

            val twoPi = (2f * PI).toFloat()

            // Rich, multi-depth seamless atmospheric effects per realm
            when (boardTheme) {
                BoardTheme.CRYSTAL_CAVERN -> {
                    // Subtle cold frost shimmer rising along the bottom edge
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color(0xFF7CE8FF).copy(alpha = 0.10f + sin(glowPhase) * 0.04f * amp)
                            ),
                            startY = size.height * 0.72f,
                            endY = size.height
                        )
                    )
                    // 30 lush falling snowflakes in 3 depth layers from top to bottom!
                    snowFlakes.forEach { flake ->
                        val p = (particleProgress * flake.speed + flake.yOffset) % 1f
                        val y = -0.06f * size.height + p * (size.height * 1.12f)
                        val layerParallax = if (flake.depthLayer == 2) fgParallaxX else bgParallaxX * 0.6f
                        val sway = sin(cameraPhase * flake.swayFreq + flake.phaseOffset) * flake.swayAmp * amp
                        val x = (flake.xFrac * size.width + sway + layerParallax + size.width) % size.width
                        val alpha = when {
                            p < 0.08f -> p / 0.08f
                            p > 0.90f -> (1f - p) / 0.10f
                            else -> 1f
                        } * when (flake.depthLayer) {
                            2 -> 0.95f
                            1 -> 0.78f
                            else -> 0.52f
                        }
                        val center = Offset(x, y)
                        if (flake.depthLayer >= 1) {
                            // Soft icy glow halo behind crisp 6-pointed snowflake
                            drawCircle(
                                color = Color(0xFF9BEFFF).copy(alpha = alpha * 0.28f),
                                radius = flake.sizePx * 1.45f,
                                center = center
                            )
                            val rot = cameraPhase * flake.rotSpeed * 2f + flake.phaseOffset
                            drawSnowflake(
                                center = center,
                                radius = flake.sizePx,
                                rotationRad = rot,
                                color = Color.White.copy(alpha = alpha)
                            )
                        } else {
                            drawCircle(
                                color = Color(0xFFDDF9FF).copy(alpha = alpha),
                                radius = flake.sizePx,
                                center = center
                            )
                        }
                    }
                }
                BoardTheme.VOLCANO_FORGE -> {
                    // Pulsing fiery lava glow rising from the bottom
                    val lavaPulse = 0.72f + (sin(glowPhase * 2.2f) * 0.5f + 0.5f) * 0.28f * amp
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color(0xFFFF4500).copy(alpha = 0.16f * lavaPulse),
                                Color(0xFFFF8C1A).copy(alpha = 0.24f * lavaPulse)
                            ),
                            startY = size.height * 0.65f,
                            endY = size.height
                        )
                    )
                    // 28 rising glowing fire sparks & embers swirling upward!
                    ambientParticles.forEach { spark ->
                        val p = (particleProgress * spark.speed + spark.yOffset) % 1f
                        val y = size.height * (1.04f - p * 1.10f)
                        val layerParallax = if (spark.depthLayer == 2) fgParallaxX else bgParallaxX * 0.6f
                        val sway = sin(glowPhase * 1.6f * spark.swayFreq + spark.phaseOffset) * spark.swayAmp * 1.2f * amp
                        val x = (spark.xFrac * size.width + sway + layerParallax + size.width) % size.width
                        val fade = when {
                            p < 0.10f -> p / 0.10f
                            p > 0.72f -> (1f - p) / 0.28f
                            else -> 1f
                        }
                        val c = Offset(x, y)
                        val flicker = 0.70f + (sin(glowPhase * 4f + spark.phaseOffset) * 0.5f + 0.5f) * 0.30f
                        val alpha = fade * flicker
                        val r = spark.sizePx * (0.65f + (1f - p) * 0.55f)
                        // Outer fiery orange halo
                        drawCircle(
                            color = Color(0xFFFF4D00).copy(alpha = alpha * 0.42f),
                            radius = r * 2.4f,
                            center = c
                        )
                        // Rising spark streak
                        drawLine(
                            color = Color(0xFFFFB732).copy(alpha = alpha * 0.90f),
                            start = Offset(x + sway * 0.08f, y + r * 2.0f),
                            end = c,
                            strokeWidth = r * 0.95f,
                            cap = StrokeCap.Round
                        )
                        // White-hot ember core
                        drawCircle(
                            color = Color(0xFFFFF6B3).copy(alpha = alpha),
                            radius = r * 0.62f,
                            center = c
                        )
                    }
                }
                BoardTheme.ENCHANTED_FOREST -> {
                    // 28 weaving emerald-gold fireflies & floating forest pollen
                    ambientParticles.forEach { fly ->
                        val angle = cameraPhase * fly.swayFreq + fly.phaseOffset
                        val dx = sin(angle * 1.5f) * fly.swayAmp * 1.4f * amp
                        val dy = cos(angle * 1.1f) * fly.swayAmp * 1.6f * amp
                        val layerParallax = if (fly.depthLayer == 2) fgParallaxX else bgParallaxX * 0.6f
                        val c = Offset(
                            (fly.xFrac * size.width + dx + layerParallax + size.width) % size.width,
                            (fly.yOffset * size.height + dy + size.height) % size.height
                        )
                        val alpha = 0.25f + (sin(glowPhase * 2.4f + fly.phaseOffset) * 0.5f + 0.5f) * 0.75f
                        drawCircle(Color(0xFF4BFFAE).copy(alpha = alpha * 0.34f), fly.sizePx * 2.4f, c)
                        drawCircle(Color(0xFFFFF7A3).copy(alpha = alpha), fly.sizePx * 0.72f, c)
                    }
                }
                BoardTheme.GOLDEN_DESERT -> {
                    // Gentle drifting golden oasis dust & twinkling desert starlight
                    ambientParticles.forEach { speck ->
                        val p = (particleProgress * speck.speed + speck.yOffset) % 1f
                        val rawX = p * size.width * 1.12f - 0.06f * size.width + speck.xFrac * size.width + fgParallaxX * 0.4f
                        val x = ((rawX % size.width) + size.width) % size.width
                        val y = speck.yOffset * size.height + sin(cameraPhase * 1.3f + speck.phaseOffset) * speck.swayAmp * amp
                        val alpha = 0.30f + (sin(glowPhase * 2.2f + speck.phaseOffset) * 0.5f + 0.5f) * 0.70f
                        val c = Offset(x, y)
                        if (speck.depthLayer == 2) {
                            drawTinySparkle(c, speck.sizePx * 1.35f, boardTheme.moonColor.copy(alpha = alpha))
                        } else {
                            drawCircle(Color(0xFFFFE599).copy(alpha = alpha * 0.40f), speck.sizePx * 1.6f, c)
                            drawCircle(Color.White.copy(alpha = alpha * 0.85f), speck.sizePx * 0.52f, c)
                        }
                    }
                }
                BoardTheme.SKY_CITADEL -> {
                    // Sweeping shimmering pastel aurora ribbons + floating starlight motes
                    val auroraShift = sin(cameraPhase) * 44f * amp
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0xFFFF88E8).copy(alpha = 0.25f), Color.Transparent),
                            center = Offset(size.width * 0.25f + auroraShift, size.height * 0.14f),
                            radius = size.minDimension * 0.40f
                        ),
                        radius = size.minDimension * 0.40f,
                        center = Offset(size.width * 0.25f + auroraShift, size.height * 0.14f)
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0xFF6EF7FF).copy(alpha = 0.25f), Color.Transparent),
                            center = Offset(size.width * 0.75f - auroraShift, size.height * 0.16f),
                            radius = size.minDimension * 0.38f
                        ),
                        radius = size.minDimension * 0.38f,
                        center = Offset(size.width * 0.75f - auroraShift, size.height * 0.16f)
                    )
                    ambientParticles.forEach { star ->
                        val p = (particleProgress * star.speed + star.yOffset) % 1f
                        val y = size.height * (1.02f - p * 1.04f)
                        val sway = sin(twoPi * p * star.swayFreq + star.phaseOffset) * star.swayAmp * amp
                        val x = (star.xFrac * size.width + sway + fgParallaxX * 0.5f + size.width) % size.width
                        val alpha = (0.35f + (sin(glowPhase * 2.3f + star.phaseOffset) * 0.5f + 0.5f) * 0.65f)
                        drawTinySparkle(
                            Offset(x, y),
                            star.sizePx * 1.15f,
                            if (star.depthLayer == 0) Color(0xFFFFC9F2).copy(alpha = alpha)
                            else Color.White.copy(alpha = alpha)
                        )
                    }
                }
                BoardTheme.MAGIC_CASTLE -> {
                    // Rising purple-gold arcane sparkles & twinkling stars around the moonlit castle
                    ambientParticles.forEach { mote ->
                        val p = (particleProgress * mote.speed + mote.yOffset) % 1f
                        val y = size.height * (1.02f - p * 1.04f)
                        val layerParallax = if (mote.depthLayer == 2) fgParallaxX else bgParallaxX * 0.6f
                        val sway = sin(cameraPhase * mote.swayFreq + mote.phaseOffset) * mote.swayAmp * amp
                        val x = (mote.xFrac * size.width + sway + layerParallax + size.width) % size.width
                        val alpha = (0.32f + (sin(glowPhase * 2.4f + mote.phaseOffset) * 0.5f + 0.5f) * 0.68f).coerceIn(0f, 1f)
                        val c = Offset(x, y)
                        if (mote.depthLayer == 2) {
                            drawTinySparkle(c, mote.sizePx * 1.25f, BlixoraGoldHighlight.copy(alpha = alpha))
                        } else {
                            drawCircle(
                                color = (if (mote.depthLayer == 1) BlixoraMagentaGlow else BlixoraGoldHighlight).copy(alpha = alpha * 0.36f),
                                radius = mote.sizePx * 1.9f,
                                center = c
                            )
                            drawCircle(Color.White.copy(alpha = alpha), mote.sizePx * 0.52f, c)
                        }
                    }
                }
            }
        }
    }
}

private data class ParticleSeed(
    val xFrac: Float,
    val yOffset: Float,
    val speed: Float,
    val sizePx: Float,
    val swayAmp: Float,
    val swayFreq: Float,
    val rotSpeed: Float,
    val phaseOffset: Float,
    val depthLayer: Int
)

private fun DrawScope.drawSnowflake(
    center: Offset,
    radius: Float,
    rotationRad: Float,
    color: Color
) {
    val mainStroke = (radius * 0.16f).coerceAtLeast(1.3f)
    val branchStroke = (radius * 0.12f).coerceAtLeast(1.0f)
    for (i in 0 until 6) {
        val angle = rotationRad + i * (PI.toFloat() / 3f)
        val cosA = cos(angle)
        val sinA = sin(angle)
        val tip = Offset(center.x + cosA * radius, center.y + sinA * radius)
        drawLine(
            color = color,
            start = center,
            end = tip,
            strokeWidth = mainStroke,
            cap = StrokeCap.Round
        )
        // Small delicate chevron side branches on each snowflake arm
        val branchStartR = radius * 0.58f
        val branchLen = radius * 0.34f
        val bOrigin = Offset(center.x + cosA * branchStartR, center.y + sinA * branchStartR)
        for (sign in listOf(-1f, 1f)) {
            val bAngle = angle + sign * (PI.toFloat() / 4f)
            drawLine(
                color = color,
                start = bOrigin,
                end = Offset(
                    bOrigin.x + cos(bAngle) * branchLen,
                    bOrigin.y + sin(bAngle) * branchLen
                ),
                strokeWidth = branchStroke,
                cap = StrokeCap.Round
            )
        }
    }
    drawCircle(color = color, radius = (radius * 0.18f).coerceAtLeast(1.4f), center = center)
}

@Composable
fun MagicCastleBackdrop(
    animationLevel: AnimationLevel = AnimationLevel.FULL,
    modifier: Modifier = Modifier
) {
    RealmBackdrop(
        boardTheme = BoardTheme.MAGIC_CASTLE,
        animationLevel = animationLevel,
        modifier = modifier
    )
}

/**
 * Interactive Witch vs Wizard perched above the Magic Castle board frame.
 * Every time [spellDuelEventId] increments (on line clear / score gain):
 *  1) 0.00..0.36  Both cast & launch their glowing spells across the board top.
 *  2) 0.34..0.56  Wizard boy agilely dodges the purple orb! Witch girl gets hit by the golden flame!
 *  3) 0.56..0.88  Witch girl reacts "resentida" (sulky tilt, grumpy shake, comic puff & anger mark)
 *                 while Wizard boy does a cheeky happy bounce.
 *  4) 0.88..1.00  Both smoothly return to cheerful idle hovering, ready to repeat!
 */
@Composable
fun MagicCastleDuelStage(
    spellDuelEventId: Int,
    animationLevel: AnimationLevel = AnimationLevel.FULL,
    characterSkin: CharacterSkin = CharacterSkin.CLASSIC,
    roundOutcome: RoundOutcome = RoundOutcome.PLAYING,
    modifier: Modifier = Modifier
) {
    val idleLoop = rememberInfiniteTransition(label = "duel_idle_loop")
    val idlePhase by idleLoop.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(3200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "duel_idle_phase"
    )

    val duelProgress = remember { Animatable(0f) }
    val duelDurationMs = when (animationLevel) {
        AnimationLevel.FULL -> 2500
        AnimationLevel.BALANCED -> 2100
        AnimationLevel.REDUCED -> 1600
    }

    LaunchedEffect(spellDuelEventId) {
        if (spellDuelEventId > 0) {
            duelProgress.snapTo(0f)
            duelProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = duelDurationMs, easing = LinearEasing)
            )
            duelProgress.snapTo(0f)
        }
    }

    val t = duelProgress.value
    val isDueling = t > 0f

    // --- Witch Girl motion (left) ---
    val witchIdleY = sin(idlePhase) * 4.5f
    val witchIdleTilt = sin(idlePhase * 0.8f) * 2.5f

    var witchX = 0f
    var witchY = witchIdleY
    var witchRot = witchIdleTilt
    var witchScale = 1f + sin(idlePhase * 1.3f) * 0.02f
    var witchResentful = 0f
    var witchHitFlash = 0f

    if (isDueling) {
        when {
            t < 0.18f -> {
                // Charge & lean forward to cast!
                val p = t / 0.18f
                witchX = p * 10f
                witchY = witchIdleY - p * 6f
                witchRot = p * 7f
                witchScale = 1f + p * 0.07f
            }
            t < 0.36f -> {
                // Release purple orb
                val p = (t - 0.18f) / 0.18f
                witchX = 10f - p * 6f
                witchY = -6f + p * 4f
                witchRot = 7f - p * 5f
                witchScale = 1.07f - p * 0.04f
            }
            t < 0.56f -> {
                // Hit by golden flame! Recoil shake + flash
                val p = (t - 0.36f) / 0.20f
                val shake = sin(p * 6f * PI.toFloat()) * (1f - p) * 10f
                witchX = -10f * sin(p * PI.toFloat()) + shake
                witchY = -4f + p * 8f
                witchRot = -11f * sin(p * PI.toFloat())
                witchScale = 0.96f + p * 0.02f
                witchHitFlash = (1f - p).coerceIn(0f, 1f)
            }
            t < 0.88f -> {
                // Sulky / Resentida pose with cute grumpy shake & gloom mark!
                val p = (t - 0.56f) / 0.32f
                val env = when {
                    p < 0.2f -> p / 0.2f
                    p > 0.82f -> (1f - p) / 0.18f
                    else -> 1f
                }
                val grumpyTremble = sin(p * 10f * PI.toFloat()) * 2.2f * env
                witchX = -8f * env + grumpyTremble
                witchY = 4f * env + sin(p * 4f * PI.toFloat()) * 2f
                witchRot = -13f * env
                witchScale = 1f - 0.03f * env
                witchResentful = env
            }
            else -> {
                // Smooth reset back to idle
                val p = (t - 0.88f) / 0.12f
                val smooth = FastOutSlowInEasing.transform(1f - p)
                witchX = -3f * smooth
                witchY = witchIdleY * (1f - smooth)
                witchRot = witchIdleTilt * (1f - smooth)
                witchScale = 1f
            }
        }
    }

    // --- Wizard Boy motion (right) ---
    val wizardIdleY = sin(idlePhase + 2.0f) * 4.5f
    val wizardIdleTilt = sin(idlePhase * 0.85f + 1.2f) * -2.8f

    var wizardX = 0f
    var wizardY = wizardIdleY
    var wizardRot = wizardIdleTilt
    var wizardScale = 1f + sin(idlePhase * 1.2f + 1.4f) * 0.02f
    var wizardDodging = 0f
    var wizardHappy = 0f

    if (isDueling) {
        when {
            t < 0.18f -> {
                // Charge & lean inward to launch golden flame
                val p = t / 0.18f
                wizardX = -p * 10f
                wizardY = wizardIdleY - p * 6f
                wizardRot = -p * 7f
                wizardScale = 1f + p * 0.07f
            }
            t < 0.34f -> {
                // Launch flame bolt
                val p = (t - 0.18f) / 0.16f
                wizardX = -10f + p * 6f
                wizardY = -6f + p * 2f
                wizardRot = -7f + p * 4f
                wizardScale = 1.07f - p * 0.04f
            }
            t < 0.58f -> {
                // Agile dodge! Jumps up & ducks right so purple orb misses cleanly
                val p = (t - 0.34f) / 0.24f
                val arc = sin(p * PI.toFloat())
                wizardX = arc * 16f
                wizardY = -arc * 24f
                wizardRot = arc * 14f
                wizardScale = 1f + arc * 0.06f
                wizardDodging = arc
            }
            t < 0.88f -> {
                // Happy smug little victory bounce!
                val p = (t - 0.58f) / 0.30f
                val bounce = kotlin.math.abs(sin(p * 3f * PI.toFloat())) * 8f * (1f - p * 0.4f)
                wizardX = 0f
                wizardY = -bounce
                wizardRot = sin(p * 3f * PI.toFloat()) * 6f
                wizardScale = 1f + 0.03f * (1f - p)
                wizardHappy = sin(p * PI.toFloat())
            }
            else -> {
                val p = (t - 0.88f) / 0.12f
                wizardY = wizardIdleY * p
                wizardRot = wizardIdleTilt * p
                wizardScale = 1f
            }
        }
    }

    // Override motion during dramatic Victory / Defeat finale!
    if (roundOutcome == RoundOutcome.VICTORY) {
        val jumpW = kotlin.math.abs(sin(idlePhase * 3.2f)) * 18f
        val jumpZ = kotlin.math.abs(sin(idlePhase * 3.2f + 0.8f)) * 18f
        witchY = -jumpW
        witchRot = sin(idlePhase * 3.2f) * 9f
        witchScale = 1.08f
        wizardY = -jumpZ
        wizardRot = -sin(idlePhase * 3.2f) * 9f
        wizardScale = 1.08f
        wizardHappy = 1f
    } else if (roundOutcome == RoundOutcome.DEFEAT) {
        witchY = 10f
        witchRot = -11f + sin(idlePhase * 5f) * 2.5f
        witchScale = 0.94f
        wizardY = 10f
        wizardRot = 11f - sin(idlePhase * 5f) * 2.5f
        wizardScale = 0.94f
    }

    val skinFilter = characterSkin.tintColor?.let { tint ->
        ColorFilter.tint(
            color = tint.copy(alpha = characterSkin.tintAlpha),
            blendMode = androidx.compose.ui.graphics.BlendMode.SrcAtop
        )
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(114.dp)
    ) {
        val charSize: Dp = (maxWidth * 0.34f).coerceIn(104.dp, 134.dp)

        // Witch Girl (Top-Left corner of the board)
        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .offset(x = 4.dp + witchX.dp, y = 16.dp + witchY.dp)
                .size(charSize)
                .graphicsLayer {
                    rotationZ = witchRot
                    scaleX = witchScale
                    scaleY = witchScale
                },
            contentAlignment = Alignment.Center
        ) {
            // Soft purple idle/charging aura behind orb
            Canvas(modifier = Modifier.fillMaxSize()) {
                val orbPulse = 0.55f + (sin(idlePhase * 2.5f) * 0.5f + 0.5f) * 0.38f
                val orbPos = Offset(size.width * 0.22f, size.height * 0.36f)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            BlixoraMagentaGlow.copy(alpha = 0.65f * orbPulse),
                            BlixoraVioletAura.copy(alpha = 0.30f * orbPulse),
                            Color.Transparent
                        ),
                        center = orbPos,
                        radius = size.minDimension * 0.28f
                    ),
                    radius = size.minDimension * 0.28f,
                    center = orbPos
                )

                // Golden impact flash behind her when hit
                if (witchHitFlash > 0f) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color.White.copy(alpha = witchHitFlash * 0.90f),
                                BlixoraGoldBright.copy(alpha = witchHitFlash * 0.85f),
                                Color.Transparent
                            ),
                            center = Offset(size.width * 0.52f, size.height * 0.45f),
                            radius = size.minDimension * 0.55f
                        ),
                        radius = size.minDimension * 0.55f,
                        center = Offset(size.width * 0.52f, size.height * 0.45f)
                    )
                }
            }

            Image(
                painter = painterResource(id = R.drawable.char_blixora_witch),
                contentDescription = "Brujita de Blixora",
                contentScale = ContentScale.Fit,
                colorFilter = when {
                    roundOutcome == RoundOutcome.DEFEAT -> ColorFilter.tint(
                        Color(0xFF45638F).copy(alpha = 0.34f),
                        blendMode = androidx.compose.ui.graphics.BlendMode.SrcAtop
                    )
                    witchHitFlash > 0.25f -> ColorFilter.tint(
                        Color(0xFFFFEE99).copy(alpha = witchHitFlash * 0.55f),
                        blendMode = androidx.compose.ui.graphics.BlendMode.SrcAtop
                    )
                    witchResentful > 0.1f -> ColorFilter.tint(
                        Color(0xFF8B3FE8).copy(alpha = witchResentful * 0.24f),
                        blendMode = androidx.compose.ui.graphics.BlendMode.SrcAtop
                    )
                    else -> skinFilter
                },
                modifier = Modifier.fillMaxSize()
            )

            // Cute comic "resentida" anger cross & brooding cloud puff over her hat
            if (witchResentful > 0.05f) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .alpha(witchResentful)
                ) {
                    drawResentfulComicMark(
                        origin = Offset(size.width * 0.72f, size.height * 0.14f),
                        pulse = 1f + sin(t * 26f * PI.toFloat()) * 0.14f
                    )
                }
            }
        }

        // Wizard Boy (Top-Right corner of the board)
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .offset(x = (-4).dp + wizardX.dp, y = 16.dp + wizardY.dp)
                .size(charSize)
                .graphicsLayer {
                    rotationZ = wizardRot
                    scaleX = wizardScale
                    scaleY = wizardScale
                },
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val flamePulse = 0.58f + (sin(idlePhase * 2.7f + 0.8f) * 0.5f + 0.5f) * 0.36f
                val flamePos = Offset(size.width * 0.22f, size.height * 0.40f)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            BlixoraGoldHighlight.copy(alpha = 0.70f * flamePulse),
                            BlixoraGoldMain.copy(alpha = 0.38f * flamePulse),
                            Color.Transparent
                        ),
                        center = flamePos,
                        radius = size.minDimension * 0.27f
                    ),
                    radius = size.minDimension * 0.27f,
                    center = flamePos
                )

                // Dodge speed whoosh ring behind wizard
                if (wizardDodging > 0.1f) {
                    drawArc(
                        color = Color.White.copy(alpha = wizardDodging * 0.75f),
                        startAngle = 140f,
                        sweepAngle = 120f,
                        useCenter = false,
                        topLeft = Offset(size.width * 0.12f, size.height * 0.52f),
                        size = androidx.compose.ui.geometry.Size(size.width * 0.76f, size.height * 0.38f),
                        style = Stroke(width = 6f, cap = StrokeCap.Round)
                    )
                }

                // Happy golden sparkle stars while wizard celebrates
                if (wizardHappy > 0.1f) {
                    drawTinySparkle(
                        center = Offset(size.width * 0.18f, size.height * 0.18f),
                        radius = 12f * wizardHappy,
                        color = BlixoraGoldHighlight.copy(alpha = wizardHappy)
                    )
                    drawTinySparkle(
                        center = Offset(size.width * 0.82f, size.height * 0.22f),
                        radius = 9f * wizardHappy,
                        color = Color.White.copy(alpha = wizardHappy)
                    )
                }
            }

            Image(
                painter = painterResource(id = R.drawable.char_blixora_wizard),
                contentDescription = "Brujito de Blixora",
                contentScale = ContentScale.Fit,
                colorFilter = if (roundOutcome == RoundOutcome.DEFEAT) {
                    ColorFilter.tint(
                        Color(0xFF45638F).copy(alpha = 0.34f),
                        blendMode = androidx.compose.ui.graphics.BlendMode.SrcAtop
                    )
                } else skinFilter,
                modifier = Modifier.fillMaxSize()
            )
        }

        // Adorable black witch cat perched cleanly on the top golden rim BETWEEN the witch and wizard
        // (zero overlap with playable board cells or piece tray!)
        AnimatedMagicCat(
            spellDuelEventId = spellDuelEventId,
            animationLevel = animationLevel,
            characterSkin = characterSkin,
            roundOutcome = roundOutcome,
            catSize = 58.dp,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .offset(y = 2.dp)
        )

        // Spell Projectiles & Impact Canvas layered cleanly across the gap between them
        if (isDueling) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
            ) {
                val startLeft = Offset(size.width * 0.22f, size.height * 0.54f)
                val endRight = Offset(size.width * 0.82f, size.height * 0.26f) // passes high where wizard dodges!
                val startRight = Offset(size.width * 0.78f, size.height * 0.52f)
                val endLeft = Offset(size.width * 0.20f, size.height * 0.54f) // hits the witch!

                // Purple plasma orb shot left -> right (arcs cleanly above the cat & misses high as wizard dodges!)
                if (t in 0.14f..0.52f) {
                    val p = ((t - 0.14f) / 0.38f).coerceIn(0f, 1f)
                    val orbX = startLeft.x + (endRight.x - startLeft.x) * p
                    val orbY = startLeft.y + (endRight.y - startLeft.y) * p - sin(p * PI.toFloat()) * 34f
                    val pos = Offset(orbX, orbY)

                    // Glowing trail
                    for (step in 1..4) {
                        val tp = (p - step * 0.055f).coerceAtLeast(0f)
                        val tx = startLeft.x + (endRight.x - startLeft.x) * tp
                        val ty = startLeft.y + (endRight.y - startLeft.y) * tp - sin(tp * PI.toFloat()) * 34f
                        drawCircle(
                            color = BlixoraMagentaGlow.copy(alpha = (0.55f - step * 0.11f)),
                            radius = (18f - step * 3f),
                            center = Offset(tx, ty)
                        )
                    }
                    // Outer halo + core
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color.White, BlixoraMagentaGlow, BlixoraVioletAura, Color.Transparent),
                            center = pos,
                            radius = 36f
                        ),
                        radius = 36f,
                        center = pos
                    )
                    drawCircle(color = Color.White, radius = 9f, center = pos)
                }

                // Golden flame bolt shot right -> left (arcs cleanly above the cat & lands right on the witch!)
                if (t in 0.14f..0.40f) {
                    val p = ((t - 0.14f) / 0.26f).coerceIn(0f, 1f)
                    val fx = startRight.x + (endLeft.x - startRight.x) * p
                    val fy = startRight.y + (endLeft.y - startRight.y) * p - sin(p * PI.toFloat()) * 26f
                    val pos = Offset(fx, fy)

                    for (step in 1..4) {
                        val tp = (p - step * 0.06f).coerceAtLeast(0f)
                        val tx = startRight.x + (endLeft.x - startRight.x) * tp
                        val ty = startRight.y + (endLeft.y - startRight.y) * tp - sin(tp * PI.toFloat()) * 26f
                        drawCircle(
                            color = BlixoraGoldMain.copy(alpha = (0.65f - step * 0.13f)),
                            radius = (19f - step * 3f),
                            center = Offset(tx, ty)
                        )
                    }
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color.White, BlixoraGoldHighlight, BlixoraGoldMain, Color.Transparent),
                            center = pos,
                            radius = 38f
                        ),
                        radius = 38f,
                        center = pos
                    )
                    drawCircle(color = Color.White, radius = 10f, center = pos)
                }

                // Golden star impact burst right on witch at t = 0.36..0.54
                if (t in 0.36f..0.54f) {
                    val p = (t - 0.36f) / 0.18f
                    val burstAlpha = (1f - p).coerceIn(0f, 1f)
                    val burstCenter = endLeft
                    drawCircle(
                        color = BlixoraGoldBright.copy(alpha = burstAlpha * 0.55f),
                        radius = 18f + p * 54f,
                        center = burstCenter,
                        style = Stroke(width = 7f * burstAlpha)
                    )
                    for (ray in 0 until 8) {
                        val angle = (ray * 45f) * (PI / 180.0)
                        val inner = 14f + p * 22f
                        val outer = 28f + p * 52f
                        drawLine(
                            color = if (ray % 2 == 0) Color.White.copy(alpha = burstAlpha)
                            else BlixoraGoldBright.copy(alpha = burstAlpha),
                            start = Offset(
                                burstCenter.x + (cos(angle) * inner).toFloat(),
                                burstCenter.y + (sin(angle) * inner).toFloat()
                            ),
                            end = Offset(
                                burstCenter.x + (cos(angle) * outer).toFloat(),
                                burstCenter.y + (sin(angle) * outer).toFloat()
                            ),
                            strokeWidth = 5f * burstAlpha,
                            cap = StrokeCap.Round
                        )
                    }
                }
            }
        }
    }
}

/**
 * Adorable black witch cat perched on the lower-left wooden ledge.
 * Breathes gently, tilts head playfully, blinks its golden aura, and hops excitedly on line clears!
 */
@Composable
fun AnimatedMagicCat(
    spellDuelEventId: Int,
    animationLevel: AnimationLevel = AnimationLevel.FULL,
    characterSkin: CharacterSkin = CharacterSkin.CLASSIC,
    roundOutcome: RoundOutcome = RoundOutcome.PLAYING,
    catSize: Dp = 58.dp,
    modifier: Modifier = Modifier
) {
    val amp = when (animationLevel) {
        AnimationLevel.FULL -> 1f
        AnimationLevel.BALANCED -> 0.65f
        AnimationLevel.REDUCED -> 0.30f
    }
    val loop = rememberInfiniteTransition(label = "magic_cat_loop")
    val phase by loop.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(2900, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "cat_phase"
    )

    val hopAnim = remember { Animatable(0f) }
    LaunchedEffect(spellDuelEventId) {
        if (spellDuelEventId > 0) {
            hopAnim.snapTo(0f)
            hopAnim.animateTo(1f, tween(650, easing = LinearEasing))
            hopAnim.snapTo(0f)
        }
    }

    val hopProgress = hopAnim.value
    val hopOffsetY = -sin(hopProgress * PI.toFloat()) * 16f
    val breathScaleY = 1f + sin(phase * 1.4f) * 0.032f * amp + sin(hopProgress * PI.toFloat()) * 0.06f
    val breathScaleX = 1f - sin(phase * 1.4f) * 0.018f * amp
    val tiltDeg = sin(phase * 0.9f) * 3.8f * amp + sin(hopProgress * 2f * PI.toFloat()) * 8f

    val outcomeBounceY = when (roundOutcome) {
        RoundOutcome.VICTORY -> -kotlin.math.abs(sin(phase * 3.4f)) * 14f
        RoundOutcome.DEFEAT -> 6f
        RoundOutcome.PLAYING -> 0f
    }
    val outcomeTilt = when (roundOutcome) {
        RoundOutcome.VICTORY -> sin(phase * 3.4f) * 10f
        RoundOutcome.DEFEAT -> -10f + sin(phase * 4.5f) * 2.2f
        RoundOutcome.PLAYING -> 0f
    }

    Box(
        modifier = modifier
            .size(catSize)
            .offset(y = (hopOffsetY + outcomeBounceY).dp)
            .graphicsLayer {
                scaleX = breathScaleX
                scaleY = breathScaleY
                rotationZ = tiltDeg + outcomeTilt
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val auraAlpha = 0.28f + (sin(phase * 2.2f) * 0.5f + 0.5f) * 0.22f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        characterSkin.auraColor.copy(alpha = auraAlpha),
                        BlixoraMagentaGlow.copy(alpha = auraAlpha * 0.45f),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.52f, size.height * 0.52f),
                    radius = size.minDimension * 0.52f
                ),
                radius = size.minDimension * 0.52f,
                center = Offset(size.width * 0.52f, size.height * 0.52f)
            )

            // Happy bell sparkle burst when a line is cleared
            if (hopProgress > 0.05f || roundOutcome == RoundOutcome.VICTORY) {
                val sparkAlpha = if (roundOutcome == RoundOutcome.VICTORY) 0.95f else sin(hopProgress * PI.toFloat()).coerceIn(0f, 1f)
                drawTinySparkle(
                    center = Offset(size.width * 0.78f, size.height * 0.20f),
                    radius = 10f * sparkAlpha,
                    color = BlixoraGoldHighlight.copy(alpha = sparkAlpha)
                )
            }
        }

        Image(
            painter = painterResource(id = R.drawable.char_blixora_cat),
            contentDescription = "Gatico mágico de Blixora",
            contentScale = ContentScale.Fit,
            colorFilter = when {
                roundOutcome == RoundOutcome.DEFEAT -> ColorFilter.tint(
                    Color(0xFF45638F).copy(alpha = 0.34f),
                    blendMode = androidx.compose.ui.graphics.BlendMode.SrcAtop
                )
                characterSkin.tintColor != null -> ColorFilter.tint(
                    characterSkin.tintColor.copy(alpha = characterSkin.tintAlpha),
                    blendMode = androidx.compose.ui.graphics.BlendMode.SrcAtop
                )
                else -> null
            },
            modifier = Modifier.fillMaxSize()
        )
    }
}

private fun DrawScope.drawResentfulComicMark(
    origin: Offset,
    pulse: Float
) {
    // Soft brooding violet puff cloud
    drawCircle(
        color = BlixoraNightDeep.copy(alpha = 0.78f),
        radius = 14f * pulse,
        center = origin
    )
    drawCircle(
        color = BlixoraMagentaGlow.copy(alpha = 0.55f),
        radius = 14f * pulse,
        center = origin,
        style = Stroke(width = 2.2f)
    )
    // Cute comic anger vein cross (4 curved corner brackets)
    val r = 5.5f * pulse
    val stroke = 2.8f
    val c = Color(0xFFFF4F81)
    listOf(
        Pair(Offset(-r, -r), Pair(Offset(-r * 0.2f, -r * 0.2f), Offset(-r, -r * 0.2f))),
        Pair(Offset(r, -r), Pair(Offset(r * 0.2f, -r * 0.2f), Offset(r, -r * 0.2f))),
        Pair(Offset(-r, r), Pair(Offset(-r * 0.2f, r * 0.2f), Offset(-r, r * 0.2f))),
        Pair(Offset(r, r), Pair(Offset(r * 0.2f, r * 0.2f), Offset(r, r * 0.2f)))
    ).forEach { (corner, legs) ->
        val p = Path().apply {
            moveTo(origin.x + legs.second.x, origin.y + corner.y)
            quadraticTo(
                origin.x + legs.first.x,
                origin.y + legs.first.y,
                origin.x + corner.x,
                origin.y + legs.second.y
            )
        }
        drawPath(p, color = c, style = Stroke(width = stroke, cap = StrokeCap.Round))
    }
}

private fun DrawScope.drawTinySparkle(
    center: Offset,
    radius: Float,
    color: Color
) {
    val inner = radius * 0.28f
    val path = Path().apply {
        moveTo(center.x, center.y - radius)
        quadraticTo(center.x + inner, center.y - inner, center.x + radius, center.y)
        quadraticTo(center.x + inner, center.y + inner, center.x, center.y + radius)
        quadraticTo(center.x - inner, center.y + inner, center.x - radius, center.y)
        quadraticTo(center.x - inner, center.y - inner, center.x, center.y - radius)
        close()
    }
    drawPath(path, color = color)
}

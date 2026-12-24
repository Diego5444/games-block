package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.R
import com.example.model.PowerUpAnimEvent
import com.example.model.PowerUpType
import com.example.ui.theme.BlixoraDarkText
import com.example.ui.theme.BlixoraGoldBright
import com.example.ui.theme.BlixoraGoldHighlight
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * High-contrast, frame-accurate choreographed VFX overlay for Blixora's 4 power-ups.
 * Uses real-time withFrameNanos timing, a dramatic spotlight dimmer, screen flashes,
 * AI-generated transparent VFX sprites, and oversized unmistakable comic callouts.
 */
@Composable
fun PowerUpVfxOverlay(
    event: PowerUpAnimEvent?,
    overlayOriginInRoot: Offset,
    boardOffset: Offset,
    boardSize: Size,
    launchOriginInRoot: Offset?,
    trayCenterInRoot: Offset?,
    modifier: Modifier = Modifier
) {
    if (event == null) return

    // Frame-accurate real clock progression (never skips straight to end even on busy frames)
    var t by remember(event.id) { mutableFloatStateOf(0f) }

    LaunchedEffect(event.id) {
        val totalNs = (event.durationMs.coerceAtLeast(600L) * 1_000_000L).toFloat()
        val startNs = withFrameNanos { it }
        while (true) {
            val nowNs = withFrameNanos { it }
            val frac = ((nowNs - startNs).toFloat() / totalNs).coerceIn(0f, 1f)
            t = frac
            if (frac >= 1f) break
        }
    }

    val impactFrac = (event.impactMs.toFloat() / event.durationMs.coerceAtLeast(1L).toFloat()).coerceIn(0.22f, 0.72f)
    val density = LocalDensity.current

    val boardLeft = boardOffset.x - overlayOriginInRoot.x
    val boardTop = boardOffset.y - overlayOriginInRoot.y
    val safeBoardW = if (boardSize.width > 10f) boardSize.width else with(density) { 320.dp.toPx() }
    val safeBoardH = if (boardSize.height > 10f) boardSize.height else with(density) { 320.dp.toPx() }
    val cellW = safeBoardW / event.boardCols.coerceAtLeast(1)
    val cellH = safeBoardH / event.boardRows.coerceAtLeast(1)

    val targetCenter = Offset(
        x = boardLeft + (event.targetCol + 0.5f) * cellW,
        y = boardTop + (event.targetRow + 0.5f) * cellH
    )

    val launchLocal = launchOriginInRoot?.let {
        Offset(it.x - overlayOriginInRoot.x, it.y - overlayOriginInRoot.y)
    } ?: Offset(
        x = boardLeft + safeBoardW * 0.38f,
        y = boardTop + safeBoardH + with(density) { 46.dp.toPx() }
    )

    val trayLocal = trayCenterInRoot?.let {
        Offset(it.x - overlayOriginInRoot.x, it.y - overlayOriginInRoot.y)
    } ?: Offset(
        x = boardLeft + safeBoardW * 0.5f,
        y = boardTop + safeBoardH + with(density) { 128.dp.toPx() }
    )

    // Spotlight dimmer so flames, lightning, and golden bursts pop dramatically over the board
    val dimAlpha = when {
        t < 0.10f -> (t / 0.10f) * 0.44f
        t > 0.78f -> ((1f - t) / 0.22f).coerceIn(0f, 1f) * 0.44f
        else -> 0.44f
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .zIndex(200f)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = dimAlpha))
        )

        when (event.type) {
            PowerUpType.BOMB -> BombCinematicVfx(
                t = t,
                impactFrac = impactFrac,
                start = launchLocal,
                target = targetCenter,
                cellW = cellW,
                cellH = cellH,
                boardLeft = boardLeft,
                boardTop = boardTop,
                boardW = safeBoardW,
                boardH = safeBoardH
            )
            PowerUpType.ROW_RAY -> RowRayCinematicVfx(
                t = t,
                impactFrac = impactFrac,
                rowCenterY = targetCenter.y,
                boardLeft = boardLeft,
                boardWidth = safeBoardW,
                cellH = cellH,
                targetCenter = targetCenter
            )
            PowerUpType.HAMMER -> HammerCinematicVfx(
                t = t,
                impactFrac = impactFrac,
                target = targetCenter,
                cellW = cellW,
                cellH = cellH
            )
            PowerUpType.REROLL -> RerollVortexCinematicVfx(
                t = t,
                impactFrac = impactFrac,
                trayCenter = trayLocal
            )
        }
    }
}

@Composable
private fun BombCinematicVfx(
    t: Float,
    impactFrac: Float,
    start: Offset,
    target: Offset,
    cellW: Float,
    cellH: Float,
    boardLeft: Float,
    boardTop: Float,
    boardW: Float,
    boardH: Float
) {
    val density = LocalDensity.current
    val flightEnd = impactFrac * 0.50f
    val baseBombPx = (cellW * 1.95f).coerceAtLeast(with(density) { 80.dp.toPx() })
    val explosionPx = (cellW * 6.2f).coerceAtLeast(with(density) { 275.dp.toPx() })

    Canvas(modifier = Modifier.fillMaxSize()) {
        // Pulsing 3x3 danger zone flashing red-gold during throw & inflation
        if (t < impactFrac) {
            val warnPulse = 0.40f + 0.45f * sin(t * 36f).coerceAtLeast(0f)
            val zoneW = cellW * 3f
            val zoneH = cellH * 3f
            val zoneLeft = (target.x - zoneW / 2f).coerceAtLeast(boardLeft)
            val zoneTop = (target.y - zoneH / 2f).coerceAtLeast(boardTop)
            val clampedW = (target.x + zoneW / 2f).coerceAtMost(boardLeft + boardW) - zoneLeft
            val clampedH = (target.y + zoneH / 2f).coerceAtMost(boardTop + boardH) - zoneTop
            if (clampedW > 0f && clampedH > 0f) {
                drawRoundRect(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFFFF3D00).copy(alpha = (warnPulse * 0.85f).coerceIn(0f, 1f)),
                            Color(0xFFFFAB00).copy(alpha = (warnPulse * 0.45f).coerceIn(0f, 1f))
                        ),
                        center = target,
                        radius = zoneW * 0.72f
                    ),
                    topLeft = Offset(zoneLeft, zoneTop),
                    size = Size(clampedW, clampedH),
                    cornerRadius = CornerRadius(16f, 16f)
                )
                drawRoundRect(
                    color = Color(0xFFFFEA00).copy(alpha = warnPulse.coerceIn(0f, 1f)),
                    topLeft = Offset(zoneLeft, zoneTop),
                    size = Size(clampedW, clampedH),
                    cornerRadius = CornerRadius(16f, 16f),
                    style = Stroke(width = 7f)
                )
            }
        }

        // Thick blazing comet arc trail during throw
        if (t < flightEnd && flightEnd > 0.01f) {
            val steps = 20
            val arcLift = with(density) { 155.dp.toPx() }
            for (i in 0 until steps) {
                val seg = (t / flightEnd) - (i * 0.030f)
                if (seg <= 0f) continue
                val eased = easeOutQuad(seg.coerceIn(0f, 1f))
                val x = lerp(start.x, target.x, eased)
                val y = lerp(start.y, target.y, eased) - sin(eased * PI).toFloat() * arcLift
                val fade = (1f - i / steps.toFloat()).pow(1.25f)
                drawCircle(
                    color = when {
                        i < 4 -> Color(0xFFFFFF8D).copy(alpha = fade)
                        i < 10 -> Color(0xFFFF9100).copy(alpha = fade * 0.85f)
                        else -> Color(0xFFFF3D00).copy(alpha = fade * 0.65f)
                    },
                    radius = with(density) { (18.dp.toPx() * fade + 3f) },
                    center = Offset(x, y)
                )
            }
        }

        // Post-impact full-screen flash, shockwaves, billowing fire & soaring embers
        if (t >= impactFrac) {
            val p = ((t - impactFrac) / (1f - impactFrac).coerceAtLeast(0.01f)).coerceIn(0f, 1f)
            val ease = easeOutCubic(p)

            // Full-screen incandescent explosion flash
            if (p < 0.24f) {
                val screenA = ((1f - p / 0.24f) * 0.72f).coerceIn(0f, 1f)
                drawRect(
                    color = Color(0xFFFFF3E0).copy(alpha = screenA)
                )
            }

            // Huge radial golden heat wave
            val glowR = explosionPx * (0.65f + ease * 1.15f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color.White.copy(alpha = ((1f - p) * 0.90f).coerceIn(0f, 1f)),
                        Color(0xFFFFD54F).copy(alpha = ((1f - p) * 0.65f).coerceIn(0f, 1f)),
                        Color(0xFFFF5722).copy(alpha = ((1f - p) * 0.35f).coerceIn(0f, 1f)),
                        Color.Transparent
                    ),
                    center = target,
                    radius = glowR
                ),
                radius = glowR,
                center = target
            )

            // Triple expanding shockwave rings
            val ringAlpha = (1f - p).pow(1.15f)
            drawCircle(
                color = Color(0xFFFFFF8D).copy(alpha = ringAlpha),
                radius = cellW * (0.65f + ease * 3.8f),
                center = target,
                style = Stroke(width = (24f * (1f - p * 0.75f)).coerceAtLeast(3f))
            )
            if (p > 0.08f) {
                val p2 = ((p - 0.08f) / 0.92f).coerceIn(0f, 1f)
                drawCircle(
                    color = Color(0xFFFF5722).copy(alpha = (1f - p2) * 0.9f),
                    radius = cellW * (0.5f + easeOutQuad(p2) * 4.5f),
                    center = target,
                    style = Stroke(width = (14f * (1f - p2 * 0.7f)).coerceAtLeast(2f))
                )
            }

            // Billowing orange/red cartoon flame puffs exploding outward
            val puffCount = 12
            for (i in 0 until puffCount) {
                val angle = (i.toFloat() / puffCount) * 2f * PI.toFloat() + 0.25f
                val dist = ease * cellW * (1.8f + (i % 2) * 0.6f)
                val px = target.x + cos(angle) * dist
                val py = target.y + sin(angle) * dist - p * cellH * 0.55f
                val puffAlpha = ((1f - p).pow(0.95f) * 0.75f).coerceIn(0f, 1f)
                val puffR = cellW * (0.46f + ease * 0.52f)
                drawCircle(
                    color = when (i % 3) {
                        0 -> Color(0xFFFFEA00).copy(alpha = puffAlpha)
                        1 -> Color(0xFFFF6D00).copy(alpha = puffAlpha)
                        else -> Color(0xFFD50000).copy(alpha = puffAlpha * 0.9f)
                    },
                    radius = puffR,
                    center = Offset(px, py)
                )
            }

            // High-speed glowing ember streaks
            val emberCount = 26
            for (i in 0 until emberCount) {
                val angle = (i.toFloat() / emberCount) * 2f * PI.toFloat() + (i % 3) * 0.14f
                val speed = 0.85f + (i % 5) * 0.28f
                val dist = ease * cellW * 3.8f * speed
                val grav = p * p * cellH * 1.4f
                val ex = target.x + cos(angle) * dist
                val ey = target.y + sin(angle) * dist + grav
                val emberAlpha = (1f - p).pow(1.05f)
                val emberLen = with(density) { (22.dp.toPx() * (1f - p * 0.55f)) }
                drawLine(
                    color = when (i % 3) {
                        0 -> Color(0xFFFFFF8D).copy(alpha = emberAlpha)
                        1 -> Color(0xFFFF9100).copy(alpha = emberAlpha)
                        else -> Color(0xFFFF3D00).copy(alpha = emberAlpha)
                    },
                    start = Offset(ex - cos(angle) * emberLen, ey - sin(angle) * emberLen),
                    end = Offset(ex, ey),
                    strokeWidth = (11f * (1f - p * 0.45f)).coerceAtLeast(2.5f),
                    cap = StrokeCap.Round
                )
            }
        }
    }

    // 2. Flying -> Swelling -> Detonating AI Bomb sprite
    if (t < impactFrac) {
        val arcLift = with(density) { 155.dp.toPx() }
        val (bx, by, scale, rotation, swellFrac) = if (t < flightEnd && flightEnd > 0.01f) {
            val seg = (t / flightEnd).coerceIn(0f, 1f)
            val eased = easeOutQuad(seg)
            val x = lerp(start.x, target.x, eased)
            val y = lerp(start.y, target.y, eased) - sin(eased * PI).toFloat() * arcLift
            BombPose(x, y, lerp(0.85f, 1.25f, eased), seg * 540f, 0f)
        } else {
            // Landed! Dramatic pulsing growth from 1.25x -> 2.45x right before BOOM!
            val swell = ((t - flightEnd) / (impactFrac - flightEnd).coerceAtLeast(0.01f)).coerceIn(0f, 1f)
            val heartbeat = sin(swell * PI.toFloat() * 7f) * 0.14f
            val sc = lerp(1.20f, 2.35f, easeInQuad(swell)) + heartbeat
            val wobble = sin(swell * PI.toFloat() * 11f) * 18f
            BombPose(target.x, target.y, sc, wobble, swell)
        }

        val half = baseBombPx / 2f
        Box(
            modifier = Modifier
                .offset { IntOffset((bx - half).roundToInt(), (by - half).roundToInt()) }
                .size(with(density) { baseBombPx.toDp() }),
            contentAlignment = Alignment.Center
        ) {
            // Intense red-white heat halo pulsing behind the inflating bomb
            if (swellFrac > 0f) {
                Canvas(modifier = Modifier.fillMaxSize().scale(1.1f + swellFrac * 1.45f)) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.92f * swellFrac),
                                Color(0xFFFFEA00).copy(alpha = 0.78f * swellFrac),
                                Color(0xFFFF3D00).copy(alpha = 0.58f * swellFrac),
                                Color.Transparent
                            )
                        )
                    )
                }
            }
            Image(
                painter = painterResource(id = R.drawable.img_power_bomb),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                        rotationZ = rotation
                    }
            )
        }
    }

    // 3. MASSIVE AI Fireball Sprite + "¡PUM!" Banner
    if (t >= impactFrac) {
        val p = ((t - impactFrac) / (1f - impactFrac).coerceAtLeast(0.01f)).coerceIn(0f, 1f)
        val boomScale = when {
            p < 0.22f -> lerp(0.35f, 1.42f, easeOutBack(p / 0.22f))
            else -> lerp(1.42f, 1.85f, (p - 0.22f) / 0.78f)
        }
        val boomAlpha = when {
            p < 0.62f -> 1f
            else -> (1f - (p - 0.62f) / 0.38f).coerceIn(0f, 1f)
        }
        val halfExp = explosionPx / 2f
        Image(
            painter = painterResource(id = R.drawable.vfx_bomb_explosion),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .offset { IntOffset((target.x - halfExp).roundToInt(), (target.y - halfExp).roundToInt()) }
                .size(with(density) { explosionPx.toDp() })
                .graphicsLayer {
                    scaleX = boomScale
                    scaleY = boomScale
                    rotationZ = p * 26f
                    alpha = boomAlpha
                }
        )

        ImpactComicBadge(
            text = "¡PUM!",
            center = Offset(target.x, target.y - cellH * (1.25f + easeOutCubic(p) * 1.4f)),
            p = p,
            gradientColors = listOf(Color(0xFFFFFF8D), Color(0xFFFF9100), Color(0xFFD50000)),
            borderColor = Color(0xFFFFFF8D),
            textColor = Color(0xFF3E0A00)
        )
    }
}

@Composable
private fun RowRayCinematicVfx(
    t: Float,
    impactFrac: Float,
    rowCenterY: Float,
    boardLeft: Float,
    boardWidth: Float,
    cellH: Float,
    targetCenter: Offset
) {
    val density = LocalDensity.current
    val padX = with(density) { 42.dp.toPx() }
    val beamStartX = boardLeft - padX
    val beamTotalW = boardWidth + padX * 2f
    val beamH = (cellH * 3.15f).coerceAtLeast(with(density) { 132.dp.toPx() })

    Canvas(modifier = Modifier.fillMaxSize()) {
        if (t < impactFrac) {
            val c = (t / impactFrac).coerceIn(0f, 1f)
            val chargeCenter = Offset(boardLeft - with(density) { 6.dp.toPx() }, rowCenterY)

            // Pulsing targeting laser rail spanning full row
            drawRect(
                color = Color(0xFF00E5FF).copy(alpha = 0.22f + 0.38f * c),
                topLeft = Offset(boardLeft, rowCenterY - cellH * 0.45f),
                size = Size(boardWidth, cellH * 0.90f)
            )
            drawLine(
                color = Color.White.copy(alpha = 0.45f + 0.55f * c),
                start = chargeCenter,
                end = Offset(boardLeft + boardWidth, rowCenterY),
                strokeWidth = 6f + 16f * c * c,
                cap = StrokeCap.Round
            )

            // Giant crackling energy orb charging on the left
            val orbR = cellH * (0.65f + 1.35f * c)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color.White,
                        Color(0xFF00E5FF).copy(alpha = 0.95f),
                        Color(0xFFE040FB).copy(alpha = 0.60f),
                        Color.Transparent
                    ),
                    center = chargeCenter,
                    radius = orbR
                ),
                radius = orbR,
                center = chargeCenter
            )
            for (i in 0 until 8) {
                val a = c * 12f + i * (PI.toFloat() / 4f)
                val r = orbR * (1.35f - c * 0.35f)
                drawLine(
                    color = if (i % 2 == 0) Color(0xFF84FFFF) else Color(0xFFEA80FC),
                    start = Offset(chargeCenter.x + cos(a) * r, chargeCenter.y + sin(a) * r),
                    end = chargeCenter,
                    strokeWidth = 6f,
                    cap = StrokeCap.Round
                )
            }
        } else {
            val p = ((t - impactFrac) / (1f - impactFrac).coerceAtLeast(0.01f)).coerceIn(0f, 1f)
            val shoot = (p / 0.14f).coerceIn(0f, 1f)
            val fade = when {
                p < 0.60f -> 1f
                else -> (1f - (p - 0.60f) / 0.40f).coerceIn(0f, 1f)
            }
            val currentEndX = lerp(beamStartX, beamStartX + beamTotalW, easeOutCubic(shoot))

            if (p < 0.18f) {
                drawRect(color = Color(0xFFE0F7FA).copy(alpha = (1f - p / 0.18f) * 0.55f))
            }

            // Blazing multi-band horizontal plasma laser wash
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color(0xFFD500F9).copy(alpha = 0.55f * fade),
                        Color(0xFF00E5FF).copy(alpha = 0.90f * fade),
                        Color.White.copy(alpha = 0.98f * fade),
                        Color(0xFF00E5FF).copy(alpha = 0.90f * fade),
                        Color(0xFFD500F9).copy(alpha = 0.55f * fade),
                        Color.Transparent
                    ),
                    startY = rowCenterY - beamH * 0.52f,
                    endY = rowCenterY + beamH * 0.52f
                ),
                topLeft = Offset(beamStartX, rowCenterY - beamH * 0.52f),
                size = Size((currentEndX - beamStartX).coerceAtLeast(0f), beamH * 1.04f)
            )

            // Twin thick jagged plasma arcs leaping wildly across the row
            listOf(-1f, 1f).forEachIndexed { idx, dir ->
                val path = Path()
                val segs = 14
                val segW = (currentEndX - beamStartX) / segs
                path.moveTo(beamStartX, rowCenterY)
                for (s in 1 until segs) {
                    val jitter = sin(p * 64f + s * 2.3f + idx * 1.9f) * cellH * 0.85f * dir
                    path.lineTo(beamStartX + s * segW, rowCenterY + jitter)
                }
                path.lineTo(currentEndX, rowCenterY)
                drawPath(
                    path = path,
                    color = if (idx == 0) Color(0xFF84FFFF).copy(alpha = fade)
                    else Color(0xFFEA80FC).copy(alpha = fade),
                    style = Stroke(width = (12f * fade).coerceAtLeast(2.5f), cap = StrokeCap.Round)
                )
            }

            // Flying electric sparks bursting above and below the row
            val sparkCount = 24
            for (i in 0 until sparkCount) {
                val fracX = i.toFloat() / (sparkCount - 1)
                val sx = boardLeft + boardWidth * fracX
                if (sx > currentEndX) continue
                val dirY = if (i % 2 == 0) -1f else 1f
                val spread = easeOutCubic(p) * cellH * (1.5f + (i % 3) * 0.8f)
                val sy = rowCenterY + dirY * spread
                drawCircle(
                    color = when (i % 3) {
                        0 -> Color.White.copy(alpha = fade)
                        1 -> Color(0xFF00E5FF).copy(alpha = fade)
                        else -> Color(0xFFE040FB).copy(alpha = fade)
                    },
                    radius = (9f * fade + 2f),
                    center = Offset(sx + sin(i * 1.7f) * cellH * 0.6f * p, sy)
                )
            }
        }
    }

    if (t >= impactFrac) {
        val p = ((t - impactFrac) / (1f - impactFrac).coerceAtLeast(0.01f)).coerceIn(0f, 1f)
        val shoot = (p / 0.14f).coerceIn(0f, 1f)
        val fade = when {
            p < 0.62f -> 1f
            else -> (1f - (p - 0.62f) / 0.38f).coerceIn(0f, 1f)
        }
        val thicknessPulse = 1f + sin(p * 48f) * 0.18f
        val beamW = beamTotalW * easeOutCubic(shoot).coerceAtLeast(0.15f)

        Image(
            painter = painterResource(id = R.drawable.vfx_lightning_beam),
            contentDescription = null,
            contentScale = ContentScale.FillBounds,
            modifier = Modifier
                .offset { IntOffset(beamStartX.roundToInt(), (rowCenterY - beamH / 2f).roundToInt()) }
                .size(
                    width = with(density) { beamW.toDp() },
                    height = with(density) { beamH.toDp() }
                )
                .graphicsLayer {
                    scaleY = thicknessPulse * (0.45f + 0.55f * fade)
                    alpha = fade
                }
        )

        ImpactComicBadge(
            text = "¡RAYO!",
            center = Offset(targetCenter.x, rowCenterY - cellH * (1.25f + easeOutCubic(p) * 1.1f)),
            p = p,
            gradientColors = listOf(Color.White, Color(0xFF84FFFF), Color(0xFFAA00FF)),
            borderColor = Color(0xFF84FFFF),
            textColor = Color(0xFF140038)
        )
    }
}

@Composable
private fun HammerCinematicVfx(
    t: Float,
    impactFrac: Float,
    target: Offset,
    cellW: Float,
    cellH: Float
) {
    val density = LocalDensity.current
    val hammerPx = (cellW * 2.85f).coerceAtLeast(with(density) { 112.dp.toPx() })
    val impactPx = (cellW * 4.6f).coerceAtLeast(with(density) { 205.dp.toPx() })

    Canvas(modifier = Modifier.fillMaxSize()) {
        if (t < impactFrac) {
            val c = (t / impactFrac).coerceIn(0f, 1f)
            val ringR = cellW * (1.45f - 0.55f * c)
            drawCircle(
                color = BlixoraGoldHighlight.copy(alpha = 0.65f + 0.35f * c),
                radius = ringR,
                center = target,
                style = Stroke(width = 7f)
            )
            // Golden slam smear arc
            if (c > 0.55f) {
                val smear = ((c - 0.55f) / 0.45f).coerceIn(0f, 1f)
                drawArc(
                    color = BlixoraGoldBright.copy(alpha = smear * 0.85f),
                    startAngle = -115f,
                    sweepAngle = 112f * smear,
                    useCenter = false,
                    topLeft = Offset(target.x - cellW * 1.8f, target.y - cellH * 2.5f),
                    size = Size(cellW * 3.6f, cellH * 3.6f),
                    style = Stroke(width = 34f * (1f - smear * 0.25f), cap = StrokeCap.Round)
                )
            }
        } else {
            val p = ((t - impactFrac) / (1f - impactFrac).coerceAtLeast(0.01f)).coerceIn(0f, 1f)
            val ease = easeOutCubic(p)
            val fade = (1f - p).pow(1.15f)

            if (p < 0.22f) {
                drawRect(color = Color(0xFFFFF8E1).copy(alpha = (1f - p / 0.22f) * 0.52f))
            }

            drawCircle(
                color = BlixoraGoldHighlight.copy(alpha = fade),
                radius = cellW * (0.55f + ease * 2.9f),
                center = target,
                style = Stroke(width = (20f * fade).coerceAtLeast(2.5f))
            )

            // Flying golden shards
            val shards = 18
            for (i in 0 until shards) {
                val a = (i.toFloat() / shards) * 2f * PI.toFloat() + 0.22f
                val dist = ease * cellW * (1.7f + (i % 3) * 0.65f)
                val sx = target.x + cos(a) * dist
                val sy = target.y + sin(a) * dist + p * p * cellH * 1.2f
                drawCircle(
                    color = if (i % 2 == 0) BlixoraGoldBright.copy(alpha = fade) else Color.White.copy(alpha = fade),
                    radius = (9f * fade + 2f),
                    center = Offset(sx, sy)
                )
            }
        }
    }

    val (hx, hy, rot, sc, alpha) = when {
        t < impactFrac * 0.60f -> {
            val w = (t / (impactFrac * 0.60f)).coerceIn(0f, 1f)
            val ew = easeOutCubic(w)
            HammerPose(
                target.x + cellW * lerp(1.15f, 0.85f, ew),
                target.y - cellH * lerp(0.8f, 1.95f, ew),
                lerp(-22f, 56f, ew),
                lerp(0.80f, 1.40f, ew),
                w.coerceAtLeast(0.35f)
            )
        }
        t < impactFrac -> {
            val s = ((t - impactFrac * 0.60f) / (impactFrac * 0.40f)).coerceIn(0f, 1f)
            val es = easeInQuad(s)
            HammerPose(
                target.x + cellW * lerp(0.85f, 0.20f, es),
                target.y - cellH * lerp(1.95f, 0.20f, es),
                lerp(56f, -58f, es),
                lerp(1.40f, 1.28f, es),
                1f
            )
        }
        else -> {
            val p = ((t - impactFrac) / (1f - impactFrac).coerceAtLeast(0.01f)).coerceIn(0f, 1f)
            val bounce = sin(p * PI.toFloat() * 1.4f).coerceAtLeast(0f) * cellH * 0.65f
            HammerPose(
                target.x + cellW * (0.20f + p * 0.55f),
                target.y - cellH * 0.20f - bounce,
                lerp(-58f, -15f, easeOutCubic(p)),
                lerp(1.28f, 0.95f, p),
                (1f - (p - 0.42f).coerceAtLeast(0f) / 0.58f).coerceIn(0f, 1f)
            )
        }
    }

    if (t >= impactFrac) {
        val p = ((t - impactFrac) / (1f - impactFrac).coerceAtLeast(0.01f)).coerceIn(0f, 1f)
        val halfImp = impactPx / 2f
        val impScale = when {
            p < 0.22f -> lerp(0.30f, 1.32f, easeOutBack(p / 0.22f))
            else -> lerp(1.32f, 1.68f, (p - 0.22f) / 0.78f)
        }
        val impAlpha = if (p < 0.58f) 1f else (1f - (p - 0.58f) / 0.42f).coerceIn(0f, 1f)

        Image(
            painter = painterResource(id = R.drawable.vfx_hammer_impact),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .offset { IntOffset((target.x - halfImp).roundToInt(), (target.y - halfImp).roundToInt()) }
                .size(with(density) { impactPx.toDp() })
                .graphicsLayer {
                    scaleX = impScale
                    scaleY = impScale
                    rotationZ = p * 32f
                    this.alpha = impAlpha
                }
        )

        ImpactComicBadge(
            text = "¡CRAC!",
            center = Offset(target.x, target.y - cellH * (1.20f + easeOutCubic(p) * 1.2f)),
            p = p,
            gradientColors = listOf(Color(0xFFFFFF8D), BlixoraGoldBright, Color(0xFFFF8F00)),
            borderColor = Color.White,
            textColor = BlixoraDarkText
        )
    }

    if (alpha > 0.02f) {
        val halfH = hammerPx / 2f
        Image(
            painter = painterResource(id = R.drawable.img_power_hammer),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .offset { IntOffset((hx - halfH).roundToInt(), (hy - halfH).roundToInt()) }
                .size(with(density) { hammerPx.toDp() })
                .graphicsLayer {
                    scaleX = sc
                    scaleY = sc
                    rotationZ = rot
                    this.alpha = alpha
                }
        )
    }
}

@Composable
private fun RerollVortexCinematicVfx(
    t: Float,
    impactFrac: Float,
    trayCenter: Offset
) {
    val density = LocalDensity.current
    val vortexPx = with(density) { 260.dp.toPx() }
    val halfV = vortexPx / 2f

    Canvas(modifier = Modifier.fillMaxSize()) {
        val fade = when {
            t < 0.22f -> t / 0.22f
            t > 0.72f -> 1f - (t - 0.72f) / 0.28f
            else -> 1f
        }.coerceIn(0f, 1f)

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFF84FFFF).copy(alpha = 0.65f * fade),
                    Color(0xFFAA00FF).copy(alpha = 0.52f * fade),
                    Color.Transparent
                ),
                center = trayCenter,
                radius = vortexPx * 0.85f
            ),
            radius = vortexPx * 0.85f,
            center = trayCenter
        )

        val starCount = 22
        for (i in 0 until starCount) {
            val angle = t * 5.8f + (i.toFloat() / starCount) * 2f * PI.toFloat()
            val radiusFrac = if (t < impactFrac) {
                lerp(1.15f, 0.20f, t / impactFrac)
            } else {
                lerp(0.20f, 1.55f, (t - impactFrac) / (1f - impactFrac).coerceAtLeast(0.01f))
            }
            val r = vortexPx * 0.62f * radiusFrac
            val sx = trayCenter.x + cos(angle) * r
            val sy = trayCenter.y + sin(angle) * r * 0.56f
            drawCircle(
                color = when (i % 3) {
                    0 -> BlixoraGoldHighlight.copy(alpha = fade)
                    1 -> Color(0xFF84FFFF).copy(alpha = fade)
                    else -> Color(0xFFEA80FC).copy(alpha = fade)
                },
                radius = with(density) { (6.dp.toPx() * fade + 1.5f) },
                center = Offset(sx, sy)
            )
        }
    }

    val vScale = if (t < impactFrac) {
        lerp(0.30f, 1.32f, easeOutBack(t / impactFrac))
    } else {
        lerp(1.32f, 1.75f, (t - impactFrac) / (1f - impactFrac).coerceAtLeast(0.01f))
    }
    val vAlpha = when {
        t < 0.14f -> t / 0.14f
        t > 0.68f -> 1f - (t - 0.68f) / 0.32f
        else -> 1f
    }.coerceIn(0f, 1f)

    Image(
        painter = painterResource(id = R.drawable.vfx_reroll_vortex),
        contentDescription = null,
        contentScale = ContentScale.Fit,
        modifier = Modifier
            .offset { IntOffset((trayCenter.x - halfV).roundToInt(), (trayCenter.y - halfV).roundToInt()) }
            .size(with(density) { vortexPx.toDp() })
            .graphicsLayer {
                scaleX = vScale * 1.24f
                scaleY = vScale * 0.78f
                rotationZ = t * 620f
                alpha = vAlpha
            }
    )

    if (t >= impactFrac) {
        val p = ((t - impactFrac) / (1f - impactFrac).coerceAtLeast(0.01f)).coerceIn(0f, 1f)
        ImpactComicBadge(
            text = "¡MAGIA!",
            center = Offset(trayCenter.x, trayCenter.y - with(density) { (58.dp.toPx() + easeOutCubic(p) * 48.dp.toPx()) }),
            p = p,
            gradientColors = listOf(Color(0xFF84FFFF), Color(0xFFEA80FC), BlixoraGoldHighlight),
            borderColor = Color.White,
            textColor = Color(0xFF1D0036)
        )
    }
}

@Composable
private fun ImpactComicBadge(
    text: String,
    center: Offset,
    p: Float,
    gradientColors: List<Color>,
    borderColor: Color,
    textColor: Color
) {
    val density = LocalDensity.current
    val popScale = when {
        p < 0.20f -> lerp(0.25f, 1.42f, easeOutBack(p / 0.20f))
        p < 0.72f -> lerp(1.42f, 1.12f, (p - 0.20f) / 0.52f)
        else -> lerp(1.12f, 0.90f, (p - 0.72f) / 0.28f)
    }
    val alpha = if (p < 0.70f) 1f else (1f - (p - 0.70f) / 0.30f).coerceIn(0f, 1f)
    val approxW = with(density) { 128.dp.toPx() }
    val approxH = with(density) { 44.dp.toPx() }

    Box(
        modifier = Modifier
            .offset { IntOffset((center.x - approxW / 2f).roundToInt(), (center.y - approxH / 2f).roundToInt()) }
            .size(width = 128.dp, height = 44.dp)
            .graphicsLayer {
                scaleX = popScale
                scaleY = popScale
                this.alpha = alpha
            }
            .clip(RoundedCornerShape(22.dp))
            .background(Brush.horizontalGradient(gradientColors))
            .border(3.dp, borderColor, RoundedCornerShape(22.dp))
            .padding(horizontal = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontSize = 18.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = 1.4.sp,
            color = textColor,
            maxLines = 1
        )
    }
}

private data class BombPose(val x: Float, val y: Float, val scale: Float, val rot: Float, val swell: Float)
private data class HammerPose(val x: Float, val y: Float, val rot: Float, val scale: Float, val alpha: Float)

private fun lerp(start: Float, stop: Float, fraction: Float): Float = start + (stop - start) * fraction
private fun easeOutQuad(x: Float): Float = 1f - (1f - x) * (1f - x)
private fun easeInQuad(x: Float): Float = x * x
private fun easeOutCubic(x: Float): Float = 1f - (1f - x).pow(3)
private fun easeOutBack(x: Float): Float {
    val c1 = 1.70158f
    val c3 = c1 + 1f
    return 1f + c3 * (x - 1f).pow(3) + c1 * (x - 1f).pow(2)
}

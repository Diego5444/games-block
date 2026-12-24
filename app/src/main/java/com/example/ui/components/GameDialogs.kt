package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.engine.AdventureLevels
import com.example.model.CharacterSkin
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun PauseDialog(
    onResume: () -> Unit,
    onRestart: () -> Unit,
    onHome: () -> Unit
) {
    Dialog(onDismissRequest = onResume) {
        BlixoraDialogFrame(title = "PAUSA") {
            BlixoraMagicPrimaryButton(
                text = "CONTINUAR",
                leadingIcon = Icons.Default.PlayArrow,
                height = 54.dp,
                fontSize = 16.sp,
                onClick = onResume,
                modifier = Modifier
                    .testTag("resume_button")
                    .fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(10.dp))

            BlixoraMagicSecondaryButton(
                text = "REINICIAR",
                leadingIcon = Icons.Default.Refresh,
                height = 50.dp,
                fontSize = 15.sp,
                onClick = onRestart,
                modifier = Modifier
                    .testTag("restart_button")
                    .fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            TextButton(
                onClick = onHome,
                modifier = Modifier
                    .testTag("home_button")
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
            ) {
                Text(text = "Menú Principal", color = Color(0xFFD5C3EC), fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

/**
 * ULTRA-animated Defeat overlay featuring:
 * - Pulsing storm vignette & falling ash/ember gloom particles
 * - Shaking entrance card with trembling, drooping Witch + Wizard + Cat trio
 * - Custom defeat reason (e.g. countdown bomb exploded / out of moves / no space)
 * - Animated score rollup, new record flare, and consolation coins badge
 */
@Composable
fun GameOverDialog(
    score: Int,
    highScore: Int,
    isNewRecord: Boolean,
    isCloudSynced: Boolean = false,
    defeatReason: String = "No caben más piezas en el tablero",
    coinsEarned: Int = 0,
    characterSkin: CharacterSkin = CharacterSkin.CLASSIC,
    onRestart: () -> Unit,
    onHome: () -> Unit
) {
    val loop = rememberInfiniteTransition(label = "defeat_loop")
    val phase by loop.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(2600, easing = LinearEasing), RepeatMode.Restart),
        label = "defeat_phase"
    )
    val ashProgress by loop.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(5200, easing = LinearEasing), RepeatMode.Restart),
        label = "ash_progress"
    )

    val shakeAnim = remember { Animatable(0f) }
    val countAnim = remember { Animatable(0f) }
    LaunchedEffect(score) {
        shakeAnim.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 520, easing = LinearEasing)
        )
        countAnim.animateTo(
            targetValue = score.toFloat(),
            animationSpec = tween(durationMillis = 720, easing = FastOutSlowInEasing)
        )
    }

    val entryShakeX = if (shakeAnim.value < 1f) {
        sin(shakeAnim.value * 8f * PI.toFloat()) * (1f - shakeAnim.value) * 14f
    } else 0f
    val displayScore = countAnim.value.toInt()

    val ashSeeds = remember {
        List(28) { i ->
            Triple(
                ((i * 37 + 11) % 97) / 97f,
                ((i * 53 + 5) % 100) / 100f,
                1f + (i % 3) * 0.55f
            )
        }
    }

    Dialog(
        onDismissRequest = { /* Modal */ },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xB80E071B)),
            contentAlignment = Alignment.Center
        ) {
            // Storm gloom & falling ash Canvas
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val pulse = 0.7f + sin(phase) * 0.18f
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x454A1C3E), Color(0x88140822), Color(0xC0090412)),
                        center = Offset(w / 2f, h * 0.42f),
                        radius = size.maxDimension * 0.72f * pulse
                    ),
                    radius = size.maxDimension * 0.9f,
                    center = Offset(w / 2f, h * 0.42f)
                )
                ashSeeds.forEachIndexed { idx, (xf, yf, speed) ->
                    val y = ((yf + ashProgress * speed) % 1.0f) * h
                    val x = xf * w + sin(phase + idx) * 18f
                    val isEmber = idx % 5 == 0
                    drawCircle(
                        color = if (isEmber) Color(0xFFFF6D5E).copy(alpha = 0.65f) else Color(0xFFA7B4D4).copy(alpha = 0.42f),
                        radius = if (isEmber) 4.5f else 3.2f,
                        center = Offset(x, y)
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .graphicsLayer { translationX = entryShakeX },
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Sad drooping trio perched right on top of the modal!
                AnimatedDefeatTrio(
                    phase = phase,
                    characterSkin = characterSkin
                )

                BlixoraDialogFrame(
                    title = if (isNewRecord) "¡NUEVO RÉCORD!" else "¡DERROTA!",
                    titleColor = if (isNewRecord) BlixoraGoldBright else Color(0xFFFF869A),
                    borderBrushColors = if (isNewRecord) {
                        listOf(BlixoraGoldHighlight, BlixoraGoldMain, BlixoraMagentaGlow, BlixoraGoldHighlight)
                    } else {
                        listOf(Color(0xFFFF6E89), Color(0xFF7B4CA8), Color(0xFF4267A8), Color(0xFFFF6E89))
                    },
                    modifier = Modifier.offset(y = (-18).dp)
                ) {
                    Text(
                        text = defeatReason,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFFD5C3EC),
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(BlixoraNightDeep.copy(alpha = 0.88f))
                            .border(
                                width = 1.8.dp,
                                brush = Brush.horizontalGradient(
                                    if (isNewRecord) listOf(BlixoraGoldHighlight, BlixoraGoldMain, BlixoraGoldHighlight)
                                    else listOf(Color(0xFF7A56A6), Color(0xFFFF6E89), Color(0xFF7A56A6))
                                ),
                                shape = RoundedCornerShape(16.dp)
                            )
                            .padding(14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "PUNTUACIÓN FINAL",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isNewRecord) BlixoraGoldBright else Color(0xFFBFA8DA),
                                letterSpacing = 0.8.sp
                            )
                            Text(
                                text = displayScore.toString(),
                                fontSize = 38.sp,
                                fontWeight = FontWeight.Black,
                                color = Color.White
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            if (isNewRecord) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    BlixoraStarIcon(size = 16.dp)
                                    Text(
                                        text = "¡SUPERASTE TU RÉCORD!",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Black,
                                        color = BlixoraGoldHighlight
                                    )
                                    BlixoraStarIcon(size = 16.dp)
                                }
                            } else {
                                Text(
                                    text = "Récord: $highScore",
                                    fontSize = 13.sp,
                                    color = Color(0xFFD5C3EC)
                                )
                            }

                            if (coinsEarned > 0) {
                                Spacer(modifier = Modifier.height(6.dp))
                                RewardCoinPill(coins = coinsEarned, label = "Consuelo")
                            }

                            if (isCloudSynced) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        Icons.Default.CloudDone,
                                        contentDescription = "Sincronizado en la nube",
                                        tint = BlixoraCloudGreen,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "Progreso guardado y sincronizado",
                                        fontSize = 10.sp,
                                        color = BlixoraCloudGreen
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    BlixoraMagicPrimaryButton(
                        text = "REINTENTAR",
                        leadingIcon = Icons.Default.Refresh,
                        height = 54.dp,
                        fontSize = 16.sp,
                        onClick = onRestart,
                        modifier = Modifier
                            .testTag("retry_button")
                            .fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    TextButton(
                        onClick = onHome,
                        modifier = Modifier
                            .testTag("game_over_home_button")
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                    ) {
                        Text(text = "Menú Principal", color = Color(0xFFD5C3EC), fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

/**
 * ULTRA-animated Victory celebration featuring:
 * - Rotating golden sunbeams radiating behind the entire modal
 * - Continuous bursting multicolored confetti & sparkling firework bursts
 * - Live jumping, cheering Witch + Wizard + Cat trio with skin tinting
 * - Sequential elastic popping stars with expanding golden shockwave rings
 * - Animated counting score rollup & earned coin reward badge
 */
@Composable
fun LevelCompleteDialog(
    score: Int,
    starsEarned: Int,
    nextLevelId: Int?,
    isCloudSynced: Boolean = false,
    isDailyChallenge: Boolean = false,
    coinsEarned: Int = 25,
    characterSkin: CharacterSkin = CharacterSkin.CLASSIC,
    onNextLevel: () -> Unit,
    onLevelMap: () -> Unit
) {
    val loop = rememberInfiniteTransition(label = "victory_loop")
    val sunAngle by loop.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(14000, easing = LinearEasing), RepeatMode.Restart),
        label = "sun_angle"
    )
    val confettiPhase by loop.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(3400, easing = LinearEasing), RepeatMode.Restart),
        label = "confetti_phase"
    )
    val bouncePhase by loop.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(1150, easing = LinearEasing), RepeatMode.Restart),
        label = "victory_bounce"
    )

    var shownStars by remember { mutableIntStateOf(0) }
    val countAnim = remember { Animatable(0f) }
    LaunchedEffect(starsEarned, score) {
        shownStars = 0
        launchScoreCount(countAnim, score)
        for (i in 1..starsEarned) {
            delay(200)
            shownStars = i
        }
    }

    val confettiSeeds = remember {
        val palette = listOf(
            Color(0xFFFFD84D), Color(0xFFFF5E8E), Color(0xFF4CF0FF),
            Color(0xFFA66CFF), Color(0xFF5CE08C), Color(0xFFFF9A3D)
        )
        List(44) { i ->
            ConfettiSeed(
                xFrac = ((i * 29 + 7) % 97) / 97f,
                yStart = ((i * 43 + 3) % 100) / 100f,
                speed = 1f + (i % 4) * 0.35f,
                size = 7f + (i % 4) * 3.5f,
                color = palette[i % palette.size],
                rotDir = if (i % 2 == 0) 1f else -1f
            )
        }
    }

    Dialog(
        onDismissRequest = { /* Modal */ },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xC2120826)),
            contentAlignment = Alignment.Center
        ) {
            // Rotating golden sunbeams, fireworks & confetti Canvas
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val cx = w / 2f
                val cy = h * 0.36f

                // Rotating sunburst rays
                rotate(degrees = sunAngle, pivot = Offset(cx, cy)) {
                    val rayCount = 12
                    val maxR = size.maxDimension * 0.85f
                    for (r in 0 until rayCount) {
                        val a1 = (r * (360f / rayCount)) * (PI / 180.0)
                        val a2 = (r * (360f / rayCount) + 12f) * (PI / 180.0)
                        val path = Path().apply {
                            moveTo(cx, cy)
                            lineTo(cx + (cos(a1) * maxR).toFloat(), cy + (sin(a1) * maxR).toFloat())
                            lineTo(cx + (cos(a2) * maxR).toFloat(), cy + (sin(a2) * maxR).toFloat())
                            close()
                        }
                        drawPath(
                            path,
                            brush = Brush.radialGradient(
                                colors = listOf(BlixoraGoldBright.copy(alpha = 0.28f), Color.Transparent),
                                center = Offset(cx, cy),
                                radius = maxR * 0.65f
                            )
                        )
                    }
                }

                // Dual firework starbursts left & right
                val fw1 = (confettiPhase * 2f) % 1f
                val fw2 = (confettiPhase * 2f + 0.5f) % 1f
                drawVictoryFirework(Offset(w * 0.20f, h * 0.20f), fw1, BlixoraGoldHighlight)
                drawVictoryFirework(Offset(w * 0.82f, h * 0.24f), fw2, Color(0xFFFF66C4))

                // Falling tumbling confetti
                confettiSeeds.forEachIndexed { idx, seed ->
                    val y = ((seed.yStart + confettiPhase * seed.speed) % 1.0f) * h
                    val x = seed.xFrac * w + sin(bouncePhase + idx) * 20f
                    val rot = (confettiPhase * 360f * seed.rotDir) + idx * 30f
                    rotate(degrees = rot, pivot = Offset(x, y)) {
                        drawRect(
                            color = seed.color.copy(alpha = 0.88f),
                            topLeft = Offset(x - seed.size / 2f, y - seed.size * 0.3f),
                            size = Size(seed.size, seed.size * 0.6f)
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Live cheering jumping Witch + Wizard + Cat trio!
                AnimatedVictoryTrio(
                    bouncePhase = bouncePhase,
                    characterSkin = characterSkin
                )

                BlixoraDialogFrame(
                    title = if (isDailyChallenge) "¡RETO COMPLETADO!" else "¡VICTORIA!",
                    titleColor = BlixoraGoldHighlight,
                    borderBrushColors = listOf(
                        BlixoraGoldHighlight, BlixoraGoldBright, BlixoraMagentaGlow, BlixoraGoldHighlight
                    ),
                    modifier = Modifier.offset(y = (-18).dp)
                ) {
                    // Sequential elastic stars with expanding halo ring
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        for (s in 1..3) {
                            val active = s <= shownStars
                            val scale by animateFloatAsState(
                                targetValue = if (active) (if (s == 2) 1.32f else 1.18f) else 0.84f,
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioLowBouncy,
                                    stiffness = Spring.StiffnessMediumLow
                                ),
                                label = "vic_star_pop_$s"
                            )
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .padding(horizontal = 4.dp)
                                    .offset(y = if (s == 2) (-8).dp else 0.dp)
                            ) {
                                if (active) {
                                    val haloScale = 1f + abs(sin(bouncePhase + s)) * 0.25f
                                    Box(
                                        modifier = Modifier
                                            .size(48.dp)
                                            .scale(haloScale)
                                            .clip(CircleShape)
                                            .background(
                                                Brush.radialGradient(
                                                    listOf(BlixoraGoldBright.copy(alpha = 0.55f), Color.Transparent)
                                                )
                                            )
                                    )
                                }
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = "Estrella $s",
                                    tint = if (active) BlixoraGoldBright else Color(0xFF4A3A63),
                                    modifier = Modifier
                                        .size(if (s == 2) 52.dp else 44.dp)
                                        .scale(scale)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "${countAnim.value.toInt()} PTS",
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    RewardCoinPill(
                        coins = coinsEarned,
                        label = if (isDailyChallenge) "Premio Diario" else "Recompensa"
                    )

                    if (isCloudSynced) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                Icons.Default.CloudDone,
                                contentDescription = "Progreso sincronizado",
                                tint = BlixoraCloudGreen,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "Progreso guardado y sincronizado",
                                fontSize = 10.sp,
                                color = BlixoraCloudGreen
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    if (!isDailyChallenge && nextLevelId != null && nextLevelId <= AdventureLevels.TOTAL_LEVELS) {
                        BlixoraMagicPrimaryButton(
                            text = "SIGUIENTE NIVEL ($nextLevelId)",
                            leadingIcon = Icons.Default.PlayArrow,
                            height = 54.dp,
                            fontSize = 15.sp,
                            onClick = onNextLevel,
                            modifier = Modifier
                                .testTag("next_level_button")
                                .fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                    }

                    BlixoraMagicSecondaryButton(
                        text = if (isDailyChallenge) "Volver al Inicio" else "Mapa de Niveles",
                        leadingIcon = Icons.Default.Map,
                        height = 50.dp,
                        fontSize = 14.sp,
                        borderAccent = BlixoraPurpleBorder,
                        glowColor = BlixoraMagentaGlow,
                        onClick = onLevelMap,
                        modifier = Modifier
                            .testTag("level_map_button")
                            .fillMaxWidth()
                    )
                }
            }
        }
    }
}

private data class ConfettiSeed(
    val xFrac: Float,
    val yStart: Float,
    val speed: Float,
    val size: Float,
    val color: Color,
    val rotDir: Float
)

private suspend fun launchScoreCount(anim: Animatable<Float, AnimationVector1D>, target: Int) {
    anim.snapTo(0f)
    anim.animateTo(
        targetValue = target.toFloat(),
        animationSpec = tween(durationMillis = 820, easing = FastOutSlowInEasing)
    )
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawVictoryFirework(
    center: Offset,
    progress: Float,
    color: Color
) {
    val alpha = (1f - progress).coerceIn(0f, 1f)
    if (alpha <= 0.05f) return
    val outer = 16f + progress * 92f
    val inner = 8f + progress * 34f
    for (i in 0 until 10) {
        val angle = (i * 36f) * (PI / 180.0)
        drawLine(
            color = if (i % 2 == 0) Color.White.copy(alpha = alpha) else color.copy(alpha = alpha),
            start = Offset(center.x + (cos(angle) * inner).toFloat(), center.y + (sin(angle) * inner).toFloat()),
            end = Offset(center.x + (cos(angle) * outer).toFloat(), center.y + (sin(angle) * outer).toFloat()),
            strokeWidth = 4.5f * alpha
        )
    }
}

@Composable
private fun AnimatedVictoryTrio(
    bouncePhase: Float,
    characterSkin: CharacterSkin
) {
    val skinFilter = characterSkin.tintColor?.let { tint ->
        ColorFilter.tint(tint.copy(alpha = characterSkin.tintAlpha), BlendMode.SrcAtop)
    }

    val witchJump = -abs(sin(bouncePhase)) * 18f
    val catJump = -abs(sin(bouncePhase + 0.6f)) * 22f
    val wizardJump = -abs(sin(bouncePhase + 1.2f)) * 18f

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(104.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.Bottom
    ) {
        Image(
            painter = painterResource(id = R.drawable.char_blixora_witch),
            contentDescription = "Brujita celebrando",
            contentScale = ContentScale.Fit,
            colorFilter = skinFilter,
            modifier = Modifier
                .size(96.dp)
                .graphicsLayer {
                    translationY = witchJump
                    rotationZ = sin(bouncePhase) * 8f
                }
        )
        Image(
            painter = painterResource(id = R.drawable.char_blixora_cat),
            contentDescription = "Gatico celebrando",
            contentScale = ContentScale.Fit,
            colorFilter = skinFilter,
            modifier = Modifier
                .size(62.dp)
                .graphicsLayer {
                    translationY = catJump
                    rotationZ = -sin(bouncePhase) * 10f
                }
        )
        Image(
            painter = painterResource(id = R.drawable.char_blixora_wizard),
            contentDescription = "Brujito celebrando",
            contentScale = ContentScale.Fit,
            colorFilter = skinFilter,
            modifier = Modifier
                .size(96.dp)
                .graphicsLayer {
                    translationY = wizardJump
                    rotationZ = -sin(bouncePhase) * 8f
                }
        )
    }
}

@Composable
private fun AnimatedDefeatTrio(
    phase: Float,
    characterSkin: CharacterSkin
) {
    val gloomFilter = ColorFilter.tint(Color(0xFF45638F).copy(alpha = 0.36f), BlendMode.SrcAtop)
    val wobble = sin(phase * 2.5f) * 3f

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(96.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.Bottom
        ) {
            Image(
                painter = painterResource(id = R.drawable.char_blixora_witch),
                contentDescription = "Brujita triste",
                contentScale = ContentScale.Fit,
                colorFilter = gloomFilter,
                modifier = Modifier
                    .size(88.dp)
                    .graphicsLayer {
                        translationY = 6f
                        rotationZ = -10f + wobble
                    }
            )
            Image(
                painter = painterResource(id = R.drawable.char_blixora_cat),
                contentDescription = "Gatico triste",
                contentScale = ContentScale.Fit,
                colorFilter = gloomFilter,
                modifier = Modifier
                    .size(56.dp)
                    .graphicsLayer {
                        translationY = 8f
                        rotationZ = -6f - wobble * 0.6f
                    }
            )
            Image(
                painter = painterResource(id = R.drawable.char_blixora_wizard),
                contentDescription = "Brujito triste",
                contentScale = ContentScale.Fit,
                colorFilter = gloomFilter,
                modifier = Modifier
                    .size(88.dp)
                    .graphicsLayer {
                        translationY = 6f
                        rotationZ = 10f - wobble
                    }
            )
        }
        // Subtle floating AI-drawn glossy teardrop
        BlixoraTeardropIcon(
            size = 20.dp,
            alpha = 1f - (phase / (2f * PI.toFloat())) * 0.55f,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(x = (-32).dp, y = (12f + (phase / (2f * PI.toFloat())) * 16f).dp)
        )
    }
}

@Composable
private fun RewardCoinPill(coins: Int, label: String) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(18.dp))
            .background(Color(0xFF3A2404).copy(alpha = 0.92f))
            .border(1.4.dp, BlixoraGoldHighlight, RoundedCornerShape(18.dp))
            .padding(horizontal = 12.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        BlixoraCoinIcon(size = 18.dp)
        Text(
            text = "+$coins monedas · $label",
            fontSize = 12.sp,
            fontWeight = FontWeight.ExtraBold,
            color = BlixoraGoldBright
        )
    }
}

@Composable
fun BlixoraDialogFrame(
    title: String,
    modifier: Modifier = Modifier,
    titleColor: Color = BlixoraGoldBright,
    borderBrushColors: List<Color> = listOf(BlixoraGoldHighlight, BlixoraGoldBorder, BlixoraPurpleBorder, BlixoraGoldHighlight),
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(24.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .shadow(22.dp, shape, spotColor = BlixoraMagentaGlow.copy(alpha = 0.55f))
            .clip(shape)
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(BlixoraCrestTop, BlixoraPlumDark, BlixoraNightDeep)
                )
            )
            .border(
                width = 2.5.dp,
                brush = Brush.linearGradient(colors = borderBrushColors),
                shape = shape
            )
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val pad = 12.dp.toPx()
            val d = 4.5.dp.toPx()
            listOf(
                Offset(pad, pad),
                Offset(size.width - pad, pad),
                Offset(pad, size.height - pad),
                Offset(size.width - pad, size.height - pad)
            ).forEach { pt ->
                val diamond = Path().apply {
                    moveTo(pt.x, pt.y - d)
                    lineTo(pt.x + d * 0.78f, pt.y)
                    lineTo(pt.x, pt.y + d)
                    lineTo(pt.x - d * 0.78f, pt.y)
                    close()
                }
                drawPath(diamond, color = BlixoraGoldHighlight.copy(alpha = 0.8f))
            }
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 22.dp, vertical = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = title,
                fontSize = 22.sp,
                fontWeight = FontWeight.Black,
                color = titleColor,
                letterSpacing = 1.sp,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(12.dp))

            content()
        }
    }
}

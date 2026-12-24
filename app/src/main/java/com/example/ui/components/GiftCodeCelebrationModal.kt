package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.R
import com.example.data.GiftCodeReward
import com.example.model.BlockStyle
import com.example.model.BoardTheme
import com.example.model.CharacterSkin
import com.example.model.PowerUpType
import com.example.ui.theme.BlixoraCloudGreen
import com.example.ui.theme.BlixoraGoldBright
import com.example.ui.theme.BlixoraGoldHighlight
import com.example.ui.theme.BlixoraGoldMain
import com.example.ui.theme.BlixoraMagentaGlow
import com.example.ui.theme.BlixoraNightDeep
import com.example.ui.theme.BlixoraPurpleBorder
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private enum class GiftCelebrationStage {
    WIZARD_DELIVERY,
    CHEST_TAP,
    REWARD_REVEAL,
    SUMMARY
}

private data class BurstSpark(
    val angle: Float,
    val speed: Float,
    val radius: Float,
    val color: Color,
    val birthMs: Long
)

private const val REQUIRED_CHEST_TAPS = 4

/**
 * Full-screen interactive Gift Code Celebration theater:
 * 1. Brujito flies in and delivers the closed enchanted treasure chest.
 * 2. Only the chest remains; player taps it 4 times with escalating shakes, cracks & sparks.
 * 3. Each unlocked reward erupts sequentially right out from inside the open chest.
 * 4. Grand Finale summary card with confetti and celebratory characters.
 */
@Composable
fun GiftCodeCelebrationModal(
    reward: GiftCodeReward,
    onPlaySfx: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val revealSteps = remember(reward) { buildGiftRevealSteps(reward) }
    var stage by remember(reward) { mutableStateOf(GiftCelebrationStage.WIZARD_DELIVERY) }
    var revealIndex by remember(reward) { mutableIntStateOf(0) }
    var tapCount by remember(reward) { mutableIntStateOf(0) }
    var isBurstingOpen by remember(reward) { mutableStateOf(false) }

    val flashAlpha = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()

    BackHandler {
        when (stage) {
            GiftCelebrationStage.SUMMARY -> onDismiss()
            else -> stage = GiftCelebrationStage.SUMMARY
        }
    }

    // Continuous background starfield/confetti clock via withFrameNanos
    var elapsedSec by remember { mutableStateOf(0f) }
    var clockMs by remember { mutableLongStateOf(0L) }
    LaunchedEffect(Unit) {
        val startNanos = withFrameNanos { it }
        while (true) {
            withFrameNanos { now ->
                val dtMs = (now - startNanos) / 1_000_000L
                clockMs = dtMs
                elapsedSec = dtMs / 1000f
            }
        }
    }

    // Stage 1: Wizard delivers the chest, then leaves it glowing for the player to tap
    LaunchedEffect(stage) {
        if (stage == GiftCelebrationStage.WIZARD_DELIVERY) {
            onPlaySfx("wizard_enter")
            delay(2500)
            stage = GiftCelebrationStage.CHEST_TAP
        } else if (stage == GiftCelebrationStage.SUMMARY) {
            onPlaySfx("summary")
        }
    }

    // Auto-advance through each reward eruption so the whole show flows effortlessly
    LaunchedEffect(stage, revealIndex) {
        if (stage == GiftCelebrationStage.REWARD_REVEAL) {
            delay(3100)
            if (revealIndex + 1 < revealSteps.size) {
                revealIndex++
            } else {
                stage = GiftCelebrationStage.SUMMARY
            }
        }
    }

    val skipToSummary: () -> Unit = {
        onPlaySfx("tap")
        stage = GiftCelebrationStage.SUMMARY
    }

    val advanceReveal: () -> Unit = {
        if (revealIndex + 1 < revealSteps.size) {
            revealIndex++
        } else {
            stage = GiftCelebrationStage.SUMMARY
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .zIndex(500f)
            .background(
                Brush.radialGradient(
                    colors = listOf(Color(0xFF47167B), Color(0xFF1D0739), Color(0xFF0A0218))
                )
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {
                    if (stage == GiftCelebrationStage.WIZARD_DELIVERY) {
                        stage = GiftCelebrationStage.CHEST_TAP
                    } else if (stage == GiftCelebrationStage.REWARD_REVEAL) {
                        advanceReveal()
                    }
                }
            )
            .testTag("gift_celebration_modal")
    ) {
        val screenW = maxWidth
        val screenH = maxHeight

        // Rotating god-rays + drifting magical sparkles / confetti background
        CelebrationBackdropCanvas(
            elapsedSec = elapsedSec,
            isSummary = stage == GiftCelebrationStage.SUMMARY
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top bar: title + step dots or skip button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(BlixoraNightDeep.copy(alpha = 0.72f))
                        .border(1.2.dp, BlixoraGoldHighlight.copy(alpha = 0.65f), RoundedCornerShape(16.dp))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = BlixoraGoldBright,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = when (stage) {
                            GiftCelebrationStage.WIZARD_DELIVERY -> "REGALO ESPECIAL"
                            GiftCelebrationStage.CHEST_TAP -> "COFRE ENCANTADO"
                            GiftCelebrationStage.REWARD_REVEAL -> "${revealIndex + 1} / ${revealSteps.size}"
                            GiftCelebrationStage.SUMMARY -> "COMPLETADO"
                        },
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        color = BlixoraGoldBright,
                        letterSpacing = 0.8.sp
                    )
                }

                if (stage != GiftCelebrationStage.SUMMARY) {
                    Row(
                        modifier = Modifier
                            .testTag("gift_skip_to_summary_button")
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(BlixoraNightDeep.copy(alpha = 0.72f))
                            .border(1.dp, BlixoraPurpleBorder.copy(alpha = 0.8f), RoundedCornerShape(16.dp))
                            .clickable { skipToSummary() }
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Resumen",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                        Icon(
                            imageVector = Icons.Rounded.FastForward,
                            contentDescription = "Saltar al resumen",
                            tint = Color.White.copy(alpha = 0.9f),
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Header banner tailored to the active celebration stage
            AnimatedContent(
                targetState = Pair(stage, revealSteps.getOrNull(revealIndex)),
                transitionSpec = { fadeIn(tween(260)) togetherWith fadeOut(tween(180)) },
                label = "celebration_header"
            ) { (curStage, curKind) ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = when (curStage) {
                            GiftCelebrationStage.WIZARD_DELIVERY -> "El Brujito te trae un Cofre Mágico"
                            GiftCelebrationStage.CHEST_TAP -> when (tapCount) {
                                0 -> "Toca el cofre para abrirlo"
                                1 -> "Buen golpe, sigue tocando"
                                2 -> "Se está agrietando de magia"
                                else -> "Un toque más para abrirlo"
                            }
                            GiftCelebrationStage.REWARD_REVEAL -> curKind?.title ?: "RECOMPENSA"
                            GiftCelebrationStage.SUMMARY -> "TESORO DESBLOQUEADO"
                        },
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Black,
                        color = when (curStage) {
                            GiftCelebrationStage.REWARD_REVEAL -> curKind?.accent ?: BlixoraGoldBright
                            else -> BlixoraGoldBright
                        },
                        textAlign = TextAlign.Center,
                        lineHeight = 26.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = when (curStage) {
                            GiftCelebrationStage.WIZARD_DELIVERY -> reward.rewardLabel
                            GiftCelebrationStage.CHEST_TAP -> "Energía del sello: $tapCount / $REQUIRED_CHEST_TAPS"
                            GiftCelebrationStage.REWARD_REVEAL -> curKind?.subtitle ?: ""
                            GiftCelebrationStage.SUMMARY -> reward.rewardLabel
                        },
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFFE6D6FF),
                        textAlign = TextAlign.Center
                    )
                }
            }

            // Center Stage
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                when (stage) {
                    GiftCelebrationStage.WIZARD_DELIVERY -> {
                        WizardDeliveryStage(stageWidth = screenW)
                    }

                    GiftCelebrationStage.CHEST_TAP -> {
                        InteractiveChestTapStage(
                            tapCount = tapCount,
                            isBurstingOpen = isBurstingOpen,
                            clockMs = clockMs,
                            stageWidth = screenW,
                            onTapChest = {
                                if (isBurstingOpen) return@InteractiveChestTapStage
                                val nextTap = tapCount + 1
                                tapCount = nextTap
                                if (nextTap < REQUIRED_CHEST_TAPS) {
                                    onPlaySfx("tap_$nextTap")
                                } else {
                                    isBurstingOpen = true
                                    onPlaySfx("chest_open")
                                    scope.launch {
                                        flashAlpha.snapTo(0.95f)
                                        flashAlpha.animateTo(0f, tween(620, easing = FastOutSlowInEasing))
                                    }
                                    scope.launch {
                                        delay(780)
                                        isBurstingOpen = false
                                        if (revealSteps.isNotEmpty()) {
                                            revealIndex = 0
                                            stage = GiftCelebrationStage.REWARD_REVEAL
                                        } else {
                                            stage = GiftCelebrationStage.SUMMARY
                                        }
                                    }
                                }
                            }
                        )
                    }

                    GiftCelebrationStage.REWARD_REVEAL -> {
                        val kind = revealSteps.getOrNull(revealIndex)
                        if (kind != null) {
                            GiftRewardEruptionStage(
                                kind = kind,
                                reward = reward,
                                stageWidth = screenW,
                                stageHeight = (screenH * 0.66f).coerceAtLeast(360.dp),
                                onPlaySfx = onPlaySfx
                            )
                        }
                    }

                    GiftCelebrationStage.SUMMARY -> {
                        GiftGrandSummaryCard(reward = reward, stageWidth = screenW)
                    }
                }
            }

            // Bottom action controls
            when (stage) {
                GiftCelebrationStage.WIZARD_DELIVERY -> {
                    BlixoraMagicSecondaryButton(
                        text = "IR AL COFRE",
                        leadingIcon = Icons.AutoMirrored.Rounded.ArrowForward,
                        height = 48.dp,
                        onClick = { stage = GiftCelebrationStage.CHEST_TAP },
                        modifier = Modifier
                            .widthIn(max = 260.dp)
                            .fillMaxWidth()
                            .testTag("gift_skip_wizard_button")
                    )
                }

                GiftCelebrationStage.CHEST_TAP -> {
                    // 4 glowing amethyst seal crystals indicating taps left
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(bottom = 8.dp)
                    ) {
                        for (i in 1..REQUIRED_CHEST_TAPS) {
                            val lit = i <= tapCount
                            Box(
                                modifier = Modifier
                                    .size(if (lit) 22.dp else 18.dp)
                                    .rotate(45f)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(if (lit) BlixoraGoldHighlight else Color(0xFF2E1252))
                                    .border(
                                        1.6.dp,
                                        if (lit) Color.White else BlixoraPurpleBorder,
                                        RoundedCornerShape(4.dp)
                                    )
                            )
                        }
                    }
                }

                GiftCelebrationStage.REWARD_REVEAL -> {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        // Glowing step progress dots
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(bottom = 10.dp)
                        ) {
                            revealSteps.forEachIndexed { idx, step ->
                                val active = idx == revealIndex
                                val done = idx < revealIndex
                                Box(
                                    modifier = Modifier
                                        .size(width = if (active) 22.dp else 8.dp, height = 8.dp)
                                        .clip(CircleShape)
                                        .background(
                                            when {
                                                active -> step.accent
                                                done -> BlixoraGoldHighlight.copy(alpha = 0.7f)
                                                else -> Color.White.copy(alpha = 0.28f)
                                            }
                                        )
                                )
                            }
                        }
                        BlixoraMagicPrimaryButton(
                            text = if (revealIndex + 1 < revealSteps.size) "SIGUIENTE RECOMPENSA" else "VER RESUMEN",
                            leadingIcon = Icons.AutoMirrored.Rounded.ArrowForward,
                            height = 50.dp,
                            onClick = advanceReveal,
                            modifier = Modifier
                                .widthIn(max = 300.dp)
                                .fillMaxWidth()
                                .testTag("gift_next_reward_button")
                        )
                    }
                }

                GiftCelebrationStage.SUMMARY -> {
                    BlixoraMagicPrimaryButton(
                        text = "A JUGAR",
                        leadingIcon = Icons.Rounded.CheckCircle,
                        height = 54.dp,
                        fontSize = 16.sp,
                        onClick = onDismiss,
                        modifier = Modifier
                            .widthIn(max = 300.dp)
                            .fillMaxWidth()
                            .testTag("gift_celebration_done_button")
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
        }

        // Full-screen blinding golden flash when the chest finally bursts open
        if (flashAlpha.value > 0.01f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                Color.White.copy(alpha = flashAlpha.value),
                                BlixoraGoldHighlight.copy(alpha = flashAlpha.value * 0.8f),
                                BlixoraMagentaGlow.copy(alpha = flashAlpha.value * 0.35f)
                            )
                        )
                    )
            )
        }
    }
}

@Composable
private fun WizardDeliveryStage(stageWidth: Dp) {
    val wizardX = remember { Animatable(-240f) }
    val chestX = remember { Animatable(-190f) }
    val chestDrop = remember { Animatable(-24f) }
    val wizardExitAlpha = remember { Animatable(1f) }
    val inf = rememberInfiniteTransition(label = "wizard_hover")
    val bob by inf.animateFloat(
        initialValue = -8f,
        targetValue = 8f,
        animationSpec = infiniteRepeatable(tween(900, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "wiz_bob"
    )

    LaunchedEffect(Unit) {
        launch {
            wizardX.animateTo(-52f, spring(dampingRatio = 0.62f, stiffness = 120f))
            delay(850)
            launch { wizardX.animateTo(-210f, tween(700, easing = FastOutSlowInEasing)) }
            wizardExitAlpha.animateTo(0f, tween(650))
        }
        launch {
            chestX.animateTo(0f, spring(dampingRatio = 0.56f, stiffness = 135f))
            chestDrop.animateTo(0f, spring(dampingRatio = 0.45f, stiffness = 240f))
        }
    }

    val wizardSize = (stageWidth * 0.46f).coerceIn(155.dp, 210.dp)
    val chestSize = (stageWidth * 0.42f).coerceIn(145.dp, 195.dp)

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        // Enchanted floor pedestal halo
        Box(
            modifier = Modifier
                .offset(y = 86.dp)
                .size(width = chestSize * 1.15f, height = 38.dp)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        listOf(BlixoraMagentaGlow.copy(alpha = 0.55f), Color.Transparent)
                    )
                )
        )
        // Closed chest carried into the center pedestal
        Image(
            painter = painterResource(id = R.drawable.img_gift_chest_closed),
            contentDescription = "Cofre mágico cerrado",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .offset(x = chestX.value.dp, y = (24f + chestDrop.value).dp)
                .size(chestSize)
        )
        // Cute AI Brujito flying in from the left presenting the chest
        Image(
            painter = painterResource(id = R.drawable.char_blixora_wizard),
            contentDescription = "Brujito entregando el cofre",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .offset(x = wizardX.value.dp, y = (-26f + bob).dp)
                .alpha(wizardExitAlpha.value)
                .size(wizardSize)
        )
    }
}

@Composable
private fun InteractiveChestTapStage(
    tapCount: Int,
    isBurstingOpen: Boolean,
    clockMs: Long,
    stageWidth: Dp,
    onTapChest: () -> Unit
) {
    val scaleAnim = remember { Animatable(1f) }
    val shakeAnim = remember { Animatable(0f) }
    val shockwaveAnim = remember { Animatable(0f) }
    var sparks by remember { mutableStateOf<List<BurstSpark>>(emptyList()) }
    val scope = rememberCoroutineScope()

    val inf = rememberInfiniteTransition(label = "chest_idle")
    val idlePulse by inf.animateFloat(
        initialValue = 1f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(tween(720, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "pulse"
    )
    val glowAlpha by inf.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.78f,
        animationSpec = infiniteRepeatable(tween(800, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "glow"
    )

    val triggerTapFx: (Int) -> Unit = { newTap ->
        scope.launch {
            scaleAnim.snapTo(1f - 0.14f - newTap * 0.02f)
            scaleAnim.animateTo(
                targetValue = 1f + newTap * 0.045f,
                animationSpec = spring(dampingRatio = 0.36f, stiffness = 420f)
            )
        }
        scope.launch {
            val mag = 10f + newTap * 6f
            shakeAnim.snapTo(-mag)
            shakeAnim.animateTo(mag, tween(55))
            shakeAnim.animateTo(-mag * 0.7f, tween(55))
            shakeAnim.animateTo(mag * 0.5f, tween(55))
            shakeAnim.animateTo(0f, tween(70))
        }
        scope.launch {
            shockwaveAnim.snapTo(0.1f)
            shockwaveAnim.animateTo(1f, tween(480, easing = FastOutSlowInEasing))
        }
        val count = if (newTap >= REQUIRED_CHEST_TAPS) 34 else 14 + newTap * 4
        val newSparks = List(count) { i ->
            BurstSpark(
                angle = (i.toFloat() / count) * (2f * PI.toFloat()) + Random.nextFloat() * 0.25f,
                speed = (if (newTap >= REQUIRED_CHEST_TAPS) 290f else 185f) + Random.nextFloat() * 140f,
                radius = 5f + Random.nextFloat() * 6f,
                color = when (i % 3) {
                    0 -> BlixoraGoldHighlight
                    1 -> BlixoraMagentaGlow
                    else -> Color.White
                },
                birthMs = clockMs
            )
        }
        sparks = (sparks.filter { clockMs - it.birthMs < 750L } + newSparks).takeLast(70)
    }

    val chestSize = (stageWidth * 0.58f).coerceIn(190.dp, 260.dp)
    val crackIntensity = (tapCount.toFloat() / REQUIRED_CHEST_TAPS).coerceIn(0f, 1f)

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        // Shockwave rings + glowing aura behind the chest + bursting tap sparks
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        BlixoraGoldHighlight.copy(alpha = (0.35f + crackIntensity * 0.45f) * glowAlpha),
                        BlixoraMagentaGlow.copy(alpha = 0.28f * glowAlpha),
                        Color.Transparent
                    ),
                    center = center,
                    radius = size.minDimension * (0.42f + crackIntensity * 0.14f)
                ),
                radius = size.minDimension * (0.42f + crackIntensity * 0.14f),
                center = center
            )

            if (shockwaveAnim.value in 0.05f..0.99f) {
                val r = size.minDimension * (0.16f + shockwaveAnim.value * 0.46f)
                drawCircle(
                    color = BlixoraGoldHighlight.copy(alpha = (1f - shockwaveAnim.value) * 0.85f),
                    radius = r,
                    center = center,
                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = (1f - shockwaveAnim.value) * 14f + 2f)
                )
            }

            sparks.forEach { sp ->
                val age = (clockMs - sp.birthMs) / 700f
                if (age in 0f..1f) {
                    val dist = sp.speed * age * (1f - age * 0.3f)
                    val px = center.x + cos(sp.angle) * dist
                    val py = center.y + sin(sp.angle) * dist
                    drawCircle(
                        color = sp.color.copy(alpha = 1f - age),
                        radius = sp.radius * (1f - age * 0.45f),
                        center = Offset(px, py)
                    )
                }
            }
        }

        // Orbiting magic stars around the chest
        for (i in 0 until 4) {
            val ang = (clockMs / 950f) + i * (PI.toFloat() / 2f)
            val rx = (chestSize.value * 0.56f) * cos(ang)
            val ry = (chestSize.value * 0.26f) * sin(ang)
            Image(
                painter = painterResource(id = R.drawable.img_blixora_star),
                contentDescription = null,
                modifier = Modifier
                    .offset(x = rx.dp, y = ry.dp)
                    .size(26.dp)
                    .alpha(0.55f + 0.4f * glowAlpha)
            )
        }

        // THE SOLO INTERACTIVE CHEST (switches to wide-open glowing chest on final tap!)
        Box(
            modifier = Modifier
                .testTag("gift_interactive_chest")
                .offset(x = shakeAnim.value.dp)
                .scale(if (isBurstingOpen) 1.24f else scaleAnim.value * idlePulse)
                .clip(RoundedCornerShape(36.dp))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    enabled = !isBurstingOpen
                ) {
                    triggerTapFx(tapCount + 1)
                    onTapChest()
                }
                .padding(8.dp),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(
                    id = if (isBurstingOpen) R.drawable.img_gift_chest_open else R.drawable.img_gift_chest_closed
                ),
                contentDescription = if (isBurstingOpen) "Cofre abriéndose" else "Toca el cofre para abrirlo",
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(chestSize)
            )
        }

        // Bouncing callout pill underneath the chest
        if (!isBurstingOpen) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 18.dp)
                    .scale(idlePulse)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color(0xEE3B1D03))
                    .border(2.dp, BlixoraGoldHighlight, RoundedCornerShape(20.dp))
                    .padding(horizontal = 20.dp, vertical = 9.dp)
            ) {
                Text(
                    text = if (tapCount == 0) "TOCA EL COFRE" else "TOCA DE NUEVO ($tapCount/$REQUIRED_CHEST_TAPS)",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Black,
                    color = BlixoraGoldBright,
                    letterSpacing = 0.8.sp
                )
            }
        }
    }
}

@Composable
private fun GiftGrandSummaryCard(reward: GiftCodeReward, stageWidth: Dp) {
    val inf = rememberInfiniteTransition(label = "summary_bounce")
    val bounce by inf.animateFloat(
        initialValue = -5f,
        targetValue = 5f,
        animationSpec = infiniteRepeatable(tween(950, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "char_bounce"
    )
    val nf = remember { NumberFormat.getIntegerInstance(Locale("es")) }

    val chips = remember(reward) {
        buildList {
            if (reward.rewardCoins > 0) {
                add(SummaryItem("+${nf.format(reward.rewardCoins)}", "Monedas", R.drawable.img_blixora_coin))
            }
            if (reward.bonusPowerUps > 0) {
                add(SummaryItem("+${reward.bonusPowerUps} c/u", "${PowerUpType.entries.size} Poderes", R.drawable.img_power_bomb))
            }
            if (reward.unlockAllRealms) {
                add(SummaryItem("${BoardTheme.entries.size} Reinos", "Escenarios", R.drawable.bg_map_crystal))
            }
            if (reward.unlockAllBlockStyles) {
                add(SummaryItem("${BlockStyle.entries.size} Estilos", "Bloques", R.drawable.img_blixora_ice_gem))
            }
            if (reward.unlockAllSkins) {
                add(SummaryItem("${CharacterSkin.entries.size} Skins", "Brujitos", R.drawable.char_blixora_witch))
            }
            if (reward.unlockAllLevels) {
                add(SummaryItem("315", "Niveles", R.drawable.img_blixora_star))
            }
        }
    }

    Column(
        modifier = Modifier
            .widthIn(max = 430.dp)
            .fillMaxWidth()
            .padding(horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Celebrating open chest flanked by Wizard & Cat mascots
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height((stageWidth * 0.34f).coerceIn(120.dp, 156.dp)),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.char_blixora_wizard),
                contentDescription = "Brujito celebrando",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .offset(x = 8.dp, y = bounce.dp)
                    .size(92.dp)
            )
            Image(
                painter = painterResource(id = R.drawable.char_blixora_cat),
                contentDescription = "Gatito mágico celebrando",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .offset(x = (-8).dp, y = (-bounce).dp)
                    .size(86.dp)
            )
            Image(
                painter = painterResource(id = R.drawable.img_gift_chest_open),
                contentDescription = "Cofre mágico abierto",
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(134.dp)
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Ornate summary trophy panel
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xEE3C146A), Color(0xEE1A0735))
                    )
                )
                .border(2.2.dp, BlixoraGoldHighlight, RoundedCornerShape(24.dp))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            chips.chunked(2).forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    rowItems.forEach { item ->
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .background(BlixoraNightDeep.copy(alpha = 0.85f))
                                .border(1.4.dp, BlixoraGoldMain.copy(alpha = 0.65f), RoundedCornerShape(14.dp))
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Image(
                                painter = painterResource(id = item.drawableRes),
                                contentDescription = item.label,
                                contentScale = if (item.drawableRes == R.drawable.bg_map_crystal) ContentScale.Crop else ContentScale.Fit,
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(8.dp))
                            )
                            Column {
                                Text(
                                    text = item.value,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Black,
                                    color = BlixoraGoldBright,
                                    maxLines = 1
                                )
                                Text(
                                    text = item.label,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFFDCCAF5),
                                    maxLines = 1
                                )
                            }
                        }
                    }
                    if (rowItems.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

private data class SummaryItem(
    val value: String,
    val label: String,
    val drawableRes: Int
)

private data class ConfettiSpec(
    val xFrac: Float,
    val speed: Float,
    val phase: Float,
    val size: Float,
    val color: Color
)

@Composable
private fun CelebrationBackdropCanvas(
    elapsedSec: Float,
    isSummary: Boolean
) {
    val confetti = remember {
        val rng = Random(4242)
        val palette = listOf(
            BlixoraGoldHighlight,
            BlixoraMagentaGlow,
            Color(0xFF42E8FF),
            BlixoraCloudGreen,
            Color(0xFFFF86D0),
            Color.White
        )
        List(36) { idx ->
            ConfettiSpec(
                xFrac = rng.nextFloat(),
                speed = 0.08f + rng.nextFloat() * 0.14f,
                phase = rng.nextFloat(),
                size = 5f + rng.nextFloat() * 7f,
                color = palette[idx % palette.size]
            )
        }
    }

    Canvas(modifier = Modifier.fillMaxSize()) {
        val center = Offset(size.width / 2f, size.height * 0.48f)
        val maxR = size.maxDimension * 0.8f

        // Rotating soft golden god-rays
        val rayCount = 10
        val baseAngle = elapsedSec * 14f
        for (i in 0 until rayCount) {
            rotate(degrees = baseAngle + i * (360f / rayCount), pivot = center) {
                val path = Path().apply {
                    moveTo(center.x, center.y)
                    lineTo(center.x - maxR * 0.10f, center.y - maxR)
                    lineTo(center.x + maxR * 0.10f, center.y - maxR)
                    close()
                }
                drawPath(
                    path = path,
                    color = BlixoraGoldHighlight.copy(alpha = if (isSummary) 0.085f else 0.055f)
                )
            }
        }

        // Falling sparkles / celebration confetti
        confetti.forEach { c ->
            val yFrac = (c.phase + elapsedSec * c.speed) % 1f
            val sway = sin(elapsedSec * 2.2f + c.phase * 12f) * 18f
            val px = c.xFrac * size.width + sway
            val py = yFrac * size.height
            if (isSummary) {
                rotate(degrees = elapsedSec * 120f + c.phase * 360f, pivot = Offset(px, py)) {
                    drawRect(
                        color = c.color.copy(alpha = 0.72f),
                        topLeft = Offset(px - c.size * 0.6f, py - c.size * 0.35f),
                        size = androidx.compose.ui.geometry.Size(c.size * 1.2f, c.size * 0.7f)
                    )
                }
            } else {
                drawCircle(
                    color = c.color.copy(alpha = 0.42f * (0.5f + 0.5f * sin(elapsedSec * 3f + c.phase * 9f))),
                    radius = c.size * 0.42f,
                    center = Offset(px, py)
                )
            }
        }
    }
}

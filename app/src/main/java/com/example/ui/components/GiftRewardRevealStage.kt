package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.GiftCodeReward
import com.example.model.BlockStyle
import com.example.model.BoardTheme
import com.example.model.CharacterSkin
import com.example.model.GemType
import com.example.model.PowerUpType
import com.example.ui.theme.BlixoraCloudGreen
import com.example.ui.theme.BlixoraGoldBright
import com.example.ui.theme.BlixoraGoldHighlight
import com.example.ui.theme.BlixoraGoldMain
import com.example.ui.theme.BlixoraMagentaGlow
import com.example.ui.theme.BlixoraNightDeep
import com.example.ui.theme.BlixoraPurpleBorder
import kotlinx.coroutines.delay
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

enum class GiftRevealKind(
    val title: String,
    val subtitle: String,
    val sfxCue: String,
    val accent: Color
) {
    COINS(
        title = "LLUVIA DE MONEDAS",
        subtitle = "Para gastar en toda la Tienda Mágica",
        sfxCue = "coins",
        accent = BlixoraGoldHighlight
    ),
    POWER_UPS(
        title = "PODERES MÁGICOS",
        subtitle = "Listos para despejar cualquier tablero",
        sfxCue = "powerups",
        accent = Color(0xFF42E8FF)
    ),
    REALMS(
        title = "ESCENARIOS MÁGICOS",
        subtitle = "Todos los reinos desbloqueados",
        sfxCue = "realms",
        accent = Color(0xFF66F2B8)
    ),
    BLOCK_STYLES(
        title = "ESTILOS DE BLOQUES",
        subtitle = "Colección completa de gemas y runas",
        sfxCue = "blocks",
        accent = Color(0xFFFF86D0)
    ),
    SKINS(
        title = "BRUJITOS Y SKINS",
        subtitle = "Auras encantadas para tu personaje",
        sfxCue = "skins",
        accent = Color(0xFFE07BFF)
    ),
    LEVELS(
        title = "AVENTURA COMPLETA",
        subtitle = "Todos los niveles listos para jugar",
        sfxCue = "levels",
        accent = BlixoraGoldBright
    )
}

fun buildGiftRevealSteps(reward: GiftCodeReward): List<GiftRevealKind> = buildList {
    if (reward.rewardCoins > 0) add(GiftRevealKind.COINS)
    if (reward.bonusPowerUps > 0) add(GiftRevealKind.POWER_UPS)
    if (reward.unlockAllRealms) add(GiftRevealKind.REALMS)
    if (reward.unlockAllBlockStyles) add(GiftRevealKind.BLOCK_STYLES)
    if (reward.unlockAllSkins) add(GiftRevealKind.SKINS)
    if (reward.unlockAllLevels) add(GiftRevealKind.LEVELS)
}

private fun formatCount(value: Int): String =
    NumberFormat.getIntegerInstance(Locale("es")).format(value)

/**
 * Renders the animated open-chest eruption stage where each unlocked reward shoots
 * visibly upward directly out from inside the open enchanted chest.
 */
@Composable
fun GiftRewardEruptionStage(
    kind: GiftRevealKind,
    reward: GiftCodeReward,
    stageWidth: Dp,
    stageHeight: Dp,
    onPlaySfx: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val revealProgress = remember(kind) { Animatable(0f) }
    val chestRecoil = remember(kind) { Animatable(0f) }
    val inf = rememberInfiniteTransition(label = "eruption_glow")
    val beamRotation by inf.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(9000, easing = LinearEasing)),
        label = "beam_rot"
    )
    val floatBob by inf.animateFloat(
        initialValue = -6f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(tween(1200, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "float_bob"
    )

    LaunchedEffect(kind) {
        onPlaySfx(kind.sfxCue)
        revealProgress.snapTo(0f)
        chestRecoil.snapTo(1f)
        chestRecoil.animateTo(
            targetValue = 0f,
            animationSpec = spring(dampingRatio = 0.42f, stiffness = 360f)
        )
        revealProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 1250, easing = FastOutSlowInEasing)
        )
    }

    val p = revealProgress.value
    androidx.compose.foundation.layout.BoxWithConstraints(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        val actualW = maxWidth
        val actualH = maxHeight
        val chestSize = (actualW * 0.48f).coerceIn(135.dp, 208.dp)
        val openChestTopY = (actualH - chestSize + 18.dp).coerceIn(180.dp, actualH * 0.68f)
        val spawnOriginY = openChestTopY + chestSize * 0.22f

        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            // Radiant burst halo erupting upward from inside the open chest mouth
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
            ) {
                val origin = Offset(size.width / 2f, spawnOriginY.toPx())
                val maxR = size.minDimension * 0.68f * (0.5f + 0.5f * p)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            kind.accent.copy(alpha = 0.52f * (0.4f + 0.6f * p)),
                            BlixoraMagentaGlow.copy(alpha = 0.24f),
                            Color.Transparent
                        ),
                        center = origin,
                        radius = maxR.coerceAtLeast(1f)
                    ),
                    radius = maxR,
                    center = origin
                )
                // Shooting golden spark streaks radiating out of the chest
                val rayCount = 14
                for (i in 0 until rayCount) {
                    val spread = -0.95f + (i.toFloat() / (rayCount - 1)) * 1.9f
                    val angle = -PI.toFloat() / 2f + spread + sin((beamRotation * 0.03f) + i) * 0.04f
                    val dist = (45f + (i % 4) * 32f + p * 260f)
                    val sx = origin.x + cos(angle) * (dist * 0.42f)
                    val sy = origin.y + sin(angle) * (dist * 0.42f)
                    val ex = origin.x + cos(angle) * dist
                    val ey = origin.y + sin(angle) * dist
                    drawLine(
                        color = if (i % 2 == 0) BlixoraGoldHighlight.copy(alpha = 0.72f * (1f - p * 0.45f))
                        else kind.accent.copy(alpha = 0.68f * (1f - p * 0.45f)),
                        start = Offset(sx, sy),
                        end = Offset(ex, ey),
                        strokeWidth = if (i % 2 == 0) 4.5f else 3f
                    )
                }
            }

            // Open enchanted chest anchored lower-center so every item shoots UP out of it
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .offset(y = openChestTopY - 20.dp)
                    .scale(
                        scaleX = 1f + chestRecoil.value * 0.14f,
                        scaleY = 1f - chestRecoil.value * 0.12f
                    ),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_gift_chest_open),
                    contentDescription = "Cofre mágico abierto",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(chestSize)
                )
            }

            // Reward-specific animated eruption directly above/out of the open chest
            when (kind) {
                GiftRevealKind.COINS -> CoinsEruption(
                    coins = reward.rewardCoins,
                    progress = p,
                    floatBob = floatBob,
                    originY = openChestTopY,
                    stageWidth = actualW,
                    onTickSfx = { onPlaySfx("coins") }
                )
                GiftRevealKind.POWER_UPS -> PowerUpsEruption(
                    bonusCount = reward.bonusPowerUps,
                    progress = p,
                    floatBob = floatBob,
                    originY = openChestTopY,
                    stageWidth = actualW
                )
                GiftRevealKind.REALMS -> RealmsEruption(
                    progress = p,
                    floatBob = floatBob,
                    originY = openChestTopY,
                    stageWidth = actualW
                )
                GiftRevealKind.BLOCK_STYLES -> BlockStylesEruption(
                    progress = p,
                    floatBob = floatBob,
                    originY = openChestTopY,
                    stageWidth = actualW
                )
                GiftRevealKind.SKINS -> SkinsEruption(
                    progress = p,
                    floatBob = floatBob,
                    originY = openChestTopY,
                    stageWidth = actualW
                )
                GiftRevealKind.LEVELS -> LevelsEruption(
                    progress = p,
                    floatBob = floatBob,
                    originY = openChestTopY,
                    stageWidth = actualW,
                    onTickSfx = { onPlaySfx("coins") }
                )
            }
        }
    }
}

@Composable
private fun CoinsEruption(
    coins: Int,
    progress: Float,
    floatBob: Float,
    originY: Dp,
    stageWidth: Dp,
    onTickSfx: () -> Unit
) {
    var displayedCoins by remember(coins) { mutableIntStateOf(0) }
    LaunchedEffect(coins) {
        val steps = 22
        for (i in 1..steps) {
            val t = i.toFloat() / steps
            val eased = 1f - (1f - t) * (1f - t)
            displayedCoins = (coins * eased).roundToInt()
            if (i % 6 == 0) onTickSfx()
            delay(42)
        }
        displayedCoins = coins
    }

    val coinCount = 12
    val spreadX = (stageWidth * 0.40f).coerceIn(110.dp, 180.dp)
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        // Arcing fountain of 12 real AI coins bursting straight out of the chest
        for (i in 0 until coinCount) {
            val localT = ((progress - i * 0.032f) / 0.62f).coerceIn(0f, 1f)
            val norm = (i.toFloat() / (coinCount - 1)) * 2f - 1f
            val arcLift = sin(localT * PI.toFloat()) * 165f
            val targetX = norm * spreadX.value * (0.35f + 0.65f * localT)
            val targetY = originY.value - 18f - arcLift - (localT * 62f)
            val spinScaleX = cos(localT * 12f + i).coerceAtLeast(-1f)
            Image(
                painter = painterResource(id = R.drawable.img_blixora_coin),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .offset(x = targetX.dp, y = targetY.dp)
                    .size((24 + (i % 3) * 6).dp)
                    .alpha(if (localT <= 0f) 0f else (1f - (localT - 0.72f).coerceAtLeast(0f) * 3.2f).coerceIn(0f, 1f))
                    .graphicsLayer {
                        scaleX = 0.25f + kotlin.math.abs(spinScaleX) * 0.75f
                        scaleY = 0.4f + localT * 0.7f
                        rotationZ = norm * 42f * localT
                    }
            )
        }

        // Giant hero coin + animated odometer counter
        val heroT = (progress / 0.55f).coerceIn(0f, 1f)
        val heroY = originY - (176.dp * heroT) + floatBob.dp
        Column(
            modifier = Modifier
                .offset(y = heroY)
                .scale(0.35f + heroT * 0.65f)
                .alpha(heroT),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(contentAlignment = Alignment.Center) {
                Box(
                    modifier = Modifier
                        .size(116.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                listOf(BlixoraGoldHighlight.copy(alpha = 0.65f), Color.Transparent)
                            )
                        )
                )
                Image(
                    painter = painterResource(id = R.drawable.img_blixora_coin),
                    contentDescription = "Monedas desbloqueadas",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(86.dp)
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color(0xEE3B1D03))
                    .border(2.2.dp, BlixoraGoldHighlight, RoundedCornerShape(20.dp))
                    .padding(horizontal = 22.dp, vertical = 8.dp)
            ) {
                Text(
                    text = "+${formatCount(displayedCoins)} MONEDAS",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Black,
                    color = BlixoraGoldBright,
                    letterSpacing = 0.6.sp
                )
            }
        }
    }
}

@Composable
private fun PowerUpsEruption(
    bonusCount: Int,
    progress: Float,
    floatBob: Float,
    originY: Dp,
    stageWidth: Dp
) {
    val types = PowerUpType.entries
    val vfxFor: (PowerUpType) -> Int = {
        when (it) {
            PowerUpType.HAMMER -> R.drawable.vfx_hammer_impact
            PowerUpType.BOMB -> R.drawable.vfx_bomb_explosion
            PowerUpType.ROW_RAY -> R.drawable.vfx_lightning_beam
            PowerUpType.REROLL -> R.drawable.vfx_reroll_vortex
        }
    }
    val colSpan = (stageWidth * 0.21f).coerceIn(66.dp, 92.dp)

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        types.forEachIndexed { idx, type ->
            val localT = ((progress - idx * 0.11f) / 0.55f).coerceIn(0f, 1f)
            val norm = idx - 1.5f
            val riseHeight = if (idx == 1 || idx == 2) 196.dp else 148.dp
            val xOff = (colSpan.value * norm * localT).dp
            val yOff = originY - (riseHeight * localT) + (floatBob * (if (idx % 2 == 0) 0.8f else -0.8f)).dp

            Column(
                modifier = Modifier
                    .offset(x = xOff, y = yOff)
                    .scale(0.18f + localT * 0.82f)
                    .alpha(localT),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier.size(76.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = vfxFor(type)),
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        alpha = 0.65f,
                        modifier = Modifier
                            .size(74.dp)
                            .rotate(localT * 18f * (if (idx % 2 == 0) 1f else -1f))
                    )
                    PowerUpArtIcon(type = type, size = 54.dp)
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(BlixoraNightDeep.copy(alpha = 0.92f))
                        .border(1.4.dp, BlixoraGoldHighlight, RoundedCornerShape(10.dp))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "+$bonusCount",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Black,
                        color = BlixoraGoldBright
                    )
                }
                Text(
                    text = type.shortLabel,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
    }
}

@Composable
private fun RealmsEruption(
    progress: Float,
    floatBob: Float,
    originY: Dp,
    stageWidth: Dp
) {
    val themes = BoardTheme.entries
    val cardW = (stageWidth * 0.27f).coerceIn(84.dp, 118.dp)
    val cardH = cardW * 0.66f

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        themes.forEachIndexed { idx, theme ->
            val row = idx / 3
            val col = (idx % 3) - 1
            val localT = ((progress - idx * 0.08f) / 0.52f).coerceIn(0f, 1f)
            val targetX = (col * (cardW.value + 8f) * localT).dp
            val targetY = originY - (if (row == 0) 208.dp else 118.dp) * localT + (floatBob * (if (col == 0) 0.7f else -0.5f)).dp

            Column(
                modifier = Modifier
                    .offset(x = targetX, y = targetY)
                    .scale(0.18f + localT * 0.82f)
                    .alpha(localT),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(width = cardW, height = cardH)
                        .clip(RoundedCornerShape(12.dp))
                        .border(2.dp, theme.accent, RoundedCornerShape(12.dp))
                ) {
                    Image(
                        painter = painterResource(id = theme.realmBackdropRes()),
                        contentDescription = theme.label,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .background(Color.Black.copy(alpha = 0.62f))
                            .padding(vertical = 2.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = theme.label,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BlockStylesEruption(
    progress: Float,
    floatBob: Float,
    originY: Dp,
    stageWidth: Dp
) {
    val styles = BlockStyle.entries
    val gems = listOf(GemType.RUBY, GemType.SAPPHIRE, GemType.EMERALD, GemType.AMETHYST)
    val colSpan = (stageWidth * 0.21f).coerceIn(66.dp, 92.dp)

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        styles.forEachIndexed { idx, style ->
            val localT = ((progress - idx * 0.11f) / 0.52f).coerceIn(0f, 1f)
            val norm = idx - 1.5f
            val xOff = (colSpan.value * norm * localT).dp
            val yOff = originY - (if (idx == 1 || idx == 2) 196.dp else 148.dp) * localT +
                (floatBob * (if (idx % 2 == 0) 0.7f else -0.7f)).dp

            Column(
                modifier = Modifier
                    .offset(x = xOff, y = yOff)
                    .scale(0.18f + localT * 0.82f)
                    .alpha(localT),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(BlixoraNightDeep.copy(alpha = 0.88f))
                        .border(2.dp, BlixoraGoldHighlight, RoundedCornerShape(16.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    GemBlock(
                        gemType = gems[idx % gems.size],
                        size = 48.dp,
                        blockStyle = style
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = style.label,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Black,
                    color = BlixoraGoldBright,
                    textAlign = TextAlign.Center,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun SkinsEruption(
    progress: Float,
    floatBob: Float,
    originY: Dp,
    stageWidth: Dp
) {
    val skins = CharacterSkin.entries
    val stepX = (stageWidth * 0.185f).coerceIn(58.dp, 82.dp)

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        skins.forEachIndexed { idx, skin ->
            val localT = ((progress - idx * 0.09f) / 0.52f).coerceIn(0f, 1f)
            val norm = idx - 2f
            val arcLift = when (idx) {
                2 -> 212.dp
                1, 3 -> 166.dp
                else -> 114.dp
            }
            val xOff = (stepX.value * norm * localT).dp
            val yOff = originY - arcLift * localT + (floatBob * (if (idx % 2 == 0) 0.7f else -0.7f)).dp

            Column(
                modifier = Modifier
                    .offset(x = xOff, y = yOff)
                    .scale(0.18f + localT * 0.82f)
                    .alpha(localT),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                listOf(skin.auraColor.copy(alpha = 0.65f), BlixoraNightDeep)
                            )
                        )
                        .border(2.2.dp, skin.auraColor, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.char_blixora_witch),
                        contentDescription = skin.label,
                        contentScale = ContentScale.Fit,
                        colorFilter = skin.tintColor?.let { ColorFilter.tint(it, BlendMode.SrcAtop) },
                        modifier = Modifier.size(54.dp)
                    )
                }
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = skin.label,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun LevelsEruption(
    progress: Float,
    floatBob: Float,
    originY: Dp,
    stageWidth: Dp,
    onTickSfx: () -> Unit
) {
    var shownLevel by remember { mutableIntStateOf(1) }
    LaunchedEffect(Unit) {
        val steps = 20
        for (i in 1..steps) {
            val t = i.toFloat() / steps
            val eased = 1f - (1f - t) * (1f - t)
            shownLevel = (1 + (314 * eased)).roundToInt().coerceAtMost(315)
            if (i % 7 == 0) onTickSfx()
            delay(44)
        }
        shownLevel = 315
    }

    val heroT = (progress / 0.58f).coerceIn(0f, 1f)
    val heroY = originY - (196.dp * heroT) + floatBob.dp
    val sideOffset = (stageWidth * 0.24f).coerceIn(72.dp, 110.dp)

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        // Flanking floating ice gems and stars erupting from the chest
        listOf(-1f, 1f).forEach { dir ->
            Image(
                painter = painterResource(id = R.drawable.img_blixora_star),
                contentDescription = null,
                modifier = Modifier
                    .offset(
                        x = (sideOffset.value * dir * heroT).dp,
                        y = originY - (168.dp * heroT) - (floatBob * dir).dp
                    )
                    .size(46.dp)
                    .rotate(dir * 22f * heroT)
                    .alpha(heroT)
            )
            Image(
                painter = painterResource(id = R.drawable.img_blixora_ice_gem),
                contentDescription = null,
                modifier = Modifier
                    .offset(
                        x = (sideOffset.value * 0.72f * dir * heroT).dp,
                        y = originY - (94.dp * heroT) + (floatBob * dir * 0.6f).dp
                    )
                    .size(38.dp)
                    .alpha(heroT)
            )
        }

        Column(
            modifier = Modifier
                .offset(y = heroY)
                .scale(0.30f + heroT * 0.70f)
                .alpha(heroT),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(116.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            listOf(BlixoraGoldHighlight.copy(alpha = 0.72f), BlixoraPurpleBorder.copy(alpha = 0.25f), Color.Transparent)
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_blixora_star),
                    contentDescription = "Todos los niveles desbloqueados",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(92.dp)
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color(0xEE2B0E4A))
                    .border(2.2.dp, BlixoraGoldHighlight, RoundedCornerShape(20.dp))
                    .padding(horizontal = 22.dp, vertical = 8.dp)
            ) {
                Text(
                    text = "$shownLevel NIVELES",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Black,
                    color = BlixoraCloudGreen,
                    letterSpacing = 0.8.sp
                )
            }
        }
    }
}

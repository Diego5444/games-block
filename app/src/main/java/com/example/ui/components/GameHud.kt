package com.example.ui.components

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.MusicOff
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.VolumeMute
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AnimationLevel
import com.example.model.BoardTheme
import com.example.model.ComboFeedback
import com.example.model.GameMode
import com.example.model.LevelConfig
import com.example.model.PowerUpType
import com.example.ui.theme.*
import kotlinx.coroutines.delay

@Composable
fun TopGameHud(
    score: Int,
    highScore: Int,
    gameMode: GameMode,
    levelConfig: LevelConfig?,
    movesLeft: Int?,
    comboStreak: Int,
    soundEnabled: Boolean,
    musicEnabled: Boolean,
    onPauseClick: () -> Unit,
    onSoundToggle: () -> Unit,
    onMusicToggle: () -> Unit,
    boardTheme: BoardTheme = BoardTheme.MAGIC_CASTLE,
    animationLevel: AnimationLevel = AnimationLevel.FULL,
    coins: Int = 0,
    gemGoalCollected: Int = 0,
    modifier: Modifier = Modifier
) {
    val btnBorderColors = listOf(BlixoraGoldHighlight, BlixoraGoldBorder, boardTheme.accent)
    val iconActiveTint = BlixoraGoldBright

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 4.dp)
    ) {
        // Top control buttons row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Pause button (keeps M3 48dp minimum touch target)
            BlixoraMagicIconButton(
                icon = Icons.Default.Pause,
                contentDescription = "Pausa",
                onClick = onPauseClick,
                iconTint = iconActiveTint,
                containerTop = boardTheme.panelTop.copy(alpha = 0.94f),
                containerBottom = boardTheme.panelBottom.copy(alpha = 0.96f),
                borderColors = btnBorderColors,
                glowColor = boardTheme.glowColor,
                animationLevel = animationLevel,
                modifier = Modifier.testTag("pause_button")
            )

            // Center status badge: combo streak OR compact coin wallet pill
            if (comboStreak > 0) {
                StreakFlameBadge(comboStreak = comboStreak)
            } else {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(18.dp))
                        .background(boardTheme.panelBottom.copy(alpha = 0.90f))
                        .border(1.4.dp, BlixoraGoldHighlight.copy(alpha = 0.85f), RoundedCornerShape(18.dp))
                        .padding(horizontal = 12.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    BlixoraCoinIcon(size = 17.dp)
                    Text("$coins", fontSize = 13.sp, fontWeight = FontWeight.Black, color = BlixoraGoldBright)
                }
            }

            // Audio toggles (keep M3 48dp minimum touch targets)
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BlixoraMagicIconButton(
                    icon = if (musicEnabled) Icons.Default.MusicNote else Icons.Default.MusicOff,
                    contentDescription = if (musicEnabled) "Silenciar música" else "Activar música",
                    onClick = onMusicToggle,
                    iconSize = 22.dp,
                    iconTint = if (musicEnabled) iconActiveTint else WoodTextSecondary,
                    containerTop = boardTheme.panelTop.copy(alpha = 0.94f),
                    containerBottom = boardTheme.panelBottom.copy(alpha = 0.96f),
                    borderColors = btnBorderColors,
                    glowColor = boardTheme.glowColor,
                    animationLevel = animationLevel,
                    modifier = Modifier.testTag("music_toggle_button")
                )

                BlixoraMagicIconButton(
                    icon = if (soundEnabled) Icons.Default.VolumeUp else Icons.Default.VolumeMute,
                    contentDescription = if (soundEnabled) "Silenciar efectos" else "Activar efectos",
                    onClick = onSoundToggle,
                    iconSize = 22.dp,
                    iconTint = if (soundEnabled) iconActiveTint else WoodTextSecondary,
                    containerTop = boardTheme.panelTop.copy(alpha = 0.94f),
                    containerBottom = boardTheme.panelBottom.copy(alpha = 0.96f),
                    borderColors = btnBorderColors,
                    glowColor = boardTheme.glowColor,
                    animationLevel = animationLevel,
                    modifier = Modifier.testTag("sound_toggle_button")
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Mode specific stats
        when (gameMode) {
            is GameMode.Classic -> {
                ClassicScoreHeader(
                    score = score,
                    highScore = highScore,
                    boardTheme = boardTheme
                )
            }
            is GameMode.Adventure, is GameMode.DailyChallenge -> {
                if (levelConfig != null) {
                    AdventureScoreHeader(
                        levelConfig = levelConfig,
                        currentScore = score,
                        levelHighScore = highScore,
                        movesLeft = movesLeft,
                        gemGoalCollected = gemGoalCollected,
                        boardTheme = boardTheme,
                        animationLevel = animationLevel
                    )
                }
            }
        }
    }
}

@Composable
private fun ClassicScoreHeader(
    score: Int,
    highScore: Int,
    boardTheme: BoardTheme
) {
    val pillColors = listOf(
        boardTheme.panelTop.copy(alpha = 0.93f),
        boardTheme.panelBottom.copy(alpha = 0.96f)
    )
    val borderBrush = Brush.horizontalGradient(
        colors = listOf(BlixoraGoldBorder, BlixoraGoldHighlight, BlixoraGoldBorder)
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Current score plaque
        Box(
            modifier = Modifier
                .weight(1f)
                .shadow(10.dp, RoundedCornerShape(16.dp), spotColor = boardTheme.glowColor.copy(alpha = 0.45f))
                .clip(RoundedCornerShape(16.dp))
                .background(brush = Brush.verticalGradient(colors = pillColors))
                .border(2.dp, borderBrush, RoundedCornerShape(16.dp))
                .padding(vertical = 7.dp, horizontal = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "PUNTUACIÓN",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White.copy(alpha = 0.92f),
                    letterSpacing = 0.8.sp
                )
                Text(
                    text = score.toString(),
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White
                )
            }
        }

        // High score plaque
        Box(
            modifier = Modifier
                .weight(1f)
                .shadow(10.dp, RoundedCornerShape(16.dp), spotColor = boardTheme.glowColor.copy(alpha = 0.45f))
                .clip(RoundedCornerShape(16.dp))
                .background(brush = Brush.verticalGradient(colors = pillColors))
                .border(2.dp, borderBrush, RoundedCornerShape(16.dp))
                .padding(vertical = 7.dp, horizontal = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "RÉCORD",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White.copy(alpha = 0.92f),
                    letterSpacing = 0.8.sp
                )
                Text(
                    text = highScore.toString(),
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White
                )
            }
        }
    }
}

@Composable
private fun AdventureScoreHeader(
    levelConfig: LevelConfig,
    currentScore: Int,
    levelHighScore: Int,
    movesLeft: Int?,
    gemGoalCollected: Int,
    boardTheme: BoardTheme,
    animationLevel: AnimationLevel
) {
    val displayBest = maxOf(levelHighScore, currentScore)
    val isBeatingBest = currentScore > 0 && currentScore >= levelHighScore && levelHighScore > 0

    val targetScore = levelConfig.targetScore.coerceAtLeast(1)
    val rawProgress = (currentScore.toFloat() / targetScore).coerceIn(0f, 1f)
    val star1Frac = (levelConfig.star1Score.toFloat() / targetScore).coerceIn(0.15f, 0.92f)
    val star2Frac = (levelConfig.star2Score.toFloat() / targetScore).coerceIn(star1Frac + 0.05f, 0.96f)
    val animatedProgress by animateFloatAsState(
        targetValue = rawProgress,
        animationSpec = tween(420, easing = FastOutSlowInEasing),
        label = "progress_anim"
    )

    val isFullAnim = animationLevel != AnimationLevel.REDUCED
    val infiniteTransition = rememberInfiniteTransition(label = "adventure_hud_fx")
    val shimmerOffset by infiniteTransition.animateFloat(
        initialValue = -0.35f,
        targetValue = 1.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(if (animationLevel == AnimationLevel.FULL) 2100 else 3200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer_offset"
    )
    val sparklePulse by infiniteTransition.animateFloat(
        initialValue = 0.72f,
        targetValue = 1.25f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "sparkle_pulse"
    )

    val shape = RoundedCornerShape(18.dp)
    val borderBrush = Brush.horizontalGradient(
        colors = listOf(
            BlixoraGoldBorder,
            boardTheme.accent,
            BlixoraGoldHighlight,
            boardTheme.accent,
            BlixoraGoldBorder
        )
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(12.dp, shape, spotColor = boardTheme.glowColor.copy(alpha = 0.55f))
            .clip(shape)
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        boardTheme.panelTop.copy(alpha = 0.95f),
                        boardTheme.panelBottom.copy(alpha = 0.97f)
                    )
                )
            )
            .border(2.5.dp, borderBrush, shape)
    ) {
        // Decorative corner diamond filigree & soft top highlight inside plaque
        Canvas(modifier = Modifier.matchParentSize()) {
            val w = size.width
            val h = size.height
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(boardTheme.glowColor.copy(alpha = 0.16f), Color.Transparent),
                    startY = 0f,
                    endY = h * 0.45f
                ),
                size = Size(w, h * 0.45f)
            )
            // Corner micro-diamonds matching the realm gem color
            val pad = 9.dp.toPx()
            val d = 4.2.dp.toPx()
            listOf(
                Offset(pad, pad),
                Offset(w - pad, pad),
                Offset(pad, h - pad),
                Offset(w - pad, h - pad)
            ).forEach { center ->
                val diamond = Path().apply {
                    moveTo(center.x, center.y - d)
                    lineTo(center.x + d * 0.8f, center.y)
                    lineTo(center.x, center.y + d)
                    lineTo(center.x - d * 0.8f, center.y)
                    close()
                }
                drawPath(diamond, color = boardTheme.cornerGemCore.copy(alpha = 0.72f))
                drawCircle(
                    color = Color.White.copy(alpha = 0.85f),
                    radius = d * 0.25f,
                    center = Offset(center.x, center.y - d * 0.12f)
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            // Level title + realm spark badge + moves pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = boardTheme.accent,
                        modifier = Modifier
                            .size(16.dp)
                            .scale(if (isFullAnim) (0.95f + (sparklePulse - 0.72f) * 0.22f) else 1f)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = levelConfig.title,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Black,
                        color = boardTheme.accent,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                levelConfig.gemGoal?.let { (gem, goalCount) ->
                    val done = gemGoalCollected >= goalCount
                    Row(
                        modifier = Modifier
                            .padding(end = 6.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (done) Color(0xFF1A5A3E) else gem.shadowColor.copy(alpha = 0.85f))
                            .border(1.dp, if (done) BlixoraCloudGreen else gem.highlightColor, RoundedCornerShape(10.dp))
                            .padding(horizontal = 7.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        GemBlock(gemType = gem, size = 14.dp)
                        Text(
                            text = "${gemGoalCollected.coerceAtMost(goalCount)}/$goalCount",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White
                        )
                    }
                }

                if (movesLeft != null) {
                    val lowMoves = movesLeft <= 5
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                if (lowMoves) RubyPrimary.copy(alpha = 0.88f)
                                else boardTheme.frameTop.copy(alpha = 0.90f)
                            )
                            .border(
                                width = 1.dp,
                                color = if (lowMoves) RubyHighlight else boardTheme.accent.copy(alpha = 0.65f),
                                shape = RoundedCornerShape(10.dp)
                            )
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "Mov: $movesLeft",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(7.dp))

            // Animated themed magical progress bar with shimmering sweep, star milestones & glowing tip
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(18.dp)
                    .shadow(
                        elevation = if (rawProgress >= 1f) 8.dp else 4.dp,
                        shape = RoundedCornerShape(9.dp),
                        spotColor = boardTheme.glowColor.copy(alpha = 0.65f)
                    )
                    .clip(RoundedCornerShape(9.dp))
                    .background(boardTheme.cellEmpty)
                    .border(
                        width = 1.5.dp,
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                boardTheme.bevelHighlight.copy(alpha = 0.7f),
                                boardTheme.accent.copy(alpha = 0.9f),
                                boardTheme.bevelHighlight.copy(alpha = 0.7f)
                            )
                        ),
                        shape = RoundedCornerShape(9.dp)
                    )
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    val fillW = (w * animatedProgress).coerceIn(0f, w)

                    // Recessed inner top shadow
                    drawRoundRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(Color.Black.copy(alpha = 0.45f), Color.Transparent),
                            startY = 0f,
                            endY = h * 0.55f
                        ),
                        cornerRadius = CornerRadius(h / 2f, h / 2f)
                    )

                    if (fillW > 2f) {
                        val radius = CornerRadius(h / 2f, h / 2f)
                        drawRoundRect(
                            brush = Brush.horizontalGradient(
                                colors = listOf(
                                    boardTheme.progressStart,
                                    boardTheme.progressMid,
                                    boardTheme.progressEnd
                                ),
                                startX = 0f,
                                endX = w
                            ),
                            size = Size(fillW, h),
                            cornerRadius = radius
                        )

                        // Upper liquid-crystal glossy highlight
                        drawRoundRect(
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.52f),
                                    Color.White.copy(alpha = 0.08f)
                                ),
                                startY = 1.dp.toPx(),
                                endY = h * 0.52f
                            ),
                            topLeft = Offset(2.dp.toPx(), 1.5.dp.toPx()),
                            size = Size((fillW - 4.dp.toPx()).coerceAtLeast(0f), h * 0.42f),
                            cornerRadius = CornerRadius(h / 3f, h / 3f)
                        )

                        // Animated sweeping magic shimmer beam
                        if (isFullAnim) {
                            val beamX = w * shimmerOffset
                            val beamHalf = w * 0.14f
                            drawRoundRect(
                                brush = Brush.horizontalGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        Color.White.copy(alpha = 0.55f),
                                        Color.Transparent
                                    ),
                                    startX = beamX - beamHalf,
                                    endX = beamX + beamHalf
                                ),
                                size = Size(fillW, h),
                                cornerRadius = radius
                            )
                        }

                        // Glowing leading sparkle tip
                        if (fillW > h * 0.5f) {
                            val tipCenter = Offset((fillW - h * 0.25f).coerceIn(h * 0.35f, w - h * 0.35f), h / 2f)
                            val pulse = if (isFullAnim) sparklePulse else 1f
                            drawCircle(
                                color = boardTheme.progressEnd.copy(alpha = 0.55f),
                                radius = h * 0.48f * pulse.coerceAtMost(1.18f),
                                center = tipCenter
                            )
                            val sr = h * 0.30f * pulse.coerceAtMost(1.12f)
                            val starPath = Path().apply {
                                moveTo(tipCenter.x, tipCenter.y - sr)
                                lineTo(tipCenter.x + sr * 0.28f, tipCenter.y - sr * 0.28f)
                                lineTo(tipCenter.x + sr, tipCenter.y)
                                lineTo(tipCenter.x + sr * 0.28f, tipCenter.y + sr * 0.28f)
                                lineTo(tipCenter.x, tipCenter.y + sr)
                                lineTo(tipCenter.x - sr * 0.28f, tipCenter.y + sr * 0.28f)
                                lineTo(tipCenter.x - sr, tipCenter.y)
                                lineTo(tipCenter.x - sr * 0.28f, tipCenter.y - sr * 0.28f)
                                close()
                            }
                            drawPath(starPath, color = Color.White)
                        }
                    }

                    // Milestone notches for Star 1 and Star 2
                    listOf(star1Frac, star2Frac).forEach { frac ->
                        val nx = w * frac
                        drawLine(
                            color = Color.White.copy(alpha = if (animatedProgress >= frac) 0.72f else 0.28f),
                            start = Offset(nx, 2.dp.toPx()),
                            end = Offset(nx, h - 2.dp.toPx()),
                            strokeWidth = 1.5.dp.toPx()
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val percent = (rawProgress * 100).toInt()
                Column {
                    Text(
                        text = "$currentScore / ${levelConfig.targetScore} PTS ($percent%)",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (rawProgress >= 1f) BlixoraGoldBright else Color.White
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        if (isBeatingBest) {
                            BlixoraStarIcon(size = 12.dp)
                        }
                        Text(
                            text = if (isBeatingBest) "¡Nuevo récord de nivel: $displayBest!" else "Récord del nivel: $displayBest pts",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isBeatingBest) boardTheme.accent else Color.White.copy(alpha = 0.74f)
                        )
                    }
                }

                // 3 animated glowing stars indicator
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val star1 = currentScore >= levelConfig.star1Score
                    val star2 = currentScore >= levelConfig.star2Score
                    val star3 = currentScore >= levelConfig.targetScore

                    ThemedProgressStar(
                        earned = star1,
                        boardTheme = boardTheme,
                        contentDescription = "Estrella 1"
                    )
                    ThemedProgressStar(
                        earned = star2,
                        boardTheme = boardTheme,
                        contentDescription = "Estrella 2"
                    )
                    ThemedProgressStar(
                        earned = star3,
                        boardTheme = boardTheme,
                        contentDescription = "Estrella 3"
                    )
                }
            }
        }
    }
}

@Composable
private fun ThemedProgressStar(
    earned: Boolean,
    boardTheme: BoardTheme,
    contentDescription: String
) {
    val popScale by animateFloatAsState(
        targetValue = if (earned) 1.12f else 0.92f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "star_pop"
    )
    val haloColor = remember(boardTheme) { boardTheme.glowColor.copy(alpha = 0.45f) }

    Box(
        modifier = Modifier
            .size(24.dp)
            .scale(popScale)
            .clip(CircleShape)
            .background(
                if (earned) haloColor else boardTheme.cellEmpty.copy(alpha = 0.65f)
            )
            .border(
                width = if (earned) 1.dp else 0.75.dp,
                color = if (earned) BlixoraGoldHighlight.copy(alpha = 0.85f) else boardTheme.cellBorder.copy(alpha = 0.55f),
                shape = CircleShape
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Default.Star,
            contentDescription = contentDescription,
            tint = if (earned) BlixoraGoldBright else boardTheme.bevelHighlight.copy(alpha = 0.42f),
            modifier = Modifier.size(16.dp)
        )
    }
}

@Composable
fun StreakFlameBadge(comboStreak: Int) {
    val transition = rememberInfiniteTransition(label = "flame")
    val pulseScale by transition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "flame_scale"
    )

    Box(
        modifier = Modifier
            .scale(pulseScale)
            .shadow(8.dp, RoundedCornerShape(20.dp), spotColor = TopazPrimary)
            .clip(RoundedCornerShape(20.dp))
            .background(
                brush = Brush.horizontalGradient(
                    colors = listOf(RubyPrimary, TopazPrimary, WoodGoldAccent)
                )
            )
            .border(1.5.dp, Color.White.copy(alpha = 0.8f), RoundedCornerShape(20.dp))
            .padding(horizontal = 14.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            BlixoraFlameIcon(size = 20.dp)
            Text(
                text = "RACHA x$comboStreak",
                fontSize = 13.sp,
                fontWeight = FontWeight.Black,
                color = Color.White
            )
        }
    }
}

@Composable
fun ComboBannerOverlay(
    feedback: ComboFeedback?,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = feedback != null,
        enter = scaleIn(spring(dampingRatio = Spring.DampingRatioMediumBouncy)) + fadeIn(),
        exit = scaleOut() + fadeOut(),
        modifier = modifier
    ) {
        if (feedback != null) {
            LaunchedEffect(feedback.id) {
                delay(1200)
                onDismiss()
            }

            Box(
                modifier = Modifier
                    .shadow(16.dp, RoundedCornerShape(24.dp), spotColor = WoodGoldAccent)
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                RubyPrimary,
                                WoodPlaque,
                                WoodDarkBackground
                            )
                        )
                    )
                    .border(2.5.dp, WoodGoldAccent, RoundedCornerShape(24.dp))
                    .padding(horizontal = 24.dp, vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = feedback.title,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Black,
                        color = WoodGoldAccent,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = "+${feedback.bonusPoints} PTS",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }
    }
}

/**
 * Compact active power-up action bar docked neatly between the board and piece tray.
 * Shows Hammer, 3x3 Bomb, Row Ray, and Reroll with live inventory badges and armed cancel pill.
 */
@Composable
fun PowerUpActionBar(
    powerUps: Map<PowerUpType, Int>,
    activePowerUp: PowerUpType?,
    boardTheme: BoardTheme,
    onPowerUpClick: (PowerUpType) -> Unit,
    onCancelArmed: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (activePowerUp != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 4.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFF421A5E).copy(alpha = 0.95f))
                    .border(1.5.dp, BlixoraGoldHighlight, RoundedCornerShape(14.dp))
                    .clickable { onCancelArmed() }
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    PowerUpArtIcon(type = activePowerUp, size = 20.dp)
                    Text(
                        text = "Toca una casilla para usar ${activePowerUp.label}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        color = BlixoraGoldHighlight,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Cancelar poder",
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PowerUpType.entries.forEach { type ->
                val count = powerUps[type] ?: 0
                val armed = activePowerUp == type
                val enabled = count > 0 || armed
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .testTag("powerup_btn_${type.name.lowercase()}")
                        .heightIn(min = 42.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            when {
                                armed -> BlixoraGoldMain
                                enabled -> boardTheme.panelTop.copy(alpha = 0.92f)
                                else -> boardTheme.panelBottom.copy(alpha = 0.60f)
                            }
                        )
                        .border(
                            width = if (armed) 2.dp else 1.2.dp,
                            color = when {
                                armed -> Color.White
                                enabled -> boardTheme.accent.copy(alpha = 0.8f)
                                else -> Color.White.copy(alpha = 0.16f)
                            },
                            shape = RoundedCornerShape(14.dp)
                        )
                        .clickable(enabled = enabled) { onPowerUpClick(type) }
                        .padding(horizontal = 6.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    PowerUpArtIcon(
                        type = type,
                        size = 24.dp,
                        alpha = if (enabled) 1f else 0.38f
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "$count",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Black,
                        color = if (armed) BlixoraDarkText else if (enabled) BlixoraGoldBright else Color.White.copy(alpha = 0.4f)
                    )
                }
            }
        }
    }
}

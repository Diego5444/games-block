package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.R
import com.example.engine.AdventureLevels
import com.example.model.AnimationLevel
import com.example.model.BlockStyle
import com.example.model.BoardTheme
import com.example.model.CharacterSkin
import com.example.model.DifficultyMode
import com.example.model.GemType
import com.example.model.LocalGameData
import com.example.model.PowerUpType
import com.example.ui.components.BlixoraCoinIcon
import com.example.ui.components.BlixoraMagicIconButton
import com.example.ui.components.BlixoraMagicPrimaryButton
import com.example.ui.components.BlixoraMagicSecondaryButton
import com.example.ui.components.CollectionShopDialog
import com.example.ui.components.DailyRewardDialog
import com.example.ui.components.GemBlock
import com.example.ui.components.MissionsDialog
import com.example.ui.components.RedeemGiftCodeDialog
import com.example.ui.theme.BlixoraCloudGreen
import com.example.ui.theme.BlixoraCrestBottom
import com.example.ui.theme.BlixoraCrestTop
import com.example.ui.theme.BlixoraDarkText
import com.example.ui.theme.BlixoraGoldBorder
import com.example.ui.theme.BlixoraGoldBright
import com.example.ui.theme.BlixoraGoldDeep
import com.example.ui.theme.BlixoraGoldHighlight
import com.example.ui.theme.BlixoraGoldMain
import com.example.ui.theme.BlixoraMagentaGlow
import com.example.ui.theme.BlixoraNightDeep
import com.example.ui.theme.BlixoraPlumCard
import com.example.ui.theme.BlixoraPlumDark
import com.example.ui.theme.BlixoraPurpleBorder
import com.example.ui.theme.BlixoraVioletAura
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun HomeScreen(
    classicHighScore: Int,
    totalAdventureScore: Int,
    totalStars: Int,
    unlockedLevel: Int,
    playerAlias: String,
    difficultyMode: DifficultyMode,
    animationLevel: AnimationLevel = AnimationLevel.FULL,
    isCloudSignedIn: Boolean,
    coins: Int = 150,
    dailyStreakDay: Int = 0,
    canClaimDaily: Boolean = false,
    dailyChallengeCompletedToday: Boolean = false,
    hasClaimableMission: Boolean = false,
    hasSavedMatch: Boolean = false,
    claimedMissions: Set<String> = emptySet(),
    metaSnapshot: LocalGameData = LocalGameData(),
    selectedBlockStyle: BlockStyle = BlockStyle.CARTOON_GEM,
    unlockedBlockStyles: Set<String> = setOf(BlockStyle.CARTOON_GEM.name),
    selectedCharacterSkin: CharacterSkin = CharacterSkin.CLASSIC,
    unlockedSkins: Set<String> = setOf(CharacterSkin.CLASSIC.name),
    selectedBoardTheme: BoardTheme = BoardTheme.MAGIC_CASTLE,
    unlockedRealms: Set<String> = setOf(BoardTheme.MAGIC_CASTLE.name),
    powerUps: Map<PowerUpType, Int> = emptyMap(),
    rewardToast: String? = null,
    isRedeemingGiftCode: Boolean = false,
    giftCodeFeedback: String? = null,
    giftCodeSuccess: Boolean = false,
    onStartClassic: () -> Unit,
    onContinueSavedGame: () -> Unit = {},
    onStartDailyChallenge: () -> Unit = {},
    onClaimDailyReward: () -> Unit = {},
    onClaimMission: (String) -> Unit = {},
    onSelectOrUnlockBlockStyle: (BlockStyle) -> Unit = {},
    onSelectOrUnlockSkin: (CharacterSkin) -> Unit = {},
    onSelectOrUnlockRealm: (BoardTheme) -> Unit = {},
    onBuyPowerUp: (PowerUpType) -> Unit = {},
    onRedeemGiftCode: (String) -> Unit = {},
    onClearGiftCodeFeedback: () -> Unit = {},
    onGoToAdventure: () -> Unit,
    onGoToRecords: () -> Unit,
    onGoToSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showDailyDialog by remember { mutableStateOf(false) }
    var showMissionsDialog by remember { mutableStateOf(false) }
    var showShopDialog by remember { mutableStateOf(false) }
    var showGiftCodeDialog by remember { mutableStateOf(false) }
    val animEnabled = animationLevel != AnimationLevel.REDUCED
    val animAmp = when (animationLevel) {
        AnimationLevel.FULL -> 1f
        AnimationLevel.BALANCED -> 0.65f
        AnimationLevel.REDUCED -> 0.30f
    }

    val infiniteTransition = rememberInfiniteTransition(label = "blixora_home_loop")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "home_phase"
    )
    val shimmerX by infiniteTransition.animateFloat(
        initialValue = -220f,
        targetValue = 720f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "logo_shimmer"
    )
    val playPulse by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (animEnabled) 1.022f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1050, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "play_pulse"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(BlixoraNightDeep)
    ) {
        // 1. Magical Night Castle & Moon Background
        Image(
            painter = painterResource(id = R.drawable.bg_blixora_home),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // Subtle dark violet vignette so buttons and stats pop sharply
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to BlixoraNightDeep.copy(alpha = 0.25f),
                        0.45f to Color.Transparent,
                        0.72f to BlixoraNightDeep.copy(alpha = 0.30f),
                        1.0f to BlixoraNightDeep.copy(alpha = 0.68f)
                    )
                )
        )

        // 2. Ambient sparkling stars & floating gems
        if (animEnabled) {
            AmbientMagicSparkles(phase = phase, amp = animAmp)
        }
        DecorativeFloatingGems(phase = phase, amp = animAmp)

        // 3. Responsive, scrollable safe-area foreground content
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            val availableHeight = maxHeight
            val availableWidth = maxWidth
            val isCompactHeight = availableHeight < 680.dp
            val isTallHeight = availableHeight >= 800.dp
            val heroHeight = (availableHeight * if (isCompactHeight) 0.34f else 0.39f)
                .coerceIn(248.dp, 400.dp)
            val horizontalPad = if (availableWidth < 360.dp) 12.dp else 18.dp
            val primaryBtnHeight = if (isCompactHeight) 50.dp else if (isTallHeight) 60.dp else 56.dp
            val secondaryBtnHeight = if (isCompactHeight) 48.dp else if (isTallHeight) 56.dp else 52.dp
            val rowBtnHeight = if (isCompactHeight) 48.dp else if (isTallHeight) 54.dp else 50.dp

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = horizontalPad, vertical = if (isCompactHeight) 8.dp else 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 540.dp)
                        .heightIn(min = (availableHeight - if (isCompactHeight) 16.dp else 24.dp).coerceAtLeast(0.dp)),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    // Top Cluster: Player Pill + Meta Chips
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                // Top Bar: Player Pill + Trophy & Settings Circles
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(24.dp))
                            .background(BlixoraPlumDark.copy(alpha = 0.86f))
                            .border(1.2.dp, BlixoraPurpleBorder.copy(alpha = 0.45f), RoundedCornerShape(24.dp))
                            .padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isCloudSignedIn) BlixoraCloudGreen.copy(alpha = 0.18f)
                                    else Color.White.copy(alpha = 0.10f)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isCloudSignedIn) Icons.Default.CloudDone else Icons.Default.CloudOff,
                                contentDescription = if (isCloudSignedIn) "Nube conectada" else "Sin conexión a la nube",
                                tint = if (isCloudSignedIn) BlixoraCloudGreen else Color(0xFFBBAAD4),
                                modifier = Modifier.size(14.dp)
                            )
                        }
                        Text(
                            text = "$playerAlias · ${difficultyMode.shortLabel}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White,
                            maxLines = 1
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        BlixoraMagicIconButton(
                            icon = Icons.Default.EmojiEvents,
                            contentDescription = "Salón de Récords",
                            onClick = onGoToRecords,
                            animationLevel = animationLevel,
                            modifier = Modifier.testTag("home_records_icon_button")
                        )

                        BlixoraMagicIconButton(
                            icon = Icons.Default.Settings,
                            contentDescription = "Ajustes",
                            onClick = onGoToSettings,
                            animationLevel = animationLevel,
                            modifier = Modifier.testTag("settings_button")
                        )
                    }
                }

                // Top Bar: Player Pill + Trophy & Settings Circles
                Spacer(modifier = Modifier.height(6.dp))

                // Quick Meta Row: Coins wallet + Daily Rewards + Missions + Shop
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(18.dp))
                            .background(Color(0xFF3A2404).copy(alpha = 0.90f))
                            .border(1.3.dp, BlixoraGoldHighlight, RoundedCornerShape(18.dp))
                            .padding(horizontal = 11.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        BlixoraCoinIcon(size = 18.dp)
                        Text("$coins", fontSize = 12.sp, color = BlixoraGoldBright, fontWeight = FontWeight.Black)
                    }

                    HomeMetaChip(
                        label = "Diario",
                        icon = Icons.Default.CardGiftcard,
                        hasBadge = canClaimDaily,
                        onClick = { showDailyDialog = true },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_daily_reward_button")
                    )
                    HomeMetaChip(
                        label = "Misiones",
                        icon = Icons.Default.TaskAlt,
                        hasBadge = hasClaimableMission,
                        onClick = { showMissionsDialog = true },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_missions_button")
                    )
                    HomeMetaChip(
                        label = "Tienda",
                        icon = Icons.Default.Storefront,
                        hasBadge = false,
                        onClick = { showShopDialog = true },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_shop_button")
                    )
                }

                    }

                    // Center Cluster: Adaptive Hero Stage (scales with screen height!)
                    BlixoraHeroStage(
                        phase = phase,
                        shimmerX = shimmerX,
                        amp = animAmp,
                        stageHeight = heroHeight
                    )

                    // Bottom Cluster: Stat Cards + Action Buttons + Tagline anchored nicely to bottom
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(if (isCompactHeight) 10.dp else 14.dp)
                    ) {
                        // 3 Stat Cards matching mockup borders (Gold / Purple / Gold)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            BlixoraStatCard(
                                label = "CLÁSICO",
                                value = classicHighScore.toString(),
                                borderColor = BlixoraGoldBorder,
                                glowColor = BlixoraGoldMain,
                                isTall = isTallHeight,
                                modifier = Modifier.weight(1f)
                            )
                            BlixoraStatCard(
                                label = "AVENTURA",
                                value = totalAdventureScore.toString(),
                                borderColor = BlixoraPurpleBorder,
                                glowColor = BlixoraMagentaGlow,
                                isTall = isTallHeight,
                                modifier = Modifier.weight(1f)
                            )
                            BlixoraStatCard(
                                label = "ESTRELLAS",
                                value = "$totalStars/${AdventureLevels.MAX_TOTAL_STARS}",
                                borderColor = BlixoraGoldBorder,
                                glowColor = BlixoraGoldMain,
                                isTall = isTallHeight,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        // Action Buttons Stack
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(if (isCompactHeight) 9.dp else 12.dp)
                        ) {
                            if (hasSavedMatch) {
                                BlixoraMagicPrimaryButton(
                                    text = "CONTINUAR PARTIDA",
                                    leadingIcon = Icons.Default.PlayArrow,
                                    height = primaryBtnHeight,
                                    fontSize = if (isCompactHeight) 15.sp else 16.sp,
                                    animationLevel = animationLevel,
                                    onClick = onContinueSavedGame,
                                    modifier = Modifier
                                        .testTag("continue_saved_button")
                                        .fillMaxWidth()
                                        .scale(playPulse)
                                )
                            }

                            BlixoraMagicPrimaryButton(
                                text = "MODO CLÁSICO",
                                leadingIcon = Icons.Default.PlayArrow,
                                height = primaryBtnHeight,
                                fontSize = if (isCompactHeight) 16.sp else 18.sp,
                                animationLevel = animationLevel,
                                onClick = onStartClassic,
                                modifier = Modifier
                                    .testTag("play_classic_button")
                                    .fillMaxWidth()
                                    .scale(if (hasSavedMatch) 1f else playPulse)
                            )

                            BlixoraMagicSecondaryButton(
                                text = "AVENTURA (Nvl $unlockedLevel/${AdventureLevels.TOTAL_LEVELS})",
                                leadingIcon = Icons.Default.Star,
                                height = secondaryBtnHeight,
                                borderAccent = BlixoraPurpleBorder,
                                borderHighlight = BlixoraGoldHighlight,
                                iconTint = BlixoraGoldBright,
                                glowColor = BlixoraMagentaGlow,
                                animationLevel = animationLevel,
                                onClick = onGoToAdventure,
                                modifier = Modifier
                                    .testTag("play_adventure_button")
                                    .fillMaxWidth()
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                BlixoraMagicSecondaryButton(
                                    text = if (dailyChallengeCompletedToday) "RETO LISTO" else "RETO DIARIO",
                                    leadingIcon = if (dailyChallengeCompletedToday) Icons.Default.CheckCircle else Icons.Default.CalendarToday,
                                    height = rowBtnHeight,
                                    fontSize = 12.sp,
                                    borderAccent = if (dailyChallengeCompletedToday) BlixoraCloudGreen else BlixoraGoldHighlight,
                                    iconTint = if (dailyChallengeCompletedToday) BlixoraCloudGreen else BlixoraGoldBright,
                                    animationLevel = animationLevel,
                                    onClick = onStartDailyChallenge,
                                    modifier = Modifier
                                        .testTag("play_daily_button")
                                        .weight(1f)
                                )

                                BlixoraMagicSecondaryButton(
                                    text = "RÉCORDS",
                                    leadingIcon = Icons.Default.EmojiEvents,
                                    height = rowBtnHeight,
                                    fontSize = 12.sp,
                                    animationLevel = animationLevel,
                                    onClick = onGoToRecords,
                                    modifier = Modifier
                                        .testTag("play_records_button")
                                        .weight(1f)
                                )
                            }
                        }

                        Text(
                            text = "¡315 niveles, poderes mágicos, reto diario y ranking global!",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color.White.copy(alpha = 0.90f),
                            textAlign = TextAlign.Center,
                            style = TextStyle(
                                shadow = Shadow(
                                    color = BlixoraNightDeep,
                                    offset = Offset(0f, 2f),
                                    blurRadius = 6f
                                )
                            ),
                            modifier = Modifier.padding(top = 2.dp, bottom = 4.dp)
                        )
                    }
                }
            }
        }

        if (showDailyDialog) {
            DailyRewardDialog(
                streakDay = dailyStreakDay,
                canClaim = canClaimDaily,
                onClaim = onClaimDailyReward,
                onDismiss = { showDailyDialog = false }
            )
        }
        if (showMissionsDialog) {
            MissionsDialog(
                snapshot = metaSnapshot,
                claimedMissions = claimedMissions,
                onClaimMission = onClaimMission,
                onDismiss = { showMissionsDialog = false }
            )
        }
        if (showShopDialog) {
            CollectionShopDialog(
                coins = coins,
                selectedBlockStyle = selectedBlockStyle,
                unlockedBlockStyles = unlockedBlockStyles,
                selectedCharacterSkin = selectedCharacterSkin,
                unlockedSkins = unlockedSkins,
                selectedBoardTheme = selectedBoardTheme,
                unlockedRealms = unlockedRealms,
                powerUps = powerUps,
                onSelectOrUnlockBlockStyle = onSelectOrUnlockBlockStyle,
                onSelectOrUnlockSkin = onSelectOrUnlockSkin,
                onSelectOrUnlockRealm = onSelectOrUnlockRealm,
                onBuyPowerUp = onBuyPowerUp,
                onOpenGiftCode = {
                    showShopDialog = false
                    onClearGiftCodeFeedback()
                    showGiftCodeDialog = true
                },
                onDismiss = { showShopDialog = false }
            )
        }
        LaunchedEffect(giftCodeSuccess) {
            if (giftCodeSuccess) showGiftCodeDialog = false
        }
        if (showGiftCodeDialog) {
            RedeemGiftCodeDialog(
                isSignedIn = isCloudSignedIn,
                isRedeeming = isRedeemingGiftCode,
                feedbackMessage = giftCodeFeedback,
                isSuccess = giftCodeSuccess,
                onRedeem = onRedeemGiftCode,
                onGoToSignIn = onGoToRecords,
                onDismiss = {
                    showGiftCodeDialog = false
                    onClearGiftCodeFeedback()
                }
            )
        }

        rewardToast?.let { toast ->
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .padding(top = 64.dp)
                    .zIndex(90f)
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color(0xEE2B0E4A))
                    .border(1.5.dp, BlixoraGoldHighlight, RoundedCornerShape(18.dp))
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Text(
                    text = toast,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Black,
                    color = BlixoraGoldBright
                )
            }
        }
    }
}

@Composable
private fun HomeMetaChip(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    hasBadge: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(BlixoraPlumDark.copy(alpha = 0.90f))
                .border(1.2.dp, if (hasBadge) BlixoraGoldHighlight else BlixoraPurpleBorder.copy(alpha = 0.55f), RoundedCornerShape(16.dp))
                .clickable(onClick = onClick)
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (hasBadge) BlixoraGoldHighlight else BlixoraGoldBright,
                modifier = Modifier.size(15.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = label,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                maxLines = 1
            )
        }
        if (hasBadge) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 2.dp, y = (-2).dp)
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFFF4D6D))
                    .border(1.dp, Color.White, CircleShape)
            )
        }
    }
}

@Composable
private fun BlixoraHeroStage(
    phase: Float,
    shimmerX: Float,
    amp: Float,
    stageHeight: Dp = 322.dp
) {
    // Asynchronous smooth hovering motions for witch and wizard
    val witchFloatY = (sin(phase) * 9f * amp).dp
    val witchTilt = sin(phase * 0.85f) * 3.8f * amp
    val witchScale = 1f + sin(phase * 1.3f) * 0.025f * amp
    val witchGlowAlpha = 0.42f + (sin(phase * 2.1f) * 0.5f + 0.5f) * 0.36f * amp

    val wizardFloatY = (sin(phase + 2.15f) * 10f * amp).dp
    val wizardTilt = sin(phase * 0.9f + 1.4f) * -4.2f * amp
    val wizardScale = 1f + sin(phase * 1.25f + 1.8f) * 0.028f * amp
    val wizardGlowAlpha = 0.38f + (sin(phase * 2.3f + 0.9f) * 0.5f + 0.5f) * 0.38f * amp

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .height(stageHeight),
        contentAlignment = Alignment.BottomCenter
    ) {
        val characterByWidth = maxWidth * 0.52f
        val characterByHeight = stageHeight * 0.66f
        val characterSize = minOf(characterByWidth, characterByHeight).coerceIn(138.dp, 240.dp)
        val charTopOffset = (stageHeight * 0.05f).coerceIn(4.dp, 26.dp)

        // Witch Girl (Left) — floating gently with pulsing purple staff orb aura
        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .offset(x = (-10).dp, y = charTopOffset + 4.dp + witchFloatY)
                .size(characterSize)
                .rotate(witchTilt)
                .scale(witchScale),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                // Soft purple halo behind her body
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            BlixoraMagentaGlow.copy(alpha = 0.28f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.48f, size.height * 0.50f),
                        radius = size.minDimension * 0.55f
                    ),
                    radius = size.minDimension * 0.55f,
                    center = Offset(size.width * 0.48f, size.height * 0.50f)
                )
                // Bright pulsing orb glow aligned with her staff crystal
                val orbCenter = Offset(size.width * 0.19f, size.height * 0.35f)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color.White.copy(alpha = witchGlowAlpha * 0.75f),
                            BlixoraMagentaGlow.copy(alpha = witchGlowAlpha),
                            BlixoraVioletAura.copy(alpha = witchGlowAlpha * 0.4f),
                            Color.Transparent
                        ),
                        center = orbCenter,
                        radius = size.minDimension * 0.24f
                    ),
                    radius = size.minDimension * 0.24f,
                    center = orbCenter
                )
            }
            Image(
                painter = painterResource(id = R.drawable.char_blixora_witch),
                contentDescription = "Brujita mágica de Blixora",
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize()
            )
        }

        // Wizard Boy (Right) — floating gently with pulsing golden spellbook/flame aura
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = 10.dp, y = charTopOffset + wizardFloatY)
                .size(characterSize)
                .rotate(wizardTilt)
                .scale(wizardScale),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                // Soft violet-blue aura behind him
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            BlixoraVioletAura.copy(alpha = 0.28f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.55f, size.height * 0.52f),
                        radius = size.minDimension * 0.55f
                    ),
                    radius = size.minDimension * 0.55f,
                    center = Offset(size.width * 0.55f, size.height * 0.52f)
                )
                // Warm pulsing golden glow aligned with his flame spell
                val flameCenter = Offset(size.width * 0.20f, size.height * 0.40f)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            BlixoraGoldHighlight.copy(alpha = wizardGlowAlpha * 0.8f),
                            BlixoraGoldMain.copy(alpha = wizardGlowAlpha * 0.65f),
                            Color.Transparent
                        ),
                        center = flameCenter,
                        radius = size.minDimension * 0.25f
                    ),
                    radius = size.minDimension * 0.25f,
                    center = flameCenter
                )
                // Subtle golden glow above open spellbook pages
                val bookCenter = Offset(size.width * 0.72f, size.height * 0.58f)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            BlixoraGoldHighlight.copy(alpha = wizardGlowAlpha * 0.65f),
                            BlixoraGoldMain.copy(alpha = wizardGlowAlpha * 0.35f),
                            Color.Transparent
                        ),
                        center = bookCenter,
                        radius = size.minDimension * 0.20f
                    ),
                    radius = size.minDimension * 0.20f,
                    center = bookCenter
                )
            }
            Image(
                painter = painterResource(id = R.drawable.char_blixora_wizard),
                contentDescription = "Mago aprendiz de Blixora",
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize()
            )
        }

        // Centered BLIXORA Logo Crest overlapping lower bodies of witch & wizard
        BlixoraLogoCrest(
            phase = phase,
            shimmerX = shimmerX,
            amp = amp,
            compact = maxWidth < 345.dp || stageHeight < 275.dp,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = (stageHeight * 0.02f).coerceIn(0.dp, 10.dp))
        )
    }
}

@Composable
private fun BlixoraLogoCrest(
    phase: Float,
    shimmerX: Float,
    amp: Float,
    compact: Boolean = false,
    modifier: Modifier = Modifier
) {
    val wordSize = if (compact) 34.sp else 42.sp
    val oSize = if (compact) 31.dp else 38.dp
    val boxMinW = if (compact) 244.dp else 278.dp
    val bannerScale = 1f + sin(phase * 1.1f) * 0.015f * amp
    val shimmerBrush = Brush.linearGradient(
        colors = listOf(
            BlixoraGoldDeep,
            BlixoraGoldBright,
            BlixoraGoldHighlight,
            BlixoraGoldMain,
            BlixoraGoldDeep
        ),
        start = Offset(shimmerX, 0f),
        end = Offset(shimmerX + 240f, 120f)
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .scale(bannerScale),
        contentAlignment = Alignment.Center
    ) {
        // Swirling magical purple & gold ribbons radiating behind the crest
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(145.dp)
                .offset(y = 8.dp)
        ) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val pulse = 1f + sin(phase * 2f) * 0.06f * amp

            // Broad radiant aura behind the crest
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        BlixoraMagentaGlow.copy(alpha = 0.45f),
                        BlixoraVioletAura.copy(alpha = 0.28f),
                        Color.Transparent
                    ),
                    center = Offset(cx, cy),
                    radius = size.width * 0.48f * pulse
                ),
                radius = size.width * 0.48f * pulse,
                center = Offset(cx, cy)
            )

            // Left purple magic swirl arc
            val leftSwirl = Path().apply {
                moveTo(cx - size.width * 0.36f, cy - 4f)
                cubicTo(
                    cx - size.width * 0.50f, cy - 30f,
                    cx - size.width * 0.48f, cy + 32f,
                    cx - size.width * 0.22f, cy + 28f
                )
            }
            drawPath(
                path = leftSwirl,
                brush = Brush.horizontalGradient(
                    listOf(Color.Transparent, BlixoraMagentaGlow.copy(alpha = 0.85f), BlixoraGoldBright)
                ),
                style = Stroke(width = 16f, cap = StrokeCap.Round)
            )
            drawPath(
                path = leftSwirl,
                brush = Brush.horizontalGradient(
                    listOf(Color.Transparent, Color.White.copy(alpha = 0.85f), BlixoraGoldHighlight)
                ),
                style = Stroke(width = 4.5f, cap = StrokeCap.Round)
            )

            // Right golden magic swirl arc
            val rightSwirl = Path().apply {
                moveTo(cx + size.width * 0.36f, cy - 4f)
                cubicTo(
                    cx + size.width * 0.50f, cy - 26f,
                    cx + size.width * 0.48f, cy + 34f,
                    cx + size.width * 0.22f, cy + 28f
                )
            }
            drawPath(
                path = rightSwirl,
                brush = Brush.horizontalGradient(
                    listOf(BlixoraGoldBright, BlixoraGoldMain.copy(alpha = 0.85f), Color.Transparent)
                ),
                style = Stroke(width = 16f, cap = StrokeCap.Round)
            )
            drawPath(
                path = rightSwirl,
                brush = Brush.horizontalGradient(
                    listOf(BlixoraGoldHighlight, Color.White.copy(alpha = 0.8f), Color.Transparent)
                ),
                style = Stroke(width = 4.5f, cap = StrokeCap.Round)
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {
            // 5 Faceted Gems arcing cleanly ON TOP of (in front of) the crest border
            Row(
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.Bottom,
                modifier = Modifier
                    .zIndex(3f)
                    .offset(y = 10.dp)
            ) {
                val gemArc = listOf(
                    Triple(GemType.RUBY, 30.dp, 6.dp),
                    Triple(GemType.SAPPHIRE, 34.dp, 2.dp),
                    Triple(GemType.EMERALD, 40.dp, (-4).dp),
                    Triple(GemType.TOPAZ, 34.dp, 2.dp),
                    Triple(GemType.AMETHYST, 30.dp, 6.dp)
                )
                gemArc.forEachIndexed { idx, (gem, gemSize, baseY) ->
                    val bob = (sin(phase * 1.4f + idx * 0.9f) * 3.5f * amp).dp
                    val tilt = (-10f + idx * 5f) + sin(phase + idx * 1.1f) * 4f * amp
                    Box(
                        modifier = Modifier
                            .offset(y = baseY + bob)
                            .rotate(tilt)
                            .shadow(10.dp, RoundedCornerShape(9.dp), spotColor = gem.primaryColor)
                    ) {
                        GemBlock(gemType = gem, size = gemSize)
                    }
                }
            }

            // Sculpted Purple & Gold Crest Box
            Box(
                modifier = Modifier
                    .widthIn(min = boxMinW, max = 330.dp)
                    .shadow(18.dp, RoundedCornerShape(24.dp), spotColor = BlixoraMagentaGlow)
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(BlixoraCrestTop, BlixoraCrestBottom)
                        )
                    )
                    .border(
                        width = 3.dp,
                        brush = shimmerBrush,
                        shape = RoundedCornerShape(24.dp)
                    )
                    .padding(3.dp)
                    .border(
                        width = 1.5.dp,
                        color = BlixoraPurpleBorder.copy(alpha = 0.85f),
                        shape = RoundedCornerShape(21.dp)
                    )
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    // Bold 3D Gold BLIXORA Wordmark with Amethyst gem accent
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "BLIX",
                            style = TextStyle(
                                brush = Brush.verticalGradient(
                                    colors = listOf(
                                        BlixoraGoldHighlight,
                                        BlixoraGoldBright,
                                        BlixoraGoldMain,
                                        BlixoraGoldDeep
                                    )
                                ),
                                fontSize = wordSize,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 1.5.sp,
                                shadow = Shadow(
                                    color = Color(0xFF280647),
                                    offset = Offset(0f, 5f),
                                    blurRadius = 4f
                                )
                            )
                        )
                        // Sculpted glowing O with amethyst diamond inside
                        Box(
                            modifier = Modifier
                                .padding(horizontal = 1.dp)
                                .size(oSize)
                                .shadow(6.dp, CircleShape, spotColor = BlixoraMagentaGlow)
                                .clip(CircleShape)
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            BlixoraGoldHighlight,
                                            BlixoraGoldBright,
                                            BlixoraGoldDeep
                                        )
                                    )
                                )
                                .padding(5.dp)
                                .clip(CircleShape)
                                .background(BlixoraCrestBottom),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(modifier = Modifier.size(20.dp)) {
                                val diamond = Path().apply {
                                    moveTo(size.width / 2f, 0f)
                                    lineTo(size.width, size.height / 2f)
                                    lineTo(size.width / 2f, size.height)
                                    lineTo(0f, size.height / 2f)
                                    close()
                                }
                                drawPath(
                                    path = diamond,
                                    brush = Brush.verticalGradient(
                                        listOf(Color.White, BlixoraMagentaGlow, BlixoraVioletAura)
                                    )
                                )
                                drawPath(
                                    path = diamond,
                                    color = Color.White.copy(alpha = 0.7f),
                                    style = Stroke(width = 1.4f)
                                )
                            }
                        }
                        Text(
                            text = "RA",
                            style = TextStyle(
                                brush = Brush.verticalGradient(
                                    colors = listOf(
                                        BlixoraGoldHighlight,
                                        BlixoraGoldBright,
                                        BlixoraGoldMain,
                                        BlixoraGoldDeep
                                    )
                                ),
                                fontSize = wordSize,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 1.5.sp,
                                shadow = Shadow(
                                    color = Color(0xFF280647),
                                    offset = Offset(0f, 5f),
                                    blurRadius = 4f
                                )
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(2.dp))

                    // Ribbon subtitle: GEM & WOOD PUZZLE
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            tint = BlixoraGoldBright,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "GEM & WOOD PUZZLE",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = BlixoraGoldHighlight,
                            letterSpacing = 1.6.sp
                        )
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            tint = BlixoraGoldBright,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BlixoraStatCard(
    label: String,
    value: String,
    borderColor: Color,
    glowColor: Color,
    isTall: Boolean = false,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .shadow(10.dp, RoundedCornerShape(16.dp), spotColor = glowColor.copy(alpha = 0.50f))
            .clip(RoundedCornerShape(16.dp))
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        BlixoraPlumCard.copy(alpha = 0.92f),
                        BlixoraPlumDark.copy(alpha = 0.97f)
                    )
                )
            )
            .border(
                width = 2.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(borderColor.copy(alpha = 0.95f), BlixoraGoldHighlight.copy(alpha = 0.65f), borderColor)
                ),
                shape = RoundedCornerShape(16.dp)
            )
            .padding(vertical = if (isTall) 16.dp else 13.dp, horizontal = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val d = 2.8.dp.toPx()
            val inset = 2.dp.toPx()
            listOf(
                Offset(inset, inset),
                Offset(size.width - inset, inset)
            ).forEach { pt ->
                drawCircle(BlixoraGoldHighlight.copy(alpha = 0.72f), radius = d * 0.6f, center = pt)
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = label,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White.copy(alpha = 0.90f),
                letterSpacing = 0.5.sp,
                maxLines = 1
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                fontSize = 17.sp,
                fontWeight = FontWeight.Black,
                color = Color.White,
                maxLines = 1
            )
        }
    }
}


@Composable
private fun DecorativeFloatingGems(
    phase: Float,
    amp: Float
) {
    data class FloatingGemSpec(
        val type: GemType,
        val size: Dp,
        val xFraction: Float,
        val yFraction: Float,
        val baseRotation: Float,
        val phaseShift: Float
    )

    val specs = remember {
        listOf(
            FloatingGemSpec(GemType.EMERALD, 28.dp, 0.44f, 0.17f, -14f, 0.2f),
            FloatingGemSpec(GemType.AMETHYST, 28.dp, 0.77f, 0.11f, 22f, 1.5f),
            FloatingGemSpec(GemType.TOPAZ, 32.dp, 0.06f, 0.42f, -20f, 2.3f),
            FloatingGemSpec(GemType.AMETHYST, 26.dp, 0.40f, 0.50f, 18f, 3.1f),
            FloatingGemSpec(GemType.EMERALD, 26.dp, 0.62f, 0.51f, -16f, 4.0f),
            FloatingGemSpec(GemType.EMERALD, 34.dp, 0.48f, 0.65f, 12f, 0.9f),
            FloatingGemSpec(GemType.SAPPHIRE, 30.dp, 0.80f, 0.66f, 26f, 2.7f),
            FloatingGemSpec(GemType.TOPAZ, 28.dp, 0.94f, 0.61f, -18f, 4.8f),
            FloatingGemSpec(GemType.AMETHYST, 24.dp, 0.36f, 0.91f, -22f, 1.8f),
            FloatingGemSpec(GemType.RUBY, 26.dp, 0.70f, 0.92f, 16f, 3.6f)
        )
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val w = maxWidth
        val h = maxHeight
        specs.forEach { spec ->
            val bobY = (sin(phase + spec.phaseShift) * 7f * amp).dp
            val rot = spec.baseRotation + sin(phase * 0.8f + spec.phaseShift) * 9f * amp
            Box(
                modifier = Modifier
                    .offset(x = (w * spec.xFraction) - spec.size / 2, y = (h * spec.yFraction) + bobY)
                    .rotate(rot)
                    .alpha(0.92f)
                    .shadow(10.dp, RoundedCornerShape(8.dp), spotColor = spec.type.primaryColor)
            ) {
                GemBlock(gemType = spec.type, size = spec.size)
            }
        }
    }
}

@Composable
private fun AmbientMagicSparkles(
    phase: Float,
    amp: Float
) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val stars = listOf(
            Triple(0.18f, 0.14f, 0.0f),
            Triple(0.32f, 0.08f, 1.2f),
            Triple(0.68f, 0.10f, 2.4f),
            Triple(0.84f, 0.18f, 3.6f),
            Triple(0.10f, 0.56f, 4.1f),
            Triple(0.88f, 0.50f, 5.0f),
            Triple(0.26f, 0.64f, 1.7f),
            Triple(0.76f, 0.92f, 2.9f),
            Triple(0.16f, 0.92f, 0.6f)
        )
        stars.forEach { (xf, yf, offset) ->
            val driftY = cos(phase + offset) * 14f * amp
            val alpha = (0.28f + (sin(phase * 2.2f + offset) * 0.5f + 0.5f) * 0.68f).coerceIn(0f, 1f)
            val radius = (3f + (sin(phase * 1.8f + offset) * 0.5f + 0.5f) * 4f)
            val center = Offset(size.width * xf, size.height * yf + driftY)
            drawCircle(
                color = BlixoraGoldHighlight.copy(alpha = alpha * 0.45f),
                radius = radius * 2.4f,
                center = center
            )
            drawCircle(
                color = Color.White.copy(alpha = alpha),
                radius = radius,
                center = center
            )
        }
    }
}

package com.example.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.engine.AdventureLevels
import com.example.model.AnimationLevel
import com.example.model.DifficultyMode
import com.example.model.GemType
import com.example.ui.components.AnimatedGemBackdrop
import com.example.ui.components.GemBlock
import com.example.ui.theme.*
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
    onStartClassic: () -> Unit,
    onGoToAdventure: () -> Unit,
    onGoToRecords: () -> Unit,
    onGoToSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        WoodDarkBackground,
                        WoodDarkSurface,
                        WoodBoardInner,
                        WoodDarkBackground
                    )
                )
            )
    ) {
        // Vibrant animated faceted gem squares & explosion bursts behind the menu
        AnimatedGemBackdrop(
            animationLevel = animationLevel,
            intensity = 1.2f
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top bar: alias/cloud pill + trophy + settings
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(WoodDarkSurface)
                        .border(1.dp, WoodBoardBorder, RoundedCornerShape(20.dp))
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (isCloudSignedIn) {
                        Icon(
                            imageVector = Icons.Default.CloudDone,
                            contentDescription = "Nube conectada",
                            tint = EmeraldHighlight,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                    Text(
                        text = "$playerAlias · ${difficultyMode.shortLabel}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = WoodTextPrimary
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    IconButton(
                        onClick = onGoToRecords,
                        modifier = Modifier
                            .testTag("home_records_icon_button")
                            .clip(CircleShape)
                            .background(WoodDarkSurface)
                            .border(1.5.dp, WoodGoldBorder, CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Default.EmojiEvents,
                            contentDescription = "Récords",
                            tint = WoodGoldAccent,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    IconButton(
                        onClick = onGoToSettings,
                        modifier = Modifier
                            .testTag("settings_button")
                            .clip(CircleShape)
                            .background(WoodDarkSurface)
                            .border(1.5.dp, WoodGoldBorder, CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Ajustes",
                            tint = WoodGoldAccent,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                AnimatedFloatingGemCluster()
                Spacer(modifier = Modifier.height(14.dp))
                AnimatedTitleBanner()
            }

            Spacer(modifier = Modifier.height(22.dp))

            // High Score, Adventure Points & Stars Stats Cards
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                HomeStatCard(
                    label = "CLÁSICO",
                    value = classicHighScore.toString(),
                    accent = WoodGoldAccent,
                    modifier = Modifier.weight(1f)
                )
                HomeStatCard(
                    label = "AVENTURA",
                    value = totalAdventureScore.toString(),
                    accent = SapphireHighlight,
                    modifier = Modifier.weight(1f)
                )
                HomeStatCard(
                    label = "ESTRELLAS",
                    value = "$totalStars/${AdventureLevels.MAX_TOTAL_STARS}",
                    accent = TopazHighlight,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                val pulseTransition = rememberInfiniteTransition(label = "pulse_play")
                val playScale by pulseTransition.animateFloat(
                    initialValue = 1f,
                    targetValue = 1.03f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(900, easing = FastOutSlowInEasing),
                        repeatMode = RepeatMode.Reverse
                    ),
                    label = "play_scale"
                )

                Button(
                    onClick = onStartClassic,
                    modifier = Modifier
                        .testTag("play_classic_button")
                        .fillMaxWidth()
                        .height(58.dp)
                        .scale(playScale)
                        .shadow(14.dp, RoundedCornerShape(16.dp), spotColor = WoodGoldAccent),
                    colors = ButtonDefaults.buttonColors(containerColor = WoodGoldAccent),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = null,
                            tint = WoodDarkSurface,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "MODO CLÁSICO",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Black,
                            color = WoodDarkSurface,
                            letterSpacing = 1.sp
                        )
                    }
                }

                Button(
                    onClick = onGoToAdventure,
                    modifier = Modifier
                        .testTag("play_adventure_button")
                        .fillMaxWidth()
                        .height(56.dp)
                        .shadow(8.dp, RoundedCornerShape(16.dp)),
                    colors = ButtonDefaults.buttonColors(containerColor = WoodPlaque),
                    border = ButtonDefaults.outlinedButtonBorder.copy(
                        brush = Brush.horizontalGradient(listOf(WoodGoldBorder, WoodGoldAccent))
                    ),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            tint = WoodGoldAccent,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "AVENTURA (Nvl $unlockedLevel/${AdventureLevels.TOTAL_LEVELS})",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = WoodGoldAccent,
                            letterSpacing = 0.5.sp
                        )
                    }
                }

                Button(
                    onClick = onGoToRecords,
                    modifier = Modifier
                        .testTag("play_records_button")
                        .fillMaxWidth()
                        .height(52.dp)
                        .shadow(6.dp, RoundedCornerShape(16.dp)),
                    colors = ButtonDefaults.buttonColors(containerColor = WoodDarkSurface),
                    border = ButtonDefaults.outlinedButtonBorder.copy(
                        brush = Brush.horizontalGradient(listOf(SapphirePrimary, WoodGoldAccent))
                    ),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.EmojiEvents,
                            contentDescription = null,
                            tint = WoodGoldAccent,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "SALÓN DE RÉCORDS",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            letterSpacing = 0.6.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "¡315 niveles progresivos, combos x2-x10 y ranking global!",
                fontSize = 12.sp,
                color = WoodTextSecondary,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun HomeStatCard(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .shadow(10.dp, RoundedCornerShape(16.dp), spotColor = accent.copy(alpha = 0.4f))
            .clip(RoundedCornerShape(16.dp))
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(WoodPlaque.copy(alpha = 0.92f), WoodDarkSurface.copy(alpha = 0.95f))
                )
            )
            .border(1.5.dp, accent.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
            .padding(vertical = 12.dp, horizontal = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = label,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = WoodTextSecondary,
                letterSpacing = 0.6.sp,
                maxLines = 1
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                fontSize = 16.sp,
                fontWeight = FontWeight.Black,
                color = accent,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun AnimatedFloatingGemCluster() {
    val infiniteTransition = rememberInfiniteTransition(label = "gem_cluster_anim")
    val time by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 6.283f,
        animationSpec = infiniteRepeatable(
            animation = tween(2800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "time_anim"
    )

    val gems = listOf(
        Pair(GemType.RUBY, 30.dp),
        Pair(GemType.SAPPHIRE, 34.dp),
        Pair(GemType.EMERALD, 40.dp),
        Pair(GemType.TOPAZ, 34.dp),
        Pair(GemType.AMETHYST, 30.dp)
    )

    Row(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        gems.forEachIndexed { index, (gem, size) ->
            val phaseOffset = index * 1.15f
            val floatOffset = (sin(time + phaseOffset) * 8f).dp
            val tiltAngle = sin(time * 0.9f + phaseOffset) * 9f
            val scalePulse = 1f + sin(time * 1.1f + phaseOffset) * 0.07f

            Box(
                modifier = Modifier
                    .offset(y = floatOffset)
                    .rotate(tiltAngle)
                    .scale(scalePulse)
                    .shadow(12.dp, CircleShape, spotColor = gem.primaryColor),
                contentAlignment = Alignment.Center
            ) {
                GemBlock(gemType = gem, size = size)
                val sparkleAlpha = (sin(time * 2f + phaseOffset) * 0.5f + 0.5f).coerceIn(0.2f, 1f)
                Text(
                    text = "✦",
                    fontSize = 11.sp,
                    color = Color.White.copy(alpha = sparkleAlpha),
                    modifier = Modifier.align(Alignment.TopEnd).padding(2.dp)
                )
            }
        }
    }
}

@Composable
private fun AnimatedTitleBanner() {
    val infiniteTransition = rememberInfiniteTransition(label = "title_shimmer_anim")

    val shimmerX by infiniteTransition.animateFloat(
        initialValue = -300f,
        targetValue = 800f,
        animationSpec = infiniteRepeatable(
            animation = tween(2400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer_x"
    )

    val bannerScale by infiniteTransition.animateFloat(
        initialValue = 0.99f,
        targetValue = 1.02f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "banner_scale"
    )

    val starAlpha by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(700, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "star_alpha"
    )

    val shimmerBrush = Brush.linearGradient(
        colors = listOf(WoodGoldBorder, Color.White, WoodGoldAccent, Color.White, WoodGoldBorder),
        start = Offset(shimmerX, 0f),
        end = Offset(shimmerX + 260f, 140f)
    )

    Box(
        modifier = Modifier
            .scale(bannerScale)
            .shadow(18.dp, RoundedCornerShape(24.dp), spotColor = WoodGoldAccent)
            .clip(RoundedCornerShape(24.dp))
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(WoodPlaque, WoodDarkSurface, WoodDarkBackground)
                )
            )
            .border(width = 3.dp, brush = shimmerBrush, shape = RoundedCornerShape(24.dp))
            .padding(horizontal = 32.dp, vertical = 18.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "✦",
            color = WoodGoldAccent.copy(alpha = starAlpha),
            fontSize = 14.sp,
            modifier = Modifier.align(Alignment.TopStart).offset(x = (-16).dp, y = (-6).dp)
        )
        Text(
            text = "✦",
            color = TopazHighlight.copy(alpha = starAlpha),
            fontSize = 14.sp,
            modifier = Modifier.align(Alignment.BottomEnd).offset(x = 16.dp, y = 6.dp)
        )

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "BLOCK BLAST",
                style = MaterialTheme.typography.headlineLarge.copy(
                    brush = shimmerBrush,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 2.sp
                )
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "GEM & WOOD PUZZLE",
                fontSize = 13.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
                letterSpacing = 3.sp
            )
        }
    }
}

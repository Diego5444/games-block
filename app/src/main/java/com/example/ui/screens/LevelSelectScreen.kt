package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.engine.AdventureLevels
import com.example.engine.AdventureLevels.LevelArchetype
import com.example.model.AnimationLevel
import com.example.model.BoardTheme
import com.example.model.ChapterInfo
import com.example.model.LevelConfig
import com.example.ui.components.BlixoraCoinIcon
import com.example.ui.components.BlixoraMagicIconButton
import com.example.ui.components.BlixoraMagicPrimaryButton
import com.example.ui.components.BlixoraStarIcon
import com.example.ui.components.realmBackdropRes
import com.example.ui.theme.*
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun LevelSelectScreen(
    unlockedLevel: Int,
    totalStars: Int,
    levelStarsMap: Map<Int, Int>,
    currentBoardTheme: BoardTheme = BoardTheme.MAGIC_CASTLE,
    unlockedRealms: Set<String> = setOf(BoardTheme.MAGIC_CASTLE.name),
    coins: Int = 0,
    animationLevel: AnimationLevel = AnimationLevel.FULL,
    onApplyBoardTheme: (BoardTheme) -> Unit = {},
    onLevelSelected: (levelId: Int) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    val initialChapter = remember(unlockedLevel) {
        AdventureLevels.getChapterForLevel(unlockedLevel).chapterId
    }
    var selectedChapterId by remember { mutableIntStateOf(initialChapter) }

    val activeChapter = remember(selectedChapterId) {
        AdventureLevels.chapters.firstOrNull { it.chapterId == selectedChapterId } ?: AdventureLevels.chapters.first()
    }
    val chapterLevels = remember(selectedChapterId) {
        AdventureLevels.getLevelsForChapter(selectedChapterId)
    }
    val activeRealm = activeChapter.realmTheme
    val chapterStarsEarned = remember(chapterLevels, levelStarsMap) {
        chapterLevels.sumOf { levelStarsMap[it.levelId] ?: 0 }
    }
    val chapterMaxStars = chapterLevels.size * 3

    val animEnabled = animationLevel != AnimationLevel.REDUCED
    val infinite = rememberInfiniteTransition(label = "world_map_loop")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "map_phase"
    )
    val pulse by infinite.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1050, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "map_pulse"
    )

    val listState = rememberLazyListState()
    LaunchedEffect(selectedChapterId) {
        val currentIdx = chapterLevels.indexOfFirst { it.levelId == unlockedLevel }
        if (currentIdx > 1) {
            listState.scrollToItem((currentIdx - 1).coerceAtLeast(0))
        } else {
            listState.scrollToItem(0)
        }
    }

    // Smooth S-curve X-fraction cycle for the winding stepping-stone trail
    val trailFractions = remember { listOf(0.20f, 0.44f, 0.68f, 0.80f, 0.66f, 0.42f, 0.20f, 0.34f) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(BlixoraNightDeep)
    ) {
        // 1. Crossfading full-art AI backdrop matching the selected chapter's realm
        Crossfade(
            targetState = activeRealm,
            animationSpec = tween(durationMillis = 480),
            label = "chapter_realm_bg"
        ) { realm ->
            Image(
                painter = painterResource(id = realm.realmBackdropRes()),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }

        // Rich atmospheric vignette so the winding trail & badges pop cleanly
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to activeRealm.panelBottom.copy(alpha = 0.68f),
                        0.32f to activeRealm.panelBottom.copy(alpha = 0.46f),
                        0.72f to activeRealm.panelBottom.copy(alpha = 0.66f),
                        1.0f to BlixoraNightDeep.copy(alpha = 0.88f)
                    )
                )
        )

        // Subtle drifting magical ambient particles tinted per realm
        if (animEnabled) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                for (i in 0 until 18) {
                    val xf = ((i * 37 + 11) % 97) / 97f
                    val yf = ((i * 53 + 19) % 93) / 93f
                    val driftX = sin(phase + i * 0.9f) * 14f
                    val driftY = cos(phase * 0.85f + i * 1.1f) * 18f
                    val alpha = (0.18f + (sin(phase * 1.8f + i * 1.4f) * 0.5f + 0.5f) * 0.55f)
                    val radius = if (i % 3 == 0) 4.5f else 2.8f
                    val pt = Offset(size.width * xf + driftX, size.height * yf + driftY)
                    drawCircle(activeRealm.glowColor.copy(alpha = alpha * 0.45f), radius = radius * 2.5f, center = pt)
                    drawCircle(Color.White.copy(alpha = alpha), radius = radius, center = pt)
                }
            }
        }

        // 2. Foreground Safe-Area UI
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
                    .fillMaxSize()
            ) {
                // Header bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BlixoraMagicIconButton(
                        icon = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Volver",
                        onClick = onBack,
                        containerTop = activeRealm.panelTop.copy(alpha = 0.94f),
                        containerBottom = activeRealm.panelBottom.copy(alpha = 0.96f),
                        borderColors = listOf(BlixoraGoldHighlight, BlixoraGoldBorder, activeRealm.accent),
                        glowColor = activeRealm.glowColor,
                        animationLevel = animationLevel,
                        modifier = Modifier.testTag("level_select_back_button")
                    )

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "MAPA DE AVENTURA",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Black,
                            color = BlixoraGoldBright,
                            letterSpacing = 1.sp
                        )
                        Text(
                            text = "Cap ${activeChapter.chapterId}/11 · Nvl $unlockedLevel/${AdventureLevels.TOTAL_LEVELS}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }

                    // Glowing stars pill
                    Row(
                        modifier = Modifier
                            .shadow(8.dp, RoundedCornerShape(14.dp), spotColor = BlixoraGoldMain.copy(alpha = 0.4f))
                            .clip(RoundedCornerShape(14.dp))
                            .background(activeRealm.panelBottom.copy(alpha = 0.92f))
                            .border(
                                1.6.dp,
                                Brush.horizontalGradient(listOf(BlixoraGoldBorder, BlixoraGoldHighlight, BlixoraGoldBorder)),
                                RoundedCornerShape(14.dp)
                            )
                            .padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = "Estrellas totales",
                            tint = BlixoraGoldBright,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "$totalStars/${AdventureLevels.MAX_TOTAL_STARS}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Realm-badged Chapter Selector Strip
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AdventureLevels.chapters.forEach { chapter ->
                        val selected = chapter.chapterId == selectedChapterId
                        val isUnlockedChapter = unlockedLevel >= chapter.startLevel
                        val chapLevels = remember(chapter.chapterId) {
                            AdventureLevels.getLevelsForChapter(chapter.chapterId)
                        }
                        val chapStars = remember(chapLevels, levelStarsMap) {
                            chapLevels.sumOf { levelStarsMap[it.levelId] ?: 0 }
                        }
                        ChapterRealmChip(
                            chapter = chapter,
                            selected = selected,
                            isUnlocked = isUnlockedChapter,
                            starsEarned = chapStars,
                            maxStars = chapLevels.size * 3,
                            onClick = { selectedChapterId = chapter.chapterId }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Illustrated World Map Hero Banner + Chapter Progress + Quick Play Button
                IllustratedChapterBanner(
                    chapter = activeChapter,
                    starsEarned = chapterStarsEarned,
                    maxStars = chapterMaxStars,
                    unlockedLevel = unlockedLevel,
                    isActiveTheme = currentBoardTheme == activeRealm,
                    isUnlockedTheme = activeRealm.name in unlockedRealms || activeRealm.coinCost == 0,
                    coins = coins,
                    animationLevel = animationLevel,
                    onApplyRealmTheme = { onApplyBoardTheme(activeRealm) },
                    onPlayCurrent = { onLevelSelected(unlockedLevel) }
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Winding Enchanted Adventure Trail
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(top = 6.dp, bottom = 36.dp)
                ) {
                    itemsIndexed(
                        items = chapterLevels,
                        key = { _, level -> level.levelId }
                    ) { index, level ->
                        val xFrac = trailFractions[index % trailFractions.size]
                        val nextXFrac = if (index < chapterLevels.lastIndex) {
                            trailFractions[(index + 1) % trailFractions.size]
                        } else null
                        val prevXFrac = if (index > 0) {
                            trailFractions[(index - 1) % trailFractions.size]
                        } else null

                        val isUnlocked = level.levelId <= unlockedLevel
                        val isCurrent = level.levelId == unlockedLevel
                        val starsEarned = levelStarsMap[level.levelId] ?: 0

                        WindingTrailRow(
                            level = level,
                            xFrac = xFrac,
                            prevXFrac = prevXFrac,
                            nextXFrac = nextXFrac,
                            isUnlocked = isUnlocked,
                            isCurrent = isCurrent,
                            starsEarned = starsEarned,
                            chapter = activeChapter,
                            phase = phase,
                            pulse = pulse,
                            animEnabled = animEnabled,
                            onClick = {
                                if (isUnlocked) onLevelSelected(level.levelId)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ChapterRealmChip(
    chapter: ChapterInfo,
    selected: Boolean,
    isUnlocked: Boolean,
    starsEarned: Int,
    maxStars: Int,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(14.dp)
    val realm = chapter.realmTheme
    val bgBrush = if (selected) {
        Brush.verticalGradient(listOf(realm.frameTop, realm.panelBottom))
    } else {
        Brush.verticalGradient(listOf(BlixoraPlumCard.copy(alpha = 0.85f), BlixoraPlumDark.copy(alpha = 0.90f)))
    }
    val borderColor = if (selected) BlixoraGoldBright else if (isUnlocked) realm.accent.copy(alpha = 0.45f) else Color.White.copy(alpha = 0.16f)

    Row(
        modifier = Modifier
            .testTag("chapter_chip_${chapter.chapterId}")
            .heightIn(min = 48.dp)
            .shadow(if (selected) 8.dp else 2.dp, shape, spotColor = if (selected) realm.glowColor else Color.Transparent)
            .clip(shape)
            .background(bgBrush)
            .border(if (selected) 2.dp else 1.2.dp, borderColor, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        // Gem status dot or lock icon
        if (!isUnlocked) {
            Icon(
                imageVector = Icons.Default.Lock,
                contentDescription = "Capítulo bloqueado",
                tint = Color.White.copy(alpha = 0.50f),
                modifier = Modifier.size(15.dp)
            )
        } else {
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .clip(CircleShape)
                    .background(realm.glowColor)
                    .border(1.dp, Color.White.copy(alpha = 0.8f), CircleShape)
            )
        }
        Column {
            Text(
                text = "Cap ${chapter.chapterId} · ${realm.label}",
                fontSize = 12.sp,
                fontWeight = if (selected) FontWeight.Black else FontWeight.Bold,
                color = if (selected) BlixoraGoldHighlight else if (isUnlocked) Color.White else Color.White.copy(alpha = 0.58f),
                maxLines = 1
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = "${chapter.startLevel}-${chapter.endLevel} ·",
                    fontSize = 9.5.sp,
                    color = if (selected) Color.White.copy(alpha = 0.90f) else Color.White.copy(alpha = 0.60f),
                    maxLines = 1
                )
                BlixoraStarIcon(size = 11.dp)
                Text(
                    text = "$starsEarned/$maxStars",
                    fontSize = 9.5.sp,
                    color = if (selected) Color.White.copy(alpha = 0.90f) else Color.White.copy(alpha = 0.60f),
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun IllustratedChapterBanner(
    chapter: ChapterInfo,
    starsEarned: Int,
    maxStars: Int,
    unlockedLevel: Int,
    isActiveTheme: Boolean,
    isUnlockedTheme: Boolean,
    coins: Int,
    animationLevel: AnimationLevel,
    onApplyRealmTheme: () -> Unit,
    onPlayCurrent: () -> Unit
) {
    val realm = chapter.realmTheme
    val progress = (starsEarned.toFloat() / maxStars.coerceAtLeast(1)).coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(500, easing = FastOutSlowInEasing),
        label = "chap_progress"
    )
    val shape = RoundedCornerShape(18.dp)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(14.dp, shape, spotColor = realm.glowColor.copy(alpha = 0.50f))
            .clip(shape)
            .border(
                width = 2.dp,
                brush = Brush.horizontalGradient(listOf(BlixoraGoldBorder, realm.accent, BlixoraGoldHighlight, BlixoraGoldBorder)),
                shape = shape
            )
    ) {
        // Brand-new original AI-generated World Map hero banner art
        Image(
            painter = painterResource(id = R.drawable.img_blixora_map_banner),
            contentDescription = "Mapa ilustrado de los seis reinos mágicos de Blixora",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .matchParentSize()
        )
        // Rich realm-tinted gradient overlay so typography pops crisply over art
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to realm.panelBottom.copy(alpha = 0.34f),
                        0.45f to realm.panelBottom.copy(alpha = 0.72f),
                        1.0f to realm.panelBottom.copy(alpha = 0.94f)
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = BlixoraGoldBright,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "Cap. ${chapter.chapterId}: ${chapter.name}",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Black,
                            color = BlixoraGoldHighlight,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (chapter.tagline.isNotBlank()) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = chapter.tagline,
                            fontSize = 11.5.sp,
                            color = Color.White.copy(alpha = 0.90f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                BlixoraMagicPrimaryButton(
                    text = "Nvl $unlockedLevel",
                    leadingIcon = Icons.Default.PlayArrow,
                    height = 48.dp,
                    fontSize = 13.sp,
                    cornerRadius = 13.dp,
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    animationLevel = animationLevel,
                    onClick = onPlayCurrent,
                    modifier = Modifier.testTag("play_current_level_button")
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Chapter Progress Bar + One-tap Realm Theme pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(5.dp))
                            .background(Color.Black.copy(alpha = 0.50f))
                            .border(1.dp, realm.accent.copy(alpha = 0.55f), RoundedCornerShape(5.dp))
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val fillW = size.width * animatedProgress
                            if (fillW > 2f) {
                                drawRoundRect(
                                    brush = Brush.horizontalGradient(
                                        listOf(realm.progressStart, realm.progressMid, realm.progressEnd)
                                    ),
                                    size = Size(fillW, size.height),
                                    cornerRadius = CornerRadius(size.height / 2f)
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = "Estrellas del capítulo: $starsEarned / $maxStars",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                }

                val canAfford = coins >= realm.coinCost
                // Compact realm-theme switch / buy button (48.dp touch target)
                Row(
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            when {
                                isActiveTheme -> realm.glowColor.copy(alpha = 0.25f)
                                isUnlockedTheme -> realm.panelTop.copy(alpha = 0.90f)
                                canAfford -> BlixoraGoldMain.copy(alpha = 0.22f)
                                else -> Color.Black.copy(alpha = 0.55f)
                            }
                        )
                        .border(
                            1.2.dp,
                            when {
                                isActiveTheme -> BlixoraGoldBright
                                isUnlockedTheme -> realm.accent.copy(alpha = 0.65f)
                                canAfford -> BlixoraGoldBright
                                else -> Color.White.copy(alpha = 0.28f)
                            },
                            RoundedCornerShape(10.dp)
                        )
                        .clickable(onClick = onApplyRealmTheme)
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    when {
                        isActiveTheme -> {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "Escenario activo",
                                tint = BlixoraGoldBright,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = "Reino activo",
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = BlixoraGoldHighlight
                            )
                        }
                        isUnlockedTheme -> {
                            Text(
                                text = "Usar ${realm.label}",
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                        else -> {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = "Escenario bloqueado",
                                tint = if (canAfford) BlixoraGoldBright else Color.White.copy(alpha = 0.65f),
                                modifier = Modifier.size(12.dp)
                            )
                            BlixoraCoinIcon(size = 13.dp)
                            Text(
                                text = "${realm.coinCost}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Black,
                                color = if (canAfford) BlixoraGoldHighlight else Color.White.copy(alpha = 0.72f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WindingTrailRow(
    level: LevelConfig,
    xFrac: Float,
    prevXFrac: Float?,
    nextXFrac: Float?,
    isUnlocked: Boolean,
    isCurrent: Boolean,
    starsEarned: Int,
    chapter: ChapterInfo,
    phase: Float,
    pulse: Float,
    animEnabled: Boolean,
    onClick: () -> Unit
) {
    val archetype = remember(level.levelId) { AdventureLevels.getArchetype(level) }
    val isBoss = archetype == LevelArchetype.BOSS
    val nodeSize = if (isBoss) 84.dp else if (isCurrent) 76.dp else 68.dp
    val rowHeight = if (isBoss || isCurrent) 118.dp else 104.dp
    val realm = chapter.realmTheme
    val infoOnRight = xFrac < 0.50f

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .height(rowHeight)
    ) {
        val totalW = maxWidth
        val totalH = maxHeight
        val centerX = totalW * xFrac
        val floatY = if (isCurrent && animEnabled) (sin(phase * 1.6f) * 3.5f).dp else 0.dp

        // 1. Curved golden stepping-stone path connecting nodes
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val cx = w * xFrac
            val cy = h * 0.5f
            val dashEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 12f), 0f)

            if (prevXFrac != null) {
                val px = w * prevXFrac
                val upperPath = Path().apply {
                    moveTo((px + cx) / 2f, 0f)
                    quadraticTo(cx, cy * 0.42f, cx, cy)
                }
                drawPath(
                    path = upperPath,
                    color = if (isUnlocked) BlixoraGoldBright.copy(alpha = 0.78f) else Color.White.copy(alpha = 0.22f),
                    style = Stroke(width = if (isUnlocked) 6.dp.toPx() else 4.dp.toPx(), cap = StrokeCap.Round, pathEffect = dashEffect)
                )
            }
            if (nextXFrac != null) {
                val nx = w * nextXFrac
                val lowerPath = Path().apply {
                    moveTo(cx, cy)
                    quadraticTo(cx, cy + (h - cy) * 0.58f, (cx + nx) / 2f, h)
                }
                val pathLit = isUnlocked && !isCurrent
                drawPath(
                    path = lowerPath,
                    color = if (pathLit) BlixoraGoldBright.copy(alpha = 0.72f) else Color.White.copy(alpha = 0.22f),
                    style = Stroke(width = if (pathLit) 6.dp.toPx() else 4.dp.toPx(), cap = StrokeCap.Round, pathEffect = dashEffect)
                )
            }
        }

        // 2. Story info plaque on the open side opposite the node
        val plaqueWidth = (totalW * 0.54f).coerceIn(150.dp, 240.dp)
        val plaqueX = if (infoOnRight) {
            (centerX + nodeSize / 2 + 10.dp).coerceAtMost(totalW - plaqueWidth - 4.dp)
        } else {
            (centerX - nodeSize / 2 - plaqueWidth - 10.dp).coerceAtLeast(4.dp)
        }

        LevelTrailInfoPlaque(
            level = level,
            archetype = archetype,
            isUnlocked = isUnlocked,
            isCurrent = isCurrent,
            starsEarned = starsEarned,
            realm = realm,
            onClick = onClick,
            modifier = Modifier
                .width(plaqueWidth)
                .offset(x = plaqueX)
                .align(Alignment.CenterStart)
        )

        // 3. Sculpted Level Node Medallion
        Box(
            modifier = Modifier
                .offset(x = centerX - nodeSize / 2, y = floatY)
                .align(Alignment.CenterStart),
            contentAlignment = Alignment.Center
        ) {
            // Pulsing golden halo behind the current playable level
            if (isCurrent && animEnabled) {
                Canvas(modifier = Modifier.size(nodeSize + 24.dp)) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                BlixoraGoldBright.copy(alpha = 0.50f),
                                realm.glowColor.copy(alpha = 0.22f),
                                Color.Transparent
                            )
                        ),
                        radius = (size.minDimension / 2f) * pulse.coerceAtMost(1.08f)
                    )
                }
            }

            LevelNodeMedallion(
                level = level,
                archetype = archetype,
                isUnlocked = isUnlocked,
                isCurrent = isCurrent,
                starsEarned = starsEarned,
                realm = realm,
                size = nodeSize,
                onClick = onClick
            )

            // Current level floating "¡JUGAR!" ribbon pill
            if (isCurrent) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .offset(y = (-12).dp)
                        .shadow(6.dp, RoundedCornerShape(8.dp), spotColor = BlixoraGoldBright)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Brush.horizontalGradient(listOf(BlixoraGoldHighlight, BlixoraGoldMain)))
                        .border(1.dp, Color.White, RoundedCornerShape(8.dp))
                        .padding(horizontal = 7.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "¡JUGAR!",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Black,
                        color = BlixoraDarkText,
                        letterSpacing = 0.5.sp
                    )
                }
            } else if (isBoss) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .offset(y = (-11).dp)
                        .shadow(6.dp, RoundedCornerShape(8.dp), spotColor = RubyPrimary)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Brush.horizontalGradient(listOf(RubyPrimary, Color(0xFFFF7043))))
                        .border(1.dp, BlixoraGoldHighlight, RoundedCornerShape(8.dp))
                        .padding(horizontal = 7.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "JEFE",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White,
                        letterSpacing = 0.6.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun LevelNodeMedallion(
    level: LevelConfig,
    archetype: LevelArchetype,
    isUnlocked: Boolean,
    isCurrent: Boolean,
    starsEarned: Int,
    realm: BoardTheme,
    size: androidx.compose.ui.unit.Dp,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && isUnlocked) 0.90f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "node_scale"
    )

    val (topColor, bottomColor, borderAccent) = when {
        !isUnlocked -> Triple(Color(0xFF282036), Color(0xFF161120), Color(0xFF5D4D75))
        archetype == LevelArchetype.BOSS -> Triple(Color(0xFF8C142B), Color(0xFF3E0616), BlixoraGoldHighlight)
        isCurrent -> Triple(BlixoraGoldHighlight, BlixoraGoldDeep, Color.White)
        archetype == LevelArchetype.FROZEN -> Triple(Color(0xFF1565A6), Color(0xFF0A2E52), FrozenIce)
        archetype == LevelArchetype.BLITZ -> Triple(Color(0xFFB35700), Color(0xFF4F2200), TopazHighlight)
        archetype == LevelArchetype.FORTRESS -> Triple(Color(0xFF5D4037), Color(0xFF291A14), ObstacleWoodBorder)
        archetype == LevelArchetype.GEM_MINE -> Triple(Color(0xFF6B1E8A), Color(0xFF2C0942), BlixoraMagentaGlow)
        else -> Triple(realm.frameTop, realm.panelBottom, realm.accent)
    }

    val badgeIcon: ImageVector? = when (archetype) {
        LevelArchetype.BOSS -> Icons.Default.WorkspacePremium
        LevelArchetype.FROZEN -> Icons.Default.AcUnit
        LevelArchetype.BLITZ -> Icons.Default.Bolt
        LevelArchetype.FORTRESS -> Icons.Default.Shield
        LevelArchetype.GEM_MINE -> Icons.Default.Diamond
        LevelArchetype.CLASSIC -> null
    }

    Box(
        modifier = Modifier
            .testTag("level_node_${level.levelId}")
            .size(size)
            .scale(scale)
            .shadow(
                elevation = if (isCurrent) 14.dp else if (archetype == LevelArchetype.BOSS) 12.dp else if (isUnlocked) 8.dp else 2.dp,
                shape = CircleShape,
                spotColor = if (isUnlocked) borderAccent else Color.Black
            )
            .clip(CircleShape)
            .background(Brush.verticalGradient(listOf(topColor, bottomColor)))
            .border(
                width = if (isCurrent || archetype == LevelArchetype.BOSS) 3.dp else 2.dp,
                brush = Brush.verticalGradient(listOf(Color.White.copy(alpha = if (isUnlocked) 0.85f else 0.2f), borderAccent)),
                shape = CircleShape
            )
            .clickable(
                enabled = isUnlocked,
                interactionSource = interactionSource,
                indication = ripple(bounded = true, color = Color.White.copy(alpha = 0.35f)),
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        // Inner glossy top arc
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawArc(
                color = Color.White.copy(alpha = if (isUnlocked) 0.28f else 0.08f),
                startAngle = 200f,
                sweepAngle = 140f,
                useCenter = false,
                topLeft = Offset(this.size.width * 0.14f, this.size.height * 0.09f),
                size = Size(this.size.width * 0.72f, this.size.height * 0.55f),
                style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round)
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            if (!isUnlocked) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = "Nivel ${level.levelId} bloqueado",
                    tint = Color.White.copy(alpha = 0.55f),
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "${level.levelId}",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White.copy(alpha = 0.65f)
                )
            } else {
                Text(
                    text = "${level.levelId}",
                    fontSize = if (archetype == LevelArchetype.BOSS) 22.sp else 20.sp,
                    fontWeight = FontWeight.Black,
                    color = if (isCurrent) BlixoraDarkText else Color.White
                )
                Row(horizontalArrangement = Arrangement.spacedBy(1.dp)) {
                    for (s in 1..3) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            tint = when {
                                s <= starsEarned -> if (isCurrent) BlixoraDarkText else BlixoraGoldBright
                                isCurrent -> BlixoraDarkText.copy(alpha = 0.28f)
                                else -> Color.White.copy(alpha = 0.24f)
                            },
                            modifier = Modifier.size(11.dp)
                        )
                    }
                }
            }
        }

        // Corner archetype mini-badge
        if (badgeIcon != null && isUnlocked) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .offset(x = (-2).dp, y = (-2).dp)
                    .size(21.dp)
                    .clip(CircleShape)
                    .background(BlixoraNightDeep)
                    .border(1.2.dp, borderAccent, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = badgeIcon,
                    contentDescription = archetype.label,
                    tint = borderAccent,
                    modifier = Modifier.size(12.dp)
                )
            }
        }
    }
}

@Composable
private fun LevelTrailInfoPlaque(
    level: LevelConfig,
    archetype: LevelArchetype,
    isUnlocked: Boolean,
    isCurrent: Boolean,
    starsEarned: Int,
    realm: BoardTheme,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shortTitle = remember(level.title) {
        level.title.substringAfter(": ").ifBlank { level.title }
    }
    val shape = RoundedCornerShape(13.dp)
    val accent = when {
        !isUnlocked -> Color(0xFF7B6B91)
        archetype == LevelArchetype.BOSS -> RubyHighlight
        archetype == LevelArchetype.FROZEN -> FrozenIce
        archetype == LevelArchetype.BLITZ -> TopazHighlight
        archetype == LevelArchetype.GEM_MINE -> BlixoraMagentaGlow
        else -> realm.accent
    }

    Column(
        modifier = modifier
            .clip(shape)
            .background(
                if (isCurrent) realm.panelTop.copy(alpha = 0.94f)
                else BlixoraPlumDark.copy(alpha = if (isUnlocked) 0.84f else 0.62f)
            )
            .border(
                width = if (isCurrent) 1.6.dp else 1.dp,
                color = if (isCurrent) BlixoraGoldBright else accent.copy(alpha = if (isUnlocked) 0.55f else 0.25f),
                shape = shape
            )
            .clickable(enabled = isUnlocked, onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 7.dp),
        horizontalAlignment = Alignment.Start
    ) {
        Text(
            text = shortTitle,
            fontSize = 12.sp,
            fontWeight = FontWeight.Black,
            color = if (isUnlocked) Color.White else Color.White.copy(alpha = 0.55f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(2.dp))
        Row(
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = archetype.label,
                fontSize = 9.5.sp,
                fontWeight = FontWeight.ExtraBold,
                color = accent,
                maxLines = 1
            )
            Text(
                text = "· ${level.rows}x${level.cols}",
                fontSize = 9.5.sp,
                color = Color.White.copy(alpha = if (isUnlocked) 0.80f else 0.45f)
            )
            if (level.maxMoves != null) {
                Text(
                    text = "· ${level.maxMoves}m",
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = TopazHighlight.copy(alpha = if (isUnlocked) 0.95f else 0.45f)
                )
            }
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = "Meta: ${level.targetScore} pts",
                fontSize = 9.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (starsEarned == 3) BlixoraCloudGreen else BlixoraGoldHighlight.copy(alpha = if (isUnlocked) 0.90f else 0.40f),
                textAlign = TextAlign.Start,
                maxLines = 1
            )
            if (starsEarned == 3) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = "Completado con 3 estrellas",
                    tint = BlixoraCloudGreen,
                    modifier = Modifier.size(11.dp)
                )
            }
        }
    }
}

package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.engine.AdventureLevels
import com.example.model.AnimationLevel
import com.example.model.LevelConfig
import com.example.ui.components.AnimatedGemBackdrop
import com.example.ui.theme.*

@Composable
fun LevelSelectScreen(
    unlockedLevel: Int,
    totalStars: Int,
    levelStarsMap: Map<Int, Int>,
    animationLevel: AnimationLevel = AnimationLevel.FULL,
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
        AnimatedGemBackdrop(
            animationLevel = animationLevel,
            intensity = 0.72f
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            // Header bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .testTag("level_select_back_button")
                        .clip(CircleShape)
                        .background(WoodDarkSurface)
                        .border(1.5.dp, WoodGoldBorder, CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Volver",
                        tint = WoodGoldAccent
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "MAPA (${AdventureLevels.TOTAL_LEVELS} NIVELES)",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Black,
                        color = WoodGoldAccent,
                        letterSpacing = 0.8.sp
                    )
                    Text(
                        text = "Desbloqueado hasta el $unlockedLevel",
                        fontSize = 11.sp,
                        color = WoodTextSecondary
                    )
                }

                // Stars badge
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(WoodDarkSurface)
                        .border(1.dp, WoodGoldBorder, RoundedCornerShape(12.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = null,
                        tint = WoodGoldAccent,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "$totalStars / ${AdventureLevels.MAX_TOTAL_STARS}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Chapter Filter Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AdventureLevels.chapters.forEach { chapter ->
                    val selected = chapter.chapterId == selectedChapterId
                    val isUnlockedChapter = unlockedLevel >= chapter.startLevel
                    FilterChip(
                        selected = selected,
                        onClick = { selectedChapterId = chapter.chapterId },
                        label = {
                            Text(
                                text = "Cap ${chapter.chapterId} (${chapter.startLevel}-${chapter.endLevel})",
                                fontSize = 12.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        leadingIcon = if (!isUnlockedChapter) {
                            {
                                Icon(
                                    Icons.Default.Lock,
                                    contentDescription = null,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        } else null,
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = chapter.badgeColor,
                            selectedLabelColor = WoodDarkBackground,
                            containerColor = WoodDarkSurface,
                            labelColor = if (isUnlockedChapter) WoodTextPrimary else WoodTextSecondary
                        ),
                        modifier = Modifier.testTag("chapter_chip_${chapter.chapterId}")
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Chapter Banner + Quick Play Current Level
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(WoodPlaque)
                    .border(1.5.dp, activeChapter.badgeColor.copy(alpha = 0.7f), RoundedCornerShape(14.dp))
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Capítulo ${activeChapter.chapterId}: ${activeChapter.name}",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Black,
                        color = activeChapter.badgeColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Niveles ${activeChapter.startLevel} a ${activeChapter.endLevel}",
                        fontSize = 11.sp,
                        color = WoodTextSecondary
                    )
                }
                Button(
                    onClick = { onLevelSelected(unlockedLevel) },
                    modifier = Modifier.testTag("play_current_level_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = WoodGoldAccent),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null, tint = WoodDarkSurface, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Nvl $unlockedLevel", color = WoodDarkSurface, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Levels grid
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                items(chapterLevels, key = { it.levelId }) { level ->
                    LevelNodeCard(
                        level = level,
                        isUnlocked = level.levelId <= unlockedLevel,
                        isCurrent = level.levelId == unlockedLevel,
                        starsEarned = levelStarsMap[level.levelId] ?: 0,
                        accentColor = activeChapter.badgeColor,
                        onClick = {
                            if (level.levelId <= unlockedLevel) {
                                onLevelSelected(level.levelId)
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun LevelNodeCard(
    level: LevelConfig,
    isUnlocked: Boolean,
    isCurrent: Boolean,
    starsEarned: Int,
    accentColor: Color,
    onClick: () -> Unit
) {
    val containerColor = if (isUnlocked) WoodPlaque else WoodDarkBackground.copy(alpha = 0.72f)
    val borderColor = when {
        isCurrent -> WoodGoldAccent
        isUnlocked -> accentColor.copy(alpha = 0.8f)
        else -> WoodBoardBorder.copy(alpha = 0.5f)
    }

    Box(
        modifier = Modifier
            .testTag("level_node_${level.levelId}")
            .aspectRatio(0.92f)
            .shadow(if (isCurrent) 12.dp else if (isUnlocked) 6.dp else 2.dp, RoundedCornerShape(16.dp), spotColor = borderColor)
            .clip(RoundedCornerShape(16.dp))
            .background(containerColor)
            .border(if (isCurrent) 2.5.dp else 1.5.dp, borderColor, RoundedCornerShape(16.dp))
            .clickable(enabled = isUnlocked, onClick = onClick)
            .padding(8.dp),
        contentAlignment = Alignment.Center
    ) {
        if (!isUnlocked) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = "Bloqueado",
                    tint = WoodTextSecondary.copy(alpha = 0.55f),
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Nivel ${level.levelId}",
                    fontSize = 11.sp,
                    color = WoodTextSecondary.copy(alpha = 0.6f)
                )
                Text(
                    text = "${level.rows}x${level.cols}",
                    fontSize = 10.sp,
                    color = WoodTextSecondary.copy(alpha = 0.45f)
                )
            }
        } else {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxSize()
            ) {
                Text(
                    text = "${level.levelId}",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Black,
                    color = if (isCurrent) WoodGoldAccent else Color.White
                )

                Text(
                    text = buildString {
                        append("${level.rows}x${level.cols}")
                        if (level.maxMoves != null) append(" · ${level.maxMoves}m")
                    },
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = WoodTextSecondary
                )

                Text(
                    text = "${level.targetScore} pts",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = accentColor,
                    textAlign = TextAlign.Center,
                    maxLines = 1
                )

                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    for (s in 1..3) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            tint = if (s <= starsEarned) WoodGoldAccent else Color.DarkGray.copy(alpha = 0.6f),
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        }
    }
}

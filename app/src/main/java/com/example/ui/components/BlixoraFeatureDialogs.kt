package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.foundation.Image
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import com.example.R
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.BlixoraMetaCatalog
import com.example.model.BlockStyle
import com.example.model.BoardTheme
import com.example.model.CharacterSkin
import com.example.model.GemType
import com.example.model.LocalGameData
import com.example.model.PowerUpType
import com.example.ui.theme.*

/**
 * 7-day escalating Daily Reward popup with bouncing enchanted chest animation.
 */
@Composable
fun DailyRewardDialog(
    streakDay: Int,
    canClaim: Boolean,
    onClaim: () -> Unit,
    onDismiss: () -> Unit
) {
    val inf = rememberInfiniteTransition(label = "daily_chest_bounce")
    val bounce by inf.animateFloat(
        initialValue = 1.0f,
        targetValue = if (canClaim) 1.12f else 1.0f,
        animationSpec = infiniteRepeatable(tween(650, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "chest_scale"
    )
    val nextTier = ((streakDay % 7) + 1)

    Dialog(onDismissRequest = onDismiss) {
        BlixoraDialogFrame(title = "RECOMPENSA DIARIA") {
            Icon(
                imageVector = Icons.Rounded.CardGiftcard,
                contentDescription = "Cofre diario",
                tint = BlixoraGoldHighlight,
                modifier = Modifier
                    .size(54.dp)
                    .scale(bounce)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = if (canClaim) "Racha actual: Día $nextTier de 7" else "¡Ya reclamaste el premio de hoy!",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFFD5C3EC),
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(12.dp))

            // 7-day reward grid (4 + 3)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                BlixoraMetaCatalog.dailyRewardLadder.chunked(4).forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally)
                    ) {
                        rowItems.forEach { tier ->
                            val isClaimed = if (canClaim) tier.day < nextTier else tier.day <= ((streakDay - 1).coerceAtLeast(0) % 7) + 1
                            val isToday = canClaim && tier.day == nextTier
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        when {
                                            isToday -> BlixoraGoldMain.copy(alpha = 0.28f)
                                            isClaimed -> Color(0xFF1F4A38).copy(alpha = 0.72f)
                                            else -> BlixoraNightDeep.copy(alpha = 0.75f)
                                        }
                                    )
                                    .border(
                                        width = if (isToday) 2.dp else 1.dp,
                                        color = when {
                                            isToday -> BlixoraGoldHighlight
                                            isClaimed -> BlixoraCloudGreen
                                            else -> BlixoraPurpleBorder.copy(alpha = 0.5f)
                                        },
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    .padding(vertical = 8.dp, horizontal = 4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "Día ${tier.day}",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isToday) BlixoraGoldHighlight else Color.White.copy(alpha = 0.85f)
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    BlixoraCoinIcon(size = 13.dp)
                                    Text(
                                        text = "${tier.coins}",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Black,
                                        color = if (isClaimed) BlixoraCloudGreen else BlixoraGoldBright
                                    )
                                }
                                if (tier.bonusPowerUp != null) {
                                    Spacer(modifier = Modifier.height(2.dp))
                                    PowerUpArtIcon(
                                        type = tier.bonusPowerUp,
                                        size = 18.dp
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (canClaim) {
                BlixoraMagicPrimaryButton(
                    text = "RECLAMAR PREMIO",
                    height = 52.dp,
                    fontSize = 15.sp,
                    onClick = onClaim,
                    modifier = Modifier
                        .testTag("claim_daily_reward_button")
                        .fillMaxWidth()
                )
            } else {
                BlixoraMagicSecondaryButton(
                    text = "CERRAR",
                    height = 48.dp,
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

/**
 * Scrollable 12-mission Achievements & Rewards modal.
 */
@Composable
fun MissionsDialog(
    snapshot: LocalGameData,
    claimedMissions: Set<String>,
    onClaimMission: (String) -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        BlixoraDialogFrame(title = "MISIONES Y LOGROS") {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 390.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(BlixoraMetaCatalog.missions, key = { it.id }) { mission ->
                    val prog = BlixoraMetaCatalog.missionProgress(mission, snapshot).coerceAtMost(mission.target)
                    val claimed = claimedMissions.contains(mission.id)
                    val ready = prog >= mission.target && !claimed
                    val pct = (prog.toFloat() / mission.target.coerceAtLeast(1)).coerceIn(0f, 1f)

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                if (ready) Color(0xFF3E225D) else BlixoraNightDeep.copy(alpha = 0.82f)
                            )
                            .border(
                                width = if (ready) 1.8.dp else 1.dp,
                                color = when {
                                    ready -> BlixoraGoldHighlight
                                    claimed -> BlixoraCloudGreen.copy(alpha = 0.65f)
                                    else -> BlixoraPurpleBorder.copy(alpha = 0.45f)
                                },
                                shape = RoundedCornerShape(14.dp)
                            )
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = mission.title,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Black,
                                color = Color.White
                            )
                            Text(
                                text = mission.description,
                                fontSize = 11.sp,
                                color = Color(0xFFD5C3EC)
                            )
                            Spacer(modifier = Modifier.height(5.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(Color(0xFF1D1030))
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .fillMaxWidth(pct)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(
                                            if (claimed) BlixoraCloudGreen else BlixoraGoldBright
                                        )
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp),
                                modifier = Modifier.padding(top = 2.dp)
                            ) {
                                Text(
                                    text = "$prog / ${mission.target} · Premio",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = BlixoraGoldBright
                                )
                                BlixoraCoinIcon(size = 12.dp)
                                Text(
                                    text = "${mission.coinReward}",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = BlixoraGoldBright
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        when {
                            claimed -> Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = "Reclamada",
                                tint = BlixoraCloudGreen,
                                modifier = Modifier.size(26.dp)
                            )
                            ready -> Button(
                                onClick = { onClaimMission(mission.id) },
                                colors = ButtonDefaults.buttonColors(containerColor = BlixoraGoldMain),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                modifier = Modifier
                                    .testTag("claim_mission_${mission.id}")
                                    .heightIn(min = 48.dp)
                            ) {
                                BlixoraCoinIcon(size = 15.dp)
                                Spacer(modifier = Modifier.width(3.dp))
                                Text(
                                    text = "${mission.coinReward}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Black,
                                    color = BlixoraDarkText
                                )
                            }
                            else -> Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = "Pendiente",
                                tint = Color(0xFF8C74A8),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            BlixoraMagicSecondaryButton(
                text = "CERRAR",
                height = 48.dp,
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

/**
 * Tabbed Shop & Cosmetics modal: Bloques (4 styles), Brujitos (5 skins), Poderes (4 power-ups).
 */
@Composable
fun CollectionShopDialog(
    coins: Int,
    selectedBlockStyle: BlockStyle,
    unlockedBlockStyles: Set<String>,
    selectedCharacterSkin: CharacterSkin,
    unlockedSkins: Set<String>,
    selectedBoardTheme: BoardTheme = BoardTheme.MAGIC_CASTLE,
    unlockedRealms: Set<String> = setOf(BoardTheme.MAGIC_CASTLE.name),
    powerUps: Map<PowerUpType, Int>,
    onSelectOrUnlockBlockStyle: (BlockStyle) -> Unit,
    onSelectOrUnlockSkin: (CharacterSkin) -> Unit,
    onSelectOrUnlockRealm: (BoardTheme) -> Unit = {},
    onBuyPowerUp: (PowerUpType) -> Unit,
    onOpenGiftCode: () -> Unit = {},
    onDismiss: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Bloques", "Brujitos", "Escenarios", "Poderes")

    Dialog(onDismissRequest = onDismiss) {
        BlixoraDialogFrame(title = "TIENDA MÁGICA") {
            // Live coin wallet pill + Gift Code button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFF3A2404))
                        .border(1.4.dp, BlixoraGoldHighlight, RoundedCornerShape(16.dp))
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    BlixoraCoinIcon(size = 18.dp)
                    Text("$coins monedas", fontSize = 12.sp, color = BlixoraGoldBright, fontWeight = FontWeight.Black)
                }
                Row(
                    modifier = Modifier
                        .testTag("shop_open_gift_code_button")
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFF3A1662))
                        .border(1.4.dp, BlixoraMagentaGlow, RoundedCornerShape(16.dp))
                        .clickable { onOpenGiftCode() }
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CardGiftcard,
                        contentDescription = "Canjear código de regalo",
                        tint = BlixoraGoldHighlight,
                        modifier = Modifier.size(16.dp)
                    )
                    Text("Código", fontSize = 11.sp, color = BlixoraGoldHighlight, fontWeight = FontWeight.Black)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // 4 scrollable tab pills so Escenarios fits crisply on every screen size
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                tabs.forEachIndexed { idx, label ->
                    val active = selectedTab == idx
                    Box(
                        modifier = Modifier
                            .testTag("shop_tab_${label.lowercase()}")
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (active) BlixoraGoldMain else BlixoraNightDeep.copy(alpha = 0.8f))
                            .border(
                                1.4.dp,
                                if (active) BlixoraGoldHighlight else BlixoraPurpleBorder.copy(alpha = 0.5f),
                                RoundedCornerShape(14.dp)
                            )
                            .clickable { selectedTab = idx }
                            .padding(horizontal = 13.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black,
                            maxLines = 1,
                            softWrap = false,
                            color = if (active) BlixoraDarkText else Color.White
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 310.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                when (selectedTab) {
                    0 -> items(BlockStyle.entries) { style ->
                        val unlocked = unlockedBlockStyles.contains(style.name) || (style.coinCost == 0 && style.starsRequired == 0)
                        val equipped = selectedBlockStyle == style
                        val costColor = if (style.starsRequired > 0 || coins >= style.coinCost) BlixoraGoldHighlight else Color(0xFFFF869A)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (equipped) Color(0xFF422164) else BlixoraNightDeep.copy(alpha = 0.82f))
                                .border(
                                    1.6.dp,
                                    if (equipped) BlixoraGoldHighlight else BlixoraPurpleBorder.copy(alpha = 0.45f),
                                    RoundedCornerShape(14.dp)
                                )
                                .clickable { onSelectOrUnlockBlockStyle(style) }
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            GemBlock(gemType = GemType.AMETHYST, size = 34.dp, blockStyle = style)
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(style.label, fontSize = 13.sp, fontWeight = FontWeight.Black, color = Color.White)
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Text(
                                        text = when {
                                            equipped -> "Equipado"
                                            unlocked -> "Toca para equipar"
                                            style.starsRequired > 0 -> "Requiere ${style.starsRequired} estrellas"
                                            else -> "Desbloquear"
                                        },
                                        fontSize = 11.sp,
                                        color = if (equipped) BlixoraCloudGreen else BlixoraGoldBright
                                    )
                                    if (!unlocked && style.starsRequired == 0) {
                                        BlixoraCoinIcon(size = 12.dp)
                                        Text(
                                            text = "${style.coinCost}",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = BlixoraGoldBright
                                        )
                                    }
                                }
                            }
                            if (!unlocked) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    if (style.starsRequired > 0) {
                                        BlixoraStarIcon(size = 15.dp)
                                        Text("${style.starsRequired}", fontSize = 12.sp, fontWeight = FontWeight.Black, color = costColor)
                                    } else {
                                        BlixoraCoinIcon(size = 15.dp)
                                        Text("${style.coinCost}", fontSize = 12.sp, fontWeight = FontWeight.Black, color = costColor)
                                    }
                                }
                            }
                        }
                    }

                    1 -> items(CharacterSkin.entries) { skin ->
                        val unlocked = unlockedSkins.contains(skin.name) || (skin.coinCost == 0 && skin.starsRequired == 0)
                        val equipped = selectedCharacterSkin == skin
                        val costColor = if (skin.starsRequired > 0 || coins >= skin.coinCost) BlixoraGoldHighlight else Color(0xFFFF869A)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (equipped) Color(0xFF422164) else BlixoraNightDeep.copy(alpha = 0.82f))
                                .border(
                                    1.6.dp,
                                    if (equipped) BlixoraGoldHighlight else BlixoraPurpleBorder.copy(alpha = 0.45f),
                                    RoundedCornerShape(14.dp)
                                )
                                .clickable { onSelectOrUnlockSkin(skin) }
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(skin.auraColor.copy(alpha = 0.30f))
                                    .border(1.8.dp, skin.auraColor, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.char_blixora_witch),
                                    contentDescription = skin.label,
                                    contentScale = ContentScale.Fit,
                                    colorFilter = skin.tintColor?.let { ColorFilter.tint(it, BlendMode.SrcAtop) },
                                    modifier = Modifier.size(34.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(skin.label, fontSize = 13.sp, fontWeight = FontWeight.Black, color = Color.White)
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Text(
                                        text = when {
                                            equipped -> "Equipada"
                                            unlocked -> "Toca para equipar"
                                            skin.starsRequired > 0 -> "Requiere ${skin.starsRequired} estrellas"
                                            else -> "Desbloquear"
                                        },
                                        fontSize = 11.sp,
                                        color = if (equipped) BlixoraCloudGreen else BlixoraGoldBright
                                    )
                                    if (!unlocked && skin.starsRequired == 0) {
                                        BlixoraCoinIcon(size = 12.dp)
                                        Text(
                                            text = "${skin.coinCost}",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = BlixoraGoldBright
                                        )
                                    }
                                }
                            }
                            if (!unlocked) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    if (skin.starsRequired > 0) {
                                        BlixoraStarIcon(size = 15.dp)
                                        Text("${skin.starsRequired}", fontSize = 12.sp, fontWeight = FontWeight.Black, color = costColor)
                                    } else {
                                        BlixoraCoinIcon(size = 15.dp)
                                        Text("${skin.coinCost}", fontSize = 12.sp, fontWeight = FontWeight.Black, color = costColor)
                                    }
                                }
                            }
                        }
                    }

                    2 -> items(BoardTheme.entries, key = { it.name }) { theme ->
                        val unlocked = unlockedRealms.contains(theme.name) || theme.coinCost == 0
                        val equipped = selectedBoardTheme == theme
                        val canAfford = coins >= theme.coinCost
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("shop_realm_${theme.name.lowercase()}")
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(
                                            if (equipped) theme.frameTop else theme.panelBottom.copy(alpha = 0.90f),
                                            BlixoraNightDeep.copy(alpha = 0.90f)
                                        )
                                    )
                                )
                                .border(
                                    width = if (equipped) 2.dp else 1.4.dp,
                                    color = if (equipped) BlixoraGoldHighlight else theme.accent.copy(alpha = 0.55f),
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .clickable { onSelectOrUnlockRealm(theme) }
                                .padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(width = 64.dp, height = 46.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .border(1.2.dp, theme.accent.copy(alpha = 0.75f), RoundedCornerShape(10.dp))
                            ) {
                                Image(
                                    painter = painterResource(id = theme.realmBackdropRes()),
                                    contentDescription = theme.label,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                                if (!unlocked) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(Color.Black.copy(alpha = 0.48f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Lock,
                                            contentDescription = "Bloqueado",
                                            tint = BlixoraGoldHighlight,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = theme.label,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Color.White,
                                    maxLines = 1
                                )
                                Text(
                                    text = theme.description,
                                    fontSize = 10.sp,
                                    color = Color(0xFFD5C3EC),
                                    maxLines = 1
                                )
                                Text(
                                    text = when {
                                        equipped -> "Equipado"
                                        unlocked -> "Toca para equipar"
                                        else -> "Comprar escenario"
                                    },
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (equipped) BlixoraCloudGreen else BlixoraGoldBright
                                )
                            }
                            if (!unlocked) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (canAfford) BlixoraGoldMain else Color(0xFF3E1828))
                                        .padding(horizontal = 8.dp, vertical = 5.dp)
                                ) {
                                    BlixoraCoinIcon(size = 14.dp)
                                    Text(
                                        text = "${theme.coinCost}",
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Black,
                                        color = if (canAfford) BlixoraDarkText else Color(0xFFFF98AC)
                                    )
                                }
                            }
                        }
                    }

                    else -> items(PowerUpType.entries) { type ->
                        val count = powerUps[type] ?: 0
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(BlixoraNightDeep.copy(alpha = 0.82f))
                                .border(1.4.dp, BlixoraPurpleBorder.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            PowerUpArtIcon(type = type, size = 34.dp)
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${type.label} (x$count)", fontSize = 13.sp, fontWeight = FontWeight.Black, color = Color.White)
                                Text(type.description, fontSize = 10.sp, color = Color(0xFFD5C3EC))
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Button(
                                onClick = { onBuyPowerUp(type) },
                                enabled = coins >= type.coinCost,
                                colors = ButtonDefaults.buttonColors(containerColor = BlixoraGoldMain),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                modifier = Modifier
                                    .testTag("buy_powerup_${type.name.lowercase()}")
                                    .heightIn(min = 48.dp)
                            ) {
                                BlixoraCoinIcon(size = 15.dp)
                                Spacer(modifier = Modifier.width(3.dp))
                                Text("${type.coinCost}", fontSize = 12.sp, fontWeight = FontWeight.Black, color = BlixoraDarkText)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            BlixoraMagicSecondaryButton(
                text = "LISTO",
                leadingIcon = Icons.Rounded.Close,
                height = 48.dp,
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

/**
 * Firebase-backed Gift Code redemption dialog.
 * No codes are stored locally inside the app; validation runs strictly via SHA-256 lookup in Firestore.
 */
@Composable
fun RedeemGiftCodeDialog(
    isSignedIn: Boolean,
    isRedeeming: Boolean,
    feedbackMessage: String?,
    isSuccess: Boolean,
    onRedeem: (String) -> Unit,
    onGoToSignIn: () -> Unit,
    onDismiss: () -> Unit
) {
    var codeText by remember { mutableStateOf("") }

    Dialog(onDismissRequest = { if (!isRedeeming) onDismiss() }) {
        BlixoraDialogFrame(title = "CÓDIGO DE REGALO") {
            Icon(
                imageVector = Icons.Rounded.CardGiftcard,
                contentDescription = "Código de regalo",
                tint = BlixoraGoldBright,
                modifier = Modifier.size(44.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Introduce tu código especial para desbloquear recompensas exclusivas verificadas en la nube.",
                fontSize = 12.sp,
                color = Color(0xFFE3D2FF),
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(12.dp))

            if (!isSignedIn) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF4B2138))
                        .border(1.2.dp, Color(0xFFFF8A80), RoundedCornerShape(12.dp))
                        .padding(10.dp)
                ) {
                    Text(
                        text = "Inicia sesión con Google en Récords para poder validar y reclamar códigos de un solo uso.",
                        fontSize = 11.5.sp,
                        color = Color(0xFFFFD6D1),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                BlixoraMagicPrimaryButton(
                    text = "IR A INICIAR SESIÓN",
                    leadingIcon = Icons.Rounded.AutoAwesome,
                    height = 48.dp,
                    onClick = {
                        onDismiss()
                        onGoToSignIn()
                    },
                    modifier = Modifier.fillMaxWidth().testTag("gift_code_signin_button")
                )
            } else {
                OutlinedTextField(
                    value = codeText,
                    onValueChange = { input ->
                        codeText = input.filter { it.isLetterOrDigit() || it == '-' || it == '_' }
                            .take(36)
                            .uppercase()
                    },
                    singleLine = true,
                    enabled = !isRedeeming,
                    label = { Text("Código promocional", color = BlixoraGoldHighlight) },
                    placeholder = { Text("EJ: XXXX-XXXX-XXXX", color = Color.White.copy(alpha = 0.4f)) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = BlixoraGoldBright,
                        unfocusedBorderColor = BlixoraPurpleBorder,
                        cursorColor = BlixoraGoldBright
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("gift_code_input")
                )

                feedbackMessage?.let { msg ->
                    Spacer(modifier = Modifier.height(8.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isSuccess) Color(0xFF123B2B) else Color(0xFF4A182B))
                            .border(
                                1.2.dp,
                                if (isSuccess) BlixoraCloudGreen else Color(0xFFFF869A),
                                RoundedCornerShape(12.dp)
                            )
                            .padding(horizontal = 10.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = msg,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSuccess) Color(0xFFA7F3D0) else Color(0xFFFFCCD5),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                BlixoraMagicPrimaryButton(
                    text = if (isRedeeming) "VALIDANDO..." else "CANJEAR",
                    leadingIcon = Icons.Rounded.CardGiftcard,
                    height = 50.dp,
                    onClick = {
                        if (!isRedeeming && codeText.isNotBlank()) {
                            onRedeem(codeText)
                        }
                    },
                    modifier = Modifier.fillMaxWidth().testTag("gift_code_redeem_button")
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            BlixoraMagicSecondaryButton(
                text = "CERRAR",
                leadingIcon = Icons.Rounded.Close,
                height = 48.dp,
                onClick = { if (!isRedeeming) onDismiss() },
                modifier = Modifier.fillMaxWidth().testTag("gift_code_close_button")
            )
        }
    }
}

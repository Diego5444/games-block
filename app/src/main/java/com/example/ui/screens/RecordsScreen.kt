package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.data.onGoogleSignInClicked
import com.example.data.performSignOut
import com.example.engine.AdventureLevels
import com.example.model.CloudSyncStatus
import com.example.model.DifficultyMode
import com.example.model.LeaderboardEntryDoc
import com.example.model.RecordsUiState
import com.example.ui.GameUiState
import com.example.ui.components.AnimatedGemBackdrop
import com.example.ui.theme.*
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun RecordsScreen(
    state: GameUiState,
    onSyncNow: () -> Unit,
    onRerollAlias: () -> Unit,
    onAuthChanged: (String?) -> Unit,
    onDetachListenersBeforeSignOut: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }
    var isSigningIn by remember { mutableStateOf(false) }
    var authError by remember { mutableStateOf<String?>(null) }
    var listVisible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { listVisible = true }

    val currentUid = remember(state.isSignedIn) {
        try {
            Firebase.auth.currentUser?.uid
        } catch (_: Exception) {
            null
        }
    }

    val shimmerTransition = rememberInfiniteTransition(label = "records_shimmer")
    val crownScale by shimmerTransition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "crown_pulse"
    )
    val glowAlpha by shimmerTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.85f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow_alpha"
    )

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
            animationLevel = state.animationLevel,
            intensity = 0.8f
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .testTag("records_back_button")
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

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.EmojiEvents,
                            contentDescription = null,
                            tint = WoodGoldAccent,
                            modifier = Modifier
                                .size(24.dp)
                                .scale(crownScale)
                        )
                        Text(
                            text = "SALÓN DE RÉCORDS",
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Black,
                            color = WoodGoldAccent,
                            letterSpacing = 1.sp
                        )
                    }

                    if (state.isSignedIn) {
                        IconButton(
                            onClick = onSyncNow,
                            modifier = Modifier
                                .testTag("records_sync_button")
                                .clip(CircleShape)
                                .background(WoodDarkSurface)
                                .border(1.5.dp, WoodGoldBorder.copy(alpha = 0.7f), CircleShape)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CloudSync,
                                contentDescription = "Sincronizar ahora",
                                tint = EmeraldHighlight
                            )
                        }
                    } else {
                        Spacer(modifier = Modifier.size(48.dp))
                    }
                }
            }

            // Illustrated Hero Trophy Banner
            item {
                AnimatedVisibility(
                    visible = listVisible,
                    enter = fadeIn(tween(400)) + slideInVertically { -30 }
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(175.dp)
                            .shadow(14.dp, RoundedCornerShape(20.dp), spotColor = WoodGoldAccent)
                            .clip(RoundedCornerShape(20.dp))
                            .border(2.dp, WoodGoldBorder.copy(alpha = glowAlpha), RoundedCornerShape(20.dp))
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_records_trophy_banner_1797739972736),
                            contentDescription = "Trofeo campeón de Block Blast",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            Color.Transparent,
                                            WoodDarkBackground.copy(alpha = 0.45f),
                                            WoodDarkBackground.copy(alpha = 0.92f)
                                        )
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(14.dp)
                        ) {
                            Text(
                                text = state.playerAlias,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Black,
                                color = WoodGoldAccent
                            )
                            Text(
                                text = "Clásico: ${state.classicHighScore} pts · Aventura: ${state.totalAdventureScore} pts",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = WoodTextPrimary
                            )
                            Text(
                                text = "Nivel ${state.unlockedLevel}/${AdventureLevels.TOTAL_LEVELS} · ${state.totalStars} estrellas",
                                fontSize = 11.sp,
                                color = WoodTextSecondary
                            )
                        }
                    }
                }
            }

            // Personal Stats Grid Card
            item {
                PersonalStatsCard(state = state, onRerollAlias = onRerollAlias)
            }

            // Cloud Auth & Sync Card
            item {
                CloudSyncCard(
                    state = state,
                    isSigningIn = isSigningIn,
                    authError = authError,
                    onSignInClick = {
                        authError = null
                        isSigningIn = true
                        onGoogleSignInClicked(
                            context = context,
                            credentialManager = credentialManager,
                            scope = scope,
                            onAuthSuccess = {
                                isSigningIn = false
                                onAuthChanged(Firebase.auth.currentUser?.uid)
                            },
                            onAuthError = { msg ->
                                isSigningIn = false
                                authError = msg
                            },
                            onAuthCancelled = {
                                isSigningIn = false
                            }
                        )
                    },
                    onSyncNow = onSyncNow,
                    onSignOut = {
                        onDetachListenersBeforeSignOut()
                        performSignOut(
                            credentialManager = credentialManager,
                            scope = scope,
                            onSignOutComplete = { onAuthChanged(null) }
                        )
                    }
                )
            }

            // Leaderboard Section (when signed in)
            if (state.isSignedIn) {
                when (val records = state.recordsState) {
                    is RecordsUiState.Loading -> {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 28.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    CircularProgressIndicator(color = WoodGoldAccent)
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text(
                                        text = "Cargando ranking global...",
                                        color = WoodTextSecondary,
                                        fontSize = 13.sp
                                    )
                                }
                            }
                        }
                    }

                    is RecordsUiState.Error -> {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(RubyShadow.copy(alpha = 0.25f))
                                    .border(1.5.dp, RubyPrimary, RoundedCornerShape(16.dp))
                                    .padding(16.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        Icons.Default.WarningAmber,
                                        contentDescription = null,
                                        tint = RubyHighlight
                                    )
                                    Text(
                                        text = records.message,
                                        color = WoodTextPrimary,
                                        fontSize = 13.sp
                                    )
                                }
                            }
                        }
                    }

                    is RecordsUiState.Success -> {
                        val entries = records.entries
                        if (entries.isEmpty()) {
                            item {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(WoodDarkSurface)
                                        .border(1.5.dp, WoodBoardBorder, RoundedCornerShape(16.dp))
                                        .padding(20.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Icon(
                                            Icons.Default.EmojiEvents,
                                            contentDescription = null,
                                            tint = WoodGoldAccent.copy(alpha = 0.7f),
                                            modifier = Modifier.size(40.dp)
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                            text = "Sé el primero en aparecer en el podio",
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.sp,
                                            textAlign = TextAlign.Center
                                        )
                                        Text(
                                            text = "Pulsa Sincronizar o juega una partida para subir tu récord anónimo.",
                                            color = WoodTextSecondary,
                                            fontSize = 12.sp,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            }
                        } else {
                            // Animated Podium for Top 3
                            item {
                                TopThreePodium(
                                    entries = entries.take(3),
                                    crownScale = crownScale,
                                    currentUid = currentUid
                                )
                            }

                            item {
                                Text(
                                    text = "CLASIFICACIÓN GLOBAL",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Black,
                                    color = WoodGoldAccent,
                                    letterSpacing = 1.sp,
                                    modifier = Modifier.padding(top = 6.dp)
                                )
                            }

                            itemsIndexed(entries, key = { _, e -> e.id.ifBlank { e.userId } }) { index, entry ->
                                val isMe = currentUid != null && entry.userId == currentUid
                                AnimatedVisibility(
                                    visible = listVisible,
                                    enter = fadeIn(tween(250 + (index.coerceAtMost(8) * 45))) +
                                        slideInVertically(tween(250 + (index.coerceAtMost(8) * 45))) { 24 }
                                ) {
                                    LeaderboardRow(
                                        rank = index + 1,
                                        entry = entry,
                                        isCurrentUser = isMe
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun PersonalStatsCard(
    state: GameUiState,
    onRerollAlias: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(8.dp, RoundedCornerShape(16.dp))
            .clip(RoundedCornerShape(16.dp))
            .background(WoodPlaque)
            .border(1.5.dp, WoodGoldBorder.copy(alpha = 0.7f), RoundedCornerShape(16.dp))
            .padding(14.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        Icons.Default.Badge,
                        contentDescription = null,
                        tint = WoodGoldAccent,
                        modifier = Modifier.size(20.dp)
                    )
                    Column {
                        Text(
                            text = "Tu Identidad Anónima",
                            fontSize = 11.sp,
                            color = WoodTextSecondary
                        )
                        Text(
                            text = state.playerAlias,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
                OutlinedButton(
                    onClick = onRerollAlias,
                    modifier = Modifier.testTag("reroll_alias_button"),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Icon(
                        Icons.Default.Casino,
                        contentDescription = "Cambiar alias",
                        tint = WoodGoldAccent,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Nuevo ID", color = WoodGoldAccent, fontSize = 12.sp)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatChip("Récord Clásico", "${state.classicHighScore}", WoodGoldAccent, Modifier.weight(1f))
                StatChip("Total Aventura", "${state.totalAdventureScore}", SapphireHighlight, Modifier.weight(1f))
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatChip("Líneas", state.totalLinesCleared.toString(), SapphireHighlight, Modifier.weight(1f))
                StatChip("Combo Máx", "x${state.maxComboStreak.coerceAtLeast(1)}", TopazHighlight, Modifier.weight(1f))
                StatChip("Estrellas", "${state.totalStars}/${AdventureLevels.MAX_TOTAL_STARS}", WoodGoldAccent, Modifier.weight(1f))
                StatChip("Partidas", state.gamesPlayed.toString(), EmeraldHighlight, Modifier.weight(1f))
            }

            Text(
                text = "El podio global se ordena por tu Récord Clásico. Cada nivel de Aventura suma a tu Total y estrellas.",
                fontSize = 11.sp,
                color = WoodTextSecondary,
                lineHeight = 15.sp
            )
        }
    }
}

@Composable
private fun StatChip(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(WoodDarkBackground)
            .border(1.dp, WoodBoardBorder, RoundedCornerShape(10.dp))
            .padding(vertical = 8.dp, horizontal = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = value,
                fontSize = 13.sp,
                fontWeight = FontWeight.Black,
                color = color,
                maxLines = 1
            )
            Text(
                text = label,
                fontSize = 10.sp,
                color = WoodTextSecondary,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun CloudSyncCard(
    state: GameUiState,
    isSigningIn: Boolean,
    authError: String?,
    onSignInClick: () -> Unit,
    onSyncNow: () -> Unit,
    onSignOut: () -> Unit
) {
    val formatter = remember { SimpleDateFormat("dd/MM HH:mm", Locale.getDefault()) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(8.dp, RoundedCornerShape(16.dp))
            .clip(RoundedCornerShape(16.dp))
            .background(WoodDarkSurface)
            .border(1.5.dp, WoodBoardBorder, RoundedCornerShape(16.dp))
            .padding(14.dp)
    ) {
        if (!state.isSignedIn) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        Icons.Default.CloudUpload,
                        contentDescription = null,
                        tint = WoodGoldAccent
                    )
                    Text(
                        text = "Ranking Global en la Nube",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
                Text(
                    text = "Tus niveles y récords se guardan automáticamente. Inicia sesión con Google para respaldarlos en la nube y competir usando únicamente tu alias anónimo (${state.playerAlias}).",
                    fontSize = 12.sp,
                    color = WoodTextSecondary,
                    lineHeight = 16.sp
                )
                if (authError != null) {
                    Text(
                        text = authError,
                        fontSize = 12.sp,
                        color = RubyHighlight
                    )
                }
                Button(
                    onClick = onSignInClick,
                    enabled = !isSigningIn,
                    modifier = Modifier
                        .testTag("google_sign_in_button")
                        .fillMaxWidth()
                        .height(48.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = WoodGoldAccent),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    if (isSigningIn) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = WoodDarkSurface,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(
                            Icons.Default.Login,
                            contentDescription = null,
                            tint = WoodDarkSurface,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Conectar con Google",
                            color = WoodDarkSurface,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val (icon, tint, label) = when (val status = state.cloudSyncStatus) {
                            is CloudSyncStatus.Syncing -> Triple(Icons.Default.CloudSync, WoodGoldAccent, "Sincronizando con Firestore...")
                            is CloudSyncStatus.Synced -> Triple(
                                Icons.Default.CloudDone,
                                EmeraldHighlight,
                                "Sincronizado (${formatter.format(Date(status.lastSyncEpochMs))})"
                            )
                            is CloudSyncStatus.Error -> Triple(Icons.Default.CloudOff, RubyHighlight, "Error: ${status.message}")
                            CloudSyncStatus.SignedOut -> Triple(Icons.Default.CloudOff, WoodTextSecondary, "Sin conexión")
                        }
                        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
                        Text(
                            text = label,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = tint,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onSyncNow,
                        modifier = Modifier
                            .testTag("sync_now_button")
                            .weight(1f)
                            .height(48.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = WoodGoldAccent),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.CloudUpload, contentDescription = null, tint = WoodDarkSurface, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Sincronizar", color = WoodDarkSurface, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                    OutlinedButton(
                        onClick = onSignOut,
                        modifier = Modifier
                            .testTag("sign_out_button")
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Cerrar sesión", tint = WoodTextSecondary, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Salir", color = WoodTextSecondary, fontSize = 13.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun TopThreePodium(
    entries: List<LeaderboardEntryDoc>,
    crownScale: Float,
    currentUid: String?
) {
    val first = entries.getOrNull(0)
    val second = entries.getOrNull(1)
    val third = entries.getOrNull(2)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        PodiumColumn(
            rank = 2,
            entry = second,
            height = 104.dp,
            accent = Color(0xFFCFD8DC),
            isMe = second != null && currentUid != null && second.userId == currentUid,
            crownScale = 1f,
            modifier = Modifier.weight(1f)
        )
        PodiumColumn(
            rank = 1,
            entry = first,
            height = 130.dp,
            accent = WoodGoldAccent,
            isMe = first != null && currentUid != null && first.userId == currentUid,
            crownScale = crownScale,
            modifier = Modifier.weight(1.12f)
        )
        PodiumColumn(
            rank = 3,
            entry = third,
            height = 92.dp,
            accent = Color(0xFFD7A86E),
            isMe = third != null && currentUid != null && third.userId == currentUid,
            crownScale = 1f,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun PodiumColumn(
    rank: Int,
    entry: LeaderboardEntryDoc?,
    height: Dp,
    accent: Color,
    isMe: Boolean,
    crownScale: Float,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (entry != null) {
            Icon(
                imageVector = if (rank == 1) Icons.Default.EmojiEvents else Icons.Default.WorkspacePremium,
                contentDescription = "Puesto $rank",
                tint = accent,
                modifier = Modifier
                    .size(if (rank == 1) 30.dp else 22.dp)
                    .scale(if (rank == 1) crownScale else 1f)
            )
            Text(
                text = entry.playerAlias,
                fontSize = 11.sp,
                fontWeight = if (isMe) FontWeight.Black else FontWeight.SemiBold,
                color = if (isMe) WoodGoldAccent else Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(height)
                .shadow(if (rank == 1) 12.dp else 6.dp, RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp), spotColor = accent)
                .clip(RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(accent.copy(alpha = 0.35f), WoodPlaque, WoodDarkBackground)
                    )
                )
                .border(
                    width = if (isMe) 2.5.dp else 1.5.dp,
                    color = if (isMe) EmeraldHighlight else accent,
                    shape = RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "#$rank",
                    fontSize = if (rank == 1) 24.sp else 18.sp,
                    fontWeight = FontWeight.Black,
                    color = accent
                )
                if (entry != null) {
                    Text(
                        text = "${entry.classicHighScore}",
                        fontSize = if (rank == 1) 15.sp else 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                    Text(
                        text = "Nvl ${entry.unlockedLevel}",
                        fontSize = 10.sp,
                        color = WoodTextSecondary
                    )
                } else {
                    Text(text = "—", color = WoodTextSecondary)
                }
            }
        }
    }
}

@Composable
private fun LeaderboardRow(
    rank: Int,
    entry: LeaderboardEntryDoc,
    isCurrentUser: Boolean
) {
    val diff = DifficultyMode.fromNameSafe(entry.difficulty)
    val badgeColor = when (rank) {
        1 -> WoodGoldAccent
        2 -> Color(0xFFCFD8DC)
        3 -> Color(0xFFD7A86E)
        else -> WoodTextSecondary
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(if (isCurrentUser) 8.dp else 3.dp, RoundedCornerShape(14.dp))
            .clip(RoundedCornerShape(14.dp))
            .background(if (isCurrentUser) WoodPlaque else WoodDarkSurface)
            .border(
                width = if (isCurrentUser) 2.dp else 1.dp,
                color = if (isCurrentUser) WoodGoldAccent else WoodBoardBorder,
                shape = RoundedCornerShape(14.dp)
            )
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(badgeColor.copy(alpha = 0.2f))
                .border(1.dp, badgeColor, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "$rank",
                fontWeight = FontWeight.Black,
                fontSize = 14.sp,
                color = badgeColor
            )
        }

        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = entry.playerAlias + if (isCurrentUser) " (Tú)" else "",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isCurrentUser) WoodGoldAccent else Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = "Nvl ${entry.unlockedLevel} · ★ ${entry.totalStars} · Combo x${entry.maxComboStreak.coerceAtLeast(1)} · ${diff.shortLabel}",
                fontSize = 11.sp,
                color = WoodTextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = entry.classicHighScore.toString(),
                fontSize = 16.sp,
                fontWeight = FontWeight.Black,
                color = WoodGoldAccent
            )
            Text(
                text = "PTS",
                fontSize = 9.sp,
                color = WoodTextSecondary
            )
        }
    }
}

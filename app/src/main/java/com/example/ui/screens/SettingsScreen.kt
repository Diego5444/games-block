package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.engine.AdventureLevels
import com.example.model.AnimationLevel
import com.example.model.BoardTheme
import com.example.model.DifficultyMode
import com.example.ui.GameUiState
import com.example.ui.components.BlixoraCoinIcon
import com.example.ui.components.BlixoraMagicIconButton
import com.example.ui.components.RealmBackdrop
import com.example.ui.components.RedeemGiftCodeDialog
import com.example.ui.theme.*

@Composable
fun SettingsScreen(
    state: GameUiState,
    onToggleSound: () -> Unit,
    onToggleMusic: () -> Unit,
    onSetMusicVolume: (Float) -> Unit,
    onToggleHaptic: () -> Unit,
    onSetDifficulty: (DifficultyMode) -> Unit,
    onSetBoardTheme: (BoardTheme) -> Unit,
    onToggleGhostPreview: () -> Unit,
    onToggleGridCoords: () -> Unit,
    onToggleParticles: () -> Unit,
    onSetAnimationLevel: (AnimationLevel) -> Unit,
    onToggleCloudPublic: () -> Unit,
    onToggleAutoSync: () -> Unit,
    onRerollAlias: () -> Unit,
    onOpenRecords: () -> Unit,
    onResetProgress: () -> Unit,
    onRedeemGiftCode: (String) -> Unit = {},
    onClearGiftCodeFeedback: () -> Unit = {},
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    var showResetConfirm by remember { mutableStateOf(false) }
    var showTermsDialog by remember { mutableStateOf(false) }
    var showGiftCodeDialog by remember { mutableStateOf(false) }
    var pendingPurchaseRealm by remember { mutableStateOf<BoardTheme?>(null) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(BlixoraNightDeep)
    ) {
        RealmBackdrop(
            boardTheme = state.boardTheme,
            animationLevel = state.animationLevel,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            BlixoraNightDeep.copy(alpha = 0.72f),
                            BlixoraNightMid.copy(alpha = 0.68f),
                            BlixoraNightDeep.copy(alpha = 0.84f)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BlixoraMagicIconButton(
                    icon = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Volver",
                    onClick = onBack,
                    modifier = Modifier.testTag("settings_back_button")
                )

                Spacer(modifier = Modifier.width(14.dp))

                Text(
                    text = "AJUSTES Y AYUDA",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Black,
                    color = BlixoraGoldBright,
                    letterSpacing = 1.sp
                )
            }

            // 1. Dificultad y Tablero
            SettingsCard(title = "DIFICULTAD Y TABLERO", icon = Icons.Default.Tune) {
                Text(
                    text = "Nivel de dificultad",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = state.difficultyMode.description,
                    fontSize = 12.sp,
                    color = WoodTextSecondary
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DifficultyMode.entries.forEach { mode ->
                        val selected = mode == state.difficultyMode
                        FilterChip(
                            selected = selected,
                            onClick = { onSetDifficulty(mode) },
                            label = {
                                Text(
                                    text = mode.label,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                    fontSize = 12.sp
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = BlixoraGoldBright,
                                selectedLabelColor = BlixoraDarkText,
                                containerColor = BlixoraNightDeep.copy(alpha = 0.8f),
                                labelColor = Color.White.copy(alpha = 0.82f)
                            ),
                            modifier = Modifier.testTag("difficulty_chip_${mode.name.lowercase()}")
                        )
                    }
                }

                HorizontalDivider(color = BlixoraPurpleBorder.copy(alpha = 0.35f), modifier = Modifier.padding(vertical = 6.dp))

                Text(
                    text = "Escenario mágico (6 temas)",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    BoardTheme.entries.forEach { theme ->
                        val selected = theme == state.boardTheme
                        val unlocked = theme.name in state.unlockedRealms || theme.coinCost == 0
                        Box(
                            modifier = Modifier
                                .testTag("theme_chip_${theme.name.lowercase()}")
                                .minimumInteractiveComponentSize()
                                .shadow(
                                    elevation = if (selected) 8.dp else 2.dp,
                                    shape = RoundedCornerShape(14.dp),
                                    spotColor = theme.glowColor.copy(alpha = 0.6f)
                                )
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    brush = Brush.horizontalGradient(
                                        colors = listOf(theme.panelTop, theme.frameTop)
                                    )
                                )
                                .border(
                                    width = if (selected) 2.5.dp else 1.2.dp,
                                    color = if (selected) BlixoraGoldBright else theme.accent.copy(alpha = 0.45f),
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .clickable {
                                    if (unlocked) onSetBoardTheme(theme)
                                    else pendingPurchaseRealm = theme
                                }
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                if (unlocked) {
                                    Box(
                                        modifier = Modifier
                                            .size(13.dp)
                                            .clip(CircleShape)
                                            .background(theme.cornerGemCore)
                                            .border(1.dp, Color.White.copy(alpha = 0.85f), CircleShape)
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Default.Lock,
                                        contentDescription = "Bloqueado",
                                        tint = BlixoraGoldHighlight,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                                Text(
                                    text = theme.label,
                                    fontSize = 12.sp,
                                    fontWeight = if (selected) FontWeight.Black else FontWeight.SemiBold,
                                    color = if (unlocked) Color.White else Color.White.copy(alpha = 0.82f)
                                )
                                if (!unlocked) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        BlixoraCoinIcon(size = 12.dp)
                                        Text(
                                            text = "${theme.coinCost}",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Black,
                                            color = if (state.coins >= theme.coinCost) BlixoraGoldBright else Color(0xFFFF98AC)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                HorizontalDivider(color = BlixoraPurpleBorder.copy(alpha = 0.35f), modifier = Modifier.padding(vertical = 6.dp))

                SettingSwitchRow(
                    title = "Vista previa fantasma",
                    subtitle = "Resalta las celdas válidas al arrastrar piezas",
                    checked = state.showGhostPreview,
                    onToggle = onToggleGhostPreview,
                    testTag = "switch_ghost_preview"
                )
                SettingSwitchRow(
                    title = "Coordenadas tácticas",
                    subtitle = "Muestra letras y números suaves en celdas vacías",
                    checked = state.showGridCoords,
                    onToggle = onToggleGridCoords,
                    testTag = "switch_grid_coords"
                )
            }

            // 2. Audio y Animaciones
            SettingsCard(title = "AUDIO Y ANIMACIONES", icon = Icons.Default.GraphicEq) {
                SettingSwitchRow(
                    title = "Efectos de sonido",
                    subtitle = "Tonos de colocación, explosión y fanfarrias",
                    checked = state.soundEnabled,
                    onToggle = onToggleSound,
                    testTag = "switch_sound"
                )
                SettingSwitchRow(
                    title = "Música de fondo",
                    subtitle = "Banda sonora ambiental en bucle continuo",
                    checked = state.musicEnabled,
                    onToggle = onToggleMusic,
                    testTag = "switch_music"
                )
                if (state.musicEnabled) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(top = 2.dp, bottom = 2.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Volumen de música",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White.copy(alpha = 0.9f)
                            )
                            Text(
                                text = "${(state.musicVolume * 100).toInt()}%",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = BlixoraGoldBright
                            )
                        }
                        Slider(
                            value = state.musicVolume,
                            onValueChange = onSetMusicVolume,
                            valueRange = 0f..1f,
                            modifier = Modifier.testTag("music_volume_slider"),
                            colors = SliderDefaults.colors(
                                thumbColor = BlixoraGoldBright,
                                activeTrackColor = BlixoraGoldMain,
                                inactiveTrackColor = BlixoraNightDeep
                            )
                        )
                    }
                }
                SettingSwitchRow(
                    title = "Vibración háptica",
                    subtitle = "Respuesta táctil al encajar piezas y combos",
                    checked = state.hapticEnabled,
                    onToggle = onToggleHaptic,
                    testTag = "switch_haptic"
                )
                SettingSwitchRow(
                    title = "Partículas de explosión",
                    subtitle = "Destellos de gemas al completar líneas",
                    checked = state.particlesEnabled,
                    onToggle = onToggleParticles,
                    testTag = "switch_particles"
                )

                HorizontalDivider(color = BlixoraPurpleBorder.copy(alpha = 0.35f), modifier = Modifier.padding(vertical = 4.dp))

                Text(
                    text = "Intensidad de animaciones",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AnimationLevel.entries.forEach { level ->
                        val selected = level == state.animationLevel
                        FilterChip(
                            selected = selected,
                            onClick = { onSetAnimationLevel(level) },
                            label = { Text(level.label, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = BlixoraGoldBright,
                                selectedLabelColor = BlixoraDarkText,
                                containerColor = BlixoraNightDeep.copy(alpha = 0.8f),
                                labelColor = Color.White.copy(alpha = 0.82f)
                            )
                        )
                    }
                }
            }

            // 3. Nube y Privacidad
            SettingsCard(title = "NUBE Y PRIVACIDAD", icon = Icons.Default.CloudSync) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Alias anónimo: ${state.playerAlias}",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = BlixoraGoldBright
                        )
                        Text(
                            text = "No se guarda tu correo ni IP en el ranking público",
                            fontSize = 11.sp,
                            color = Color.White.copy(alpha = 0.72f)
                        )
                    }
                    TextButton(onClick = onRerollAlias) {
                        Text("Cambiar", color = BlixoraGoldBright, fontWeight = FontWeight.Bold)
                    }
                }

                SettingSwitchRow(
                    title = "Mostrar en ranking global",
                    subtitle = "Comparte tu alias y récords en el podio mundial",
                    checked = state.cloudLeaderboardPublic,
                    onToggle = onToggleCloudPublic,
                    testTag = "switch_cloud_public"
                )
                SettingSwitchRow(
                    title = "Sincronización automática",
                    subtitle = "Sube avances al completar niveles o cambiar récords",
                    checked = state.autoCloudSync,
                    onToggle = onToggleAutoSync,
                    testTag = "switch_auto_sync"
                )

                OutlinedButton(
                    onClick = onOpenRecords,
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(1.2.dp, BlixoraGoldBorder.copy(alpha = 0.75f))
                ) {
                    Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = BlixoraGoldBright)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Abrir Salón de Récords y Cuenta Google", color = BlixoraGoldBright)
                }

                HorizontalDivider(color = BlixoraPurpleBorder.copy(alpha = 0.35f), modifier = Modifier.padding(vertical = 4.dp))

                OutlinedButton(
                    onClick = { showResetConfirm = true },
                    modifier = Modifier
                        .testTag("reset_progress_button")
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.DeleteForever, contentDescription = null, tint = RubyHighlight, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Reiniciar progreso", color = RubyHighlight, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
            }

            // 4. How to Play Card
            SettingsCard(title = "CÓMO JUGAR", icon = Icons.Default.HelpOutline) {
                InstructionItem("1", "Arrastra y Suelta", "Toma las 3 piezas poliominó de la bandeja inferior y colócalas en espacios libres del tablero.")
                InstructionItem("2", "Solo Puntúan las Líneas", "Los puntos se otorgan únicamente al completar filas o columnas completas y combos consecutivos.")
                InstructionItem("3", "Racha de Combos", "Encadena líneas en turnos seguidos para activar multiplicadores (x2, x3, x4...) y bonos según dificultad.")
                InstructionItem("4", "315 Niveles de Aventura", "Avanza por ${AdventureLevels.chapters.size} capítulos con tableros 7x7, 8x8, 9x9 y 10x10, obstáculos y gemas heladas.")
                InstructionItem("5", "Récords y Progreso", "Tu puntuación, estrellas y niveles se guardan automáticamente y se respaldan en la nube con tu alias anónimo.")
            }

            // 5. Información, Estadísticas y Términos y Condiciones
            SettingsCard(title = "INFORMACIÓN Y TÉRMINOS", icon = Icons.Default.Info) {
                Text(
                    text = "Estadísticas del jugador",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SettingsStatTile(
                            label = "Récord clásico",
                            value = state.classicHighScore.toString(),
                            modifier = Modifier.weight(1f)
                        )
                        SettingsStatTile(
                            label = "Puntos aventura",
                            value = state.totalAdventureScore.toString(),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SettingsStatTile(
                            label = "Nivel actual",
                            value = "${state.unlockedLevel}/${AdventureLevels.TOTAL_LEVELS}",
                            modifier = Modifier.weight(1f)
                        )
                        SettingsStatTile(
                            label = "Estrellas",
                            value = "${state.totalStars}/${AdventureLevels.MAX_TOTAL_STARS}",
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SettingsStatTile(
                            label = "Líneas limpias",
                            value = state.totalLinesCleared.toString(),
                            modifier = Modifier.weight(1f)
                        )
                        SettingsStatTile(
                            label = "Combo máximo",
                            value = if (state.maxComboStreak > 0) "x${state.maxComboStreak}" else "0",
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SettingsStatTile(
                            label = "Partidas jugadas",
                            value = state.gamesPlayed.toString(),
                            modifier = Modifier.weight(1f)
                        )
                        SettingsStatTile(
                            label = "Niveles superados",
                            value = state.completedLevelsCount.toString(),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                HorizontalDivider(color = BlixoraPurpleBorder.copy(alpha = 0.35f), modifier = Modifier.padding(vertical = 4.dp))

                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "Blixora — Gem & Wood Puzzle",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = BlixoraGoldBright
                    )
                    Text(
                        text = "Versión ${BuildConfig.VERSION_NAME} · Propiedad de North Field Apps",
                        fontSize = 12.sp,
                        color = Color.White.copy(alpha = 0.72f)
                    )
                }

                OutlinedButton(
                    onClick = { showTermsDialog = true },
                    modifier = Modifier
                        .testTag("terms_and_conditions_button")
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(1.2.dp, BlixoraGoldBorder.copy(alpha = 0.75f))
                ) {
                    Icon(
                        imageVector = Icons.Default.Description,
                        contentDescription = null,
                        tint = BlixoraGoldBright,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Términos y Condiciones",
                        color = BlixoraGoldBright,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            SettingsCard(
                title = "CÓDIGOS DE REGALO",
                icon = Icons.Default.CardGiftcard
            ) {
                Text(
                    text = "Canjea un código exclusivo verificado en Firebase para obtener monedas y desbloquear contenido.",
                    fontSize = 12.sp,
                    color = Color.White.copy(alpha = 0.80f)
                )
                Button(
                    onClick = {
                        onClearGiftCodeFeedback()
                        showGiftCodeDialog = true
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BlixoraGoldBright),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .testTag("settings_open_gift_code_button")
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.CardGiftcard,
                        contentDescription = null,
                        tint = BlixoraDarkText,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Canjear código de regalo",
                        color = BlixoraDarkText,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Black
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
        }
    }

    LaunchedEffect(state.giftCodeSuccess) {
        if (state.giftCodeSuccess) showGiftCodeDialog = false
    }
    if (showGiftCodeDialog) {
        RedeemGiftCodeDialog(
            isSignedIn = state.isSignedIn,
            isRedeeming = state.isRedeemingGiftCode,
            feedbackMessage = state.giftCodeFeedback,
            isSuccess = state.giftCodeSuccess,
            onRedeem = onRedeemGiftCode,
            onGoToSignIn = onOpenRecords,
            onDismiss = {
                showGiftCodeDialog = false
                onClearGiftCodeFeedback()
            }
        )
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            containerColor = BlixoraPlumDark,
            title = { Text("¿Reiniciar progreso?", color = BlixoraGoldBright, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "Se reiniciarán tu récord clásico, niveles desbloqueados y estrellas a cero. Tus preferencias visuales se conservarán.",
                    color = Color.White.copy(alpha = 0.9f),
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showResetConfirm = false
                        onResetProgress()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RubyPrimary)
                ) {
                    Text("Reiniciar", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) {
                    Text("Cancelar", color = Color.White.copy(alpha = 0.72f))
                }
            }
        )
    }

    if (showTermsDialog) {
        AlertDialog(
            onDismissRequest = { showTermsDialog = false },
            containerColor = BlixoraPlumDark,
            title = {
                Text(
                    text = "Términos y Condiciones",
                    color = BlixoraGoldBright,
                    fontWeight = FontWeight.Black,
                    fontSize = 18.sp
                )
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 360.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    TermsSection(
                        title = "1. Propiedad intelectual",
                        body = "El nombre comercial Blixora, su logotipo, personajes, ilustraciones, fondos, iconos, música y todas las imágenes de la aplicación son propiedad exclusiva de North Field Apps (cuenta de desarrollador en Google Play)."
                    )
                    TermsSection(
                        title = "2. Licencia de uso",
                        body = "Se otorga una licencia personal, limitada y no comercial para jugar Blixora en tu dispositivo. No está permitido copiar, modificar, distribuir ni reutilizar el nombre, código o recursos gráficos sin autorización previa por escrito de North Field Apps."
                    )
                    TermsSection(
                        title = "3. Datos y privacidad",
                        body = "Tu progreso y ajustes se guardan en el dispositivo. Si vinculas tu cuenta de Google, tus récords se sincronizan en la nube usando únicamente un alias anónimo, sin mostrar tu correo electrónico ni tu dirección IP en el ranking público."
                    )
                    TermsSection(
                        title = "4. Actualizaciones y cambios",
                        body = "North Field Apps puede actualizar funciones, niveles, contenido visual o estos términos en futuras versiones para mejorar la experiencia y cumplir con las políticas de Google Play."
                    )
                    Text(
                        text = "© North Field Apps · Blixora v${BuildConfig.VERSION_NAME}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = BlixoraGoldBright,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { showTermsDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = BlixoraGoldBright),
                    modifier = Modifier.testTag("close_terms_dialog_button")
                ) {
                    Text("Entendido", color = BlixoraDarkText, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    pendingPurchaseRealm?.let { realm ->
        val canAfford = state.coins >= realm.coinCost
        AlertDialog(
            onDismissRequest = { pendingPurchaseRealm = null },
            containerColor = BlixoraPlumDark,
            title = {
                Text(
                    text = "Escenario: ${realm.label}",
                    color = BlixoraGoldBright,
                    fontWeight = FontWeight.Black,
                    fontSize = 18.sp
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (realm.description.isNotBlank()) {
                        Text(
                            text = realm.description,
                            color = Color.White.copy(alpha = 0.88f),
                            fontSize = 13.sp
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        BlixoraCoinIcon(size = 18.dp)
                        Text(
                            text = "Precio: ${realm.coinCost} · Tienes: ${state.coins}",
                            color = if (canAfford) BlixoraGoldHighlight else Color.White.copy(alpha = 0.78f),
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                    if (!canAfford) {
                        Text(
                            text = "Necesitas ${realm.coinCost - state.coins} monedas más. Gana partidas, misiones o recompensas diarias.",
                            color = Color(0xFFFFB4A9),
                            fontSize = 12.sp
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    enabled = canAfford,
                    onClick = {
                        onSetBoardTheme(realm)
                        pendingPurchaseRealm = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BlixoraGoldBright,
                        disabledContainerColor = Color.White.copy(alpha = 0.16f)
                    ),
                    modifier = Modifier.testTag("confirm_buy_realm_button")
                ) {
                    Text(
                        text = if (canAfford) "Comprar y usar" else "Monedas insuficientes",
                        color = if (canAfford) BlixoraDarkText else Color.White.copy(alpha = 0.6f),
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingPurchaseRealm = null }) {
                    Text("Cancelar", color = Color.White.copy(alpha = 0.78f))
                }
            }
        )
    }
}

@Composable
private fun SettingsCard(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    content: @Composable ColumnScope.() -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(10.dp, RoundedCornerShape(18.dp), spotColor = BlixoraVioletAura.copy(alpha = 0.4f))
            .clip(RoundedCornerShape(18.dp))
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        BlixoraPlumCard.copy(alpha = 0.92f),
                        BlixoraPlumDark.copy(alpha = 0.94f)
                    )
                )
            )
            .border(1.5.dp, BlixoraPurpleBorder.copy(alpha = 0.55f), RoundedCornerShape(18.dp))
            .padding(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(icon, contentDescription = null, tint = BlixoraGoldBright, modifier = Modifier.size(18.dp))
                Text(
                    text = title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Black,
                    color = BlixoraGoldBright,
                    letterSpacing = 0.8.sp
                )
            }
            content()
        }
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onToggle: () -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
            Text(
                text = title,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Text(
                text = subtitle,
                fontSize = 11.sp,
                color = Color.White.copy(alpha = 0.72f)
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = { onToggle() },
            modifier = Modifier.testTag(testTag),
            colors = SwitchDefaults.colors(
                checkedThumbColor = BlixoraDarkText,
                checkedTrackColor = BlixoraGoldBright,
                uncheckedThumbColor = Color.White.copy(alpha = 0.78f),
                uncheckedTrackColor = BlixoraNightDeep
            )
        )
    }
}

@Composable
private fun InstructionItem(
    number: String,
    title: String,
    body: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(listOf(BlixoraGoldBright, BlixoraGoldDeep))
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = number,
                fontSize = 12.sp,
                fontWeight = FontWeight.Black,
                color = BlixoraDarkText
            )
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = body,
                fontSize = 11.sp,
                color = Color.White.copy(alpha = 0.76f),
                lineHeight = 15.sp
            )
        }
    }
}

@Composable
private fun SettingsStatTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(BlixoraNightDeep.copy(alpha = 0.78f))
            .border(1.dp, BlixoraPurpleBorder.copy(alpha = 0.42f), RoundedCornerShape(12.dp))
            .padding(horizontal = 10.dp, vertical = 9.dp),
        horizontalAlignment = Alignment.Start
    ) {
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium,
            color = Color.White.copy(alpha = 0.72f),
            maxLines = 1
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            fontSize = 15.sp,
            fontWeight = FontWeight.Black,
            color = BlixoraGoldBright,
            maxLines = 1
        )
    }
}

@Composable
private fun TermsSection(
    title: String,
    body: String
) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = title,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        Text(
            text = body,
            fontSize = 11.sp,
            color = Color.White.copy(alpha = 0.85f),
            lineHeight = 16.sp
        )
    }
}

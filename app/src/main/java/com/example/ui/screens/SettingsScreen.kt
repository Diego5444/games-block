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
import com.example.ui.components.AnimatedGemBackdrop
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
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    var showResetConfirm by remember { mutableStateOf(false) }
    var showTermsDialog by remember { mutableStateOf(false) }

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
            intensity = 0.65f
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
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .testTag("settings_back_button")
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

                Spacer(modifier = Modifier.width(14.dp))

                Text(
                    text = "AJUSTES Y AYUDA",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Black,
                    color = WoodGoldAccent,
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
                                selectedContainerColor = WoodGoldAccent,
                                selectedLabelColor = WoodDarkSurface,
                                containerColor = WoodDarkBackground,
                                labelColor = WoodTextSecondary
                            ),
                            modifier = Modifier.testTag("difficulty_chip_${mode.name.lowercase()}")
                        )
                    }
                }

                HorizontalDivider(color = WoodBoardBorder, modifier = Modifier.padding(vertical = 6.dp))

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
                                .clickable { onSetBoardTheme(theme) }
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(7.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(13.dp)
                                        .clip(CircleShape)
                                        .background(theme.cornerGemCore)
                                        .border(1.dp, Color.White.copy(alpha = 0.85f), CircleShape)
                                )
                                Text(
                                    text = theme.label,
                                    fontSize = 12.sp,
                                    fontWeight = if (selected) FontWeight.Black else FontWeight.SemiBold,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }

                HorizontalDivider(color = WoodBoardBorder, modifier = Modifier.padding(vertical = 6.dp))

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
                                color = WoodTextPrimary
                            )
                            Text(
                                text = "${(state.musicVolume * 100).toInt()}%",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = WoodGoldAccent
                            )
                        }
                        Slider(
                            value = state.musicVolume,
                            onValueChange = onSetMusicVolume,
                            valueRange = 0f..1f,
                            modifier = Modifier.testTag("music_volume_slider"),
                            colors = SliderDefaults.colors(
                                thumbColor = WoodGoldAccent,
                                activeTrackColor = WoodGoldAccent,
                                inactiveTrackColor = WoodDarkBackground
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

                HorizontalDivider(color = WoodBoardBorder, modifier = Modifier.padding(vertical = 4.dp))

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
                                selectedContainerColor = WoodGoldAccent,
                                selectedLabelColor = WoodDarkSurface,
                                containerColor = WoodDarkBackground,
                                labelColor = WoodTextSecondary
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
                            color = WoodGoldAccent
                        )
                        Text(
                            text = "No se guarda tu correo ni IP en el ranking público",
                            fontSize = 11.sp,
                            color = WoodTextSecondary
                        )
                    }
                    TextButton(onClick = onRerollAlias) {
                        Text("Cambiar", color = WoodGoldAccent, fontWeight = FontWeight.Bold)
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
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = WoodGoldAccent)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Abrir Salón de Récords y Cuenta Google", color = WoodGoldAccent)
                }

                HorizontalDivider(color = WoodBoardBorder, modifier = Modifier.padding(vertical = 4.dp))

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

                HorizontalDivider(color = WoodBoardBorder, modifier = Modifier.padding(vertical = 4.dp))

                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "Blixora — Gem & Wood Puzzle",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = WoodGoldAccent
                    )
                    Text(
                        text = "Versión ${BuildConfig.VERSION_NAME} · Propiedad de North Field Apps",
                        fontSize = 12.sp,
                        color = WoodTextSecondary
                    )
                }

                OutlinedButton(
                    onClick = { showTermsDialog = true },
                    modifier = Modifier
                        .testTag("terms_and_conditions_button")
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Description,
                        contentDescription = null,
                        tint = WoodGoldAccent,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Términos y Condiciones",
                        color = WoodGoldAccent,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
        }
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            containerColor = WoodPlaque,
            title = { Text("¿Reiniciar progreso?", color = WoodGoldAccent, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "Se reiniciarán tu récord clásico, niveles desbloqueados y estrellas a cero. Tus preferencias visuales se conservarán.",
                    color = WoodTextPrimary,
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
                    Text("Cancelar", color = WoodTextSecondary)
                }
            }
        )
    }

    if (showTermsDialog) {
        AlertDialog(
            onDismissRequest = { showTermsDialog = false },
            containerColor = WoodPlaque,
            title = {
                Text(
                    text = "Términos y Condiciones",
                    color = WoodGoldAccent,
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
                        color = WoodGoldAccent,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { showTermsDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = WoodGoldAccent),
                    modifier = Modifier.testTag("close_terms_dialog_button")
                ) {
                    Text("Entendido", color = WoodDarkSurface, fontWeight = FontWeight.Bold)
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
            .shadow(8.dp, RoundedCornerShape(16.dp))
            .clip(RoundedCornerShape(16.dp))
            .background(WoodPlaque)
            .border(1.5.dp, WoodGoldBorder.copy(alpha = 0.65f), RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(icon, contentDescription = null, tint = WoodGoldAccent, modifier = Modifier.size(18.dp))
                Text(
                    text = title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Black,
                    color = WoodGoldAccent,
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
                color = WoodTextSecondary
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = { onToggle() },
            modifier = Modifier.testTag(testTag),
            colors = SwitchDefaults.colors(
                checkedThumbColor = WoodDarkSurface,
                checkedTrackColor = WoodGoldAccent,
                uncheckedThumbColor = WoodTextSecondary,
                uncheckedTrackColor = WoodDarkBackground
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
                .background(WoodGoldAccent),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = number,
                fontSize = 12.sp,
                fontWeight = FontWeight.Black,
                color = WoodDarkSurface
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
                color = WoodTextSecondary,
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
            .background(WoodDarkBackground.copy(alpha = 0.85f))
            .border(1.dp, WoodBoardBorder, RoundedCornerShape(12.dp))
            .padding(horizontal = 10.dp, vertical = 9.dp),
        horizontalAlignment = Alignment.Start
    ) {
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium,
            color = WoodTextSecondary,
            maxLines = 1
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            fontSize = 15.sp,
            fontWeight = FontWeight.Black,
            color = WoodGoldAccent,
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
            color = WoodTextPrimary.copy(alpha = 0.90f),
            lineHeight = 16.sp
        )
    }
}

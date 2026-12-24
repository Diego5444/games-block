package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.AnimationLevel
import com.example.model.BoardTheme
import com.example.ui.theme.BlixoraDarkText
import com.example.ui.theme.BlixoraGoldBorder
import com.example.ui.theme.BlixoraGoldBright
import com.example.ui.theme.BlixoraGoldDeep
import com.example.ui.theme.BlixoraGoldHighlight
import com.example.ui.theme.BlixoraGoldMain
import com.example.ui.theme.BlixoraPlumCard
import com.example.ui.theme.BlixoraPlumDark

fun BoardTheme.realmBackdropRes(): Int = when (this) {
    BoardTheme.MAGIC_CASTLE -> R.drawable.bg_map_castle
    BoardTheme.ENCHANTED_FOREST -> R.drawable.bg_map_forest
    BoardTheme.CRYSTAL_CAVERN -> R.drawable.bg_map_crystal
    BoardTheme.VOLCANO_FORGE -> R.drawable.bg_map_volcano
    BoardTheme.GOLDEN_DESERT -> R.drawable.bg_map_desert
    BoardTheme.SKY_CITADEL -> R.drawable.bg_map_sky
}

/**
 * Primary sculpted 3D magical button with spring press-bounce, diagonal sweeping shimmer,
 * inner top glass reflection, pulsing halo, and corner diamond ornaments.
 */
@Composable
fun BlixoraMagicPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    height: Dp = 56.dp,
    fontSize: TextUnit = 17.sp,
    cornerRadius: Dp = 17.dp,
    topColor: Color = BlixoraGoldHighlight,
    midColor: Color = BlixoraGoldBright,
    bottomColor: Color = BlixoraGoldMain,
    bevelColor: Color = BlixoraGoldDeep,
    contentColor: Color = BlixoraDarkText,
    glowColor: Color = BlixoraGoldBright,
    animationLevel: AnimationLevel = AnimationLevel.FULL,
    contentPadding: PaddingValues = PaddingValues(horizontal = 18.dp),
    enabled: Boolean = true
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.955f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "magic_primary_scale"
    )
    val bottomBevel by animateDpAsState(
        targetValue = if (pressed) 1.dp else 4.dp,
        animationSpec = tween(90),
        label = "magic_primary_bevel"
    )
    val contentOffsetY by animateDpAsState(
        targetValue = if (pressed) 1.5.dp else 0.dp,
        animationSpec = tween(90),
        label = "magic_primary_offset"
    )

    val animEnabled = animationLevel != AnimationLevel.REDUCED
    val infinite = rememberInfiniteTransition(label = "magic_btn_shimmer")
    val shimmerProgress by infinite.animateFloat(
        initialValue = -0.45f,
        targetValue = 1.45f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = if (animationLevel == AnimationLevel.FULL) 2600 else 3800,
                easing = LinearEasing
            ),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer_prog"
    )
    val glintPulse by infinite.animateFloat(
        initialValue = 0.55f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glint_pulse"
    )

    val outerShape = RoundedCornerShape(cornerRadius)
    val faceShape = RoundedCornerShape((cornerRadius - 1.dp).coerceAtLeast(8.dp))

    Box(
        modifier = modifier
            .height(height)
            .scale(scale)
            .shadow(
                elevation = if (pressed) 5.dp else (10.dp + (glintPulse * 4f).dp),
                shape = outerShape,
                spotColor = glowColor.copy(alpha = if (enabled) 0.72f else 0.25f)
            )
            .clip(outerShape)
            .background(
                if (enabled) bevelColor else bevelColor.copy(alpha = 0.45f)
            )
            .padding(bottom = bottomBevel)
            .clip(faceShape)
            .background(
                Brush.verticalGradient(
                    colors = if (enabled) listOf(topColor, midColor, bottomColor)
                    else listOf(topColor.copy(alpha = 0.4f), bottomColor.copy(alpha = 0.4f))
                )
            )
            .border(
                width = 1.6.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(Color.White.copy(alpha = 0.85f), bevelColor.copy(alpha = 0.45f))
                ),
                shape = faceShape
            )
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = ripple(color = contentColor.copy(alpha = 0.25f)),
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        // Glossy top sheen, sweeping diagonal shimmer beam, and corner diamond ornaments
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val rad = CornerRadius((cornerRadius - 2.dp).toPx().coerceAtLeast(4f))

            // Crisp top specular glass highlight
            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.46f),
                        Color.White.copy(alpha = 0.05f)
                    ),
                    startY = 0f,
                    endY = h * 0.46f
                ),
                topLeft = Offset(3.dp.toPx(), 2.dp.toPx()),
                size = Size((w - 6.dp.toPx()).coerceAtLeast(0f), h * 0.42f),
                cornerRadius = rad
            )

            // Sweeping diagonal light beam
            if (animEnabled && enabled) {
                val cx = w * shimmerProgress
                val beamW = h * 0.95f
                val beamPath = Path().apply {
                    moveTo(cx - beamW * 0.65f, h)
                    lineTo(cx - beamW * 0.10f, 0f)
                    lineTo(cx + beamW * 0.45f, 0f)
                    lineTo(cx - beamW * 0.10f, h)
                    close()
                }
                drawPath(
                    path = beamPath,
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.White.copy(alpha = 0.42f),
                            Color.Transparent
                        ),
                        startX = cx - beamW * 0.65f,
                        endX = cx + beamW * 0.45f
                    )
                )
            }

            // Corner enchanted diamond studs
            val pad = 9.dp.toPx()
            val d = 3.6.dp.toPx()
            val studAlpha = if (animEnabled) (0.55f + glintPulse * 0.35f) else 0.72f
            listOf(
                Offset(pad, h / 2f),
                Offset(w - pad, h / 2f)
            ).forEach { pt ->
                val diamond = Path().apply {
                    moveTo(pt.x, pt.y - d)
                    lineTo(pt.x + d * 0.72f, pt.y)
                    lineTo(pt.x, pt.y + d)
                    lineTo(pt.x - d * 0.72f, pt.y)
                    close()
                }
                drawPath(diamond, color = Color.White.copy(alpha = studAlpha))
                drawPath(diamond, color = bevelColor.copy(alpha = 0.45f), style = Stroke(width = 1f))
            }

            // Tiny corner filigree dots
            val dotR = 1.6.dp.toPx()
            val dotPadX = 15.dp.toPx()
            val dotPadY = 7.dp.toPx()
            listOf(
                Offset(dotPadX, dotPadY),
                Offset(w - dotPadX, dotPadY),
                Offset(dotPadX, h - dotPadY),
                Offset(w - dotPadX, h - dotPadY)
            ).forEach { pt ->
                drawCircle(Color.White.copy(alpha = 0.55f), radius = dotR, center = pt)
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier
                .offset(y = contentOffsetY)
                .padding(contentPadding)
        ) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size((fontSize.value + 8f).dp.coerceIn(18.dp, 28.dp))
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = text,
                fontSize = fontSize,
                fontWeight = FontWeight.Black,
                color = contentColor,
                letterSpacing = 0.8.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Secondary sculpted dark-plum/realm button with animated sweeping gold rim,
 * inner top glass reflection, corner gem pips, and spring press-bounce.
 */
@Composable
fun BlixoraMagicSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    height: Dp = 54.dp,
    fontSize: TextUnit = 15.sp,
    cornerRadius: Dp = 16.dp,
    containerTop: Color = BlixoraPlumCard.copy(alpha = 0.94f),
    containerBottom: Color = BlixoraPlumDark.copy(alpha = 0.97f),
    borderAccent: Color = BlixoraGoldBorder,
    borderHighlight: Color = BlixoraGoldHighlight,
    iconTint: Color = BlixoraGoldBright,
    textColor: Color = Color.White,
    glowColor: Color = BlixoraGoldMain,
    animationLevel: AnimationLevel = AnimationLevel.FULL
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.96f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "magic_secondary_scale"
    )
    val contentOffsetY by animateDpAsState(
        targetValue = if (pressed) 1.5.dp else 0.dp,
        animationSpec = tween(90),
        label = "magic_secondary_offset"
    )

    val animEnabled = animationLevel != AnimationLevel.REDUCED
    val infinite = rememberInfiniteTransition(label = "magic_sec_rim")
    val rimShift by infinite.animateFloat(
        initialValue = -0.35f,
        targetValue = 1.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(if (animationLevel == AnimationLevel.FULL) 3100 else 4400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rim_shift"
    )

    val shape = RoundedCornerShape(cornerRadius)
    val borderBrush = Brush.linearGradient(
        colors = listOf(borderAccent, borderHighlight, borderAccent, borderHighlight, borderAccent),
        start = Offset(if (animEnabled) rimShift * 420f - 180f else 0f, 0f),
        end = Offset(if (animEnabled) rimShift * 420f + 160f else 420f, 90f)
    )

    Box(
        modifier = modifier
            .height(height)
            .scale(scale)
            .shadow(
                elevation = if (pressed) 4.dp else 10.dp,
                shape = shape,
                spotColor = glowColor.copy(alpha = 0.42f)
            )
            .clip(shape)
            .background(Brush.verticalGradient(colors = listOf(containerTop, containerBottom)))
            .border(width = 2.dp, brush = borderBrush, shape = shape)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = borderHighlight.copy(alpha = 0.25f)),
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val rad = CornerRadius((cornerRadius - 2.dp).toPx().coerceAtLeast(4f))

            // Subtle upper glossy glass band
            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.14f),
                        Color.Transparent
                    ),
                    startY = 0f,
                    endY = h * 0.48f
                ),
                topLeft = Offset(3.dp.toPx(), 2.dp.toPx()),
                size = Size((w - 6.dp.toPx()).coerceAtLeast(0f), h * 0.44f),
                cornerRadius = rad
            )

            // Gentle interior shimmer sweep
            if (animEnabled) {
                val cx = w * rimShift
                val bw = h * 0.8f
                drawRect(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            Color.Transparent,
                            borderHighlight.copy(alpha = 0.13f),
                            Color.Transparent
                        ),
                        startX = cx - bw,
                        endX = cx + bw
                    ),
                    size = Size(w, h)
                )
            }

            // Corner micro-gem diamonds
            val pad = 9.dp.toPx()
            val d = 3.2.dp.toPx()
            listOf(
                Offset(pad, h / 2f),
                Offset(w - pad, h / 2f)
            ).forEach { pt ->
                val diamond = Path().apply {
                    moveTo(pt.x, pt.y - d)
                    lineTo(pt.x + d * 0.72f, pt.y)
                    lineTo(pt.x, pt.y + d)
                    lineTo(pt.x - d * 0.72f, pt.y)
                    close()
                }
                drawPath(diamond, color = borderHighlight.copy(alpha = 0.85f))
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier
                .offset(y = contentOffsetY)
                .padding(horizontal = 18.dp)
        ) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size((fontSize.value + 7f).dp.coerceIn(18.dp, 24.dp))
                )
                Spacer(modifier = Modifier.width(10.dp))
            }
            Text(
                text = text,
                fontSize = fontSize,
                fontWeight = FontWeight.ExtraBold,
                color = textColor,
                letterSpacing = 0.6.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Enchanted circular medallion icon button with strict 48dp touch target,
 * pulsing rim glint, glossy top arc, and bouncy spring press state.
 */
@Composable
fun BlixoraMagicIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 48.dp,
    iconSize: Dp = 23.dp,
    iconTint: Color = BlixoraGoldBright,
    containerTop: Color = BlixoraPlumCard.copy(alpha = 0.94f),
    containerBottom: Color = BlixoraPlumDark.copy(alpha = 0.96f),
    borderColors: List<Color> = listOf(BlixoraGoldHighlight, BlixoraGoldBorder, BlixoraGoldDeep),
    glowColor: Color = BlixoraGoldMain,
    animationLevel: AnimationLevel = AnimationLevel.FULL
) {
    val safeSize = size.coerceAtLeast(48.dp)
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.90f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "magic_icon_scale"
    )

    val animEnabled = animationLevel != AnimationLevel.REDUCED
    val infinite = rememberInfiniteTransition(label = "magic_icon_glow")
    val pulse by infinite.animateFloat(
        initialValue = 0.45f,
        targetValue = 0.92f,
        animationSpec = infiniteRepeatable(
            animation = tween(1900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "icon_pulse"
    )

    Box(
        modifier = modifier
            .size(safeSize)
            .scale(scale)
            .shadow(
                elevation = if (pressed) 3.dp else 9.dp,
                shape = CircleShape,
                spotColor = glowColor.copy(alpha = if (animEnabled) pulse * 0.65f else 0.45f)
            )
            .clip(CircleShape)
            .background(Brush.verticalGradient(colors = listOf(containerTop, containerBottom)))
            .border(
                width = 2.dp,
                brush = Brush.linearGradient(colors = borderColors),
                shape = CircleShape
            )
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(bounded = true, color = iconTint.copy(alpha = 0.30f)),
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Glossy top crescent highlight inside the medallion
            drawArc(
                color = Color.White.copy(alpha = 0.24f),
                startAngle = 205f,
                sweepAngle = 130f,
                useCenter = false,
                topLeft = Offset(this.size.width * 0.14f, this.size.height * 0.10f),
                size = Size(this.size.width * 0.72f, this.size.height * 0.56f),
                style = Stroke(width = 2.2.dp.toPx())
            )
            // Tiny star sparkle dot at upper right rim
            if (animEnabled) {
                drawCircle(
                    color = Color.White.copy(alpha = 0.4f + pulse * 0.55f),
                    radius = 2.2.dp.toPx(),
                    center = Offset(this.size.width * 0.78f, this.size.height * 0.22f)
                )
            }
        }
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = iconTint,
            modifier = Modifier.size(iconSize)
        )
    }
}

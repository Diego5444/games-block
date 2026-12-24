package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.model.BlockStyle
import com.example.model.GemType

/**
 * Original Blixora cartoon-styled faceted gem cube.
 * Procedurally rendered with chunky beveled edges, bold color-tinted ink outline,
 * glowing crystal core, soft specular crescent, and a 4-point star glint.
 */
@Composable
fun GemBlock(
    gemType: GemType,
    modifier: Modifier = Modifier,
    isGhost: Boolean = false,
    isClearing: Boolean = false,
    size: Dp = 36.dp,
    blockStyle: BlockStyle = BlockStyle.CARTOON_GEM
) {
    val scale = if (isClearing) {
        val transition = rememberInfiniteTransition(label = "clearing")
        val animScale by transition.animateFloat(
            initialValue = 1f,
            targetValue = 1.24f,
            animationSpec = infiniteRepeatable(
                animation = tween(120, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "clearing_scale"
        )
        animScale
    } else 1f

    Box(
        modifier = modifier
            .size(size)
            .scale(scale)
            .padding(1.2.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            when {
                isGhost -> drawGhostBlock(gemType)
                gemType == GemType.OBSTACLE -> drawStylizedWoodBlock(gemType)
                gemType == GemType.FROZEN -> drawStylizedIceBlock(gemType)
                else -> when (blockStyle) {
                    BlockStyle.CARTOON_GEM -> drawAnimatedGemCube(gemType, isClearing)
                    BlockStyle.FACETED_CRYSTAL -> drawFacetedCrystalCube(gemType, isClearing)
                    BlockStyle.GOLDEN_RUNE -> drawGoldenRuneCube(gemType, isClearing)
                    BlockStyle.STARLIGHT_CANDY -> drawStarlightCandyCube(gemType, isClearing)
                }
            }
        }
    }
}

private fun DrawScope.drawGhostBlock(gemType: GemType) {
    val pad = size.minDimension * 0.04f
    val blockSize = Size(size.width - pad * 2f, size.height - pad * 2f)
    val radius = CornerRadius(size.minDimension * 0.24f, size.minDimension * 0.24f)

    drawRoundRect(
        color = gemType.primaryColor.copy(alpha = 0.28f),
        topLeft = Offset(pad, pad),
        size = blockSize,
        cornerRadius = radius
    )
    drawRoundRect(
        color = gemType.highlightColor.copy(alpha = 0.85f),
        topLeft = Offset(pad, pad),
        size = blockSize,
        cornerRadius = radius,
        style = Stroke(width = (size.minDimension * 0.07f).coerceAtLeast(1.6f))
    )
    // Inner subtle dashed-feel corner glints
    drawRoundRect(
        color = Color.White.copy(alpha = 0.35f),
        topLeft = Offset(size.width * 0.20f, size.height * 0.20f),
        size = Size(size.width * 0.60f, size.height * 0.60f),
        cornerRadius = CornerRadius(size.minDimension * 0.14f, size.minDimension * 0.14f),
        style = Stroke(width = (size.minDimension * 0.035f).coerceAtLeast(1f))
    )
}

private fun DrawScope.drawAnimatedGemCube(gemType: GemType, isClearing: Boolean) {
    val w = size.width
    val h = size.height
    val m = size.minDimension

    val inkOutline = lerp(gemType.shadowColor, Color(0xFF140726), 0.58f)
    val topBevelColor = lerp(gemType.highlightColor, Color.White, 0.30f)
    val leftBevelColor = lerp(gemType.highlightColor, gemType.primaryColor, 0.35f)
    val rightBevelColor = lerp(gemType.primaryColor, gemType.shadowColor, 0.45f)
    val bottomBevelColor = lerp(gemType.shadowColor, Color(0xFF160828), 0.28f)
    val coreGlowCenter = lerp(gemType.highlightColor, Color.White, 0.42f)

    val outerPad = m * 0.035f
    val outerCorner = CornerRadius(m * 0.26f, m * 0.26f)
    val outerSize = Size(w - outerPad * 2f, h - outerPad * 2f)

    // 1. Chunky outer body with base gradient
    drawRoundRect(
        brush = Brush.verticalGradient(
            colors = listOf(topBevelColor, gemType.primaryColor, bottomBevelColor),
            startY = outerPad,
            endY = h - outerPad
        ),
        topLeft = Offset(outerPad, outerPad),
        size = outerSize,
        cornerRadius = outerCorner
    )

    // 2. Sculpted 4-side cushion-cut bevel facets (inset inside rounded contour)
    val bInset = m * 0.08f
    val iInset = m * 0.20f

    // Top lit bevel
    val topFacet = Path().apply {
        moveTo(bInset, bInset)
        lineTo(w - bInset, bInset)
        lineTo(w - iInset, iInset)
        lineTo(iInset, iInset)
        close()
    }
    drawPath(topFacet, color = topBevelColor.copy(alpha = 0.88f))

    // Left bevel
    val leftFacet = Path().apply {
        moveTo(bInset, bInset)
        lineTo(iInset, iInset)
        lineTo(iInset, h - iInset)
        lineTo(bInset, h - bInset)
        close()
    }
    drawPath(leftFacet, color = leftBevelColor.copy(alpha = 0.72f))

    // Right bevel
    val rightFacet = Path().apply {
        moveTo(w - bInset, bInset)
        lineTo(w - bInset, h - bInset)
        lineTo(w - iInset, h - iInset)
        lineTo(w - iInset, iInset)
        close()
    }
    drawPath(rightFacet, color = rightBevelColor.copy(alpha = 0.82f))

    // Bottom deep bevel
    val bottomFacet = Path().apply {
        moveTo(bInset, h - bInset)
        lineTo(iInset, h - iInset)
        lineTo(w - iInset, h - iInset)
        lineTo(w - bInset, h - bInset)
        close()
    }
    drawPath(bottomFacet, color = bottomBevelColor.copy(alpha = 0.90f))

    // 3. Elevated glowing cushion crystal face
    val faceSize = Size(w - iInset * 2f, h - iInset * 2f)
    val faceCorner = CornerRadius(m * 0.16f, m * 0.16f)
    drawRoundRect(
        brush = Brush.radialGradient(
            colors = listOf(
                coreGlowCenter,
                gemType.primaryColor,
                lerp(gemType.primaryColor, gemType.shadowColor, 0.55f)
            ),
            center = Offset(w * 0.42f, h * 0.36f),
            radius = m * 0.48f
        ),
        topLeft = Offset(iInset, iInset),
        size = faceSize,
        cornerRadius = faceCorner
    )

    // 4. Original playful diamond-chevron internal facet sheen
    val innerFacet = Path().apply {
        moveTo(w * 0.50f, h * 0.24f)
        lineTo(w * 0.76f, h * 0.50f)
        lineTo(w * 0.50f, h * 0.76f)
        lineTo(w * 0.24f, h * 0.50f)
        close()
    }
    drawPath(
        path = innerFacet,
        brush = Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.34f),
                Color.White.copy(alpha = 0.04f),
                gemType.highlightColor.copy(alpha = 0.22f)
            ),
            start = Offset(w * 0.25f, h * 0.25f),
            end = Offset(w * 0.75f, h * 0.75f)
        )
    )
    drawPath(
        path = innerFacet,
        color = Color.White.copy(alpha = 0.24f),
        style = Stroke(width = (m * 0.025f).coerceAtLeast(0.8f))
    )

    // 5. Cartoon glossy pill highlight in upper-left corner
    drawRoundRect(
        color = Color.White.copy(alpha = 0.78f),
        topLeft = Offset(w * 0.18f, h * 0.17f),
        size = Size(w * 0.32f, h * 0.12f),
        cornerRadius = CornerRadius(m * 0.08f, m * 0.08f)
    )
    drawCircle(
        color = Color.White.copy(alpha = 0.90f),
        radius = (m * 0.048f).coerceAtLeast(1.2f),
        center = Offset(w * 0.57f, h * 0.225f)
    )

    // 6. Luminous bottom inner bounce rim (makes each color pop brightly)
    drawLine(
        brush = Brush.horizontalGradient(
            listOf(Color.Transparent, gemType.highlightColor.copy(alpha = 0.78f), Color.Transparent)
        ),
        start = Offset(w * 0.22f, h * 0.78f),
        end = Offset(w * 0.78f, h * 0.78f),
        strokeWidth = (m * 0.045f).coerceAtLeast(1.1f),
        cap = StrokeCap.Round
    )

    // 7. Tiny crisp 4-point cartoon sparkle star
    drawFourPointStar(
        center = Offset(w * 0.30f, h * 0.34f),
        outerRadius = m * 0.115f,
        innerRadius = m * 0.032f,
        color = Color.White.copy(alpha = 0.92f)
    )

    // 8. Bold color-matched cartoon ink outline around outer cube
    drawRoundRect(
        color = if (isClearing) Color.White else inkOutline,
        topLeft = Offset(outerPad, outerPad),
        size = outerSize,
        cornerRadius = outerCorner,
        style = Stroke(width = (m * 0.068f).coerceAtLeast(1.6f))
    )

    // Soft bright white highlight ring while clearing
    if (isClearing) {
        drawRoundRect(
            color = Color.White.copy(alpha = 0.65f),
            topLeft = Offset(iInset * 0.65f, iInset * 0.65f),
            size = Size(w - iInset * 1.3f, h - iInset * 1.3f),
            cornerRadius = CornerRadius(m * 0.20f, m * 0.20f),
            style = Stroke(width = (m * 0.05f).coerceAtLeast(1.2f))
        )
    }
}

private fun DrawScope.drawStylizedWoodBlock(gemType: GemType) {
    val w = size.width
    val h = size.height
    val m = size.minDimension
    val pad = m * 0.04f
    val corner = CornerRadius(m * 0.22f, m * 0.22f)
    val ink = Color(0xFF23110A)

    drawRoundRect(
        brush = Brush.verticalGradient(
            listOf(gemType.highlightColor, gemType.primaryColor, gemType.shadowColor)
        ),
        topLeft = Offset(pad, pad),
        size = Size(w - pad * 2f, h - pad * 2f),
        cornerRadius = corner
    )

    // Inner recessed wood plank
    val inset = m * 0.15f
    drawRoundRect(
        brush = Brush.verticalGradient(
            listOf(lerp(gemType.primaryColor, gemType.highlightColor, 0.2f), gemType.shadowColor)
        ),
        topLeft = Offset(inset, inset),
        size = Size(w - inset * 2f, h - inset * 2f),
        cornerRadius = CornerRadius(m * 0.12f, m * 0.12f)
    )

    // Plank seams & playful grain lines
    val strokeW = (m * 0.04f).coerceAtLeast(1f)
    drawLine(ink.copy(alpha = 0.65f), Offset(inset, h * 0.38f), Offset(w - inset, h * 0.38f), strokeW)
    drawLine(ink.copy(alpha = 0.65f), Offset(inset, h * 0.66f), Offset(w - inset, h * 0.66f), strokeW)

    // Subtle brass rivets in corners
    val rivetR = (m * 0.042f).coerceAtLeast(1.1f)
    val rivetOffsets = listOf(
        Offset(m * 0.19f, m * 0.19f),
        Offset(w - m * 0.19f, m * 0.19f),
        Offset(m * 0.19f, h - m * 0.19f),
        Offset(w - m * 0.19f, h - m * 0.19f)
    )
    rivetOffsets.forEach { pos ->
        drawCircle(Color(0xFFFFD966), radius = rivetR, center = pos)
        drawCircle(ink.copy(alpha = 0.55f), radius = rivetR, center = pos, style = Stroke(width = 0.8f))
    }

    drawRoundRect(
        color = ink,
        topLeft = Offset(pad, pad),
        size = Size(w - pad * 2f, h - pad * 2f),
        cornerRadius = corner,
        style = Stroke(width = (m * 0.068f).coerceAtLeast(1.6f))
    )
}

private fun DrawScope.drawStylizedIceBlock(gemType: GemType) {
    val w = size.width
    val h = size.height
    val m = size.minDimension
    val pad = m * 0.04f
    val corner = CornerRadius(m * 0.24f, m * 0.24f)

    drawRoundRect(
        brush = Brush.linearGradient(
            colors = listOf(Color(0xFFEFFFFF), gemType.highlightColor, gemType.primaryColor),
            start = Offset(0f, 0f),
            end = Offset(w, h)
        ),
        topLeft = Offset(pad, pad),
        size = Size(w - pad * 2f, h - pad * 2f),
        cornerRadius = corner
    )

    // Diagonal glassy frost sheen
    val sheen = Path().apply {
        moveTo(w * 0.14f, h * 0.58f)
        lineTo(w * 0.58f, h * 0.14f)
        lineTo(w * 0.78f, h * 0.14f)
        lineTo(w * 0.14f, h * 0.78f)
        close()
    }
    drawPath(sheen, color = Color.White.copy(alpha = 0.45f))

    // Clean vector snowflake emblem in the center
    val cx = w / 2f
    val cy = h / 2f
    val arm = m * 0.22f
    val flakeColor = Color.White.copy(alpha = 0.94f)
    val flakeStroke = (m * 0.055f).coerceAtLeast(1.2f)
    drawLine(flakeColor, Offset(cx - arm, cy), Offset(cx + arm, cy), flakeStroke, StrokeCap.Round)
    drawLine(flakeColor, Offset(cx, cy - arm), Offset(cx, cy + arm), flakeStroke, StrokeCap.Round)
    val d = arm * 0.72f
    drawLine(flakeColor, Offset(cx - d, cy - d), Offset(cx + d, cy + d), flakeStroke * 0.85f, StrokeCap.Round)
    drawLine(flakeColor, Offset(cx + d, cy - d), Offset(cx - d, cy + d), flakeStroke * 0.85f, StrokeCap.Round)
    drawCircle(flakeColor, radius = m * 0.065f, center = Offset(cx, cy))

    drawRoundRect(
        color = Color(0xFF0E6F88),
        topLeft = Offset(pad, pad),
        size = Size(w - pad * 2f, h - pad * 2f),
        cornerRadius = corner,
        style = Stroke(width = (m * 0.065f).coerceAtLeast(1.5f))
    )
}

private fun DrawScope.drawFourPointStar(
    center: Offset,
    outerRadius: Float,
    innerRadius: Float,
    color: Color
) {
    val path = Path().apply {
        moveTo(center.x, center.y - outerRadius)
        quadraticTo(center.x + innerRadius, center.y - innerRadius, center.x + outerRadius, center.y)
        quadraticTo(center.x + innerRadius, center.y + innerRadius, center.x, center.y + outerRadius)
        quadraticTo(center.x - innerRadius, center.y + innerRadius, center.x - outerRadius, center.y)
        quadraticTo(center.x - innerRadius, center.y - innerRadius, center.x, center.y - outerRadius)
        close()
    }
    drawPath(path = path, color = color)
}

private fun DrawScope.drawFacetedCrystalCube(gemType: GemType, isClearing: Boolean) {
    val w = size.width
    val h = size.height
    val m = size.minDimension
    val pad = m * 0.04f
    val corner = CornerRadius(m * 0.14f, m * 0.14f)
    val deep = lerp(gemType.shadowColor, Color(0xFF0A0620), 0.55f)
    val bright = lerp(gemType.highlightColor, Color.White, 0.45f)

    // Sharp prism base
    drawRoundRect(
        brush = Brush.linearGradient(listOf(bright, gemType.primaryColor, deep), Offset(0f, 0f), Offset(w, h)),
        topLeft = Offset(pad, pad),
        size = Size(w - pad * 2f, h - pad * 2f),
        cornerRadius = corner
    )
    val cx = w / 2f
    val cy = h / 2f
    val topTri = Path().apply {
        moveTo(pad, pad); lineTo(w - pad, pad); lineTo(cx, cy); close()
    }
    val leftTri = Path().apply {
        moveTo(pad, pad); lineTo(cx, cy); lineTo(pad, h - pad); close()
    }
    val rightTri = Path().apply {
        moveTo(w - pad, pad); lineTo(w - pad, h - pad); lineTo(cx, cy); close()
    }
    val botTri = Path().apply {
        moveTo(pad, h - pad); lineTo(cx, cy); lineTo(w - pad, h - pad); close()
    }
    drawPath(topTri, Color.White.copy(alpha = 0.34f))
    drawPath(leftTri, gemType.highlightColor.copy(alpha = 0.24f))
    drawPath(rightTri, gemType.shadowColor.copy(alpha = 0.42f))
    drawPath(botTri, deep.copy(alpha = 0.48f))

    // Center diamond prism table
    val d = m * 0.24f
    val prism = Path().apply {
        moveTo(cx, cy - d); lineTo(cx + d, cy); lineTo(cx, cy + d); lineTo(cx - d, cy); close()
    }
    drawPath(prism, Brush.radialGradient(listOf(Color.White.copy(alpha = 0.85f), gemType.highlightColor), Offset(cx, cy - d * 0.2f), d * 1.4f))
    drawPath(prism, Color.White.copy(alpha = 0.72f), style = Stroke(width = (m * 0.03f).coerceAtLeast(1f)))

    drawRoundRect(
        color = if (isClearing) Color.White else lerp(gemType.highlightColor, Color.White, 0.35f),
        topLeft = Offset(pad, pad),
        size = Size(w - pad * 2f, h - pad * 2f),
        cornerRadius = corner,
        style = Stroke(width = (m * 0.055f).coerceAtLeast(1.4f))
    )
}

private fun DrawScope.drawGoldenRuneCube(gemType: GemType, isClearing: Boolean) {
    val w = size.width
    val h = size.height
    val m = size.minDimension
    val pad = m * 0.04f
    val corner = CornerRadius(m * 0.22f, m * 0.22f)
    val darkCore = lerp(gemType.shadowColor, Color(0xFF150A22), 0.50f)

    // Deep gem body with metallic gold frame
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(gemType.primaryColor, darkCore)),
        topLeft = Offset(pad, pad),
        size = Size(w - pad * 2f, h - pad * 2f),
        cornerRadius = corner
    )
    // Inner glowing arcane ring + diamond rune
    val cx = w / 2f
    val cy = h / 2f
    drawCircle(
        color = Color(0xFFFFD86B).copy(alpha = 0.78f),
        radius = m * 0.26f,
        center = Offset(cx, cy),
        style = Stroke(width = (m * 0.048f).coerceAtLeast(1.2f))
    )
    drawFourPointStar(
        center = Offset(cx, cy),
        outerRadius = m * 0.20f,
        innerRadius = m * 0.06f,
        color = Color(0xFFFFF3B8)
    )
    // Corner gold studs
    val r = (m * 0.045f).coerceAtLeast(1.1f)
    listOf(
        Offset(m * 0.19f, m * 0.19f),
        Offset(w - m * 0.19f, m * 0.19f),
        Offset(m * 0.19f, h - m * 0.19f),
        Offset(w - m * 0.19f, h - m * 0.19f)
    ).forEach { pos ->
        drawCircle(Color(0xFFFFE58A), radius = r, center = pos)
    }
    // Thick gold bevel border
    drawRoundRect(
        brush = if (isClearing) {
            Brush.linearGradient(listOf(Color.White, Color.White))
        } else {
            Brush.linearGradient(listOf(Color(0xFFFFF3B8), Color(0xFFE0A422), Color(0xFFFFDA6B)))
        },
        topLeft = Offset(pad, pad),
        size = Size(w - pad * 2f, h - pad * 2f),
        cornerRadius = corner,
        style = Stroke(width = (m * 0.085f).coerceAtLeast(2.0f))
    )
}

private fun DrawScope.drawStarlightCandyCube(gemType: GemType, isClearing: Boolean) {
    val w = size.width
    val h = size.height
    val m = size.minDimension
    val pad = m * 0.04f
    val corner = CornerRadius(m * 0.36f, m * 0.36f)
    val pastelTop = lerp(gemType.highlightColor, Color.White, 0.50f)
    val pastelMid = lerp(gemType.primaryColor, Color.White, 0.15f)
    val deep = lerp(gemType.primaryColor, gemType.shadowColor, 0.45f)

    // Puffy candy-pill base
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(pastelTop, pastelMid, deep)),
        topLeft = Offset(pad, pad),
        size = Size(w - pad * 2f, h - pad * 2f),
        cornerRadius = corner
    )
    // Inner glowing marshmallow core
    drawCircle(
        brush = Brush.radialGradient(
            listOf(Color.White.copy(alpha = 0.72f), gemType.highlightColor.copy(alpha = 0.25f), Color.Transparent),
            center = Offset(w * 0.45f, h * 0.38f),
            radius = m * 0.42f
        ),
        radius = m * 0.42f,
        center = Offset(w * 0.45f, h * 0.38f)
    )
    // Glossy jelly bean arch highlight
    drawRoundRect(
        color = Color.White.copy(alpha = 0.85f),
        topLeft = Offset(w * 0.20f, h * 0.16f),
        size = Size(w * 0.42f, h * 0.16f),
        cornerRadius = CornerRadius(m * 0.12f, m * 0.12f)
    )
    drawCircle(
        color = Color.White.copy(alpha = 0.92f),
        radius = (m * 0.055f).coerceAtLeast(1.2f),
        center = Offset(w * 0.70f, h * 0.24f)
    )
    // Center cute sparkle dot
    drawFourPointStar(
        center = Offset(w * 0.52f, h * 0.58f),
        outerRadius = m * 0.13f,
        innerRadius = m * 0.042f,
        color = Color.White.copy(alpha = 0.90f)
    )
    drawRoundRect(
        color = if (isClearing) Color.White else lerp(gemType.shadowColor, Color(0xFF28123D), 0.38f),
        topLeft = Offset(pad, pad),
        size = Size(w - pad * 2f, h - pad * 2f),
        cornerRadius = corner,
        style = Stroke(width = (m * 0.06f).coerceAtLeast(1.5f))
    )
}

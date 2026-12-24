package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.PowerUpType

/**
 * Custom AI-generated Blixora artwork icons (zero Unicode emojis anywhere in the app).
 */
@Composable
fun PowerUpArtIcon(
    type: PowerUpType,
    modifier: Modifier = Modifier,
    size: Dp = 24.dp,
    alpha: Float = 1f
) {
    Image(
        painter = painterResource(id = type.iconRes),
        contentDescription = type.label,
        contentScale = ContentScale.Fit,
        alpha = alpha,
        modifier = modifier.size(size)
    )
}

@Composable
fun BlixoraCoinIcon(
    modifier: Modifier = Modifier,
    size: Dp = 18.dp
) {
    Image(
        painter = painterResource(id = R.drawable.img_blixora_coin),
        contentDescription = "Moneda Blixora",
        contentScale = ContentScale.Fit,
        modifier = modifier.size(size)
    )
}

@Composable
fun BlixoraFlameIcon(
    modifier: Modifier = Modifier,
    size: Dp = 20.dp
) {
    Image(
        painter = painterResource(id = R.drawable.img_blixora_flame),
        contentDescription = "Racha de combo",
        contentScale = ContentScale.Fit,
        modifier = modifier.size(size)
    )
}

@Composable
fun BlixoraStarIcon(
    modifier: Modifier = Modifier,
    size: Dp = 16.dp,
    colorFilter: ColorFilter? = null,
    alpha: Float = 1f
) {
    Image(
        painter = painterResource(id = R.drawable.img_blixora_star),
        contentDescription = "Estrella",
        contentScale = ContentScale.Fit,
        colorFilter = colorFilter,
        alpha = alpha,
        modifier = modifier.size(size)
    )
}

@Composable
fun BlixoraIceGemIcon(
    modifier: Modifier = Modifier,
    size: Dp = 32.dp
) {
    Image(
        painter = painterResource(id = R.drawable.img_blixora_ice_gem),
        contentDescription = "Bloque de hielo mágico",
        contentScale = ContentScale.Fit,
        modifier = modifier.size(size)
    )
}

@Composable
fun BlixoraTeardropIcon(
    modifier: Modifier = Modifier,
    size: Dp = 20.dp,
    alpha: Float = 1f
) {
    Image(
        painter = painterResource(id = R.drawable.img_blixora_teardrop),
        contentDescription = null,
        contentScale = ContentScale.Fit,
        alpha = alpha,
        modifier = modifier.size(size)
    )
}

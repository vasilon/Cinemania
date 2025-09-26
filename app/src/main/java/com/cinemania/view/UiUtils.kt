package com.cinemania.view

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.InfiniteTransition
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

// Fondo con tema cinematográfico: degradado oscuro con acentos cálidos
@Composable
fun CinematicBackground(modifier: Modifier = Modifier) {
    val colors = listOf(Color(0xFF0B1020), Color(0xFF1B1F3A), Color(0xFF3D2A63))
    Box(modifier = modifier
        .fillMaxSize()
        .background(Brush.verticalGradient(colors)))
}

// Shimmer brush generator
@Composable
fun rememberShimmerBrush(width: Dp = 200.dp, height: Dp = 16.dp): Brush {
    val transition = rememberInfiniteTransition()
    val translateAnim = transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(durationMillis = 1000, easing = FastOutSlowInEasing))
    )
    val baseColor = MaterialTheme.colorScheme.surfaceVariant
    val highlight = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
    return Brush.linearGradient(
        colors = listOf(baseColor, highlight, baseColor),
        start = androidx.compose.ui.geometry.Offset(-width.value * translateAnim.value, -height.value),
        end = androidx.compose.ui.geometry.Offset(width.value * translateAnim.value, height.value),
        tileMode = TileMode.Clamp
    )
}

@Composable
fun ShimmerItem(modifier: Modifier = Modifier, height: Dp = 16.dp, width: Dp = 200.dp, corner: Dp = 6.dp) {
    val brush = rememberShimmerBrush(width = width, height = height)
    Box(modifier = modifier
        .width(width)
        .height(height)
        .clip(RoundedCornerShape(corner))
        .background(brush))
}


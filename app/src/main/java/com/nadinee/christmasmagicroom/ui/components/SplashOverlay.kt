package com.nadinee.christmasmagicroom.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nadinee.christmasmagicroom.R
import com.nadinee.christmasmagicroom.ui.theme.DarkOnSurface
import com.nadinee.christmasmagicroom.ui.theme.DarkOnSurfaceVariant
import com.nadinee.christmasmagicroom.ui.theme.GoldBright
import com.nadinee.christmasmagicroom.ui.theme.GoldGlow
import kotlin.math.PI
import kotlin.math.floor
import kotlin.math.sin

private data class SplashStar(
    val xFrac: Float,
    val yFrac: Float,
    val radiusDp: Float,
    val phase: Float
)

private data class SplashSnow(
    val xFrac: Float,
    val yOffsetFrac: Float,
    val radiusDp: Float,
    val speed: Float,
    val alpha: Float
)

private fun splashSeed(seed: Int): Float {
    val v = sin(seed * 7919.0 + 31337.0) * 184211.0
    return (v - floor(v)).toFloat()
}

@Composable
fun SplashOverlay(
    isLandscape: Boolean,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    var appeared by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        appeared = true
    }

    val contentAlpha by animateFloatAsState(
        targetValue = if (appeared) 1f else 0f,
        animationSpec = tween(700, easing = FastOutSlowInEasing),
        label = "splash-alpha"
    )
    val emblemScale by animateFloatAsState(
        targetValue = if (appeared) 1f else 0.88f,
        animationSpec = tween(850, easing = FastOutSlowInEasing),
        label = "splash-scale"
    )
    val progress by animateFloatAsState(
        targetValue = if (appeared) 1f else 0f,
        animationSpec = tween(2250, easing = FastOutSlowInEasing),
        label = "splash-progress"
    )

    val infinite = rememberInfiniteTransition(label = "splash-ambient")
    val pulse by infinite.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(tween(1900, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "halo-pulse"
    )
    val twinkleTick by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(3400, easing = LinearEasing)),
        label = "star-twinkle"
    )
    val snowTick by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(7800, easing = LinearEasing)),
        label = "splash-snow"
    )

    val stars = remember {
        List(26) { i ->
            SplashStar(
                xFrac = splashSeed(i * 4 + 1),
                yFrac = splashSeed(i * 4 + 2),
                radiusDp = 1.0f + splashSeed(i * 4 + 3) * 1.8f,
                phase = splashSeed(i * 4 + 4) * 6.28f
            )
        }
    }
    val flakes = remember {
        List(28) { i ->
            SplashSnow(
                xFrac = splashSeed(i * 5 + 101),
                yOffsetFrac = splashSeed(i * 5 + 102),
                radiusDp = 1.0f + splashSeed(i * 5 + 103) * 1.4f,
                speed = 0.65f + splashSeed(i * 5 + 104) * 0.6f,
                alpha = 0.25f + splashSeed(i * 5 + 105) * 0.45f
            )
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF100907),
                        Color(0xFF1E130E),
                        Color(0xFF120B08)
                    )
                )
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            )
    ) {
        // Atmospheric stars, snow & warm radial halo
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            if (w <= 1f || h <= 1f) return@Canvas

            val haloCenter = Offset(w * 0.5f, h * if (isLandscape) 0.40f else 0.42f)
            val haloRadius = (minOf(w, h) * 0.46f * pulse).coerceAtLeast(1f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        GoldBright.copy(alpha = 0.28f),
                        GoldGlow.copy(alpha = 0.10f),
                        Color.Transparent
                    ),
                    center = haloCenter,
                    radius = haloRadius
                ),
                radius = haloRadius,
                center = haloCenter
            )

            stars.forEach { star ->
                val tw = 0.35f + 0.65f * ((sin(twinkleTick + star.phase) + 1f) * 0.5f)
                drawCircle(
                    color = GoldBright.copy(alpha = (0.48f * tw).coerceIn(0f, 1f)),
                    radius = star.radiusDp.dp.toPx(),
                    center = Offset(star.xFrac * w, star.yFrac * h)
                )
            }

            flakes.forEach { flake ->
                val yProg = (flake.yOffsetFrac + snowTick * flake.speed) % 1f
                val sway = sin(yProg * 6.28f + flake.xFrac * 10f) * 12f
                drawCircle(
                    color = Color.White.copy(alpha = flake.alpha),
                    radius = flake.radiusDp.dp.toPx(),
                    center = Offset((flake.xFrac * w + sway).coerceIn(0f, w), yProg * h)
                )
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = if (isLandscape) 20.dp else 36.dp)
                .alpha(contentAlpha)
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.scale(emblemScale)
            ) {
                val emblemSize = if (isLandscape) 136.dp else 172.dp
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(emblemSize + 18.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    GoldBright.copy(alpha = 0.24f),
                                    Color.Transparent
                                )
                            )
                        )
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_launcher_art),
                        contentDescription = "Аватар Моси у рождественского фонаря",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(emblemSize)
                            .clip(CircleShape)
                            .border(1.5.dp, GoldBright.copy(alpha = 0.72f), CircleShape)
                    )
                }

                Spacer(modifier = Modifier.height(if (isLandscape) 14.dp else 22.dp))

                Text(
                    text = "Волшебная комната",
                    color = DarkOnSurface,
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = if (isLandscape) 24.sp else 28.sp,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "Вечер у камина с Мосей",
                    color = GoldBright,
                    fontWeight = FontWeight.Medium,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .width(184.dp)
                        .height(3.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF3A2B24))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(progress.coerceIn(0.05f, 1f))
                            .clip(CircleShape)
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(GoldGlow, GoldBright, Color(0xFFFFE59E))
                                )
                            )
                    )
                }

                Text(
                    text = "Зажигаем огни...",
                    color = DarkOnSurfaceVariant,
                    fontSize = 12.sp
                )
            }
        }
    }
}

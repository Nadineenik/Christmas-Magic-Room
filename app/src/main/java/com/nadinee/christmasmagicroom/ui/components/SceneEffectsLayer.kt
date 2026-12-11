package com.nadinee.christmasmagicroom.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.unit.dp
import com.nadinee.christmasmagicroom.model.BulbGroupName
import com.nadinee.christmasmagicroom.model.LightingMode
import com.nadinee.christmasmagicroom.model.MelodyAccentGroup
import com.nadinee.christmasmagicroom.model.SceneLayoutConfig
import com.nadinee.christmasmagicroom.ui.theme.GoldBright
import com.nadinee.christmasmagicroom.ui.theme.RubyBulb
import kotlin.math.PI
import kotlin.math.floor
import kotlin.math.sin

private data class SnowflakeSeed(
    val xFrac: Float,
    val yOffsetFrac: Float,
    val radiusDp: Float,
    val speedFactor: Float,
    val alpha: Float,
    val driftPhase: Float
)

private data class EmberSeed(
    val xFrac: Float,
    val yBaseFrac: Float,
    val speedFactor: Float,
    val phaseOffset: Float
)

private fun seeded(seed: Int): Float {
    val v = sin(seed * 9301.0 + 49297.0) * 233280.0
    return (v - floor(v)).toFloat()
}

@Composable
fun SceneEffectsLayer(
    config: SceneLayoutConfig,
    lightingMode: LightingMode,
    isPlaying: Boolean,
    activeGroup: MelodyAccentGroup?,
    beatIntensity: Float,
    illumination: Float,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "scene-atmosphere")
    val snowTick by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(9000, easing = LinearEasing)),
        label = "snow"
    )
    val emberTick by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(3200, easing = LinearEasing)),
        label = "embers"
    )
    val flickerTick by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            tween(2800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "flicker"
    )

    val snowflakes = remember(config.snowCount) {
        List(config.snowCount) { i ->
            val distant = i % 2 == 0
            SnowflakeSeed(
                xFrac = seeded(i * 5 + 1),
                yOffsetFrac = seeded(i * 5 + 2),
                radiusDp = if (distant) 1.0f + seeded(i * 5 + 3) * 0.9f else 1.5f + seeded(i * 5 + 3) * 1.2f,
                speedFactor = if (distant) 0.7f + seeded(i * 5 + 4) * 0.4f else 1.0f + seeded(i * 5 + 4) * 0.5f,
                alpha = if (distant) 0.35f + seeded(i * 5 + 5) * 0.3f else 0.6f + seeded(i * 5 + 5) * 0.35f,
                driftPhase = seeded(i * 5 + 6) * 6.28f
            )
        }
    }

    val embers = remember(config.emberCount) {
        List(config.emberCount) { i ->
            EmberSeed(
                xFrac = 0.2f + seeded(i * 4 + 101) * 0.6f,
                yBaseFrac = 0.75f + seeded(i * 4 + 102) * 0.2f,
                speedFactor = 0.8f + seeded(i * 4 + 103) * 0.7f,
                phaseOffset = seeded(i * 4 + 104)
            )
        }
    }

    val hearthFactor = (illumination / 0.32f).coerceIn(0f, 1f)
    val candleFactor = ((illumination - 0.18f) / 0.34f).coerceIn(0f, 1f)
    val darknessAlpha = ((1f - illumination) * 0.84f).coerceIn(0f, 0.9f)

    val targetWash = if (lightingMode == LightingMode.FESTIVE) 0.95f else 0.15f
    val dynamicWash by animateFloatAsState(
        targetValue = if (illumination < 0.95f) {
            targetWash * ((illumination - 0.35f) / 0.65f).coerceIn(0f, 1f)
        } else if (isPlaying && activeGroup == MelodyAccentGroup.All) {
            (targetWash + 0.6f * beatIntensity).coerceIn(0f, 1f)
        } else {
            (targetWash + if (isPlaying) beatIntensity * 0.22f else 0f).coerceIn(0f, 1f)
        },
        animationSpec = tween(420),
        label = "festive-wash"
    )

    Box(modifier = modifier.fillMaxSize().clipToBounds()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            if (w <= 1f || h <= 1f) return@Canvas

            // 1. Initial dark room scrim that gradually clears as room illuminates
            if (darknessAlpha > 0.01f) {
                drawRect(
                    color = Color(0xFF0A0605).copy(alpha = darknessAlpha)
                )
            }

            // 2. Window snowfall clipped to windowSnowBox
            val wx = config.windowSnowBox.left * w
            val wy = config.windowSnowBox.top * h
            val ww = config.windowSnowBox.width * w
            val wh = config.windowSnowBox.height * h

            clipRect(left = wx, top = wy, right = wx + ww, bottom = wy + wh) {
                snowflakes.forEach { flake ->
                    val yProg = (flake.yOffsetFrac + snowTick * flake.speedFactor) % 1f
                    val sway = sin(yProg * 6.28f + flake.driftPhase) * 10f
                    val fx = (wx + flake.xFrac * ww + sway).coerceIn(wx, wx + ww)
                    val fy = wy + yProg * wh
                    val edgeFade = when {
                        yProg < 0.12f -> yProg / 0.12f
                        yProg > 0.85f -> (1f - yProg) / 0.15f
                        else -> 1f
                    }
                    drawCircle(
                        color = Color.White.copy(alpha = flake.alpha * edgeFade),
                        radius = flake.radiusDp.dp.toPx(),
                        center = Offset(fx, fy)
                    )
                }
            }

            // 3. Fireplace hearth glow & rising embers
            val hx = (config.hearthGlowBox.left + config.hearthGlowBox.width * 0.5f) * w
            val hy = (config.hearthGlowBox.top + config.hearthGlowBox.height * 0.5f) * h
            val hRadius = (maxOf(config.hearthGlowBox.width * w, config.hearthGlowBox.height * h) * 0.65f).coerceAtLeast(1f)
            val hearthPulse = 0.72f + 0.25f * sin(flickerTick)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFFFFA840).copy(alpha = (0.2f + hearthFactor * 0.42f) * hearthPulse),
                        Color(0xFFE56423).copy(alpha = 0.16f * hearthFactor),
                        Color.Transparent
                    ),
                    center = Offset(hx, hy),
                    radius = hRadius
                ),
                radius = hRadius,
                center = Offset(hx, hy),
                blendMode = BlendMode.Screen
            )

            val ex = config.hearthEmbersBox.left * w
            val ey = config.hearthEmbersBox.top * h
            val ew = config.hearthEmbersBox.width * w
            val eh = config.hearthEmbersBox.height * h
            embers.forEach { ember ->
                val p = (ember.phaseOffset + emberTick * ember.speedFactor) % 1f
                val px = ex + ember.xFrac * ew + p * 8.dp.toPx()
                val py = ey + ember.yBaseFrac * eh - p * 58.dp.toPx()
                val alpha = (1f - p) * (0.35f + hearthFactor * 0.6f)
                drawCircle(
                    color = Color(0xFFFFDF9A).copy(alpha = alpha.coerceIn(0f, 1f)),
                    radius = (1.6f * (1f - p * 0.6f)).dp.toPx(),
                    center = Offset(px, py)
                )
            }

            // 4. Candle flame halos
            if (candleFactor > 0.02f) {
                config.candleHalos.forEachIndexed { idx, halo ->
                    val sway = 0.85f + 0.15f * sin(flickerTick * 1.3f + idx * 1.4f)
                    val cx = halo.x * w
                    val cy = halo.y * h
                    val r = ((config.candleSizeDp.second * 0.75f).dp.toPx() * sway).coerceAtLeast(1f)
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color(0xFFFFF5C8).copy(alpha = 0.85f * candleFactor),
                                GoldBright.copy(alpha = 0.42f * candleFactor),
                                Color.Transparent
                            ),
                            center = Offset(cx, cy),
                            radius = r
                        ),
                        radius = r,
                        center = Offset(cx, cy),
                        blendMode = BlendMode.Screen
                    )
                }
            }

            // 5. Festive golden ambient wash
            if (dynamicWash > 0.01f) {
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            GoldBright.copy(alpha = 0.24f * dynamicWash),
                            Color.Transparent
                        ),
                        center = Offset(w * 0.25f, h * 0.45f),
                        radius = (w * 0.6f).coerceAtLeast(1f)
                    ),
                    blendMode = BlendMode.Screen
                )
            }

            // 6. Interactive garland bulbs synced with music & gradual awakening
            val bulbBaseRadius = (config.bulbSizeDp * 0.5f).dp.toPx()
            config.bulbGroups.forEach { (group, points) ->
                if (illumination >= group.awakeningThreshold) {
                    val isGroupActive = when {
                        !isPlaying -> true
                        activeGroup == MelodyAccentGroup.All -> true
                        activeGroup is MelodyAccentGroup.Zone && activeGroup.group == group -> true
                        else -> false
                    }

                    val intensityScale = when {
                        !isPlaying -> if (lightingMode == LightingMode.FESTIVE) 1.35f else 1.0f
                        isGroupActive -> if (beatIntensity >= 0.6f) 1.45f else 1.15f
                        else -> if (lightingMode == LightingMode.FESTIVE) 0.95f else 0.55f
                    }
                    val alpha = when {
                        !isPlaying -> if (lightingMode == LightingMode.FESTIVE) 1.0f else 0.88f
                        isGroupActive -> 1.0f
                        else -> if (lightingMode == LightingMode.FESTIVE) 0.78f else 0.24f
                    }

                    points.forEachIndexed { idx, point ->
                        val isRuby = (group == BulbGroupName.TREE_TOP ||
                                group == BulbGroupName.TREE_MID ||
                                group == BulbGroupName.TREE_BASE) && idx % 3 == 1
                        val bulbColor = if (isRuby) RubyBulb else GoldBright
                        val twinkle = if (!isPlaying) 0.85f + 0.15f * sin(flickerTick + idx * 0.7f) else 1f
                        val center = Offset(point.x * w, point.y * h)
                        val haloRadius = (bulbBaseRadius * 2.4f * intensityScale * twinkle).coerceAtLeast(1f)

                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = alpha * twinkle),
                                    bulbColor.copy(alpha = alpha * 0.78f * twinkle),
                                    Color.Transparent
                                ),
                                center = center,
                                radius = haloRadius
                            ),
                            radius = haloRadius,
                            center = center,
                            blendMode = BlendMode.Screen
                        )
                    }
                }
            }

            // 7. Evening vignette
            val vignetteAlpha = if (lightingMode == LightingMode.FESTIVE) 0.25f else 0.72f
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color(0xFF100A08).copy(alpha = vignetteAlpha)
                    ),
                    center = Offset(w * 0.5f, h * 0.5f),
                    radius = (maxOf(w, h) * 0.75f).coerceAtLeast(1f)
                )
            )
        }
    }
}

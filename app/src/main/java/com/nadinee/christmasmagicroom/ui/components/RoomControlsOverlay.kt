package com.nadinee.christmasmagicroom.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nadinee.christmasmagicroom.model.LightingMode
import com.nadinee.christmasmagicroom.model.MusicMode
import com.nadinee.christmasmagicroom.model.SceneLayoutConfig
import com.nadinee.christmasmagicroom.model.ScenePresets
import com.nadinee.christmasmagicroom.ui.theme.DarkOnSurface
import com.nadinee.christmasmagicroom.ui.theme.DarkOnSurfaceVariant
import com.nadinee.christmasmagicroom.ui.theme.DarkOnTertiary
import com.nadinee.christmasmagicroom.ui.theme.DarkOutlineVariant
import com.nadinee.christmasmagicroom.ui.theme.DarkSurfaceContainer
import com.nadinee.christmasmagicroom.ui.theme.DarkSurfaceContainerHigh
import com.nadinee.christmasmagicroom.ui.theme.GoldBright
import kotlinx.coroutines.delay

@Composable
fun RoomControlsOverlay(
    config: SceneLayoutConfig,
    isLandscape: Boolean,
    lightingMode: LightingMode,
    isAwakening: Boolean,
    isPlaying: Boolean,
    isMuted: Boolean,
    trackTitle: String,
    musicMode: MusicMode,
    onToggleLighting: () -> Unit,
    onReplayAwakening: () -> Unit,
    onTogglePlay: () -> Unit,
    onToggleMute: () -> Unit,
    onCycleMusicMode: () -> Unit,
    onPrevTrack: () -> Unit,
    onNextTrack: () -> Unit,
    onPickPhoto: () -> Unit,
    onPetMosya: () -> Unit,
    modifier: Modifier = Modifier
) {
    var purrIndex by remember { mutableIntStateOf(0) }
    var showPurr by remember { mutableStateOf(false) }

    LaunchedEffect(purrIndex) {
        if (purrIndex > 0) {
            showPurr = true
            delay(2100)
            showPurr = false
        }
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        // Interactive Mosya Hotspot
        val hotspotX = (config.mosyaHotspotBox.left * maxWidth.value).dp
        val hotspotY = (config.mosyaHotspotBox.top * maxHeight.value).dp
        val hotspotW = (config.mosyaHotspotBox.width * maxWidth.value).dp
        val hotspotH = (config.mosyaHotspotBox.height * maxHeight.value).dp

        Box(
            modifier = Modifier
                .offset(x = hotspotX, y = hotspotY)
                .size(hotspotW, hotspotH)
                .clip(CircleShape)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) {
                    purrIndex++
                    onPetMosya()
                }
        )

        // Floating Purr Toast
        val purrX = ((config.mosyaPurrPoint.x * maxWidth.value) - 72f).coerceAtLeast(12f).dp
        val purrY = ((config.mosyaPurrPoint.y * maxHeight.value) - 34f).coerceAtLeast(64f).dp
        Box(
            modifier = Modifier.offset(x = purrX, y = purrY)
        ) {
            AnimatedVisibility(
                visible = showPurr,
                enter = fadeIn(tween(240)) + slideInVertically(tween(280)) { 18 },
                exit = fadeOut(tween(350))
            ) {
                Surface(
                    shape = CircleShape,
                    color = DarkSurfaceContainer.copy(alpha = 0.92f),
                    border = BorderStroke(1.dp, DarkOutlineVariant),
                    shadowElevation = 6.dp
                ) {
                    val phrase = ScenePresets.PurrPhrases[(purrIndex - 1).coerceAtLeast(0) % ScenePresets.PurrPhrases.size]
                    Text(
                        text = phrase,
                        color = GoldBright,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }
            }
        }

        Column(
            verticalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = if (isLandscape) 24.dp else 16.dp, vertical = 16.dp)
        ) {
            // Top Header
            TopRoomHeader(
                isLandscape = isLandscape,
                lightingMode = lightingMode,
                isAwakening = isAwakening,
                onToggleLighting = onToggleLighting,
                onReplayAwakening = onReplayAwakening,
                onPickPhoto = onPickPhoto
            )

            // Bottom Floating Dock
            BottomMusicDock(
                isLandscape = isLandscape,
                isPlaying = isPlaying,
                isMuted = isMuted,
                trackTitle = trackTitle,
                musicMode = musicMode,
                onTogglePlay = onTogglePlay,
                onToggleMute = onToggleMute,
                onCycleMusicMode = onCycleMusicMode,
                onPrevTrack = onPrevTrack,
                onNextTrack = onNextTrack
            )
        }
    }
}

@Composable
private fun TopRoomHeader(
    isLandscape: Boolean,
    lightingMode: LightingMode,
    isAwakening: Boolean,
    onToggleLighting: () -> Unit,
    onReplayAwakening: () -> Unit,
    onPickPhoto: () -> Unit
) {
    val isFestive = lightingMode == LightingMode.FESTIVE

    Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        Surface(
            shape = CircleShape,
            color = DarkSurfaceContainer.copy(alpha = 0.82f),
            border = BorderStroke(1.dp, DarkOutlineVariant),
            shadowElevation = 6.dp
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(
                    horizontal = 14.dp,
                    vertical = if (isLandscape) 8.dp else 7.dp
                )
            ) {
                FireplaceVectorIcon(modifier = Modifier.size(18.dp), tint = GoldBright)
                if (isLandscape) {
                    Column {
                        Text(
                            text = "Волшебная комната",
                            color = DarkOnSurface,
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp,
                            maxLines = 1
                        )
                        Text(
                            text = if (isAwakening) "Комната постепенно озаряется..." else "Вечер у камина с Мосей",
                            color = DarkOnSurfaceVariant,
                            fontSize = 11.sp,
                            maxLines = 1
                        )
                    }
                } else {
                    Text(
                        text = "Комната Моси",
                        color = DarkOnSurface,
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        maxLines = 1
                    )
                }
            }
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = DarkSurfaceContainer.copy(alpha = 0.82f),
                border = BorderStroke(1.dp, DarkOutlineVariant),
                shadowElevation = 6.dp,
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable(onClick = onPickPhoto)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                ) {
                    PhotoVectorIcon(modifier = Modifier.size(16.dp), tint = GoldBright)
                    if (isLandscape) {
                        Text(
                            text = "Фото фона",
                            color = DarkOnSurface,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            Surface(
                shape = CircleShape,
                color = DarkSurfaceContainer.copy(alpha = 0.82f),
                border = BorderStroke(1.dp, DarkOutlineVariant),
                shadowElevation = 6.dp,
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable(onClick = onReplayAwakening)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                ) {
                    TwilightVectorIcon(modifier = Modifier.size(16.dp), tint = GoldBright)
                    if (isLandscape) {
                        Text(
                            text = "Озарить комнату",
                            color = DarkOnSurface,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            Surface(
                shape = CircleShape,
                color = DarkSurfaceContainer.copy(alpha = 0.82f),
                border = BorderStroke(1.dp, DarkOutlineVariant),
                shadowElevation = 6.dp,
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable(onClick = onToggleLighting)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
                ) {
                    if (isFestive) {
                        SparklesVectorIcon(modifier = Modifier.size(15.dp), tint = GoldBright)
                    } else {
                        MoonVectorIcon(modifier = Modifier.size(15.dp), tint = GoldBright)
                    }
                    Text(
                        text = if (isFestive) "Яркий праздник" else "Спокойный вечер",
                        color = DarkOnSurface,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun BottomMusicDock(
    isLandscape: Boolean,
    isPlaying: Boolean,
    isMuted: Boolean,
    trackTitle: String,
    musicMode: MusicMode,
    onTogglePlay: () -> Unit,
    onToggleMute: () -> Unit,
    onCycleMusicMode: () -> Unit,
    onPrevTrack: () -> Unit,
    onNextTrack: () -> Unit
) {
    val statusText = if (isPlaying) "Гирлянды сияют в такт мелодии" else "Нажмите, чтобы оживить гирлянды"

    if (isLandscape) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.fillMaxWidth()
        ) {
            Surface(
                shape = CircleShape,
                color = DarkSurfaceContainer.copy(alpha = 0.88f),
                border = BorderStroke(1.dp, DarkOutlineVariant),
                shadowElevation = 12.dp
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = GoldBright,
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable(onClick = onTogglePlay)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            if (isPlaying) {
                                PauseVectorIcon(modifier = Modifier.size(16.dp), tint = DarkOnTertiary)
                            } else {
                                PlayVectorIcon(modifier = Modifier.size(16.dp), tint = DarkOnTertiary)
                            }
                            Text(
                                text = if (isPlaying) "Пауза" else "Включить",
                                color = DarkOnTertiary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    EqualizerBars(isPlaying = isPlaying)

                    Column {
                        Text(
                            text = trackTitle,
                            color = DarkOnSurface,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1
                        )
                        Text(
                            text = statusText,
                            color = DarkOnSurfaceVariant,
                            fontSize = 11.sp,
                            maxLines = 1
                        )
                    }

                    CircleIconButton(onClick = onPrevTrack, sizeDp = 36) {
                        SkipVectorIcon(isNext = false, modifier = Modifier.size(16.dp), tint = DarkOnSurface)
                    }
                    CircleIconButton(onClick = onNextTrack, sizeDp = 36) {
                        SkipVectorIcon(isNext = true, modifier = Modifier.size(16.dp), tint = DarkOnSurface)
                    }

                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(24.dp)
                            .background(DarkOutlineVariant)
                    )

                    CircleIconButton(onClick = onToggleMute, sizeDp = 38) {
                        VolumeVectorIcon(isMuted = isMuted, modifier = Modifier.size(18.dp), tint = DarkOnSurface)
                    }

                    Surface(
                        shape = CircleShape,
                        color = DarkSurfaceContainerHigh,
                        border = BorderStroke(1.dp, DarkOutlineVariant),
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable(onClick = onCycleMusicMode)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            SparklesVectorIcon(modifier = Modifier.size(14.dp), tint = GoldBright)
                            Text(
                                text = musicMode.label,
                                color = DarkOnSurface,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }
    } else {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = DarkSurfaceContainer.copy(alpha = 0.88f),
            border = BorderStroke(1.dp, DarkOutlineVariant),
            shadowElevation = 12.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(GoldBright)
                            .clickable(onClick = onTogglePlay)
                    ) {
                        if (isPlaying) {
                            PauseVectorIcon(modifier = Modifier.size(18.dp), tint = DarkOnTertiary)
                        } else {
                            PlayVectorIcon(modifier = Modifier.size(18.dp), tint = DarkOnTertiary)
                        }
                    }

                    EqualizerBars(isPlaying = isPlaying)

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = trackTitle,
                            color = DarkOnSurface,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = statusText,
                            color = DarkOnSurfaceVariant,
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    CircleIconButton(onClick = onNextTrack, sizeDp = 40) {
                        SkipVectorIcon(isNext = true, modifier = Modifier.size(16.dp), tint = DarkOnSurface)
                    }
                    CircleIconButton(onClick = onToggleMute, sizeDp = 42) {
                        VolumeVectorIcon(isMuted = isMuted, modifier = Modifier.size(18.dp), tint = DarkOnSurface)
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(DarkOutlineVariant)
                )

                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Surface(
                        shape = CircleShape,
                        color = DarkSurfaceContainerHigh,
                        border = BorderStroke(1.dp, DarkOutlineVariant),
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable(onClick = onCycleMusicMode)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            SparklesVectorIcon(modifier = Modifier.size(14.dp), tint = GoldBright)
                            Text(
                                text = musicMode.label,
                                color = DarkOnSurface,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }

                    Text(
                        text = "Коснитесь Моси",
                        color = DarkOnSurfaceVariant,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(end = 4.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun CircleIconButton(
    onClick: () -> Unit,
    sizeDp: Int,
    content: @Composable () -> Unit
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(sizeDp.dp)
            .clip(CircleShape)
            .background(DarkSurfaceContainerHigh)
            .border(1.dp, DarkOutlineVariant, CircleShape)
            .clickable(onClick = onClick)
    ) {
        content()
    }
}

@Composable
private fun EqualizerBars(isPlaying: Boolean) {
    val infinite = rememberInfiniteTransition(label = "eq")
    val b1 by infinite.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(420), RepeatMode.Reverse),
        label = "eq1"
    )
    val b2 by infinite.animateFloat(
        initialValue = 0.9f,
        targetValue = 0.35f,
        animationSpec = infiniteRepeatable(tween(340), RepeatMode.Reverse),
        label = "eq2"
    )
    val b3 by infinite.animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(490), RepeatMode.Reverse),
        label = "eq3"
    )

    Row(
        horizontalArrangement = Arrangement.spacedBy(3.dp),
        verticalAlignment = Alignment.Bottom,
        modifier = Modifier.height(16.dp)
    ) {
        listOf(
            if (isPlaying) b1 else 0.45f,
            if (isPlaying) b2 else 0.75f,
            if (isPlaying) b3 else 0.35f
        ).forEach { frac ->
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .height((16f * frac).dp)
                    .clip(CircleShape)
                    .background(GoldBright)
            )
        }
    }
}

@Composable
private fun PlayVectorIcon(modifier: Modifier = Modifier, tint: Color) {
    Canvas(modifier = modifier) {
        val path = Path().apply {
            moveTo(size.width * 0.25f, size.height * 0.15f)
            lineTo(size.width * 0.85f, size.height * 0.50f)
            lineTo(size.width * 0.25f, size.height * 0.85f)
            close()
        }
        drawPath(path, color = tint)
    }
}

@Composable
private fun PauseVectorIcon(modifier: Modifier = Modifier, tint: Color) {
    Canvas(modifier = modifier) {
        val barW = size.width * 0.22f
        val barH = size.height * 0.7f
        val top = size.height * 0.15f
        drawRoundRect(tint, Offset(size.width * 0.22f, top), Size(barW, barH), CornerRadius(3f, 3f))
        drawRoundRect(tint, Offset(size.width * 0.58f, top), Size(barW, barH), CornerRadius(3f, 3f))
    }
}

@Composable
private fun VolumeVectorIcon(isMuted: Boolean, modifier: Modifier = Modifier, tint: Color) {
    Canvas(modifier = modifier) {
        val speaker = Path().apply {
            moveTo(size.width * 0.14f, size.height * 0.38f)
            lineTo(size.width * 0.34f, size.height * 0.38f)
            lineTo(size.width * 0.54f, size.height * 0.18f)
            lineTo(size.width * 0.54f, size.height * 0.82f)
            lineTo(size.width * 0.34f, size.height * 0.62f)
            lineTo(size.width * 0.14f, size.height * 0.62f)
            close()
        }
        drawPath(speaker, color = tint)
        if (isMuted) {
            drawLine(tint, Offset(size.width * 0.66f, size.height * 0.32f), Offset(size.width * 0.90f, size.height * 0.68f), strokeWidth = 3f, cap = StrokeCap.Round)
            drawLine(tint, Offset(size.width * 0.90f, size.height * 0.32f), Offset(size.width * 0.66f, size.height * 0.68f), strokeWidth = 3f, cap = StrokeCap.Round)
        } else {
            drawArc(tint, -45f, 90f, false, topLeft = Offset(size.width * 0.56f, size.height * 0.28f), size = Size(size.width * 0.28f, size.height * 0.44f), style = Stroke(2.5f, cap = StrokeCap.Round))
        }
    }
}

@Composable
private fun SkipVectorIcon(isNext: Boolean, modifier: Modifier = Modifier, tint: Color) {
    Canvas(modifier = modifier) {
        if (isNext) {
            val tri = Path().apply {
                moveTo(size.width * 0.2f, size.height * 0.2f)
                lineTo(size.width * 0.68f, size.height * 0.5f)
                lineTo(size.width * 0.2f, size.height * 0.8f)
                close()
            }
            drawPath(tri, color = tint)
            drawRoundRect(tint, Offset(size.width * 0.72f, size.height * 0.2f), Size(size.width * 0.12f, size.height * 0.6f), CornerRadius(2f, 2f))
        } else {
            val tri = Path().apply {
                moveTo(size.width * 0.8f, size.height * 0.2f)
                lineTo(size.width * 0.32f, size.height * 0.5f)
                lineTo(size.width * 0.8f, size.height * 0.8f)
                close()
            }
            drawPath(tri, color = tint)
            drawRoundRect(tint, Offset(size.width * 0.16f, size.height * 0.2f), Size(size.width * 0.12f, size.height * 0.6f), CornerRadius(2f, 2f))
        }
    }
}

@Composable
private fun FireplaceVectorIcon(modifier: Modifier = Modifier, tint: Color) {
    Canvas(modifier = modifier) {
        drawRoundRect(
            color = tint,
            topLeft = Offset(size.width * 0.12f, size.height * 0.16f),
            size = Size(size.width * 0.76f, size.height * 0.68f),
            cornerRadius = CornerRadius(4f, 4f),
            style = Stroke(width = 2.6f)
        )
        val flame = Path().apply {
            moveTo(size.width * 0.5f, size.height * 0.34f)
            cubicTo(size.width * 0.66f, size.height * 0.50f, size.width * 0.66f, size.height * 0.74f, size.width * 0.5f, size.height * 0.78f)
            cubicTo(size.width * 0.34f, size.height * 0.74f, size.width * 0.34f, size.height * 0.50f, size.width * 0.5f, size.height * 0.34f)
            close()
        }
        drawPath(flame, color = tint)
    }
}

@Composable
private fun MoonVectorIcon(modifier: Modifier = Modifier, tint: Color) {
    Canvas(modifier = modifier) {
        drawCircle(color = tint, radius = size.minDimension * 0.34f, center = Offset(size.width * 0.45f, size.height * 0.5f), style = Stroke(2.4f))
        drawCircle(color = tint, radius = size.minDimension * 0.10f, center = Offset(size.width * 0.78f, size.height * 0.24f))
    }
}

@Composable
private fun SparklesVectorIcon(modifier: Modifier = Modifier, tint: Color) {
    Canvas(modifier = modifier) {
        val star = Path().apply {
            moveTo(size.width * 0.5f, size.height * 0.08f)
            lineTo(size.width * 0.60f, size.height * 0.40f)
            lineTo(size.width * 0.92f, size.height * 0.50f)
            lineTo(size.width * 0.60f, size.height * 0.60f)
            lineTo(size.width * 0.50f, size.height * 0.92f)
            lineTo(size.width * 0.40f, size.height * 0.60f)
            lineTo(size.width * 0.08f, size.height * 0.50f)
            lineTo(size.width * 0.40f, size.height * 0.40f)
            close()
        }
        drawPath(star, color = tint)
    }
}

@Composable
private fun TwilightVectorIcon(modifier: Modifier = Modifier, tint: Color) {
    Canvas(modifier = modifier) {
        drawArc(
            color = tint,
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = true,
            topLeft = Offset(size.width * 0.22f, size.height * 0.32f),
            size = Size(size.width * 0.56f, size.height * 0.56f)
        )
        drawLine(
            color = tint,
            start = Offset(size.width * 0.12f, size.height * 0.72f),
            end = Offset(size.width * 0.88f, size.height * 0.72f),
            strokeWidth = 2.6f,
            cap = StrokeCap.Round
        )
    }
}

@Composable
private fun PhotoVectorIcon(modifier: Modifier = Modifier, tint: Color) {
    Canvas(modifier = modifier) {
        drawRoundRect(
            color = tint,
            topLeft = Offset(size.width * 0.14f, size.height * 0.18f),
            size = Size(size.width * 0.72f, size.height * 0.64f),
            cornerRadius = CornerRadius(4f, 4f),
            style = Stroke(width = 2.4f)
        )
        drawCircle(
            color = tint,
            radius = size.minDimension * 0.08f,
            center = Offset(size.width * 0.34f, size.height * 0.38f)
        )
        val mountains = Path().apply {
            moveTo(size.width * 0.20f, size.height * 0.74f)
            lineTo(size.width * 0.44f, size.height * 0.50f)
            lineTo(size.width * 0.58f, size.height * 0.64f)
            lineTo(size.width * 0.72f, size.height * 0.46f)
            lineTo(size.width * 0.82f, size.height * 0.74f)
            close()
        }
        drawPath(mountains, color = tint)
    }
}

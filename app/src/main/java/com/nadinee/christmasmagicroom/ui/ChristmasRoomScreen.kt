package com.nadinee.christmasmagicroom.ui

import android.content.res.Configuration
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import com.nadinee.christmasmagicroom.audio.ChristmasMusicEngine
import com.nadinee.christmasmagicroom.model.ChristmasCatalog
import com.nadinee.christmasmagicroom.model.LightingMode
import com.nadinee.christmasmagicroom.model.ScenePresets
import com.nadinee.christmasmagicroom.ui.components.RoomArtworkLayer
import com.nadinee.christmasmagicroom.ui.components.RoomControlsOverlay
import com.nadinee.christmasmagicroom.ui.components.SceneEffectsLayer

private const val AWAKENING_DURATION_MS = 5200f

@Composable
fun ChristmasRoomScreen() {
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
    val config = if (isLandscape) ScenePresets.LandscapeConfig else ScenePresets.PortraitConfig

    val musicEngine = remember { ChristmasMusicEngine() }
    DisposableEffect(Unit) {
        onDispose { musicEngine.release() }
    }

    val isPlaying by musicEngine.isPlaying.collectAsState()
    val isMuted by musicEngine.isMuted.collectAsState()
    val trackIndex by musicEngine.trackIndex.collectAsState()
    val musicMode by musicEngine.musicMode.collectAsState()
    val activeGroup by musicEngine.activeGroup.collectAsState()
    val beatIntensity by musicEngine.beatIntensity.collectAsState()

    var lightingMode by remember { mutableStateOf(LightingMode.EVENING) }
    var awakeningCycle by remember { mutableIntStateOf(0) }
    var illumination by remember { mutableFloatStateOf(0f) }

    // Gradual dark-to-light room illumination on start & replay
    LaunchedEffect(awakeningCycle) {
        illumination = 0f
        val startNanos = withFrameNanos { it }
        while (true) {
            val elapsedMs = withFrameNanos { (it - startNanos) / 1_000_000f }
            val raw = (elapsedMs / AWAKENING_DURATION_MS).coerceIn(0f, 1f)
            val eased = if (raw < 0.5f) {
                2f * raw * raw
            } else {
                1f - (-2f * raw + 2f) * (-2f * raw + 2f) / 2f
            }
            illumination = eased
            if (raw >= 1f) break
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        RoomArtworkLayer(
            config = config,
            lightingMode = lightingMode,
            illumination = illumination,
            beatIntensity = beatIntensity,
            isPlaying = isPlaying
        )

        SceneEffectsLayer(
            config = config,
            lightingMode = lightingMode,
            isPlaying = isPlaying,
            activeGroup = activeGroup,
            beatIntensity = beatIntensity,
            illumination = illumination
        )

        RoomControlsOverlay(
            config = config,
            isLandscape = isLandscape,
            lightingMode = lightingMode,
            isAwakening = illumination < 0.98f,
            isPlaying = isPlaying,
            isMuted = isMuted,
            trackTitle = ChristmasCatalog.Tracks[trackIndex].title,
            musicMode = musicMode,
            onToggleLighting = {
                lightingMode = if (lightingMode == LightingMode.EVENING) {
                    LightingMode.FESTIVE
                } else {
                    LightingMode.EVENING
                }
            },
            onReplayAwakening = { awakeningCycle++ },
            onTogglePlay = { musicEngine.togglePlay() },
            onToggleMute = { musicEngine.toggleMute() },
            onCycleMusicMode = { musicEngine.cycleMusicMode() },
            onPrevTrack = { musicEngine.prevTrack() },
            onNextTrack = { musicEngine.nextTrack() },
            onPetMosya = { musicEngine.playPurrChime() }
        )
    }
}

package com.nadinee.christmasmagicroom.ui

import android.content.res.Configuration
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import com.nadinee.christmasmagicroom.audio.ChristmasMusicEngine
import com.nadinee.christmasmagicroom.model.ChristmasCatalog
import com.nadinee.christmasmagicroom.model.LightingMode
import com.nadinee.christmasmagicroom.model.ScenePresets
import com.nadinee.christmasmagicroom.ui.components.RoomArtworkLayer
import com.nadinee.christmasmagicroom.ui.components.RoomControlsOverlay
import com.nadinee.christmasmagicroom.ui.components.SceneEffectsLayer
import com.nadinee.christmasmagicroom.ui.components.SplashOverlay
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

private const val AWAKENING_DURATION_MS = 5200f
private const val SPLASH_DURATION_MS = 2350L

@Composable
fun ChristmasRoomScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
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

    var showSplash by remember { mutableStateOf(true) }
    var awakeningStarted by remember { mutableStateOf(false) }
    var lightingMode by remember { mutableStateOf(LightingMode.EVENING) }
    var awakeningCycle by remember { mutableIntStateOf(0) }
    var illumination by remember { mutableFloatStateOf(0f) }
    var customPhotoVersion by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        delay(SPLASH_DURATION_MS)
        showSplash = false
        awakeningStarted = true
    }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                withContext(Dispatchers.IO) {
                    runCatching {
                        val dest = File(context.filesDir, config.customFileName)
                        context.contentResolver.openInputStream(uri)?.use { input ->
                            dest.outputStream().use { output ->
                                input.copyTo(output)
                            }
                        }
                    }
                }
                customPhotoVersion++
            }
        }
    }

    // Gradual dark-to-light room illumination after splash finishes & when replayed
    LaunchedEffect(awakeningStarted, awakeningCycle) {
        if (!awakeningStarted) {
            illumination = 0f
            return@LaunchedEffect
        }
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
            isLandscape = isLandscape,
            lightingMode = lightingMode,
            illumination = illumination,
            beatIntensity = beatIntensity,
            isPlaying = isPlaying,
            customPhotoVersion = customPhotoVersion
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
            onReplayAwakening = {
                awakeningStarted = true
                awakeningCycle++
            },
            onTogglePlay = { musicEngine.togglePlay() },
            onToggleMute = { musicEngine.toggleMute() },
            onCycleMusicMode = { musicEngine.cycleMusicMode() },
            onPrevTrack = { musicEngine.prevTrack() },
            onNextTrack = { musicEngine.nextTrack() },
            onPickPhoto = { photoPicker.launch("image/*") },
            onPetMosya = { musicEngine.playPurrChime() }
        )

        AnimatedVisibility(
            visible = showSplash,
            exit = fadeOut(animationSpec = tween(650))
        ) {
            SplashOverlay(
                isLandscape = isLandscape,
                onDismiss = {
                    showSplash = false
                    awakeningStarted = true
                }
            )
        }
    }
}

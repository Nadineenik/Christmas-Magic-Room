package com.nadinee.christmasmagicroom.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import com.nadinee.christmasmagicroom.model.ChristmasCatalog
import com.nadinee.christmasmagicroom.model.ChristmasTrack
import com.nadinee.christmasmagicroom.model.MelodyAccentGroup
import com.nadinee.christmasmagicroom.model.MelodyNote
import com.nadinee.christmasmagicroom.model.MusicMode
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.min
import kotlin.math.sin

class ChristmasMusicEngine {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var playbackJob: Job? = null

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    private val _isMuted = MutableStateFlow(false)
    val isMuted: StateFlow<Boolean> = _isMuted.asStateFlow()

    private val _trackIndex = MutableStateFlow(0)
    val trackIndex: StateFlow<Int> = _trackIndex.asStateFlow()

    private val _musicMode = MutableStateFlow(MusicMode.CLASSIC)
    val musicMode: StateFlow<MusicMode> = _musicMode.asStateFlow()

    private val _activeGroup = MutableStateFlow<MelodyAccentGroup?>(null)
    val activeGroup: StateFlow<MelodyAccentGroup?> = _activeGroup.asStateFlow()

    private val _beatIntensity = MutableStateFlow(0f)
    val beatIntensity: StateFlow<Float> = _beatIntensity.asStateFlow()

    val currentTrack: ChristmasTrack
        get() = ChristmasCatalog.Tracks[_trackIndex.value]

    fun togglePlay() {
        if (_isPlaying.value) {
            stop()
        } else {
            start()
        }
    }

    fun start() {
        playbackJob?.cancel()
        _isPlaying.value = true
        playbackJob = scope.launch {
            var stepIndex = 0
            while (isActive && _isPlaying.value) {
                val track = ChristmasCatalog.Tracks[_trackIndex.value]
                if (stepIndex >= track.notes.size) stepIndex = 0
                val note = track.notes[stepIndex]
                val mode = _musicMode.value
                val durationMs = (note.beats * mode.beatMs).toLong().coerceAtLeast(80L)

                _activeGroup.value = note.group
                _beatIntensity.value = note.intensity

                if (!_isMuted.value) {
                    playSynthesizedNote(note, durationMs, mode)
                } else {
                    delay(durationMs)
                }

                stepIndex = (stepIndex + 1) % track.notes.size
            }
        }
    }

    fun stop() {
        _isPlaying.value = false
        playbackJob?.cancel()
        playbackJob = null
        _activeGroup.value = null
        _beatIntensity.value = 0f
    }

    fun toggleMute() {
        _isMuted.value = !_isMuted.value
    }

    fun cycleMusicMode() {
        val all = MusicMode.entries
        _musicMode.value = all[(_musicMode.value.ordinal + 1) % all.size]
    }

    fun nextTrack() = switchTrack(1)
    fun prevTrack() = switchTrack(-1)

    private fun switchTrack(delta: Int) {
        val total = ChristmasCatalog.Tracks.size
        _trackIndex.value = (_trackIndex.value + delta + total) % total
        if (_isPlaying.value) {
            start()
        }
    }

    fun playPurrChime() {
        if (_isMuted.value) return
        scope.launch {
            val sampleRate = 22050
            val durationSec = 0.42f
            val totalSamples = (sampleRate * durationSec).toInt()
            val pcm = ShortArray(totalSamples)
            for (i in 0 until totalSamples) {
                val t = i.toFloat() / sampleRate
                val freq = 112f - 28f * (t / durationSec)
                val env = min(t / 0.06f, 1f) * (1f - t / durationSec)
                val sample = sin(2.0 * PI * freq * t) * 0.16 * env
                pcm[i] = (sample * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
            }
            writePcmBuffer(sampleRate, pcm)
        }
    }

    private suspend fun playSynthesizedNote(note: MelodyNote, durationMs: Long, mode: MusicMode) {
        val sampleRate = 22050
        val durationSec = durationMs / 1000f
        val totalSamples = (sampleRate * durationSec).toInt().coerceAtLeast(1)
        val pcm = ShortArray(totalSamples)
        val attackSamples = (sampleRate * 0.025f).coerceAtLeast(1f)
        val amp = 0.22 + note.intensity * 0.14

        for (i in 0 until totalSamples) {
            val t = i.toFloat() / sampleRate
            val progress = i.toFloat() / totalSamples
            val attack = min(i / attackSamples, 1f)
            val decay = (1f - progress * 0.88f).coerceAtLeast(0.05f)
            val env = attack * decay

            val phase = (t * note.freqHz) % 1f
            val triangle = 1f - 4f * abs(phase - 0.5f)
            val lead = if (mode == MusicMode.GENTLE) sin(2.0 * PI * note.freqHz * t) else triangle.toDouble()

            var mixed = lead * amp * env
            if (note.bassFreqHz != null) {
                mixed += sin(2.0 * PI * note.bassFreqHz * t) * 0.14 * env
            }
            if (mode == MusicMode.WALTZ || note.intensity >= 0.85f) {
                mixed += sin(2.0 * PI * (note.freqHz * 2f) * t) * 0.08 * env * (1f - progress)
            }

            pcm[i] = (mixed * Short.MAX_VALUE)
                .toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                .toShort()
        }

        writePcmBuffer(sampleRate, pcm)
    }

    private fun writePcmBuffer(sampleRate: Int, pcm: ShortArray) {
        val minBuf = AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        )
        val bufferBytes = maxOf(minBuf, pcm.size * 2)
        val track = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(sampleRate)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
            )
            .setBufferSizeInBytes(bufferBytes)
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()

        try {
            track.write(pcm, 0, pcm.size)
            track.play()
            val playMs = (pcm.size * 1000L) / sampleRate
            Thread.sleep(playMs)
        } catch (_: Throwable) {
            // Safe ignore if interrupted
        } finally {
            runCatching { track.stop() }
            runCatching { track.release() }
        }
    }

    fun release() {
        stop()
        scope.cancel()
    }
}

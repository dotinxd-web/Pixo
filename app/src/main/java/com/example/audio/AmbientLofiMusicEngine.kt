package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

enum class LofiTrack(
    val id: String,
    val title: String,
    val subtitle: String,
    val bpmNoteSeconds: Double,
    val chordProgressionHz: List<List<Double>>
) {
    FAIRY_FOUNTAIN(
        id = "fairy_fountain",
        title = "Fuente Estelar",
        subtitle = "Arpas suaves estilo fuente de hada · Lo-fi cálido",
        bpmNoteSeconds = 0.24,
        // Original serene cascading harp chords inspired by tranquil fantasy fairy fountains
        chordProgressionHz = listOf(
            listOf(293.66, 369.99, 440.00, 554.37, 659.25, 554.37, 440.00, 369.99), // Dmaj9
            listOf(246.94, 293.66, 369.99, 440.00, 554.37, 440.00, 369.99, 293.66), // Bm9
            listOf(196.00, 246.94, 293.66, 369.99, 493.88, 369.99, 293.66, 246.94), // Gmaj7
            listOf(220.00, 293.66, 329.63, 392.00, 493.88, 392.00, 329.63, 293.66)  // A13sus4
        )
    ),
    PIXEL_RAIN(
        id = "pixel_rain",
        title = "Lluvia de Píxeles",
        subtitle = "Acordes Rhodes suaves · Lluvia lo-fi sutil",
        bpmNoteSeconds = 0.30,
        chordProgressionHz = listOf(
            listOf(261.63, 329.63, 392.00, 493.88, 587.33, 493.88, 392.00, 329.63), // Cmaj9
            listOf(220.00, 261.63, 329.63, 392.00, 493.88, 392.00, 329.63, 261.63), // Am9
            listOf(174.61, 220.00, 261.63, 329.63, 440.00, 329.63, 261.63, 220.00), // Fmaj7
            listOf(196.00, 246.94, 293.66, 329.63, 392.00, 329.63, 293.66, 246.94)  // G6
        )
    ),
    NOCTURNE_GLADE(
        id = "nocturne_glade",
        title = "Claro de Hada",
        subtitle = "Celesta nocturna · Susurro ambiental",
        bpmNoteSeconds = 0.32,
        chordProgressionHz = listOf(
            listOf(174.61, 220.00, 261.63, 329.63, 392.00, 523.25, 392.00, 329.63), // Fmaj9
            listOf(146.83, 220.00, 261.63, 329.63, 349.23, 440.00, 349.23, 329.63), // Dm9
            listOf(233.08, 293.66, 349.23, 440.00, 523.25, 440.00, 349.23, 293.66), // Bbmaj9
            listOf(261.63, 293.66, 349.23, 392.00, 466.16, 392.00, 349.23, 293.66)  // C9sus4
        )
    );

    companion object {
        fun fromId(id: String?): LofiTrack =
            entries.firstOrNull { it.id == id } ?: FAIRY_FOUNTAIN
    }
}

data class MusicState(
    val isEnabled: Boolean = true,
    val volume: Float = 0.55f,
    val currentTrack: LofiTrack = LofiTrack.FAIRY_FOUNTAIN,
    val isDucked: Boolean = false
)

/**
 * Generates original, serene, royalty-free lo-fi + harp/celesta ambient music
 * inspired by peaceful fantasy fountain arpeggios completely on-device via AudioTrack.
 */
class AmbientLofiMusicEngine(
    context: Context,
    private val scope: CoroutineScope
) {
    private val prefs = context.getSharedPreferences("pixo_prefs", Context.MODE_PRIVATE)

    private val _state = MutableStateFlow(
        MusicState(
            isEnabled = prefs.getBoolean(KEY_MUSIC_ENABLED, true),
            volume = prefs.getFloat(KEY_MUSIC_VOLUME, 0.52f).coerceIn(0f, 1f),
            currentTrack = LofiTrack.fromId(prefs.getString(KEY_MUSIC_TRACK, LofiTrack.FAIRY_FOUNTAIN.id))
        )
    )
    val state: StateFlow<MusicState> = _state.asStateFlow()

    private var playJob: Job? = null
    @Volatile private var currentGain = 0f

    fun startIfEnabled() {
        if (_state.value.isEnabled) {
            ensurePlaying()
        }
    }

    fun setEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_MUSIC_ENABLED, enabled).apply()
        _state.update { it.copy(isEnabled = enabled) }
        if (enabled) ensurePlaying() else stopPlayback()
    }

    fun toggle() {
        setEnabled(!_state.value.isEnabled)
    }

    fun selectTrack(track: LofiTrack) {
        prefs.edit().putString(KEY_MUSIC_TRACK, track.id).apply()
        _state.update { it.copy(currentTrack = track) }
        if (_state.value.isEnabled) {
            stopPlayback()
            ensurePlaying()
        }
    }

    fun nextTrack() {
        val list = LofiTrack.entries
        val nextIdx = (list.indexOf(_state.value.currentTrack) + 1) % list.size
        selectTrack(list[nextIdx])
    }

    fun setVolume(volume: Float) {
        val clamped = volume.coerceIn(0f, 1f)
        prefs.edit().putFloat(KEY_MUSIC_VOLUME, clamped).apply()
        _state.update { it.copy(volume = clamped) }
    }

    fun setDucked(ducked: Boolean) {
        _state.update { it.copy(isDucked = ducked) }
    }

    private fun ensurePlaying() {
        if (playJob?.isActive == true) return
        val track = _state.value.currentTrack
        playJob = scope.launch(Dispatchers.Default) {
            runSynthLoop(track)
        }
    }

    private fun stopPlayback() {
        playJob?.cancel()
        playJob = null
        currentGain = 0f
    }

    fun release() {
        stopPlayback()
    }

    private suspend fun runSynthLoop(track: LofiTrack) {
        val sampleRate = 22050
        val minBuf = AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(2048)

        val audioTrack = try {
            AudioTrack.Builder()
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
                .setBufferSizeInBytes(minBuf * 2)
                .setTransferMode(AudioTrack.MODE_STREAM)
                .build()
        } catch (_: Exception) {
            return
        }

        val chunkSize = 1024
        val pcmBuffer = ShortArray(chunkSize)
        val delaySamples = (sampleRate * 0.36).toInt()
        val delayLine = FloatArray(delaySamples)
        var delayIdx = 0

        val noteLenSamples = (sampleRate * track.bpmNoteSeconds).toInt().coerceAtLeast(256)
        val chordLenNotes = 16 // 2 cascading harp sweeps per chord
        var globalSample = 0L
        var lastFilter = 0f

        try {
            audioTrack.play()
            while (scope.isActive && _state.value.isEnabled) {
                val st = _state.value
                val targetGain = if (st.isDucked) st.volume * 0.22f else st.volume
                val chords = st.currentTrack.chordProgressionHz

                for (i in 0 until chunkSize) {
                    // Smooth gain ramp to prevent clicks when toggling/ducking
                    currentGain += (targetGain - currentGain) * 0.0012f

                    val t = globalSample.toDouble() / sampleRate
                    val noteIndexTotal = (globalSample / noteLenSamples).toInt()
                    val notePos = (globalSample % noteLenSamples).toDouble() / sampleRate

                    val chordIdx = (noteIndexTotal / chordLenNotes) % chords.size
                    val arpNotes = chords[chordIdx]
                    val arpStep = noteIndexTotal % arpNotes.size
                    val freq = arpNotes[arpStep]

                    // Gentle lo-fi tape pitch drift
                    val wobble = 1.0 + sin(2.0 * PI * 0.42 * t) * 0.0018

                    // 1) Glassy fairy-fountain harp / celesta pluck
                    val pluckAttack = (1.0 - exp(-notePos * 160.0))
                    val pluckDecay = exp(-notePos * 3.1)
                    val pluckEnv = pluckAttack * pluckDecay
                    val harp = (
                        sin(2.0 * PI * freq * wobble * notePos) * 0.68 +
                            sin(2.0 * PI * freq * 2.0 * wobble * notePos) * 0.22 * exp(-notePos * 6.5) +
                            sin(2.0 * PI * freq * 3.0 * wobble * notePos) * 0.07 * exp(-notePos * 11.0)
                        ) * pluckEnv * 0.42

                    // 2) Warm breathing Rhodes-like ambient pad (root + fifth + maj7 shimmer)
                    val root = arpNotes[0] * 0.5
                    val fifth = arpNotes[2] * 0.5
                    val padLfo = 0.72 + 0.28 * sin(2.0 * PI * 0.14 * t)
                    val pad = (
                        sin(2.0 * PI * root * wobble * t) * 0.50 +
                            sin(2.0 * PI * fifth * wobble * t) * 0.26 +
                            sin(2.0 * PI * root * 2.0 * t) * 0.14
                        ) * padLfo * 0.22

                    // 3) Occasional delicate high sparkle twinkle (music-box overtone)
                    val sparkleStep = (noteIndexTotal % 4 == 0)
                    val sparkle = if (sparkleStep) {
                        sin(2.0 * PI * freq * 2.0 * notePos) * exp(-notePos * 9.0) * 0.10
                    } else 0.0

                    // 4) Whisper-soft lo-fi tape warmth / rain bed
                    val noise = (Random.nextFloat() * 2f - 1f) * if (st.currentTrack == LofiTrack.PIXEL_RAIN) 0.018f else 0.008f
                    val crackle = if (Random.nextInt(3200) == 0) (Random.nextFloat() * 0.04f) else 0f

                    // Sum dry signal and feed lush fountain echo delay
                    val dry = (harp + pad + sparkle).toFloat() + noise + crackle
                    val delayed = delayLine[delayIdx]
                    val mixed = dry + delayed * 0.44f
                    delayLine[delayIdx] = (dry + delayed * 0.36f)
                    delayIdx = (delayIdx + 1) % delaySamples

                    // Soft one-pole low-pass filter for cozy lo-fi mellowness
                    lastFilter += (mixed - lastFilter) * 0.24f
                    val out = (lastFilter * currentGain * 0.85f).coerceIn(-0.92f, 0.92f)
                    pcmBuffer[i] = (out * Short.MAX_VALUE).toInt().toShort()
                    globalSample++
                }

                audioTrack.write(pcmBuffer, 0, chunkSize)
            }
        } catch (_: Exception) {
            // Safe exit on cancellation or device audio focus changes
        } finally {
            try {
                audioTrack.pause()
                audioTrack.flush()
                audioTrack.release()
            } catch (_: Exception) {
            }
        }
    }

    companion object {
        private const val KEY_MUSIC_ENABLED = "ambient_lofi_enabled"
        private const val KEY_MUSIC_VOLUME = "ambient_lofi_volume"
        private const val KEY_MUSIC_TRACK = "ambient_lofi_track"
    }
}

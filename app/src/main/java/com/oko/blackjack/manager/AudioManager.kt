package com.oko.blackjack.manager

import android.content.Context
import android.content.SharedPreferences
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.*

/**
 * Generuje ambient hudbu přímo v kódu (C major 7th chord, 12s loop).
 * Přesný port iOS AudioManager.
 */
class AudioManager private constructor(private val prefs: SharedPreferences) {

    companion object {
        @Volatile private var instance: AudioManager? = null
        fun getInstance(context: Context): AudioManager {
            return instance ?: synchronized(this) {
                instance ?: AudioManager(
                    context.applicationContext.getSharedPreferences("audio", Context.MODE_PRIVATE)
                ).also { instance = it }
            }
        }
    }

    private val _isMusicEnabled = MutableStateFlow(true)
    val isMusicEnabled = _isMusicEnabled.asStateFlow()

    private var audioTrack: AudioTrack? = null
    private var buffer: ShortArray? = null

    init {
        _isMusicEnabled.value = prefs.getBoolean("musicEnabled", true)
        buffer = buildBuffer()
        if (_isMusicEnabled.value) startMusic()
    }

    fun toggleMusic() {
        val newVal = !_isMusicEnabled.value
        _isMusicEnabled.value = newVal
        prefs.edit().putBoolean("musicEnabled", newVal).apply()
        if (newVal) startMusic() else stopMusic()
    }

    fun handleForeground() {
        if (_isMusicEnabled.value) startMusic()
    }

    fun handleBackground() {
        stopMusic()
    }

    private fun startMusic() {
        val buf = buffer ?: return
        if (audioTrack?.playState == AudioTrack.PLAYSTATE_PLAYING) return

        val sr = 44100
        val track = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_GAME)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(sr)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_STEREO)
                    .build()
            )
            .setBufferSizeInBytes(buf.size * 2)
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()

        track.write(buf, 0, buf.size)
        track.setLoopPoints(0, buf.size / 2, -1) // stereo: frames = samples/2
        track.setVolume(0.28f)
        track.play()
        audioTrack = track
    }

    private fun stopMusic() {
        audioTrack?.pause()
        audioTrack?.release()
        audioTrack = null
    }

    private fun buildBuffer(): ShortArray {
        val sr = 44100
        val duration = 12.0
        val frames = (sr * duration).toInt()

        val voices = listOf(
            130.81 to 0.09, // C3
            164.81 to 0.06, // E3
            196.00 to 0.07, // G3
            261.63 to 0.09, // C4
            329.63 to 0.07, // E4
            392.00 to 0.07, // G4
            493.88 to 0.05, // B4
        )

        // Stereo interleaved
        val buf = ShortArray(frames * 2)

        for (n in 0 until frames) {
            val t = n.toDouble() / sr
            val env = 0.45 + 0.55 * (0.5 + 0.5 * sin(2 * PI * t / duration - PI / 2)).pow(1.5)

            var s = 0.0
            for ((i, v) in voices.withIndex()) {
                val chorus = 1.0 + 0.0007 * sin(2 * PI * 0.17 * t * (i + 1))
                val vibrato = 1.0 + 0.0009 * sin(2 * PI * 5.1 * t + i)
                s += v.second * sin(2 * PI * v.first * chorus * vibrato * t)
            }

            val left = (s * env * 0.85 * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
            val rightMul = 1.0 + 0.025 * sin(2 * PI * 0.07 * t)
            val right = (s * env * 0.85 * rightMul * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()

            buf[n * 2] = left
            buf[n * 2 + 1] = right
        }

        return buf
    }
}

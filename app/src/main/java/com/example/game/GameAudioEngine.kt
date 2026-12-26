package com.example.game

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.SoundPool
import java.io.ByteArrayOutputStream
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

enum class GameSfx(val minIntervalMs: Long, val volume: Float) {
    UI_CLICK(45L, 0.42f),
    BUILD(70L, 0.55f),
    UPGRADE(80L, 0.58f),
    SHOOT_POP(85L, 0.24f),
    SHOOT_ZAP(95L, 0.26f),
    SHOOT_BOOM(110L, 0.34f),
    HIT_CRIT(110L, 0.28f),
    MONSTER_KO(95L, 0.30f),
    COIN(110L, 0.25f),
    WAVE_START(250L, 0.55f),
    BOSS_WARN(400L, 0.65f),
    CORE_HIT(180L, 0.60f),
    GACHA_WISH(250L, 0.68f)
}

/**
 * Self-contained synthesized Audio Engine (zero external MP3/OGG assets required).
 * - Sunny garden marimba/harp looping BGM via AudioTrack MODE_STATIC.
 * - Low-latency polyphonic SFX via SoundPool backed by cached PCM WAV files.
 */
class GameAudioEngine(context: Context) {
    private val appContext = context.applicationContext
    private val sampleRate = 22050

    private var soundPool: SoundPool? = null
    private val sfxIds = ConcurrentHashMap<GameSfx, Int>()
    private val lastPlayed = ConcurrentHashMap<GameSfx, Long>()

    private var bgmTrack: AudioTrack? = null
    @Volatile private var bgmEnabled = true
    @Volatile private var sfxEnabled = true
    @Volatile private var isForeground = true
    @Volatile private var released = false

    init {
        Thread({
            initSoundPool()
            initBgm()
        }, "CarrotGuardAudioInit").apply { isDaemon = true }.start()
    }

    fun isBgmEnabled(): Boolean = bgmEnabled
    fun isSfxEnabled(): Boolean = sfxEnabled

    fun setBgmEnabled(enabled: Boolean) {
        bgmEnabled = enabled
        updateBgmPlayback()
    }

    fun setSfxEnabled(enabled: Boolean) {
        sfxEnabled = enabled
    }

    fun onAppResume() {
        isForeground = true
        updateBgmPlayback()
    }

    fun onAppPause() {
        isForeground = false
        updateBgmPlayback()
    }

    private fun updateBgmPlayback() {
        val track = bgmTrack ?: return
        try {
            if (bgmEnabled && isForeground && !released) {
                if (track.playState != AudioTrack.PLAYSTATE_PLAYING) {
                    track.play()
                }
            } else {
                if (track.playState == AudioTrack.PLAYSTATE_PLAYING) {
                    track.pause()
                }
            }
        } catch (_: IllegalStateException) {
            // Ignore race during release
        }
    }

    fun play(sfx: GameSfx) {
        if (!sfxEnabled || released) return
        val now = android.os.SystemClock.uptimeMillis()
        val prev = lastPlayed[sfx] ?: 0L
        if (now - prev < sfx.minIntervalMs) return
        lastPlayed[sfx] = now
        val id = sfxIds[sfx] ?: return
        val pool = soundPool ?: return
        val pitch = when (sfx) {
            GameSfx.SHOOT_POP, GameSfx.MONSTER_KO -> 0.94f + Random.nextFloat() * 0.14f
            GameSfx.UI_CLICK -> 0.97f + Random.nextFloat() * 0.08f
            else -> 1.0f
        }
        try {
            pool.play(id, sfx.volume, sfx.volume, 1, 0, pitch)
        } catch (_: Throwable) {
            // Safe no-op on audio focus/hardware quirks
        }
    }

    fun release() {
        released = true
        try {
            bgmTrack?.stop()
            bgmTrack?.release()
        } catch (_: Throwable) {
        }
        bgmTrack = null
        try {
            soundPool?.release()
        } catch (_: Throwable) {
        }
        soundPool = null
    }

    private fun initSoundPool() {
        if (released) return
        val attrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
        val pool = SoundPool.Builder()
            .setMaxStreams(10)
            .setAudioAttributes(attrs)
            .build()
        soundPool = pool

        GameSfx.entries.forEach { sfx ->
            if (released) return
            val pcm = synthesizeSfx(sfx)
            val file = File(appContext.cacheDir, "sfx_${sfx.name.lowercase()}.wav")
            try {
                file.writeBytes(wrapWav(pcm, sampleRate))
                val sid = pool.load(file.absolutePath, 1)
                sfxIds[sfx] = sid
            } catch (_: Throwable) {
                // Skip individual SFX if cache write fails
            }
        }
    }

    private fun initBgm() {
        if (released) return
        try {
            val pcm = synthesizeGardenBgm()
            val byteSize = pcm.size * 2
            val attrs = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                .build()
            val format = AudioFormat.Builder()
                .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                .setSampleRate(sampleRate)
                .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                .build()
            val track = AudioTrack.Builder()
                .setAudioAttributes(attrs)
                .setAudioFormat(format)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .setBufferSizeInBytes(byteSize)
                .build()
            val written = track.write(pcm, 0, pcm.size)
            if (written > 0) {
                track.setLoopPoints(0, pcm.size, -1)
                track.setVolume(0.24f)
                bgmTrack = track
                updateBgmPlayback()
            } else {
                track.release()
            }
        } catch (_: Throwable) {
            // Audio hardware unavailable — silently continue
        }
    }

    private fun synthesizeSfx(sfx: GameSfx): ShortArray = when (sfx) {
        GameSfx.UI_CLICK -> genToneSweep(0.065, 640.0, 960.0, 0.55f, decay = 26.0)
        GameSfx.BUILD -> genNotes(
            listOf(Triple(0.0, 0.09, 392.0), Triple(0.055, 0.12, 587.3)),
            0.55f
        )
        GameSfx.UPGRADE -> genNotes(
            listOf(Triple(0.0, 0.08, 523.3), Triple(0.06, 0.09, 659.3), Triple(0.12, 0.18, 784.0)),
            0.58f
        )
        GameSfx.SHOOT_POP -> genToneSweep(0.07, 740.0, 310.0, 0.42f, decay = 22.0)
        GameSfx.SHOOT_ZAP -> genZap(0.09, 1320.0, 420.0, 0.38f)
        GameSfx.SHOOT_BOOM -> genBoom(0.16, 175.0, 48.0, 0.58f)
        GameSfx.HIT_CRIT -> genNotes(listOf(Triple(0.0, 0.11, 1174.7), Triple(0.03, 0.11, 1568.0)), 0.36f)
        GameSfx.MONSTER_KO -> genToneSweep(0.095, 420.0, 880.0, 0.40f, decay = 18.0)
        GameSfx.COIN -> genNotes(listOf(Triple(0.0, 0.07, 1318.5), Triple(0.055, 0.14, 1760.0)), 0.35f)
        GameSfx.WAVE_START -> genNotes(
            listOf(Triple(0.0, 0.11, 523.3), Triple(0.09, 0.11, 659.3), Triple(0.18, 0.24, 784.0)),
            0.55f
        )
        GameSfx.BOSS_WARN -> genNotes(
            listOf(Triple(0.0, 0.20, 196.0), Triple(0.18, 0.30, 146.8), Triple(0.0, 0.20, 293.7)),
            0.60f
        )
        GameSfx.CORE_HIT -> genToneSweep(0.20, 240.0, 95.0, 0.62f, decay = 11.0)
        GameSfx.GACHA_WISH -> genNotes(
            listOf(
                Triple(0.0, 0.14, 523.3),
                Triple(0.08, 0.14, 659.3),
                Triple(0.16, 0.16, 784.0),
                Triple(0.24, 0.20, 1046.5),
                Triple(0.32, 0.34, 1318.5)
            ),
            0.52f
        )
    }

    /** Cheerful 8-bar sunny garden marimba/harp loop (120 BPM, 16 seconds total, seamless loop). */
    private fun synthesizeGardenBgm(): ShortArray {
        val bpm = 120.0
        val beatSec = 60.0 / bpm // 0.5s per beat
        val totalBeats = 16       // 8 seconds clean snappy loop
        val totalSamples = (totalBeats * beatSec * sampleRate).toInt()
        val buf = FloatArray(totalSamples)

        // Bright C-major -> A-minor -> F-major -> G-major pentatonic melody (note freq, startBeat, durBeats)
        val melody = listOf(
            // Bar 1 (C)
            Triple(523.25, 0.0, 0.5), Triple(659.25, 0.5, 0.5), Triple(783.99, 1.0, 0.5), Triple(659.25, 1.5, 0.5),
            Triple(880.00, 2.0, 1.0), Triple(783.99, 3.0, 1.0),
            // Bar 2 (Am)
            Triple(659.25, 4.0, 0.5), Triple(523.25, 4.5, 0.5), Triple(659.25, 5.0, 0.5), Triple(783.99, 5.5, 0.5),
            Triple(659.25, 6.0, 1.0), Triple(587.33, 7.0, 1.0),
            // Bar 3 (F)
            Triple(523.25, 8.0, 0.5), Triple(698.46, 8.5, 0.5), Triple(880.00, 9.0, 0.5), Triple(783.99, 9.5, 0.5),
            Triple(698.46, 10.0, 1.0), Triple(659.25, 11.0, 1.0),
            // Bar 4 (G -> resolves smoothly back to C!)
            Triple(587.33, 12.0, 0.5), Triple(659.25, 12.5, 0.5), Triple(783.99, 13.0, 0.5), Triple(880.00, 13.5, 0.5),
            Triple(783.99, 14.0, 1.0), Triple(587.33, 15.0, 1.0)
        )
        // Soft bouncy bassline
        val bass = listOf(
            Pair(261.63, 0.0), Pair(196.00, 2.0),
            Pair(220.00, 4.0), Pair(164.81, 6.0),
            Pair(174.61, 8.0), Pair(220.00, 10.0),
            Pair(196.00, 12.0), Pair(246.94, 14.0)
        )
        // Light harp arpeggio sparkle
        val chords = listOf(
            Triple(0.0, 261.63, 329.63), Triple(1.0, 329.63, 392.00),
            Triple(2.0, 261.63, 392.00), Triple(3.0, 329.63, 523.25),
            Triple(4.0, 220.00, 261.63), Triple(5.0, 261.63, 329.63),
            Triple(6.0, 220.00, 329.63), Triple(7.0, 261.63, 440.00),
            Triple(8.0, 174.61, 220.00), Triple(9.0, 220.00, 261.63),
            Triple(10.0, 174.61, 261.63), Triple(11.0, 220.00, 349.23),
            Triple(12.0, 196.00, 246.94), Triple(13.0, 246.94, 293.66),
            Triple(14.0, 196.00, 293.66), Triple(15.0, 246.94, 392.00)
        )

        melody.forEach { (freq, startBeat, durBeats) ->
            addPluck(buf, (startBeat * beatSec * sampleRate).toInt(), (durBeats * beatSec * sampleRate).toInt(), freq, 0.24f, 6.5)
            // Soft harmonic shimmer an octave up
            addPluck(buf, (startBeat * beatSec * sampleRate).toInt(), (durBeats * beatSec * sampleRate).toInt(), freq * 2.0, 0.055f, 10.0)
        }
        bass.forEach { (freq, startBeat) ->
            addPluck(buf, (startBeat * beatSec * sampleRate).toInt(), (1.6 * beatSec * sampleRate).toInt(), freq * 0.5, 0.22f, 3.8)
        }
        chords.forEach { (startBeat, f1, f2) ->
            val st = (startBeat * beatSec * sampleRate).toInt()
            val len = (0.48 * beatSec * sampleRate).toInt()
            addPluck(buf, st, len, f1, 0.06f, 8.5)
            addPluck(buf, st + (0.22 * beatSec * sampleRate).toInt(), len, f2, 0.05f, 8.5)
        }

        return ShortArray(totalSamples) { i ->
            (buf[i].coerceIn(-0.92f, 0.92f) * 32767f).toInt().toShort()
        }
    }

    private fun addPluck(buf: FloatArray, start: Int, len: Int, freq: Double, amp: Float, decay: Double) {
        val total = buf.size
        val fadeIn = 120.coerceAtMost(len / 4 + 1)
        for (i in 0 until len) {
            val idx = (start + i) % total
            val t = i.toDouble() / sampleRate
            val env = exp(-decay * t) * (if (i < fadeIn) i.toDouble() / fadeIn else 1.0)
            val s = sin(2.0 * PI * freq * t) + 0.18 * sin(4.0 * PI * freq * t)
            buf[idx] += (s * env * amp).toFloat()
        }
    }

    private fun genToneSweep(dur: Double, f0: Double, f1: Double, amp: Float, decay: Double): ShortArray {
        val n = (dur * sampleRate).toInt().coerceAtLeast(1)
        val out = ShortArray(n)
        var phase = 0.0
        for (i in 0 until n) {
            val u = i.toDouble() / n
            val f = f0 + (f1 - f0) * u
            phase += 2.0 * PI * f / sampleRate
            val env = exp(-decay * (i.toDouble() / sampleRate)) * (if (i < 40) i / 40.0 else 1.0)
            out[i] = ((sin(phase) * env * amp).coerceIn(-1.0, 1.0) * 32767).toInt().toShort()
        }
        return out
    }

    private fun genZap(dur: Double, f0: Double, f1: Double, amp: Float): ShortArray {
        val n = (dur * sampleRate).toInt().coerceAtLeast(1)
        val out = ShortArray(n)
        var phase = 0.0
        for (i in 0 until n) {
            val u = i.toDouble() / n
            val f = f0 + (f1 - f0) * u
            phase += 2.0 * PI * f / sampleRate
            val sq = if (sin(phase) >= 0) 0.5 else -0.5
            val env = (1.0 - u) * (1.0 - u)
            out[i] = (((sin(phase) * 0.5 + sq * 0.5) * env * amp).coerceIn(-1.0, 1.0) * 32767).toInt().toShort()
        }
        return out
    }

    private fun genBoom(dur: Double, f0: Double, f1: Double, amp: Float): ShortArray {
        val n = (dur * sampleRate).toInt().coerceAtLeast(1)
        val out = ShortArray(n)
        var phase = 0.0
        for (i in 0 until n) {
            val u = i.toDouble() / n
            val f = f0 + (f1 - f0) * u
            phase += 2.0 * PI * f / sampleRate
            val noise = (Random.nextDouble() * 2.0 - 1.0) * 0.35 * exp(-18.0 * i.toDouble() / sampleRate)
            val env = exp(-12.0 * i.toDouble() / sampleRate)
            out[i] = (((sin(phase) * env + noise) * amp).coerceIn(-1.0, 1.0) * 32767).toInt().toShort()
        }
        return out
    }

    private fun genNotes(notes: List<Triple<Double, Double, Double>>, amp: Float): ShortArray {
        val maxEnd = notes.maxOfOrNull { it.first + it.second } ?: 0.2
        val n = (maxEnd * sampleRate).toInt().coerceAtLeast(1)
        val buf = FloatArray(n)
        notes.forEach { (start, dur, freq) ->
            val st = (start * sampleRate).toInt()
            val len = (dur * sampleRate).toInt()
            for (i in 0 until len) {
                val idx = st + i
                if (idx >= n) break
                val t = i.toDouble() / sampleRate
                val env = exp(-10.0 * t) * (if (i < 55) i / 55.0 else 1.0)
                buf[idx] += (sin(2.0 * PI * freq * t) * env * amp).toFloat()
            }
        }
        return ShortArray(n) { i -> (buf[i].coerceIn(-0.95f, 0.95f) * 32767f).toInt().toShort() }
    }

    private fun wrapWav(pcm: ShortArray, sampleRate: Int): ByteArray {
        val dataSize = pcm.size * 2
        val out = ByteArrayOutputStream(44 + dataSize)
        val header = ByteBuffer.allocate(44).order(ByteOrder.LITTLE_ENDIAN)
        header.put("RIFF".toByteArray())
        header.putInt(36 + dataSize)
        header.put("WAVE".toByteArray())
        header.put("fmt ".toByteArray())
        header.putInt(16)
        header.putShort(1) // PCM
        header.putShort(1) // Mono
        header.putInt(sampleRate)
        header.putInt(sampleRate * 2)
        header.putShort(2) // Block align
        header.putShort(16) // Bits per sample
        header.put("data".toByteArray())
        header.putInt(dataSize)
        out.write(header.array())
        val dataBuf = ByteBuffer.allocate(dataSize).order(ByteOrder.LITTLE_ENDIAN)
        pcm.forEach { dataBuf.putShort(it) }
        out.write(dataBuf.array())
        return out.toByteArray()
    }
}

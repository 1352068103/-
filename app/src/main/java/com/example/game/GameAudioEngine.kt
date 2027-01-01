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
import java.util.concurrent.Executors
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

enum class GameSfx(val minIntervalMs: Long, val volume: Float) {
    UI_CLICK(45L, 0.42f),
    BUILD(70L, 0.55f),
    UPGRADE(80L, 0.58f),
    SHOOT_POP(85L, 0.22f),
    SHOOT_ZAP(95L, 0.24f),
    SHOOT_BOOM(110L, 0.32f),
    MONSTER_HIT(68L, 0.30f),
    SHIELD_HIT(75L, 0.28f),
    HIT_CRIT(105L, 0.32f),
    MONSTER_KO(95L, 0.32f),
    COIN(110L, 0.25f),
    WAVE_START(250L, 0.55f),
    BOSS_WARN(400L, 0.65f),
    CORE_HIT(180L, 0.62f),
    GACHA_WISH(250L, 0.68f)
}

/**
 * Self-contained synthesized Audio Engine (zero external MP3/OGG assets required).
 * - 6 unique themed looping BGMs (Lobby + 5 distinct Map biomes) via AudioTrack MODE_STATIC.
 * - Low-latency polyphonic SFX (including bouncy Monster Hit & Shield Hit) via SoundPool.
 */
class GameAudioEngine(context: Context) {
    private val appContext = context.applicationContext
    private val sampleRate = 22050
    private val bgmExecutor = Executors.newSingleThreadExecutor { r ->
        Thread(r, "CarrotGuardBgm").apply { isDaemon = true }
    }

    private var soundPool: SoundPool? = null
    private val sfxIds = ConcurrentHashMap<GameSfx, Int>()
    private val lastPlayed = ConcurrentHashMap<GameSfx, Long>()

    private val bgmCache = ConcurrentHashMap<BgmTrack, ShortArray>()
    private var bgmTrack: AudioTrack? = null
    @Volatile private var currentTrack: BgmTrack = BgmTrack.LOBBY
    @Volatile private var loadedTrack: BgmTrack? = null
    @Volatile private var bgmEnabled = true
    @Volatile private var sfxEnabled = true
    @Volatile private var isForeground = true
    @Volatile private var released = false

    init {
        bgmExecutor.execute {
            initSoundPool()
            loadAndApplyTrack(currentTrack)
        }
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

    fun setTrack(track: BgmTrack) {
        if (track == currentTrack && loadedTrack == track) return
        currentTrack = track
        if (released) return
        bgmExecutor.execute {
            if (!released && currentTrack == track) {
                loadAndApplyTrack(track)
            }
        }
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
            // Safe no-op during race with release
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
            GameSfx.MONSTER_HIT -> 0.88f + Random.nextFloat() * 0.28f
            GameSfx.SHIELD_HIT -> 0.94f + Random.nextFloat() * 0.16f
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
        bgmExecutor.shutdownNow()
        releaseCurrentBgm()
        try {
            soundPool?.release()
        } catch (_: Throwable) {
        }
        soundPool = null
    }

    private fun releaseCurrentBgm() {
        try {
            bgmTrack?.stop()
            bgmTrack?.release()
        } catch (_: Throwable) {
        }
        bgmTrack = null
        loadedTrack = null
    }

    private fun initSoundPool() {
        if (released) return
        val attrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
        val pool = SoundPool.Builder()
            .setMaxStreams(12)
            .setAudioAttributes(attrs)
            .build()
        soundPool = pool

        GameSfx.entries.forEach { sfx ->
            if (released) return
            val pcm = synthesizeSfx(sfx)
            val file = File(appContext.cacheDir, "sfx_v2_${sfx.name.lowercase()}.wav")
            try {
                file.writeBytes(wrapWav(pcm, sampleRate))
                val sid = pool.load(file.absolutePath, 1)
                sfxIds[sfx] = sid
            } catch (_: Throwable) {
                // Skip individual SFX if cache write fails
            }
        }
    }

    private fun loadAndApplyTrack(target: BgmTrack) {
        if (released || loadedTrack == target) return
        try {
            val pcm = bgmCache.getOrPut(target) { synthesizeBgm(target) }
            if (released || currentTrack != target) return
            releaseCurrentBgm()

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
                track.setVolume(if (target == BgmTrack.LOBBY) 0.22f else 0.24f)
                bgmTrack = track
                loadedTrack = target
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
        GameSfx.SHOOT_POP -> genToneSweep(0.065, 760.0, 320.0, 0.40f, decay = 23.0)
        GameSfx.SHOOT_ZAP -> genZap(0.09, 1320.0, 420.0, 0.36f)
        GameSfx.SHOOT_BOOM -> genBoom(0.16, 175.0, 48.0, 0.56f)
        GameSfx.MONSTER_HIT -> genMonsterHit(0.075, 0.52f)
        GameSfx.SHIELD_HIT -> genNotes(
            listOf(Triple(0.0, 0.06, 1046.5), Triple(0.02, 0.07, 1480.0)),
            0.34f
        )
        GameSfx.HIT_CRIT -> genNotes(listOf(Triple(0.0, 0.11, 1174.7), Triple(0.03, 0.11, 1568.0)), 0.38f)
        GameSfx.MONSTER_KO -> genToneSweep(0.095, 420.0, 880.0, 0.42f, decay = 18.0)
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

    private fun synthesizeBgm(track: BgmTrack): ShortArray = when (track) {
        BgmTrack.LOBBY -> synthesizeLobbyBgm()
        BgmTrack.ORCHARD -> synthesizeOrchardBgm()
        BgmTrack.DESERT -> synthesizeDesertBgm()
        BgmTrack.SNOW -> synthesizeSnowBgm()
        BgmTrack.SAKURA -> synthesizeSakuraBgm()
        BgmTrack.VOLCANO -> synthesizeVolcanoBgm()
    }

    /** Gentle warm music-box theme for Lobby / Shrine / Hub (98 BPM). */
    private fun synthesizeLobbyBgm(): ShortArray {
        val melody = listOf(
            Triple(523.25, 0.0, 1.0), Triple(659.25, 1.0, 1.0), Triple(783.99, 2.0, 1.5), Triple(659.25, 3.5, 0.5),
            Triple(698.46, 4.0, 1.0), Triple(659.25, 5.0, 1.0), Triple(587.33, 6.0, 2.0),
            Triple(493.88, 8.0, 1.0), Triple(587.33, 9.0, 1.0), Triple(659.25, 10.0, 1.5), Triple(587.33, 11.5, 0.5),
            Triple(523.25, 12.0, 2.0), Triple(392.00, 14.0, 2.0)
        )
        val bass = listOf(
            Pair(261.63, 0.0), Pair(329.63, 2.0), Pair(174.61, 4.0), Pair(220.00, 6.0),
            Pair(196.00, 8.0), Pair(246.94, 10.0), Pair(261.63, 12.0), Pair(196.00, 14.0)
        )
        return renderTrack(bpm = 98.0, totalBeats = 16, melody = melody, bass = bass, melodyDecay = 4.2, harmonic = 0.08, drumBeats = emptyList())
    }

    /** Map 1 「阳光果园」 - Sunny C-major marimba bounce (122 BPM). */
    private fun synthesizeOrchardBgm(): ShortArray {
        val melody = listOf(
            Triple(523.25, 0.0, 0.5), Triple(659.25, 0.5, 0.5), Triple(783.99, 1.0, 0.5), Triple(659.25, 1.5, 0.5),
            Triple(880.00, 2.0, 1.0), Triple(783.99, 3.0, 1.0),
            Triple(659.25, 4.0, 0.5), Triple(523.25, 4.5, 0.5), Triple(659.25, 5.0, 0.5), Triple(783.99, 5.5, 0.5),
            Triple(659.25, 6.0, 1.0), Triple(587.33, 7.0, 1.0),
            Triple(523.25, 8.0, 0.5), Triple(698.46, 8.5, 0.5), Triple(880.00, 9.0, 0.5), Triple(783.99, 9.5, 0.5),
            Triple(698.46, 10.0, 1.0), Triple(659.25, 11.0, 1.0),
            Triple(587.33, 12.0, 0.5), Triple(659.25, 12.5, 0.5), Triple(783.99, 13.0, 0.5), Triple(880.00, 13.5, 0.5),
            Triple(783.99, 14.0, 1.0), Triple(587.33, 15.0, 1.0)
        )
        val bass = listOf(
            Pair(261.63, 0.0), Pair(196.00, 2.0), Pair(220.00, 4.0), Pair(164.81, 6.0),
            Pair(174.61, 8.0), Pair(220.00, 10.0), Pair(196.00, 12.0), Pair(246.94, 14.0)
        )
        return renderTrack(bpm = 122.0, totalBeats = 16, melody = melody, bass = bass, melodyDecay = 6.5, harmonic = 0.18, drumBeats = listOf(0.0, 2.0, 4.0, 6.0, 8.0, 10.0, 12.0, 14.0))
    }

    /** Map 2 「黄金沙洲」 - Exotic D-Hijaz / Phrygian Dominant oud rhythm (116 BPM). */
    private fun synthesizeDesertBgm(): ShortArray {
        // D4=293.66, Eb4=311.13, F#4=369.99, G4=392.00, A4=440.00, Bb4=466.16, C#5=554.37, D5=587.33
        val melody = listOf(
            Triple(440.00, 0.0, 0.5), Triple(466.16, 0.5, 0.5), Triple(554.37, 1.0, 1.0), Triple(466.16, 2.0, 0.5), Triple(440.00, 2.5, 0.5), Triple(369.99, 3.0, 1.0),
            Triple(392.00, 4.0, 0.5), Triple(440.00, 4.5, 0.5), Triple(369.99, 5.0, 1.0), Triple(311.13, 6.0, 1.0), Triple(293.66, 7.0, 1.0),
            Triple(440.00, 8.0, 0.5), Triple(554.37, 8.5, 0.5), Triple(587.33, 9.0, 1.0), Triple(554.37, 10.0, 0.5), Triple(466.16, 10.5, 0.5), Triple(440.00, 11.0, 1.0),
            Triple(369.99, 12.0, 0.5), Triple(392.00, 12.5, 0.5), Triple(440.00, 13.0, 1.0), Triple(311.13, 14.0, 1.0), Triple(293.66, 15.0, 1.0)
        )
        val bass = listOf(
            Pair(146.83, 0.0), Pair(220.00, 1.5), Pair(146.83, 2.0), Pair(146.83, 4.0), Pair(155.56, 6.0),
            Pair(146.83, 8.0), Pair(220.00, 9.5), Pair(146.83, 10.0), Pair(155.56, 12.0), Pair(110.00, 14.0)
        )
        val drums = listOf(0.0, 1.5, 2.0, 3.0, 4.0, 5.5, 6.0, 7.0, 8.0, 9.5, 10.0, 11.0, 12.0, 13.5, 14.0, 15.0)
        return renderTrack(bpm = 116.0, totalBeats = 16, melody = melody, bass = bass, melodyDecay = 5.2, harmonic = 0.36, drumBeats = drums)
    }

    /** Map 3 「冰晶雪谷」 - Sparkling winter celesta bells (106 BPM). */
    private fun synthesizeSnowBgm(): ShortArray {
        val melody = listOf(
            Triple(698.46, 0.0, 0.5), Triple(880.00, 0.5, 0.5), Triple(1046.5, 1.0, 1.0), Triple(932.33, 2.0, 1.0), Triple(880.00, 3.0, 1.0),
            Triple(783.99, 4.0, 0.5), Triple(698.46, 4.5, 0.5), Triple(659.25, 5.0, 1.0), Triple(587.33, 6.0, 2.0),
            Triple(659.25, 8.0, 0.5), Triple(783.99, 8.5, 0.5), Triple(1046.5, 9.0, 1.0), Triple(880.00, 10.0, 1.0), Triple(783.99, 11.0, 1.0),
            Triple(698.46, 12.0, 1.0), Triple(659.25, 13.0, 1.0), Triple(587.33, 14.0, 1.0), Triple(523.25, 15.0, 1.0)
        )
        val bass = listOf(
            Pair(293.66, 0.0), Pair(220.00, 2.0), Pair(233.08, 4.0), Pair(174.61, 6.0),
            Pair(261.63, 8.0), Pair(196.00, 10.0), Pair(233.08, 12.0), Pair(220.00, 14.0)
        )
        return renderTrack(bpm = 106.0, totalBeats = 16, melody = melody, bass = bass, melodyDecay = 3.2, harmonic = 0.06, drumBeats = emptyList())
    }

    /** Map 4 「樱花秘境」 - Graceful pentatonic koto spring dance (110 BPM). */
    private fun synthesizeSakuraBgm(): ShortArray {
        // E5=659.25, F5=698.46, A5=880.00, B4=493.88, C5=523.25, E4=329.63
        val melody = listOf(
            Triple(659.25, 0.0, 0.75), Triple(698.46, 0.75, 0.75), Triple(880.00, 1.5, 1.0), Triple(698.46, 2.5, 0.5), Triple(659.25, 3.0, 1.0),
            Triple(523.25, 4.0, 1.0), Triple(493.88, 5.0, 0.5), Triple(523.25, 5.5, 0.5), Triple(659.25, 6.0, 2.0),
            Triple(698.46, 8.0, 0.5), Triple(880.00, 8.5, 0.5), Triple(987.77, 9.0, 1.0), Triple(880.00, 10.0, 1.0), Triple(698.46, 11.0, 1.0),
            Triple(659.25, 12.0, 1.0), Triple(523.25, 13.0, 1.0), Triple(493.88, 14.0, 1.0), Triple(440.00, 15.0, 1.0)
        )
        val bass = listOf(
            Pair(220.00, 0.0), Pair(164.81, 2.0), Pair(174.61, 4.0), Pair(164.81, 6.0),
            Pair(220.00, 8.0), Pair(246.94, 10.0), Pair(174.61, 12.0), Pair(164.81, 14.0)
        )
        return renderTrack(bpm = 110.0, totalBeats = 16, melody = melody, bass = bass, melodyDecay = 4.5, harmonic = 0.28, drumBeats = listOf(0.0, 4.0, 8.0, 12.0))
    }

    /** Map 5 「熔岩堡垒」 - High-energy A-minor fortress battle march (138 BPM). */
    private fun synthesizeVolcanoBgm(): ShortArray {
        val melody = listOf(
            Triple(440.00, 0.0, 0.5), Triple(440.00, 0.5, 0.5), Triple(523.25, 1.0, 0.5), Triple(587.33, 1.5, 0.5),
            Triple(659.25, 2.0, 1.0), Triple(587.33, 3.0, 0.5), Triple(523.25, 3.5, 0.5),
            Triple(493.88, 4.0, 0.5), Triple(523.25, 4.5, 0.5), Triple(587.33, 5.0, 1.0), Triple(440.00, 6.0, 1.0), Triple(392.00, 7.0, 1.0),
            Triple(440.00, 8.0, 0.5), Triple(523.25, 8.5, 0.5), Triple(659.25, 9.0, 0.5), Triple(783.99, 9.5, 0.5),
            Triple(880.00, 10.0, 1.0), Triple(783.99, 11.0, 0.5), Triple(659.25, 11.5, 0.5),
            Triple(698.46, 12.0, 0.5), Triple(659.25, 12.5, 0.5), Triple(587.33, 13.0, 1.0), Triple(523.25, 14.0, 1.0), Triple(493.88, 15.0, 1.0)
        )
        val bass = listOf(
            Pair(110.00, 0.0), Pair(110.00, 1.0), Pair(110.00, 2.0), Pair(130.81, 3.0),
            Pair(146.83, 4.0), Pair(146.83, 5.0), Pair(164.81, 6.0), Pair(164.81, 7.0),
            Pair(110.00, 8.0), Pair(110.00, 9.0), Pair(130.81, 10.0), Pair(146.83, 11.0),
            Pair(174.61, 12.0), Pair(164.81, 13.0), Pair(146.83, 14.0), Pair(123.47, 15.0)
        )
        val drums = List(16) { it.toDouble() }
        return renderTrack(bpm = 138.0, totalBeats = 16, melody = melody, bass = bass, melodyDecay = 5.8, harmonic = 0.44, drumBeats = drums)
    }

    private fun renderTrack(
        bpm: Double,
        totalBeats: Int,
        melody: List<Triple<Double, Double, Double>>,
        bass: List<Pair<Double, Double>>,
        melodyDecay: Double,
        harmonic: Double,
        drumBeats: List<Double>
    ): ShortArray {
        val beatSec = 60.0 / bpm
        val totalSamples = (totalBeats * beatSec * sampleRate).toInt()
        val buf = FloatArray(totalSamples)

        melody.forEach { (freq, startBeat, durBeats) ->
            val st = (startBeat * beatSec * sampleRate).toInt()
            val len = (durBeats * beatSec * sampleRate).toInt().coerceAtLeast(1)
            addPluck(buf, st, len, freq, 0.24f, melodyDecay, harmonic)
            addPluck(buf, st, len, freq * 2.0, 0.05f, melodyDecay * 1.5, 0.0)
        }
        bass.forEach { (freq, startBeat) ->
            val st = (startBeat * beatSec * sampleRate).toInt()
            val len = (1.3 * beatSec * sampleRate).toInt().coerceAtLeast(1)
            addPluck(buf, st, len, freq, 0.23f, 3.8, 0.14)
        }
        drumBeats.forEachIndexed { idx, beat ->
            val st = (beat * beatSec * sampleRate).toInt()
            val len = (0.11 * sampleRate).toInt()
            val isAccent = idx % 2 == 0
            addDrum(buf, st, len, if (isAccent) 115.0 else 165.0, if (isAccent) 0.22f else 0.11f)
        }
        return ShortArray(totalSamples) { i ->
            (buf[i].coerceIn(-0.92f, 0.92f) * 32767f).toInt().toShort()
        }
    }

    private fun addPluck(buf: FloatArray, start: Int, len: Int, freq: Double, amp: Float, decay: Double, harmonic: Double) {
        val total = buf.size
        val fadeIn = 110.coerceAtMost(len / 4 + 1)
        for (i in 0 until len) {
            val idx = (start + i) % total
            val t = i.toDouble() / sampleRate
            val env = exp(-decay * t) * (if (i < fadeIn) i.toDouble() / fadeIn else 1.0)
            val s = sin(2.0 * PI * freq * t) + harmonic * sin(4.0 * PI * freq * t)
            buf[idx] += (s * env * amp).toFloat()
        }
    }

    private fun addDrum(buf: FloatArray, start: Int, len: Int, f0: Double, amp: Float) {
        val total = buf.size
        var phase = 0.0
        for (i in 0 until len) {
            val idx = (start + i) % total
            val u = i.toDouble() / len
            val f = f0 * (1.0 - 0.58 * u)
            phase += 2.0 * PI * f / sampleRate
            val env = exp(-16.0 * (i.toDouble() / sampleRate))
            val thump = sin(phase) * env + (Random.nextDouble() * 2.0 - 1.0) * 0.12 * env
            buf[idx] += (thump * amp).toFloat()
        }
    }

    /** Crisp bouncy cartoon squish-thwack when a monster takes a hit. */
    private fun genMonsterHit(dur: Double, amp: Float): ShortArray {
        val n = (dur * sampleRate).toInt().coerceAtLeast(1)
        val out = ShortArray(n)
        var phase = 0.0
        for (i in 0 until n) {
            val u = i.toDouble() / n
            val t = i.toDouble() / sampleRate
            val f = 520.0 - 300.0 * u
            phase += 2.0 * PI * f / sampleRate
            val pop = sin(phase) * exp(-28.0 * t)
            val slap = (Random.nextDouble() * 2.0 - 1.0) * 0.25 * exp(-55.0 * t)
            out[i] = (((pop + slap) * amp).coerceIn(-1.0, 1.0) * 32767).toInt().toShort()
        }
        return out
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
        header.putShort(1)
        header.putShort(1)
        header.putInt(sampleRate)
        header.putInt(sampleRate * 2)
        header.putShort(2)
        header.putShort(16)
        header.put("data".toByteArray())
        header.putInt(dataSize)
        out.write(header.array())
        val dataBuf = ByteBuffer.allocate(dataSize).order(ByteOrder.LITTLE_ENDIAN)
        pcm.forEach { dataBuf.putShort(it) }
        out.write(dataBuf.array())
        return out.toByteArray()
    }
}

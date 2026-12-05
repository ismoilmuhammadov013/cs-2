package com.example.game.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import java.io.File
import java.io.FileOutputStream
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

enum class SoundEffect {
    FIRE_PISTOL,
    FIRE_RIFLE,
    FIRE_SNIPER,
    FIRE_SHOTGUN,
    KNIFE_SLASH,
    RELOAD,
    HIT_MARKER,
    HEADSHOT,
    FOOTSTEP,
    BOMB_BEEP,
    BOMB_PLANTED,
    BOMB_DEFUSED,
    BOMB_EXPLODE,
    ROUND_WIN,
    ROUND_LOSE,
    EMPTY_CLICK
}

interface SoundPlayer {
    fun play(effect: SoundEffect, volumeScale: Float = 1f)
    fun updateSettings(enabled: Boolean, volume: Float)
    fun release()
}

object NoOpSoundPlayer : SoundPlayer {
    override fun play(effect: SoundEffect, volumeScale: Float) {}
    override fun updateSettings(enabled: Boolean, volume: Float) {}
    override fun release() {}
}

class SoundEngine(private val context: Context) : SoundPlayer {
    private var soundPool: SoundPool? = null
    private val soundIds = mutableMapOf<SoundEffect, Int>()
    private var enabled = true
    private var masterVolume = 0.85f
    private var initialized = false

    fun init() {
        if (initialized) return
        initialized = true
        try {
            val attrs = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
            val pool = SoundPool.Builder()
                .setMaxStreams(12)
                .setAudioAttributes(attrs)
                .build()
            soundPool = pool

            val cacheDir = File(context.cacheDir, "sfx_gen").apply { mkdirs() }
            for (fx in SoundEffect.entries) {
                val pcm = synthesizePcm(fx)
                val wavFile = File(cacheDir, "${fx.name.lowercase()}.wav")
                writeWav(wavFile, pcm, SAMPLE_RATE)
                val id = pool.load(wavFile.absolutePath, 1)
                soundIds[fx] = id
            }
        } catch (_: Throwable) {
            soundPool = null
        }
    }

    override fun updateSettings(enabled: Boolean, volume: Float) {
        this.enabled = enabled
        this.masterVolume = volume.coerceIn(0f, 1f)
    }

    override fun play(effect: SoundEffect, volumeScale: Float) {
        if (!enabled) return
        val pool = soundPool ?: return
        val id = soundIds[effect] ?: return
        val v = (masterVolume * volumeScale).coerceIn(0f, 1f)
        if (v <= 0.01f) return
        pool.play(id, v, v, 1, 0, 1.0f)
    }

    override fun release() {
        try {
            soundPool?.release()
        } catch (_: Throwable) {
        }
        soundPool = null
        soundIds.clear()
        initialized = false
    }

    private fun synthesizePcm(effect: SoundEffect): ShortArray {
        val rng = Random(effect.ordinal * 313 + 7)
        return when (effect) {
            SoundEffect.FIRE_PISTOL -> genGunshot(0.16f, 190f, 9f, 0.72f, rng)
            SoundEffect.FIRE_RIFLE -> genGunshot(0.19f, 145f, 11f, 0.82f, rng)
            SoundEffect.FIRE_SNIPER -> genGunshot(0.42f, 88f, 6.2f, 0.96f, rng)
            SoundEffect.FIRE_SHOTGUN -> genGunshot(0.28f, 110f, 8.5f, 0.92f, rng)
            SoundEffect.KNIFE_SLASH -> genSweep(0.13f, 820f, 240f, 0.45f, rng)
            SoundEffect.RELOAD -> genReloadClick(0.22f)
            SoundEffect.HIT_MARKER -> genTone(0.055f, 1480f, 28f, 0.50f)
            SoundEffect.HEADSHOT -> genDualTone(0.13f, 1960f, 2640f, 16f, 0.72f)
            SoundEffect.FOOTSTEP -> genGunshot(0.06f, 95f, 22f, 0.25f, rng)
            SoundEffect.BOMB_BEEP -> genTone(0.085f, 2400f, 18f, 0.55f)
            SoundEffect.BOMB_PLANTED -> genDualTone(0.32f, 880f, 1320f, 7f, 0.70f)
            SoundEffect.BOMB_DEFUSED -> genDualTone(0.40f, 660f, 1320f, 5f, 0.75f)
            SoundEffect.BOMB_EXPLODE -> genGunshot(0.85f, 52f, 3.0f, 1.0f, rng)
            SoundEffect.ROUND_WIN -> genChord(0.45f, floatArrayOf(523.25f, 659.25f, 783.99f), 0.65f)
            SoundEffect.ROUND_LOSE -> genChord(0.45f, floatArrayOf(311.13f, 277.18f, 220.0f), 0.60f)
            SoundEffect.EMPTY_CLICK -> genTone(0.04f, 900f, 45f, 0.40f)
        }
    }

    private fun genGunshot(
        durSec: Float,
        bassFreq: Float,
        decay: Float,
        amp: Float,
        rng: Random
    ): ShortArray {
        val count = (SAMPLE_RATE * durSec).toInt()
        val out = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toFloat() / SAMPLE_RATE
            val env = exp(-t * decay)
            val snapEnv = exp(-t * decay * 3.5f)
            val noise = (rng.nextFloat() * 2f - 1f) * env
            val punch = sin(2.0 * PI * (bassFreq * exp(-t * 8f)) * t).toFloat() * snapEnv
            val sample = (noise * 0.68f + punch * 0.55f) * amp
            out[i] = (sample.coerceIn(-1f, 1f) * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    private fun genSweep(
        durSec: Float,
        startHz: Float,
        endHz: Float,
        amp: Float,
        rng: Random
    ): ShortArray {
        val count = (SAMPLE_RATE * durSec).toInt()
        val out = ShortArray(count)
        for (i in 0 until count) {
            val p = i.toFloat() / count
            val t = i.toFloat() / SAMPLE_RATE
            val freq = startHz + (endHz - startHz) * p
            val env = sin(PI * p).toFloat()
            val air = (rng.nextFloat() * 2f - 1f) * 0.45f
            val tone = sin(2.0 * PI * freq * t).toFloat() * 0.35f
            val s = (air + tone) * env * amp
            out[i] = (s.coerceIn(-1f, 1f) * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    private fun genReloadClick(durSec: Float): ShortArray {
        val count = (SAMPLE_RATE * durSec).toInt()
        val out = ShortArray(count)
        val mid = count / 2
        for (i in 0 until count) {
            val local = if (i < mid) i else i - mid
            val t = local.toFloat() / SAMPLE_RATE
            val freq = if (i < mid) 680f else 1040f
            val env = exp(-t * 42f)
            val s = sin(2.0 * PI * freq * t).toFloat() * env * 0.55f
            out[i] = (s.coerceIn(-1f, 1f) * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    private fun genTone(durSec: Float, freq: Float, decay: Float, amp: Float): ShortArray {
        val count = (SAMPLE_RATE * durSec).toInt()
        val out = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toFloat() / SAMPLE_RATE
            val env = exp(-t * decay)
            val s = sin(2.0 * PI * freq * t).toFloat() * env * amp
            out[i] = (s.coerceIn(-1f, 1f) * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    private fun genDualTone(
        durSec: Float,
        f1: Float,
        f2: Float,
        decay: Float,
        amp: Float
    ): ShortArray {
        val count = (SAMPLE_RATE * durSec).toInt()
        val out = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toFloat() / SAMPLE_RATE
            val freq = if (t < durSec * 0.45f) f1 else f2
            val env = exp(-t * decay)
            val s = sin(2.0 * PI * freq * t).toFloat() * env * amp
            out[i] = (s.coerceIn(-1f, 1f) * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    private fun genChord(durSec: Float, freqs: FloatArray, amp: Float): ShortArray {
        val count = (SAMPLE_RATE * durSec).toInt()
        val out = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toFloat() / SAMPLE_RATE
            val env = exp(-t * 4.5f)
            var sum = 0f
            for (f in freqs) {
                sum += sin(2.0 * PI * f * t).toFloat()
            }
            val s = (sum / freqs.size) * env * amp
            out[i] = (s.coerceIn(-1f, 1f) * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    private fun writeWav(file: File, pcm: ShortArray, sampleRate: Int) {
        val byteRate = sampleRate * 2
        val dataSize = pcm.size * 2
        val totalSize = 36 + dataSize
        FileOutputStream(file).use { out ->
            val header = ByteArray(44)
            header[0] = 'R'.code.toByte(); header[1] = 'I'.code.toByte()
            header[2] = 'F'.code.toByte(); header[3] = 'F'.code.toByte()
            writeIntLE(header, 4, totalSize)
            header[8] = 'W'.code.toByte(); header[9] = 'A'.code.toByte()
            header[10] = 'V'.code.toByte(); header[11] = 'E'.code.toByte()
            header[12] = 'f'.code.toByte(); header[13] = 'm'.code.toByte()
            header[14] = 't'.code.toByte(); header[15] = ' '.code.toByte()
            writeIntLE(header, 16, 16)
            header[20] = 1; header[21] = 0 // PCM
            header[22] = 1; header[23] = 0 // Mono
            writeIntLE(header, 24, sampleRate)
            writeIntLE(header, 28, byteRate)
            header[32] = 2; header[33] = 0 // Block align
            header[34] = 16; header[35] = 0 // Bits per sample
            header[36] = 'd'.code.toByte(); header[37] = 'a'.code.toByte()
            header[38] = 't'.code.toByte(); header[39] = 'a'.code.toByte()
            writeIntLE(header, 40, dataSize)
            out.write(header)

            val buf = ByteArray(dataSize)
            for (i in pcm.indices) {
                val v = pcm[i].toInt()
                buf[i * 2] = (v and 0xFF).toByte()
                buf[i * 2 + 1] = ((v shr 8) and 0xFF).toByte()
            }
            out.write(buf)
        }
    }

    private fun writeIntLE(arr: ByteArray, offset: Int, v: Int) {
        arr[offset] = (v and 0xFF).toByte()
        arr[offset + 1] = ((v shr 8) and 0xFF).toByte()
        arr[offset + 2] = ((v shr 16) and 0xFF).toByte()
        arr[offset + 3] = ((v shr 24) and 0xFF).toByte()
    }

    companion object {
        private const val SAMPLE_RATE = 22050
    }
}

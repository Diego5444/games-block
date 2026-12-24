package com.example.util

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import java.io.File
import kotlin.random.Random

/**
 * Low-latency SoundPool audio engine backed by procedurally synthesized
 * wooden marimba & sparkling crystal gem WAV effects cached in context.cacheDir.
 */
class SoundEffects(context: Context) {

    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private var soundPool: SoundPool? = null
    private var pickupId: Int = 0
    private var placeId: Int = 0
    private var lineClearId: Int = 0
    private var comboId: Int = 0
    private var levelWinId: Int = 0
    private var gameOverId: Int = 0
    private var hammerId: Int = 0
    private var bombId: Int = 0
    private var rowRayId: Int = 0
    private var coinId: Int = 0
    private var rotateId: Int = 0
    private var iceCrackId: Int = 0
    private var tapId: Int = 0

    @Volatile
    private var isReleased = false

    private val vibrator: Vibrator? = try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val manager = appContext.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            manager?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            appContext.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    } catch (_: Exception) {
        null
    }

    init {
        initSoundPool()
    }

    private fun initSoundPool() {
        try {
            val attrs = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()

            val pool = SoundPool.Builder()
                .setMaxStreams(10)
                .setAudioAttributes(attrs)
                .build()
            soundPool = pool

            scope.launch {
                try {
                    val dir = File(appContext.cacheDir, "sfx_v3").apply { mkdirs() }
                    val pickupFile = File(dir, "pickup.wav")
                    val placeFile = File(dir, "place.wav")
                    val clearFile = File(dir, "line_clear.wav")
                    val comboFile = File(dir, "combo.wav")
                    val winFile = File(dir, "level_win.wav")
                    val overFile = File(dir, "game_over.wav")
                    val hammerFile = File(dir, "hammer.wav")
                    val bombFile = File(dir, "bomb.wav")
                    val rayFile = File(dir, "row_ray.wav")
                    val coinFile = File(dir, "coin.wav")
                    val rotateFile = File(dir, "rotate.wav")
                    val iceFile = File(dir, "ice_crack.wav")
                    val tapFile = File(dir, "tap.wav")

                    if (!pickupFile.exists()) AudioSynth.writePickupWav(pickupFile)
                    if (!placeFile.exists()) AudioSynth.writePlaceWav(placeFile)
                    if (!clearFile.exists()) AudioSynth.writeLineClearWav(clearFile)
                    if (!comboFile.exists()) AudioSynth.writeComboWav(comboFile)
                    if (!winFile.exists()) AudioSynth.writeLevelWinWav(winFile)
                    if (!overFile.exists()) AudioSynth.writeGameOverWav(overFile)
                    if (!hammerFile.exists()) AudioSynth.writeHammerWav(hammerFile)
                    if (!bombFile.exists()) AudioSynth.writeBombWav(bombFile)
                    if (!rayFile.exists()) AudioSynth.writeRowRayWav(rayFile)
                    if (!coinFile.exists()) AudioSynth.writeCoinWav(coinFile)
                    if (!rotateFile.exists()) AudioSynth.writeRotateWav(rotateFile)
                    if (!iceFile.exists()) AudioSynth.writeIceCrackWav(iceFile)
                    if (!tapFile.exists()) AudioSynth.writeTapWav(tapFile)

                    if (isReleased) return@launch
                    pickupId = pool.load(pickupFile.absolutePath, 1)
                    placeId = pool.load(placeFile.absolutePath, 1)
                    lineClearId = pool.load(clearFile.absolutePath, 1)
                    comboId = pool.load(comboFile.absolutePath, 1)
                    levelWinId = pool.load(winFile.absolutePath, 1)
                    gameOverId = pool.load(overFile.absolutePath, 1)
                    hammerId = pool.load(hammerFile.absolutePath, 1)
                    bombId = pool.load(bombFile.absolutePath, 1)
                    rowRayId = pool.load(rayFile.absolutePath, 1)
                    coinId = pool.load(coinFile.absolutePath, 1)
                    rotateId = pool.load(rotateFile.absolutePath, 1)
                    iceCrackId = pool.load(iceFile.absolutePath, 1)
                    tapId = pool.load(tapFile.absolutePath, 1)
                } catch (e: Exception) {
                    Log.w("SoundEffects", "Failed to synthesize audio cache: ${e.message}")
                }
            }
        } catch (e: Exception) {
            Log.w("SoundEffects", "SoundPool initialization failed: ${e.message}")
        }
    }

    fun playPickUp(soundEnabled: Boolean) {
        if (!soundEnabled || pickupId == 0) return
        // Subtle pitch variation for organic wooden feel
        val pitch = 0.96f + Random.nextFloat() * 0.10f
        safePlay(pickupId, volume = 0.65f, rate = pitch)
    }

    fun playPlace(soundEnabled: Boolean, hapticEnabled: Boolean) {
        if (soundEnabled && placeId != 0) {
            val pitch = 0.94f + Random.nextFloat() * 0.14f
            safePlay(placeId, volume = 0.90f, rate = pitch)
        }
        vibrate(hapticEnabled, millis = 22, amplitude = 110)
    }

    fun playLineClear(soundEnabled: Boolean, hapticEnabled: Boolean) {
        if (soundEnabled && lineClearId != 0) {
            safePlay(lineClearId, volume = 0.88f, rate = 1.0f)
        }
        vibratePattern(hapticEnabled, longArrayOf(0, 28, 35, 40), intArrayOf(0, 140, 0, 190))
    }

    fun playCombo(multiplier: Int, soundEnabled: Boolean, hapticEnabled: Boolean) {
        if (soundEnabled && comboId != 0) {
            // Escalate musical pitch with consecutive combo streaks
            val pitchBoost = (1.0f + (multiplier - 2).coerceIn(0, 7) * 0.065f).coerceAtMost(1.48f)
            safePlay(comboId, volume = 0.95f, rate = pitchBoost)
        }
        val amp = (150 + multiplier * 18).coerceAtMost(255)
        vibratePattern(hapticEnabled, longArrayOf(0, 30, 30, 50), intArrayOf(0, amp / 2, 0, amp))
    }

    fun playLevelWin(soundEnabled: Boolean, hapticEnabled: Boolean) {
        if (soundEnabled && levelWinId != 0) {
            safePlay(levelWinId, volume = 0.95f, rate = 1.0f)
        }
        vibratePattern(hapticEnabled, longArrayOf(0, 40, 45, 50, 45, 80), intArrayOf(0, 150, 0, 190, 0, 240))
    }

    fun playGameOver(soundEnabled: Boolean, hapticEnabled: Boolean) {
        if (soundEnabled && gameOverId != 0) {
            safePlay(gameOverId, volume = 0.82f, rate = 1.0f)
        }
        vibrate(hapticEnabled, millis = 75, amplitude = 130)
    }

    fun playHammer(soundEnabled: Boolean, hapticEnabled: Boolean) {
        if (soundEnabled && hammerId != 0) safePlay(hammerId, volume = 0.92f, rate = 0.98f + Random.nextFloat() * 0.08f)
        vibrate(hapticEnabled, millis = 42, amplitude = 185)
    }

    fun playBomb(soundEnabled: Boolean, hapticEnabled: Boolean) {
        if (soundEnabled && bombId != 0) safePlay(bombId, volume = 0.96f, rate = 1.0f)
        vibratePattern(hapticEnabled, longArrayOf(0, 55, 30, 70), intArrayOf(0, 230, 0, 160))
    }

    fun playRowRay(soundEnabled: Boolean, hapticEnabled: Boolean) {
        if (soundEnabled && rowRayId != 0) safePlay(rowRayId, volume = 0.90f, rate = 1.0f)
        vibratePattern(hapticEnabled, longArrayOf(0, 25, 20, 45), intArrayOf(0, 160, 0, 210))
    }

    fun playCoin(soundEnabled: Boolean, hapticEnabled: Boolean) {
        if (soundEnabled && coinId != 0) safePlay(coinId, volume = 0.82f, rate = 0.98f + Random.nextFloat() * 0.12f)
        vibrate(hapticEnabled, millis = 18, amplitude = 95)
    }

    fun playRotate(soundEnabled: Boolean, hapticEnabled: Boolean) {
        if (soundEnabled && rotateId != 0) safePlay(rotateId, volume = 0.72f, rate = 1.0f)
        vibrate(hapticEnabled, millis = 12, amplitude = 75)
    }

    fun playIceCrack(soundEnabled: Boolean, hapticEnabled: Boolean) {
        if (soundEnabled && iceCrackId != 0) safePlay(iceCrackId, volume = 0.84f, rate = 0.95f + Random.nextFloat() * 0.12f)
        vibrate(hapticEnabled, millis = 20, amplitude = 125)
    }

    fun playButtonTap(soundEnabled: Boolean) {
        if (soundEnabled && tapId != 0) safePlay(tapId, volume = 0.55f, rate = 1.0f)
    }

    private fun safePlay(soundId: Int, volume: Float, rate: Float) {
        try {
            soundPool?.play(soundId, volume, volume, 1, 0, rate)
        } catch (_: Exception) {
        }
    }

    private fun vibrate(enabled: Boolean, millis: Long, amplitude: Int) {
        if (!enabled || vibrator == null || !vibrator.hasVibrator()) return
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val safeAmp = if (vibrator.hasAmplitudeControl()) amplitude.coerceIn(1, 255) else VibrationEffect.DEFAULT_AMPLITUDE
                vibrator.vibrate(VibrationEffect.createOneShot(millis, safeAmp))
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(millis)
            }
        } catch (_: Exception) {
        }
    }

    private fun vibratePattern(enabled: Boolean, timings: LongArray, amplitudes: IntArray) {
        if (!enabled || vibrator == null || !vibrator.hasVibrator()) return
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val effect = if (vibrator.hasAmplitudeControl()) {
                    VibrationEffect.createWaveform(timings, amplitudes, -1)
                } else {
                    VibrationEffect.createWaveform(timings, -1)
                }
                vibrator.vibrate(effect)
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(timings, -1)
            }
        } catch (_: Exception) {
        }
    }

    fun release() {
        isReleased = true
        scope.cancel()
        try {
            soundPool?.release()
            soundPool = null
        } catch (_: Exception) {
        }
    }
}

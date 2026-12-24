package com.example.util

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.util.Log
import com.example.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Ambient looping background music engine powered by MediaPlayer.
 * Automatically ramps volume between menu ambience, active gameplay, and
 * paused/end-of-round ducking, and pauses cleanly when the app goes to background.
 */
class BackgroundMusicPlayer(context: Context) {

    enum class PlaybackMood(val volumeFactor: Float) {
        MENU(0.55f),
        GAMEPLAY(0.85f),
        DUCKED(0.24f)
    }

    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private var mediaPlayer: MediaPlayer? = null
    private var fadeJob: Job? = null
    private var duckOverrideJob: Job? = null

    private var isEnabled: Boolean = true
    private var userVolume: Float = DEFAULT_USER_VOLUME
    private var isAppInForeground: Boolean = false
    private var currentMood: PlaybackMood = PlaybackMood.MENU
    private var currentVolume: Float = 0f
    private var currentPitch: Float = 1.0f
    private var isTemporarilyDucked: Boolean = false
    private var isReleased: Boolean = false

    companion object {
        private const val TAG = "BgMusicPlayer"
        // Base gain calibrated for the -15.4 dB mean loudness of bg_music_loop.ogg
        // so block placements and combo chimes stay crisp above the music.
        private const val BASE_GAIN = 0.42f
        const val DEFAULT_USER_VOLUME = 0.75f
        private const val FADE_STEPS = 12
        private const val FADE_DURATION_MS = 320L
    }

    private fun targetVolume(): Float {
        if (!isEnabled || !isAppInForeground) return 0f
        val moodFactor = if (isTemporarilyDucked) {
            minOf(currentMood.volumeFactor, PlaybackMood.DUCKED.volumeFactor)
        } else {
            currentMood.volumeFactor
        }
        return (BASE_GAIN * userVolume.coerceIn(0f, 1f) * moodFactor).coerceIn(0f, 1f)
    }

    private fun ensurePlayer(): MediaPlayer? {
        if (isReleased) return null
        mediaPlayer?.let { return it }
        return try {
            val attrs = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                .build()

            val afd = appContext.resources.openRawResourceFd(R.raw.bg_music_loop) ?: return null
            MediaPlayer().apply {
                setAudioAttributes(attrs)
                afd.use {
                    setDataSource(it.fileDescriptor, it.startOffset, it.length)
                }
                isLooping = true
                setVolume(0f, 0f)
                setOnErrorListener { mp, what, extra ->
                    Log.w(TAG, "MediaPlayer error what=$what extra=$extra; resetting")
                    try {
                        mp.release()
                    } catch (_: Exception) {
                    }
                    if (mediaPlayer === mp) {
                        mediaPlayer = null
                    }
                    true
                }
                prepare()
            }.also {
                mediaPlayer = it
            }
        } catch (e: Exception) {
            Log.w(TAG, "Unable to initialize background music: ${e.message}")
            null
        }
    }

    fun updateSettings(enabled: Boolean, volume: Float = userVolume) {
        val clamped = volume.coerceIn(0f, 1f)
        val changed = (isEnabled != enabled) || (userVolume != clamped)
        isEnabled = enabled
        userVolume = clamped
        if (changed) {
            syncPlaybackState()
        }
    }

    fun setMood(mood: PlaybackMood) {
        if (currentMood == mood) return
        currentMood = mood
        syncPlaybackState()
    }

    fun setRealmPitch(pitch: Float) {
        val clamped = pitch.coerceIn(0.84f, 1.18f)
        currentPitch = clamped
        val player = mediaPlayer ?: return
        if (!player.isPlaying) return
        applyPitchSafe(player, clamped)
    }

    private fun applyPitchSafe(player: MediaPlayer, pitch: Float) {
        try {
            val params = player.playbackParams
            params.setPitch(pitch)
            params.setSpeed(1.0f)
            player.playbackParams = params
        } catch (_: Exception) {
            // Some emulators/ROMs disallow runtime pitch shifting; fail silently.
        }
    }

    fun onAppForeground() {
        isAppInForeground = true
        syncPlaybackState()
    }

    fun onAppBackground() {
        isAppInForeground = false
        syncPlaybackState(immediatePause = true)
    }

    /**
     * Briefly lowers the background music so victory fanfares or game-over cadences stand out.
     */
    fun duckTemporarily(durationMs: Long = 1200L) {
        if (!isEnabled || !isAppInForeground || isReleased) return
        duckOverrideJob?.cancel()
        isTemporarilyDucked = true
        rampVolumeTo(targetVolume(), durationMs = 160L)
        duckOverrideJob = scope.launch {
            delay(durationMs)
            isTemporarilyDucked = false
            syncPlaybackState()
        }
    }

    private fun syncPlaybackState(immediatePause: Boolean = false) {
        if (isReleased) return
        val shouldPlay = isEnabled && isAppInForeground && userVolume > 0.01f

        if (!shouldPlay) {
            fadeJob?.cancel()
            val player = mediaPlayer ?: return
            if (immediatePause) {
                try {
                    if (player.isPlaying) player.pause()
                    currentVolume = 0f
                    player.setVolume(0f, 0f)
                } catch (_: Exception) {
                }
            } else {
                rampVolumeTo(0f, durationMs = 240L) {
                    try {
                        if (!isEnabled || !isAppInForeground || userVolume <= 0.01f) {
                            if (player.isPlaying) player.pause()
                        }
                    } catch (_: Exception) {
                    }
                }
            }
            return
        }

        val player = ensurePlayer() ?: return
        try {
            if (!player.isPlaying) {
                player.setVolume(currentVolume, currentVolume)
                player.start()
                applyPitchSafe(player, currentPitch)
            }
            rampVolumeTo(targetVolume(), durationMs = FADE_DURATION_MS)
        } catch (e: Exception) {
            Log.w(TAG, "Failed to start/resume background music: ${e.message}")
        }
    }

    private fun rampVolumeTo(target: Float, durationMs: Long, onComplete: (() -> Unit)? = null) {
        fadeJob?.cancel()
        val player = mediaPlayer ?: run {
            currentVolume = target
            onComplete?.invoke()
            return
        }
        val start = currentVolume
        if (kotlin.math.abs(target - start) < 0.005f) {
            currentVolume = target
            try {
                player.setVolume(target, target)
            } catch (_: Exception) {
            }
            onComplete?.invoke()
            return
        }

        val stepDelay = (durationMs / FADE_STEPS).coerceAtLeast(10L)
        fadeJob = scope.launch {
            for (step in 1..FADE_STEPS) {
                val fraction = step.toFloat() / FADE_STEPS
                val next = start + (target - start) * fraction
                currentVolume = next
                try {
                    player.setVolume(next, next)
                } catch (_: Exception) {
                    break
                }
                delay(stepDelay)
            }
            currentVolume = target
            try {
                player.setVolume(target, target)
            } catch (_: Exception) {
            }
            onComplete?.invoke()
        }
    }

    fun release() {
        isReleased = true
        fadeJob?.cancel()
        duckOverrideJob?.cancel()
        scope.cancel()
        try {
            mediaPlayer?.stop()
        } catch (_: Exception) {
        }
        try {
            mediaPlayer?.release()
        } catch (_: Exception) {
        }
        mediaPlayer = null
    }
}

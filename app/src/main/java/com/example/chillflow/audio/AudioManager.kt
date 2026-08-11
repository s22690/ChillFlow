package com.example.chillflow.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import androidx.annotation.RawRes
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import com.example.chillflow.R
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf

val LocalAudioManager = staticCompositionLocalOf<AudioManager> {
    error("No AudioManager provided")
}

/**
 * Identifiers for sound effects.
 */
enum class SfxId(@RawRes val resId: Int) {
    POP(R.raw.sfx_pop),
    RIPPLE(R.raw.sfx_ripple)
}

/**
 * Identifiers for background music tracks.
 */
enum class BgmId(@RawRes val resId: Int) {
    NONE(0),
    LOFI(R.raw.bg_lofi),
    RAIN(R.raw.bg_rain),
    SYNTH(R.raw.bg_synth)
}

/**
 * Manages background music via Media3 ExoPlayer and low-latency SFX via SoundPool.
 */
class AudioManager(private val context: Context) {
    private var exoPlayer: ExoPlayer? = null
    private var soundPool: SoundPool? = null
    private val sfxMap = mutableMapOf<SfxId, Int>()

    var bgmVolume by mutableFloatStateOf(0.7f)
        private set

    var sfxVolume by mutableFloatStateOf(0.8f)
        private set

    var currentBgm by mutableStateOf(BgmId.LOFI)
        private set

    var isMuted by mutableStateOf(false)
        private set

    init {
        initializeExoPlayer()
        initializeSoundPool()
        // Start with default BGM
        playBgm(currentBgm)
    }

    private fun initializeExoPlayer() {
        exoPlayer = ExoPlayer.Builder(context).build().apply {
            repeatMode = Player.REPEAT_MODE_ALL
            volume = if (isMuted) 0f else bgmVolume
        }
    }

    private fun initializeSoundPool() {
        val attributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
        
        soundPool = SoundPool.Builder()
            .setMaxStreams(10)
            .setAudioAttributes(attributes)
            .build()

        // Preload SFX
        SfxId.entries.forEach { sfx ->
            try {
                sfxMap[sfx] = soundPool?.load(context, sfx.resId, 1) ?: -1
            } catch (e: Exception) {
                // Resources might be missing in placeholder stage
            }
        }
    }

    /**
     * Plays a background music track.
     */
    fun playBgm(bgm: BgmId) {
        currentBgm = bgm
        if (bgm == BgmId.NONE) {
            exoPlayer?.stop()
            return
        }

        exoPlayer?.let { player ->
            try {
                val mediaItem = MediaItem.fromUri("android.resource://${context.packageName}/${bgm.resId}")
                player.setMediaItem(mediaItem)
                player.prepare()
                player.play()
            } catch (e: Exception) {
                // Handle missing resources
            }
        }
    }

    /**
     * Plays a sound effect once.
     */
    fun playSfx(sfx: SfxId) {
        if (isMuted) return
        val soundId = sfxMap[sfx] ?: return
        if (soundId != -1) {
            soundPool?.play(soundId, sfxVolume, sfxVolume, 1, 0, 1f)
        }
    }

    /**
     * Updates BGM volume (0.0 to 1.0).
     */
    fun updateBgmVolume(volume: Float) {
        bgmVolume = volume.coerceIn(0f, 1f)
        if (!isMuted) {
            exoPlayer?.volume = bgmVolume
        }
    }

    /**
     * Updates SFX volume (0.0 to 1.0).
     */
    fun updateSfxVolume(volume: Float) {
        sfxVolume = volume.coerceIn(0f, 1f)
    }

    /**
     * Toggles mute state.
     */
    fun toggleMute() {
        isMuted = !isMuted
        exoPlayer?.volume = if (isMuted) 0f else bgmVolume
    }

    /**
     * Stops all playback and releases resources.
     */
    fun release() {
        exoPlayer?.release()
        exoPlayer = null
        soundPool?.release()
        soundPool = null
        sfxMap.clear()
    }
}

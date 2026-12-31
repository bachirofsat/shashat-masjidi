package dz.masjidi.screen.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.Uri
import dz.masjidi.screen.R
import java.io.File

class AdhanPlayer(private val context: Context) {
    private var mediaPlayer: MediaPlayer? = null

    val isPlaying: Boolean
        get() = try {
            mediaPlayer?.isPlaying == true
        } catch (_: Exception) {
            false
        }

    fun playAdhan(
        isFajr: Boolean,
        volume: Float,
        customRegularPath: String?,
        customFajrPath: String?,
        onComplete: () -> Unit = {}
    ) {
        stop()
        val vol = volume.coerceIn(0f, 1f)
        val customPath = if (isFajr) customFajrPath ?: customRegularPath else customRegularPath
        val customFile = customPath?.takeIf { it.isNotBlank() }?.let { File(it) }?.takeIf { it.exists() && it.length() > 0 }

        try {
            val mp = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                if (customFile != null) {
                    setDataSource(context, Uri.fromFile(customFile))
                } else {
                    val resId = if (isFajr) R.raw.adhan_fajr else R.raw.adhan_regular
                    val afd = context.resources.openRawResourceFd(resId)
                    setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                    afd.close()
                }
                setVolume(vol, vol)
                setOnCompletionListener {
                    stop()
                    onComplete()
                }
                setOnErrorListener { _, _, _ ->
                    stop()
                    onComplete()
                    true
                }
                prepare()
                start()
            }
            mediaPlayer = mp
        } catch (_: Exception) {
            stop()
            onComplete()
        }
    }

    fun playAlertChime(volume: Float) {
        val vol = (volume * 0.85f).coerceIn(0.1f, 1f)
        try {
            val mp = MediaPlayer()
            mp.setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            )
            val afd = context.resources.openRawResourceFd(R.raw.alert_chime)
            mp.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
            afd.close()
            mp.setVolume(vol, vol)
            mp.setOnCompletionListener {
                try {
                    it.release()
                } catch (_: Exception) {
                }
            }
            mp.prepare()
            mp.start()
        } catch (_: Exception) {
        }
    }

    fun setVolume(volume: Float) {
        val vol = volume.coerceIn(0f, 1f)
        try {
            mediaPlayer?.setVolume(vol, vol)
        } catch (_: Exception) {
        }
    }

    fun stop() {
        try {
            mediaPlayer?.let {
                if (it.isPlaying) it.stop()
                it.reset()
                it.release()
            }
        } catch (_: Exception) {
        } finally {
            mediaPlayer = null
        }
    }
}

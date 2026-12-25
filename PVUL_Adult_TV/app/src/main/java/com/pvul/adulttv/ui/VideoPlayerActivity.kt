package com.pvul.adulttv.ui

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.WindowManager
import android.widget.FrameLayout
import android.widget.TextView
import android.widget.Toast
import androidx.media3.common.MediaItem
import androidx.media3.common.MimeTypes
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.ui.PlayerView

class VideoPlayerActivity : Activity() {
    private var player: ExoPlayer? = null
    private var mediaUrl: String = ""
    private var sourcePage: String = ""
    private var titleText: String = ""
    private var errorDialogVisible = false
    private val playbackPrefs by lazy { getSharedPreferences("pashxxx_playback", MODE_PRIVATE) }
    private val progressKey by lazy { "position_" + java.security.MessageDigest.getInstance("SHA-256").digest(mediaUrl.toByteArray()).joinToString("") { "%02x".format(it) } }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        mediaUrl = intent.getStringExtra("url").orEmpty()
        if (mediaUrl.isBlank()) {
            finish()
            return
        }
        titleText = intent.getStringExtra("title").orEmpty()
        sourcePage = intent.getStringExtra("page_url").orEmpty()

        val root = FrameLayout(this)
        val view = PlayerView(this).apply {
            useController = true
            controllerAutoShow = true
            setShowBuffering(PlayerView.SHOW_BUFFERING_ALWAYS)
            setKeepContentOnPlayerReset(true)
            // Media3 controller buttons must be reachable with a Fire TV DPAD.
            isFocusable = true
            isFocusableInTouchMode = true
            descendantFocusability = android.view.ViewGroup.FOCUS_AFTER_DESCENDANTS
        }
        root.addView(view, FrameLayout.LayoutParams(-1, -1))
        root.addView(TextView(this).apply {
            text = titleText
            setTextColor(0xffffffff.toInt())
            textSize = 15f
            setPadding(24, 16, 24, 16)
            setBackgroundColor(0x66000000)
        }, FrameLayout.LayoutParams(-1, FrameLayout.LayoutParams.WRAP_CONTENT))
        setContentView(root)
        view.post { view.requestFocus() }

        val httpFactory = DefaultHttpDataSource.Factory()
            .setUserAgent("Mozilla/5.0 (Linux; Android TV) AppleWebKit/537.36 Chrome/120.0 Safari/537.36")
            .setConnectTimeoutMs(15000)
            .setReadTimeoutMs(30000)
            .setAllowCrossProtocolRedirects(true)
            .setDefaultRequestProperties(buildMap {
                if (sourcePage.isNotBlank()) put("Referer", sourcePage)
                put("Accept", "*/*")
            })

        player = ExoPlayer.Builder(this)
            .setMediaSourceFactory(DefaultMediaSourceFactory(httpFactory))
            .build()
            .also { exo ->
                view.player = exo
                exo.addListener(object : Player.Listener {
                    override fun onPlayerError(error: PlaybackException) {
                        showPlaybackError(error)
                    }
                    override fun onPlaybackStateChanged(playbackState: Int) {
                        if (playbackState == Player.STATE_ENDED) {
                            val entries = runCatching { org.json.JSONArray(playbackPrefs.getString("continue_list", "[]")) }.getOrElse { org.json.JSONArray() }
                            val remaining = org.json.JSONArray()
                            for (i in 0 until entries.length()) {
                                val item = entries.optJSONObject(i) ?: continue
                                if (item.optString("page_url") != sourcePage) remaining.put(item)
                            }
                            val edit = playbackPrefs.edit().remove(progressKey).putString("continue_list", remaining.toString())
                            val last = runCatching { org.json.JSONObject(playbackPrefs.getString("continue_entry", "{}").orEmpty()) }.getOrNull()
                            if (last?.optString("page_url") == sourcePage) edit.remove("continue_entry")
                            edit.apply()
                        }
                    }
                })
                prepareAndPlay(exo)
            }
    }

    private fun prepareAndPlay(exo: ExoPlayer) {
        val itemBuilder = MediaItem.Builder().setUri(Uri.parse(mediaUrl))
        if (mediaUrl.substringBefore('?').endsWith(".m3u8", ignoreCase = true)) {
            itemBuilder.setMimeType(MimeTypes.APPLICATION_M3U8)
        } else if (mediaUrl.substringBefore('?').endsWith(".mp4", ignoreCase = true)) {
            itemBuilder.setMimeType(MimeTypes.VIDEO_MP4)
        }
        exo.setMediaItem(itemBuilder.build())
        exo.prepare()
        val savedPosition = playbackPrefs.getLong(progressKey, 0L)
        if (savedPosition > 10_000L) exo.seekTo(savedPosition)
        exo.playWhenReady = true
    }

    private fun showPlaybackError(error: PlaybackException) {
        if (isFinishing || isDestroyed || errorDialogVisible) return
        errorDialogVisible = true
        AlertDialog.Builder(this)
            .setTitle(AppLanguage.text(this, "playback_error"))
            .setMessage(
                AppLanguage.text(this, "playback_error_message") + " (" + error.errorCodeName + ")"
            )
            .setNegativeButton(AppLanguage.text(this, "close")) { _, _ -> finish() }
            .setNeutralButton(AppLanguage.text(this, "retry")) { _, _ ->
                errorDialogVisible = false
                player?.let { prepareAndPlay(it) }
            }
            .setPositiveButton(AppLanguage.text(this, "open_site")) { _, _ -> openSourcePage() }
            .setOnCancelListener { errorDialogVisible = false }
            .show()
    }

    private fun openSourcePage() {
        if (sourcePage.isBlank()) {
            finish()
            return
        }
        startActivity(
            Intent(this, OfficialPlaybackActivity::class.java)
                .putExtra(OfficialPlaybackActivity.EXTRA_URL, sourcePage)
                .putExtra(OfficialPlaybackActivity.EXTRA_TITLE, titleText)
        )
        finish()
    }

    private fun savePlaybackPosition() {
        val exo = player ?: return
        if (exo.playbackState == Player.STATE_ENDED) {
            playbackPrefs.edit().remove(progressKey).apply()
            return
        }
        val position = exo.currentPosition
        if (position > 10_000L) {
            val entry = org.json.JSONObject()
                .put("url", mediaUrl)
                .put("page_url", sourcePage)
                .put("title", titleText)
                .put("position", position)
            val entries = runCatching { org.json.JSONArray(playbackPrefs.getString("continue_list", "[]")) }.getOrElse { org.json.JSONArray() }
            val updated = org.json.JSONArray().put(entry)
            for (i in 0 until entries.length()) {
                val previous = entries.optJSONObject(i) ?: continue
                if (previous.optString("page_url") != sourcePage && updated.length() < 30) updated.put(previous)
            }
            playbackPrefs.edit()
                .putLong(progressKey, position)
                .putString("continue_entry", entry.toString())
                .putString("continue_list", updated.toString())
                .apply()
        }
    }

    override fun onPause() {
        savePlaybackPosition()
        super.onPause()
    }

    override fun onStop() {
        savePlaybackPosition()
        player?.release()
        player = null
        super.onStop()
    }

    override fun onDestroy() {
        window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        super.onDestroy()
    }
}

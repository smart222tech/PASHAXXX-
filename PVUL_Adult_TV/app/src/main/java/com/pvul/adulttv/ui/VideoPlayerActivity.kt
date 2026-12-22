package com.pvul.adulttv.ui
import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.TextView
import android.widget.Toast
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.ui.PlayerView

class VideoPlayerActivity:Activity() {
 private var player:ExoPlayer?=null
 private var sourcePage:String=""
 private var titleText:String=""
 override fun onCreate(savedInstanceState:Bundle?) {
  super.onCreate(savedInstanceState)
  val url=intent.getStringExtra("url") ?: run{finish();return}
  titleText=intent.getStringExtra("title").orEmpty()
  sourcePage=intent.getStringExtra("page_url").orEmpty()
  val root=FrameLayout(this);val view=PlayerView(this)
  root.addView(view,FrameLayout.LayoutParams(-1,-1))
  root.addView(TextView(this).apply{text=titleText;setTextColor(0xffffffff.toInt());textSize=15f;setPadding(24,16,24,16)},FrameLayout.LayoutParams(-1,ViewGroup.LayoutParams.WRAP_CONTENT))
  setContentView(root)
  val httpFactory=DefaultHttpDataSource.Factory()
   .setUserAgent("Mozilla/5.0 (Linux; Android TV) AppleWebKit/537.36 Chrome/120.0 Safari/537.36")
   .setDefaultRequestProperties(if(sourcePage.isNotBlank()) mapOf("Referer" to sourcePage) else emptyMap())
  player=ExoPlayer.Builder(this).setMediaSourceFactory(DefaultMediaSourceFactory(httpFactory)).build().also{p->
   view.player=p
   p.addListener(object:Player.Listener {
    override fun onPlayerError(error:PlaybackException) {
     if(isFinishing || isDestroyed) return
     AlertDialog.Builder(this@VideoPlayerActivity).setTitle("Не удалось воспроизвести")
      .setMessage("Сайт отклонил прямой запрос или использует формат/защиту, которые этот плеер не поддерживает. Можно открыть исходную страницу в браузере устройства.")
      .setNegativeButton("Закрыть"){_,_->finish()}
      .setPositiveButton("Открыть на сайте"){_,_->openSourcePage()}
      .setOnCancelListener{finish()}.show()
    }
   })
   p.setMediaItem(MediaItem.fromUri(url));p.prepare();p.playWhenReady=true
  }
 }
 private fun openSourcePage() {
  if(sourcePage.isBlank()){finish();return}
  runCatching{startActivity(Intent(Intent.ACTION_VIEW,Uri.parse(sourcePage)))}.onFailure{Toast.makeText(this,"Не найден браузер для открытия страницы",Toast.LENGTH_LONG).show()}
  finish()
 }
 override fun onStop(){player?.release();player=null;super.onStop()}
}
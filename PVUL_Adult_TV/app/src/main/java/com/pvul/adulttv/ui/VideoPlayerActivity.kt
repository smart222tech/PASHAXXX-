package com.pvul.adulttv.ui
import android.app.Activity
import android.os.Bundle
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.TextView
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView

class VideoPlayerActivity:Activity() {
 private var player:ExoPlayer?=null
 override fun onCreate(savedInstanceState:Bundle?) {
  super.onCreate(savedInstanceState)
  val url=intent.getStringExtra("url") ?: run{finish();return}
  val title=intent.getStringExtra("title").orEmpty()
  val root=FrameLayout(this);val view=PlayerView(this)
  root.addView(view,FrameLayout.LayoutParams(-1,-1))
  root.addView(TextView(this).apply{text=title;setTextColor(0xffffffff.toInt());textSize=15f;setPadding(24,16,24,16)},FrameLayout.LayoutParams(-1,ViewGroup.LayoutParams.WRAP_CONTENT))
  setContentView(root)
  player=ExoPlayer.Builder(this).build().also{view.player=it;it.setMediaItem(MediaItem.fromUri(url));it.prepare();it.playWhenReady=true}
 }
 override fun onStop(){player?.release();player=null;super.onStop()}
}
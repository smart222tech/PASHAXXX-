package com.pvul.adulttv
import android.app.*
import android.content.*
import android.net.Uri
object ExternalPlayerLauncher{
 fun launch(a:Activity,url:String,pkg:String?,referer:String,ua:String){val i=Intent(Intent.ACTION_VIEW).apply{setDataAndType(Uri.parse(url),"video/*");if(pkg!=null)setPackage(pkg);putExtra("headers",hashMapOf("Referer" to referer,"User-Agent" to ua));addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)}
  try{a.startActivity(if(pkg==null)Intent.createChooser(i,"Choose video player") else i)}catch(e:Exception){AlertDialog.Builder(a).setMessage("Player not installed. Install VLC / MX Player or choose built-in playback.").setPositiveButton("OK",null).show()}
 }
}
package com.pvul.adulttv
object VideoInterceptor{
 private val extensions=listOf(".m3u8",".mpd",".mp4",".webm",".ts")
 fun candidate(url:String,accept:String?):Boolean{val u=url.substringBefore("?").lowercase();val a=accept.orEmpty().lowercase();return (extensions.any{u.endsWith(it)}||a.contains("video/")||a.contains("mpegurl")||a.contains("dash+xml"))&&(u.startsWith("http://")||u.startsWith("https://"))}
}
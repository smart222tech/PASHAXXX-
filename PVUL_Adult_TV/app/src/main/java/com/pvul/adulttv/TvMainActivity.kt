package com.pvul.adulttv
import android.app.*
import android.os.Bundle
import android.view.*
import android.webkit.*
import android.widget.*
import android.graphics.Color
import android.net.Uri
import android.util.Log
import androidx.media3.common.*
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.ui.PlayerView

class TvMainActivity:Activity(){
 private lateinit var p:TvSettings; private lateinit var web:WebView; private lateinit var root:LinearLayout; private lateinit var status:TextView; private lateinit var play:Button
 private var exo:ExoPlayer?=null;private var playerView:PlayerView?=null;private var candidate:String?=null;private var blocked=0
 private val sites=linkedMapOf("Pornhub" to "https://www.pornhub.com/","XVideos" to "https://www.xvideos.com/","xHamster" to "https://xhamster.com/","XNXX" to "https://www.xnxx.com/","RedTube" to "https://www.redtube.com/","YouPorn" to "https://www.youporn.com/","Tube8" to "https://www.tube8.com/")
 override fun onCreate(b:Bundle?){super.onCreate(b);p=TvSettings(this);ui();setupWeb();load(p.url)}
 private fun btn(s:String,f:()->Unit)=Button(this).apply{text=s;isAllCaps=false;isFocusable=true;setTextColor(-1);setBackgroundColor(0xff263c55.toInt());setOnClickListener{f()};setOnFocusChangeListener{v,x->v.setBackgroundColor(if(x)0xff1875bd.toInt() else 0xff263c55.toInt())}}
 private fun ui(){root=LinearLayout(this).apply{orientation=1;setBackgroundColor(0xff101722.toInt())}
  val h=LinearLayout(this).apply{gravity=Gravity.CENTER_VERTICAL};h.addView(TextView(this).apply{text="PVUL • ADULT TV";textSize=21f;setTextColor(-1);setPadding(16,8,16,8)},LinearLayout.LayoutParams(0,58,1f));h.addView(btn("MENU"){menu()});root.addView(h)
  val r=LinearLayout(this);sites.forEach{(n,u)->r.addView(btn(n){load(u)})};root.addView(HorizontalScrollView(this).apply{addView(r)},LinearLayout.LayoutParams(-1,58))
  play=btn("PLAY DETECTED VIDEO"){candidate?.let{playVideo(it)}}.apply{visibility=View.GONE};root.addView(play)
  frame=FrameLayout(this);root.addView(frame,LinearLayout.LayoutParams(-1,0,1f))
  val foot=LinearLayout(this).apply{gravity=Gravity.CENTER_VERTICAL};foot.addView(btn("BACK"){back()});foot.addView(btn("HOME"){load(p.url)});foot.addView(btn("RELOAD"){web.reload()})
  status=TextView(this).apply{setTextColor(-1);text="Ready";setPadding(12,8,12,8)};foot.addView(status,LinearLayout.LayoutParams(0,-2,1f));root.addView(foot);setContentView(root)
 }
 private lateinit var frame:FrameLayout
 private fun setupWeb(){web=WebView(this).apply{isFocusable=true;isFocusableInTouchMode=true;settings.javaScriptEnabled=p.js;settings.domStorageEnabled=true;settings.mediaPlaybackRequiresUserGesture=!p.autoplay;settings.setSupportMultipleWindows(false);settings.javaScriptCanOpenWindowsAutomatically=false}
  CookieManager.getInstance().setAcceptCookie(true);CookieManager.getInstance().setAcceptThirdPartyCookies(web,true)
  web.addJavascriptInterface(object{@JavascriptInterface fun video(u:String){runOnUiThread{detect(u)}}},"PVUL")
  web.webViewClient=object:WebViewClient(){
   override fun shouldOverrideUrlLoading(v:WebView,r:WebResourceRequest):Boolean{val u=r.url;if(u.scheme!="http"&&u.scheme!="https"){deny("Unsupported link");return true};if(!p.allowed(u.host.orEmpty())){deny("Domain blocked: "+u.host);return true};return false}
   override fun onPageFinished(v:WebView,u:String){status.text="Ready • blocked: "+blocked;focusJs()}
   override fun shouldInterceptRequest(v:WebView,r:WebResourceRequest):WebResourceResponse?{val host=r.url.host.orEmpty();if(p.blocked(host)){blocked++;Log.d("TVWebShell","Blocked "+host);return WebResourceResponse("text/plain","utf-8",null)};val u=r.url.toString();if(VideoInterceptor.candidate(u,r.requestHeaders["Accept"]))runOnUiThread{detect(u)};return super.shouldInterceptRequest(v,r)}
  }
  web.webChromeClient=object:WebChromeClient(){
   override fun onCreateWindow(v:WebView,d:Boolean,g:Boolean,m:android.os.Message):Boolean{deny("Popup blocked");return false}
   override fun onJsAlert(v:WebView,u:String,m:String,r:JsResult):Boolean{if(p.dialogs)AlertDialog.Builder(this@TvMainActivity).setMessage(m).setPositiveButton("OK"){_,_->r.confirm()}.show() else r.cancel();return true}
   override fun onJsConfirm(v:WebView,u:String,m:String,r:JsResult):Boolean{if(p.dialogs)AlertDialog.Builder(this@TvMainActivity).setMessage(m).setPositiveButton("OK"){_,_->r.confirm()}.setNegativeButton("Cancel"){_,_->r.cancel()}.show() else r.cancel();return true}
   override fun onJsPrompt(v:WebView,u:String,m:String,d:String,r:JsPromptResult):Boolean{if(!p.dialogs){r.cancel();return true};val input=EditText(this@TvMainActivity).apply{setText(d)};AlertDialog.Builder(this@TvMainActivity).setTitle(m).setView(input).setPositiveButton("OK"){_,_->r.confirm(input.text.toString())}.setNegativeButton("Cancel"){_,_->r.cancel()}.show();return true}
   override fun onShowCustomView(v:View,c:CustomViewCallback){frame.addView(v,FrameLayout.LayoutParams(-1,-1));v.requestFocus()}
   override fun onHideCustomView(){if(frame.childCount>1)frame.removeViews(1,frame.childCount-1);web.requestFocus()}
  };frame.addView(web,FrameLayout.LayoutParams(-1,-1))
 }
 private fun deny(s:String){blocked++;status.text=s+" • blocked: "+blocked;Toast.makeText(this,s,Toast.LENGTH_SHORT).show();Log.i("TVWebShell",s)}
 private fun detect(u:String){if(!VideoInterceptor.candidate(u,null))return;candidate=u;play.visibility=View.VISIBLE;status.text="Video stream detected • press OK"}
 private fun focusJs(){val js="""(function(){if(window.__tvf)return;window.__tvf=1;var s=document.createElement('style');s.textContent=':focus{outline:4px solid #35a7ff!important;outline-offset:3px!important}';document.head.appendChild(s);window.open=function(){return null};document.addEventListener('keydown',function(e){var m={ArrowUp:0,ArrowDown:1,ArrowLeft:2,ArrowRight:3},d=m[e.key];if(d===undefined)return;var a=[...document.querySelectorAll('a[href],button,input,select,textarea,[role=button],[tabindex]')].filter(x=>{var r=x.getBoundingClientRect(),c=getComputedStyle(x);return r.width&&r.height&&c.display!=='none'&&c.visibility!=='hidden'});if(!a.length)return;var c=document.activeElement;if(!a.includes(c)){a[0].focus();e.preventDefault();return}var r=c.getBoundingClientRect(),x=r.left+r.width/2,y=r.top+r.height/2,b=null,z=1e15;a.forEach(n=>{if(n===c)return;var q=n.getBoundingClientRect(),dx=q.left+q.width/2-x,dy=q.top+q.height/2-y,f=[-dy,dy,-dx,dx][d];if(f<=0)return;var side=d<2?Math.abs(dx):Math.abs(dy),v=f+side*2;if(v<z){z=v;b=n}});if(b){b.focus();b.scrollIntoView({block:'nearest'})}else if(d<2)scrollBy(0,d===1?innerHeight*.6:-innerHeight*.6);e.preventDefault();e.stopPropagation()},true)})();""";web.evaluateJavascript(js,null);val overlayJs="(function(){var s="+org.json.JSONObject.quote(p.css.joinToString(","))+";if(!s)return;function clean(){try{document.querySelectorAll(s).forEach(function(n){n.remove()})}catch(e){}}clean();new MutationObserver(clean).observe(document.documentElement,{childList:true,subtree:true})})()";web.evaluateJavascript(overlayJs,null)}
 private fun load(u:String){if(!p.allowed(Uri.parse(u).host.orEmpty())){deny("Domain not allowed");return};candidate=null;play.visibility=View.GONE;web.loadUrl(u)}
 private fun back(){if(exo!=null){stopPlayer();return};if(web.canGoBack())web.goBack() else AlertDialog.Builder(this).setTitle("Exit PVUL?").setPositiveButton("Exit"){_,_->finish()}.setNegativeButton("Stay",null).show()}
 private fun menu(){val a=arrayOf("Settings","Reload page","Home page","Blocked attempts: "+blocked,"Exit");AlertDialog.Builder(this).setTitle("PVUL Menu").setItems(a){_,i->when(i){0->SettingsScreen(this,p){web.clearCache(true);CookieManager.getInstance().removeAllCookies(null);CookieManager.getInstance().flush();status.text="Cookies and cache cleared"}.show{web.settings.javaScriptEnabled=p.js;web.settings.mediaPlaybackRequiresUserGesture=!p.autoplay;web.settings.textZoom=p.zoom;load(p.url)};1->web.reload();2->load(p.url);4->finish()}}.show()}
 private fun playVideo(u:String){when(p.player){"vlc"->ExternalPlayerLauncher.launch(this,u,"org.videolan.vlc",web.url.orEmpty(),web.settings.userAgentString);"mx"->ExternalPlayerLauncher.launch(this,u,"com.mxtech.videoplayer.ad",web.url.orEmpty(),web.settings.userAgentString);"chooser"->ExternalPlayerLauncher.launch(this,u,null,web.url.orEmpty(),web.settings.userAgentString);else->internal(u)}}
 private fun internal(u:String){stopPlayer();val h=mutableMapOf("Referer" to web.url.orEmpty(),"User-Agent" to web.settings.userAgentString);CookieManager.getInstance().getCookie(u)?.let{h["Cookie"]=it};val ds=DefaultHttpDataSource.Factory().setDefaultRequestProperties(h);val x=ExoPlayer.Builder(this).setMediaSourceFactory(DefaultMediaSourceFactory(this).setDataSourceFactory(ds)).build();exo=x;val v=PlayerView(this).apply{player=x;useController=true};playerView=v;root.addView(v,2,LinearLayout.LayoutParams(-1,0,1f));x.addListener(object:Player.Listener{override fun onPlayerError(e:PlaybackException){status.text="DRM / format / access denied. Continue on website.";stopPlayer()}});x.setMediaItem(MediaItem.fromUri(u));x.prepare();x.play();v.requestFocus()}
 private fun stopPlayer(){exo?.release();exo=null;playerView?.let{root.removeView(it)};playerView=null}
 override fun dispatchKeyEvent(e:KeyEvent):Boolean{if(e.action==KeyEvent.ACTION_DOWN)when(e.keyCode){KeyEvent.KEYCODE_BACK->{back();return true};KeyEvent.KEYCODE_MENU,KeyEvent.KEYCODE_SETTINGS->{menu();return true};KeyEvent.KEYCODE_DPAD_CENTER,KeyEvent.KEYCODE_ENTER->{if(e.repeatCount>0){menu();return true}};KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE,KeyEvent.KEYCODE_MEDIA_PLAY,KeyEvent.KEYCODE_MEDIA_PAUSE->{exo?.let{if(it.isPlaying)it.pause() else it.play()}?:web.evaluateJavascript("var v=document.querySelector('video');if(v){v.paused?v.play():v.pause()}",null);return true};KeyEvent.KEYCODE_MEDIA_FAST_FORWARD->{exo?.let{it.seekTo(it.currentPosition+15000)};return exo!=null};KeyEvent.KEYCODE_MEDIA_REWIND->{exo?.let{it.seekTo((it.currentPosition-15000).coerceAtLeast(0))};return exo!=null}};return super.dispatchKeyEvent(e)}
 override fun onDestroy(){stopPlayer();web.removeJavascriptInterface("PVUL");web.stopLoading();web.loadUrl("about:blank");web.destroy();super.onDestroy()}
}
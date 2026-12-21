package com.pvul.adulttv;

import android.app.*;
import android.os.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.net.Uri;
import android.view.*;
import android.view.inputmethod.*;
import android.webkit.*;
import android.widget.*;
import android.graphics.Bitmap;
import androidx.media3.common.MediaItem;
import androidx.media3.common.Player;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.media3.datasource.DefaultHttpDataSource;
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory;
import androidx.media3.ui.PlayerView;
import java.util.*;

public class MainActivity extends Activity {
    private static final String[] NAMES={"Pornhub","XVideos","xHamster","XNXX","RedTube","YouPorn","Tube8"};
    private static final String[] URLS={"https://www.pornhub.com/","https://www.xvideos.com/","https://xhamster.com/","https://www.xnxx.com/","https://www.redtube.com/","https://www.youporn.com/","https://www.tube8.com/"};
    private static final String PREF="pvul_tv_settings";
    private WebView web;
    private FrameLayout root, webFrame, playerFrame;
    private LinearLayout top, bottom;
    private TextView status, openVideo;
    private PlayerView playerView;
    private ExoPlayer player;
    private String currentUrl=URLS[0], candidateUrl="";
    private String playerMode="internal";
    private boolean playerVisible=false, tvMode=false;
    private View customView;
    private WebChromeClient.CustomViewCallback customViewCallback;
    private final HashSet<String> blockedHosts=new HashSet<>(Arrays.asList(
      "doubleclick.net","googlesyndication.com","googleadservices.com","adservice.google.com",
      "popads.net","popcash.net","trafficjunky.net","exoclick.com","juicyads.com"," adsterra.com",
      "propellerads.com","onclickalgo.com","exoclick.com","adnxs.com","taboola.com","outbrain.com"
    ));

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        tvMode=getPackageManager().hasSystemFeature(PackageManager.FEATURE_LEANBACK) || !getPackageManager().hasSystemFeature(PackageManager.FEATURE_TOUCHSCREEN);
        playerMode=getPreferences(0).getString("player","internal");
        buildUi(); setupWeb(); loadSite(URLS[0]);
    }

    private void buildUi() {
        root=new FrameLayout(this); root.setBackgroundColor(Color.rgb(12,14,18));
        LinearLayout shell=new LinearLayout(this); shell.setOrientation(LinearLayout.VERTICAL); root.addView(shell,new FrameLayout.LayoutParams(-1,-1));
        top=new LinearLayout(this); top.setGravity(Gravity.CENTER_VERTICAL); top.setPadding(16,8,16,8); top.setBackgroundColor(Color.rgb(24,28,36));
        TextView brand=label("PVUL  •  ADULT TV",20,true); top.addView(brand,new LinearLayout.LayoutParams(0,58,1));
        Button settings=button("⚙ Settings"); settings.setOnClickListener(v->showSettings()); top.addView(settings);
        shell.addView(top);
        HorizontalScrollView hs=new HorizontalScrollView(this); hs.setHorizontalScrollBarEnabled(false);
        LinearLayout sites=new LinearLayout(this); sites.setPadding(8,5,8,5); sites.setOrientation(LinearLayout.HORIZONTAL);
        for(int i=0;i<NAMES.length;i++){ final int n=i; Button b=button(NAMES[i]); b.setOnClickListener(v->loadSite(URLS[n])); sites.addView(b,new LinearLayout.LayoutParams(-2,52)); }
        hs.addView(sites); shell.addView(hs);
        webFrame=new FrameLayout(this); shell.addView(webFrame,new LinearLayout.LayoutParams(-1,0,1));
        bottom=new LinearLayout(this); bottom.setGravity(Gravity.CENTER_VERTICAL); bottom.setPadding(10,6,10,6); bottom.setBackgroundColor(Color.rgb(24,28,36));
        Button back=button("◀ Back"); back.setOnClickListener(v->goBack());
        Button home=button("⌂ Home"); home.setOnClickListener(v->loadSite(currentUrl));
        Button refresh=button("↻ Reload"); refresh.setOnClickListener(v->web.reload());
        openVideo=label("▶ Open video in player",15,true); openVideo.setPadding(18,10,18,10); openVideo.setFocusable(true); openVideo.setBackground(makeFocusBg()); openVideo.setVisibility(View.GONE); openVideo.setOnClickListener(v->playCandidate());
        bottom.addView(back); bottom.addView(home); bottom.addView(refresh); bottom.addView(openVideo,new LinearLayout.LayoutParams(0,-2,1));
        shell.addView(bottom);
        status=label("Ready",12,false); status.setPadding(12,4,12,4); status.setTextColor(Color.LTGRAY); shell.addView(status);
        setContentView(root);
        if(tvMode) { settings.requestFocus(); }
    }

    private TextView label(String s,int size,boolean bold){ TextView t=new TextView(this); t.setText(s); t.setTextColor(Color.WHITE); t.setTextSize(size); if(bold)t.setTypeface(null,Typeface.BOLD); t.setGravity(Gravity.CENTER_VERTICAL); return t; }
    private Button button(String s){ Button b=new Button(this); b.setText(s); b.setTextColor(Color.WHITE); b.setTextSize(14); b.setAllCaps(false); b.setFocusable(true); b.setBackground(makeFocusBg()); return b; }
    private android.graphics.drawable.Drawable makeFocusBg(){
        android.graphics.drawable.StateListDrawable d=new android.graphics.drawable.StateListDrawable();
        android.graphics.drawable.GradientDrawable f=new android.graphics.drawable.GradientDrawable(); f.setColor(Color.rgb(44,95,160)); f.setCornerRadius(10);
        android.graphics.drawable.GradientDrawable n=new android.graphics.drawable.GradientDrawable(); n.setColor(Color.rgb(38,43,53)); n.setCornerRadius(10);
        d.addState(new int[]{android.R.attr.state_focused},f); d.addState(new int[]{},n); return d;
    }

    private void setupWeb(){
        web=new WebView(this); web.setBackgroundColor(Color.BLACK); web.setFocusable(true); web.setFocusableInTouchMode(true);
        WebSettings s=web.getSettings(); s.setJavaScriptEnabled(true); s.setDomStorageEnabled(true); s.setDatabaseEnabled(true);
        s.setMediaPlaybackRequiresUserGesture(false); s.setSupportMultipleWindows(false); s.setJavaScriptCanOpenWindowsAutomatically(false);
        s.setLoadsImagesAutomatically(true); s.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        CookieManager.getInstance().setAcceptCookie(true); CookieManager.getInstance().setAcceptThirdPartyCookies(web,true);
        web.addJavascriptInterface(new VideoBridge(),"PVUL");
        web.setWebViewClient(new WebViewClient(){
            @Override public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r){
                Uri u=r.getUrl(); String scheme=u.getScheme()==null?"":u.getScheme();
                if(!scheme.equals("http")&&!scheme.equals("https")) return true;
                String host=u.getHost()==null?"":u.getHost().toLowerCase(Locale.ROOT);
                if(!isAllowed(host)){ status.setText("External link blocked"); return true; }
                currentUrl=u.toString(); return false;
            }
            @Override public void onPageStarted(WebView v,String url,Bitmap icon){currentUrl=url; status.setText("Loading  •  "+url);}
            @Override public void onPageFinished(WebView v,String url){status.setText("Ready  •  "+url); injectVideoProbe();}
            @Override public WebResourceResponse shouldInterceptRequest(WebView v,WebResourceRequest r){
                Uri u=r.getUrl(); String host=u.getHost()==null?"":u.getHost().toLowerCase(Locale.ROOT);
                if(isAdHost(host)) return new WebResourceResponse("text/plain","utf-8",null);
                return super.shouldInterceptRequest(v,r);
            }
        });
        web.setWebChromeClient(new WebChromeClient(){
            @Override public boolean onCreateWindow(WebView view,boolean dialog,boolean userGesture,android.os.Message resultMsg){ status.setText("Popup blocked"); return false; }
            @Override public void onShowCustomView(View view,CustomViewCallback callback){
                if(customView!=null){callback.onCustomViewHidden();return;}
                customView=view; customViewCallback=callback;
                root.addView(view,new FrameLayout.LayoutParams(-1,-1));
                view.setFocusable(true); view.requestFocus(); status.setText("Fullscreen website video  •  Back to return");
            }
            @Override public void onHideCustomView(){
                if(customView!=null){root.removeView(customView);customView=null;}
                if(customViewCallback!=null){customViewCallback.onCustomViewHidden();customViewCallback=null;}
                if(web!=null)web.requestFocus();
            }
            @Override public void onProgressChanged(WebView view,int progress){ if(progress==100) injectVideoProbe(); }
        });
        webFrame.addView(web,new FrameLayout.LayoutParams(-1,-1));
    }

    private boolean isAdHost(String host){
        if(host.isEmpty())return false;
        for(String h:blockedHosts) if(host.equals(h)||host.endsWith("."+h.trim())) return true;
        return false;
    }
    private boolean isAllowed(String host){
        String[] allowed={"pornhub.com","xvideos.com","xhamster.com","xnxx.com","redtube.com","youporn.com","tube8.com"};
        for(String a:allowed) if(host.equals(a)||host.endsWith("."+a)) return true;
        return false;
    }
    private void loadSite(String url){ hidePlayer(); currentUrl=url; candidateUrl=""; openVideo.setVisibility(View.GONE); web.loadUrl(url); }
    private void injectVideoProbe(){
        if(web==null)return;
        String js="(function(){if(window.__pvulProbe)return;window.__pvulProbe=1;"+
          "var css=document.createElement('style');css.innerHTML=':focus{outline:3px solid #58a6ff!important;outline-offset:3px!important}';document.head.appendChild(css);"+
          "var sel='a[href],button,input,select,textarea,[role=button],[tabindex]';"+
          "function scan(){document.querySelectorAll('video').forEach(function(v){var u=v.currentSrc||v.src;if(u&&u.indexOf('blob:')!==0&&window.PVUL)PVUL.video(u);});}"+
          "scan();new MutationObserver(scan).observe(document.documentElement,{childList:true,subtree:true,attributes:true});"+
          "document.addEventListener('play',function(e){var v=e.target;if(v&&v.tagName==='VIDEO'){var u=v.currentSrc||v.src;if(u&&u.indexOf('blob:')!==0)PVUL.video(u);}},true);"+
          "document.addEventListener('keydown',function(e){var dirs={19:'up',20:'down',21:'left',22:'right'};var d=dirs[e.keyCode];if(!d)return;"+
          "var a=Array.prototype.slice.call(document.querySelectorAll(sel)).filter(function(x){var r=x.getBoundingClientRect(),s=getComputedStyle(x);return r.width>0&&r.height>0&&s.visibility!=='hidden'&&s.display!=='none';});"+
          "if(!a.length)return;var c=document.activeElement;if(a.indexOf(c)<0){a[0].focus();e.preventDefault();return;}var r=c.getBoundingClientRect(),cx=r.left+r.width/2,cy=r.top+r.height/2,b=null,bs=1e12;"+
          "a.forEach(function(x){if(x===c)return;var q=x.getBoundingClientRect(),dx=q.left+q.width/2-cx,dy=q.top+q.height/2-cy,forward=d==='right'?dx:d==='left'?-dx:d==='down'?dy:-dy;if(forward<=0)return;var side=d==='left'||d==='right'?Math.abs(dy):Math.abs(dx);var score=forward+side*2;if(score<bs){bs=score;b=x;}});"+
          "if(b){b.focus();b.scrollIntoView({block:'nearest',inline:'nearest'});}else window.scrollBy(0,d==='down'?Math.max(120,innerHeight*.65):d==='up'?-Math.max(120,innerHeight*.65):0);e.preventDefault();e.stopPropagation();},true);})();";
        web.evaluateJavascript(js,null);
    }
    private class VideoBridge {
        @JavascriptInterface public void video(String url){ runOnUiThread(()->{
            if(url==null||url.length()>4096||(!url.startsWith("http://")&&!url.startsWith("https://")))return;
            candidateUrl=url; openVideo.setVisibility(View.VISIBLE); status.setText("Video stream detected — player available");
        });}
    }

    private void playCandidate(){
        if(candidateUrl.isEmpty())return;
        if("vlc".equals(playerMode)||"mx".equals(playerMode)){
            String pkg="vlc".equals(playerMode)?"org.videolan.vlc":"com.mxtech.videoplayer.ad";
            Intent i=new Intent(Intent.ACTION_VIEW); i.setPackage(pkg); i.setDataAndType(Uri.parse(candidateUrl),"video/*");
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            try{startActivity(i);}catch(Exception e){new AlertDialog.Builder(this).setMessage("Selected player not installed. Switching to built-in player.").setPositiveButton("OK",(d,w)->{playerMode="internal";savePlayer();playInternal(candidateUrl);}).show();}
        } else playInternal(candidateUrl);
    }
    private void playInternal(String url){
        hidePlayer(); playerVisible=true;
        playerFrame=new FrameLayout(this); playerFrame.setBackgroundColor(Color.BLACK);
        playerView=new PlayerView(this); playerView.setUseController(true); playerView.setControllerAutoShow(true);
        playerFrame.addView(playerView,new FrameLayout.LayoutParams(-1,-1));
        root.addView(playerFrame,new FrameLayout.LayoutParams(-1,-1));
        Map<String,String> headers=new HashMap<>();
        headers.put("Referer",currentUrl);
        headers.put("User-Agent",web.getSettings().getUserAgentString());
        String cookie=CookieManager.getInstance().getCookie(url);
        if(cookie!=null&&!cookie.isEmpty())headers.put("Cookie",cookie);
        DefaultHttpDataSource.Factory httpFactory=new DefaultHttpDataSource.Factory().setDefaultRequestProperties(headers);
        DefaultMediaSourceFactory mediaFactory=new DefaultMediaSourceFactory(this).setDataSourceFactory(httpFactory);
        player=new ExoPlayer.Builder(this).setMediaSourceFactory(mediaFactory).build(); playerView.setPlayer(player);
        player.setMediaItem(MediaItem.fromUri(url)); player.prepare(); player.play();
        player.addListener(new Player.Listener(){@Override public void onPlaybackStateChanged(int state){if(state==Player.STATE_ENDED)status.setText("Playback finished");}});
        playerView.requestFocus();
    }
    private void hidePlayer(){
        if(player!=null){player.release();player=null;}
        if(playerFrame!=null){root.removeView(playerFrame);playerFrame=null;}
        playerVisible=false;
    }
    private void showSettings(){
        String[] options={"Built-in player","VLC Player","MX Player"};
        int selected="vlc".equals(playerMode)?1:"mx".equals(playerMode)?2:0;
        new AlertDialog.Builder(this).setTitle("Playback settings").setSingleChoiceItems(options,selected,(d,w)->{
            playerMode=w==1?"vlc":w==2?"mx":"internal"; savePlayer(); d.dismiss();
        }).setNegativeButton("Close",null).show();
    }
    private void savePlayer(){getPreferences(0).edit().putString("player",playerMode).apply();}
    private void goBack(){ if(playerVisible){hidePlayer();return;} if(web!=null&&web.canGoBack())web.goBack();else showExit();}
    private void showExit(){new AlertDialog.Builder(this).setTitle("Exit PVUL Adult TV?").setPositiveButton("Exit",(d,w)->finish()).setNegativeButton("Cancel",null).show();}
    @Override public boolean dispatchKeyEvent(KeyEvent e){
        if(e.getAction()==KeyEvent.ACTION_DOWN){
            int k=e.getKeyCode();
            if(k==KeyEvent.KEYCODE_BACK){goBack();return true;}
            if(playerVisible && (k==KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE||k==KeyEvent.KEYCODE_MEDIA_PLAY||k==KeyEvent.KEYCODE_MEDIA_PAUSE)){
                if(player!=null){if(player.isPlaying())player.pause();else player.play();}return true;
            }
            if(!playerVisible && k==KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE){if(web!=null)web.evaluateJavascript("document.querySelector('video')?.paused?document.querySelector('video')?.play():document.querySelector('video')?.pause()",null);return true;}
        }
        return super.dispatchKeyEvent(e);
    }
    @Override public void onPause(){super.onPause(); if(player!=null)player.pause();}
    @Override public void onDestroy(){hidePlayer(); if(web!=null){web.removeJavascriptInterface("PVUL");web.destroy();web=null;}super.onDestroy();}
}

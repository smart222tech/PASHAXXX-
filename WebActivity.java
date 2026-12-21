package com.example.tvwebshell;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.os.Message;
import android.util.Log;
import android.view.KeyEvent;
import android.webkit.CookieManager;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class WebActivity extends Activity {

    // Найденные видеопотоки: URL -> страница, с которой они запрошены (для Referer).
    static final Map<String, String> found = new LinkedHashMap<>();
    static volatile String currentPage = "";

    private WebView web;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_web);
        web = findViewById(R.id.web);

        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setMediaPlaybackRequiresUserGesture(false);
        s.setSupportMultipleWindows(false);
        CookieManager.getInstance().setAcceptCookie(true);

        // Блокировка всплывающих окон
        web.setWebChromeClient(new WebChromeClient() {
            @Override
            public boolean onCreateWindow(WebView view, boolean isDialog, boolean isUserGesture, Message resultMsg) {
                Log.i("TVWebShell", "Popup: новое окно заблокировано");
                return false;
            }
        });

        web.setWebViewClient(new WebViewClient() {
            // Блокировка переходов на чужие домены
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                String host = Config.hostOf(request.getUrl().toString());
                if (Config.isAllowed(WebActivity.this, host)) return false;
                Log.i("TVWebShell", "Popup: переход заблокирован: " + host);
                Toast.makeText(WebActivity.this, "Переход заблокирован: " + host, Toast.LENGTH_SHORT).show();
                return true;
            }

            @Override
            public void onPageStarted(WebView view, String url, Bitmap favicon) {
                currentPage = url;
                synchronized (found) {
                    found.clear();
                }
            }

            // Перехват запросов видео. Сам запрос не меняется, только запоминается URL.
            @Override
            public WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest request) {
                String u = request.getUrl().toString();
                if (isVideo(u)) {
                    synchronized (found) {
                        found.put(u, currentPage);
                    }
                    Log.i("TVWebShell", "Video: найден поток " + u);
                }
                return null;
            }
        });

        String url = getIntent().getStringExtra("url");
        web.loadUrl(url != null ? url : Config.startUrl(this));
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        // Кнопка Menu на пульте открывает список найденных видео
        if (keyCode == KeyEvent.KEYCODE_MENU) {
            showFound();
            return true;
        }
        return super.onKeyDown(keyCode, event);
    }

    @Override
    public void onBackPressed() {
        if (web.canGoBack()) {
            web.goBack();
        } else {
            super.onBackPressed();
        }
    }

    private void showFound() {
        final List<String> urls = new ArrayList<>();
        final List<String> refs = new ArrayList<>();
        synchronized (found) {
            for (Map.Entry<String, String> e : found.entrySet()) {
                urls.add(e.getKey());
                refs.add(e.getValue());
            }
        }
        if (urls.isEmpty()) {
            Toast.makeText(this, "Видео пока не найдено. Запустите видео на странице и нажмите Menu.", Toast.LENGTH_LONG).show();
            return;
        }
        new AlertDialog.Builder(this)
                .setTitle("Найденное видео")
                .setItems(urls.toArray(new String[0]), (d, which) -> play(urls.get(which), refs.get(which)))
                .setNegativeButton("Назад", null)
                .show();
    }

    private void play(String url, String referer) {
        String player = Config.player(this);
        if ("builtin".equals(player)) {
            Intent i = new Intent(this, VideoActivity.class);
            i.putExtra("url", url);
            i.putExtra("referer", referer);
            startActivity(i);
            return;
        }
        Intent i = new Intent(Intent.ACTION_VIEW);
        i.setDataAndType(Uri.parse(url), "video/*");
        i.putExtra("headers", new String[]{"Referer", referer});
        String pkg = null;
        if ("mx".equals(player)) pkg = "com.mxtech.videoplayer.ad";
        else if ("vlc".equals(player)) pkg = "org.videolan.vlc";
        if (pkg != null) i.setPackage(pkg);
        try {
            startActivity(i);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, "Плеер не установлен. Поменяйте player в config.json на builtin.", Toast.LENGTH_LONG).show();
        }
    }

    private static boolean isVideo(String url) {
        String u = url.toLowerCase();
        int q = u.indexOf('?');
        if (q >= 0) u = u.substring(0, q);
        return u.endsWith(".m3u8") || u.endsWith(".mp4") || u.endsWith(".webm") || u.endsWith(".mpd");
    }

    @Override
    protected void onDestroy() {
        if (web != null) {
            web.stopLoading();
            web.destroy();
        }
        super.onDestroy();
    }
}

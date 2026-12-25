package com.pvul.adulttv.ui

import android.app.Activity
import android.graphics.Color
import android.graphics.Canvas
import android.graphics.Paint
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import android.widget.TextView
import android.widget.Toast

/**
 * Plays the provider's public embed page in-app.
 * The provider continues to enforce login, age, region, subscription and DRM restrictions.
 */
class OfficialPlaybackActivity : Activity() {
    private lateinit var webView: WebView
    private lateinit var root: FrameLayout
    private lateinit var customViewContainer: FrameLayout
    private lateinit var topBar: TextView
    private var customView: View? = null
    private var customViewCallback: WebChromeClient.CustomViewCallback? = null
    private var originalPageUrl: String = ""
    private var embedAttempt = false
    private var originalFallbackUsed = false
    private lateinit var remoteCursor: RemoteCursorView
    private var cursorX = 0f
    private var cursorY = 0f
    private var cursorInitialized = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        originalPageUrl = intent.getStringExtra(EXTRA_URL).orEmpty()
        if (!isHttpUrl(originalPageUrl)) {
            Toast.makeText(this, "Некорректный адрес страницы", Toast.LENGTH_LONG).show()
            finish()
            return
        }

        val sourceId = intent.getStringExtra(EXTRA_SOURCE_ID).orEmpty()
        val playbackUrl = resolveEmbedUrl(sourceId, originalPageUrl)
        embedAttempt = playbackUrl != originalPageUrl

        root = FrameLayout(this).apply { setBackgroundColor(Color.BLACK) }
        webView = WebView(this).apply {
            setLayerType(View.LAYER_TYPE_HARDWARE, null)
        }
        customViewContainer = FrameLayout(this).apply {
            setBackgroundColor(Color.BLACK)
            visibility = View.GONE
        }

        webView.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            databaseEnabled = true
            mediaPlaybackRequiresUserGesture = false
            loadsImagesAutomatically = true
            mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
            allowFileAccess = false
            allowContentAccess = false
            javaScriptCanOpenWindowsAutomatically = false
            setSupportMultipleWindows(false)
            builtInZoomControls = false
            displayZoomControls = false
        }
        CookieManager.getInstance().apply {
            setAcceptCookie(true)
            setAcceptThirdPartyCookies(webView, true)
        }

        webView.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                val scheme = request.url.scheme?.lowercase()
                return scheme != "https" && scheme != "http"
            }

            override fun onReceivedHttpError(
                view: WebView,
                request: WebResourceRequest,
                errorResponse: android.webkit.WebResourceResponse
            ) {
                super.onReceivedHttpError(view, request, errorResponse)
                if (request.isForMainFrame && embedAttempt &&
                    (errorResponse.statusCode == 401 || errorResponse.statusCode == 403 ||
                        errorResponse.statusCode == 404 || errorResponse.statusCode >= 500)
                ) {
                    fallbackToOriginalPage()
                }
            }

            override fun onReceivedError(
                view: WebView,
                request: WebResourceRequest,
                error: WebResourceError
            ) {
                super.onReceivedError(view, request, error)
                if (request.isForMainFrame && embedAttempt) fallbackToOriginalPage()
            }
        }

        webView.webChromeClient = object : WebChromeClient() {
            override fun onShowCustomView(view: View, callback: CustomViewCallback) {
                if (customView != null) {
                    callback.onCustomViewHidden()
                    return
                }
                customView = view
                customViewCallback = callback
                webView.visibility = View.GONE
                topBar.visibility = View.GONE
                customViewContainer.visibility = View.VISIBLE
                customViewContainer.addView(view, FrameLayout.LayoutParams(-1, -1))
                window.decorView.systemUiVisibility =
                    (View.SYSTEM_UI_FLAG_FULLSCREEN
                        or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                        or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                        or View.SYSTEM_UI_FLAG_LAYOUT_STABLE)
            }

            override fun onHideCustomView() {
                hideCustomView()
            }
        }

        root.addView(webView, FrameLayout.LayoutParams(-1, -1))
        root.addView(customViewContainer, FrameLayout.LayoutParams(-1, -1))
        topBar = TextView(this).apply {
            text = "‹  НАЗАД     " + intent.getStringExtra(EXTRA_TITLE).orEmpty()
            textSize = 16f
            setTextColor(Color.WHITE)
            setPadding(22, 14, 22, 14)
            setBackgroundColor(0x99000000.toInt())
            isFocusable = true
            setOnClickListener { finish() }
        }
        topBar.isFocusable = false
        topBar.text = "‹  НАЗАД     ПУЛЬТ: стрелки — курсор · OK — нажать"
        root.addView(topBar, FrameLayout.LayoutParams(-1, FrameLayout.LayoutParams.WRAP_CONTENT, Gravity.TOP))

        // TV remote pointer: DPAD moves the cursor and OK sends a normal tap to the WebView.
        remoteCursor = RemoteCursorView().apply {
            isClickable = false
            isFocusable = false
            visibility = View.INVISIBLE
        }
        val cursorSize = dp(38)
        root.addView(remoteCursor, FrameLayout.LayoutParams(cursorSize, cursorSize))
        root.isFocusableInTouchMode = true
        root.requestFocus()

        setContentView(root)
        webView.loadUrl(playbackUrl)
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    private fun moveRemoteCursor(keyCode: Int, repeatCount: Int) {
        if (!::root.isInitialized || root.width <= 0 || root.height <= 0) return
        val step = dp(if (repeatCount > 5) 52 else 34).toFloat()
        if (!cursorInitialized) {
            cursorX = root.width / 2f
            val top = if (topBar.visibility == View.VISIBLE) topBar.bottom else 0
            cursorY = top + (root.height - top) / 2f
            cursorInitialized = true
        }
        when (keyCode) {
            KeyEvent.KEYCODE_DPAD_LEFT -> cursorX -= step
            KeyEvent.KEYCODE_DPAD_RIGHT -> cursorX += step
            KeyEvent.KEYCODE_DPAD_UP -> cursorY -= step
            KeyEvent.KEYCODE_DPAD_DOWN -> cursorY += step
        }
        val half = dp(19).toFloat()
        val minY = (if (topBar.visibility == View.VISIBLE) topBar.bottom else 0) + half
        cursorX = cursorX.coerceIn(half, root.width - half)
        cursorY = cursorY.coerceIn(minY, root.height - half)
        remoteCursor.visibility = View.VISIBLE
        remoteCursor.x = cursorX - half
        remoteCursor.y = cursorY - half
    }

    private fun clickAtRemoteCursor() {
        if (!::root.isInitialized || root.width <= 0 || root.height <= 0) return
        if (!cursorInitialized) {
            cursorX = root.width / 2f
            cursorY = root.height / 2f
            cursorInitialized = true
        }
        remoteCursor.visibility = View.INVISIBLE
        val now = android.os.SystemClock.uptimeMillis()
        val down = MotionEvent.obtain(now, now, MotionEvent.ACTION_DOWN, cursorX, cursorY, 0)
        val up = MotionEvent.obtain(now, now + 65, MotionEvent.ACTION_UP, cursorX, cursorY, 0)
        try {
            root.dispatchTouchEvent(down)
            root.dispatchTouchEvent(up)
        } finally {
            down.recycle()
            up.recycle()
            remoteCursor.visibility = View.VISIBLE
            val half = dp(19).toFloat()
            remoteCursor.x = cursorX - half
            remoteCursor.y = cursorY - half
        }
    }

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        val direction = event.keyCode == KeyEvent.KEYCODE_DPAD_LEFT ||
            event.keyCode == KeyEvent.KEYCODE_DPAD_RIGHT ||
            event.keyCode == KeyEvent.KEYCODE_DPAD_UP ||
            event.keyCode == KeyEvent.KEYCODE_DPAD_DOWN
        val confirm = event.keyCode == KeyEvent.KEYCODE_DPAD_CENTER ||
            event.keyCode == KeyEvent.KEYCODE_ENTER ||
            event.keyCode == KeyEvent.KEYCODE_NUMPAD_ENTER
        if (direction || confirm) {
            if (event.action == KeyEvent.ACTION_DOWN) {
                if (direction) moveRemoteCursor(event.keyCode, event.repeatCount)
                else if (event.repeatCount == 0) clickAtRemoteCursor()
            }
            return true
        }
        if (event.keyCode == KeyEvent.KEYCODE_MENU && event.action == KeyEvent.ACTION_DOWN) {
            if (::remoteCursor.isInitialized) {
                remoteCursor.visibility =
                    if (remoteCursor.visibility == View.VISIBLE) View.INVISIBLE else View.VISIBLE
            }
            return true
        }
        return super.dispatchKeyEvent(event)
    }

    private inner class RemoteCursorView : View(this@OfficialPlaybackActivity) {
        private val ring = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            style = Paint.Style.STROKE
            strokeWidth = dp(2).toFloat()
            setShadowLayer(dp(4).toFloat(), 0f, 0f, Color.BLACK)
        }
        private val center = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xffffcc33.toInt()
            style = Paint.Style.FILL
            setShadowLayer(dp(3).toFloat(), 0f, 0f, Color.BLACK)
        }

        init {
            setLayerType(View.LAYER_TYPE_SOFTWARE, null)
        }

        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)
            val cx = width / 2f
            val cy = height / 2f
            canvas.drawCircle(cx, cy, dp(12).toFloat(), ring)
            canvas.drawCircle(cx, cy, dp(3).toFloat(), center)
        }
    }

    private fun fallbackToOriginalPage() {
        if (originalFallbackUsed || isFinishing || isDestroyed) return
        originalFallbackUsed = true
        embedAttempt = false
        webView.stopLoading()
        webView.loadUrl(originalPageUrl)
    }

    private fun hideCustomView() {
        val view = customView ?: return
        customViewContainer.removeView(view)
        customViewContainer.visibility = View.GONE
        webView.visibility = View.VISIBLE
        topBar.visibility = View.VISIBLE
        customView = null
        customViewCallback?.onCustomViewHidden()
        customViewCallback = null
        window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_VISIBLE
    }

    override fun onPause() {
        if (::webView.isInitialized) {
            // Pause any HTML5 media when the app is backgrounded; do not extract or alter its stream.
            webView.evaluateJavascript(
                "(function(){document.querySelectorAll('video,audio').forEach(function(m){try{m.pause();}catch(e){}})})();",
                null
            )
            webView.onPause()
        }
        super.onPause()
    }

    override fun onResume() {
        super.onResume()
        if (::webView.isInitialized) webView.onResume()
    }

    @Deprecated("Deprecated in Android")
    override fun onBackPressed() {
        if (customView != null) {
            hideCustomView()
        } else if (::webView.isInitialized && webView.canGoBack()) {
            webView.goBack()
        } else {
            super.onBackPressed()
        }
    }

    override fun onStop() {
        if (::webView.isInitialized) webView.onPause()
        super.onStop()
    }

    override fun onDestroy() {
        if (::webView.isInitialized) {
            if (customView != null) hideCustomView()
            webView.stopLoading()
            webView.loadUrl("about:blank")
            webView.clearHistory()
            webView.removeAllViews()
            webView.webChromeClient = null
            webView.webViewClient = WebViewClient()
            (webView.parent as? android.view.ViewGroup)?.removeView(webView)
            webView.destroy()
        }
        window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        super.onDestroy()
    }

    private fun isHttpUrl(value: String): Boolean =
        value.startsWith("https://", ignoreCase = true) ||
            value.startsWith("http://", ignoreCase = true)

    companion object {
        const val EXTRA_URL = "official_page_url"
        const val EXTRA_TITLE = "official_page_title"
        const val EXTRA_SOURCE_ID = "official_source_id"

        /**
         * Only documented/public embed URL shapes are transformed.
         * Unknown providers and unrecognized URL shapes stay on their original page.
         */
        fun resolveEmbedUrl(sourceId: String, pageUrl: String): String {
            val uri = runCatching { Uri.parse(pageUrl) }.getOrNull() ?: return pageUrl
            val host = uri.host?.lowercase().orEmpty()
            val path = uri.path.orEmpty()

            if (sourceId == "pornhub" && (host == "pornhub.com" || host.endsWith(".pornhub.com"))) {
                val viewKey = uri.getQueryParameter("viewkey")
                    ?: Regex("/embed/([a-z0-9]+)", RegexOption.IGNORE_CASE)
                        .find(path)?.groupValues?.getOrNull(1)
                if (!viewKey.isNullOrBlank() && viewKey.matches(Regex("[a-zA-Z0-9]+"))) {
                    return "https://www.pornhub.com/embed/$viewKey"
                }
            }

            if (sourceId == "xvideos" &&
                (host == "xvideos.com" || host.endsWith(".xvideos.com"))
            ) {
                val videoId = Regex("/(?:video\\.?|embedframe/)([a-z0-9]+)", RegexOption.IGNORE_CASE)
                    .find(path)?.groupValues?.getOrNull(1)
                if (!videoId.isNullOrBlank()) {
                    return "https://www.xvideos.com/embedframe/$videoId"
                }
            }

            // PornAv has no verified public embed pattern in this project; use its own page.
            return pageUrl
        }
    }
}

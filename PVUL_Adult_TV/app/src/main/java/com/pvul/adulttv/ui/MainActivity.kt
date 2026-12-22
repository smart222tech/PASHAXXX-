package com.pvul.adulttv.ui

import android.app.Activity
import android.app.AlertDialog
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.*
import com.pvul.adulttv.data.*
import java.net.URL
import java.util.concurrent.Executors

class MainActivity : Activity() {
    private val worker = Executors.newFixedThreadPool(4)
    private val provider = HtmlCatalogProvider()
    private lateinit var content: LinearLayout
    private var selected = AdultSources.all.first()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (!getPreferences(0).getBoolean("age_confirmed", false)) {
            AlertDialog.Builder(this)
                .setTitle("PASHA FLIX · 18+")
                .setMessage("Это приложение предназначено только для совершеннолетних пользователей. Продолжая, вы подтверждаете, что вам исполнилось 18 лет.")
                .setCancelable(false)
                .setNegativeButton("Выход") { _, _ -> finish() }
                .setPositiveButton("Мне есть 18 лет") { _, _ ->
                    getPreferences(0).edit().putBoolean("age_confirmed", true).apply()
                    showHome()
                }.show()
        } else {
            showHome()
        }
    }

    private fun showHome() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(36), dp(24), dp(36), dp(24))
            setBackgroundColor(Color.rgb(10, 14, 24))
        }
        root.addView(TextView(this).apply {
            text = "PASHA FLIX"
            textSize = 30f
            setTextColor(Color.WHITE)
            setTypeface(null, Typeface.BOLD)
        })
        root.addView(TextView(this).apply {
            text = "Выберите источник"
            textSize = 16f
            setTextColor(0xffaab7ca.toInt())
            setPadding(0, dp(6), 0, dp(14))
        })
        val tabs = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        AdultSources.all.forEach { source ->
            val button = Button(this).apply {
                text = source.name
                isAllCaps = false
                isFocusable = true
                setOnClickListener {
                    selected = source
                    loadSource()
                }
            }
            tabs.addView(button, LinearLayout.LayoutParams(0, dp(54), 1f).apply {
                setMargins(dp(4), 0, dp(4), dp(8))
            })
        }
        root.addView(tabs)
        val scroll = ScrollView(this)
        content = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        scroll.addView(content)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        setContentView(root)
        loadSource()
    }

    private fun loadSource() {
        content.removeAllViews()
        content.addView(label("Загрузка ${selected.name}…"))
        worker.execute {
            val result = runCatching { provider.load(selected) }
            runOnUiThread {
                content.removeAllViews()
                val cards = result.getOrNull().orEmpty()
                if (cards.isEmpty()) {
                    content.addView(label(
                        result.exceptionOrNull()?.let { "Не удалось загрузить каталог: ${it.message}" }
                            ?: "Карточки каталога не найдены. Проверьте подключение или доступность источника."
                    ))
                }
                cards.chunked(3).forEach { group ->
                    val row = LinearLayout(this).apply {
                        orientation = LinearLayout.HORIZONTAL
                        gravity = Gravity.TOP
                    }
                    group.forEach { card ->
                        row.addView(createCard(card), LinearLayout.LayoutParams(0, dp(218), 1f).apply {
                            setMargins(dp(7), dp(7), dp(7), dp(7))
                        })
                    }
                    content.addView(row)
                }
            }
        }
    }

    private fun createCard(card: VideoCard): View {
        val cardRoot = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            isFocusable = true
            isFocusableInTouchMode = true
            background = GradientDrawable().apply {
                setColor(0xff182337.toInt())
                cornerRadius = dp(10).toFloat()
            }
            setPadding(dp(7), dp(7), dp(7), dp(7))
            setOnClickListener { openCard(card) }
            setOnFocusChangeListener { view, focused ->
                view.animate().scaleX(if (focused) 1.045f else 1f)
                    .scaleY(if (focused) 1.045f else 1f).setDuration(120).start()
                view.alpha = if (focused) 1f else .88f
            }
        }
        val poster = ImageView(this).apply {
            scaleType = ImageView.ScaleType.CENTER_CROP
            setBackgroundColor(0xff27364d.toInt())
        }
        cardRoot.addView(poster, LinearLayout.LayoutParams(-1, dp(150)))
        cardRoot.addView(TextView(this).apply {
            text = card.title
            setTextColor(Color.WHITE)
            textSize = 14f
            maxLines = 2
            gravity = Gravity.CENTER
            setPadding(dp(5), dp(8), dp(5), dp(4))
        }, LinearLayout.LayoutParams(-1, dp(52)))
        worker.execute {
            val bitmap = runCatching {
                URL(card.posterUrl).openStream().use { BitmapFactory.decodeStream(it) }
            }.getOrNull()
            if (bitmap != null) runOnUiThread { poster.setImageBitmap(bitmap) }
        }
        return cardRoot
    }

    private fun openCard(card: VideoCard) {
        Toast.makeText(this, "Загружаю видео…", Toast.LENGTH_SHORT).show()
        worker.execute {
            val result = runCatching { provider.loadDetail(card) }
            runOnUiThread {
                val detail = result.getOrNull()
                val stream = detail?.second
                if (stream != null) {
                    startActivity(
                        android.content.Intent(this, VideoPlayerActivity::class.java)
                            .putExtra("title", detail.first)
                            .putExtra("url", stream)
                            .putExtra("page_url", card.pageUrl)
                    )
                } else {
                    showSiteFallback(
                        card,
                        "Страница не предоставила приложению открытый прямой MP4/HLS-поток. Возможно, сайт использует встроенный плеер, JavaScript или защищённое воспроизведение."
                    )
                }
            }
        }
    }

    private fun showSiteFallback(card: VideoCard, message: String) {
        AlertDialog.Builder(this)
            .setTitle(card.title)
            .setMessage(
                message + "\n\nМожно открыть оригинальную страницу в браузере устройства. " +
                    "Воспроизведение будет выполнять сам сайт, со всеми его штатными ограничениями."
            )
            .setNegativeButton("Закрыть", null)
            .setPositiveButton("Открыть на сайте") { _, _ ->
                runCatching {
                    startActivity(
                        android.content.Intent(
                            android.content.Intent.ACTION_VIEW,
                            android.net.Uri.parse(card.pageUrl)
                        )
                    )
                }.onFailure {
                    Toast.makeText(this, "Не найден браузер для открытия страницы", Toast.LENGTH_LONG).show()
                }
            }.show()
    }

    private fun label(value: String) = TextView(this).apply {
        text = value
        textSize = 18f
        setTextColor(Color.WHITE)
        setPadding(dp(10), dp(18), dp(10), dp(18))
    }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()

    override fun onDestroy() {
        worker.shutdownNow()
        super.onDestroy()
    }
}
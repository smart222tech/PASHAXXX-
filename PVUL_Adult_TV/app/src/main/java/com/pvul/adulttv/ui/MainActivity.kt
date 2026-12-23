package com.pvul.adulttv.ui

import android.app.Activity
import android.app.AlertDialog
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.widget.*
import com.pvul.adulttv.data.*
import org.json.JSONArray
import org.json.JSONObject
import android.graphics.Bitmap
import android.util.LruCache
import java.net.URL
import java.util.concurrent.Executors

class MainActivity : Activity() {
    private val worker = Executors.newFixedThreadPool(4)
    private val provider = HtmlCatalogProvider()
    private val posters = object : LruCache<String, Bitmap>(24 * 1024 * 1024) {
        override fun sizeOf(key: String, value: Bitmap): Int = value.byteCount
    }
    private val prefs by lazy { getSharedPreferences("pasha_flix_data", MODE_PRIVATE) }
    private lateinit var content: LinearLayout
    private lateinit var searchField: EditText
    private val catalog = linkedMapOf<String, VideoCard>()
    private val favorites = linkedSetOf<String>()
    private val history = mutableListOf<String>()
    private var selected = AdultSources.all.first()
    private var viewMode = "catalog"
    private var searchQuery = ""
    private var sourceStatus = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        restoreLocalData()
        if (!getPreferences(0).getBoolean("age_confirmed", false)) {
            AlertDialog.Builder(this)
                .setTitle("PASHXXX · 18+")
                .setMessage("Это приложение предназначено только для совершеннолетних пользователей. Продолжая, вы подтверждаете, что вам исполнилось 18 лет.")
                .setCancelable(false)
                .setNegativeButton("Выход") { _, _ -> finish() }
                .setPositiveButton("Мне есть 18 лет") { _, _ ->
                    getPreferences(0).edit().putBoolean("age_confirmed", true).apply()
                    showHome()
                }.show()
        } else {
            requirePin { showHome() }
        }
    }

    private fun requirePin(onSuccess: () -> Unit) {
        val savedPin = prefs.getString("parental_pin", "").orEmpty()
        if (savedPin.isBlank()) {
            onSuccess()
            return
        }
        val field = EditText(this).apply {
            hint = "Введите родительский PIN"
            inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_VARIATION_PASSWORD
        }
        AlertDialog.Builder(this)
            .setTitle("Родительский контроль")
            .setMessage("Для доступа к PASHXXX требуется PIN.")
            .setView(field)
            .setCancelable(false)
            .setPositiveButton("Продолжить") { _, _ ->
                if (field.text.toString() == savedPin) onSuccess()
                else {
                    Toast.makeText(this, "Неверный PIN", Toast.LENGTH_LONG).show()
                    finish()
                }
            }
            .setNegativeButton("Выход") { _, _ -> finish() }
            .show()
    }

    private fun showPinSettings() {
        val currentPin = prefs.getString("parental_pin", "").orEmpty()
        if (currentPin.isBlank()) {
            showPinEditor()
            return
        }
        val field = EditText(this).apply {
            hint = "Текущий PIN"
            inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_VARIATION_PASSWORD
        }
        AlertDialog.Builder(this)
            .setTitle("Родительский контроль")
            .setMessage("Введите текущий PIN, чтобы изменить или отключить защиту.")
            .setView(field)
            .setNegativeButton("Отмена", null)
            .setPositiveButton("Проверить") { _, _ ->
                if (field.text.toString() == currentPin) showPinEditor()
                else Toast.makeText(this, "Неверный PIN", Toast.LENGTH_LONG).show()
            }
            .show()
    }

    private fun showPinEditor() {
        val field = EditText(this).apply {
            hint = "Новый PIN (4–8 цифр)"
            inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_VARIATION_PASSWORD
        }
        AlertDialog.Builder(this)
            .setTitle("Установить родительский PIN")
            .setMessage("PIN будет запрашиваться при каждом запуске приложения.")
            .setView(field)
            .setNegativeButton(if (prefs.getString("parental_pin", "").orEmpty().isBlank()) "Отмена" else "Отключить PIN") { _, _ ->
                prefs.edit().remove("parental_pin").apply()
                Toast.makeText(this, "Родительский PIN отключён", Toast.LENGTH_SHORT).show()
            }
            .setPositiveButton("Сохранить") { _, _ ->
                val pin = field.text.toString()
                if (pin.matches(Regex("\\d{4,8}"))) {
                    prefs.edit().putString("parental_pin", pin).apply()
                    Toast.makeText(this, "Родительский PIN сохранён", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this, "PIN должен содержать 4–8 цифр", Toast.LENGTH_LONG).show()
                }
            }
            .show()
    }

    private fun restoreLocalData() {
        favorites.addAll(prefs.getStringSet("favorites", emptySet()) ?: emptySet())
        val historyJson = runCatching { JSONArray(prefs.getString("history", "[]")) }.getOrNull()
        if (historyJson != null) {
            for (i in 0 until historyJson.length()) history.add(historyJson.optString(i))
        }
        val cacheJson = runCatching { JSONArray(prefs.getString("catalog_cache", "[]")) }.getOrNull()
        if (cacheJson != null) {
            for (i in 0 until cacheJson.length()) {
                val item = cacheJson.optJSONObject(i) ?: continue
                val card = VideoCard(
                    item.optString("sourceId"),
                    item.optString("sourceName"),
                    item.optString("title"),
                    item.optString("pageUrl"),
                    item.optString("posterUrl")
                )
                if (card.pageUrl.isNotBlank()) catalog[card.pageUrl] = card
            }
        }
    }

    private fun persistLocalData() {
        prefs.edit()
            .putStringSet("favorites", favorites.toSet())
            .putString("history", JSONArray(history).toString())
            .putString("catalog_cache", JSONArray().apply {
                catalog.values.forEach { card ->
                    put(JSONObject().apply {
                        put("sourceId", card.sourceId)
                        put("sourceName", card.sourceName)
                        put("title", card.title)
                        put("pageUrl", card.pageUrl)
                        put("posterUrl", card.posterUrl)
                    })
                }
            }.toString())
            .apply()
    }

    private fun showHome() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(30), dp(18), dp(30), dp(18))
            setBackgroundColor(Color.rgb(10, 14, 24))
        }
        root.addView(TextView(this).apply {
            text = "PASHXXX"
            textSize = 30f
            setTextColor(Color.WHITE)
            setTypeface(null, Typeface.BOLD)
        })
        root.addView(TextView(this).apply {
            text = "Каталог · поиск · избранное · история"
            textSize = 15f
            setTextColor(0xffaab7ca.toInt())
            setPadding(0, dp(4), 0, dp(10))
        })

        searchField = EditText(this).apply {
            hint = "Поиск по названию…"
            setSingleLine(true)
            textSize = 16f
            setTextColor(Color.WHITE)
            setHintTextColor(0xff9aa8bc.toInt())
            setPadding(dp(12), 0, dp(12), 0)
            background = GradientDrawable().apply {
                setColor(0xff182337.toInt())
                cornerRadius = dp(8).toFloat()
            }
            addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                    searchQuery = s?.toString().orEmpty()
                    renderCards()
                }
                override fun afterTextChanged(s: Editable?) = Unit
            })
        }
        root.addView(searchField, LinearLayout.LayoutParams(-1, dp(48)))

        val navigation = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        navigation.addView(navButton("Каталог") { viewMode = "catalog"; renderCards() })
        navigation.addView(navButton("Избранное") { viewMode = "favorites"; renderCards() })
        navigation.addView(navButton("История") { viewMode = "history"; renderCards() })
        navigation.addView(navButton("Обновить") { viewMode = "catalog"; loadSource() })
        navigation.addView(navButton("PIN") { showPinSettings() })
        root.addView(navigation)
        root.addView(Button(this).apply {
            text = "▶  Продолжить просмотр"
            isAllCaps = false
            textSize = 15f
            setOnClickListener { showContinueWatching() }
        }, LinearLayout.LayoutParams(-1, dp(46)).apply {
            setMargins(dp(3), dp(2), dp(3), dp(5))
        })

        val tabs = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        AdultSources.all.forEach { source ->
            val button = Button(this).apply {
                text = source.name
                isAllCaps = false
                isFocusable = true
                setOnClickListener {
                    selected = source
                    viewMode = "catalog"
                    loadSource()
                }
            }
            tabs.addView(button, LinearLayout.LayoutParams(0, dp(50), 1f).apply {
                setMargins(dp(3), dp(3), dp(3), dp(5))
            })
        }
        root.addView(tabs)

        val scroll = ScrollView(this)
        content = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        scroll.addView(content)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        setContentView(root)
        renderCards()
        loadSource()
    }

    private fun navButton(title: String, action: () -> Unit): Button {
        return Button(this).apply {
            text = title
            isAllCaps = false
            isFocusable = true
            setOnClickListener { action() }
            layoutParams = LinearLayout.LayoutParams(0, dp(48), 1f).apply {
                setMargins(dp(3), dp(5), dp(3), dp(5))
            }
        }
    }

    private fun showContinueWatching() {
        val store = getSharedPreferences("pashxxx_playback", MODE_PRIVATE)
        val entries = runCatching { JSONArray(store.getString("continue_list", "[]")) }.getOrElse { JSONArray() }
        val items = (0 until entries.length()).mapNotNull { entries.optJSONObject(it) }
        if (items.isEmpty()) {
            Toast.makeText(this, "Нет незавершённых видео", Toast.LENGTH_SHORT).show()
            return
        }
        val labels = items.map {
            val seconds = it.optLong("position") / 1000
            "${it.optString("title")}  ·  ${seconds / 60}:${(seconds % 60).toString().padStart(2, '0')}"
        }.toTypedArray()
        AlertDialog.Builder(this)
            .setTitle("Продолжить просмотр")
            .setItems(labels) { _, index ->
                val item = items[index]
                startActivity(
                    android.content.Intent(this, VideoPlayerActivity::class.java)
                        .putExtra("title", item.optString("title"))
                        .putExtra("url", item.optString("url"))
                        .putExtra("page_url", item.optString("page_url"))
                )
            }
            .setNeutralButton("Очистить список") { _, _ ->
                AlertDialog.Builder(this)
                    .setTitle("Очистить список?")
                    .setMessage("Список продолжения будет очищен.")
                    .setNegativeButton("Отмена", null)
                    .setPositiveButton("Очистить") { _, _ ->
                        val edit = store.edit()
                        items.forEach {
                            val hash = java.security.MessageDigest.getInstance("SHA-256")
                                .digest(it.optString("url").toByteArray()).joinToString("") { b -> "%02x".format(b) }
                            edit.remove("position_" + hash)
                        }
                        edit.remove("continue_list").remove("continue_entry").apply()
                    }.show()
            }
            .setNegativeButton("Назад", null)
            .show()
    }

    private fun resumeLastPlayback() {
        val entry = runCatching {
            JSONObject(prefs.getString("continue_entry", "{}").orEmpty())
        }.getOrNull()
        val mediaUrl = entry?.optString("url").orEmpty()
        val pageUrl = entry?.optString("page_url").orEmpty()
        val title = entry?.optString("title").orEmpty()
        val position = entry?.optLong("position", 0L) ?: 0L
        if (mediaUrl.isBlank() || position <= 10_000L) {
            Toast.makeText(this, "Нет видео, которое можно продолжить", Toast.LENGTH_SHORT).show()
            return
        }
        startActivity(
            android.content.Intent(this, VideoPlayerActivity::class.java)
                .putExtra("title", title)
                .putExtra("url", mediaUrl)
                .putExtra("page_url", pageUrl)
        )
    }

    private fun loadSource() {
        if (viewMode != "catalog") return
        val sourceAtRequest = selected
        sourceStatus = "Подключение к ${sourceAtRequest.name}…"
        renderCards()
        worker.execute {
            val result = loadSourceWithRetry(sourceAtRequest)
            runOnUiThread {
                if (selected.id != sourceAtRequest.id || viewMode != "catalog") return@runOnUiThread
                val cards = result.getOrNull().orEmpty()
                cards.forEach { catalog[it.pageUrl] = it }
                if (result.isSuccess) {
                    sourceStatus = "Каталог обновлён · ${cards.size} карточек"
                    persistLocalData()
                } else {
                    val cachedCount = catalog.values.count { it.sourceId == sourceAtRequest.id }
                    sourceStatus = if (cachedCount > 0) {
                        "Не удалось обновить источник. Показаны сохранённые карточки ($cachedCount)."
                    } else {
                        "Источник временно недоступен. Повторите обновление позже."
                    }
                }
                renderCards()
                if (cards.isEmpty() && catalog.values.none { it.sourceId == selected.id }) {
                    content.addView(label(
                        result.exceptionOrNull()?.let { "Подробности: ${it.message}" }
                            ?: "Карточки каталога не найдены. Проверьте подключение или доступность источника."
                    ))
                }
            }
        }
    }

    private fun loadSourceWithRetry(source: VideoSource): Result<List<VideoCard>> {
        var lastError: Throwable? = null
        for (attempt in 1..3) {
            val attemptResult = runCatching { provider.load(source) }
            if (attemptResult.isSuccess) return attemptResult
            val error = attemptResult.exceptionOrNull() ?: break
            lastError = error
            val httpStatus = (error as? org.jsoup.HttpStatusException)?.statusCode
            val retryable = httpStatus == 429 || (httpStatus != null && httpStatus >= 500) ||
                error is java.io.IOException
            if (!retryable || attempt == 3) break
            try {
                Thread.sleep(700L * attempt)
            } catch (_: InterruptedException) {
                Thread.currentThread().interrupt()
                break
            }
        }
        return Result.failure(lastError ?: IllegalStateException("Не удалось загрузить каталог"))
    }

    private fun renderCards() {
        if (!::content.isInitialized) return
        content.removeAllViews()
        val base = when (viewMode) {
            "favorites" -> catalog.values.filter { favorites.contains(it.pageUrl) }
            "history" -> history.mapNotNull { catalog[it] }
            else -> catalog.values.filter { it.sourceId == selected.id }
        }
        val visible = base.filter { it.title.contains(searchQuery, ignoreCase = true) }
        val heading = when (viewMode) {
            "favorites" -> "Избранное"
            "history" -> "История просмотров"
            else -> selected.name
        }
        content.addView(label("$heading · ${visible.size}"))
        if (viewMode == "catalog" && sourceStatus.isNotBlank()) {
            content.addView(label(sourceStatus))
        }
        if (viewMode == "history" && history.isNotEmpty()) {
            content.addView(Button(this).apply {
                text = "Очистить историю просмотров"
                isAllCaps = false
                setOnClickListener {
                    AlertDialog.Builder(this@MainActivity)
                        .setTitle("Очистить историю?")
                        .setMessage("Все записи истории просмотров будут удалены. Избранное останется без изменений.")
                        .setNegativeButton("Отмена", null)
                        .setPositiveButton("Очистить") { _, _ ->
                            history.clear()
                            persistLocalData()
                            renderCards()
                        }
                        .show()
                }
            }, LinearLayout.LayoutParams(-1, dp(48)).apply {
                setMargins(dp(7), dp(3), dp(7), dp(8))
            })
        }
        if (viewMode == "catalog") {
            content.addView(Button(this).apply {
                text = "Очистить кэш постеров"
                isAllCaps = false
                setOnClickListener {
                    posters.evictAll()
                    Toast.makeText(this@MainActivity, "Кэш изображений очищен", Toast.LENGTH_SHORT).show()
                    renderCards()
                }
            }, LinearLayout.LayoutParams(-1, dp(44)).apply {
                setMargins(dp(7), dp(2), dp(7), dp(6))
            })
        }
        if (visible.isEmpty()) {
            val message = when {
                searchQuery.isNotBlank() -> "Ничего не найдено."
                viewMode == "favorites" -> "Пока нет избранных видео. Добавляйте их кнопкой ☆ на карточке."
                viewMode == "history" -> "История пока пуста. Открытые видео появятся здесь."
                else -> "Каталог пока пуст. Обновите источник или проверьте доступность сайта."
            }
            content.addView(label(message))
            return
        }
        visible.chunked(3).forEach { group ->
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.TOP
            }
            group.forEach { card ->
                row.addView(createCard(card), LinearLayout.LayoutParams(0, dp(if (viewMode == "history") 294 else 254), 1f).apply {
                    setMargins(dp(7), dp(7), dp(7), dp(7))
                })
            }
            content.addView(row)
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
            setOnClickListener { showDetails(card) }
            setOnFocusChangeListener { view, focused ->
                view.animate().scaleX(if (focused) 1.035f else 1f)
                    .scaleY(if (focused) 1.035f else 1f).setDuration(120).start()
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
            textSize = 13f
            maxLines = 2
            gravity = Gravity.CENTER
            setPadding(dp(5), dp(5), dp(5), dp(3))
        }, LinearLayout.LayoutParams(-1, dp(46)))
        val favoriteButton = Button(this).apply {
            text = if (favorites.contains(card.pageUrl)) "★ В избранном" else "☆ В избранное"
            textSize = 11f
            isAllCaps = false
            setOnClickListener {
                if (!favorites.add(card.pageUrl)) favorites.remove(card.pageUrl)
                persistLocalData()
                renderCards()
            }
        }
        cardRoot.addView(favoriteButton, LinearLayout.LayoutParams(-1, dp(42)))
        if (viewMode == "history") {
            cardRoot.addView(Button(this).apply {
                text = "Убрать из истории"
                textSize = 10f
                isAllCaps = false
                setOnClickListener {
                    history.remove(card.pageUrl)
                    persistLocalData()
                    renderCards()
                }
            }, LinearLayout.LayoutParams(-1, dp(36)))
        }
        val cached = posters.get(card.posterUrl)
        if (cached != null) {
            poster.setImageBitmap(cached)
        } else worker.execute {
            val bitmap = runCatching {
                val connection = URL(card.posterUrl).openConnection().apply {
                    connectTimeout = 8000
                    readTimeout = 10000
                    (this as? java.net.HttpURLConnection)?.instanceFollowRedirects = true
                    useCaches = true
                    setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 10; Android TV) AppleWebKit/537.36 Chrome/120.0 Safari/537.36")
                    setRequestProperty("Referer", card.pageUrl)
                }
                connection.getInputStream().use { input ->
                    val output = java.io.ByteArrayOutputStream()
                    val buffer = ByteArray(8192)
                    var total = 0
                    while (true) {
                        val count = input.read(buffer)
                        if (count < 0) break
                        total += count
                        if (total > 8 * 1024 * 1024) throw IllegalStateException("Poster image is too large")
                        output.write(buffer, 0, count)
                    }
                    val bytes = output.toByteArray()
                    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                    BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
                    var sample = 1
                    while (bounds.outWidth / sample > 900 || bounds.outHeight / sample > 700) sample *= 2
                    val options = BitmapFactory.Options().apply { inSampleSize = sample.coerceAtLeast(1) }
                    BitmapFactory.decodeByteArray(bytes, 0, bytes.size, options)
                }
            }.getOrNull()
            if (bitmap != null) {
                posters.put(card.posterUrl, bitmap)
                runOnUiThread { if (!isFinishing && !isDestroyed) poster.setImageBitmap(bitmap) }
            }
        }
        return cardRoot
    }

    private fun showDetails(card: VideoCard) {
        AlertDialog.Builder(this)
            .setTitle(card.title)
            .setMessage("Источник: ${card.sourceName}\n\nПриложение сначала попробует открыть прямой MP4/HLS, а если он недоступен — загрузит штатный плеер сайта внутри PASHXXX.")
            .setNegativeButton("Назад", null)
            .setNeutralButton(if (favorites.contains(card.pageUrl)) "Убрать из избранного" else "В избранное") { _, _ ->
                if (!favorites.add(card.pageUrl)) favorites.remove(card.pageUrl)
                persistLocalData()
                renderCards()
            }
            .setPositiveButton("Смотреть") { _, _ -> playCard(card) }
            .show()
    }

    private fun playCard(card: VideoCard) {
        history.remove(card.pageUrl)
        history.add(0, card.pageUrl)
        while (history.size > 100) history.removeAt(history.lastIndex)
        persistLocalData()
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
                message + "\n\nМожно открыть оригинальную страницу во встроенном окне. " +
                    "Воспроизведение, авторизация и ограничения остаются под контролем сайта."
            )
            .setNegativeButton("Закрыть", null)
            .setPositiveButton("Открыть в PASHXXX") { _, _ ->
                startActivity(
                    android.content.Intent(this, OfficialPlaybackActivity::class.java)
                        .putExtra(OfficialPlaybackActivity.EXTRA_URL, card.pageUrl)
                        .putExtra(OfficialPlaybackActivity.EXTRA_TITLE, card.title)
                )
            }.show()
    }

    private fun label(value: String) = TextView(this).apply {
        text = value
        textSize = 17f
        setTextColor(Color.WHITE)
        setPadding(dp(10), dp(15), dp(10), dp(15))
    }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()

    override fun onDestroy() {
        worker.shutdownNow()
        super.onDestroy()
    }
}
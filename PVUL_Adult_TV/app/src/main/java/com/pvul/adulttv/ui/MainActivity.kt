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
    private val sourceButtons = linkedMapOf<String, Button>()

    private fun tr(key: String) = AppLanguage.text(this, key)
    private fun tx(value: String) = AppLanguage.literal(this, value)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        restoreLocalData()
        if (AppLanguage.current(this).isBlank()) showLanguagePicker(firstRun = true)
        else continueStartup()
    }

    private fun continueStartup() {
        if (!getPreferences(0).getBoolean("age_confirmed", false)) {
            AlertDialog.Builder(this)
                .setTitle(tr("age_title"))
                .setMessage(tr("age_message"))
                .setCancelable(false)
                .setPositiveButton(tr("age_yes")) { _, _ ->
                    getPreferences(0).edit().putBoolean("age_confirmed", true).apply()
                    showHome()
                }.show()
        } else {
            requirePin { showHome() }
        }
    }

    private fun showLanguagePicker(firstRun: Boolean) {
        // First launch: show only the three language names, without a translated
        // heading or subtitle. The selected language controls every next screen.
        val languages = arrayOf("Deutsch", "Русский", "English")
        AlertDialog.Builder(this)
            .setItems(languages) { _, which ->
                AppLanguage.save(this, arrayOf("de", "ru", "en")[which])
                if (firstRun) continueStartup() else showHome()
            }
            .setCancelable(!firstRun)
            .show()
    }

    private fun requirePin(onSuccess: () -> Unit) {
        val savedPin = prefs.getString("parental_pin", "").orEmpty()
        if (savedPin.isBlank()) {
            onSuccess()
            return
        }
        val field = EditText(this).apply {
            hint = tr("enter_pin")
            inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_VARIATION_PASSWORD
        }
        AlertDialog.Builder(this)
            .setTitle(tr("parental_control"))
            .setMessage(tr("enter_pin"))
            .setView(field)
            .setCancelable(false)
            .setPositiveButton(tx("Продолжить")) { _, _ ->
                if (field.text.toString() == savedPin) onSuccess()
                else {
                    Toast.makeText(this, tr("wrong_pin"), Toast.LENGTH_LONG).show()
                    finish()
                }
            }
            .setNegativeButton(tx("Выход")) { _, _ -> finish() }
            .show()
    }

    private fun showPinSettings() {
        val currentPin = prefs.getString("parental_pin", "").orEmpty()
        if (currentPin.isBlank()) {
            showPinEditor()
            return
        }
        val field = EditText(this).apply {
            hint = tx("Текущий PIN")
            inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_VARIATION_PASSWORD
        }
        AlertDialog.Builder(this)
            .setTitle("Родительский контроль")
            .setMessage(tx("Введите текущий PIN, чтобы изменить или отключить защиту."))
            .setView(field)
            .setNegativeButton(tx("Отмена"), null)
            .setPositiveButton(tx("Проверить")) { _, _ ->
                if (field.text.toString() == currentPin) showPinEditor()
                else Toast.makeText(this, tx("Неверный PIN"), Toast.LENGTH_LONG).show()
            }
            .show()
    }

    private fun showPinEditor() {
        val field = EditText(this).apply {
            hint = tx("Новый PIN (4–8 цифр)")
            inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_VARIATION_PASSWORD
        }
        AlertDialog.Builder(this)
            .setTitle(tx("Установить родительский PIN"))
            .setMessage(tx("PIN будет запрашиваться при каждом запуске приложения."))
            .setView(field)
            .setNegativeButton(if (prefs.getString("parental_pin", "").orEmpty().isBlank()) tx("Отмена") else tx("Отключить PIN")) { _, _ ->
                prefs.edit().remove("parental_pin").apply()
                Toast.makeText(this, tx("Родительский PIN отключён"), Toast.LENGTH_SHORT).show()
            }
            .setPositiveButton(tx("Сохранить")) { _, _ ->
                val pin = field.text.toString()
                if (pin.matches(Regex("\\d{4,8}"))) {
                    prefs.edit().putString("parental_pin", pin).apply()
                    Toast.makeText(this, tx("Родительский PIN сохранён"), Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this, tx("PIN должен содержать 4–8 цифр"), Toast.LENGTH_LONG).show()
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
                if (card.pageUrl.isNotBlank() && AdultSources.all.any { it.id == card.sourceId }) {
                    catalog[card.pageUrl] = card
                }
            }
        }
        // Remove saved entries from sources that are no longer part of the app.
        favorites.retainAll(catalog.keys)
        history.retainAll(catalog.keys)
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
            text = "${tr("catalog")} · ${tr("favorites").lowercase()} · ${tr("history").lowercase()}"
            textSize = 15f
            setTextColor(0xffaab7ca.toInt())
            setPadding(0, dp(4), 0, dp(10))
        })

        searchField = EditText(this).apply {
            hint = tr("search")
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
        enableTvFocus(searchField)
        root.addView(searchField, LinearLayout.LayoutParams(-1, dp(52)))

        val navigation = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        navigation.addView(navButton(tr("catalog")) { viewMode = "catalog"; renderCards() })
        navigation.addView(navButton(tr("favorites")) { viewMode = "favorites"; renderCards() })
        navigation.addView(navButton(tr("history")) { viewMode = "history"; renderCards() })
        navigation.addView(navButton(tr("refresh")) { viewMode = "catalog"; loadSource() })
        navigation.addView(navButton(tr("pin")) { showPinSettings() })
        navigation.addView(navButton("🌐") { showLanguagePicker(firstRun = false) })
        val navigationScroll = HorizontalScrollView(this).apply {
            isHorizontalScrollBarEnabled = false
            isFocusable = false
            addView(navigation)
        }
        root.addView(navigationScroll, LinearLayout.LayoutParams(-1, dp(54)))
        root.addView(Button(this).apply {
            text = tr("continue")
            isAllCaps = false
            textSize = 15f
            stylePill(this, 0xff6750a4.toInt())
            enableTvFocus(this)
            setOnClickListener { showContinueWatching() }
        }, LinearLayout.LayoutParams(-1, dp(46)).apply {
            setMargins(dp(3), dp(2), dp(3), dp(5))
        })

        sourceButtons.clear()
        val tabs = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        AdultSources.all.forEach { source ->
            val button = Button(this).apply {
                text = source.name
                isAllCaps = false
                stylePill(this, if (source.id == selected.id) 0xff7657d5.toInt() else 0xff26364f.toInt())
                enableTvFocus(this)
                setOnClickListener {
                    selected = source
                    sourceButtons.forEach { (id, tab) ->
                        stylePill(tab, if (id == selected.id) 0xff7657d5.toInt() else 0xff26364f.toInt())
                    }
                    viewMode = "catalog"
                    loadSource()
                }
            }
            sourceButtons[source.id] = button
            tabs.addView(button, LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, dp(52)
            ).apply {
                setMargins(dp(5), dp(3), dp(5), dp(5))
            })
            button.minWidth = dp(132)
        }
        val sourceScroll = HorizontalScrollView(this).apply {
            isHorizontalScrollBarEnabled = false
            isFocusable = false
            addView(tabs)
        }
        root.addView(sourceScroll, LinearLayout.LayoutParams(-1, dp(60)))

        val scroll = ScrollView(this)
        content = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        scroll.addView(content)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        setContentView(root)
        // Give Fire TV users an obvious starting focus on the active source tab.
        root.post { sourceButtons[selected.id]?.requestFocus() }
        renderCards()
        loadSource()
    }

    private fun stylePill(button: Button, color: Int = 0xff26364f.toInt()) {
        button.isAllCaps = false
        button.setTextColor(Color.WHITE)
        button.textSize = 13f
        button.minHeight = 0
        button.minimumHeight = 0
        button.setPadding(dp(9), dp(5), dp(9), dp(5))
        button.background = GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(18).toFloat()
            setStroke(dp(1), 0xff425674.toInt())
        }
        button.stateListAnimator = null
    }

    /**
     * High-contrast focus treatment for Android TV / Fire TV remotes.
     * Foreground keeps the original button and card colors intact.
     */
    // Shared focus styling is applied to every interactive element on the TV home screen.
    private fun enableTvFocus(view: View) {
        view.isFocusable = true
        view.isFocusableInTouchMode = false
        fun focusFrame(active: Boolean) = GradientDrawable().apply {
            setColor(if (active) 0x22ffd54f else Color.TRANSPARENT)
            cornerRadius = dp(14).toFloat()
            setStroke(
                dp(if (active) 3 else 1),
                if (active) 0xffffd54f.toInt() else 0x554f6685
            )
        }
        view.foreground = focusFrame(false)
        view.setOnFocusChangeListener { focusedView, focused ->
            focusedView.foreground = focusFrame(focused)
            focusedView.animate().cancel()
            focusedView.animate()
                .scaleX(if (focused) 1.045f else 1f)
                .scaleY(if (focused) 1.045f else 1f)
                .alpha(if (focused) 1f else 0.96f)
                .setDuration(140)
                .start()
            focusedView.elevation = if (focused) dp(8).toFloat() else 0f
        }
    }

    private fun navButton(title: String, action: () -> Unit): Button {
        return Button(this).apply {
            text = title
            isAllCaps = false
            isFocusable = true
            stylePill(this)
            enableTvFocus(this)
            setOnClickListener { action() }
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, dp(48)).apply {
                setMargins(dp(3), dp(5), dp(3), dp(5))
            }
            minWidth = dp(76)
        }
    }

    private fun showContinueWatching() {
        val store = getSharedPreferences("pashxxx_playback", MODE_PRIVATE)
        val entries = runCatching { JSONArray(store.getString("continue_list", "[]")) }.getOrElse { JSONArray() }
        val items = (0 until entries.length()).mapNotNull { entries.optJSONObject(it) }
        if (items.isEmpty()) {
            Toast.makeText(this, tx("Нет незавершённых видео"), Toast.LENGTH_SHORT).show()
            return
        }
        val labels = items.map {
            val seconds = it.optLong("position") / 1000
            "${it.optString("title")}  ·  ${seconds / 60}:${(seconds % 60).toString().padStart(2, '0')}"
        }.toTypedArray()
        AlertDialog.Builder(this)
            .setTitle(tx("Продолжить просмотр"))
            .setItems(labels) { _, index ->
                val item = items[index]
                startActivity(
                    android.content.Intent(this, VideoPlayerActivity::class.java)
                        .putExtra("title", item.optString("title"))
                        .putExtra("url", item.optString("url"))
                        .putExtra("page_url", item.optString("page_url"))
                )
            }
            .setNeutralButton(tx("Очистить список")) { _, _ ->
                AlertDialog.Builder(this)
                    .setTitle(tx("Очистить список?"))
                    .setMessage(tx("Список продолжения будет очищен."))
                    .setNegativeButton(tx("Отмена"), null)
                    .setPositiveButton(tx("Очистить")) { _, _ ->
                        val edit = store.edit()
                        items.forEach {
                            val hash = java.security.MessageDigest.getInstance("SHA-256")
                                .digest(it.optString("url").toByteArray()).joinToString("") { b -> "%02x".format(b) }
                            edit.remove("position_" + hash)
                        }
                        edit.remove("continue_list").remove("continue_entry").apply()
                    }.show()
            }
            .setNegativeButton(tr("back"), null)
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
            Toast.makeText(this, tx("Нет видео, которое можно продолжить"), Toast.LENGTH_SHORT).show()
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
        sourceStatus = "${tr("connecting")} ${sourceAtRequest.name}…"
        renderCards()
        worker.execute {
            val result = loadSourceWithRetry(sourceAtRequest)
            runOnUiThread {
                if (selected.id != sourceAtRequest.id || viewMode != "catalog") return@runOnUiThread
                val cards = result.getOrNull().orEmpty()
                cards.forEach { catalog[it.pageUrl] = it }
                if (result.isSuccess) {
                    sourceStatus = "${tr("catalog_updated")} · ${cards.size}"
                    persistLocalData()
                } else {
                    val cachedCount = catalog.values.count { it.sourceId == sourceAtRequest.id }
                    sourceStatus = if (cachedCount > 0) {
                        when (AppLanguage.current(this)) {
                            "de" -> "Quelle konnte nicht aktualisiert werden. Gespeicherte Einträge: $cachedCount."
                            "en" -> "Could not refresh source. Cached items: $cachedCount."
                            else -> "Не удалось обновить источник. Показаны сохранённые карточки ($cachedCount)."
                        }
                    } else {
                        tx("Источник временно недоступен. Повторите обновление позже.")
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
            "favorites" -> tr("favorites")
            "history" -> tr("history")
            else -> selected.name
        }
        content.addView(label("$heading · ${visible.size}"))
        if (viewMode == "catalog" && sourceStatus.isNotBlank()) {
            content.addView(label(sourceStatus))
        }
        if (viewMode == "history" && history.isNotEmpty()) {
            content.addView(Button(this).apply {
                text = tr("clear_history")
                isAllCaps = false
                stylePill(this)
                enableTvFocus(this)
                setOnClickListener {
                    AlertDialog.Builder(this@MainActivity)
                        .setTitle(tx("Очистить историю?"))
                        .setMessage(tx("Все записи истории просмотров будут удалены. Избранное останется без изменений."))
                        .setNegativeButton(tx("Отмена"), null)
                        .setPositiveButton(tx("Очистить")) { _, _ ->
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
                text = tr("clear_cache")
                isAllCaps = false
                stylePill(this)
                enableTvFocus(this)
                setOnClickListener {
                    posters.evictAll()
                    Toast.makeText(this@MainActivity, tx("Кэш изображений очищен"), Toast.LENGTH_SHORT).show()
                    renderCards()
                }
            }, LinearLayout.LayoutParams(-1, dp(44)).apply {
                setMargins(dp(7), dp(2), dp(7), dp(6))
            })
        }
        if (visible.isEmpty()) {
            val message = when {
                searchQuery.isNotBlank() -> tr("not_found")
                viewMode == "favorites" -> tr("empty_favorites")
                viewMode == "history" -> tr("empty_history")
                else -> tr("empty_catalog")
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
            isFocusableInTouchMode = false
            background = GradientDrawable().apply {
                setColor(0xff182337.toInt())
                cornerRadius = dp(16).toFloat()
                setStroke(dp(1), 0xff344762.toInt())
            }
            setPadding(dp(7), dp(7), dp(7), dp(7))
            enableTvFocus(this)
            setOnClickListener { playCard(card) }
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
            text = if (favorites.contains(card.pageUrl)) tr("in_favorites") else tr("add_favorite")
            textSize = 11f
            isAllCaps = false
            stylePill(this, 0xff314764.toInt())
            enableTvFocus(this)
            setOnClickListener {
                if (!favorites.add(card.pageUrl)) favorites.remove(card.pageUrl)
                persistLocalData()
                renderCards()
            }
        }
        cardRoot.addView(favoriteButton, LinearLayout.LayoutParams(-1, dp(42)))
        if (viewMode == "history") {
            cardRoot.addView(Button(this).apply {
                text = tr("remove_history")
                textSize = 10f
                isAllCaps = false
                stylePill(this)
                enableTvFocus(this)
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
            .setMessage("Источник: ${card.sourceName}\n\nЕсли страница открыто предоставляет MP4/HLS, видео запустится в Media3. В остальных случаях откроется официальный плеер сайта во встроенном WebView.")
            .setNegativeButton(tx("Назад"), null)
            .setNeutralButton(if (favorites.contains(card.pageUrl)) tx("Убрать из избранного") else tx("В избранное")) { _, _ ->
                if (!favorites.add(card.pageUrl)) favorites.remove(card.pageUrl)
                persistLocalData()
                renderCards()
            }
            .setPositiveButton(tr("watch")) { _, _ -> playCard(card) }
            .show()
    }

    private fun playCard(card: VideoCard) {
        history.remove(card.pageUrl)
        history.add(0, card.pageUrl)
        while (history.size > 100) history.removeAt(history.lastIndex)
        persistLocalData()
        Toast.makeText(this, tx("Загружаю видео…"), Toast.LENGTH_SHORT).show()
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
                    openOfficialPlayback(card, detail?.first ?: card.title)
                }
            }
        }
    }

    private fun openOfficialPlayback(card: VideoCard, resolvedTitle: String) {
        startActivity(
            android.content.Intent(this, OfficialPlaybackActivity::class.java)
                .putExtra(OfficialPlaybackActivity.EXTRA_URL, card.pageUrl)
                .putExtra(OfficialPlaybackActivity.EXTRA_TITLE, resolvedTitle)
                .putExtra(OfficialPlaybackActivity.EXTRA_SOURCE_ID, card.sourceId)
        )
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
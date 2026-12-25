package com.pvul.adulttv.ui

import android.content.Context

object AppLanguage {
    private const val PREFS = "pasha_flix_data"
    private const val KEY = "app_language"
    private val dictionaries = mapOf(
        "de" to mapOf(
            "choose_language" to "Sprache auswählen",
            "age_title" to "PASHXXX · 18+",
            "language_subtitle" to "Wähle die Sprache für PASHXXX",
            "catalog" to "Katalog", "favorites" to "Favoriten", "history" to "Verlauf",
            "refresh" to "Aktualisieren", "settings" to "Einstellungen",
            "search" to "Titel suchen…", "continue" to "▶  Wiedergabe fortsetzen",
            "pin" to "PIN", "source_loading" to "Verbinde mit",
            "catalog_updated" to "Katalog aktualisiert",
            "load_more" to "Mehr laden", "loading_more" to "Videos werden geladen…",
            "empty_favorites" to "Noch keine Favoriten. Füge Videos mit ☆ hinzu.",
            "empty_history" to "Der Verlauf ist noch leer.",
            "empty_catalog" to "Katalog leer. Quelle aktualisieren oder Verbindung prüfen.",
            "not_found" to "Nichts gefunden.",
            "clear_history" to "Wiedergabeverlauf löschen",
            "clear_cache" to "Poster-Cache leeren",
            "watch" to "Ansehen", "back" to "Zurück", "source" to "Quelle",
            "add_favorite" to "☆ Zu Favoriten", "in_favorites" to "★ In Favoriten",
            "remove_history" to "Aus Verlauf entfernen",
            "parental_control" to "Kindersicherung", "enter_pin" to "PIN eingeben",
            "wrong_pin" to "Falsche PIN", "exit" to "Beenden",
            "age_message" to "Diese App ist ausschließlich für Erwachsene bestimmt. Mit dem Fortfahren bestätigst du, dass du mindestens 18 Jahre alt bist.",
            "age_yes" to "OK, ich bin 18, ich verstehe",
            "language" to "Sprache ändern",
            "connecting" to "Verbinde mit", "playback_error" to "Wiedergabe fehlgeschlagen",
            "playback_error_message" to "Der Stream ist möglicherweise nicht direkt verfügbar, erfordert eine Anmeldung oder verwendet einen nicht unterstützten Schutz. Du kannst es erneut versuchen oder die Originalseite öffnen.",
            "close" to "Schließen", "retry" to "Erneut versuchen", "open_site" to "Auf Website öffnen",
            "invalid_url" to "Ungültige Seitenadresse", "remote_help" to "‹  ZURÜCK     FERNBEDIENUNG: Pfeile bewegen den Cursor · OK klicken"
        ),
        "ru" to mapOf(
            "choose_language" to "Выберите язык",
            "age_title" to "PASHXXX · 18+",
            "language_subtitle" to "Выберите язык приложения PASHXXX",
            "catalog" to "Каталог", "favorites" to "Избранное", "history" to "История",
            "refresh" to "Обновить", "settings" to "Настройки",
            "search" to "Поиск по названию…", "continue" to "▶  Продолжить просмотр",
            "pin" to "PIN", "source_loading" to "Подключение к",
            "catalog_updated" to "Каталог обновлён",
            "load_more" to "Загрузить ещё видео", "loading_more" to "Загружаю видео…",
            "empty_favorites" to "Пока нет избранных видео. Добавляйте их кнопкой ☆.",
            "empty_history" to "История пока пуста.",
            "empty_catalog" to "Каталог пуст. Обновите источник или проверьте подключение.",
            "not_found" to "Ничего не найдено.",
            "clear_history" to "Очистить историю просмотров",
            "clear_cache" to "Очистить кэш постеров",
            "watch" to "Смотреть", "back" to "Назад", "source" to "Источник",
            "add_favorite" to "☆ В избранное", "in_favorites" to "★ В избранном",
            "remove_history" to "Убрать из истории",
            "parental_control" to "Родительский контроль", "enter_pin" to "Введите родительский PIN",
            "wrong_pin" to "Неверный PIN", "exit" to "Выход",
            "age_message" to "Это приложение предназначено только для совершеннолетних пользователей. Продолжая, вы подтверждаете, что вам исполнилось 18 лет.",
            "age_yes" to "OK, мне есть 18, я понимаю",
            "language" to "Изменить язык",
            "connecting" to "Подключение к", "playback_error" to "Не удалось воспроизвести",
            "playback_error_message" to "Поток может быть недоступен напрямую, требовать авторизации или использовать неподдерживаемую защиту. Можно повторить запрос или открыть оригинальную страницу сайта.",
            "close" to "Закрыть", "retry" to "Повторить", "open_site" to "Открыть на сайте",
            "invalid_url" to "Некорректный адрес страницы", "remote_help" to "‹  НАЗАД     ПУЛЬТ: стрелки — курсор · OK — нажать"
        ),
        "en" to mapOf(
            "choose_language" to "Choose language",
            "age_title" to "PASHXXX · 18+",
            "language_subtitle" to "Select the language for PASHXXX",
            "catalog" to "Catalog", "favorites" to "Favorites", "history" to "History",
            "refresh" to "Refresh", "settings" to "Settings",
            "search" to "Search titles…", "continue" to "▶  Continue watching",
            "pin" to "PIN", "source_loading" to "Connecting to",
            "catalog_updated" to "Catalog updated",
            "load_more" to "Load more videos", "loading_more" to "Loading videos…",
            "empty_favorites" to "No favorites yet. Add videos using ☆.",
            "empty_history" to "Your viewing history is empty.",
            "empty_catalog" to "Catalog is empty. Refresh the source or check your connection.",
            "not_found" to "Nothing found.",
            "clear_history" to "Clear viewing history",
            "clear_cache" to "Clear poster cache",
            "watch" to "Watch", "back" to "Back", "source" to "Source",
            "add_favorite" to "☆ Add to favorites", "in_favorites" to "★ In favorites",
            "remove_history" to "Remove from history",
            "parental_control" to "Parental control", "enter_pin" to "Enter parental PIN",
            "wrong_pin" to "Incorrect PIN", "exit" to "Exit",
            "age_message" to "This app is intended for adults only. By continuing, you confirm that you are at least 18 years old.",
            "age_yes" to "OK, I’m 18, I understand",
            "language" to "Change language",
            "connecting" to "Connecting to", "playback_error" to "Playback failed",
            "playback_error_message" to "The stream may be unavailable directly, require sign-in, or use unsupported protection. You can retry or open the original website.",
            "close" to "Close", "retry" to "Retry", "open_site" to "Open website",
            "invalid_url" to "Invalid page address", "remote_help" to "‹  BACK     REMOTE: arrows move cursor · OK to click"
        )
    )

    fun current(context: Context): String =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY, "").orEmpty()

    fun save(context: Context, language: String) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY, language).apply()
    }


    fun literal(context: Context, russian: String): String {
        val language = current(context).ifBlank { "de" }
        val translations = mapOf(
            "Продолжить" to listOf("Fortfahren", "Продолжить", "Continue"),
            "Выход" to listOf("Beenden", "Выход", "Exit"),
            "Текущий PIN" to listOf("Aktuelle PIN", "Текущий PIN", "Current PIN"),
            "Введите текущий PIN, чтобы изменить или отключить защиту." to listOf("Gib die aktuelle PIN ein, um den Schutz zu ändern oder zu deaktivieren.", "Введите текущий PIN, чтобы изменить или отключить защиту.", "Enter your current PIN to change or disable protection."),
            "Отмена" to listOf("Abbrechen", "Отмена", "Cancel"),
            "Проверить" to listOf("Prüfen", "Проверить", "Verify"),
            "Новый PIN (4–8 цифр)" to listOf("Neue PIN (4–8 Ziffern)", "Новый PIN (4–8 цифр)", "New PIN (4–8 digits)"),
            "Установить родительский PIN" to listOf("Kindersicherungs-PIN festlegen", "Установить родительский PIN", "Set parental PIN"),
            "PIN будет запрашиваться при каждом запуске приложения." to listOf("Die PIN wird bei jedem App-Start abgefragt.", "PIN будет запрашиваться при каждом запуске приложения.", "The PIN will be requested every time the app starts."),
            "Отключить PIN" to listOf("PIN deaktivieren", "Отключить PIN", "Disable PIN"),
            "Родительский PIN отключён" to listOf("Kindersicherungs-PIN deaktiviert", "Родительский PIN отключён", "Parental PIN disabled"),
            "Сохранить" to listOf("Speichern", "Сохранить", "Save"),
            "Родительский PIN сохранён" to listOf("Kindersicherungs-PIN gespeichert", "Родительский PIN сохранён", "Parental PIN saved"),
            "PIN должен содержать 4–8 цифр" to listOf("Die PIN muss 4–8 Ziffern enthalten", "PIN должен содержать 4–8 цифр", "PIN must contain 4–8 digits"),
            "Нет незавершённых видео" to listOf("Keine unvollständigen Videos", "Нет незавершённых видео", "No unfinished videos"),
            "Продолжить просмотр" to listOf("Wiedergabe fortsetzen", "Продолжить просмотр", "Continue watching"),
            "Очистить список" to listOf("Liste leeren", "Очистить список", "Clear list"),
            "Очистить список?" to listOf("Liste leeren?", "Очистить список?", "Clear list?"),
            "Список продолжения будет очищен." to listOf("Die Liste zum Fortsetzen wird geleert.", "Список продолжения будет очищен.", "The continue-watching list will be cleared."),
            "Очистить" to listOf("Leeren", "Очистить", "Clear"),
            "Нет видео, которое можно продолжить" to listOf("Kein Video zum Fortsetzen", "Нет видео, которое можно продолжить", "No video to resume"),
            "Источник временно недоступен. Повторите обновление позже." to listOf("Quelle vorübergehend nicht verfügbar. Bitte später erneut versuchen.", "Источник временно недоступен. Повторите обновление позже.", "Source temporarily unavailable. Please try again later."),
            "Очистить историю?" to listOf("Verlauf löschen?", "Очистить историю?", "Clear history?"),
            "Все записи истории просмотров будут удалены. Избранное останется без изменений." to listOf("Der gesamte Wiedergabeverlauf wird gelöscht. Favoriten bleiben erhalten.", "Все записи истории просмотров будут удалены. Избранное останется без изменений.", "All viewing history entries will be deleted. Favorites will remain unchanged."),
            "Кэш изображений очищен" to listOf("Bild-Cache geleert", "Кэш изображений очищен", "Image cache cleared"),
            "Назад" to listOf("Zurück", "Назад", "Back"),
            "Убрать из избранного" to listOf("Aus Favoriten entfernen", "Убрать из избранного", "Remove from favorites"),
            "В избранное" to listOf("Zu Favoriten", "В избранное", "Add to favorites"),
            "Загружаю видео…" to listOf("Video wird geladen…", "Загружаю видео…", "Loading video…"),
            "Продолжить просмотр" to listOf("Wiedergabe fortsetzen", "Продолжить просмотр", "Continue watching")
        )
        return translations[russian]?.get(if (language == "de") 0 else if (language == "en") 2 else 1) ?: russian
    }

    fun text(context: Context, key: String): String {
        val language = current(context).ifBlank { "de" }
        return dictionaries[language]?.get(key) ?: dictionaries["de"]?.get(key) ?: key
    }
}

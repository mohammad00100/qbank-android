package shop.jokerx.qbank.core.theme

import android.content.Context
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class AppThemeMode { SYSTEM, LIGHT, DARK, OLED_BLACK }

enum class ReadingFontScale(val multiplier: Float) {
    COMPACT(0.92f),
    STANDARD(1.0f),
    COMFORTABLE(1.12f),
    LARGE(1.24f)
}

enum class AppLanguage(val tag: String, val label: String) {
    ENGLISH("en", "English"),
    ARABIC("ar", "العربية")
}

object ThemePrefs {
    private const val PREF = "qbank_theme_prefs"
    private const val KEY_MODE = "theme_mode"
    private const val KEY_FONT = "reading_font_scale"
    private const val KEY_LANG = "app_language"

    private val _mode = MutableStateFlow(AppThemeMode.SYSTEM)
    val mode: StateFlow<AppThemeMode> = _mode.asStateFlow()

    private val _fontScale = MutableStateFlow(ReadingFontScale.STANDARD)
    val fontScale: StateFlow<ReadingFontScale> = _fontScale.asStateFlow()

    // Primary default language is English ("en")
    private val _language = MutableStateFlow(AppLanguage.ENGLISH)
    val language: StateFlow<AppLanguage> = _language.asStateFlow()

    fun init(context: Context) {
        val sp = context.getSharedPreferences(PREF, Context.MODE_PRIVATE)
        val rawMode = sp.getString(KEY_MODE, "SYSTEM")
        _mode.value = runCatching { AppThemeMode.valueOf(rawMode ?: "SYSTEM") }.getOrDefault(AppThemeMode.SYSTEM)
        val rawFont = sp.getString(KEY_FONT, "STANDARD")
        _fontScale.value = runCatching { ReadingFontScale.valueOf(rawFont ?: "STANDARD") }.getOrDefault(ReadingFontScale.STANDARD)
        val rawLang = sp.getString(KEY_LANG, AppLanguage.ENGLISH.name)
        val resolved = runCatching { AppLanguage.valueOf(rawLang ?: AppLanguage.ENGLISH.name) }.getOrDefault(AppLanguage.ENGLISH)
        _language.value = resolved
        applyLocale(resolved)
    }

    fun setMode(context: Context, mode: AppThemeMode) {
        context.getSharedPreferences(PREF, Context.MODE_PRIVATE).edit().putString(KEY_MODE, mode.name).apply()
        _mode.value = mode
    }

    fun setFontScale(context: Context, scale: ReadingFontScale) {
        context.getSharedPreferences(PREF, Context.MODE_PRIVATE).edit().putString(KEY_FONT, scale.name).apply()
        _fontScale.value = scale
    }

    fun setLanguage(context: Context, lang: AppLanguage) {
        context.getSharedPreferences(PREF, Context.MODE_PRIVATE).edit().putString(KEY_LANG, lang.name).apply()
        _language.value = lang
        applyLocale(lang)
    }

    private fun applyLocale(lang: AppLanguage) {
        val locales = LocaleListCompat.forLanguageTags(lang.tag)
        if (AppCompatDelegate.getApplicationLocales() != locales) {
            AppCompatDelegate.setApplicationLocales(locales)
        }
    }
}

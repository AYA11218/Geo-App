package com.example.i18n

import android.content.Context
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.LayoutDirection
import java.util.Locale

enum class AppLanguage(
    val code: String,
    val nativeLabel: String,
    val englishLabel: String,
    val isRtl: Boolean = false
) {
    ENGLISH(code = "en", nativeLabel = "English", englishLabel = "English"),
    SPANISH(code = "es", nativeLabel = "Español", englishLabel = "Spanish"),
    FRENCH(code = "fr", nativeLabel = "Français", englishLabel = "French"),
    ARABIC(code = "ar", nativeLabel = "العربية", englishLabel = "Arabic", isRtl = true),
    AMHARIC(code = "am", nativeLabel = "አማርኛ", englishLabel = "Amharic"),
    CHINESE(code = "zh", nativeLabel = "中文", englishLabel = "Chinese");

    val layoutDirection: LayoutDirection
        get() = if (isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr

    val locale: Locale
        get() = when (this) {
            CHINESE -> Locale.SIMPLIFIED_CHINESE
            else -> Locale.forLanguageTag(code)
        }

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: ENGLISH
    }
}

class LanguagePreferences(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(
        PREFS_NAME,
        Context.MODE_PRIVATE
    )

    fun loadLanguage(): AppLanguage =
        AppLanguage.fromCode(prefs.getString(KEY_LANGUAGE, AppLanguage.ENGLISH.code))

    fun saveLanguage(language: AppLanguage) {
        prefs.edit().putString(KEY_LANGUAGE, language.code).apply()
    }

    private companion object {
        const val PREFS_NAME = "waymark_prefs"
        const val KEY_LANGUAGE = "selected_language"
    }
}

val LocalAppStrings = staticCompositionLocalOf<AppStrings> { EnglishStrings }
val LocalAppLanguage = staticCompositionLocalOf { AppLanguage.ENGLISH }

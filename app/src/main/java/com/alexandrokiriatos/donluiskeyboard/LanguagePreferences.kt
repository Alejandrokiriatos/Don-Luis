package com.alexandrokiriatos.donluiskeyboard

import android.content.Context

object LanguagePreferences {
    private const val PREFS = "translator_keyboard_prefs"
    const val SOURCE = "source_language"
    const val TARGET = "target_language"
    const val AUTO_CLIPBOARD = "auto_clipboard"
    const val TRANSLATE_MODE = "translate_mode"

    fun source(context: Context) = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        .getString(SOURCE, "es") ?: "es"
    fun target(context: Context) = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        .getString(TARGET, "en") ?: "en"
    fun autoClipboard(context: Context) = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        .getBoolean(AUTO_CLIPBOARD, true)
    fun translateMode(context: Context) = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        .getBoolean(TRANSLATE_MODE, true)

    fun saveLanguages(context: Context, source: String, target: String) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString(SOURCE, source).putString(TARGET, target).apply()
    }
    fun setAutoClipboard(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putBoolean(AUTO_CLIPBOARD, enabled).apply()
    }
    fun setTranslateMode(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putBoolean(TRANSLATE_MODE, enabled).apply()
    }
}

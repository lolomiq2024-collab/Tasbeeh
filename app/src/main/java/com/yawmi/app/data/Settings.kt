package com.yawmi.app.data

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/** إعدادات التطبيق العامة: اللغة، نوع الخط، حجم الخط. */
object AppSettings {
    var lang by mutableStateOf("ar")
    var font by mutableStateOf("cairo")
    var fontScale by mutableFloatStateOf(1f)

    private var loaded = false

    private fun prefs(ctx: Context) = ctx.getSharedPreferences("settings", Context.MODE_PRIVATE)

    fun load(ctx: Context) {
        if (loaded) return
        loaded = true
        val p = prefs(ctx)
        lang = p.getString("lang", "ar") ?: "ar"
        font = p.getString("font", "cairo") ?: "cairo"
        fontScale = p.getFloat("fontScale", 1f)
    }

    fun setLang(ctx: Context, v: String) {
        lang = v
        prefs(ctx).edit().putString("lang", v).apply()
    }

    fun setFont(ctx: Context, v: String) {
        font = v
        prefs(ctx).edit().putString("font", v).apply()
    }

    fun setFontScale(ctx: Context, v: Float) {
        fontScale = v
        prefs(ctx).edit().putFloat("fontScale", v).apply()
    }
}

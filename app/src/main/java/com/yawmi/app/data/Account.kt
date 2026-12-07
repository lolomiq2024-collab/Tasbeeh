package com.yawmi.app.data

import android.content.Context
import android.util.Patterns
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.security.MessageDigest
import java.security.SecureRandom

/**
 * حساب محلي على الجهاز فقط (إيميل أو رقم هاتف + كلمة مرور).
 * لا يوجد خادم ولا تحقق برمز؛ كلمة المرور تُحفظ مُجزَّأة (SHA-256 مع ملح).
 * دوال التسجيل والدخول تعيد null عند النجاح أو نص الخطأ بالعربية.
 */
object Account {
    var current by mutableStateOf<String?>(null)

    private fun prefs(ctx: Context) = ctx.getSharedPreferences("account", Context.MODE_PRIVATE)

    fun load(ctx: Context) {
        current = prefs(ctx).getString("current", null)
    }

    private fun String.latin(): String = map {
        when (it) {
            in '٠'..'٩' -> '0' + (it - '٠')
            in '۰'..'۹' -> '0' + (it - '۰')
            else -> it
        }
    }.joinToString("")

    /** kind: 0 بريد إلكتروني، 1 رقم هاتف. يعيد المعرّف بعد التطبيع أو null إن كان غير صالح. */
    private fun normalize(kind: Int, raw: String): String? {
        val s = raw.trim().latin()
        return if (kind == 0) {
            val e = s.lowercase()
            if (Patterns.EMAIL_ADDRESS.matcher(e).matches()) e else null
        } else {
            val c = s.replace(Regex("[\\s\\-().]"), "")
            if (Regex("^\\+?[0-9]{8,15}$").matches(c)) c else null
        }
    }

    private fun hash(pass: String, salt: String): String =
        MessageDigest.getInstance("SHA-256")
            .digest((salt + pass).toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }

    private fun newSalt(): String =
        ByteArray(16).also { SecureRandom().nextBytes(it) }.joinToString("") { "%02x".format(it) }

    fun register(ctx: Context, kind: Int, raw: String, pass: String, pass2: String): String? {
        val id = normalize(kind, raw)
            ?: return if (kind == 0) "البريد الإلكتروني غير صالح" else "رقم الهاتف غير صالح"
        if (pass.length < 6) return "كلمة المرور يجب ألا تقل عن 6 أحرف"
        if (pass != pass2) return "كلمتا المرور غير متطابقتين"
        val p = prefs(ctx)
        if (p.contains("u_$id")) return "الحساب موجود مسبقًا"
        val salt = newSalt()
        p.edit().putString("u_$id", "$salt:${hash(pass, salt)}").putString("current", id).apply()
        current = id
        return null
    }

    fun login(ctx: Context, kind: Int, raw: String, pass: String): String? {
        val bad = "بيانات الدخول غير صحيحة"
        val id = normalize(kind, raw) ?: return bad
        val p = prefs(ctx)
        val stored = p.getString("u_$id", null) ?: return bad
        val parts = stored.split(":")
        if (parts.size != 2 || hash(pass, parts[0]) != parts[1]) return bad
        p.edit().putString("current", id).apply()
        current = id
        return null
    }

    fun logout(ctx: Context) {
        prefs(ctx).edit().remove("current").apply()
        current = null
    }
}

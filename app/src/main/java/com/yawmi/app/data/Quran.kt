package com.yawmi.app.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.time.LocalDate

data class Surah(val number: Int, val name: String, val ayahs: List<String>)

val SurahNames = listOf(
    "الفاتحة", "البقرة", "آل عمران", "النساء", "المائدة", "الأنعام", "الأعراف", "الأنفال", "التوبة", "يونس",
    "هود", "يوسف", "الرعد", "إبراهيم", "الحجر", "النحل", "الإسراء", "الكهف", "مريم", "طه",
    "الأنبياء", "الحج", "المؤمنون", "النور", "الفرقان", "الشعراء", "النمل", "القصص", "العنكبوت", "الروم",
    "لقمان", "السجدة", "الأحزاب", "سبأ", "فاطر", "يس", "الصافات", "ص", "الزمر", "غافر",
    "فصلت", "الشورى", "الزخرف", "الدخان", "الجاثية", "الأحقاف", "محمد", "الفتح", "الحجرات", "ق",
    "الذاريات", "الطور", "النجم", "القمر", "الرحمن", "الواقعة", "الحديد", "المجادلة", "الحشر", "الممتحنة",
    "الصف", "الجمعة", "المنافقون", "التغابن", "الطلاق", "التحريم", "الملك", "القلم", "الحاقة", "المعارج",
    "نوح", "الجن", "المزمل", "المدثر", "القيامة", "الإنسان", "المرسلات", "النبأ", "النازعات", "عبس",
    "التكوير", "الانفطار", "المطففين", "الانشقاق", "البروج", "الطارق", "الأعلى", "الغاشية", "الفجر", "البلد",
    "الشمس", "الليل", "الضحى", "الشرح", "التين", "العلق", "القدر", "البينة", "الزلزلة", "العاديات",
    "القارعة", "التكاثر", "العصر", "الهمزة", "الفيل", "قريش", "الماعون", "الكوثر", "الكافرون", "النصر",
    "المسد", "الإخلاص", "الفلق", "الناس"
)

/**
 * نص المصحف (الرسم العثماني).
 * الأولوية: ملف مضمّن في التطبيق (assets/quran.json، يضعه ملف البناء)،
 * ثم نسخة محفوظة على الجهاز، ثم تحميل لمرة واحدة من الإنترنت وحفظه للاستخدام دون اتصال.
 */
object QuranRepo {
    private const val URL = "https://api.alquran.cloud/v1/quran/quran-uthmani"

    @Volatile
    private var cache: List<Surah>? = null

    suspend fun load(ctx: Context): List<Surah> {
        cache?.let { return it }
        val app = ctx.applicationContext
        val result = withContext(Dispatchers.IO) {
            val bundled = try {
                app.assets.open("quran.json").bufferedReader(Charsets.UTF_8).use { it.readText() }
            } catch (e: Exception) {
                null
            }
            val fromAsset = bundled?.let {
                try {
                    parse(it)
                } catch (e: Exception) {
                    null
                }
            }
            fromAsset ?: cachedParse(app, "quran.json", URL) { parse(it) }
        }
        cache = result
        return result
    }

    private fun parse(json: String): List<Surah> {
        val surahs = JSONObject(json).getJSONObject("data").getJSONArray("surahs")
        if (surahs.length() != 114) throw IllegalStateException("bad quran data")
        return List(surahs.length()) { i ->
            val s = surahs.getJSONObject(i)
            val a = s.getJSONArray("ayahs")
            Surah(
                s.getInt("number"),
                s.getString("name"),
                List(a.length()) { j -> a.getJSONObject(j).getString("text") }
            )
        }
    }
}

/** موضع الآية داخل المصحف كله (يبدأ من 0). */
fun globalIndex(surahs: List<Surah>, surah: Int, ayah: Int): Int =
    surahs.take(surah - 1).sumOf { it.ayahs.size } + ayah

/** يحوّل الموضع العام إلى (رقم السورة من 1، رقم الآية من 0). */
fun locate(surahs: List<Surah>, g: Int): Pair<Int, Int> {
    var r = g
    for ((i, s) in surahs.withIndex()) {
        if (r < s.ayahs.size) return (i + 1) to r
        r -= s.ayahs.size
    }
    return surahs.size to (surahs.last().ayahs.size - 1)
}

/** حفظ تقدّم الختمة: آخر آية قرأها المستخدم، عدد الختمات المكتملة، ومدة الخطة. */
class KhatmaStore(ctx: Context) {
    private val p = ctx.getSharedPreferences("khatma", Context.MODE_PRIVATE)

    var pos: Int
        get() = p.getInt("pos", -1)
        set(v) {
            p.edit().putInt("pos", v).apply()
        }

    var done: Int
        get() = p.getInt("done", 0)
        set(v) {
            p.edit().putInt("done", v).apply()
        }

    var days: Int
        get() = p.getInt("days", 30)
        set(v) {
            p.edit().putInt("days", v).apply()
        }

    /** موضع بداية اليوم، لحساب ما قُرئ اليوم. */
    fun dayBase(): Int {
        val today = LocalDate.now().toEpochDay()
        if (p.getLong("dd", -1L) != today) {
            p.edit().putLong("dd", today).putInt("db", pos).apply()
        }
        return p.getInt("db", -1)
    }
}

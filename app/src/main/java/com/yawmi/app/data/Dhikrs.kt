package com.yawmi.app.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/**
 * ذكر واحد وإعداداته وعدّاداته.
 * [onGoal] و[onDaily]: 0 انتقال مباشر، 1 اسأل أولاً، 2 لا تنتقل.
 * [vibPress] و[vibGoal] و[vibDaily]: 0 بدون، 1 ضعيف، 2 متوسط، 3 قوي.
 * [goal] و[dailyGoal]: صفر يعني مفتوحًا بدون هدف.
 */
data class DhikrItem(
    val id: Long,
    val title: String,
    val quranic: Boolean = false,
    val goal: Int = 0,
    val dailyGoal: Int = 0,
    val onGoal: Int = 1,
    val onDaily: Int = 2,
    val vibPress: Int = 1,
    val vibGoal: Int = 2,
    val vibDaily: Int = 2,
    val sound: Boolean = true,
    val showTotal: Boolean = true,
    val showDaily: Boolean = true,
    val showRounds: Boolean = true,
    val count: Int = 0,
    val total: Int = 0,
    val rounds: Int = 0,
    val today: Int = 0,
    val day: String = ""
)

object DhikrStore {
    private val seeds = listOf(
        "سُبْحَانَ ٱللَّهِ" to 33,
        "ٱلْحَمْدُ لِلَّهِ" to 33,
        "ٱللَّهُ أَكْبَرُ" to 34,
        "لَا إِلَٰهَ إِلَّا ٱللَّهُ" to 100
    )

    fun load(ctx: Context): List<DhikrItem> {
        val p = ctx.getSharedPreferences("tasbeeh", Context.MODE_PRIVATE)
        val raw = p.getString("items_v2", null)
        if (raw != null) {
            try {
                val arr = JSONArray(raw)
                val out = ArrayList<DhikrItem>()
                for (i in 0 until arr.length()) out.add(fromJson(arr.getJSONObject(i)))
                if (out.isNotEmpty()) return out
            } catch (e: Exception) {
            }
        }
        // أول تشغيل بعد التحديث: نحافظ على عدّادات الأذكار الأربعة القديمة
        return seeds.mapIndexed { i, s ->
            DhikrItem(
                id = i + 1L, title = s.first, quranic = true, goal = s.second, onGoal = 2,
                count = p.getInt("c$i", 0), rounds = p.getInt("r$i", 0), total = p.getInt("t$i", 0)
            )
        }
    }

    fun save(ctx: Context, items: List<DhikrItem>) {
        val arr = JSONArray()
        items.forEach { arr.put(toJson(it)) }
        ctx.getSharedPreferences("tasbeeh", Context.MODE_PRIVATE)
            .edit().putString("items_v2", arr.toString()).apply()
    }

    private fun toJson(d: DhikrItem): JSONObject = JSONObject().apply {
        put("id", d.id)
        put("title", d.title)
        put("quranic", d.quranic)
        put("goal", d.goal)
        put("dailyGoal", d.dailyGoal)
        put("onGoal", d.onGoal)
        put("onDaily", d.onDaily)
        put("vibPress", d.vibPress)
        put("vibGoal", d.vibGoal)
        put("vibDaily", d.vibDaily)
        put("sound", d.sound)
        put("showTotal", d.showTotal)
        put("showDaily", d.showDaily)
        put("showRounds", d.showRounds)
        put("count", d.count)
        put("total", d.total)
        put("rounds", d.rounds)
        put("today", d.today)
        put("day", d.day)
    }

    private fun fromJson(o: JSONObject): DhikrItem = DhikrItem(
        id = o.optLong("id"),
        title = o.optString("title", ""),
        quranic = o.optBoolean("quranic", false),
        goal = o.optInt("goal", 0),
        dailyGoal = o.optInt("dailyGoal", 0),
        onGoal = o.optInt("onGoal", 1),
        onDaily = o.optInt("onDaily", 2),
        vibPress = o.optInt("vibPress", 1),
        vibGoal = o.optInt("vibGoal", 2),
        vibDaily = o.optInt("vibDaily", 2),
        sound = o.optBoolean("sound", true),
        showTotal = o.optBoolean("showTotal", true),
        showDaily = o.optBoolean("showDaily", true),
        showRounds = o.optBoolean("showRounds", true),
        count = o.optInt("count", 0),
        total = o.optInt("total", 0),
        rounds = o.optInt("rounds", 0),
        today = o.optInt("today", 0),
        day = o.optString("day", "")
    )
}

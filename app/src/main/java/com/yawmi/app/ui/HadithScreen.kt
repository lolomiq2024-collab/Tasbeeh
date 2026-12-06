package com.yawmi.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yawmi.app.data.ar
import com.yawmi.app.data.cachedParse
import com.yawmi.app.data.norm
import org.json.JSONObject

private class Edition(val key: String, val title: String)

private val editions = listOf(
    Edition("ara-nawawi", "الأربعون النووية"),
    Edition("ara-qudsi", "الأحاديث القدسية"),
    Edition("ara-bukhari", "صحيح البخاري"),
    Edition("ara-muslim", "صحيح مسلم")
)

private class Hadith(val num: String, val text: String, val norm: String)

private fun parseHadiths(json: String): List<Hadith> {
    val arr = JSONObject(json).getJSONArray("hadiths")
    val out = ArrayList<Hadith>(arr.length())
    for (i in 0 until arr.length()) {
        val o = arr.getJSONObject(i)
        val t = o.optString("text").trim()
        if (t.isEmpty()) continue
        val num = o.optString("hadithnumber", "").ifEmpty { (i + 1).toString() }
        out.add(Hadith(num, t, t.norm()))
    }
    if (out.isEmpty()) throw IllegalStateException("empty edition")
    return out
}

@Composable
fun HadithScreen(padding: PaddingValues, onBack: () -> Unit) {
    val ctx = LocalContext.current
    var sel by remember { mutableIntStateOf(0) }
    var retry by remember { mutableIntStateOf(0) }
    var q by remember { mutableStateOf("") }
    val ed = editions[sel]
    val load = rememberLoad(ed.key, retry) {
        cachedParse(
            ctx.applicationContext, "hadith-${ed.key}.json",
            "https://cdn.jsdelivr.net/gh/fawazahmed0/hadith-api@1/editions/${ed.key}.json"
        ) { parseHadiths(it) }
    }

    Column(Modifier.fillMaxSize()) {
        SubHeader("الحديث الشريف", onBack)
        LazyRow(
            contentPadding = PaddingValues(horizontal = 18.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            itemsIndexed(editions) { i, e ->
                GlassBox(radius = 22.dp, alpha = if (i == sel) 0.32f else 0.10f, onClick = {
                    sel = i
                    q = ""
                }) {
                    Text(
                        e.title, color = if (i == sel) GoldSoft else Color.White,
                        fontFamily = UiFont, fontWeight = FontWeight.Bold, fontSize = 14.sp,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        GlassBox(Modifier.fillMaxWidth().padding(horizontal = 18.dp), radius = 22.dp, alpha = 0.14f) {
            BasicTextField(
                value = q,
                onValueChange = { q = it },
                singleLine = true,
                textStyle = TextStyle(color = Color.White, fontFamily = UiFont, fontSize = 15.sp),
                cursorBrush = SolidColor(Gold),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                decorationBox = { inner ->
                    if (q.isEmpty()) {
                        Text("ابحث في الأحاديث", color = Color.White.copy(0.5f), fontFamily = UiFont, fontSize = 15.sp)
                    }
                    inner()
                }
            )
        }
        Spacer(Modifier.height(10.dp))
        LoadView(load, { retry++ }) { list ->
            val nq = q.norm()
            val shown = remember(list, nq) {
                if (nq.isEmpty()) list else list.filter { it.norm.contains(nq) }
            }
            Column(Modifier.fillMaxSize()) {
                Text(
                    "عدد الأحاديث: ${shown.size.ar()}", color = Color.White.copy(0.6f),
                    fontFamily = UiFont, fontSize = 12.sp,
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 4.dp)
                )
                LazyColumn(
                    contentPadding = PaddingValues(
                        start = 18.dp, end = 18.dp, bottom = padding.calculateBottomPadding() + 8.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    itemsIndexed(shown) { _, h ->
                        GlassBox(Modifier.fillMaxWidth(), radius = 22.dp, alpha = 0.12f) {
                            Column(Modifier.padding(16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        "حديث رقم ${h.num.toIntOrNull()?.ar() ?: h.num}",
                                        color = Gold, fontFamily = UiFont, fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(ed.title, color = Color.White.copy(0.5f), fontFamily = UiFont, fontSize = 11.sp)
                                }
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    h.text, color = Color.White, fontFamily = QuranFont,
                                    fontSize = 20.sp, lineHeight = 36.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

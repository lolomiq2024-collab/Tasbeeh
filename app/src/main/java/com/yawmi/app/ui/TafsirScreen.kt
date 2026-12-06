package com.yawmi.app.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yawmi.app.data.QuranRepo
import com.yawmi.app.data.SurahNames
import com.yawmi.app.data.ar
import com.yawmi.app.data.cachedParse
import com.yawmi.app.data.stripBasmala
import org.json.JSONObject

private fun parseTafsir(json: String): List<String> {
    val a = JSONObject(json).getJSONObject("data").getJSONArray("ayahs")
    if (a.length() == 0) throw IllegalStateException("empty tafsir")
    return List(a.length()) { a.getJSONObject(it).getString("text") }
}

/** التفسير الميسر (مجمع الملك فهد) يُحمَّل لكل سورة عند أول فتحها ثم يُحفظ على الجهاز. */
@Composable
fun TafsirScreen(padding: PaddingValues, onBack: () -> Unit) {
    val ctx = LocalContext.current
    var open by remember { mutableStateOf<Int?>(null) }
    var retry by remember { mutableIntStateOf(0) }
    BackHandler(enabled = open != null) { open = null }
    val cur = open

    Column(Modifier.fillMaxSize()) {
        SubHeader(if (cur != null) "تفسير سورة ${SurahNames[cur - 1]}" else "التفسير") {
            if (open != null) open = null else onBack()
        }
        if (cur == null) {
            Text(
                "التفسير الميسر", color = Gold, fontFamily = UiFont, fontSize = 14.sp,
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 4.dp)
            )
            SurahPicker(padding) { open = it }
        } else {
            val load = rememberLoad(cur, retry) {
                val q = QuranRepo.load(ctx)[cur - 1]
                val t = cachedParse(
                    ctx.applicationContext, "tafsir-$cur.json",
                    "https://api.alquran.cloud/v1/surah/$cur/ar.muyassar"
                ) { parseTafsir(it) }
                q to t
            }
            LoadView(load, { retry++ }) { pair ->
                val q = pair.first
                val t = pair.second
                LazyColumn(
                    contentPadding = PaddingValues(
                        start = 18.dp, end = 18.dp, bottom = padding.calculateBottomPadding() + 8.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    itemsIndexed(q.ayahs) { i, raw ->
                        val text = if (i == 0) stripBasmala(raw, cur) else raw
                        GlassBox(Modifier.fillMaxWidth(), radius = 22.dp, alpha = 0.12f) {
                            Column(Modifier.padding(16.dp)) {
                                Text(
                                    "$text ﴿${(i + 1).ar()}﴾", color = GoldSoft,
                                    fontFamily = QuranFont, fontSize = 24.sp, lineHeight = 42.sp
                                )
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    t.getOrNull(i) ?: "", color = Color.White,
                                    fontFamily = UiFont, fontWeight = FontWeight.Normal,
                                    fontSize = 15.sp, lineHeight = 26.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

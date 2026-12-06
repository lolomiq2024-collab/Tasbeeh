package com.yawmi.app.ui

import android.content.Context
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yawmi.app.data.QuranRepo
import com.yawmi.app.data.Surah
import com.yawmi.app.data.SurahNames
import com.yawmi.app.data.ar
import com.yawmi.app.data.stripBasmala

/** حفظ الآيات التي أتمّ المستخدم حفظها لكل سورة. */
class TahfeezStore(ctx: Context) {
    private val p = ctx.getSharedPreferences("tahfeez", Context.MODE_PRIVATE)

    fun done(surah: Int): Set<Int> =
        (p.getStringSet("s$surah", emptySet()) ?: emptySet()).mapNotNull { it.toIntOrNull() }.toSet()

    fun save(surah: Int, v: Set<Int>) {
        p.edit().putStringSet("s$surah", v.map { it.toString() }.toSet()).apply()
    }
}

@Composable
fun TahfeezScreen(padding: PaddingValues, onBack: () -> Unit) {
    val ctx = LocalContext.current
    val store = remember { TahfeezStore(ctx) }
    var retry by remember { mutableIntStateOf(0) }
    val load = rememberLoad("quran", retry) { QuranRepo.load(ctx) }
    var open by remember { mutableStateOf<Int?>(null) }
    BackHandler(enabled = open != null) { open = null }
    val cur = open
    Column(Modifier.fillMaxSize()) {
        SubHeader(if (cur != null) "تحفيظ سورة ${SurahNames[cur - 1]}" else "التحفيظ") {
            if (open != null) open = null else onBack()
        }
        LoadView(load, { retry++ }) { surahs ->
            if (cur == null) {
                TahfeezList(surahs, store, padding) { open = it }
            } else {
                TahfeezSession(surahs[cur - 1], store, padding)
            }
        }
    }
}

@Composable
private fun TahfeezList(
    surahs: List<Surah>,
    store: TahfeezStore,
    padding: PaddingValues,
    onPick: (Int) -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(
            start = 18.dp, end = 18.dp, bottom = padding.calculateBottomPadding() + 8.dp
        ),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        itemsIndexed(surahs) { i, s ->
            val n = store.done(i + 1).size
            val total = s.ayahs.size
            GlassBox(Modifier.fillMaxWidth(), radius = 20.dp, alpha = 0.12f, onClick = { onPick(i + 1) }) {
                Column(Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        NumberBadge(i + 1)
                        Spacer(Modifier.width(12.dp))
                        Text(
                            "سورة ${SurahNames[i]}", color = Color.White, fontFamily = QuranFont,
                            fontWeight = FontWeight.Bold, fontSize = 20.sp, modifier = Modifier.weight(1f)
                        )
                        Text(
                            "${n.ar()} / ${total.ar()}",
                            color = if (n == total) GoldSoft else Color.White.copy(0.75f),
                            fontFamily = UiFont, fontSize = 13.sp
                        )
                    }
                    if (n > 0) {
                        Spacer(Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { n.toFloat() / total },
                            modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(3.dp)),
                            color = Gold,
                            trackColor = Color.White.copy(alpha = 0.2f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TahfeezSession(s: Surah, store: TahfeezStore, padding: PaddingValues) {
    val n = s.number
    val size = s.ayahs.size
    var memo by remember(n) { mutableStateOf(store.done(n)) }
    var i by remember(n) { mutableIntStateOf((0 until size).firstOrNull { it !in memo } ?: 0) }
    var level by remember(n) { mutableIntStateOf(0) }
    var revealed by remember(n) { mutableStateOf(false) }
    var reps by remember(n) { mutableIntStateOf(0) }

    fun go(k: Int) {
        i = k
        revealed = false
        reps = 0
    }

    val raw = s.ayahs[i]
    val text = if (i == 0) stripBasmala(raw, n) else raw
    val blank = "ـــــ"
    val shown = when {
        revealed || level == 0 -> text
        level == 1 -> text.split(" ").mapIndexed { k, w -> if (k % 2 == 1) blank else w }.joinToString(" ")
        else -> text.split(" ").joinToString(" ") { blank }
    }
    val isDone = i in memo
    val frac = memo.size.toFloat() / size

    Column(
        Modifier
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp)
            .padding(bottom = padding.calculateBottomPadding() + 8.dp)
    ) {
        Text(
            "المحفوظ: ${memo.size.ar()} من ${size.ar()}", color = Color.White.copy(0.85f),
            fontFamily = UiFont, fontSize = 14.sp
        )
        Spacer(Modifier.height(8.dp))
        LinearProgressIndicator(
            progress = { frac },
            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
            color = Gold,
            trackColor = Color.White.copy(alpha = 0.2f)
        )
        Spacer(Modifier.height(16.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("كاملة", "ناقصة", "مخفية").forEachIndexed { k, label ->
                GlassBox(radius = 20.dp, alpha = if (k == level) 0.34f else 0.10f, onClick = {
                    level = k
                    revealed = false
                }) {
                    Text(
                        label, color = if (k == level) GoldSoft else Color.White,
                        fontFamily = UiFont, fontWeight = FontWeight.Bold, fontSize = 14.sp,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }
            }
        }
        Spacer(Modifier.height(14.dp))

        GlassBox(Modifier.fillMaxWidth(), radius = 26.dp, alpha = 0.16f, onClick = { revealed = !revealed }) {
            Column(
                Modifier.fillMaxWidth().padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    "الآية ${(i + 1).ar()}", color = Gold, fontFamily = UiFont,
                    fontWeight = FontWeight.Bold, fontSize = 14.sp
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    shown, color = if (isDone) GoldSoft else Color.White, fontFamily = QuranFont,
                    fontWeight = FontWeight.Bold, fontSize = 28.sp, lineHeight = 52.sp,
                    textAlign = TextAlign.Center
                )
            }
        }
        Spacer(Modifier.height(12.dp))

        GlassBox(Modifier.fillMaxWidth(), radius = 22.dp, alpha = 0.12f, onClick = { reps++ }) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("التكرار", color = Color.White, fontFamily = UiFont, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(reps.ar(), color = GoldSoft, fontFamily = TitleFont, fontSize = 30.sp)
            }
        }
        Spacer(Modifier.height(16.dp))

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            ActionBtn("السابقة", Modifier.weight(1f), enabled = i > 0) { go(i - 1) }
            ActionBtn(if (isDone) "محفوظة" else "حفظتها", Modifier.weight(1.4f), gold = true) {
                val next = if (isDone) memo - i else memo + i
                memo = next
                store.save(n, next)
                if (!isDone && i < size - 1) go(i + 1)
            }
            ActionBtn("التالية", Modifier.weight(1f), enabled = i < size - 1) { go(i + 1) }
        }
    }
}

@Composable
private fun ActionBtn(
    label: String,
    modifier: Modifier,
    gold: Boolean = false,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    GlassBox(
        modifier, radius = 24.dp, alpha = if (gold) 0.34f else 0.14f,
        onClick = if (enabled) onClick else null
    ) {
        Text(
            label,
            color = when {
                !enabled -> Color.White.copy(0.35f)
                gold -> GoldSoft
                else -> Color.White
            },
            fontFamily = UiFont, fontWeight = FontWeight.Bold, fontSize = 15.sp,
            modifier = Modifier.align(Alignment.Center).padding(vertical = 14.dp)
        )
    }
}

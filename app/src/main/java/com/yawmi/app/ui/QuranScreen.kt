package com.yawmi.app.ui

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yawmi.app.data.KhatmaStore
import com.yawmi.app.data.QuranRepo
import com.yawmi.app.data.Surah
import com.yawmi.app.data.SurahNames
import com.yawmi.app.data.ar
import com.yawmi.app.data.locate
import com.yawmi.app.data.stripBasmala

@Composable
fun QuranScreen(padding: PaddingValues, startSurah: Int?, startAyah: Int, onBack: () -> Unit) {
    val ctx = LocalContext.current
    var retry by remember { mutableIntStateOf(0) }
    val load = rememberLoad("quran", retry) { QuranRepo.load(ctx) }
    var open by remember { mutableStateOf(startSurah) }
    var at by remember { mutableIntStateOf(startAyah) }
    BackHandler(enabled = open != null) { open = null }
    val cur = open
    Column(Modifier.fillMaxSize()) {
        SubHeader(if (cur != null) "سورة ${SurahNames[cur - 1]}" else "القرآن الكريم") {
            if (open != null) open = null else onBack()
        }
        LoadView(load, { retry++ }) { surahs ->
            if (cur == null) {
                SurahPicker(padding) {
                    open = it
                    at = 0
                }
            } else {
                Reader(surahs, cur, at, padding)
            }
        }
    }
}

@Composable
private fun Reader(surahs: List<Surah>, n: Int, startAyah: Int, padding: PaddingValues) {
    val ctx = LocalContext.current
    val store = remember { KhatmaStore(ctx) }
    val s = surahs[n - 1]
    val base = remember(surahs, n) { surahs.take(n - 1).sumOf { it.ayahs.size } }
    val total = remember(surahs) { surahs.sumOf { it.ayahs.size } }
    var pos by remember { mutableIntStateOf(store.pos) }
    val state = rememberLazyListState()
    LaunchedEffect(n) {
        if (startAyah > 0) state.scrollToItem(startAyah + 1)
    }
    LazyColumn(
        state = state,
        contentPadding = PaddingValues(
            start = 18.dp, end = 18.dp, bottom = padding.calculateBottomPadding() + 8.dp
        )
    ) {
        item {
            Column(
                Modifier.fillMaxWidth().padding(bottom = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (n != 1 && n != 9) {
                    Text(
                        "بِسْمِ ٱللَّهِ ٱلرَّحْمَـٰنِ ٱلرَّحِيمِ", color = GoldSoft,
                        fontFamily = QuranFont, fontWeight = FontWeight.Bold, fontSize = 26.sp,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(6.dp))
                }
                Text(
                    "اضغط على آية لتحديد موضع قراءتك في الختمة",
                    color = Color.White.copy(0.55f), fontFamily = UiFont, fontSize = 12.sp
                )
            }
        }
        itemsIndexed(s.ayahs) { i, raw ->
            val marked = pos == base + i
            val text = if (i == 0) stripBasmala(raw, n) else raw
            Box(
                Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(if (marked) Gold.copy(alpha = 0.20f) else Color.Transparent)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        val g = base + i
                        if (g == total - 1) {
                            store.done = store.done + 1
                            store.pos = -1
                            pos = -1
                            Toast.makeText(ctx, "ما شاء الله، أتممت ختمة القرآن الكريم", Toast.LENGTH_LONG).show()
                        } else {
                            store.pos = g
                            pos = g
                        }
                    }
                    .padding(horizontal = 10.dp, vertical = 8.dp)
            ) {
                Text(
                    "$text ﴿${(i + 1).ar()}﴾",
                    color = if (marked) GoldSoft else Color.White,
                    fontFamily = QuranFont, fontSize = 26.sp, lineHeight = 48.sp
                )
            }
        }
    }
}

@Composable
fun KhatmaScreen(padding: PaddingValues, onBack: () -> Unit, onResume: (Int, Int) -> Unit) {
    val ctx = LocalContext.current
    val store = remember { KhatmaStore(ctx) }
    var retry by remember { mutableIntStateOf(0) }
    val load = rememberLoad("quran", retry) { QuranRepo.load(ctx) }
    var pos by remember { mutableIntStateOf(store.pos) }
    var done by remember { mutableIntStateOf(store.done) }
    var days by remember { mutableIntStateOf(store.days) }
    val base = remember { store.dayBase() }

    Column(Modifier.fillMaxSize()) {
        SubHeader("ختمة القرآن", onBack)
        LoadView(load, { retry++ }) { surahs ->
            val total = surahs.sumOf { it.ayahs.size }
            val read = pos + 1
            val frac = (read.toFloat() / total).coerceIn(0f, 1f)
            val daily = (total + days - 1) / days
            val today = (pos - base).coerceAtLeast(0)
            val (cs, ca) = locate(surahs, pos.coerceAtLeast(0))
            Column(
                Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp)
                    .padding(bottom = padding.calculateBottomPadding() + 8.dp)
            ) {
                GlassBox(Modifier.fillMaxWidth(), radius = 26.dp, alpha = 0.18f) {
                    Column(Modifier.padding(18.dp)) {
                        Text(
                            "${(frac * 100).toInt().ar()}٪", color = GoldSoft,
                            fontFamily = TitleFont, fontSize = 44.sp
                        )
                        Text(
                            "قرأت ${read.ar()} من ${total.ar()} آية", color = Color.White,
                            fontFamily = UiFont, fontSize = 15.sp
                        )
                        Spacer(Modifier.height(12.dp))
                        LinearProgressIndicator(
                            progress = { frac },
                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                            color = Gold,
                            trackColor = Color.White.copy(alpha = 0.2f)
                        )
                        Spacer(Modifier.height(12.dp))
                        if (pos >= 0) {
                            Text(
                                "آخر موضع: سورة ${SurahNames[cs - 1]} – آية ${(ca + 1).ar()}",
                                color = Color.White.copy(0.8f), fontFamily = UiFont, fontSize = 13.sp
                            )
                        }
                        Text(
                            "الختمات المكتملة: ${done.ar()}",
                            color = Color.White.copy(0.8f), fontFamily = UiFont, fontSize = 13.sp
                        )
                    }
                }
                Spacer(Modifier.height(16.dp))
                Text("خطة الختمة", color = Gold, fontFamily = TitleFont, fontSize = 20.sp)
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp)) {
                    listOf(10, 15, 30, 60).forEach { d ->
                        GlassBox(radius = 20.dp, alpha = if (d == days) 0.34f else 0.10f, onClick = {
                            days = d
                            store.days = d
                        }) {
                            Text(
                                "${d.ar()} يومًا", color = if (d == days) GoldSoft else Color.White,
                                fontFamily = UiFont, fontWeight = FontWeight.Bold, fontSize = 14.sp,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    "هدف اليوم: ${daily.ar()} آية – قرأت اليوم ${today.ar()}",
                    color = Color.White.copy(0.85f), fontFamily = UiFont, fontSize = 14.sp
                )
                Spacer(Modifier.height(22.dp))
                Box(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(26.dp))
                        .background(Brush.linearGradient(listOf(GoldSoft, Gold, Color(0xFFB8913A))))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { onResume(if (pos >= 0) cs else 1, if (pos >= 0) ca else 0) }
                        .padding(vertical = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        if (pos >= 0) "متابعة القراءة" else "ابدأ الختمة",
                        color = Emerald900, fontFamily = UiFont, fontWeight = FontWeight.Bold, fontSize = 17.sp
                    )
                }
                Spacer(Modifier.height(12.dp))
                GlassBox(Modifier.fillMaxWidth(), radius = 26.dp, alpha = 0.14f, onClick = {
                    store.pos = -1
                    pos = -1
                }) {
                    Text(
                        "ختمة جديدة (تصفير التقدم)", color = Color.White, fontFamily = UiFont, fontSize = 15.sp,
                        modifier = Modifier.align(Alignment.Center).padding(vertical = 14.dp)
                    )
                }
            }
        }
    }
}

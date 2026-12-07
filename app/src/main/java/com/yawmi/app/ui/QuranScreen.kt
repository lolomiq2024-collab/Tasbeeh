package com.yawmi.app.ui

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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yawmi.app.data.KhatmaStore
import com.yawmi.app.data.QuranRepo
import com.yawmi.app.data.SurahNames
import com.yawmi.app.data.ar
import com.yawmi.app.data.locate

@Composable
fun QuranScreen(padding: PaddingValues, startSurah: Int?, startAyah: Int, onBack: () -> Unit) {
    var open by remember { mutableStateOf(startSurah) }
    // صحيح عند القدوم من «متابعة القراءة» في الختمة
    var resume by remember { mutableStateOf(startSurah != null) }
    val cur = open
    if (cur != null) {
        MushafScreen(padding, cur, resume) { open = null }
        return
    }
    Column(Modifier.fillMaxSize()) {
        SubHeader("القرآن الكريم", onBack)
        SurahPicker(padding) {
            resume = false
            open = it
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

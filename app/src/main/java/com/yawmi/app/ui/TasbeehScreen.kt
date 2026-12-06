package com.yawmi.app.ui

import android.content.Context
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yawmi.app.data.ar
import kotlinx.coroutines.launch

private data class Dhikr(val text: String, val target: Int)

private val dhikrs = listOf(
    Dhikr("سُبْحَانَ ٱللَّهِ", 33),
    Dhikr("ٱلْحَمْدُ لِلَّهِ", 33),
    Dhikr("ٱللَّهُ أَكْبَرُ", 34),
    Dhikr("لَا إِلَٰهَ إِلَّا ٱللَّهُ", 100)
)

@Composable
fun TasbeehScreen(padding: PaddingValues) {
    val ctx = LocalContext.current
    val prefs = remember { ctx.getSharedPreferences("tasbeeh", Context.MODE_PRIVATE) }
    val counts = remember { mutableStateListOf(*Array(dhikrs.size) { prefs.getInt("c$it", 0) }) }
    val rounds = remember { mutableStateListOf(*Array(dhikrs.size) { prefs.getInt("r$it", 0) }) }
    val totals = remember { mutableStateListOf(*Array(dhikrs.size) { prefs.getInt("t$it", 0) }) }
    var sel by remember { mutableIntStateOf(0) }
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val shift = remember { Animatable(0f) }

    fun save(i: Int) {
        prefs.edit().putInt("c$i", counts[i]).putInt("r$i", rounds[i]).putInt("t$i", totals[i]).apply()
    }

    fun tap() {
        counts[sel] = counts[sel] + 1
        totals[sel] = totals[sel] + 1
        if (counts[sel] >= dhikrs[sel].target) {
            counts[sel] = 0
            rounds[sel] = rounds[sel] + 1
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        } else {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
        save(sel)
        scope.launch {
            shift.snapTo(0f)
            shift.animateTo(1f, tween(220))
        }
    }

    Box(
        Modifier
            .fillMaxSize()
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { tap() }
            .padding(padding)
    ) {
        Column(Modifier.fillMaxSize().padding(horizontal = 18.dp)) {
            Spacer(Modifier.height(10.dp))
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("السبحة", color = Color.White, fontFamily = TitleFont, fontSize = 28.sp, modifier = Modifier.weight(1f))
                GlassBox(Modifier.size(46.dp), radius = 23.dp, alpha = 0.18f, onClick = {
                    counts[sel] = 0; rounds[sel] = 0; totals[sel] = 0; save(sel)
                }) {
                    Icon(Icons.Filled.Refresh, null, tint = Color.White, modifier = Modifier.align(Alignment.Center))
                }
            }
            Spacer(Modifier.height(14.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                itemsIndexed(dhikrs) { i, d ->
                    GlassBox(radius = 22.dp, alpha = if (i == sel) 0.32f else 0.10f, onClick = { sel = i }) {
                        Text(
                            d.text, color = if (i == sel) GoldSoft else Color.White,
                            fontFamily = QuranFont, fontWeight = FontWeight.Bold, fontSize = 17.sp,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                        )
                    }
                }
            }
            Row(Modifier.fillMaxSize()) {
                // العدّاد
                Column(
                    Modifier.weight(1f).fillMaxHeight(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        dhikrs[sel].text, color = GoldSoft, fontFamily = QuranFont, fontWeight = FontWeight.Bold,
                        fontSize = 38.sp, textAlign = TextAlign.Center, lineHeight = 56.sp
                    )
                    Spacer(Modifier.height(36.dp))
                    Text("العدد", color = Color.White.copy(0.7f), fontFamily = UiFont, fontSize = 15.sp)
                    Text(counts[sel].ar(), color = Color.White, fontFamily = TitleFont, fontSize = 96.sp)
                    Text("من ${dhikrs[sel].target.ar()}", color = Color.White.copy(0.85f), fontFamily = UiFont, fontSize = 17.sp)
                    Spacer(Modifier.height(14.dp))
                    Text(
                        "الدورات ${rounds[sel].ar()} – الإجمالي ${totals[sel].ar()}",
                        color = Color.White.copy(0.6f), fontFamily = UiFont, fontSize = 13.sp
                    )
                    Spacer(Modifier.height(30.dp))
                    Text("اضغط في أي مكان للعدّ", color = Gold.copy(0.8f), fontFamily = UiFont, fontSize = 12.sp)
                }
                Beads(Modifier.width(96.dp).fillMaxHeight(), shift.value, counts[sel])
            }
        }
    }
}

@Composable
private fun Beads(modifier: Modifier, shift: Float, count: Int) {
    Canvas(modifier) {
        val r = 27.dp.toPx()
        val gap = 76.dp.toPx()
        val cx = size.width / 2
        drawLine(Gold.copy(alpha = 0.55f), Offset(cx, 0f), Offset(cx, size.height), strokeWidth = 2.dp.toPx())
        val n = (size.height / gap).toInt() + 3
        for (i in -1..n) {
            val y = (i + shift) * gap
            val light = Math.floorMod(i - count, 2) == 0
            val colors = if (light)
                listOf(Color.White, Color(0xFFE3EBE7), Color(0xFFA9BCB3))
            else
                listOf(Color(0xFF3E9C86), Emerald600, Emerald900)
            val center = Offset(cx, y)
            drawCircle(
                Brush.radialGradient(
                    colors,
                    center = Offset(cx - r * 0.35f, y - r * 0.35f),
                    radius = r * 1.7f
                ),
                radius = r, center = center
            )
            // فاصل ذهبي صغير بين الخرز
            drawRoundRect(
                Gold, topLeft = Offset(cx - r * 0.4f, y + gap / 2 - 3.dp.toPx()),
                size = androidx.compose.ui.geometry.Size(r * 0.8f, 6.dp.toPx()),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(3.dp.toPx())
            )
        }
    }
}

package com.yawmi.app.ui

import androidx.activity.compose.BackHandler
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yawmi.app.data.DhikrItem
import com.yawmi.app.data.DhikrStore
import com.yawmi.app.data.Haptics
import com.yawmi.app.data.ar
import com.yawmi.app.data.tr
import java.time.LocalDate
import kotlinx.coroutines.launch

@Composable
fun TasbeehScreen(padding: PaddingValues) {
    val ctx = LocalContext.current
    val items = remember { mutableStateListOf<DhikrItem>().apply { addAll(DhikrStore.load(ctx)) } }
    var sel by remember { mutableIntStateOf(0) }
    var showForm by remember { mutableStateOf(false) }
    var editId by remember { mutableStateOf<Long?>(null) }
    var askMove by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val shift = remember { Animatable(0f) }

    fun closeForm() {
        showForm = false
        editId = null
    }

    fun tap() {
        val i = sel.coerceIn(0, items.lastIndex)
        val todayStr = LocalDate.now().toString()
        var d = items[i]
        if (d.day != todayStr) d = d.copy(day = todayStr, today = 0)
        d = d.copy(count = d.count + 1, total = d.total + 1, today = d.today + 1)
        var goalHit = false
        if (d.goal > 0 && d.count >= d.goal) {
            d = d.copy(count = 0, rounds = d.rounds + 1)
            goalHit = true
        }
        val dailyHit = d.dailyGoal > 0 && d.today == d.dailyGoal
        items[i] = d
        DhikrStore.save(ctx, items)

        val level = when {
            dailyHit -> d.vibDaily
            goalHit -> d.vibGoal
            else -> d.vibPress
        }
        Haptics.buzz(ctx, level, dailyHit || goalHit)
        if ((dailyHit || goalHit) && d.sound) Haptics.beep()

        val move = when {
            dailyHit && d.onDaily != 2 -> d.onDaily
            goalHit -> d.onGoal
            else -> 2
        }
        if (i < items.lastIndex) {
            if (move == 0) sel = i + 1 else if (move == 1) askMove = true
        }
        scope.launch {
            shift.snapTo(0f)
            shift.animateTo(1f, tween(220))
        }
    }

    if (showForm) {
        val editing = items.firstOrNull { it.id == editId }
        BackHandler { closeForm() }
        AddDhikrScreen(
            padding = padding,
            initial = editing,
            onSave = { d ->
                val idx = items.indexOfFirst { it.id == d.id }
                if (idx >= 0) {
                    items[idx] = d
                } else {
                    items.add(d)
                    sel = items.lastIndex
                }
                DhikrStore.save(ctx, items)
                closeForm()
            },
            onDelete = if (editing != null && items.size > 1) {
                {
                    items.removeAll { it.id == editing.id }
                    sel = sel.coerceIn(0, items.lastIndex)
                    DhikrStore.save(ctx, items)
                    closeForm()
                }
            } else null,
            onBack = { closeForm() }
        )
    } else {
        val i = sel.coerceIn(0, items.lastIndex)
        val cur = items[i]
        val todayStr = LocalDate.now().toString()
        val todayCount = if (cur.day == todayStr) cur.today else 0
        val titleFont = if (cur.quranic) QuranFont else UiFont

        Box(
            Modifier
                .fillMaxSize()
                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { tap() }
                .padding(padding)
        ) {
            Column(Modifier.fillMaxSize().padding(horizontal = 18.dp)) {
                Spacer(Modifier.height(10.dp))
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        tr("السبحة"), color = Color.White, fontFamily = TitleFont, fontSize = 28.sp,
                        modifier = Modifier.weight(1f)
                    )
                    GlassBox(Modifier.size(46.dp), radius = 23.dp, alpha = 0.18f, onClick = {
                        editId = null
                        showForm = true
                    }) {
                        Icon(Icons.Filled.Add, null, tint = Color.White, modifier = Modifier.align(Alignment.Center))
                    }
                    GlassBox(Modifier.size(46.dp), radius = 23.dp, alpha = 0.18f, onClick = {
                        editId = cur.id
                        showForm = true
                    }) {
                        Icon(Icons.Filled.Edit, null, tint = Color.White, modifier = Modifier.align(Alignment.Center))
                    }
                    GlassBox(Modifier.size(46.dp), radius = 23.dp, alpha = 0.18f, onClick = {
                        items[i] = cur.copy(count = 0, rounds = 0, total = 0, today = 0)
                        DhikrStore.save(ctx, items)
                    }) {
                        Icon(Icons.Filled.Refresh, null, tint = Color.White, modifier = Modifier.align(Alignment.Center))
                    }
                }
                Spacer(Modifier.height(14.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    itemsIndexed(items, key = { _, d -> d.id }) { idx, d ->
                        GlassBox(radius = 22.dp, alpha = if (idx == i) 0.32f else 0.10f, onClick = { sel = idx }) {
                            Text(
                                d.title, color = if (idx == i) GoldSoft else Color.White,
                                fontFamily = if (d.quranic) QuranFont else UiFont,
                                fontWeight = FontWeight.Bold, fontSize = 17.sp, maxLines = 1,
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
                            cur.title, color = GoldSoft, fontFamily = titleFont, fontWeight = FontWeight.Bold,
                            fontSize = if (cur.quranic) 38.sp else 30.sp, textAlign = TextAlign.Center,
                            lineHeight = if (cur.quranic) 56.sp else 44.sp
                        )
                        Spacer(Modifier.height(36.dp))
                        Text(cur.count.ar(), color = Color.White, fontFamily = TitleFont, fontSize = 96.sp)
                        if (cur.goal > 0) {
                            Text(
                                "${tr("من")} ${cur.goal.ar()}", color = Color.White.copy(0.85f),
                                fontFamily = UiFont, fontSize = 17.sp
                            )
                        }
                        val parts = ArrayList<String>()
                        if (cur.showRounds) parts.add("${tr("الدورات")} ${cur.rounds.ar()}")
                        if (cur.showTotal) parts.add("${tr("الإجمالي")} ${cur.total.ar()}")
                        if (cur.showDaily) parts.add("${tr("اليوم")} ${todayCount.ar()}")
                        if (parts.isNotEmpty()) {
                            Spacer(Modifier.height(14.dp))
                            Text(
                                parts.joinToString(" – "), color = Color.White.copy(0.6f),
                                fontFamily = UiFont, fontSize = 13.sp, textAlign = TextAlign.Center
                            )
                        }
                    }
                    Beads(Modifier.width(96.dp).fillMaxHeight(), shift.value, cur.count)
                }
            }
        }

        if (askMove) {
            AlertDialog(
                onDismissRequest = { askMove = false },
                title = { Text(tr("الانتقال للذِكر التالي؟"), color = Color.White, fontFamily = UiFont) },
                confirmButton = {
                    TextButton(onClick = {
                        if (sel < items.lastIndex) sel += 1
                        askMove = false
                    }) { Text(tr("نعم"), color = Gold, fontFamily = UiFont, fontWeight = FontWeight.Bold) }
                },
                dismissButton = {
                    TextButton(onClick = { askMove = false }) {
                        Text(tr("لا"), color = Color.White, fontFamily = UiFont)
                    }
                },
                containerColor = Emerald800
            )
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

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yawmi.app.data.QuranPlayer
import com.yawmi.app.data.SurahNames
import com.yawmi.app.data.ar
import kotlinx.coroutines.delay
import kotlin.math.max
import kotlin.math.min

private fun fmt(ms: Int): String {
    val s = ms / 1000
    return "%d:%02d".format(s / 60, s % 60)
}

@Composable
private fun RoundBtn(icon: ImageVector, size: Dp, strong: Boolean = false, onClick: () -> Unit) {
    GlassBox(Modifier.size(size), radius = size / 2, alpha = if (strong) 0.36f else 0.16f, onClick = onClick) {
        Icon(
            icon, null, tint = if (strong) GoldSoft else Color.White,
            modifier = Modifier.align(Alignment.Center).size(size * 0.5f)
        )
    }
}

@Composable
fun AudioScreen(padding: PaddingValues, onBack: () -> Unit) {
    val ctx = LocalContext.current
    LaunchedEffect(Unit) { QuranPlayer.refresh(ctx) }
    var pos by remember { mutableIntStateOf(0) }
    var dur by remember { mutableIntStateOf(0) }
    var dragging by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        while (true) {
            if (!dragging) {
                pos = QuranPlayer.position()
                dur = QuranPlayer.duration()
            }
            delay(500)
        }
    }
    val cur = QuranPlayer.current

    Column(Modifier.fillMaxSize()) {
        SubHeader("القرآن المسموع", onBack)
        Text(
            "القارئ: فارس عباد", color = Gold, fontFamily = UiFont, fontSize = 14.sp,
            modifier = Modifier.padding(horizontal = 18.dp)
        )
        Spacer(Modifier.height(10.dp))
        if (cur != 0) {
            GlassBox(Modifier.fillMaxWidth().padding(horizontal = 18.dp), radius = 26.dp, alpha = 0.2f) {
                Column(Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        "سورة ${SurahNames[cur - 1]}", color = GoldSoft, fontFamily = QuranFont,
                        fontWeight = FontWeight.Bold, fontSize = 26.sp
                    )
                    if (QuranPlayer.preparing) {
                        Text("جارٍ التحميل…", color = Color.White.copy(0.7f), fontFamily = UiFont, fontSize = 12.sp)
                    }
                    val maxV = max(dur, 1).toFloat()
                    Slider(
                        value = pos.toFloat().coerceIn(0f, maxV),
                        onValueChange = {
                            dragging = true
                            pos = it.toInt()
                        },
                        onValueChangeFinished = {
                            QuranPlayer.seekTo(pos)
                            dragging = false
                        },
                        valueRange = 0f..maxV,
                        colors = SliderDefaults.colors(
                            thumbColor = Gold,
                            activeTrackColor = Gold,
                            inactiveTrackColor = Color.White.copy(alpha = 0.25f)
                        )
                    )
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(fmt(pos), color = Color.White.copy(0.7f), fontFamily = UiFont, fontSize = 12.sp)
                        Text(fmt(dur), color = Color.White.copy(0.7f), fontFamily = UiFont, fontSize = 12.sp)
                    }
                    Spacer(Modifier.height(8.dp))
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(18.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RoundBtn(Icons.Filled.SkipPrevious, 46.dp) { QuranPlayer.play(ctx, max(1, cur - 1)) }
                            RoundBtn(
                                if (QuranPlayer.playing) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                64.dp, strong = true
                            ) { QuranPlayer.toggle() }
                            RoundBtn(Icons.Filled.SkipNext, 46.dp) { QuranPlayer.play(ctx, min(114, cur + 1)) }
                        }
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
        }
        QuranPlayer.error?.let {
            Text(
                it, color = Color(0xFFFFB4A9), fontFamily = UiFont, fontSize = 13.sp,
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 4.dp)
            )
        }
        LazyColumn(
            Modifier.weight(1f),
            contentPadding = PaddingValues(
                start = 18.dp, end = 18.dp, top = 6.dp, bottom = padding.calculateBottomPadding() + 8.dp
            ),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            itemsIndexed(SurahNames) { i, name ->
                val n = i + 1
                val isCur = cur == n
                GlassBox(
                    Modifier.fillMaxWidth(), radius = 20.dp,
                    alpha = if (isCur) 0.28f else 0.12f,
                    onClick = { QuranPlayer.play(ctx, n) }
                ) {
                    Row(
                        Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        NumberBadge(n)
                        Spacer(Modifier.width(12.dp))
                        Text(
                            "سورة $name", color = if (isCur) GoldSoft else Color.White,
                            fontFamily = QuranFont, fontWeight = FontWeight.Bold, fontSize = 20.sp,
                            modifier = Modifier.weight(1f)
                        )
                        val pct = QuranPlayer.downloading[n]
                        if (pct != null) {
                            Text("${pct.ar()}٪", color = Gold, fontFamily = UiFont, fontSize = 13.sp)
                        } else if (QuranPlayer.downloaded[n] == true) {
                            Text(
                                "محفوظة", color = Color.White.copy(0.6f), fontFamily = UiFont, fontSize = 11.sp
                            )
                            Spacer(Modifier.width(8.dp))
                            GlassBox(Modifier.size(38.dp), radius = 19.dp, alpha = 0.16f, onClick = {
                                QuranPlayer.delete(ctx, n)
                            }) {
                                Icon(
                                    Icons.Filled.Delete, null, tint = GoldSoft,
                                    modifier = Modifier.align(Alignment.Center).size(20.dp)
                                )
                            }
                        } else {
                            GlassBox(Modifier.size(38.dp), radius = 19.dp, alpha = 0.16f, onClick = {
                                QuranPlayer.download(ctx, n)
                            }) {
                                Icon(
                                    Icons.Filled.Download, null, tint = Color.White,
                                    modifier = Modifier.align(Alignment.Center).size(20.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

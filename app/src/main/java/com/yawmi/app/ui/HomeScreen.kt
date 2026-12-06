package com.yawmi.app.ui

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.background
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yawmi.app.data.Prayer
import com.yawmi.app.data.PrayerTimes
import com.yawmi.app.data.ar
import com.yawmi.app.data.ar2
import com.yawmi.app.data.arTime
import com.yawmi.app.data.ayahOfDay
import com.yawmi.app.data.gregorianString
import com.yawmi.app.data.hijriString
import kotlinx.coroutines.delay
import java.time.Duration
import java.time.LocalDateTime

@Composable
fun HomeScreen(padding: PaddingValues) {
    val ctx = LocalContext.current
    var now by remember { mutableStateOf(LocalDateTime.now()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = LocalDateTime.now()
            delay(1000)
        }
    }
    val loc = PrayerTimes.Cairo
    val date = now.toLocalDate()
    val schedule = remember(date) { PrayerTimes.compute(date, loc) }
    val next = PrayerTimes.next(now.withNano(0), loc)
    val remaining = Duration.between(now, next.time).coerceAtLeast(Duration.ZERO)

    Column(
        Modifier
            .verticalScroll(rememberScrollState())
            .padding(padding)
            .padding(horizontal = 18.dp)
    ) {
        Spacer(Modifier.height(10.dp))
        // الترحيب
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            GlassBox(Modifier.size(50.dp), radius = 25.dp, alpha = 0.18f) {
                Icon(Icons.Filled.Person, null, tint = Gold, modifier = Modifier.align(Alignment.Center))
            }
            Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
                Text("السلام عليكم", color = Color.White.copy(0.75f), fontFamily = UiFont, fontSize = 13.sp)
                Text("يا صديقي", color = Color.White, fontFamily = TitleFont, fontSize = 22.sp)
            }
            GlassBox(Modifier.size(46.dp), radius = 16.dp, alpha = 0.16f, onClick = {
                Toast.makeText(ctx, "قريبًا", Toast.LENGTH_SHORT).show()
            }) {
                Icon(Icons.Filled.Notifications, null, tint = Color.White, modifier = Modifier.align(Alignment.Center))
            }
        }
        Spacer(Modifier.height(16.dp))

        // البطاقة الزجاجية الرئيسية
        GlassBox(Modifier.fillMaxWidth(), radius = 34.dp, alpha = 0.20f) {
            Column(Modifier.padding(20.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Chip(loc.name)
                    Chip(hijriString(date))
                }
                Spacer(Modifier.height(14.dp))
                Text("الصلاة القادمة", color = Color.White.copy(0.75f), fontFamily = UiFont, fontSize = 14.sp)
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        next.prayer.ar, color = Color.White, fontFamily = TitleFont,
                        fontSize = 44.sp, modifier = Modifier.weight(1f)
                    )
                    Chip(next.time.arTime(), big = true)
                }
                Spacer(Modifier.height(12.dp))
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    GlassBox(Modifier.fillMaxWidth(), radius = 22.dp, alpha = 0.10f) {
                        Row(
                            Modifier.fillMaxWidth().padding(vertical = 14.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CountUnit(remaining.toHours().toInt().ar2(), "ساعة")
                            Colon()
                            CountUnit((remaining.toMinutes() % 60).toInt().ar2(), "دقيقة")
                            Colon()
                            CountUnit((remaining.seconds % 60).toInt().ar2(), "ثانية")
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    gregorianString(date), color = Color.White.copy(0.7f), fontFamily = UiFont,
                    fontSize = 13.sp, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(10.dp))
                val ayah = ayahOfDay(date)
                GlassBox(Modifier.fillMaxWidth(), radius = 22.dp, alpha = 0.08f) {
                    Column(
                        Modifier.fillMaxWidth().padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            "﴿ ${ayah.text} ﴾", color = GoldSoft, fontFamily = QuranFont,
                            fontWeight = FontWeight.Bold, fontSize = 22.sp, textAlign = TextAlign.Center,
                            lineHeight = 36.sp
                        )
                        Text(ayah.ref, color = Color.White.copy(0.7f), fontFamily = UiFont, fontSize = 12.sp)
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        // صف مواقيت اليوم
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Prayer.entries.forEach { p ->
                val t = schedule.getValue(p)
                val isNext = p == next.prayer
                val shown = if (p == Prayer.DHUHR && date.dayOfWeek == java.time.DayOfWeek.FRIDAY) "الجمعة" else p.ar
                GlassBox(
                    Modifier.weight(1f).height(104.dp),
                    radius = 20.dp,
                    alpha = if (isNext) 0.30f else 0.12f
                ) {
                    Column(
                        Modifier.align(Alignment.Center).padding(vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            Modifier.size(8.dp).clip(CircleShape)
                                .background(if (isNext) Gold else Color.White.copy(0.35f))
                        )
                        Text(shown, color = Color.White, fontFamily = UiFont, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Text(
                            t.arTime(), color = if (isNext) GoldSoft else Color.White.copy(0.85f),
                            fontFamily = UiFont, fontSize = 11.sp, textAlign = TextAlign.Center, lineHeight = 15.sp
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(22.dp))
        Text("الاختصارات", color = Gold, fontFamily = TitleFont, fontSize = 20.sp)
        Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Shortcut("القرآن الكريم", Icons.Filled.MenuBook, Modifier.weight(1f))
            Shortcut("المسموع", Icons.Filled.Headphones, Modifier.weight(1f))
            Shortcut("التفسير", Icons.Filled.AutoStories, Modifier.weight(1f))
            Shortcut("الأذكار", Icons.Filled.Spa, Modifier.weight(1f))
            Shortcut("الأدعية", Icons.Filled.Favorite, Modifier.weight(1f))
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun Chip(text: String, big: Boolean = false) {
    GlassBox(radius = 18.dp, alpha = 0.16f) {
        Text(
            text, color = Color.White, fontFamily = UiFont,
            fontSize = if (big) 18.sp else 12.sp, fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = if (big) 16.dp else 12.dp, vertical = if (big) 8.dp else 6.dp)
        )
    }
}

@Composable
private fun CountUnit(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, color = Color.White, fontFamily = TitleFont, fontSize = 34.sp)
        Text(label, color = Color.White.copy(0.7f), fontFamily = UiFont, fontSize = 12.sp)
    }
}

@Composable
private fun Colon() {
    Text(":", color = Gold, fontFamily = TitleFont, fontSize = 30.sp, modifier = Modifier.padding(bottom = 14.dp))
}

@Composable
private fun Shortcut(title: String, icon: ImageVector, modifier: Modifier) {
    val ctx = LocalContext.current
    GlassBox(modifier.height(92.dp), radius = 22.dp, alpha = 0.14f, onClick = {
        Toast.makeText(ctx, "قريبًا", Toast.LENGTH_SHORT).show()
    }) {
        Column(
            Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                Modifier.size(38.dp).clip(CircleShape).background(
                    Brush.linearGradient(listOf(GoldSoft, Gold, Color(0xFFB8913A)))
                )
            ) {
                Icon(icon, null, tint = Emerald900, modifier = Modifier.align(Alignment.Center).size(22.dp))
            }
            Text(title, color = Color.White, fontFamily = UiFont, fontSize = 10.sp, textAlign = TextAlign.Center, maxLines = 1)
        }
    }
}

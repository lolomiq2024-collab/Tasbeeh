package com.yawmi.app.ui

import android.widget.Toast
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Bookmarks
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yawmi.app.data.tr

/** [route] فارغ يعني أن القسم لم يُنفَّذ بعد فيعرض «قريبًا». العناوين بالعربية وتُترجم عبر tr(). */
private data class Entry(val title: String, val icon: ImageVector, val route: String? = null)

@Composable
fun MoreScreen(padding: PaddingValues, onOpen: (String) -> Unit) {
    Column(
        Modifier
            .verticalScroll(rememberScrollState())
            .padding(padding)
            .padding(horizontal = 18.dp)
    ) {
        Spacer(Modifier.height(10.dp))
        Text(tr("المزيد"), color = Color.White, fontFamily = TitleFont, fontSize = 28.sp)
        Spacer(Modifier.height(16.dp))
        Section(
            "الحساب والإعدادات",
            listOf(
                Entry("الإعدادات", Icons.Filled.Settings, "settings"),
                Entry("الحساب", Icons.Filled.Person, "account")
            ),
            2, onOpen
        )
        Section("إنجازك", listOf(Entry("التقدم والنقاط", Icons.Filled.EmojiEvents)), 1, onOpen)
        Section(
            "القرآن الكريم",
            listOf(
                Entry("القرآن الكريم", Icons.Filled.MenuBook, "quran"),
                Entry("ختمة القرآن", Icons.Filled.TaskAlt, "khatma"),
                Entry("التحفيظ", Icons.Filled.School, "tahfeez"),
                Entry("القرآن المسموع", Icons.Filled.Headphones, "audio"),
                Entry("التفسير", Icons.Filled.AutoStories, "tafsir")
            ),
            3, onOpen
        )
        Section(
            "العلوم الشرعية",
            listOf(
                Entry("الحديث الشريف", Icons.Filled.Description, "hadith"),
                Entry("قصص الأنبياء", Icons.Filled.Bookmarks, "stories"),
                Entry("الأذكار", Icons.Filled.Spa, "adhkar"),
                Entry("الأدعية", Icons.Filled.Favorite, "duas"),
                Entry("الأذان", Icons.Filled.NotificationsActive)
            ),
            3, onOpen
        )
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun Section(title: String, items: List<Entry>, columns: Int, onOpen: (String) -> Unit) {
    val ctx = LocalContext.current
    Text(tr(title), color = Gold, fontFamily = TitleFont, fontSize = 20.sp)
    Spacer(Modifier.height(10.dp))
    items.chunked(columns).forEach { rowItems ->
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            rowItems.forEach { e ->
                GlassBox(
                    Modifier.weight(1f).height(if (columns == 1) 96.dp else 120.dp),
                    radius = 24.dp, alpha = 0.14f,
                    onClick = {
                        val r = e.route
                        if (r == null) {
                            Toast.makeText(ctx, tr("قريبًا"), Toast.LENGTH_SHORT).show()
                        } else {
                            onOpen(r)
                        }
                    }
                ) {
                    Column(
                        Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            Modifier.size(46.dp).clip(CircleShape).background(
                                Brush.linearGradient(listOf(GoldSoft, Gold, Color(0xFFB8913A)))
                            )
                        ) {
                            Icon(e.icon, null, tint = Emerald900, modifier = Modifier.align(Alignment.Center).size(26.dp))
                        }
                        Text(tr(e.title), color = Color.White, fontFamily = UiFont, fontSize = 13.sp)
                    }
                }
            }
            repeat(columns - rowItems.size) { Spacer(Modifier.weight(1f)) }
        }
        Spacer(Modifier.height(10.dp))
    }
    Spacer(Modifier.height(10.dp))
}

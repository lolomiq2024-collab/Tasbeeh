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
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material.icons.filled.Bookmarks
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

private data class Entry(val title: String, val icon: ImageVector)

@Composable
fun MoreScreen(padding: PaddingValues) {
    Column(
        Modifier
            .verticalScroll(rememberScrollState())
            .padding(padding)
            .padding(horizontal = 18.dp)
    ) {
        Spacer(Modifier.height(10.dp))
        Text("المزيد", color = Color.White, fontFamily = TitleFont, fontSize = 28.sp)
        Spacer(Modifier.height(16.dp))
        Section("إنجازك", listOf(Entry("التقدم والنقاط", Icons.Filled.EmojiEvents)), columns = 1)
        Section(
            "القرآن الكريم",
            listOf(
                Entry("القرآن الكريم", Icons.Filled.MenuBook),
                Entry("ختمة القرآن", Icons.Filled.TaskAlt),
                Entry("التحفيظ", Icons.Filled.School),
                Entry("القرآن المسموع", Icons.Filled.Headphones),
                Entry("التفسير", Icons.Filled.AutoStories)
            ),
            columns = 3
        )
        Section(
            "العلوم الشرعية",
            listOf(
                Entry("الحديث الشريف", Icons.Filled.Description),
                Entry("قصص الأنبياء", Icons.Filled.Bookmarks),
                Entry("الأذان", Icons.Filled.NotificationsActive)
            ),
            columns = 3
        )
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun Section(title: String, items: List<Entry>, columns: Int) {
    val ctx = LocalContext.current
    Text(title, color = Gold, fontFamily = TitleFont, fontSize = 20.sp)
    Spacer(Modifier.height(10.dp))
    items.chunked(columns).forEach { rowItems ->
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            rowItems.forEach { e ->
                GlassBox(
                    Modifier.weight(1f).height(if (columns == 1) 96.dp else 120.dp),
                    radius = 24.dp, alpha = 0.14f,
                    onClick = { Toast.makeText(ctx, "قريبًا", Toast.LENGTH_SHORT).show() }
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
                        Text(e.title, color = Color.White, fontFamily = UiFont, fontSize = 13.sp)
                    }
                }
            }
            repeat(columns - rowItems.size) { Spacer(Modifier.weight(1f)) }
        }
        Spacer(Modifier.height(10.dp))
    }
    Spacer(Modifier.height(10.dp))
}

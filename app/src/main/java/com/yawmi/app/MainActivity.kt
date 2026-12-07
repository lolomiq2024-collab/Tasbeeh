package com.yawmi.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.appwidget.updateAll
import androidx.lifecycle.lifecycleScope
import com.yawmi.app.data.Account
import com.yawmi.app.data.AppSettings
import com.yawmi.app.data.tr
import com.yawmi.app.ui.AccountScreen
import com.yawmi.app.ui.AdhkarScreen
import com.yawmi.app.ui.AudioScreen
import com.yawmi.app.ui.DuasScreen
import com.yawmi.app.ui.Gold
import com.yawmi.app.ui.GlassBackground
import com.yawmi.app.ui.GlassBox
import com.yawmi.app.ui.HadithScreen
import com.yawmi.app.ui.HomeScreen
import com.yawmi.app.ui.KhatmaScreen
import com.yawmi.app.ui.MoreScreen
import com.yawmi.app.ui.QuranScreen
import com.yawmi.app.ui.SettingsScreen
import com.yawmi.app.ui.StoriesScreen
import com.yawmi.app.ui.TafsirScreen
import com.yawmi.app.ui.TahfeezScreen
import com.yawmi.app.ui.TasbeehScreen
import com.yawmi.app.ui.UiFont
import com.yawmi.app.widget.PrayerWidget
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        AppSettings.load(this)
        Account.load(this)
        enableEdgeToEdge()
        setContent {
            val dir = if (AppSettings.lang == "en") LayoutDirection.Ltr else LayoutDirection.Rtl
            val base = LocalDensity.current
            CompositionLocalProvider(
                LocalLayoutDirection provides dir,
                LocalDensity provides Density(base.density, base.fontScale * AppSettings.fontScale)
            ) {
                YawmiApp()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        lifecycleScope.launch { PrayerWidget().updateAll(this@MainActivity) }
    }
}

private data class Tab(val title: String, val icon: ImageVector)

private val tabs = listOf(
    Tab("الرئيسية", Icons.Filled.Home),
    Tab("السبحة", Icons.Filled.TouchApp),
    Tab("المزيد", Icons.Filled.Apps)
)

@Composable
fun YawmiApp() {
    var tab by remember { mutableIntStateOf(0) }
    // الشاشة الفرعية المفتوحة من «المزيد» أو من اختصارات الرئيسية (null = لا شيء)
    var route by remember { mutableStateOf<String?>(null) }
    // موضع فتح المصحف مباشرة (سورة من 1، آية من 0) عند المتابعة من الختمة
    var quranStart by remember { mutableStateOf<Pair<Int, Int>?>(null) }

    GlassBackground {
        Box(Modifier.statusBarsPadding()) {
            val pad = PaddingValues(bottom = 112.dp)
            val r = route
            if (r != null) {
                BackHandler { route = null }
                when (r) {
                    "quran" -> QuranScreen(pad, quranStart?.first, quranStart?.second ?: 0) { route = null }
                    "khatma" -> KhatmaScreen(pad, { route = null }) { s, a ->
                        quranStart = s to a
                        route = "quran"
                    }
                    "tahfeez" -> TahfeezScreen(pad) { route = null }
                    "audio" -> AudioScreen(pad) { route = null }
                    "tafsir" -> TafsirScreen(pad) { route = null }
                    "hadith" -> HadithScreen(pad) { route = null }
                    "stories" -> StoriesScreen(pad) { route = null }
                    "adhkar" -> AdhkarScreen(pad) { route = null }
                    "duas" -> DuasScreen(pad) { route = null }
                    "settings" -> SettingsScreen(pad, { route = "account" }) { route = null }
                    "account" -> AccountScreen(pad) { route = null }
                    else -> Unit
                }
            } else {
                when (tab) {
                    0 -> HomeScreen(pad) {
                        quranStart = null
                        route = it
                    }
                    1 -> TasbeehScreen(pad)
                    else -> MoreScreen(pad) {
                        quranStart = null
                        route = it
                    }
                }
            }
        }
        GlassBox(
            Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 14.dp)
                .fillMaxWidth()
                .height(68.dp),
            radius = 34.dp,
            alpha = 0.22f
        ) {
            Row(Modifier.fillMaxWidth().fillMaxHeight()) {
                tabs.forEachIndexed { i, t ->
                    val on = i == tab && route == null
                    Column(
                        Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) {
                                tab = i
                                route = null
                            },
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center
                    ) {
                        Icon(t.icon, null, tint = if (on) Gold else Color.White.copy(0.7f), modifier = Modifier.size(24.dp))
                        Text(
                            tr(t.title), color = if (on) Gold else Color.White.copy(0.7f),
                            fontFamily = UiFont, fontSize = 11.sp
                        )
                    }
                }
            }
        }
    }
}

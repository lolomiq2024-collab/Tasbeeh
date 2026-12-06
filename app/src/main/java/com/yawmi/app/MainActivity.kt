package com.yawmi.app

import android.os.Bundle
import androidx.activity.ComponentActivity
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
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.appwidget.updateAll
import androidx.lifecycle.lifecycleScope
import com.yawmi.app.ui.Emerald900
import com.yawmi.app.ui.Gold
import com.yawmi.app.ui.GlassBackground
import com.yawmi.app.ui.GlassBox
import com.yawmi.app.ui.HomeScreen
import com.yawmi.app.ui.MoreScreen
import com.yawmi.app.ui.TasbeehScreen
import com.yawmi.app.ui.UiFont
import com.yawmi.app.widget.PrayerWidget
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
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
    GlassBackground {
        Box(Modifier.statusBarsPadding()) {
            val pad = PaddingValues(bottom = 112.dp)
            when (tab) {
                0 -> HomeScreen(pad)
                1 -> TasbeehScreen(pad)
                else -> MoreScreen(pad)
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
                    val on = i == tab
                    Column(
                        Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) { tab = i },
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center
                    ) {
                        Icon(t.icon, null, tint = if (on) Gold else Color.White.copy(0.7f), modifier = Modifier.size(24.dp))
                        Text(
                            t.title, color = if (on) Gold else Color.White.copy(0.7f),
                            fontFamily = UiFont, fontSize = 11.sp
                        )
                    }
                }
            }
        }
    }
}

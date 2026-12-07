package com.yawmi.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yawmi.app.data.Account
import com.yawmi.app.data.AppSettings
import com.yawmi.app.data.tr

private val fontKeys = listOf("cairo", "amiri", "kufi")
private val scales = listOf(0.85f, 1f, 1.2f, 1.4f)

@Composable
fun SettingsScreen(padding: PaddingValues, onAccount: () -> Unit, onBack: () -> Unit) {
    val ctx = LocalContext.current
    val fontIndex = fontKeys.indexOf(AppSettings.font).coerceAtLeast(0)
    var scaleIndex = 0
    var best = Float.MAX_VALUE
    scales.forEachIndexed { i, s ->
        val diff = kotlin.math.abs(s - AppSettings.fontScale)
        if (diff < best) {
            best = diff
            scaleIndex = i
        }
    }

    Column(Modifier.fillMaxSize()) {
        SubHeader(tr("الإعدادات"), onBack)
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp)
                .padding(bottom = padding.calculateBottomPadding() + 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            GlassBox(Modifier.fillMaxWidth(), radius = 22.dp, alpha = 0.14f, onClick = onAccount) {
                Row(
                    Modifier.fillMaxWidth().padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.Person, null, tint = Gold, modifier = Modifier.size(30.dp))
                    Column(Modifier.padding(start = 14.dp)) {
                        Text(
                            tr("الحساب"), color = Color.White, fontFamily = UiFont,
                            fontWeight = FontWeight.Bold, fontSize = 17.sp
                        )
                        Text(
                            Account.current ?: tr("تسجيل الدخول"),
                            color = Color.White.copy(alpha = 0.7f), fontFamily = UiFont, fontSize = 14.sp
                        )
                    }
                }
            }

            FieldTitle(tr("اللغة"))
            Segmented(
                listOf("العربية", "English"),
                if (AppSettings.lang == "en") 1 else 0,
                { AppSettings.setLang(ctx, if (it == 1) "en" else "ar") }
            )

            FieldTitle(tr("الخط"))
            Segmented(
                listOf(tr("القاهرة"), tr("أميري"), tr("ريم كوفي")),
                fontIndex,
                { AppSettings.setFont(ctx, fontKeys[it]) }
            )

            FieldTitle(tr("حجم الخط"))
            Segmented(
                listOf(tr("صغير"), tr("عادي"), tr("كبير"), tr("أكبر")),
                scaleIndex,
                { AppSettings.setFontScale(ctx, scales[it]) }
            )

            GlassBox(Modifier.fillMaxWidth(), radius = 22.dp, alpha = 0.10f) {
                Text(
                    "سُبْحَانَ ٱللَّهِ وَبِحَمْدِهِ", color = GoldSoft, fontFamily = UiFont,
                    fontWeight = FontWeight.Bold, fontSize = 24.sp, textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(20.dp)
                )
            }
        }
    }
}

package com.yawmi.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yawmi.app.data.SurahNames
import com.yawmi.app.data.ar
import kotlinx.coroutines.CancellationException

const val NET_ERROR = "تعذّر التحميل. تأكد من اتصالك بالإنترنت ثم أعد المحاولة."

sealed interface Load<out T> {
    object Busy : Load<Nothing>
    class Ok<T>(val v: T) : Load<T>
    class Fail(val msg: String) : Load<Nothing>
}

/** يشغّل عملية تحميل في الخلفية ويعيد حالتها (جارٍ / نجح / فشل). غيّر [retry] لإعادة المحاولة. */
@Composable
fun <T> rememberLoad(key: Any?, retry: Int = 0, block: suspend () -> T): Load<T> {
    val state = produceState<Load<T>>(Load.Busy, key, retry) {
        value = Load.Busy
        value = try {
            Load.Ok(block())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Load.Fail(NET_ERROR)
        }
    }
    return state.value
}

@Composable
fun <T> LoadView(load: Load<T>, onRetry: () -> Unit, content: @Composable (T) -> Unit) {
    when (load) {
        is Load.Busy -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = Gold)
        }
        is Load.Fail -> Column(
            Modifier.fillMaxSize().padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                load.msg, color = Color.White, fontFamily = UiFont, fontSize = 15.sp,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.size(16.dp))
            GlassBox(radius = 22.dp, alpha = 0.25f, onClick = onRetry) {
                Text(
                    "إعادة المحاولة", color = GoldSoft, fontFamily = UiFont, fontWeight = FontWeight.Bold,
                    fontSize = 15.sp, modifier = Modifier.padding(horizontal = 22.dp, vertical = 10.dp)
                )
            }
        }
        is Load.Ok -> content(load.v)
    }
}

@Composable
fun SubHeader(title: String, onBack: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 18.dp).padding(top = 10.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        GlassBox(Modifier.size(44.dp), radius = 22.dp, alpha = 0.18f, onClick = onBack) {
            Icon(
                Icons.AutoMirrored.Filled.ArrowBack, null, tint = Color.White,
                modifier = Modifier.align(Alignment.Center)
            )
        }
        Spacer(Modifier.width(12.dp))
        Text(title, color = Color.White, fontFamily = TitleFont, fontSize = 24.sp)
    }
}

@Composable
fun NumberBadge(n: Int) {
    Box(
        Modifier.size(38.dp).clip(CircleShape).background(
            Brush.linearGradient(listOf(GoldSoft, Gold, Color(0xFFB8913A)))
        ),
        contentAlignment = Alignment.Center
    ) {
        Text(n.ar(), color = Emerald900, fontFamily = UiFont, fontWeight = FontWeight.Bold, fontSize = 13.sp)
    }
}

/** قائمة السور الأربع عشرة بعد المئة؛ تُستخدم في المصحف والتفسير. */
@Composable
fun SurahPicker(padding: PaddingValues, onPick: (Int) -> Unit) {
    LazyColumn(
        contentPadding = PaddingValues(
            start = 18.dp, end = 18.dp, bottom = padding.calculateBottomPadding() + 8.dp
        ),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        itemsIndexed(SurahNames) { i, name ->
            GlassBox(Modifier.fillMaxWidth(), radius = 20.dp, alpha = 0.12f, onClick = { onPick(i + 1) }) {
                Row(
                    Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    NumberBadge(i + 1)
                    Spacer(Modifier.width(12.dp))
                    Text("سورة $name", color = Color.White, fontFamily = QuranFont, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                }
            }
        }
    }
}

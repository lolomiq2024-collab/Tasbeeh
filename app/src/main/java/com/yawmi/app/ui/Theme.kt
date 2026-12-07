package com.yawmi.app.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yawmi.app.R
import com.yawmi.app.data.AppSettings
import kotlin.math.cos
import kotlin.math.sin

val Emerald500 = Color(0xFF1B8A72)
val Emerald600 = Color(0xFF0B6B58)
val Emerald700 = Color(0xFF085446)
val Emerald800 = Color(0xFF064238)
val Emerald900 = Color(0xFF03261F)
val Gold = Color(0xFFE2C06A)
val GoldSoft = Color(0xFFF3DFA2)
val Ivory = Color(0xFFF7F4EA)

/** خط المصحف/الآيات */
val QuranFont = FontFamily(
    Font(R.font.amiri_regular, FontWeight.Normal),
    Font(R.font.amiri_bold, FontWeight.Bold)
)

private val KufiFamily = FontFamily(
    Font(R.font.reemkufi_bold, FontWeight.Normal),
    Font(R.font.reemkufi_bold, FontWeight.Bold)
)

private val CairoFamily = FontFamily(
    Font(R.font.cairo_regular, FontWeight.Normal),
    Font(R.font.cairo_bold, FontWeight.Bold)
)

/** خط العناوين: كوفي افتراضيًا، ويتبع اختيار المستخدم في الإعدادات (أميري / كوفي). */
val TitleFont: FontFamily
    get() = when (AppSettings.font) {
        "amiri" -> QuranFont
        else -> KufiFamily
    }

/** خط الواجهة: القاهرة افتراضيًا، ويتبع اختيار المستخدم في الإعدادات. */
val UiFont: FontFamily
    get() = when (AppSettings.font) {
        "amiri" -> QuranFont
        "kufi" -> KufiFamily
        else -> CairoFamily
    }

/** تأثير الزجاج: تدرّج شفاف + حدّ لامع. */
fun Modifier.glass(
    shape: Shape = RoundedCornerShape(28.dp),
    alpha: Float = 0.14f
): Modifier = this
    .clip(shape)
    .background(
        Brush.linearGradient(
            listOf(
                Color.White.copy(alpha = alpha + 0.10f),
                Color.White.copy(alpha = (alpha - 0.05f).coerceAtLeast(0.02f))
            )
        )
    )
    .border(
        1.dp,
        Brush.linearGradient(
            listOf(
                Color.White.copy(alpha = 0.60f),
                Color.White.copy(alpha = 0.06f),
                Gold.copy(alpha = 0.35f)
            )
        ),
        shape
    )

@Composable
fun GlassBox(
    modifier: Modifier = Modifier,
    radius: Dp = 26.dp,
    alpha: Float = 0.14f,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(radius)
    var m = modifier.glass(shape, alpha)
    if (onClick != null) {
        m = m.clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            onClick = onClick
        )
    }
    Box(m, content = content)
}

private fun DrawScope.star(c: Offset, r: Float, color: Color) {
    val p = Path()
    for (i in 0 until 16) {
        val rr = if (i % 2 == 0) r else r * 0.68f
        val a = Math.toRadians(i * 22.5 - 90.0)
        val x = c.x + (rr * cos(a)).toFloat()
        val y = c.y + (rr * sin(a)).toFloat()
        if (i == 0) p.moveTo(x, y) else p.lineTo(x, y)
    }
    p.close()
    drawPath(p, color, style = Stroke(width = 1.2f))
}

/** الخلفية الخضراء العميقة مع كرات ضوئية وزخرفة نجمية ثمانية (ترسم متجهيًا بدقة لا نهائية). */
@Composable
fun GlassBackground(content: @Composable BoxScope.() -> Unit) {
    Box(
        Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(Emerald600, Emerald800, Emerald900))
            )
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            drawCircle(
                Brush.radialGradient(
                    listOf(Gold.copy(alpha = 0.28f), Color.Transparent),
                    center = Offset(w * 0.92f, h * 0.10f), radius = w * 0.75f
                ),
                radius = w * 0.75f, center = Offset(w * 0.92f, h * 0.10f)
            )
            drawCircle(
                Brush.radialGradient(
                    listOf(Emerald500.copy(alpha = 0.55f), Color.Transparent),
                    center = Offset(w * 0.05f, h * 0.55f), radius = w * 0.8f
                ),
                radius = w * 0.8f, center = Offset(w * 0.05f, h * 0.55f)
            )
            drawCircle(
                Brush.radialGradient(
                    listOf(Color(0xFF2FB59A).copy(alpha = 0.25f), Color.Transparent),
                    center = Offset(w * 0.8f, h * 0.92f), radius = w * 0.7f
                ),
                radius = w * 0.7f, center = Offset(w * 0.8f, h * 0.92f)
            )
            val step = 96.dp.toPx()
            val pat = Color.White.copy(alpha = 0.06f)
            var y = step / 2
            var row = 0
            while (y < h + step) {
                var x = if (row % 2 == 0) step / 2 else step
                while (x < w + step) {
                    star(Offset(x, y), step * 0.34f, pat)
                    x += step
                }
                y += step / 2
                row++
            }
        }
        // علامة مائية صغيرة في أعلى يسار الشاشة (يسار فعلي في الاتجاهين)؛ لا تستقبل اللمس
        val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
        Text(
            "Loai Miqdadi",
            color = Color.White.copy(alpha = 0.22f),
            fontFamily = CairoFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            modifier = Modifier
                .align(if (rtl) Alignment.TopEnd else Alignment.TopStart)
                .statusBarsPadding()
                .padding(8.dp)
        )
        content()
    }
}
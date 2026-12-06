package com.yawmi.app.widget

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import androidx.core.content.res.ResourcesCompat
import com.yawmi.app.R
import com.yawmi.app.data.Prayer
import com.yawmi.app.data.PrayerTimes
import com.yawmi.app.data.ar
import com.yawmi.app.data.arTime
import com.yawmi.app.data.hijriString
import java.time.Duration
import java.time.LocalDateTime

/**
 * يرسم الودجت كصورة عالية الدقة بالخطوط العربية المضمّنة
 * (Glance لا يدعم الخطوط المخصصة مباشرة، فنرسم عبر Canvas).
 */
object WidgetRenderer {
    private const val W = 1100
    private const val H = 520

    fun render(context: Context): Bitmap {
        val bmp = Bitmap.createBitmap(W, H, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        val loc = PrayerTimes.Cairo
        val now = LocalDateTime.now()
        val next = PrayerTimes.next(now, loc)
        val today = PrayerTimes.compute(now.toLocalDate(), loc)
        val rem = Duration.between(now, next.time).coerceAtLeast(Duration.ZERO)

        val title = ResourcesCompat.getFont(context, R.font.reemkufi_bold) ?: Typeface.DEFAULT_BOLD
        val ui = ResourcesCompat.getFont(context, R.font.cairo_regular) ?: Typeface.DEFAULT
        val uiBold = ResourcesCompat.getFont(context, R.font.cairo_bold) ?: Typeface.DEFAULT_BOLD

        val full = RectF(0f, 0f, W.toFloat(), H.toFloat())
        val bg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, W.toFloat(), H.toFloat(),
                intArrayOf(0xFF0B6B58.toInt(), 0xFF064238.toInt(), 0xFF03261F.toInt()),
                null, Shader.TileMode.CLAMP
            )
        }
        c.drawRoundRect(full, 70f, 70f, bg)

        // كرة ذهبية ناعمة
        val orb = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                W * 0.95f, 0f, W * 0.55f,
                intArrayOf(0x55E2C06A, 0x00E2C06A), null, Shader.TileMode.CLAMP
            )
        }
        c.save()
        c.clipRect(0f, 0f, W.toFloat(), H.toFloat())
        c.drawCircle(W * 0.95f, 0f, W * 0.55f, orb)
        c.restore()

        // لوح زجاجي
        val glass = RectF(28f, 28f, W - 28f, H - 28f)
        c.drawRoundRect(glass, 56f, 56f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, 0f, H.toFloat(),
                intArrayOf(0x38FFFFFF, 0x10FFFFFF), null, Shader.TileMode.CLAMP
            )
        })
        c.drawRoundRect(glass, 56f, 56f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 3f
            shader = LinearGradient(
                0f, 0f, W.toFloat(), H.toFloat(),
                intArrayOf(0x99FFFFFF.toInt(), 0x14FFFFFF, 0x59E2C06A), null, Shader.TileMode.CLAMP
            )
        })

        fun paint(tf: Typeface, size: Float, color: Int, align: Paint.Align) =
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                typeface = tf; textSize = size; this.color = color; textAlign = align
            }

        val right = W - 80f
        val left = 80f
        c.drawText("الصلاة القادمة", right, 105f, paint(ui, 36f, 0xBFFFFFFF.toInt(), Paint.Align.RIGHT))
        c.drawText(next.prayer.ar, right, 205f, paint(title, 104f, 0xFFFFFFFF.toInt(), Paint.Align.RIGHT))

        c.drawText(next.time.arTime(), left, 175f, paint(uiBold, 70f, 0xFFF3DFA2.toInt(), Paint.Align.LEFT))
        val remText = "بعد ${rem.toHours().toInt().ar()} ساعة و${(rem.toMinutes() % 60).toInt().ar()} دقيقة"
        c.drawText(remText, left, 110f, paint(ui, 34f, 0xCCFFFFFF.toInt(), Paint.Align.LEFT))

        c.drawText(
            "${loc.name} · ${hijriString(now.toLocalDate())}", right, 258f,
            paint(ui, 30f, 0x99FFFFFF.toInt(), Paint.Align.RIGHT)
        )

        // صف المواقيت الخمسة
        val list = listOf(Prayer.FAJR, Prayer.DHUHR, Prayer.ASR, Prayer.MAGHRIB, Prayer.ISHA)
        val rowTop = 300f
        val rowH = 170f
        val gap = 16f
        val cellW = (W - 2 * 56f - gap * (list.size - 1)) / list.size
        list.forEachIndexed { i, p ->
            // RTL: الأول يمين
            val x1 = W - 56f - i * (cellW + gap)
            val rect = RectF(x1 - cellW, rowTop, x1, rowTop + rowH)
            val isNext = p == next.prayer
            c.drawRoundRect(rect, 36f, 36f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = if (isNext) 0x55E2C06A else 0x22FFFFFF
            })
            c.drawRoundRect(rect, 36f, 36f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE; strokeWidth = 2f
                color = if (isNext) 0xCCE2C06A.toInt() else 0x33FFFFFF
            })
            val cx = rect.centerX()
            c.drawText(p.ar, cx, rowTop + 70f, paint(uiBold, 38f, 0xFFFFFFFF.toInt(), Paint.Align.CENTER))
            c.drawText(
                today.getValue(p).arTime(), cx, rowTop + 128f,
                paint(ui, 32f, if (isNext) 0xFFF3DFA2.toInt() else 0xDDFFFFFF.toInt(), Paint.Align.CENTER)
            )
        }
        return bmp
    }
}

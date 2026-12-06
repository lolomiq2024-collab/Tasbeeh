package com.yawmi.app.widget

import android.content.Context
import android.content.Intent
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.provideContent
import androidx.glance.layout.ContentScale
import androidx.glance.layout.fillMaxSize
import com.yawmi.app.MainActivity

class PrayerWidget : GlanceAppWidget() {
    override val sizeMode = SizeMode.Single

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val bitmap = WidgetRenderer.render(context)
        provideContent {
            Image(
                provider = ImageProvider(bitmap),
                contentDescription = "مواقيت الصلاة",
                contentScale = ContentScale.Fit,
                modifier = GlanceModifier
                    .fillMaxSize()
                    .clickable(actionStartActivity(Intent(context, MainActivity::class.java)))
            )
        }
    }
}

class PrayerWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = PrayerWidget()
}

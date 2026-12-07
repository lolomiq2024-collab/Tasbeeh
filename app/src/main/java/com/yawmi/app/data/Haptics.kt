package com.yawmi.app.data

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

/** الاهتزاز بثلاث قوى (1 ضعيف، 2 متوسط، 3 قوي) والتنبيه الصوتي. */
object Haptics {
    private val pressMs = longArrayOf(0, 18, 32, 55)
    private val pressAmp = intArrayOf(0, 60, 140, 255)
    private val goalMs = longArrayOf(0, 90, 160, 300)

    @Suppress("DEPRECATION")
    private fun vibrator(ctx: Context): Vibrator? =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            (ctx.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager)?.defaultVibrator
        } else {
            ctx.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }

    /** [level] من 0 (بدون) إلى 3 (قوي). [milestone] لبلوغ الهدف: نبضتان أطول. */
    fun buzz(ctx: Context, level: Int, milestone: Boolean) {
        val l = level.coerceIn(0, 3)
        if (l == 0) return
        val v = vibrator(ctx) ?: return
        if (!v.hasVibrator()) return
        val control = v.hasAmplitudeControl()
        val amp = if (control) pressAmp[l] else VibrationEffect.DEFAULT_AMPLITUDE
        val effect = if (milestone) {
            val d = goalMs[l]
            if (control) {
                VibrationEffect.createWaveform(longArrayOf(0, d, 90, d), intArrayOf(0, amp, 0, amp), -1)
            } else {
                VibrationEffect.createWaveform(longArrayOf(0, d, 90, d), -1)
            }
        } else {
            VibrationEffect.createOneShot(pressMs[l], amp)
        }
        v.vibrate(effect)
    }

    fun beep() {
        try {
            val t = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 80)
            t.startTone(ToneGenerator.TONE_PROP_BEEP, 180)
            Handler(Looper.getMainLooper()).postDelayed({ t.release() }, 400)
        } catch (e: Exception) {
        }
    }
}

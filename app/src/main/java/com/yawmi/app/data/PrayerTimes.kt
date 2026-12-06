package com.yawmi.app.data

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.tan

enum class Prayer(val ar: String) {
    FAJR("الفجر"),
    SUNRISE("الشروق"),
    DHUHR("الظهر"),
    ASR("العصر"),
    MAGHRIB("المغرب"),
    ISHA("العشاء")
}

data class Location(val name: String, val lat: Double, val lon: Double)

data class NextPrayer(val prayer: Prayer, val time: LocalDateTime)

/**
 * حساب مواقيت الصلاة محليًا بدون إنترنت (طريقة الهيئة المصرية: الفجر 19.5° والعشاء 17.5°).
 */
object PrayerTimes {
    val Cairo = Location("القاهرة", 30.0444, 31.2357)

    private val fard = listOf(Prayer.FAJR, Prayer.DHUHR, Prayer.ASR, Prayer.MAGHRIB, Prayer.ISHA)

    private fun rad(d: Double) = Math.toRadians(d)
    private fun deg(r: Double) = Math.toDegrees(r)
    private fun fix(x: Double, m: Double) = x - m * floor(x / m)

    fun compute(
        date: LocalDate,
        loc: Location,
        zone: ZoneId = ZoneId.systemDefault()
    ): Map<Prayer, LocalDateTime> {
        val tz = zone.rules.getOffset(date.atStartOfDay()).totalSeconds / 3600.0
        val jd = date.toEpochDay() + 2440587.5 + 0.5
        val d = jd - 2451545.0

        val g = fix(357.529 + 0.98560028 * d, 360.0)
        val q = fix(280.459 + 0.98564736 * d, 360.0)
        val l = fix(q + 1.915 * sin(rad(g)) + 0.020 * sin(rad(2 * g)), 360.0)
        val e = 23.439 - 0.00000036 * d
        val ra = fix(deg(atan2(cos(rad(e)) * sin(rad(l)), cos(rad(l)))) / 15.0, 24.0)
        var eqt = q / 15.0 - ra
        if (eqt > 12) eqt -= 24
        if (eqt < -12) eqt += 24
        val decl = deg(asin(sin(rad(e)) * sin(rad(l))))

        val noon = 12 + tz - loc.lon / 15.0 - eqt

        fun t(angle: Double): Double {
            val x = (-sin(rad(angle)) - sin(rad(decl)) * sin(rad(loc.lat))) /
                (cos(rad(decl)) * cos(rad(loc.lat)))
            return deg(acos(x.coerceIn(-1.0, 1.0))) / 15.0
        }

        val asrAngle = -deg(atan(1.0 / (1.0 + tan(rad(abs(loc.lat - decl))))))

        val hours = mapOf(
            Prayer.FAJR to noon - t(19.5),
            Prayer.SUNRISE to noon - t(0.833),
            Prayer.DHUHR to noon,
            Prayer.ASR to noon + t(asrAngle),
            Prayer.MAGHRIB to noon + t(0.833),
            Prayer.ISHA to noon + t(17.5)
        )
        return hours.mapValues { (_, h) ->
            val minutes = Math.round(fix(h, 24.0) * 60).toInt()
            date.atStartOfDay().plusMinutes(minutes.toLong())
        }
    }

    fun next(now: LocalDateTime, loc: Location): NextPrayer {
        val today = compute(now.toLocalDate(), loc)
        for (p in fard) {
            val t = today.getValue(p)
            if (t.isAfter(now)) return NextPrayer(p, t)
        }
        val tomorrow = compute(now.toLocalDate().plusDays(1), loc)
        return NextPrayer(Prayer.FAJR, tomorrow.getValue(Prayer.FAJR))
    }
}

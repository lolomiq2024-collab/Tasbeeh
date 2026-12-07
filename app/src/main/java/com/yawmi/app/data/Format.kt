package com.yawmi.app.data

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.chrono.HijrahDate
import java.time.temporal.ChronoField

/** يحوّل الأرقام إلى هندية عربية، ويبقيها لاتينية عندما تكون لغة التطبيق الإنجليزية. */
fun String.arDigits(): String =
    if (AppSettings.lang == "en") this
    else map { if (it in '0'..'9') '٠' + (it - '0') else it }.joinToString("")

fun Int.ar(): String = toString().arDigits()

fun Int.ar2(): String = toString().padStart(2, '0').arDigits()

fun LocalDateTime.arTime(): String {
    val h12 = (hour % 12).let { if (it == 0) 12 else it }
    val suffix = if (hour < 12) "ص" else "م"
    return "${h12.ar()}:${minute.ar2()} $suffix"
}

private val hijriMonths = listOf(
    "محرم", "صفر", "ربيع الأول", "ربيع الآخر", "جمادى الأولى", "جمادى الآخرة",
    "رجب", "شعبان", "رمضان", "شوال", "ذو القعدة", "ذو الحجة"
)

private val gregMonths = listOf(
    "يناير", "فبراير", "مارس", "أبريل", "مايو", "يونيو",
    "يوليو", "أغسطس", "سبتمبر", "أكتوبر", "نوفمبر", "ديسمبر"
)

fun hijriString(date: LocalDate): String {
    val h = HijrahDate.from(date)
    val day = h.get(ChronoField.DAY_OF_MONTH)
    val month = h.get(ChronoField.MONTH_OF_YEAR)
    val year = h.get(ChronoField.YEAR)
    return "${day.ar()} ${hijriMonths[month - 1]} ${year.ar()}"
}

fun gregorianString(date: LocalDate): String {
    val dow = when (date.dayOfWeek) {
        DayOfWeek.SATURDAY -> "السبت"
        DayOfWeek.SUNDAY -> "الأحد"
        DayOfWeek.MONDAY -> "الاثنين"
        DayOfWeek.TUESDAY -> "الثلاثاء"
        DayOfWeek.WEDNESDAY -> "الأربعاء"
        DayOfWeek.THURSDAY -> "الخميس"
        DayOfWeek.FRIDAY -> "الجمعة"
        else -> ""
    }
    return "$dow ${date.dayOfMonth.ar()} ${gregMonths[date.monthValue - 1]}"
}

data class Ayah(val text: String, val ref: String)

val dailyAyat = listOf(
    Ayah("مَا وَدَّعَكَ رَبُّكَ وَمَا قَلَىٰ", "سورة الضحى · الآية ٣"),
    Ayah("فَإِنَّ مَعَ ٱلْعُسْرِ يُسْرًا", "سورة الشرح · الآية ٥"),
    Ayah("فَٱذْكُرُونِىٓ أَذْكُرْكُمْ", "سورة البقرة · الآية ١٥٢"),
    Ayah("أَلَا بِذِكْرِ ٱللَّهِ تَطْمَئِنُّ ٱلْقُلُوبُ", "سورة الرعد · الآية ٢٨"),
    Ayah("وَمَن يَتَوَكَّلْ عَلَى ٱللَّهِ فَهُوَ حَسْبُهُۥٓ", "سورة الطلاق · الآية ٣")
)

fun ayahOfDay(date: LocalDate): Ayah = dailyAyat[(date.toEpochDay() % dailyAyat.size).toInt()]

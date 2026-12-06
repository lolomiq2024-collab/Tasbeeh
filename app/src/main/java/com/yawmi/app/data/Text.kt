package com.yawmi.app.data

private val diacritics = Regex("[\\u0610-\\u061A\\u064B-\\u065F\\u0670\\u06D6-\\u06ED]")

/** تطبيع النص العربي للبحث والمقارنة: حذف التشكيل وتوحيد الألف والياء والتاء المربوطة. */
fun String.norm(): String = this
    .replace(diacritics, "")
    .replace("ـ", "")
    .replace('أ', 'ا').replace('إ', 'ا').replace('آ', 'ا').replace('ٱ', 'ا')
    .replace('ى', 'ي').replace('ة', 'ه')
    .trim()

/** يحذف البسملة من أول آية في السور (ما عدا الفاتحة والتوبة) لأنها تُعرض كعنوان. */
fun stripBasmala(text: String, surah: Int): String {
    if (surah == 1 || surah == 9) return text
    val parts = text.trim().split(" ")
    return if (parts.size > 4 && parts[0].norm() == "بسم") parts.drop(4).joinToString(" ") else text
}

package com.zikri.islamicapp.ui

import androidx.compose.runtime.compositionLocalOf

/** Current UI language: "ar" or "en". */
val LocalLang = compositionLocalOf { "ar" }

/** Tiny bilingual helper: returns Arabic unless the UI language is English. */
fun bi(lang: String, ar: String, en: String): String = if (lang == "en") en else ar

/** Picks the localized field from bilingual content, falling back to Arabic when English is missing. */
fun pick(lang: String, ar: String, en: String): String =
    if (lang == "en") en.ifBlank { ar } else ar.ifBlank { en }

object NavLabels {
    fun home(lang: String) = bi(lang, "الرئيسية", "Home")
    fun quran(lang: String) = bi(lang, "القرآن", "Quran")
    fun adhkar(lang: String) = bi(lang, "الأذكار", "Adhkar")
    fun community(lang: String) = bi(lang, "المجتمع", "Community")
    fun more(lang: String) = bi(lang, "المزيد", "More")
}

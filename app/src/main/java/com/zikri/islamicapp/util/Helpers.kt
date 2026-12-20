package com.zikri.islamicapp.util

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.floor

object AppUtil {

    private val dayFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)

    fun todayKey(offsetDays: Int = 0): String {
        val c = Calendar.getInstance()
        c.add(Calendar.DAY_OF_YEAR, offsetDays)
        return dayFormat.format(c.time)
    }

    fun epochDay(offsetDays: Int = 0): Long {
        val c = Calendar.getInstance()
        c.add(Calendar.DAY_OF_YEAR, offsetDays)
        c.set(Calendar.HOUR_OF_DAY, 12)
        c.set(Calendar.MINUTE, 0)
        c.set(Calendar.SECOND, 0)
        c.set(Calendar.MILLISECOND, 0)
        return c.timeInMillis / 86_400_000L
    }

    fun dailyIndex(day: Long, size: Int): Int {
        if (size <= 0) return 0
        return (((day % size) + size) % size).toInt()
    }

    fun hijriDate(lang: String): String {
        return try {
            val cal = android.icu.util.IslamicCalendar(android.icu.util.ULocale("ar_SA"))
            try {
                cal.setCalculationType(android.icu.util.IslamicCalendar.CalculationType.ISLAMIC_UMALQURA)
            } catch (_: Throwable) {
            }
            cal.timeInMillis = System.currentTimeMillis()
            val d = cal.get(android.icu.util.Calendar.DAY_OF_MONTH)
            val m = cal.get(android.icu.util.Calendar.MONTH)
            val y = cal.get(android.icu.util.Calendar.YEAR)
            val monthsAr = listOf(
                "محرم", "صفر", "ربيع الأول", "ربيع الآخر", "جمادى الأولى", "جمادى الآخرة",
                "رجب", "شعبان", "رمضان", "شوال", "ذو القعدة", "ذو الحجة"
            )
            val monthsEn = listOf(
                "Muharram", "Safar", "Rabi' al-Awwal", "Rabi' al-Thani", "Jumada al-Ula",
                "Jumada al-Akhirah", "Rajab", "Sha'ban", "Ramadan", "Shawwal", "Dhu al-Qi'dah", "Dhu al-Hijjah"
            )
            if (lang == "en") "$d ${monthsEn[m.coerceIn(0, 11)]} $y AH"
            else "$d ${monthsAr[m.coerceIn(0, 11)]} $y هـ"
        } catch (_: Throwable) {
            civilHijri(lang)
        }
    }

    /** Arithmetic (civil) Hijri fallback when ICU Umm al-Qura is unavailable. */
    private fun civilHijri(lang: String): String {
        val c = Calendar.getInstance()
        val y = c.get(Calendar.YEAR)
        val m = c.get(Calendar.MONTH) + 1
        val d = c.get(Calendar.DAY_OF_MONTH)
        val jd = gregorianToJd(y, m, d)
        val l0 = jd - 1948440 + 10632
        val n = (l0 - 1) / 10631
        var l = l0 - 10631 * n + 354
        val j = ((10985 - l) / 5316) * ((50 * l) / 17719) + (l / 5670) * ((43 * l) / 15238)
        l = l - ((30 - j) / 15) * ((17719 * j) / 50) - (j / 16) * ((15238 * j) / 43) + 29
        val hm = (24 * l) / 709
        val hd = l - (709 * hm) / 24
        val hy = 30 * n + j - 30
        val monthsAr = listOf(
            "محرم", "صفر", "ربيع الأول", "ربيع الآخر", "جمادى الأولى", "جمادى الآخرة",
            "رجب", "شعبان", "رمضان", "شوال", "ذو القعدة", "ذو الحجة"
        )
        val monthsEn = listOf(
            "Muharram", "Safar", "Rabi' al-Awwal", "Rabi' al-Thani", "Jumada al-Ula",
            "Jumada al-Akhirah", "Rajab", "Sha'ban", "Ramadan", "Shawwal", "Dhu al-Qi'dah", "Dhu al-Hijjah"
        )
        val mi = (hm - 1).toInt().coerceIn(0, 11)
        return if (lang == "en") "$hd ${monthsEn[mi]} $hy AH"
        else "$hd ${monthsAr[mi]} $hy هـ"
    }

    private fun gregorianToJd(y: Int, m: Int, d: Int): Long {
        var yy = y
        var mm = m
        if (mm <= 2) {
            yy -= 1
            mm += 12
        }
        val a = floor(yy / 100.0)
        val b = 2 - a + floor(a / 4.0)
        return (floor(365.25 * (yy + 4716)) + floor(30.6001 * (mm + 1)) + d + b - 1524).toLong()
    }

    fun gregorianDate(lang: String): String {
        val locale = if (lang == "en") Locale.ENGLISH else Locale("ar")
        val fmt = SimpleDateFormat(if (lang == "en") "EEEE, d MMMM y" else "EEEE، d MMMM y", locale)
        return fmt.format(Date())
    }

    fun greeting(lang: String): String {
        val h = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        return if (lang == "en") {
            when {
                h < 5 -> "Good night"
                h < 12 -> "Good morning"
                h < 17 -> "Good afternoon"
                else -> "Good evening"
            }
        } else {
            when {
                h < 5 -> "طاب ليلك"
                h < 12 -> "صباح الخير"
                h < 17 -> "طاب نهارك"
                else -> "مساء الخير"
            }
        }
    }

    fun formatTime(hours: Double, lang: String): String {
        if (hours.isNaN()) return "--:--"
        val totalMin = ((hours * 60.0).toInt() + 1440) % 1440
        val h24 = totalMin / 60
        val m = totalMin % 60
        val mm = if (m < 10) "0$m" else "$m"
        return if (lang == "en") {
            val suffix = if (h24 < 12) "AM" else "PM"
            val h12 = when {
                h24 % 12 == 0 -> 12
                else -> h24 % 12
            }
            "$h12:$mm $suffix"
        } else {
            val suffix = if (h24 < 12) "ص" else "م"
            val h12 = when {
                h24 % 12 == 0 -> 12
                else -> h24 % 12
            }
            "$h12:$mm $suffix"
        }
    }

    fun formatClock(millis: Long): String {
        val s = (millis / 1000).toInt()
        val m = s / 60
        val sec = s % 60
        return "%02d:%02d".format(m, sec)
    }

    fun timeAgo(ts: Long, lang: String): String {
        val diff = System.currentTimeMillis() - ts
        val min = diff / 60000
        val hr = min / 60
        val day = hr / 24
        return when {
            min < 1 -> if (lang == "en") "just now" else "الآن"
            min < 60 -> if (lang == "en") "$min min ago" else "قبل $min دقيقة"
            hr < 24 -> if (lang == "en") "$hr hr ago" else "قبل $hr ساعة"
            day < 30 -> if (lang == "en") "$day d ago" else "قبل $day يوم"
            else -> if (lang == "en") "${day / 30} mo ago" else "قبل ${day / 30} شهر"
        }
    }

    fun copyText(context: Context, text: String, toast: String) {
        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        cm.setPrimaryClip(ClipData.newPlainText("Zikri", text))
        Toast.makeText(context, toast, Toast.LENGTH_SHORT).show()
    }

    fun shareText(context: Context, text: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        context.startActivity(Intent.createChooser(intent, null))
    }

    fun toast(context: Context, msg: String) {
        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
    }

    fun arabicNumber(n: Int): String = n.toString()

    fun arabicIndic(n: Int): String = n.toString().map { c -> if (c in '0'..'9') '٠' + (c - '0') else c }.joinToString("")

    /** Normalizes Arabic text for forgiving search (removes diacritics, unifies letters). */
    fun normalize(s: String): String {
        val sb = StringBuilder()
        for (ch in s) {
            when (ch) {
                in '\u064B'..'\u0652', '\u0670', '\u0640', in '\u06D6'..'\u06ED', '\u0610', '\u0611', '\u0612', '\u0613', '\u0614', '\u0615', '\u0616', '\u0617', '\u0618', '\u0619', '\u061A' -> {}
                'أ', 'إ', 'آ', 'ٱ' -> sb.append('ا')
                'ى' -> sb.append('ي')
                'ة' -> sb.append('ه')
                'ؤ' -> sb.append('و')
                'ئ' -> sb.append('ي')
                else -> sb.append(ch.lowercaseChar())
            }
        }
        return sb.toString()
    }

    fun matches(text: String, query: String): Boolean {
        if (query.isBlank()) return true
        val q = normalize(query.trim())
        if (q.isEmpty()) return true
        return normalize(text).contains(q)
    }
}

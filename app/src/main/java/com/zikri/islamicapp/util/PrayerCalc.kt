package com.zikri.islamicapp.util

import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.tan

data class PrayerMethod(
    val id: String,
    val ar: String,
    val en: String,
    val fajr: Double,
    val isha: Double,
    val ishaMinutes: Int = 0
)

data class PrayerTimes(
    val fajr: Double,
    val sunrise: Double,
    val dhuhr: Double,
    val asr: Double,
    val maghrib: Double,
    val isha: Double
) {
    fun asList(): List<Pair<String, Double>> = listOf(
        "fajr" to fajr,
        "sunrise" to sunrise,
        "dhuhr" to dhuhr,
        "asr" to asr,
        "maghrib" to maghrib,
        "isha" to isha
    )
}

data class City(val ar: String, val en: String, val lat: Double, val lon: Double)

object PrayerCalc {

    private const val DEG = Math.PI / 180.0
    private fun dsin(d: Double) = sin(d * DEG)
    private fun dcos(d: Double) = cos(d * DEG)
    private fun dtan(d: Double) = tan(d * DEG)
    private fun darcsin(x: Double) = asin(x) / DEG
    private fun darccos(x: Double) = acos(x) / DEG
    private fun darctan2(y: Double, x: Double) = atan2(y, x) / DEG
    private fun darccot(x: Double) = atan(1.0 / x) / DEG
    private fun fixAngle(a: Double) = ((a % 360.0) + 360.0) % 360.0
    private fun fixHour(h: Double) = ((h % 24.0) + 24.0) % 24.0

    val methods = listOf(
        PrayerMethod("umm_alqura", "أم القرى (مكة المكرمة)", "Umm al-Qura (Makkah)", 18.5, 0.0, 90),
        PrayerMethod("mwl", "رابطة العالم الإسلامي", "Muslim World League", 18.0, 17.0),
        PrayerMethod("egypt", "الهيئة المصرية العامة للمساحة", "Egyptian General Authority", 19.5, 17.5),
        PrayerMethod("karachi", "جامعة العلوم الإسلامية بكراتشي", "University of Islamic Sciences, Karachi", 18.0, 18.0),
        PrayerMethod("isna", "الجمعية الإسلامية بأمريكا الشمالية", "ISNA (North America)", 15.0, 15.0),
        PrayerMethod("dubai", "دائرة الشؤون الإسلامية بدبي", "Dubai", 18.2, 18.2),
        PrayerMethod("kuwait", "وزارة الأوقاف الكويتية", "Kuwait", 18.0, 17.5),
        PrayerMethod("qatar", "وزارة الأوقاف القطرية", "Qatar", 18.0, 0.0, 90),
        PrayerMethod("turkey", "رئاسة الشؤون الدينية التركية", "Diyanet (Turkey)", 18.0, 17.0),
        PrayerMethod("singapore", "مجلس العلماء المسلمين بسنغافورة", "Singapore (MUIS)", 20.0, 18.0),
        PrayerMethod("tehran", "جامعة طهران", "University of Tehran", 17.7, 14.0),
        PrayerMethod("france", "اتحاد المنظمات الإسلامية بفرنسا", "UOIF (France)", 12.0, 12.0),
        PrayerMethod("russia", "الإدارة الدينية لمسلمي روسيا", "Spiritual Administration of Russia", 16.0, 15.0)
    )

    val cities = listOf(
        City("مكة المكرمة", "Makkah", 21.4225, 39.8262),
        City("المدينة المنورة", "Madinah", 24.4686, 39.6142),
        City("الرياض", "Riyadh", 24.7136, 46.6753),
        City("جدة", "Jeddah", 21.4858, 39.1925),
        City("الدمام", "Dammam", 26.4207, 50.0888),
        City("أبها", "Abha", 18.2164, 42.5053),
        City("القاهرة", "Cairo", 30.0444, 31.2357),
        City("الإسكندرية", "Alexandria", 31.2001, 29.9187),
        City("الخرطوم", "Khartoum", 15.5007, 32.5599),
        City("عمّان", "Amman", 31.9539, 35.9106),
        City("القدس", "Jerusalem", 31.7683, 35.2137),
        City("دمشق", "Damascus", 33.5138, 36.2765),
        City("بغداد", "Baghdad", 33.3152, 44.3661),
        City("بيروت", "Beirut", 33.8938, 35.5018),
        City("صنعاء", "Sanaa", 15.3694, 44.1910),
        City("دبي", "Dubai", 25.2048, 55.2708),
        City("أبوظبي", "Abu Dhabi", 24.4539, 54.3773),
        City("الدوحة", "Doha", 25.2854, 51.5310),
        City("الكويت", "Kuwait City", 29.3759, 47.9774),
        City("المنامة", "Manama", 26.2285, 50.5860),
        City("مسقط", "Muscat", 23.5880, 58.3829),
        City("الرباط", "Rabat", 34.0209, -6.8416),
        City("الدار البيضاء", "Casablanca", 33.5731, -7.5898),
        City("تونس", "Tunis", 36.8065, 10.1815),
        City("الجزائر", "Algiers", 36.7538, 3.0588),
        City("طرابلس", "Tripoli", 32.8872, 13.1913),
        City("إسطنبول", "Istanbul", 41.0082, 28.9784),
        City("لندن", "London", 51.5074, -0.1278),
        City("باريس", "Paris", 48.8566, 2.3522),
        City("برلين", "Berlin", 52.5200, 13.4050),
        City("نيويورك", "New York", 40.7128, -74.0060),
        City("تورونتو", "Toronto", 43.6532, -79.3832),
        City("كوالالمبور", "Kuala Lumpur", 3.1390, 101.6869),
        City("جاكرتا", "Jakarta", -6.2088, 106.8456),
        City("كراتشي", "Karachi", 24.8607, 67.0011),
        City("دلهي", "Delhi", 28.6139, 77.2090),
        City("لاغوس", "Lagos", 6.5244, 3.3792),
        City("نيروبي", "Nairobi", -1.2921, 36.8219)
    )

    fun method(id: String): PrayerMethod = methods.firstOrNull { it.id == id } ?: methods[0]

    fun cityByName(name: String): City? = cities.firstOrNull { it.ar == name || it.en == name }

    private fun julianDay(y: Int, m: Int, d: Int): Double {
        var yy = y
        var mm = m
        if (mm <= 2) {
            yy -= 1
            mm += 12
        }
        val a = floor(yy / 100.0)
        val b = 2 - a + floor(a / 4.0)
        return floor(365.25 * (yy + 4716)) + floor(30.6001 * (mm + 1)) + d + b - 1524.5
    }

    private fun hourAngle(altitude: Double, lat: Double, decl: Double): Double {
        val cosH = (-dsin(altitude) - dsin(lat) * dsin(decl)) / (dcos(lat) * dcos(decl))
        if (cosH.isNaN() || cosH > 1.0 || cosH < -1.0) return Double.NaN
        return darccos(cosH) / 15.0
    }

    /**
     * Computes prayer times (hours, local clock) for a Gregorian date.
     * @param tzHours current timezone offset in hours (including DST).
     */
    fun compute(
        year: Int,
        month: Int,
        day: Int,
        lat: Double,
        lon: Double,
        tzHours: Double,
        method: PrayerMethod,
        asrHanafi: Boolean
    ): PrayerTimes {
        val jd = julianDay(year, month, day) - lon / (15.0 * 24.0)
        val d = jd - 2451545.0
        val g = fixAngle(357.529 + 0.98560028 * d)
        val q = fixAngle(280.459 + 0.98564736 * d)
        val l = fixAngle(q + 1.915 * dsin(g) + 0.020 * dsin(2 * g))
        val e = 23.439 - 0.00000036 * d
        val ra = darctan2(dcos(e) * dsin(l), dcos(l)) / 15.0
        val decl = darcsin(dsin(e) * dsin(l))
        val eqt = q / 15.0 - fixHour(ra)
        val dhuhr = fixHour(12.0 + tzHours - lon / 15.0 - eqt)

        val sunriseHa = hourAngle(0.833, lat, decl)
        val sunsetHa = hourAngle(0.833, lat, decl)
        val sunrise = dhuhr - sunriseHa
        val maghrib = dhuhr + sunsetHa

        val asrFactor = if (asrHanafi) 2.0 else 1.0
        val asrAlt = darccot(asrFactor + dtan(abs(lat - decl)))
        val asr = dhuhr + hourAngle(asrAlt, lat, decl)

        val night = 24.0 - (maghrib - sunrise)
        val fajrHa = hourAngle(method.fajr, lat, decl)
        var fajr = dhuhr - fajrHa
        var isha: Double
        if (method.ishaMinutes > 0) {
            isha = maghrib + method.ishaMinutes / 60.0
        } else {
            val ishaHa = hourAngle(method.isha, lat, decl)
            isha = dhuhr + ishaHa
        }
        // High-latitude fallback: one-seventh of the night.
        if (fajr.isNaN() || sunrise.isNaN() || maghrib.isNaN()) {
            val n = if (night.isFinite() && night > 0) night else 6.0
            if (fajr.isNaN()) fajr = (dhuhr - n / 2.0) + n / 7.0
            if (isha.isNaN()) isha = (dhuhr + n / 2.0) - n / 7.0
        }
        if (isha.isNaN()) {
            val n = if (night.isFinite() && night > 0) night else 6.0
            isha = maghrib + n / 7.0
        }
        val safeSunrise = if (sunrise.isNaN()) dhuhr - 6.0 else sunrise
        val safeMaghrib = if (maghrib.isNaN()) dhuhr + 6.0 else maghrib
        val safeAsr = if (asr.isNaN()) dhuhr + 3.5 else asr
        return PrayerTimes(
            fajr = fixHour(fajr),
            sunrise = fixHour(safeSunrise),
            dhuhr = fixHour(dhuhr),
            asr = fixHour(safeAsr),
            maghrib = fixHour(safeMaghrib),
            isha = fixHour(isha)
        )
    }

    fun qiblaBearing(lat: Double, lon: Double): Double {
        val phiK = 21.4225 * DEG
        val lamK = 39.8262 * DEG
        val phi = lat * DEG
        val lam = lon * DEG
        val dLam = lamK - lam
        val bearing = darctan2(dsin(dLam), dcos(phi) * dtan(phiK) - dsin(phi) * dcos(dLam))
        return (bearing + 360.0) % 360.0
    }

    /** Returns the next prayer key and hours remaining from [nowHours] (local clock). */
    fun nextPrayer(times: PrayerTimes, nowHours: Double): Pair<String, Double> {
        val list = listOf(
            "fajr" to times.fajr,
            "dhuhr" to times.dhuhr,
            "asr" to times.asr,
            "maghrib" to times.maghrib,
            "isha" to times.isha
        )
        for ((k, t) in list) {
            if (t > nowHours) return k to (t - nowHours)
        }
        return "fajr" to (24.0 - nowHours + times.fajr)
    }

    fun localTimezoneHours(): Double {
        val tz = java.util.TimeZone.getDefault()
        val now = System.currentTimeMillis()
        return (tz.getOffset(now) / 3_600_000.0)
    }
}

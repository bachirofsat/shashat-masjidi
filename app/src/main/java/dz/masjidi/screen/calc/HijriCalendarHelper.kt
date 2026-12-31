package dz.masjidi.screen.calc

import java.util.Calendar
import kotlin.math.floor

data class HijriDate(
    val day: Int,
    val month: Int, // 1..12
    val year: Int
) {
    val monthName: String
        get() = HIJRI_MONTHS.getOrElse(month - 1) { "محرم" }

    val occasion: String?
        get() = when {
            month == 1 && day == 1 -> "رأس السنة الهجرية"
            month == 1 && day == 10 -> "يوم عاشوراء"
            month == 3 && day == 12 -> "المولد النبوي الشريف"
            month == 7 && day == 27 -> "ليلة الإسراء والمعراج"
            month == 8 && day == 15 -> "ليلة النصف من شعبان"
            month == 9 && day == 1 -> "غرة شهر رمضان المبارك"
            month == 9 && day == 27 -> "ليلة القدر المباركة (٢٧ رمضان)"
            month == 10 && day == 1 -> "عيد الفطر المبارك"
            month == 12 && day == 9 -> "يوم عرفة"
            month == 12 && day == 10 -> "عيد الأضحى المبارك"
            else -> null
        }

    companion object {
        val HIJRI_MONTHS = listOf(
            "محرم", "صفر", "ربيع الأول", "ربيع الثاني",
            "جمادى الأولى", "جمادى الآخرة", "رجب", "شعبان",
            "رمضان", "شوال", "ذو القعدة", "ذو الحجة"
        )
    }
}

object HijriCalendarHelper {

    private val ARABIC_DAYS = mapOf(
        Calendar.SATURDAY to "السبت",
        Calendar.SUNDAY to "الأحد",
        Calendar.MONDAY to "الإثنين",
        Calendar.TUESDAY to "الثلاثاء",
        Calendar.WEDNESDAY to "الأربعاء",
        Calendar.THURSDAY to "الخميس",
        Calendar.FRIDAY to "الجمعة"
    )

    private val GREGORIAN_MONTHS = listOf(
        "كانون الثاني/يناير",
        "شباط/فبراير",
        "آذار/مارس",
        "نيسان/أبريل",
        "أيار/مايو",
        "حزيران/يونيو",
        "تموز/يوليو",
        "آب/أغسطس",
        "أيلول/سبتمبر",
        "تشرين الأول/أكتوبر",
        "تشرين الثاني/نوفمبر",
        "كانون الأول/ديسمبر"
    )

    /**
     * Converts Gregorian date to Hijri date using the Kuwaiti algorithmic calendar
     * with an optional day offset (-2..+2) to align with Algeria's crescent sighting committee.
     */
    fun gregorianToHijri(year: Int, month: Int, day: Int, dayOffset: Int = 0): HijriDate {
        val cal = Calendar.getInstance().apply {
            set(year, month - 1, day)
            add(Calendar.DAY_OF_MONTH, dayOffset)
        }
        val y = cal.get(Calendar.YEAR)
        val m = cal.get(Calendar.MONTH) + 1
        val d = cal.get(Calendar.DAY_OF_MONTH)

        var jd = if (y > 1582 || (y == 1582 && m > 10) || (y == 1582 && m == 10 && d > 14)) {
            ((1461 * (y + 4800 + (m - 14) / 12)) / 4 +
                (367 * (m - 2 - 12 * ((m - 14) / 12))) / 12 -
                (3 * ((y + 4900 + (m - 14) / 12) / 100)) / 4 +
                d - 32075)
        } else {
            (367 * y - (7 * (y + 5001 + (m - 9) / 7)) / 4 + (275 * m) / 9 + d + 1729777)
        }

        // Align tabular Hijri epoch
        var l = jd - 1948440 + 10632
        val n = floor((l - 1).toDouble() / 10631.0).toInt()
        l = l - 10631 * n + 354
        val j = (floor((10985 - l).toDouble() / 5316.0).toInt() *
            floor((50 * l).toDouble() / 17719.0).toInt()) +
            (floor(l.toDouble() / 5670.0).toInt() *
                floor((43 * l).toDouble() / 15238.0).toInt())
        l = l - (floor((30 - j).toDouble() / 15.0).toInt() *
            floor((17719 * j).toDouble() / 50.0).toInt()) -
            (floor(j.toDouble() / 16.0).toInt() *
                floor((15238 * j).toDouble() / 43.0).toInt()) + 29
        val hMonth = floor((24 * l).toDouble() / 709.0).toInt()
        val hDay = l - floor((709 * hMonth).toDouble() / 24.0).toInt()
        val hYear = 30 * n + j - 30

        return HijriDate(
            day = hDay.coerceIn(1, 30),
            month = hMonth.coerceIn(1, 12),
            year = hYear
        )
    }

    /**
     * Exact requested format:
     * "الخميس 21 رجب 1448هـ الموافق لـ 31 كانون الأول/ديسمبر 2026م"
     */
    fun formatFullBannerDate(
        cal: Calendar,
        hijriOffset: Int = 0,
        useArabicIndic: Boolean = false
    ): String {
        val dayName = ARABIC_DAYS[cal.get(Calendar.DAY_OF_WEEK)] ?: ""
        val gYear = cal.get(Calendar.YEAR)
        val gMonth = cal.get(Calendar.MONTH) + 1
        val gDay = cal.get(Calendar.DAY_OF_MONTH)
        val gMonthName = GREGORIAN_MONTHS.getOrElse(gMonth - 1) { "" }

        val hijri = gregorianToHijri(gYear, gMonth, gDay, hijriOffset)
        val raw = "$dayName ${hijri.day} ${hijri.monthName} ${hijri.year}هـ الموافق لـ $gDay $gMonthName ${gYear}م"
        return formatDigits(raw, useArabicIndic)
    }

    fun formatDigits(input: String, useArabicIndic: Boolean): String {
        if (!useArabicIndic) return input
        val sb = StringBuilder(input.length)
        for (ch in input) {
            if (ch in '0'..'9') {
                sb.append(('٠'.code + (ch.code - '0'.code)).toChar())
            } else {
                sb.append(ch)
            }
        }
        return sb.toString()
    }
}

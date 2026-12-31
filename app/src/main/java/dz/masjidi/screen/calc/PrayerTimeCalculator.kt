package dz.masjidi.screen.calc

import java.util.Calendar
import java.util.TimeZone
import kotlin.math.*

enum class PrayerType(
    val arabicName: String,
    val calligraphicName: String,
    val hasAdhan: Boolean
) {
    FAJR("الفجر", "الفَجْر", true),
    SUNRISE("الشروق", "الشُّرُوق", false),
    DHUHR("الظهر", "الظُّهْر", true),
    ASR("العصر", "العَصْر", true),
    MAGHRIB("المغرب", "المَغْرِب", true),
    ISHA("العشاء", "العِشَاء", true)
}

data class DailyPrayerTimes(
    val year: Int,
    val month: Int, // 1..12
    val day: Int,
    val fajrMinutes: Int,    // minutes from midnight (0..1439)
    val sunriseMinutes: Int,
    val dhuhrMinutes: Int,
    val asrMinutes: Int,
    val maghribMinutes: Int,
    val ishaMinutes: Int
) {
    fun timeMinutes(type: PrayerType): Int = when (type) {
        PrayerType.FAJR -> fajrMinutes
        PrayerType.SUNRISE -> sunriseMinutes
        PrayerType.DHUHR -> dhuhrMinutes
        PrayerType.ASR -> asrMinutes
        PrayerType.MAGHRIB -> maghribMinutes
        PrayerType.ISHA -> ishaMinutes
    }

    fun formatTime(type: PrayerType, useArabicIndic: Boolean = false): String {
        return formatMinutes(timeMinutes(type), useArabicIndic)
    }

    companion object {
        fun formatMinutes(totalMinutes: Int, useArabicIndic: Boolean = false): String {
            val norm = ((totalMinutes % 1440) + 1440) % 1440
            val h = norm / 60
            val m = norm % 60
            val raw = String.format("%02d:%02d", h, m)
            return HijriCalendarHelper.formatDigits(raw, useArabicIndic)
        }
    }
}

data class PrayerOffsets(
    val fajr: Int = 0,
    val sunrise: Int = 0,
    val dhuhr: Int = 0,
    val asr: Int = 0,
    val maghrib: Int = 0,
    val isha: Int = 0
)

/**
 * Astronomical Prayer Times Calculator following the official method of the
 * Algerian Ministry of Religious Affairs and Endowments (وزارة الشؤون الدينية والأوقاف):
 * - Fajr angle: 18.0 degrees
 * - Isha angle: 17.0 degrees
 * - Asr: Maliki / Standard juristic method (shadow length = 1 + tan(|lat - decl|))
 * - Timezone: Algeria UTC+1 (or device timezone when overridden)
 */
object PrayerTimeCalculator {

    private const val FAJR_ANGLE = 18.0
    private const val ISHA_ANGLE = 17.0
    private const val SUNRISE_ANGLE = 0.833
    private const val KAABA_LAT = 21.4225
    private const val KAABA_LNG = 39.8262

    fun calculate(
        year: Int,
        month: Int, // 1..12
        day: Int,
        latitude: Double,
        longitude: Double,
        timezoneHours: Double = 1.0, // Algeria CET UTC+1
        offsets: PrayerOffsets = PrayerOffsets()
    ): DailyPrayerTimes {
        val jd = julianDate(year, month, day) - longitude / (15.0 * 24.0)

        // Compute base solar noon (Dhuhr)
        val midDay = computeMidDay(jd + 0.5)
        val dhuhrBase = midDay + timezoneHours - longitude / 15.0

        val fajrBase = computeSunAngleTime(jd + 5.0 / 24.0, latitude, FAJR_ANGLE, isRising = true, timezoneHours, longitude)
        val sunriseBase = computeSunAngleTime(jd + 6.0 / 24.0, latitude, SUNRISE_ANGLE, isRising = true, timezoneHours, longitude)
        val asrBase = computeAsrTime(jd + 15.0 / 24.0, latitude, shadowFactor = 1.0, timezoneHours, longitude)
        val maghribBase = computeSunAngleTime(jd + 18.0 / 24.0, latitude, SUNRISE_ANGLE, isRising = false, timezoneHours, longitude)
        val ishaBase = computeSunAngleTime(jd + 19.0 / 24.0, latitude, ISHA_ANGLE, isRising = false, timezoneHours, longitude)

        fun toMin(hours: Double, offsetMin: Int): Int {
            val m = (hours * 60.0).roundToInt() + offsetMin
            return ((m % 1440) + 1440) % 1440
        }

        return DailyPrayerTimes(
            year = year,
            month = month,
            day = day,
            fajrMinutes = toMin(fajrBase, offsets.fajr),
            sunriseMinutes = toMin(sunriseBase, offsets.sunrise),
            dhuhrMinutes = toMin(dhuhrBase, offsets.dhuhr + 1), // +1 min zawal safety margin
            asrMinutes = toMin(asrBase, offsets.asr),
            maghribMinutes = toMin(maghribBase, offsets.maghrib),
            ishaMinutes = toMin(ishaBase, offsets.isha)
        )
    }

    fun calculateForCalendar(
        cal: Calendar,
        latitude: Double,
        longitude: Double,
        offsets: PrayerOffsets = PrayerOffsets()
    ): DailyPrayerTimes {
        val tzHours = cal.timeZone.getOffset(cal.timeInMillis) / 3600000.0
        return calculate(
            year = cal.get(Calendar.YEAR),
            month = cal.get(Calendar.MONTH) + 1,
            day = cal.get(Calendar.DAY_OF_MONTH),
            latitude = latitude,
            longitude = longitude,
            timezoneHours = tzHours,
            offsets = offsets
        )
    }

    fun calculateMonth(
        year: Int,
        month: Int, // 1..12
        latitude: Double,
        longitude: Double,
        offsets: PrayerOffsets = PrayerOffsets()
    ): List<DailyPrayerTimes> {
        val cal = Calendar.getInstance(TimeZone.getDefault()).apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month - 1)
            set(Calendar.DAY_OF_MONTH, 1)
        }
        val daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
        val tzHours = cal.timeZone.getOffset(cal.timeInMillis) / 3600000.0
        return (1..daysInMonth).map { d ->
            calculate(year, month, d, latitude, longitude, tzHours, offsets)
        }
    }

    private fun julianDate(year: Int, month: Int, day: Int): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        val b = 2.0 - a + floor(a / 4.0)
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
    }

    private fun sunPosition(jd: Double): Pair<Double, Double> {
        val d = jd - 2451545.0
        val g = fixAngle(357.529 + 0.98560028 * d)
        val q = fixAngle(280.459 + 0.98564736 * d)
        val l = fixAngle(q + 1.915 * sinDeg(g) + 0.020 * sinDeg(2.0 * g))

        val e = 23.439 - 0.00000036 * d
        val ra = atan2Deg(cosDeg(e) * sinDeg(l), cosDeg(l)) / 15.0
        val eqt = q / 15.0 - fixHour(ra)
        val decl = asinDeg(sinDeg(e) * sinDeg(l))
        return Pair(decl, eqt)
    }

    private fun computeMidDay(jd: Double): Double {
        val (_, eqt) = sunPosition(jd)
        return fixHour(12.0 - eqt)
    }

    private fun computeSunAngleTime(
        jd: Double,
        latitude: Double,
        angle: Double,
        isRising: Boolean,
        tz: Double,
        lng: Double
    ): Double {
        val (decl, eqt) = sunPosition(jd)
        val noon = fixHour(12.0 - eqt)
        val numerator = -sinDeg(angle) - sinDeg(decl) * sinDeg(latitude)
        val denominator = cosDeg(decl) * cosDeg(latitude)
        val cosVal = (numerator / denominator).coerceIn(-1.0, 1.0)
        val t = acosDeg(cosVal) / 15.0
        val solarTime = if (isRising) noon - t else noon + t
        return solarTime + tz - lng / 15.0
    }

    private fun computeAsrTime(
        jd: Double,
        latitude: Double,
        shadowFactor: Double,
        tz: Double,
        lng: Double
    ): Double {
        val (decl, eqt) = sunPosition(jd)
        val noon = fixHour(12.0 - eqt)
        val targetAltitude = acotDeg(shadowFactor + tanDeg(abs(latitude - decl)))
        val numerator = sinDeg(targetAltitude) - sinDeg(decl) * sinDeg(latitude)
        val denominator = cosDeg(decl) * cosDeg(latitude)
        val cosVal = (numerator / denominator).coerceIn(-1.0, 1.0)
        val t = acosDeg(cosVal) / 15.0
        return (noon + t) + tz - lng / 15.0
    }

    /**
     * Bearing in degrees clockwise from True North (0..360) toward Kaaba (21.4225, 39.8262).
     */
    fun calculateQiblaAngle(latitude: Double, longitude: Double): Double {
        val phiK = Math.toRadians(KAABA_LAT)
        val lambdaK = Math.toRadians(KAABA_LNG)
        val phi = Math.toRadians(latitude)
        val lambda = Math.toRadians(longitude)
        val dLambda = lambdaK - lambda
        val y = sin(dLambda)
        val x = cos(phi) * tan(phiK) - sin(phi) * cos(dLambda)
        val angle = Math.toDegrees(atan2(y, x))
        return (angle + 360.0) % 360.0
    }

    /**
     * Great-circle Haversine distance in km to Makkah.
     */
    fun calculateDistanceToMakkahKm(latitude: Double, longitude: Double): Double {
        val r = 6371.0
        val dLat = Math.toRadians(KAABA_LAT - latitude)
        val dLon = Math.toRadians(KAABA_LNG - longitude)
        val a = sin(dLat / 2).pow(2) +
            cos(Math.toRadians(latitude)) * cos(Math.toRadians(KAABA_LAT)) * sin(dLon / 2).pow(2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return r * c
    }

    private fun sinDeg(d: Double) = sin(Math.toRadians(d))
    private fun cosDeg(d: Double) = cos(Math.toRadians(d))
    private fun tanDeg(d: Double) = tan(Math.toRadians(d))
    private fun asinDeg(x: Double) = Math.toDegrees(asin(x.coerceIn(-1.0, 1.0)))
    private fun acosDeg(x: Double) = Math.toDegrees(acos(x.coerceIn(-1.0, 1.0)))
    private fun atan2Deg(y: Double, x: Double) = Math.toDegrees(atan2(y, x))
    private fun acotDeg(x: Double) = Math.toDegrees(atan(1.0 / x))

    private fun fixAngle(a: Double): Double {
        val res = a - 360.0 * floor(a / 360.0)
        return if (res < 0) res + 360.0 else res
    }

    private fun fixHour(a: Double): Double {
        val res = a - 24.0 * floor(a / 24.0)
        return if (res < 0) res + 24.0 else res
    }
}

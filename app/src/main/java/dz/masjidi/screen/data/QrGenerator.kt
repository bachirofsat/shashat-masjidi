package dz.masjidi.screen.data

import android.graphics.Bitmap
import android.graphics.Color
import android.net.Uri
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import dz.masjidi.screen.calc.DailyPrayerTimes
import dz.masjidi.screen.calc.PrayerType

object QrGenerator {
    fun buildGoogleMapsUrl(latitude: Double, longitude: Double): String {
        val lat = String.format(java.util.Locale.US, "%.6f", latitude)
        val lng = String.format(java.util.Locale.US, "%.6f", longitude)
        return "https://www.google.com/maps/search/?api=1&query=$lat,$lng"
    }

    /**
     * Builds the URL encoded in the worshippers' QR code (main screen & mosque door poster):
     * - If a Mosque Landing Page base URL is configured, appends this mosque's name, location,
     *   today's prayer times, direct APK download URL (`dl`), version (`v1.2`), and size (`14.9 MB`).
     * - Otherwise encodes the direct APK download URL directly (never the Google Drive folder).
     */
    fun buildWorshipperQrUrl(
        settings: MosqueSettings,
        todayPrayers: DailyPrayerTimes? = null
    ): String {
        val directDl = settings.appDownloadUrl.trim().ifBlank { MosqueSettings.DEFAULT_APK_DOWNLOAD_URL }
        val base = settings.landingPageBaseUrl.trim()
        if (base.startsWith("http://") || base.startsWith("https://")) {
            val builder = Uri.parse(base).buildUpon()
                .appendQueryParameter("name", settings.mosqueName)
                .appendQueryParameter("wilaya", settings.wilayaName)
                .appendQueryParameter("commune", settings.communeName)
                .appendQueryParameter("lat", String.format(java.util.Locale.US, "%.6f", settings.latitude))
                .appendQueryParameter("lng", String.format(java.util.Locale.US, "%.6f", settings.longitude))
                .appendQueryParameter("dl", directDl)
                .appendQueryParameter("ver", MosqueSettings.APP_VERSION_LABEL)
                .appendQueryParameter("size", MosqueSettings.APP_SIZE_LABEL)
            if (todayPrayers != null) {
                builder
                    .appendQueryParameter("fajr", todayPrayers.formatTime(PrayerType.FAJR, false))
                    .appendQueryParameter("sunrise", todayPrayers.formatTime(PrayerType.SUNRISE, false))
                    .appendQueryParameter("dhuhr", todayPrayers.formatTime(PrayerType.DHUHR, false))
                    .appendQueryParameter("asr", todayPrayers.formatTime(PrayerType.ASR, false))
                    .appendQueryParameter("maghrib", todayPrayers.formatTime(PrayerType.MAGHRIB, false))
                    .appendQueryParameter("isha", todayPrayers.formatTime(PrayerType.ISHA, false))
            }
            return builder.build().toString()
        }
        return directDl
    }

    fun generateQrBitmap(
        content: String,
        sizePx: Int = 360,
        darkColor: Int = Color.parseColor("#083320"),
        lightColor: Int = Color.WHITE
    ): Bitmap? {
        return try {
            val hints = mapOf(
                EncodeHintType.CHARACTER_SET to "UTF-8",
                EncodeHintType.MARGIN to 1
            )
            val matrix = QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, sizePx, sizePx, hints)
            val pixels = IntArray(sizePx * sizePx)
            for (y in 0 until sizePx) {
                val offset = y * sizePx
                for (x in 0 until sizePx) {
                    pixels[offset + x] = if (matrix.get(x, y)) darkColor else lightColor
                }
            }
            Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888).apply {
                setPixels(pixels, 0, sizePx, 0, 0, sizePx, sizePx)
            }
        } catch (_: Exception) {
            null
        }
    }
}

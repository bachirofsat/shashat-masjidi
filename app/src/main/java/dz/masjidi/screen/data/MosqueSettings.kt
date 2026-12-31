package dz.masjidi.screen.data

import android.content.Context
import android.net.Uri
import dz.masjidi.screen.calc.PrayerOffsets
import dz.masjidi.screen.calc.PrayerType
import org.json.JSONObject
import java.io.File

enum class ZelligeStyle(val arabicLabel: String) {
    GREEN("زليج أخضر زمردي"),
    BLUE("زليج أزرق أندلسي"),
    DESERT("نقشة رملية صحراوية")
}

enum class BackgroundPhoto(val arabicLabel: String) {
    NONE("زليج فقط (بدون صورة)"),
    DJAMAA("جامع الجزائر الأعظم"),
    MIHRAB("محراب بالزليج الأخضر"),
    MUSHAF("مصحف على كرسي")
}

enum class QrSize(val arabicLabel: String, val dp: Int) {
    SMALL("صغير", 76),
    MEDIUM("متوسط", 104),
    LARGE("كبير", 134)
}

enum class QrPosition(val arabicLabel: String) {
    BOTTOM_LEFT("أسفل اليسار"),
    BOTTOM_RIGHT("أسفل اليمين"),
    TOP_LEFT("أعلى اليسار"),
    TOP_RIGHT("أعلى اليمين")
}

data class MosqueSettings(
    // Mosque identity & location
    val mosqueName: String = "مسجد الرحمن",
    val mosqueAddress: String = "الجزائر العاصمة",
    val mosqueCategory: String = "مسجد جامع",
    val wilayaCode: Int = 16,
    val wilayaName: String = "الجزائر",
    val communeName: String = "المحمدية (جامع الجزائر)",
    val latitude: Double = 36.7358,
    val longitude: Double = 3.1369,
    val useManualCoords: Boolean = false,

    // Prayer offsets (minutes)
    val fajrOffset: Int = 0,
    val sunriseOffset: Int = 0,
    val dhuhrOffset: Int = 0,
    val asrOffset: Int = 0,
    val maghribOffset: Int = 0,
    val ishaOffset: Int = 0,

    // Iqama duration (minutes after Adhan)
    val fajrIqama: Int = 20,
    val dhuhrIqama: Int = 15,
    val asrIqama: Int = 15,
    val maghribIqama: Int = 10,
    val ishaIqama: Int = 15,

    // Prayer silence black screen duration (minutes after Iqama)
    val prayerSilenceMinutes: Int = 12,
    val hijriDayOffset: Int = 0,
    val useArabicIndicDigits: Boolean = false,

    // Visual theme & Zellige
    val zelligeStyle: ZelligeStyle = ZelligeStyle.GREEN,
    val zelligeIntensity: Float = 0.55f,
    val backgroundPhoto: BackgroundPhoto = BackgroundPhoto.NONE,
    val photoDimming: Float = 0.62f,

    // QR Code
    val showQrCode: Boolean = true,
    val qrSize: QrSize = QrSize.MEDIUM,
    val qrPosition: QrPosition = QrPosition.BOTTOM_LEFT,

    // Audio & alerts
    val adhanEnabled: Boolean = true,
    val adhanVolume: Float = 0.85f,
    val preAdhanAlertEnabled: Boolean = true,
    val iqamaAlertEnabled: Boolean = true,
    val customAdhanRegularPath: String = "",
    val customAdhanFajrPath: String = "",
    val customFontPath: String = "",

    // Ticker
    val announcements: String = "مرحباً بكم في بيت الله — يرجى إغلاق الهواتف وتسوية الصفوف • حلقات تحفيظ القرآن الكريم يومياً بعد صلاة العصر",
    val showAdhkar: Boolean = true,
    val showHadith: Boolean = true,

    // Security & Boot
    val pinEnabled: Boolean = true,
    val pinCode: String = "1234",
    val autoStartOnBoot: Boolean = true,
    val qrLoginEnabled: Boolean = true,
    val qrExpiryMinutes: Int = 5,

    // Worshippers App Download & Landing Page URLs
    val appDownloadUrl: String = DEFAULT_APK_DOWNLOAD_URL,
    val landingPageBaseUrl: String = DEFAULT_LANDING_PAGE_URL,
    val autoCheckUpdates: Boolean = true,

    // Hamayim Al-Masjid, WhatsApp & Ramadan Edition (v1.4)
    val whatsappChannelUrl: String = "",
    val imamWhatsappPhone: String = "",
    val honorRollNames: String = "",
    val mosqueQuizQuestion: String = "",
    val mosqueQuizHint: String = "التكريم ليلة القدر المباركة بإذن الله",
    val ramadanModePreview: Boolean = false,
    val taraweehImamName: String = "",
    val taraweehWirdLabel: String = "الحزب 1 و 2 — سورة البقرة",
    val taraweehStartPage: Int = 2,
    val zakatFitrAmountDzd: String = "150 دج",
    val tahajjudTimeText: String = "02:30",

    // Imam Cloud Remote Control (v1.5)
    val cloudSyncEnabled: Boolean = true,
    val cloudSyncCode: String = "",
    val cloudLastSyncedAt: Long = 0L,

    // Central Ministry / Directorate Database Sync (v1.6)
    val centralDirectorateSyncEnabled: Boolean = true,
    val centralLastSyncedAt: Long = 0L,
    val centralDirectorateName: String = "",
    val centralOfficialAnnouncement: String = "",
    val centralRamadanBanner: String = ""
) {
    fun prayerOffsets(): PrayerOffsets = PrayerOffsets(
        fajr = fajrOffset,
        sunrise = sunriseOffset,
        dhuhr = dhuhrOffset,
        asr = asrOffset,
        maghrib = maghribOffset,
        isha = ishaOffset
    )

    fun iqamaMinutes(type: PrayerType): Int = when (type) {
        PrayerType.FAJR -> fajrIqama
        PrayerType.SUNRISE -> 0
        PrayerType.DHUHR -> dhuhrIqama
        PrayerType.ASR -> asrIqama
        PrayerType.MAGHRIB -> maghribIqama
        PrayerType.ISHA -> ishaIqama
    }

    fun toJson(): String {
        val obj = JSONObject()
        obj.put("mosqueName", mosqueName)
        obj.put("mosqueAddress", mosqueAddress)
        obj.put("mosqueCategory", mosqueCategory)
        obj.put("wilayaCode", wilayaCode)
        obj.put("wilayaName", wilayaName)
        obj.put("communeName", communeName)
        obj.put("latitude", latitude)
        obj.put("longitude", longitude)
        obj.put("useManualCoords", useManualCoords)

        obj.put("fajrOffset", fajrOffset)
        obj.put("sunriseOffset", sunriseOffset)
        obj.put("dhuhrOffset", dhuhrOffset)
        obj.put("asrOffset", asrOffset)
        obj.put("maghribOffset", maghribOffset)
        obj.put("ishaOffset", ishaOffset)

        obj.put("fajrIqama", fajrIqama)
        obj.put("dhuhrIqama", dhuhrIqama)
        obj.put("asrIqama", asrIqama)
        obj.put("maghribIqama", maghribIqama)
        obj.put("ishaIqama", ishaIqama)

        obj.put("prayerSilenceMinutes", prayerSilenceMinutes)
        obj.put("hijriDayOffset", hijriDayOffset)
        obj.put("useArabicIndicDigits", useArabicIndicDigits)

        obj.put("zelligeStyle", zelligeStyle.name)
        obj.put("zelligeIntensity", zelligeIntensity.toDouble())
        obj.put("backgroundPhoto", backgroundPhoto.name)
        obj.put("photoDimming", photoDimming.toDouble())

        obj.put("showQrCode", showQrCode)
        obj.put("qrSize", qrSize.name)
        obj.put("qrPosition", qrPosition.name)

        obj.put("adhanEnabled", adhanEnabled)
        obj.put("adhanVolume", adhanVolume.toDouble())
        obj.put("preAdhanAlertEnabled", preAdhanAlertEnabled)
        obj.put("iqamaAlertEnabled", iqamaAlertEnabled)
        obj.put("customAdhanRegularPath", customAdhanRegularPath)
        obj.put("customAdhanFajrPath", customAdhanFajrPath)
        obj.put("customFontPath", customFontPath)

        obj.put("announcements", announcements)
        obj.put("showAdhkar", showAdhkar)
        obj.put("showHadith", showHadith)

        obj.put("pinEnabled", true)
        obj.put("autoStartOnBoot", autoStartOnBoot)
        obj.put("qrLoginEnabled", qrLoginEnabled)
        obj.put("qrExpiryMinutes", qrExpiryMinutes)
        obj.put("appDownloadUrl", appDownloadUrl)
        obj.put("landingPageBaseUrl", landingPageBaseUrl)
        obj.put("autoCheckUpdates", autoCheckUpdates)
        obj.put("whatsappChannelUrl", whatsappChannelUrl)
        obj.put("imamWhatsappPhone", imamWhatsappPhone)
        obj.put("honorRollNames", honorRollNames)
        obj.put("mosqueQuizQuestion", mosqueQuizQuestion)
        obj.put("mosqueQuizHint", mosqueQuizHint)
        obj.put("ramadanModePreview", ramadanModePreview)
        obj.put("taraweehImamName", taraweehImamName)
        obj.put("taraweehWirdLabel", taraweehWirdLabel)
        obj.put("taraweehStartPage", taraweehStartPage)
        obj.put("zakatFitrAmountDzd", zakatFitrAmountDzd)
        obj.put("tahajjudTimeText", tahajjudTimeText)
        obj.put("cloudSyncEnabled", cloudSyncEnabled)
        obj.put("cloudSyncCode", cloudSyncCode)
        obj.put("cloudLastSyncedAt", cloudLastSyncedAt)
        obj.put("centralDirectorateSyncEnabled", centralDirectorateSyncEnabled)
        obj.put("centralLastSyncedAt", centralLastSyncedAt)
        obj.put("centralDirectorateName", centralDirectorateName)
        obj.put("centralOfficialAnnouncement", centralOfficialAnnouncement)
        obj.put("centralRamadanBanner", centralRamadanBanner)
        return obj.toString(2)
    }

    companion object {
        const val DEFAULT_APK_DOWNLOAD_URL =
            "https://bachirofsat.github.io/shashat-masjidi/shashat-masjidi.apk"
        const val DEFAULT_LANDING_PAGE_URL =
            "https://bachirofsat.github.io/shashat-masjidi/"
        const val DOWNLOADER_CODE = "6549653"
        const val APP_VERSION_LABEL = "v1.6"
        const val APP_SIZE_LABEL = "16.3 MB"

        fun fromJson(jsonStr: String): MosqueSettings {
            val d = MosqueSettings()
            val obj = JSONObject(jsonStr)
            return MosqueSettings(
                mosqueName = obj.optString("mosqueName", d.mosqueName),
                mosqueAddress = obj.optString("mosqueAddress", d.mosqueAddress),
                mosqueCategory = obj.optString("mosqueCategory", d.mosqueCategory),
                wilayaCode = obj.optInt("wilayaCode", d.wilayaCode),
                wilayaName = obj.optString("wilayaName", d.wilayaName),
                communeName = obj.optString("communeName", d.communeName),
                latitude = obj.optDouble("latitude", d.latitude),
                longitude = obj.optDouble("longitude", d.longitude),
                useManualCoords = obj.optBoolean("useManualCoords", d.useManualCoords),

                fajrOffset = obj.optInt("fajrOffset", d.fajrOffset),
                sunriseOffset = obj.optInt("sunriseOffset", d.sunriseOffset),
                dhuhrOffset = obj.optInt("dhuhrOffset", d.dhuhrOffset),
                asrOffset = obj.optInt("asrOffset", d.asrOffset),
                maghribOffset = obj.optInt("maghribOffset", d.maghribOffset),
                ishaOffset = obj.optInt("ishaOffset", d.ishaOffset),

                fajrIqama = obj.optInt("fajrIqama", d.fajrIqama),
                dhuhrIqama = obj.optInt("dhuhrIqama", d.dhuhrIqama),
                asrIqama = obj.optInt("asrIqama", d.asrIqama),
                maghribIqama = obj.optInt("maghribIqama", d.maghribIqama),
                ishaIqama = obj.optInt("ishaIqama", d.ishaIqama),

                prayerSilenceMinutes = obj.optInt("prayerSilenceMinutes", d.prayerSilenceMinutes),
                hijriDayOffset = obj.optInt("hijriDayOffset", d.hijriDayOffset),
                useArabicIndicDigits = obj.optBoolean("useArabicIndicDigits", d.useArabicIndicDigits),

                zelligeStyle = runCatching { ZelligeStyle.valueOf(obj.optString("zelligeStyle", d.zelligeStyle.name)) }.getOrDefault(d.zelligeStyle),
                zelligeIntensity = obj.optDouble("zelligeIntensity", d.zelligeIntensity.toDouble()).toFloat().coerceIn(0f, 1f),
                backgroundPhoto = runCatching { BackgroundPhoto.valueOf(obj.optString("backgroundPhoto", d.backgroundPhoto.name)) }.getOrDefault(d.backgroundPhoto),
                photoDimming = obj.optDouble("photoDimming", d.photoDimming.toDouble()).toFloat().coerceIn(0.2f, 0.92f),

                showQrCode = obj.optBoolean("showQrCode", d.showQrCode),
                qrSize = runCatching { QrSize.valueOf(obj.optString("qrSize", d.qrSize.name)) }.getOrDefault(d.qrSize),
                qrPosition = runCatching { QrPosition.valueOf(obj.optString("qrPosition", d.qrPosition.name)) }.getOrDefault(d.qrPosition),

                adhanEnabled = obj.optBoolean("adhanEnabled", d.adhanEnabled),
                adhanVolume = obj.optDouble("adhanVolume", d.adhanVolume.toDouble()).toFloat().coerceIn(0f, 1f),
                preAdhanAlertEnabled = obj.optBoolean("preAdhanAlertEnabled", d.preAdhanAlertEnabled),
                iqamaAlertEnabled = obj.optBoolean("iqamaAlertEnabled", d.iqamaAlertEnabled),
                customAdhanRegularPath = obj.optString("customAdhanRegularPath", d.customAdhanRegularPath),
                customAdhanFajrPath = obj.optString("customAdhanFajrPath", d.customAdhanFajrPath),
                customFontPath = obj.optString("customFontPath", d.customFontPath),

                announcements = obj.optString("announcements", d.announcements),
                showAdhkar = obj.optBoolean("showAdhkar", d.showAdhkar),
                showHadith = obj.optBoolean("showHadith", d.showHadith),

                pinEnabled = true,
                pinCode = d.pinCode,
                autoStartOnBoot = obj.optBoolean("autoStartOnBoot", d.autoStartOnBoot),
                qrLoginEnabled = obj.optBoolean("qrLoginEnabled", d.qrLoginEnabled),
                qrExpiryMinutes = obj.optInt("qrExpiryMinutes", d.qrExpiryMinutes).let { if (it in listOf(2, 5, 10)) it else 5 },
                appDownloadUrl = obj.optString("appDownloadUrl", d.appDownloadUrl).let { raw ->
                    if (raw.isBlank() || raw.contains("1gfQ9JsxHEYtmzmF4Jlr2h0vbtDR7eU84")) DEFAULT_APK_DOWNLOAD_URL else raw
                },
                landingPageBaseUrl = obj.optString("landingPageBaseUrl", d.landingPageBaseUrl).ifBlank { DEFAULT_LANDING_PAGE_URL },
                autoCheckUpdates = obj.optBoolean("autoCheckUpdates", d.autoCheckUpdates),
                whatsappChannelUrl = obj.optString("whatsappChannelUrl", d.whatsappChannelUrl),
                imamWhatsappPhone = obj.optString("imamWhatsappPhone", d.imamWhatsappPhone),
                honorRollNames = obj.optString("honorRollNames", d.honorRollNames),
                mosqueQuizQuestion = obj.optString("mosqueQuizQuestion", d.mosqueQuizQuestion),
                mosqueQuizHint = obj.optString("mosqueQuizHint", d.mosqueQuizHint),
                ramadanModePreview = obj.optBoolean("ramadanModePreview", d.ramadanModePreview),
                taraweehImamName = obj.optString("taraweehImamName", d.taraweehImamName),
                taraweehWirdLabel = obj.optString("taraweehWirdLabel", d.taraweehWirdLabel),
                taraweehStartPage = obj.optInt("taraweehStartPage", d.taraweehStartPage).coerceIn(1, 604),
                zakatFitrAmountDzd = obj.optString("zakatFitrAmountDzd", d.zakatFitrAmountDzd),
                tahajjudTimeText = obj.optString("tahajjudTimeText", d.tahajjudTimeText),
                cloudSyncEnabled = obj.optBoolean("cloudSyncEnabled", d.cloudSyncEnabled),
                cloudSyncCode = obj.optString("cloudSyncCode", d.cloudSyncCode),
                cloudLastSyncedAt = obj.optLong("cloudLastSyncedAt", d.cloudLastSyncedAt),
                centralDirectorateSyncEnabled = obj.optBoolean("centralDirectorateSyncEnabled", d.centralDirectorateSyncEnabled),
                centralLastSyncedAt = obj.optLong("centralLastSyncedAt", d.centralLastSyncedAt),
                centralDirectorateName = obj.optString("centralDirectorateName", d.centralDirectorateName),
                centralOfficialAnnouncement = obj.optString("centralOfficialAnnouncement", d.centralOfficialAnnouncement),
                centralRamadanBanner = obj.optString("centralRamadanBanner", d.centralRamadanBanner)
            )
        }
    }
}

class SettingsRepository(private val context: Context) {
    private val prefs = context.getSharedPreferences("masjidi_prefs", Context.MODE_PRIVATE)

    fun load(): MosqueSettings {
        val raw = prefs.getString("settings_json", null) ?: return MosqueSettings()
        return runCatching { MosqueSettings.fromJson(raw) }.getOrDefault(MosqueSettings())
    }

    fun save(settings: MosqueSettings) {
        prefs.edit()
            .putString("settings_json", settings.toJson())
            .putBoolean("auto_start_boot", settings.autoStartOnBoot)
            .apply()
    }

    fun copyUriToInternalFile(uri: Uri, targetFileName: String): String? {
        return try {
            val dest = File(context.filesDir, targetFileName)
            context.contentResolver.openInputStream(uri)?.use { input ->
                dest.outputStream().use { output ->
                    input.copyTo(output)
                }
            }
            if (dest.exists() && dest.length() > 0) dest.absolutePath else null
        } catch (_: Exception) {
            null
        }
    }

    fun exportToUri(uri: Uri, settings: MosqueSettings): Boolean {
        return try {
            context.contentResolver.openOutputStream(uri)?.use { out ->
                out.write(settings.toJson().toByteArray(Charsets.UTF_8))
            }
            true
        } catch (_: Exception) {
            false
        }
    }

    fun importFromUri(uri: Uri): MosqueSettings? {
        return try {
            val text = context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
                ?: return null
            val parsed = MosqueSettings.fromJson(text)
            save(parsed)
            parsed
        } catch (_: Exception) {
            null
        }
    }
}

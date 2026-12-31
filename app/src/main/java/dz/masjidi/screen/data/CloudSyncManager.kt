package dz.masjidi.screen.data

import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.security.SecureRandom

data class CloudSyncResult(
    val updatedSettings: MosqueSettings?,
    val remoteUpdatedAt: Long,
    val statusText: String,
    val isConnected: Boolean
)

/**
 * Lightweight zero-Play-Services Firestore REST client for syncing Mosque TV Box settings
 * from the Imam's Phone (Google Sign-In Remote Control Portal at imam.html).
 *
 * - Works on 100% of Android TV Boxes (including AOSP boxes without Google Play Services)
 * - 100% offline-safe: if internet is unavailable, keeps last synced settings silently
 * - Reads ONLY public display config for this TV's exact paired mosqueId (zero PII)
 */
class CloudSyncManager {

    companion object {
        const val FIREBASE_PROJECT_ID = "level-habitat-pxnr0"
        const val FIRESTORE_DATABASE_ID = "shashat-masjidi-db"
        const val IMAM_PORTAL_BASE_URL = "https://bachirofsat.github.io/shashat-masjidi/imam.html"
        const val MINISTRY_ADMIN_PORTAL_URL = "https://bachirofsat.github.io/shashat-masjidi/ministry-admin.html"

        private val CODE_CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        private val rng = SecureRandom()

        fun generateMosqueSyncCode(): String {
            val sb = StringBuilder("MSJ-")
            repeat(6) {
                sb.append(CODE_CHARS[rng.nextInt(CODE_CHARS.length)])
            }
            return sb.toString()
        }

        fun buildImamPortalUrl(syncCode: String): String {
            val clean = syncCode.trim().uppercase()
            return if (clean.isNotBlank()) "$IMAM_PORTAL_BASE_URL?mosque=$clean" else IMAM_PORTAL_BASE_URL
        }
    }

    fun fetchRemoteSettings(
        current: MosqueSettings,
        lastAppliedUpdatedAt: Long
    ): CloudSyncResult {
        val code = current.cloudSyncCode.trim().uppercase()
        if (code.isBlank() || !code.matches(Regex("^MSJ-[A-Z0-9]{6,12}$"))) {
            return CloudSyncResult(null, lastAppliedUpdatedAt, "لم يتم تفعيل رمز الربط السحابي بعد", false)
        }

        return try {
            val endpoint =
                "https://firestore.googleapis.com/v1/projects/$FIREBASE_PROJECT_ID/databases/$FIRESTORE_DATABASE_ID/documents/mosques/$code"
            val conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                connectTimeout = 5000
                readTimeout = 6000
                requestMethod = "GET"
                setRequestProperty("Cache-Control", "no-cache")
            }
            val httpCode = conn.responseCode
            if (httpCode == HttpURLConnection.HTTP_NOT_FOUND) {
                conn.disconnect()
                return CloudSyncResult(
                    updatedSettings = null,
                    remoteUpdatedAt = lastAppliedUpdatedAt,
                    statusText = "في انتظار ربط الإمام من جواله بالرمز $code",
                    isConnected = true
                )
            }
            if (httpCode != HttpURLConnection.HTTP_OK) {
                conn.disconnect()
                return CloudSyncResult(
                    updatedSettings = null,
                    remoteUpdatedAt = lastAppliedUpdatedAt,
                    statusText = "تعذر الاتصال بالسحابة (HTTP $httpCode)",
                    isConnected = false
                )
            }

            val body = conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            conn.disconnect()

            val root = JSONObject(body)
            val fields = root.optJSONObject("fields") ?: return CloudSyncResult(
                null, lastAppliedUpdatedAt, "وثيقة المسجد فارغة", true
            )

            val remoteUpdatedAt = readLong(fields, "updatedAt", 0L)
            if (remoteUpdatedAt <= lastAppliedUpdatedAt) {
                return CloudSyncResult(
                    updatedSettings = null,
                    remoteUpdatedAt = lastAppliedUpdatedAt,
                    statusText = "متصل بالسحابة — الإعدادات محدثة",
                    isConnected = true
                )
            }

            val merged = current.copy(
                mosqueName = readString(fields, "mosqueName", current.mosqueName).ifBlank { current.mosqueName },
                mosqueAddress = readString(fields, "mosqueAddress", current.mosqueAddress),
                wilayaName = readString(fields, "wilayaName", current.wilayaName),
                communeName = readString(fields, "communeName", current.communeName),
                latitude = readDouble(fields, "latitude", current.latitude).coerceIn(-90.0, 90.0),
                longitude = readDouble(fields, "longitude", current.longitude).coerceIn(-180.0, 180.0),
                fajrOffset = readInt(fields, "fajrOffset", current.fajrOffset).coerceIn(-30, 30),
                sunriseOffset = readInt(fields, "sunriseOffset", current.sunriseOffset).coerceIn(-30, 30),
                dhuhrOffset = readInt(fields, "dhuhrOffset", current.dhuhrOffset).coerceIn(-30, 30),
                asrOffset = readInt(fields, "asrOffset", current.asrOffset).coerceIn(-30, 30),
                maghribOffset = readInt(fields, "maghribOffset", current.maghribOffset).coerceIn(-30, 30),
                ishaOffset = readInt(fields, "ishaOffset", current.ishaOffset).coerceIn(-30, 30),
                fajrIqama = readInt(fields, "fajrIqama", current.fajrIqama).coerceIn(1, 60),
                dhuhrIqama = readInt(fields, "dhuhrIqama", current.dhuhrIqama).coerceIn(1, 60),
                asrIqama = readInt(fields, "asrIqama", current.asrIqama).coerceIn(1, 60),
                maghribIqama = readInt(fields, "maghribIqama", current.maghribIqama).coerceIn(1, 60),
                ishaIqama = readInt(fields, "ishaIqama", current.ishaIqama).coerceIn(1, 60),
                prayerSilenceMinutes = readInt(fields, "prayerSilenceMinutes", current.prayerSilenceMinutes).coerceIn(1, 45),
                hijriDayOffset = readInt(fields, "hijriDayOffset", current.hijriDayOffset).coerceIn(-2, 2),
                announcements = readString(fields, "announcements", current.announcements),
                whatsappChannelUrl = readString(fields, "whatsappChannelUrl", current.whatsappChannelUrl),
                imamWhatsappPhone = readString(fields, "imamWhatsappPhone", current.imamWhatsappPhone),
                honorRollNames = readString(fields, "honorRollNames", current.honorRollNames),
                mosqueQuizQuestion = readString(fields, "mosqueQuizQuestion", current.mosqueQuizQuestion),
                mosqueQuizHint = readString(fields, "mosqueQuizHint", current.mosqueQuizHint),
                ramadanModePreview = readBoolean(fields, "ramadanModePreview", current.ramadanModePreview),
                taraweehImamName = readString(fields, "taraweehImamName", current.taraweehImamName),
                taraweehWirdLabel = readString(fields, "taraweehWirdLabel", current.taraweehWirdLabel),
                taraweehStartPage = readInt(fields, "taraweehStartPage", current.taraweehStartPage).coerceIn(1, 604),
                zakatFitrAmountDzd = readString(fields, "zakatFitrAmountDzd", current.zakatFitrAmountDzd),
                tahajjudTimeText = readString(fields, "tahajjudTimeText", current.tahajjudTimeText)
            )

            CloudSyncResult(
                updatedSettings = merged,
                remoteUpdatedAt = remoteUpdatedAt,
                statusText = "تمت مزامنة تحديثات جوال الإمام بنجاح",
                isConnected = true
            )
        } catch (_: Exception) {
            CloudSyncResult(
                updatedSettings = null,
                remoteUpdatedAt = lastAppliedUpdatedAt,
                statusText = "لا يوجد اتصال بالأنترنت — الشاشة تعمل أوفلاين بآخر إعدادات",
                isConnected = false
            )
        }
    }

    /**
     * Fetches official central directives from /directorates/{wilayaId} (and /directorates/00 National Ministry).
     * Works 100% without Google Play Services and stays completely silent when offline.
     */
    fun fetchCentralDirectorateFeed(
        current: MosqueSettings,
        lastAppliedCentralAt: Long
    ): CloudSyncResult {
        val wilayaId = String.format("%02d", current.wilayaCode.coerceIn(1, 58))
        val candidates = listOf(wilayaId, "00")
        var newestFields: JSONObject? = null
        var newestUpdatedAt = lastAppliedCentralAt
        var anyReachable = false

        for (docId in candidates) {
            try {
                val endpoint =
                    "https://firestore.googleapis.com/v1/projects/$FIREBASE_PROJECT_ID/databases/$FIRESTORE_DATABASE_ID/documents/directorates/$docId"
                val conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                    connectTimeout = 5000
                    readTimeout = 6000
                    requestMethod = "GET"
                    setRequestProperty("Cache-Control", "no-cache")
                }
                val code = conn.responseCode
                if (code == HttpURLConnection.HTTP_NOT_FOUND) {
                    conn.disconnect()
                    anyReachable = true
                    continue
                }
                if (code != HttpURLConnection.HTTP_OK) {
                    conn.disconnect()
                    continue
                }
                anyReachable = true
                val body = conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
                conn.disconnect()
                val fields = JSONObject(body).optJSONObject("fields") ?: continue
                val ts = readLong(fields, "updatedAt", 0L)
                if (ts > newestUpdatedAt) {
                    newestUpdatedAt = ts
                    newestFields = fields
                }
            } catch (_: Exception) {
                // Offline or timeout — ignore safely
            }
        }

        if (newestFields == null) {
            return CloudSyncResult(
                updatedSettings = null,
                remoteUpdatedAt = lastAppliedCentralAt,
                statusText = if (anyReachable) "متصل بالقاعدة المركزية — لا توجد بيانات رسمية جديدة" else "لا يوجد اتصال بالأنترنت حالياً",
                isConnected = anyReachable
            )
        }

        val officialZakat = readString(newestFields, "officialZakatFitrDzd", "")
        val applyHijri = readBoolean(newestFields, "applyHijriOffsetToMosques", false)
        val officialHijri = readInt(newestFields, "officialHijriOffset", current.hijriDayOffset).coerceIn(-2, 2)
        val dirName = readString(newestFields, "directorateName", "")
        val officialAnn = readString(newestFields, "officialAnnouncement", "")
        val ramadanBanner = readString(newestFields, "ramadanOfficialBanner", "")

        val merged = current.copy(
            centralLastSyncedAt = newestUpdatedAt,
            centralDirectorateName = dirName,
            centralOfficialAnnouncement = officialAnn,
            centralRamadanBanner = ramadanBanner,
            zakatFitrAmountDzd = if (officialZakat.isNotBlank()) officialZakat else current.zakatFitrAmountDzd,
            hijriDayOffset = if (applyHijri) officialHijri else current.hijriDayOffset
        )

        return CloudSyncResult(
            updatedSettings = merged,
            remoteUpdatedAt = newestUpdatedAt,
            statusText = "تمت مزامنة التوجيهات الرسمية من ${dirName.ifBlank { "القاعدة المركزية" }}",
            isConnected = true
        )
    }

    private fun readString(fields: JSONObject, key: String, fallback: String): String {
        val f = fields.optJSONObject(key) ?: return fallback
        return if (f.has("stringValue")) f.optString("stringValue", fallback) else fallback
    }

    private fun readInt(fields: JSONObject, key: String, fallback: Int): Int {
        val f = fields.optJSONObject(key) ?: return fallback
        return when {
            f.has("integerValue") -> f.optString("integerValue", "").toIntOrNull() ?: fallback
            f.has("doubleValue") -> f.optDouble("doubleValue", fallback.toDouble()).toInt()
            else -> fallback
        }
    }

    private fun readLong(fields: JSONObject, key: String, fallback: Long): Long {
        val f = fields.optJSONObject(key) ?: return fallback
        return when {
            f.has("integerValue") -> f.optString("integerValue", "").toLongOrNull() ?: fallback
            f.has("doubleValue") -> f.optDouble("doubleValue", fallback.toDouble()).toLong()
            else -> fallback
        }
    }

    private fun readDouble(fields: JSONObject, key: String, fallback: Double): Double {
        val f = fields.optJSONObject(key) ?: return fallback
        return when {
            f.has("doubleValue") -> f.optDouble("doubleValue", fallback)
            f.has("integerValue") -> f.optString("integerValue", "").toDoubleOrNull() ?: fallback
            else -> fallback
        }
    }

    private fun readBoolean(fields: JSONObject, key: String, fallback: Boolean): Boolean {
        val f = fields.optJSONObject(key) ?: return fallback
        return if (f.has("booleanValue")) f.optBoolean("booleanValue", fallback) else fallback
    }
}

package dz.masjidi.screen.data

import android.content.Context
import android.net.Uri
import org.json.JSONArray
import org.json.JSONObject
import java.security.MessageDigest
import java.security.SecureRandom
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class ImamLoginMethod(val arabicLabel: String) {
    TEMP_QR("QR مؤقت"),
    PRINTED_QR("QR مطبوع"),
    DIRECT_PIN("PIN مباشر")
}

data class ImamLoginRecord(
    val timestampMillis: Long,
    val formattedDateTime: String,
    val method: ImamLoginMethod
)

data class TempQrSession(
    val token: String,
    val expiresAtEpochSec: Long
) {
    fun buildDeepLink(): String = "masjidi://settings?token=$token&exp=$expiresAtEpochSec"
}

sealed class QrLinkValidationResult {
    data class Valid(val method: ImamLoginMethod) : QrLinkValidationResult()
    data class Rejected(val message: String) : QrLinkValidationResult()
}

/**
 * Local on-device security manager for Imam authentication:
 * - Always enforces 4-6 digit PIN (stored as SHA-256 hash locally on TV Box/Phone)
 * - Forces changing default PIN "1234" on first successful login
 * - Issues single-use temporary QR tokens with expiration (2 / 5 / 10 minutes)
 * - Issues revocable/regenerable permanent printable QR tokens
 * - Records last Imam login timestamp and method locally
 */
class ImamAuthManager(context: Context) {
    private val prefs = context.getSharedPreferences("masjidi_imam_auth", Context.MODE_PRIVATE)
    private val rng = SecureRandom()

    companion object {
        const val EXPIRED_OR_USED_ERROR = "انتهت صلاحية رمز الدخول، ولّد رمزا جديدا من الشاشة."
        private const val KEY_PIN_HASH = "pin_sha256"
        private const val KEY_PIN_MUST_CHANGE = "pin_must_change"
        private const val KEY_ACTIVE_TEMP_TOKEN = "active_temp_token"
        private const val KEY_ACTIVE_TEMP_EXP = "active_temp_exp"
        private const val KEY_USED_TOKENS = "used_tokens_json"
        private const val KEY_PERMANENT_TOKEN = "permanent_qr_token"
        private const val KEY_LOGIN_LOG = "login_log_json"
    }

    init {
        if (!prefs.contains(KEY_PIN_HASH)) {
            prefs.edit()
                .putString(KEY_PIN_HASH, hashPin("1234"))
                .putBoolean(KEY_PIN_MUST_CHANGE, true)
                .apply()
        }
        if (prefs.getString(KEY_PERMANENT_TOKEN, "").isNullOrBlank()) {
            regeneratePermanentQrToken()
        }
    }

    fun mustChangeDefaultPin(): Boolean = prefs.getBoolean(KEY_PIN_MUST_CHANGE, true)

    fun verifyPin(candidate: String): Boolean {
        val stored = prefs.getString(KEY_PIN_HASH, null) ?: hashPin("1234")
        return hashPin(candidate) == stored
    }

    fun updatePin(newPin: String): Boolean {
        if (newPin.length !in 4..6 || !newPin.all { it.isDigit() }) return false
        prefs.edit()
            .putString(KEY_PIN_HASH, hashPin(newPin))
            .putBoolean(KEY_PIN_MUST_CHANGE, newPin == "1234")
            .apply()
        return true
    }

    fun generateTempQrSession(expiryMinutes: Int): TempQrSession {
        val token = randomHexToken(16)
        val nowSec = System.currentTimeMillis() / 1000L
        val expSec = nowSec + expiryMinutes.coerceIn(1, 30) * 60L
        prefs.edit()
            .putString(KEY_ACTIVE_TEMP_TOKEN, token)
            .putLong(KEY_ACTIVE_TEMP_EXP, expSec)
            .apply()
        return TempQrSession(token = token, expiresAtEpochSec = expSec)
    }

    fun cancelActiveTempQrSession() {
        prefs.edit()
            .remove(KEY_ACTIVE_TEMP_TOKEN)
            .remove(KEY_ACTIVE_TEMP_EXP)
            .apply()
    }

    fun getPermanentQrToken(): String = prefs.getString(KEY_PERMANENT_TOKEN, "") ?: ""

    fun buildPermanentQrDeepLink(): String {
        val tok = getPermanentQrToken()
        return if (tok.isBlank()) "" else "masjidi://settings?ptoken=$tok"
    }

    fun regeneratePermanentQrToken(): String {
        val token = randomHexToken(20)
        prefs.edit().putString(KEY_PERMANENT_TOKEN, token).apply()
        return token
    }

    fun revokePermanentQrToken() {
        prefs.edit().putString(KEY_PERMANENT_TOKEN, "").apply()
    }

    /**
     * Validates a deep link URI:
     * - masjidi://settings?token=XXXX&exp=TIMESTAMP  (temporary, single-use, time-limited)
     * - masjidi://settings?ptoken=YYYY              (permanent printable, revocable)
     */
    fun validateDeepLink(uri: Uri, qrLoginEnabled: Boolean): QrLinkValidationResult {
        if (uri.scheme != "masjidi" || uri.host != "settings") {
            return QrLinkValidationResult.Rejected(EXPIRED_OR_USED_ERROR)
        }
        if (!qrLoginEnabled) {
            return QrLinkValidationResult.Rejected("الدخول عبر رمز QR معطّل حالياً في إعدادات المسجد.")
        }

        val pToken = uri.getQueryParameter("ptoken")
        if (!pToken.isNullOrBlank()) {
            val activePermanent = getPermanentQrToken()
            return if (activePermanent.isNotBlank() && pToken == activePermanent) {
                QrLinkValidationResult.Valid(ImamLoginMethod.PRINTED_QR)
            } else {
                QrLinkValidationResult.Rejected(EXPIRED_OR_USED_ERROR)
            }
        }

        val token = uri.getQueryParameter("token")
        val expParam = uri.getQueryParameter("exp")?.toLongOrNull()
        if (token.isNullOrBlank() || expParam == null) {
            return QrLinkValidationResult.Rejected(EXPIRED_OR_USED_ERROR)
        }

        val nowSec = System.currentTimeMillis() / 1000L
        val activeToken = prefs.getString(KEY_ACTIVE_TEMP_TOKEN, null)
        val activeExp = prefs.getLong(KEY_ACTIVE_TEMP_EXP, 0L)
        val usedTokens = loadUsedTokens()

        if (token in usedTokens ||
            activeToken == null ||
            token != activeToken ||
            nowSec > expParam ||
            nowSec > activeExp
        ) {
            return QrLinkValidationResult.Rejected(EXPIRED_OR_USED_ERROR)
        }

        // Single-use: consume immediately so a second scan is always rejected
        markTokenUsed(token)
        cancelActiveTempQrSession()
        return QrLinkValidationResult.Valid(ImamLoginMethod.TEMP_QR)
    }

    fun recordSuccessfulLogin(method: ImamLoginMethod) {
        val now = System.currentTimeMillis()
        val fmt = SimpleDateFormat("yyyy-MM-dd  HH:mm:ss", Locale.US).format(Date(now))
        val arr = try {
            JSONArray(prefs.getString(KEY_LOGIN_LOG, "[]") ?: "[]")
        } catch (_: Exception) {
            JSONArray()
        }
        val entry = JSONObject().apply {
            put("ts", now)
            put("fmt", fmt)
            put("method", method.name)
        }
        val updated = JSONArray()
        updated.put(entry)
        for (i in 0 until minOf(arr.length(), 9)) {
            updated.put(arr.get(i))
        }
        prefs.edit().putString(KEY_LOGIN_LOG, updated.toString()).apply()
    }

    fun getLastLogin(): ImamLoginRecord? = getRecentLogins().firstOrNull()

    fun getRecentLogins(): List<ImamLoginRecord> {
        val arr = try {
            JSONArray(prefs.getString(KEY_LOGIN_LOG, "[]") ?: "[]")
        } catch (_: Exception) {
            return emptyList()
        }
        val list = mutableListOf<ImamLoginRecord>()
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            val ts = obj.optLong("ts", 0L)
            val fmt = obj.optString("fmt", "")
            val method = runCatching { ImamLoginMethod.valueOf(obj.optString("method", "DIRECT_PIN")) }
                .getOrDefault(ImamLoginMethod.DIRECT_PIN)
            list.add(ImamLoginRecord(ts, fmt, method))
        }
        return list
    }

    private fun loadUsedTokens(): Set<String> {
        val arr = try {
            JSONArray(prefs.getString(KEY_USED_TOKENS, "[]") ?: "[]")
        } catch (_: Exception) {
            return emptySet()
        }
        val set = mutableSetOf<String>()
        for (i in 0 until arr.length()) {
            set.add(arr.optString(i))
        }
        return set
    }

    private fun markTokenUsed(token: String) {
        val current = loadUsedTokens().toMutableList()
        current.add(0, token)
        val trimmed = current.take(50)
        val arr = JSONArray()
        trimmed.forEach { arr.put(it) }
        prefs.edit().putString(KEY_USED_TOKENS, arr.toString()).apply()
    }

    private fun randomHexToken(bytesLen: Int): String {
        val bytes = ByteArray(bytesLen)
        rng.nextBytes(bytes)
        return bytes.joinToString("") { "%02X".format(it) }
    }

    private fun hashPin(pin: String): String {
        val md = MessageDigest.getInstance("SHA-256")
        val digest = md.digest("masjidi_dz_salt::$pin".toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }
}

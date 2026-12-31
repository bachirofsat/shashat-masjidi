package dz.masjidi.screen.data

import android.content.Context
import android.net.Uri
import dz.masjidi.screen.calc.PrayerType
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class HamayimProgress(
    val todayKey: String,
    val todayPrayers: Set<PrayerType>,
    val totalMosquePrayers: Int,
    val fajrStreakDays: Int,
    val bestFajrStreakDays: Int,
    val selectedTrackId: String,
    val trackCompletedUnits: Int,
    val quizScore: Int,
    val quizAnsweredIds: Set<Int>
) {
    val badges: List<String>
        get() = buildList {
            if (totalMosquePrayers >= 1) add("🌱 بداية مباركة")
            if (todayPrayers.size == 5) add("⭐ الصلوات الخمس اليوم")
            if (bestFajrStreakDays >= 7) add("🌅 فارس الفجر (7 أيام)")
            if (bestFajrStreakDays >= 21) add("🕊️ حمامة المسجد (21 يوماً)")
            if (bestFajrStreakDays >= 40) add("👑 أربعينية التكبيرة (40 يوماً)")
            if (quizScore >= 5) add("📚 متألق المسابقة")
        }
}

class HamayimRepository(context: Context) {

    private val prefs = context.getSharedPreferences("hamayim_masjid_prefs", Context.MODE_PRIVATE)

    private fun todayKey(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    private fun yesterdayKey(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(System.currentTimeMillis() - 86_400_000L))

    fun load(): HamayimProgress {
        val today = todayKey()
        val savedDay = prefs.getString("last_day_key", "") ?: ""
        val todaySet = if (savedDay == today) {
            (prefs.getStringSet("today_prayers", emptySet()) ?: emptySet())
                .mapNotNull { runCatching { PrayerType.valueOf(it) }.getOrNull() }
                .toSet()
        } else {
            emptySet()
        }
        val trackId = prefs.getString("selected_track_id", "juz_amma") ?: "juz_amma"
        val answered = (prefs.getStringSet("quiz_answered_ids", emptySet()) ?: emptySet())
            .mapNotNull { it.toIntOrNull() }
            .toSet()

        return HamayimProgress(
            todayKey = today,
            todayPrayers = todaySet,
            totalMosquePrayers = prefs.getInt("total_mosque_prayers", 0),
            fajrStreakDays = prefs.getInt("fajr_streak_days", 0),
            bestFajrStreakDays = prefs.getInt("best_fajr_streak_days", 0),
            selectedTrackId = trackId,
            trackCompletedUnits = prefs.getInt("track_units_$trackId", 0),
            quizScore = prefs.getInt("quiz_score", 0),
            quizAnsweredIds = answered
        )
    }

    fun toggleTodayPrayer(prayer: PrayerType): HamayimProgress {
        if (!prayer.hasAdhan) return load()
        val current = load()
        val today = current.todayKey
        val mutable = current.todayPrayers.toMutableSet()
        var total = current.totalMosquePrayers
        var fajrStreak = current.fajrStreakDays
        var bestFajr = current.bestFajrStreakDays

        if (mutable.contains(prayer)) {
            mutable.remove(prayer)
            total = (total - 1).coerceAtLeast(0)
        } else {
            mutable.add(prayer)
            total += 1
            if (prayer == PrayerType.FAJR) {
                val lastFajrDay = prefs.getString("last_fajr_day", "") ?: ""
                if (lastFajrDay != today) {
                    fajrStreak = if (lastFajrDay == yesterdayKey()) fajrStreak + 1 else 1
                    if (fajrStreak > bestFajr) bestFajr = fajrStreak
                    prefs.edit().putString("last_fajr_day", today).apply()
                }
            }
        }

        prefs.edit()
            .putString("last_day_key", today)
            .putStringSet("today_prayers", mutable.map { it.name }.toSet())
            .putInt("total_mosque_prayers", total)
            .putInt("fajr_streak_days", fajrStreak)
            .putInt("best_fajr_streak_days", bestFajr)
            .apply()

        return load()
    }

    fun selectTrack(trackId: String): HamayimProgress {
        prefs.edit().putString("selected_track_id", trackId).apply()
        return load()
    }

    fun adjustTrackUnits(trackId: String, delta: Int, maxUnits: Int): HamayimProgress {
        val current = prefs.getInt("track_units_$trackId", 0)
        val updated = (current + delta).coerceIn(0, maxUnits)
        prefs.edit().putInt("track_units_$trackId", updated).apply()
        return load()
    }

    fun recordQuizAnswer(questionId: Int, isCorrect: Boolean): HamayimProgress {
        val current = load()
        if (questionId in current.quizAnsweredIds) return current
        val updatedIds = current.quizAnsweredIds + questionId
        val updatedScore = current.quizScore + if (isCorrect) 1 else 0
        prefs.edit()
            .putStringSet("quiz_answered_ids", updatedIds.map { it.toString() }.toSet())
            .putInt("quiz_score", updatedScore)
            .apply()
        return load()
    }

    fun resetQuiz(): HamayimProgress {
        prefs.edit()
            .remove("quiz_answered_ids")
            .putInt("quiz_score", 0)
            .apply()
        return load()
    }

    companion object {
        /**
         * Normalizes an Algerian or international phone number for wa.me links.
         * Example: "0696380965" -> "213696380965"
         */
        fun normalizePhoneForWhatsApp(raw: String): String {
            val digits = raw.filter { it.isDigit() }
            if (digits.isBlank()) return ""
            return when {
                digits.startsWith("00") -> digits.drop(2)
                digits.startsWith("0") && digits.length == 10 -> "213${digits.drop(1)}"
                else -> digits
            }
        }

        fun buildWhatsAppChatUrl(phone: String, message: String): String {
            val normalized = normalizePhoneForWhatsApp(phone)
            val encoded = Uri.encode(message)
            return if (normalized.isNotBlank()) {
                "https://wa.me/$normalized?text=$encoded"
            } else {
                "https://wa.me/?text=$encoded"
            }
        }
    }
}

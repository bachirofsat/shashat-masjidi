package dz.masjidi.screen.data

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.util.JsonReader
import android.util.JsonToken
import org.json.JSONArray
import java.io.InputStreamReader
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class QuranRiwaya(val code: String, val arabicLabel: String) {
    WARSH("WARSH", "ورش عن نافع (الجزائر)"),
    HAFS("HAFS", "حفص عن عاصم")
}

data class QuranSurahInfo(
    val number: Int,
    val nameAr: String,
    val ayahCount: Int,
    val startPage: Int,
    val isMakki: Boolean
) {
    val revelationLabel: String get() = if (isMakki) "مكية" else "مدنية"
}

data class QuranAyah(
    val id: Int,
    val suraNo: Int,
    val suraNameAr: String,
    val ayaNo: Int,
    val page: Int,
    val jozz: Int,
    val hizb: Int,
    val ayaText: String
)

data class QuranReaderPrefs(
    val riwaya: QuranRiwaya = QuranRiwaya.WARSH,
    val lastPage: Int = 1,
    val fontSizeSp: Int = 28,
    val paperMode: Boolean = true,
    val bookmarks: Set<Int> = emptySet(),
    val dailyTargetPages: Int = 20, // 20 pages/day = 30-day Khatma
    val todayDateKey: String = "",
    val todayPagesRead: Int = 0,
    val khatmaPagesCount: Int = 0,
    val completedKhatmas: Int = 0
)

/**
 * Offline SQLite database holding authentic KFGQPC Quran texts:
 * - Warsh 'an Nafi' (6,214 ayahs, 604 pages) — default for Algeria
 * - Hafs 'an 'Asim (6,236 ayahs, 604 pages)
 * Imported once via streaming JsonReader on first use; never loads full Quran into RAM.
 */
class QuranDatabaseHelper(private val context: Context) :
    SQLiteOpenHelper(context, DB_NAME, null, DB_VERSION) {

    private val prefs = context.getSharedPreferences("masjidi_quran_prefs", Context.MODE_PRIVATE)

    companion object {
        private const val DB_NAME = "quran_mushaf.db"
        private const val DB_VERSION = 1

        // Standard Medinan Surah numbers (28 Surahs); remaining 86 are Meccan
        private val MADANI_SURAHS = setOf(
            2, 3, 4, 5, 8, 9, 13, 22, 24, 33, 47, 48, 49, 55,
            57, 58, 59, 60, 61, 62, 63, 64, 65, 66, 76, 98, 99, 110
        )

        private val DIACRITICS_REGEX = Regex("[\\u0610-\\u061A\\u064B-\\u065F\\u0670\\u06D6-\\u06ED\\u0640]")

        fun normalizeForSearch(input: String): String {
            return DIACRITICS_REGEX.replace(input, "")
                .replace('أ', 'ا')
                .replace('إ', 'ا')
                .replace('آ', 'ا')
                .replace('ٱ', 'ا')
                .replace('ى', 'ي')
                .replace('ة', 'ه')
                .replace('\u00A0', ' ')
                .trim()
        }

        fun hizbForPage(page: Int, jozz: Int): Int {
            val approx = ((page - 1) * 60 / 604) + 1
            val minForJuz = (jozz - 1) * 2 + 1
            val maxForJuz = jozz * 2
            return approx.coerceIn(minForJuz, maxForJuz)
        }
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE ayahs (
                uid INTEGER PRIMARY KEY AUTOINCREMENT,
                riwaya TEXT NOT NULL,
                sura_no INTEGER NOT NULL,
                aya_no INTEGER NOT NULL,
                page INTEGER NOT NULL,
                jozz INTEGER NOT NULL,
                hizb INTEGER NOT NULL,
                sura_name_ar TEXT NOT NULL,
                aya_text TEXT NOT NULL,
                search_text TEXT NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL("CREATE INDEX idx_ayahs_riwaya_page ON ayahs(riwaya, page, sura_no, aya_no)")
        db.execSQL("CREATE INDEX idx_ayahs_riwaya_sura ON ayahs(riwaya, sura_no, aya_no)")
        db.execSQL("CREATE INDEX idx_ayahs_riwaya_juz ON ayahs(riwaya, jozz, page)")
        db.execSQL("CREATE INDEX idx_ayahs_riwaya_hizb ON ayahs(riwaya, hizb, page)")

        db.execSQL(
            """
            CREATE TABLE surahs (
                riwaya TEXT NOT NULL,
                sura_no INTEGER NOT NULL,
                sura_name_ar TEXT NOT NULL,
                ayah_count INTEGER NOT NULL,
                start_page INTEGER NOT NULL,
                is_makki INTEGER NOT NULL,
                PRIMARY KEY (riwaya, sura_no)
            )
            """.trimIndent()
        )

        db.execSQL("CREATE TABLE quran_meta (key TEXT PRIMARY KEY, val INTEGER NOT NULL)")
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS ayahs")
        db.execSQL("DROP TABLE IF EXISTS surahs")
        db.execSQL("DROP TABLE IF EXISTS quran_meta")
        onCreate(db)
    }

    fun isImported(riwaya: QuranRiwaya): Boolean {
        val db = readableDatabase
        db.rawQuery("SELECT val FROM quran_meta WHERE key = ?", arrayOf("done_${riwaya.code}")).use { c ->
            return c.moveToFirst() && c.getInt(0) == 1
        }
    }

    @Synchronized
    fun ensureImported(riwaya: QuranRiwaya) {
        if (isImported(riwaya)) return
        val assetName = if (riwaya == QuranRiwaya.WARSH) "quran_warsh.json" else "quran_hafs.json"
        val db = writableDatabase
        db.beginTransaction()
        try {
            db.delete("ayahs", "riwaya = ?", arrayOf(riwaya.code))
            db.delete("surahs", "riwaya = ?", arrayOf(riwaya.code))

            val insertAyah = db.compileStatement(
                """
                INSERT INTO ayahs(riwaya, sura_no, aya_no, page, jozz, hizb, sura_name_ar, aya_text, search_text)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                """.trimIndent()
            )

            // Track Surah stats during streaming import
            val surahNames = HashMap<Int, String>(120)
            val surahCounts = HashMap<Int, Int>(120)
            val surahStartPage = HashMap<Int, Int>(120)

            context.assets.open(assetName).use { stream ->
                JsonReader(InputStreamReader(stream, Charsets.UTF_8)).use { reader ->
                    reader.beginArray()
                    while (reader.hasNext()) {
                        var suraNo = 0
                        var ayaNo = 0
                        var page = 1
                        var jozz = 1
                        var suraNameAr = ""
                        var ayaText = ""
                        var emlaey = ""

                        reader.beginObject()
                        while (reader.hasNext()) {
                            val key = reader.nextName()
                            when (key) {
                                "sura_no", "sora" -> suraNo = readIntFlexible(reader)
                                "aya_no" -> ayaNo = readIntFlexible(reader)
                                "jozz" -> jozz = readIntFlexible(reader).coerceIn(1, 30)
                                "page" -> page = readPageFlexible(reader).coerceIn(1, 604)
                                "sura_name_ar", "sora_name_ar" -> suraNameAr = readStringFlexible(reader).trim()
                                "aya_text" -> ayaText = readStringFlexible(reader)
                                "aya_text_emlaey" -> emlaey = readStringFlexible(reader)
                                else -> reader.skipValue()
                            }
                        }
                        reader.endObject()

                        if (suraNo in 1..114 && ayaText.isNotEmpty()) {
                            val hizb = hizbForPage(page, jozz)
                            val searchText = normalizeForSearch(emlaey.ifBlank { ayaText })

                            insertAyah.clearBindings()
                            insertAyah.bindString(1, riwaya.code)
                            insertAyah.bindLong(2, suraNo.toLong())
                            insertAyah.bindLong(3, ayaNo.toLong())
                            insertAyah.bindLong(4, page.toLong())
                            insertAyah.bindLong(5, jozz.toLong())
                            insertAyah.bindLong(6, hizb.toLong())
                            insertAyah.bindString(7, suraNameAr)
                            insertAyah.bindString(8, ayaText)
                            insertAyah.bindString(9, searchText)
                            insertAyah.executeInsert()

                            if (!surahNames.containsKey(suraNo)) {
                                surahNames[suraNo] = suraNameAr
                                surahStartPage[suraNo] = page
                            }
                            surahCounts[suraNo] = (surahCounts[suraNo] ?: 0) + 1
                        }
                    }
                    reader.endArray()
                }
            }

            val insertSurah = db.compileStatement(
                """
                INSERT OR REPLACE INTO surahs(riwaya, sura_no, sura_name_ar, ayah_count, start_page, is_makki)
                VALUES (?, ?, ?, ?, ?, ?)
                """.trimIndent()
            )
            for (s in 1..114) {
                insertSurah.clearBindings()
                insertSurah.bindString(1, riwaya.code)
                insertSurah.bindLong(2, s.toLong())
                insertSurah.bindString(3, surahNames[s] ?: "سورة $s")
                insertSurah.bindLong(4, (surahCounts[s] ?: 0).toLong())
                insertSurah.bindLong(5, (surahStartPage[s] ?: 1).toLong())
                insertSurah.bindLong(6, if (s in MADANI_SURAHS) 0L else 1L)
                insertSurah.executeInsert()
            }

            db.execSQL("INSERT OR REPLACE INTO quran_meta(key, val) VALUES (?, 1)", arrayOf("done_${riwaya.code}"))
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    private fun readIntFlexible(reader: JsonReader): Int {
        return when (reader.peek()) {
            JsonToken.NUMBER -> reader.nextInt()
            JsonToken.STRING -> reader.nextString().trim().toIntOrNull() ?: 0
            else -> { reader.skipValue(); 0 }
        }
    }

    private fun readPageFlexible(reader: JsonReader): Int {
        return when (reader.peek()) {
            JsonToken.NUMBER -> reader.nextInt()
            JsonToken.STRING -> reader.nextString().trim().substringBefore("-").toIntOrNull() ?: 1
            else -> { reader.skipValue(); 1 }
        }
    }

    private fun readStringFlexible(reader: JsonReader): String {
        return when (reader.peek()) {
            JsonToken.STRING -> reader.nextString()
            JsonToken.NUMBER -> reader.nextString()
            else -> { reader.skipValue(); "" }
        }
    }

    fun getSurahs(riwaya: QuranRiwaya): List<QuranSurahInfo> {
        val db = readableDatabase
        val list = mutableListOf<QuranSurahInfo>()
        db.rawQuery(
            "SELECT sura_no, sura_name_ar, ayah_count, start_page, is_makki FROM surahs WHERE riwaya = ? ORDER BY sura_no ASC",
            arrayOf(riwaya.code)
        ).use { c ->
            while (c.moveToNext()) {
                list.add(
                    QuranSurahInfo(
                        number = c.getInt(0),
                        nameAr = c.getString(1),
                        ayahCount = c.getInt(2),
                        startPage = c.getInt(3),
                        isMakki = c.getInt(4) == 1
                    )
                )
            }
        }
        return list
    }

    fun getPageAyahs(riwaya: QuranRiwaya, page: Int): List<QuranAyah> {
        val db = readableDatabase
        val list = mutableListOf<QuranAyah>()
        db.rawQuery(
            """
            SELECT uid, sura_no, sura_name_ar, aya_no, page, jozz, hizb, aya_text
            FROM ayahs
            WHERE riwaya = ? AND page = ?
            ORDER BY sura_no ASC, aya_no ASC
            """.trimIndent(),
            arrayOf(riwaya.code, page.coerceIn(1, 604).toString())
        ).use { c ->
            while (c.moveToNext()) {
                list.add(
                    QuranAyah(
                        id = c.getInt(0),
                        suraNo = c.getInt(1),
                        suraNameAr = c.getString(2),
                        ayaNo = c.getInt(3),
                        page = c.getInt(4),
                        jozz = c.getInt(5),
                        hizb = c.getInt(6),
                        ayaText = c.getString(7)
                    )
                )
            }
        }
        return list
    }

    fun getStartPageForJuz(riwaya: QuranRiwaya, jozz: Int): Int {
        val db = readableDatabase
        db.rawQuery(
            "SELECT MIN(page) FROM ayahs WHERE riwaya = ? AND jozz = ?",
            arrayOf(riwaya.code, jozz.coerceIn(1, 30).toString())
        ).use { c ->
            return if (c.moveToFirst() && !c.isNull(0)) c.getInt(0) else 1
        }
    }

    fun getStartPageForHizb(riwaya: QuranRiwaya, hizb: Int): Int {
        val db = readableDatabase
        db.rawQuery(
            "SELECT MIN(page) FROM ayahs WHERE riwaya = ? AND hizb = ?",
            arrayOf(riwaya.code, hizb.coerceIn(1, 60).toString())
        ).use { c ->
            return if (c.moveToFirst() && !c.isNull(0)) c.getInt(0) else ((hizb - 1) * 10 + 1).coerceIn(1, 604)
        }
    }

    fun searchAyahs(riwaya: QuranRiwaya, query: String, limit: Int = 60): List<QuranAyah> {
        val norm = normalizeForSearch(query)
        if (norm.length < 2) return emptyList()
        val db = readableDatabase
        val list = mutableListOf<QuranAyah>()
        db.rawQuery(
            """
            SELECT uid, sura_no, sura_name_ar, aya_no, page, jozz, hizb, aya_text
            FROM ayahs
            WHERE riwaya = ? AND search_text LIKE ?
            ORDER BY sura_no ASC, aya_no ASC
            LIMIT $limit
            """.trimIndent(),
            arrayOf(riwaya.code, "%$norm%")
        ).use { c ->
            while (c.moveToNext()) {
                list.add(
                    QuranAyah(
                        id = c.getInt(0),
                        suraNo = c.getInt(1),
                        suraNameAr = c.getString(2),
                        ayaNo = c.getInt(3),
                        page = c.getInt(4),
                        jozz = c.getInt(5),
                        hizb = c.getInt(6),
                        ayaText = c.getString(7)
                    )
                )
            }
        }
        return list
    }

    // --- Reading preferences, bookmarks, auto-resume, daily Wird & Khatma tracker ---

    fun loadPrefs(): QuranReaderPrefs {
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        val savedDate = prefs.getString("today_date", today) ?: today
        val todayRead = if (savedDate == today) prefs.getInt("today_pages", 0) else 0

        val bSet = mutableSetOf<Int>()
        val bJson = prefs.getString("bookmarks_json", "[]") ?: "[]"
        runCatching {
            val arr = JSONArray(bJson)
            for (i in 0 until arr.length()) bSet.add(arr.getInt(i))
        }

        val riwaya = runCatching {
            QuranRiwaya.valueOf(prefs.getString("riwaya", QuranRiwaya.WARSH.name) ?: QuranRiwaya.WARSH.name)
        }.getOrDefault(QuranRiwaya.WARSH)

        return QuranReaderPrefs(
            riwaya = riwaya,
            lastPage = prefs.getInt("last_page", 1).coerceIn(1, 604),
            fontSizeSp = prefs.getInt("font_size", 28).coerceIn(20, 46),
            paperMode = prefs.getBoolean("paper_mode", true),
            bookmarks = bSet,
            dailyTargetPages = prefs.getInt("daily_target", 20).coerceIn(4, 60),
            todayDateKey = today,
            todayPagesRead = todayRead,
            khatmaPagesCount = prefs.getInt("khatma_pages", 0).coerceIn(0, 604),
            completedKhatmas = prefs.getInt("completed_khatmas", 0)
        )
    }

    fun savePrefs(p: QuranReaderPrefs) {
        val arr = JSONArray()
        p.bookmarks.sorted().forEach { arr.put(it) }
        prefs.edit()
            .putString("riwaya", p.riwaya.name)
            .putInt("last_page", p.lastPage.coerceIn(1, 604))
            .putInt("font_size", p.fontSizeSp.coerceIn(20, 46))
            .putBoolean("paper_mode", p.paperMode)
            .putString("bookmarks_json", arr.toString())
            .putInt("daily_target", p.dailyTargetPages)
            .putString("today_date", p.todayDateKey)
            .putInt("today_pages", p.todayPagesRead)
            .putInt("khatma_pages", p.khatmaPagesCount)
            .putInt("completed_khatmas", p.completedKhatmas)
            .apply()
    }
}

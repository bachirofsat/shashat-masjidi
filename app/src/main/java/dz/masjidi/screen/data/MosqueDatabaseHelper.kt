package dz.masjidi.screen.data

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.util.JsonReader
import android.util.JsonToken
import java.io.InputStreamReader
import kotlin.math.*

data class MosqueRecord(
    val id: Long,
    val displayName: String,
    val nameAr: String,
    val nameFr: String,
    val addrCity: String,
    val addrStreet: String,
    val wilayaCode: Int,
    val wilayaName: String,
    val communeName: String,
    val latitude: Double,
    val longitude: Double,
    val distanceKm: Double? = null
)

data class MosqueImportStats(
    val insertedCount: Int = 0,
    val unnamedCount: Int = 0,
    val duplicateCount: Int = 0,
    val outsideBoundsCount: Int = 0
)

/**
 * Offline SQLite database of Algerian mosques imported once from assets/algeria_mosques.geojson
 * using streaming JsonReader so it never loads the full dataset into memory on app startup.
 */
class MosqueDatabaseHelper(private val context: Context) :
    SQLiteOpenHelper(context, DB_NAME, null, DB_VERSION) {

    companion object {
        private const val DB_NAME = "algeria_mosques.db"
        private const val DB_VERSION = 1
        private const val ASSET_GEOJSON = "algeria_mosques.geojson"
        const val UNNAMED_MOSQUE = "مسجد بدون اسم"

        // Algeria geographic bounding box
        private const val MIN_LAT = 18.95
        private const val MAX_LAT = 37.15
        private const val MIN_LNG = -8.68
        private const val MAX_LNG = 12.00

        fun haversineKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
            val r = 6371.0
            val dLat = Math.toRadians(lat2 - lat1)
            val dLon = Math.toRadians(lon2 - lon1)
            val a = sin(dLat / 2).pow(2) +
                cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) * sin(dLon / 2).pow(2)
            return r * 2.0 * atan2(sqrt(a), sqrt(1.0 - a))
        }
    }

    // Pre-flattened list of communes for fast nearest-commune lookup during one-time import
    private data class FlatCommune(
        val wilayaCode: Int,
        val wilayaName: String,
        val communeName: String,
        val lat: Double,
        val lng: Double
    )

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE mosques (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                display_name TEXT NOT NULL,
                name_ar TEXT NOT NULL DEFAULT '',
                name_fr TEXT NOT NULL DEFAULT '',
                addr_city TEXT NOT NULL DEFAULT '',
                addr_street TEXT NOT NULL DEFAULT '',
                wilaya_code INTEGER NOT NULL,
                wilaya_name TEXT NOT NULL,
                commune_name TEXT NOT NULL,
                latitude REAL NOT NULL,
                longitude REAL NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL("CREATE INDEX idx_mosques_wilaya_commune ON mosques(wilaya_code, commune_name)")
        db.execSQL("CREATE INDEX idx_mosques_name ON mosques(display_name)")

        db.execSQL(
            """
            CREATE TABLE import_meta (
                key TEXT PRIMARY KEY,
                val INTEGER NOT NULL
            )
            """.trimIndent()
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS mosques")
        db.execSQL("DROP TABLE IF EXISTS import_meta")
        onCreate(db)
    }

    fun isPopulated(): Boolean {
        val db = readableDatabase
        db.rawQuery("SELECT val FROM import_meta WHERE key = 'done'", null).use { c ->
            return c.moveToFirst() && c.getInt(0) == 1
        }
    }

    fun getImportStats(): MosqueImportStats {
        val db = readableDatabase
        val map = mutableMapOf<String, Int>()
        db.rawQuery("SELECT key, val FROM import_meta", null).use { c ->
            while (c.moveToNext()) {
                map[c.getString(0)] = c.getInt(1)
            }
        }
        return MosqueImportStats(
            insertedCount = map["inserted"] ?: 0,
            unnamedCount = map["unnamed"] ?: 0,
            duplicateCount = map["duplicates"] ?: 0,
            outsideBoundsCount = map["outside"] ?: 0
        )
    }

    /**
     * Imports assets/algeria_mosques.geojson into SQLite once on first run using streaming JsonReader.
     * Safe to call multiple times; immediately returns if already imported.
     */
    @Synchronized
    fun ensureImported(): MosqueImportStats {
        if (isPopulated()) return getImportStats()

        val flatCommunes = buildList {
            AlgeriaCommunes.wilayas.forEach { w ->
                w.communes.forEach { c ->
                    add(FlatCommune(w.code, w.name, c.name, c.latitude, c.longitude))
                }
            }
        }

        val seenCoords = HashSet<Long>(10000)
        var inserted = 0
        var unnamed = 0
        var duplicates = 0
        var outside = 0

        val db = writableDatabase
        db.beginTransaction()
        try {
            db.delete("mosques", null, null)
            val insertStmt = db.compileStatement(
                """
                INSERT INTO mosques(
                    display_name, name_ar, name_fr, addr_city, addr_street,
                    wilaya_code, wilaya_name, commune_name, latitude, longitude
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """.trimIndent()
            )

            context.assets.open(ASSET_GEOJSON).use { stream ->
                JsonReader(InputStreamReader(stream, Charsets.UTF_8)).use { reader ->
                    reader.beginObject()
                    while (reader.hasNext()) {
                        val rootKey = reader.nextName()
                        if (rootKey == "features" && reader.peek() == JsonToken.BEGIN_ARRAY) {
                            reader.beginArray()
                            while (reader.hasNext()) {
                                val parsed = readFeature(reader)
                                if (parsed == null) continue
                                val lat = parsed.lat
                                val lng = parsed.lng

                                // 1. Filter to Algeria geographic boundaries
                                if (lat < MIN_LAT || lat > MAX_LAT || lng < MIN_LNG || lng > MAX_LNG) {
                                    outside++
                                    continue
                                }

                                // 2. Deduplicate identical coordinates (5 decimal places ~1.1m)
                                val latKey = (lat * 100000.0).roundToLong()
                                val lngKey = (lng * 100000.0).roundToLong()
                                val packedKey = (latKey shl 32) xor (lngKey and 0xFFFFFFFFL)
                                if (!seenCoords.add(packedKey)) {
                                    duplicates++
                                    continue
                                }

                                // 3. Resolve name (prefer name:ar -> name -> name:fr -> "مسجد بدون اسم")
                                val resolvedName = when {
                                    parsed.nameAr.isNotBlank() -> parsed.nameAr
                                    parsed.name.isNotBlank() -> parsed.name
                                    parsed.nameFr.isNotBlank() -> parsed.nameFr
                                    else -> {
                                        unnamed++
                                        UNNAMED_MOSQUE
                                    }
                                }

                                // 4. Derive Wilaya & Commune from coordinates using built-in Algeria communes table
                                val nearest = findNearestCommune(lat, lng, flatCommunes)

                                insertStmt.clearBindings()
                                insertStmt.bindString(1, resolvedName)
                                insertStmt.bindString(2, parsed.nameAr)
                                insertStmt.bindString(3, parsed.nameFr)
                                insertStmt.bindString(4, parsed.addrCity)
                                insertStmt.bindString(5, parsed.addrStreet)
                                insertStmt.bindLong(6, nearest.wilayaCode.toLong())
                                insertStmt.bindString(7, nearest.wilayaName)
                                insertStmt.bindString(8, nearest.communeName)
                                insertStmt.bindDouble(9, lat)
                                insertStmt.bindDouble(10, lng)
                                insertStmt.executeInsert()
                                inserted++
                            }
                            reader.endArray()
                        } else {
                            reader.skipValue()
                        }
                    }
                    reader.endObject()
                }
            }

            fun saveMeta(k: String, v: Int) {
                db.execSQL("INSERT OR REPLACE INTO import_meta(key, val) VALUES (?, ?)", arrayOf<Any>(k, v))
            }
            saveMeta("inserted", inserted)
            saveMeta("unnamed", unnamed)
            saveMeta("duplicates", duplicates)
            saveMeta("outside", outside)
            saveMeta("done", 1)

            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }

        return MosqueImportStats(inserted, unnamed, duplicates, outside)
    }

    private data class RawFeature(
        val name: String,
        val nameAr: String,
        val nameFr: String,
        val addrCity: String,
        val addrStreet: String,
        val lat: Double,
        val lng: Double
    )

    private fun readFeature(reader: JsonReader): RawFeature? {
        if (reader.peek() != JsonToken.BEGIN_OBJECT) {
            reader.skipValue()
            return null
        }
        var name = ""
        var nameAr = ""
        var nameFr = ""
        var addrCity = ""
        var addrStreet = ""
        var lat = Double.NaN
        var lng = Double.NaN

        reader.beginObject()
        while (reader.hasNext()) {
            when (reader.nextName()) {
                "properties" -> {
                    if (reader.peek() == JsonToken.BEGIN_OBJECT) {
                        reader.beginObject()
                        while (reader.hasNext()) {
                            val propKey = reader.nextName()
                            if (reader.peek() == JsonToken.STRING) {
                                val v = reader.nextString().trim()
                                when (propKey) {
                                    "name" -> name = v
                                    "name:ar" -> nameAr = v
                                    "name:fr" -> nameFr = v
                                    "addr:city" -> addrCity = v
                                    "addr:street" -> addrStreet = v
                                }
                            } else {
                                reader.skipValue()
                            }
                        }
                        reader.endObject()
                    } else {
                        reader.skipValue()
                    }
                }
                "geometry" -> {
                    if (reader.peek() == JsonToken.BEGIN_OBJECT) {
                        reader.beginObject()
                        var geomType = ""
                        while (reader.hasNext()) {
                            when (reader.nextName()) {
                                "type" -> geomType = if (reader.peek() == JsonToken.STRING) reader.nextString() else {
                                    reader.skipValue(); ""
                                }
                                "coordinates" -> {
                                    // GeoJSON order is STRICTLY [longitude, latitude]
                                    if (geomType == "Point" && reader.peek() == JsonToken.BEGIN_ARRAY) {
                                        reader.beginArray()
                                        if (reader.hasNext()) lng = reader.nextDouble()
                                        if (reader.hasNext()) lat = reader.nextDouble()
                                        while (reader.hasNext()) reader.skipValue()
                                        reader.endArray()
                                    } else {
                                        reader.skipValue()
                                    }
                                }
                                else -> reader.skipValue()
                            }
                        }
                        reader.endObject()
                    } else {
                        reader.skipValue()
                    }
                }
                else -> reader.skipValue()
            }
        }
        reader.endObject()

        if (lat.isNaN() || lng.isNaN()) return null
        return RawFeature(name, nameAr, nameFr, addrCity, addrStreet, lat, lng)
    }

    private fun findNearestCommune(lat: Double, lng: Double, communes: List<FlatCommune>): FlatCommune {
        var best = communes.first()
        var bestDistSq = Double.MAX_VALUE
        val cosLat = cos(Math.toRadians(lat))
        for (c in communes) {
            val dLat = lat - c.lat
            val dLng = (lng - c.lng) * cosLat
            val dSq = dLat * dLat + dLng * dLng
            if (dSq < bestDistSq) {
                bestDistSq = dSq
                best = c
            }
        }
        return best
    }

    /**
     * Queries SQLite directly without loading the whole table into memory.
     * Supports name search, Wilaya filter, Commune filter, and nearest-by-distance sorting.
     */
    fun searchMosques(
        query: String = "",
        wilayaCode: Int? = null,
        communeName: String? = null,
        refLat: Double? = null,
        refLng: Double? = null,
        nearestOnly: Boolean = false,
        limit: Int = 80
    ): List<MosqueRecord> {
        val db = readableDatabase
        val whereClauses = mutableListOf<String>()
        val args = mutableListOf<String>()

        if (wilayaCode != null && wilayaCode > 0) {
            whereClauses.add("wilaya_code = ?")
            args.add(wilayaCode.toString())
        }
        if (!communeName.isNullOrBlank()) {
            whereClauses.add("commune_name = ?")
            args.add(communeName)
        }
        val trimmed = query.trim()
        if (trimmed.isNotEmpty()) {
            val like = "%$trimmed%"
            whereClauses.add(
                "(display_name LIKE ? OR name_ar LIKE ? OR name_fr LIKE ? OR addr_city LIKE ? OR addr_street LIKE ? OR commune_name LIKE ?)"
            )
            repeat(6) { args.add(like) }
        }

        // If sorting by nearest around (refLat, refLng), pre-order in SQL using planar distance squared!
        val orderBy = if (nearestOnly && refLat != null && refLng != null) {
            val cosLat = cos(Math.toRadians(refLat))
            val cosSq = cosLat * cosLat
            "((latitude - $refLat) * (latitude - $refLat) + (longitude - $refLng) * (longitude - $refLng) * $cosSq) ASC"
        } else {
            "CASE WHEN display_name = '$UNNAMED_MOSQUE' THEN 1 ELSE 0 END ASC, display_name ASC"
        }

        val whereSql = if (whereClauses.isEmpty()) "" else "WHERE ${whereClauses.joinToString(" AND ")}"
        val sql = """
            SELECT id, display_name, name_ar, name_fr, addr_city, addr_street,
                   wilaya_code, wilaya_name, commune_name, latitude, longitude
            FROM mosques
            $whereSql
            ORDER BY $orderBy
            LIMIT $limit
        """.trimIndent()

        val results = mutableListOf<MosqueRecord>()
        db.rawQuery(sql, args.toTypedArray()).use { c ->
            while (c.moveToNext()) {
                val lat = c.getDouble(9)
                val lng = c.getDouble(10)
                val dist = if (refLat != null && refLng != null) haversineKm(refLat, refLng, lat, lng) else null
                results.add(
                    MosqueRecord(
                        id = c.getLong(0),
                        displayName = c.getString(1),
                        nameAr = c.getString(2),
                        nameFr = c.getString(3),
                        addrCity = c.getString(4),
                        addrStreet = c.getString(5),
                        wilayaCode = c.getInt(6),
                        wilayaName = c.getString(7),
                        communeName = c.getString(8),
                        latitude = lat,
                        longitude = lng,
                        distanceKm = dist
                    )
                )
            }
        }
        return if (nearestOnly && refLat != null && refLng != null) {
            results.sortedBy { it.distanceKm ?: Double.MAX_VALUE }
        } else {
            results
        }
    }
}

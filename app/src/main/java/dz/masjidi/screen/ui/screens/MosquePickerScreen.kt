package dz.masjidi.screen.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import dz.masjidi.screen.calc.HijriCalendarHelper
import dz.masjidi.screen.data.*
import dz.masjidi.screen.ui.components.TvActionCard
import dz.masjidi.screen.ui.components.Zellige3DIcon
import dz.masjidi.screen.ui.theme.LocalMasjidiFonts
import dz.masjidi.screen.ui.theme.LocalMasjidiPalette
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun MosquePickerScreen(
    mosqueDb: MosqueDatabaseHelper,
    currentSettings: MosqueSettings,
    onSelectMosque: (MosqueRecord) -> Unit,
    onBack: () -> Unit
) {
    val palette = LocalMasjidiPalette.current
    val fonts = LocalMasjidiFonts.current
    val context = LocalContext.current
    val arabicDigits = currentSettings.useArabicIndicDigits

    var isImporting by remember { mutableStateOf(!mosqueDb.isPopulated()) }
    var importStats by remember { mutableStateOf(MosqueImportStats()) }

    var searchQuery by remember { mutableStateOf("") }
    // null means "All Wilayas"
    var selectedWilayaCode by remember { mutableStateOf<Int?>(currentSettings.wilayaCode) }
    var selectedCommune by remember { mutableStateOf<String?>(null) }

    var refLat by remember { mutableStateOf(currentSettings.latitude) }
    var refLng by remember { mutableStateOf(currentSettings.longitude) }
    var sortNearest by remember { mutableStateOf(false) }
    var gpsStatus by remember { mutableStateOf("") }

    var results by remember { mutableStateOf<List<MosqueRecord>>(emptyList()) }

    // Ensure one-time GeoJSON -> SQLite import happens on background IO thread
    LaunchedEffect(Unit) {
        val stats = withContext(Dispatchers.IO) {
            mosqueDb.ensureImported()
        }
        importStats = stats
        isImporting = false
    }

    // Run indexed SQLite query whenever filter/search/GPS changes
    LaunchedEffect(isImporting, searchQuery, selectedWilayaCode, selectedCommune, refLat, refLng, sortNearest) {
        if (!isImporting) {
            results = withContext(Dispatchers.IO) {
                mosqueDb.searchMosques(
                    query = searchQuery,
                    wilayaCode = if (sortNearest) null else selectedWilayaCode,
                    communeName = if (sortNearest) null else selectedCommune,
                    refLat = refLat,
                    refLng = refLng,
                    nearestOnly = sortNearest,
                    limit = 80
                )
            }
        }
    }

    fun tryReadDeviceGps() {
        val loc = getBestLastKnownLocation(context)
        if (loc != null) {
            refLat = loc.latitude
            refLng = loc.longitude
            sortNearest = true
            gpsStatus = "تم تحديد موقعك عبر GPS — عرض أقرب المساجد إليك"
        } else {
            refLat = currentSettings.latitude
            refLng = currentSettings.longitude
            sortNearest = true
            gpsStatus = "لم يتوفر GPS على الجهاز — عرض أقرب المساجد لموقع المسجد الحالي"
        }
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { perms ->
        val granted = perms[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            perms[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            tryReadDeviceGps()
        } else {
            refLat = currentSettings.latitude
            refLng = currentSettings.longitude
            sortNearest = true
            gpsStatus = "تم رفض إذن GPS — عرض أقرب المساجد لإحداثيات البلدية الحالية"
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Zellige3DIcon(type = ZelligeIconType.MOSQUE, size = 44.dp)
                Column {
                    Text(
                        text = "دليل مساجد الجزائر (بدون أنترنت)",
                        color = palette.goldBright,
                        fontFamily = fonts.calligraphic,
                        fontWeight = FontWeight.Bold,
                        fontSize = 26.sp
                    )
                    val statsText = if (isImporting) {
                        "جاري تجهيز قاعدة البيانات المحلية SQLite لأول مرة..."
                    } else {
                        HijriCalendarHelper.formatDigits(
                            "إجمالي المساجد: ${importStats.insertedCount} مسجد • اختر مسجدك لتعبئة الاسم والمواقيت والقبلة وQR تلقائياً",
                            arabicDigits
                        )
                    }
                    Text(statsText, color = palette.mutedText, fontFamily = fonts.body, fontSize = 12.sp)
                }
            }

            TvActionCard(onClick = onBack, containerColor = palette.cardActiveBg) {
                Text("رجوع للإعدادات", color = palette.goldBright, fontFamily = fonts.body, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
        }

        // OpenStreetMap ODbL & Official Directorate Attribution Banner
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0xCC6B4509))
                .border(1.2.dp, palette.gold, RoundedCornerShape(10.dp))
                .padding(horizontal = 12.dp, vertical = 7.dp)
        ) {
            Text(
                text = "ℹ️ بيانات المواقع من OpenStreetMap بترخيص ODbL، والمرجع الرسمي لبيانات المسجد هو مديرية الشؤون الدينية والأوقاف لولايتك.",
                color = Color.White,
                fontFamily = fonts.body,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp
            )
        }

        // Search + Nearest GPS + Wilaya/Commune Filters
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = {
                    searchQuery = it
                    sortNearest = false
                },
                label = { Text("ابحث باسم المسجد أو الحي...", color = palette.goldBright, fontFamily = fonts.body, fontSize = 12.sp) },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = palette.ivory,
                    focusedBorderColor = palette.goldBright,
                    unfocusedBorderColor = palette.gold.copy(alpha = 0.5f),
                    cursorColor = palette.goldBright
                ),
                modifier = Modifier.weight(1.3f)
            )

            // Nearest Mosques GPS Button
            TvActionCard(
                onClick = {
                    val hasFine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
                    val hasCoarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
                    if (hasFine || hasCoarse) {
                        tryReadDeviceGps()
                    } else {
                        locationPermissionLauncher.launch(
                            arrayOf(
                                Manifest.permission.ACCESS_FINE_LOCATION,
                                Manifest.permission.ACCESS_COARSE_LOCATION
                            )
                        )
                    }
                },
                containerColor = if (sortNearest) palette.cardActiveBg else Color(0xFF0E472C),
                borderColor = if (sortNearest) palette.goldBright else palette.gold.copy(alpha = 0.5f),
                modifier = Modifier.weight(0.95f)
            ) {
                Text(
                    text = "📍 أقرب المساجد إليّ",
                    color = palette.goldBright,
                    fontFamily = fonts.body,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.sp
                )
            }
        }

        // Wilaya & Commune filter row
        val wilayaList: List<WilayaItem?> = remember { listOf(null) + AlgeriaCommunes.wilayas }
        val curWIdx = wilayaList.indexOfFirst { it?.code == selectedWilayaCode }.coerceAtLeast(0)
        val curWilayaObj = wilayaList[curWIdx]
        val communeOptions: List<String?> = remember(curWilayaObj) {
            if (curWilayaObj == null) listOf(null) else listOf(null) + curWilayaObj.communes.map { it.name }
        }
        val curCIdx = communeOptions.indexOfFirst { it == selectedCommune }.coerceAtLeast(0)

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Wilaya stepper
            FilterStepper(
                label = "تصفية بالولاية",
                value = if (curWilayaObj == null) "كل الولايات (58)" else "${curWilayaObj.codeFormatted} - ${curWilayaObj.name}",
                onPrev = {
                    sortNearest = false
                    val next = (curWIdx - 1 + wilayaList.size) % wilayaList.size
                    selectedWilayaCode = wilayaList[next]?.code
                    selectedCommune = null
                },
                onNext = {
                    sortNearest = false
                    val next = (curWIdx + 1) % wilayaList.size
                    selectedWilayaCode = wilayaList[next]?.code
                    selectedCommune = null
                },
                modifier = Modifier.weight(1f)
            )

            // Commune stepper
            FilterStepper(
                label = "تصفية بالبلدية",
                value = communeOptions.getOrElse(curCIdx) { null } ?: "كل البلديات",
                onPrev = {
                    sortNearest = false
                    val next = (curCIdx - 1 + communeOptions.size) % communeOptions.size
                    selectedCommune = communeOptions[next]
                },
                onNext = {
                    sortNearest = false
                    val next = (curCIdx + 1) % communeOptions.size
                    selectedCommune = communeOptions[next]
                },
                modifier = Modifier.weight(1f)
            )
        }

        if (gpsStatus.isNotBlank()) {
            Text(gpsStatus, color = Color(0xFF7BED9F), fontFamily = fonts.body, fontWeight = FontWeight.Bold, fontSize = 12.sp)
        }

        // Results List
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(14.dp))
                .background(palette.cardBg.copy(alpha = 0.85f))
                .border(1.2.dp, palette.gold.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                .padding(10.dp)
        ) {
            if (isImporting) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = "جاري بناء قاعدة بيانات المساجد المحلية (SQLite)...\nتُنفّذ هذه الخطوة مرة واحدة فقط عند أول تشغيل",
                        color = palette.goldBright,
                        fontFamily = fonts.body,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        textAlign = TextAlign.Center
                    )
                }
            } else if (results.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = "لا توجد مساجد مطابقة للبحث الحالي.",
                        color = palette.mutedText,
                        fontFamily = fonts.body,
                        fontSize = 15.sp
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(results, key = { it.id }) { mosque ->
                        val distLabel = mosque.distanceKm?.let { km ->
                            val raw = if (km < 1.0) "${(km * 1000).toInt()} م" else String.format(java.util.Locale.US, "%.1f كم", km)
                            HijriCalendarHelper.formatDigits(raw, arabicDigits)
                        } ?: ""

                        val subtitleParts = buildList {
                            add("بلدية ${mosque.communeName} — ولاية ${mosque.wilayaName}")
                            if (mosque.addrStreet.isNotBlank()) add(mosque.addrStreet)
                            else if (mosque.addrCity.isNotBlank()) add(mosque.addrCity)
                        }

                        TvActionCard(
                            onClick = { onSelectMosque(mosque) },
                            containerColor = Color(0x77052215),
                            focusedContainerColor = palette.cardActiveBg,
                            contentAlignment = Alignment.CenterStart,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = mosque.displayName,
                                        color = palette.goldBright,
                                        fontFamily = fonts.calligraphic,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 20.sp,
                                        maxLines = 1
                                    )
                                    Text(
                                        text = subtitleParts.joinToString(" • "),
                                        color = palette.ivory,
                                        fontFamily = fonts.body,
                                        fontSize = 12.sp,
                                        maxLines = 1
                                    )
                                }
                                if (distLabel.isNotBlank()) {
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = distLabel,
                                        color = palette.goldBright,
                                        fontFamily = fonts.numeric,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 14.sp,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(Color(0x66000000))
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FilterStepper(
    label: String,
    value: String,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalMasjidiPalette.current
    val fonts = LocalMasjidiFonts.current
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0x66000000))
            .border(1.dp, palette.gold.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
            .padding(horizontal = 8.dp, vertical = 5.dp)
    ) {
        Text(label, color = palette.mutedText, fontFamily = fonts.body, fontSize = 11.sp)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            TvActionCard(onClick = onPrev, padding = PaddingValues(horizontal = 10.dp, vertical = 3.dp)) {
                Text("◀", color = palette.goldBright, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
            Text(
                text = value,
                color = Color.White,
                fontFamily = fonts.body,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                maxLines = 1
            )
            TvActionCard(onClick = onNext, padding = PaddingValues(horizontal = 10.dp, vertical = 3.dp)) {
                Text("▶", color = palette.goldBright, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
        }
    }
}

@SuppressLint("MissingPermission")
private fun getBestLastKnownLocation(context: Context): Location? {
    return try {
        val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return null
        val providers = lm.getProviders(true)
        var best: Location? = null
        for (p in providers) {
            val l = lm.getLastKnownLocation(p) ?: continue
            if (best == null || l.accuracy < best.accuracy) {
                best = l
            }
        }
        best
    } catch (_: Exception) {
        null
    }
}

package dz.masjidi.screen.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dz.masjidi.screen.calc.HijriCalendarHelper
import dz.masjidi.screen.data.*
import dz.masjidi.screen.ui.components.TvActionCard
import dz.masjidi.screen.ui.components.Zellige3DIcon
import dz.masjidi.screen.ui.theme.LocalMasjidiFonts
import dz.masjidi.screen.ui.theme.LocalMasjidiPalette

private enum class SettingsTab(val label: String) {
    LOCATION("المسجد والموقع"),
    PRAYERS("المواقيت والإقامة"),
    RAMADAN("رمضان وحمائم"),
    ADHAN("الأذان والمعاينة"),
    DESIGN("التصميم والخطوط"),
    SECURITY("الحماية والنسخ")
}

@Composable
fun PinGateScreen(
    loginMethod: ImamLoginMethod,
    isDefaultPinActive: Boolean,
    verifyPin: (String) -> Boolean,
    onUnlocked: () -> Unit,
    onCancel: () -> Unit
) {
    val palette = LocalMasjidiPalette.current
    val fonts = LocalMasjidiFonts.current
    var entered by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf("") }

    val handleKey: (String) -> Unit = { key ->
        errorMsg = ""
        when (key) {
            "مسح" -> if (entered.isNotEmpty()) entered = entered.dropLast(1)
            "دخول" -> {
                if (verifyPin(entered)) onUnlocked()
                else {
                    errorMsg = "الرمز غير صحيح، حاول مرة أخرى"
                    entered = ""
                }
            }
            else -> {
                if (entered.length < 6) {
                    entered += key
                    if (entered.length >= 4 && verifyPin(entered)) onUnlocked()
                }
            }
        }
    }

    val keypadRows = listOf(
        listOf("1", "2", "3"),
        listOf("4", "5", "6"),
        listOf("7", "8", "9"),
        listOf("مسح", "0", "دخول")
    )

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xEE041B10))
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        val isShortPhone = maxHeight < 520.dp

        if (isShortPhone) {
            // Compact 2-column landscape layout for phones: 100% visible, zero clipping
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier
                    .fillMaxWidth(0.94f)
                    .clip(RoundedCornerShape(20.dp))
                    .background(palette.cardBg)
                    .border(2.dp, palette.gold, RoundedCornerShape(20.dp))
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                // Info & PIN dots side
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Zellige3DIcon(type = ZelligeIconType.KEY, size = 38.dp)
                    Text(
                        text = "حماية الإعدادات — رمز الإمام",
                        color = palette.goldBright,
                        fontFamily = fonts.calligraphic,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "طريقة الدخول: ${loginMethod.arabicLabel}",
                        color = palette.goldBright,
                        fontFamily = fonts.body,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0x66000000))
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                    Text(
                        text = if (isDefaultPinActive)
                            "الرمز الافتراضي (1234) — يُغيّر أول مرة"
                        else
                            "أدخل رمز PIN (4 إلى 6 أرقام)",
                        color = palette.mutedText,
                        fontFamily = fonts.body,
                        fontSize = 11.sp,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = if (entered.isEmpty()) "○ ○ ○ ○" else "● ".repeat(entered.length).trim(),
                        color = palette.goldBright,
                        fontSize = 24.sp,
                        letterSpacing = 5.sp
                    )
                    if (errorMsg.isNotBlank()) {
                        Text(errorMsg, color = Color(0xFFFF7675), fontFamily = fonts.body, fontWeight = FontWeight.Bold, fontSize = 11.sp, textAlign = TextAlign.Center)
                    }
                    Spacer(Modifier.height(2.dp))
                    TvActionCard(
                        onClick = onCancel,
                        containerColor = Color(0x66000000),
                        padding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.fillMaxWidth(0.85f)
                    ) {
                        Text("إلغاء والعودة", color = palette.mutedText, fontFamily = fonts.body, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }

                // Compact 3x4 keypad side
                Column(
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1.05f)
                ) {
                    keypadRows.forEach { row ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            row.forEach { key ->
                                TvActionCard(
                                    onClick = { handleKey(key) },
                                    padding = PaddingValues(horizontal = 8.dp, vertical = 7.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        text = key,
                                        color = Color.White,
                                        fontFamily = fonts.numeric,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 16.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }
        } else {
            // TV Box / Tablet centered vertical layout
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .widthIn(min = 320.dp, max = 450.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(palette.cardBg)
                    .border(2.dp, palette.gold, RoundedCornerShape(22.dp))
                    .padding(22.dp)
            ) {
                Zellige3DIcon(type = ZelligeIconType.KEY, size = 48.dp)
                Text(
                    text = "حماية الإعدادات — رمز الإمام (PIN)",
                    color = palette.goldBright,
                    fontFamily = fonts.calligraphic,
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp
                )
                Text(
                    text = "طريقة الدخول: ${loginMethod.arabicLabel}",
                    color = palette.goldBright,
                    fontFamily = fonts.body,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0x66000000))
                        .padding(horizontal = 10.dp, vertical = 3.dp)
                )
                Text(
                    text = if (isDefaultPinActive)
                        "أدخل الرمز الافتراضي (1234) — سيُطلب تغييره فوراً لأول مرة"
                    else
                        "أدخل رمز PIN السري للإمام (من 4 إلى 6 أرقام)",
                    color = palette.mutedText,
                    fontFamily = fonts.body,
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = if (entered.isEmpty()) "○ ○ ○ ○" else "● ".repeat(entered.length).trim(),
                    color = palette.goldBright,
                    fontSize = 28.sp,
                    letterSpacing = 6.sp
                )

                if (errorMsg.isNotBlank()) {
                    Text(errorMsg, color = Color(0xFFFF7675), fontFamily = fonts.body, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }

                keypadRows.forEach { row ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        row.forEach { key ->
                            TvActionCard(
                                onClick = { handleKey(key) },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = key,
                                    color = Color.White,
                                    fontFamily = fonts.numeric,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 18.sp
                                )
                            }
                        }
                    }
                }

                TvActionCard(onClick = onCancel, containerColor = Color(0x66000000), modifier = Modifier.fillMaxWidth()) {
                    Text("إلغاء والعودة", color = palette.mutedText, fontFamily = fonts.body, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            }
        }
    }
}

@Composable
fun SettingsScreen(
    settings: MosqueSettings,
    statusMessage: String,
    recentLogins: List<ImamLoginRecord>,
    onUpdate: (MosqueSettings) -> Unit,
    onOpenMosquePicker: () -> Unit,
    onTestDownloadLink: (String) -> Unit,
    onOpenLandingPreview: () -> Unit,
    onOpenDoorPoster: () -> Unit,
    appVersionLabel: String,
    onCheckUpdateNow: () -> Unit,
    onOpenImamRemotePortal: () -> Unit,
    onSyncCloudNow: () -> Unit,
    onOpenMinistryCentralPortal: () -> Unit,
    onSyncCentralNow: () -> Unit,
    onChangePin: (String) -> Unit,
    onOpenPrintableQr: () -> Unit,
    onTestAdhanRegular: () -> Unit,
    onTestAdhanFajr: () -> Unit,
    onStopTestAdhan: () -> Unit,
    onPreviewAdhanScreen: () -> Unit,
    onPreviewBlackScreen: () -> Unit,
    onPickCustomAdhanRegular: () -> Unit,
    onPickCustomAdhanFajr: () -> Unit,
    onPickCustomFont: () -> Unit,
    onExportSettings: () -> Unit,
    onImportSettings: () -> Unit,
    onBack: () -> Unit
) {
    val palette = LocalMasjidiPalette.current
    val fonts = LocalMasjidiFonts.current
    var activeTab by remember { mutableStateOf(SettingsTab.LOCATION) }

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
                Zellige3DIcon(type = ZelligeIconType.SETTINGS, size = 42.dp)
                Column {
                    Text(
                        text = "إعدادات شاشة مسجدي",
                        color = palette.goldBright,
                        fontFamily = fonts.calligraphic,
                        fontWeight = FontWeight.Bold,
                        fontSize = 26.sp
                    )
                    if (statusMessage.isNotBlank()) {
                        Text(statusMessage, color = Color(0xFF7BED9F), fontFamily = fonts.body, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    } else {
                        Text("جميع التغييرات تُحفظ تلقائياً وتبقى بعد انقطاع الكهرباء", color = palette.mutedText, fontFamily = fonts.body, fontSize = 12.sp)
                    }
                }
            }
            TvActionCard(onClick = onBack, containerColor = palette.cardActiveBg) {
                Text("حفظ والعودة للشاشة", color = palette.goldBright, fontFamily = fonts.body, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
            }
        }

        // Tabs
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            SettingsTab.entries.forEach { tab ->
                val isSel = activeTab == tab
                TvActionCard(
                    onClick = { activeTab = tab },
                    containerColor = if (isSel) palette.cardActiveBg else palette.cardBg,
                    borderColor = if (isSel) palette.goldBright else palette.gold.copy(alpha = 0.4f),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = tab.label,
                        color = if (isSel) palette.goldBright else palette.ivory,
                        fontFamily = fonts.body,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        maxLines = 1
                    )
                }
            }
        }

        // Body
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(16.dp))
                .background(palette.cardBg.copy(alpha = 0.85f))
                .border(1.2.dp, palette.gold.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (activeTab) {
                SettingsTab.LOCATION -> {
                    item {
                        // Prominent official Directorate note + OpenStreetMap ODbL attribution
                        Column(
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xDD7A4E0B))
                                .border(1.8.dp, palette.goldBright, RoundedCornerShape(12.dp))
                                .padding(12.dp)
                        ) {
                            Text(
                                text = "📌 ${IslamicContent.OFFICIAL_LOCATION_NOTE}",
                                color = Color.White,
                                fontFamily = fonts.body,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                            Text(
                                text = "ℹ️ بيانات المواقع من OpenStreetMap بترخيص ODbL، والمرجع الرسمي لبيانات المسجد هو مديرية الشؤون الدينية والأوقاف لولايتك.",
                                color = Color(0xFFFFF3CD),
                                fontFamily = fonts.body,
                                fontSize = 12.sp
                            )
                        }
                    }

                    item {
                        TvActionCard(
                            onClick = onOpenMosquePicker,
                            containerColor = palette.cardActiveBg,
                            borderColor = palette.goldBright,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Zellige3DIcon(type = ZelligeIconType.MOSQUE, size = 34.dp)
                                Text(
                                    text = "🔍 اختيار المسجد من قاعدة بيانات مساجد الجزائر (بحث / ولاية / أقرب المساجد GPS)",
                                    color = palette.goldBright,
                                    fontFamily = fonts.body,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 15.sp
                                )
                            }
                        }
                    }

                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            SettingsTextField(
                                label = "اسم المسجد",
                                value = settings.mosqueName,
                                onValueChange = { onUpdate(settings.copy(mosqueName = it)) },
                                modifier = Modifier.weight(1f)
                            )
                            SettingsTextField(
                                label = "عنوان المسجد",
                                value = settings.mosqueAddress,
                                onValueChange = { onUpdate(settings.copy(mosqueAddress = it)) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    item {
                        // Wilaya & Commune selector
                        val currentWilaya = AlgeriaCommunes.findWilaya(settings.wilayaCode)
                        val wilayaIdx = AlgeriaCommunes.wilayas.indexOfFirst { it.code == currentWilaya.code }.coerceAtLeast(0)
                        val communeIdx = currentWilaya.communes.indexOfFirst { it.name == settings.communeName }.coerceAtLeast(0)

                        SectionHeader("اختيار الولاية والبلدية (58 ولاية جزائرية)")
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            // Wilaya stepper
                            SelectorRow(
                                label = "الولاية",
                                value = "${currentWilaya.codeFormatted} - ${currentWilaya.name}",
                                onPrev = {
                                    val nextIdx = (wilayaIdx - 1 + AlgeriaCommunes.wilayas.size) % AlgeriaCommunes.wilayas.size
                                    val w = AlgeriaCommunes.wilayas[nextIdx]
                                    val c = w.communes.first()
                                    onUpdate(
                                        settings.copy(
                                            wilayaCode = w.code,
                                            wilayaName = w.name,
                                            communeName = c.name,
                                            latitude = c.latitude,
                                            longitude = c.longitude,
                                            useManualCoords = false
                                        )
                                    )
                                },
                                onNext = {
                                    val nextIdx = (wilayaIdx + 1) % AlgeriaCommunes.wilayas.size
                                    val w = AlgeriaCommunes.wilayas[nextIdx]
                                    val c = w.communes.first()
                                    onUpdate(
                                        settings.copy(
                                            wilayaCode = w.code,
                                            wilayaName = w.name,
                                            communeName = c.name,
                                            latitude = c.latitude,
                                            longitude = c.longitude,
                                            useManualCoords = false
                                        )
                                    )
                                },
                                modifier = Modifier.weight(1f)
                            )

                            // Commune stepper
                            SelectorRow(
                                label = "البلدية",
                                value = currentWilaya.communes.getOrElse(communeIdx) { currentWilaya.communes.first() }.name,
                                onPrev = {
                                    val nextIdx = (communeIdx - 1 + currentWilaya.communes.size) % currentWilaya.communes.size
                                    val c = currentWilaya.communes[nextIdx]
                                    onUpdate(
                                        settings.copy(
                                            communeName = c.name,
                                            latitude = c.latitude,
                                            longitude = c.longitude,
                                            useManualCoords = false
                                        )
                                    )
                                },
                                onNext = {
                                    val nextIdx = (communeIdx + 1) % currentWilaya.communes.size
                                    val c = currentWilaya.communes[nextIdx]
                                    onUpdate(
                                        settings.copy(
                                            communeName = c.name,
                                            latitude = c.latitude,
                                            longitude = c.longitude,
                                            useManualCoords = false
                                        )
                                    )
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    item {
                        // Manual Latitude & Longitude
                        var latText by remember(settings.latitude) { mutableStateOf(String.format(java.util.Locale.US, "%.5f", settings.latitude)) }
                        var lngText by remember(settings.longitude) { mutableStateOf(String.format(java.util.Locale.US, "%.5f", settings.longitude)) }
                        SectionHeader("الإحداثيات الجغرافية (تُحدّث رمز QR والقبلة والمواقيت تلقائياً)")
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            SettingsTextField(
                                label = "خط العرض (Latitude)",
                                value = latText,
                                onValueChange = { txt ->
                                    latText = txt
                                    txt.toDoubleOrNull()?.let { v ->
                                        if (v in -90.0..90.0) onUpdate(settings.copy(latitude = v, useManualCoords = true))
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            )
                            SettingsTextField(
                                label = "خط الطول (Longitude)",
                                value = lngText,
                                onValueChange = { txt ->
                                    lngText = txt
                                    txt.toDoubleOrNull()?.let { v ->
                                        if (v in -180.0..180.0) onUpdate(settings.copy(longitude = v, useManualCoords = true))
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    item {
                        SectionHeader("إعدادات رمز QR لموقع المسجد على الشاشة الرئيسية")
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            ToggleCard(
                                label = "إظهار رمز QR",
                                checked = settings.showQrCode,
                                onToggle = { onUpdate(settings.copy(showQrCode = !settings.showQrCode)) },
                                modifier = Modifier.weight(1f)
                            )
                            SelectorRow(
                                label = "حجم QR",
                                value = settings.qrSize.arabicLabel,
                                onPrev = {
                                    val list = QrSize.entries
                                    val idx = (list.indexOf(settings.qrSize) - 1 + list.size) % list.size
                                    onUpdate(settings.copy(qrSize = list[idx]))
                                },
                                onNext = {
                                    val list = QrSize.entries
                                    val idx = (list.indexOf(settings.qrSize) + 1) % list.size
                                    onUpdate(settings.copy(qrSize = list[idx]))
                                },
                                modifier = Modifier.weight(1f)
                            )
                            SelectorRow(
                                label = "مكان QR",
                                value = settings.qrPosition.arabicLabel,
                                onPrev = {
                                    val list = QrPosition.entries
                                    val idx = (list.indexOf(settings.qrPosition) - 1 + list.size) % list.size
                                    onUpdate(settings.copy(qrPosition = list[idx]))
                                },
                                onNext = {
                                    val list = QrPosition.entries
                                    val idx = (list.indexOf(settings.qrPosition) + 1) % list.size
                                    onUpdate(settings.copy(qrPosition = list[idx]))
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    item {
                        SectionHeader("رابط تحميل التطبيق للمصلين وصفحة الهبوط (يتحدث QR تلقائياً)")
                        SettingsTextField(
                            label = "رابط تحميل التطبيق المباشر (APK — لا تضع رابط مجلد Drive)",
                            value = settings.appDownloadUrl,
                            onValueChange = { onUpdate(settings.copy(appDownloadUrl = it)) },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(8.dp))
                        SettingsTextField(
                            label = "رابط صفحة الهبوط للمسجد (اختياري — إذا رفعت landing/index.html)",
                            value = settings.landingPageBaseUrl,
                            onValueChange = { onUpdate(settings.copy(landingPageBaseUrl = it)) },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            TvActionCard(
                                onClick = {
                                    val url = settings.appDownloadUrl.trim().ifBlank { MosqueSettings.DEFAULT_APK_DOWNLOAD_URL }
                                    onTestDownloadLink(url)
                                },
                                containerColor = palette.cardActiveBg,
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("🔗 تجربة الرابط", color = palette.goldBright, fontFamily = fonts.body, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            }
                            TvActionCard(
                                onClick = onOpenLandingPreview,
                                containerColor = palette.cardActiveBg,
                                modifier = Modifier.weight(1.1f)
                            ) {
                                Text("👁 معاينة QR وصفحة الهبوط", color = palette.goldBright, fontFamily = fonts.body, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            }
                            TvActionCard(
                                onClick = onOpenDoorPoster,
                                containerColor = Color(0xFF145C39),
                                borderColor = palette.goldBright,
                                modifier = Modifier.weight(1.15f)
                            ) {
                                Text("🚪 ملصق QR كبير لباب المسجد", color = palette.goldBright, fontFamily = fonts.body, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                            }
                        }
                    }
                }

                SettingsTab.PRAYERS -> {
                    item {
                        Text(
                            text = "طريقة الحساب الفلكي: وزارة الشؤون الدينية والأوقاف الجزائرية (الفجر 18° • العشاء 17° • العصر على المذهب المالكي)",
                            color = palette.goldBright,
                            fontFamily = fonts.body,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                    item {
                        SectionHeader("تعديل يدوي بالدقائق لمطابقة رزنامة المسجد الرسمية")
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            MinuteStepper("الفجر", settings.fajrOffset, -30..30, { onUpdate(settings.copy(fajrOffset = it)) }, Modifier.weight(1f))
                            MinuteStepper("الشروق", settings.sunriseOffset, -30..30, { onUpdate(settings.copy(sunriseOffset = it)) }, Modifier.weight(1f))
                            MinuteStepper("الظهر", settings.dhuhrOffset, -30..30, { onUpdate(settings.copy(dhuhrOffset = it)) }, Modifier.weight(1f))
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            MinuteStepper("العصر", settings.asrOffset, -30..30, { onUpdate(settings.copy(asrOffset = it)) }, Modifier.weight(1f))
                            MinuteStepper("المغرب", settings.maghribOffset, -30..30, { onUpdate(settings.copy(maghribOffset = it)) }, Modifier.weight(1f))
                            MinuteStepper("العشاء", settings.ishaOffset, -30..30, { onUpdate(settings.copy(ishaOffset = it)) }, Modifier.weight(1f))
                        }
                    }

                    item {
                        SectionHeader("مدة الإقامة بعد الأذان (بالدقائق)")
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            MinuteStepper("إقامة الفجر", settings.fajrIqama, 1..60, { onUpdate(settings.copy(fajrIqama = it)) }, Modifier.weight(1f))
                            MinuteStepper("إقامة الظهر", settings.dhuhrIqama, 1..60, { onUpdate(settings.copy(dhuhrIqama = it)) }, Modifier.weight(1f))
                            MinuteStepper("إقامة العصر", settings.asrIqama, 1..60, { onUpdate(settings.copy(asrIqama = it)) }, Modifier.weight(1f))
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            MinuteStepper("إقامة المغرب", settings.maghribIqama, 1..60, { onUpdate(settings.copy(maghribIqama = it)) }, Modifier.weight(1f))
                            MinuteStepper("إقامة العشاء", settings.ishaIqama, 1..60, { onUpdate(settings.copy(ishaIqama = it)) }, Modifier.weight(1f))
                            MinuteStepper("شاشة الصلاة (د)", settings.prayerSilenceMinutes, 3..30, { onUpdate(settings.copy(prayerSilenceMinutes = it)) }, Modifier.weight(1f))
                        }
                    }

                    item {
                        SectionHeader("تعديل التاريخ الهجري")
                        MinuteStepper("تعديل الأيام الهجرية", settings.hijriDayOffset, -2..2, { onUpdate(settings.copy(hijriDayOffset = it)) }, Modifier.fillMaxWidth(0.5f))
                    }
                }

                SettingsTab.ADHAN -> {
                    item {
                        SectionHeader("التحكم في صوت الأذان والتنبيهات")
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            ToggleCard("تشغيل الأذان تلقائياً", settings.adhanEnabled, { onUpdate(settings.copy(adhanEnabled = !settings.adhanEnabled)) }, Modifier.weight(1f))
                            ToggleCard("تنبيه قبل الأذان بـ 5 دقائق", settings.preAdhanAlertEnabled, { onUpdate(settings.copy(preAdhanAlertEnabled = !settings.preAdhanAlertEnabled)) }, Modifier.weight(1f))
                            ToggleCard("تنبيه عند الإقامة", settings.iqamaAlertEnabled, { onUpdate(settings.copy(iqamaAlertEnabled = !settings.iqamaAlertEnabled)) }, Modifier.weight(1f))
                        }
                    }

                    item {
                        SelectorRow(
                            label = "درجة صوت الأذان",
                            value = "${(settings.adhanVolume * 100).toInt()}%",
                            onPrev = { onUpdate(settings.copy(adhanVolume = (settings.adhanVolume - 0.1f).coerceIn(0f, 1f))) },
                            onNext = { onUpdate(settings.copy(adhanVolume = (settings.adhanVolume + 0.1f).coerceIn(0f, 1f))) },
                            modifier = Modifier.fillMaxWidth(0.6f)
                        )
                    }

                    item {
                        SectionHeader("تجربة الأذان ومعاينة الشاشات")
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            TvActionCard(onClick = onTestAdhanRegular, containerColor = palette.cardActiveBg, modifier = Modifier.weight(1f)) {
                                Text("🔊 تجربة الأذان العادي", color = palette.goldBright, fontFamily = fonts.body, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            }
                            TvActionCard(onClick = onTestAdhanFajr, containerColor = palette.cardActiveBg, modifier = Modifier.weight(1f)) {
                                Text("🌅 تجربة أذان الفجر", color = palette.goldBright, fontFamily = fonts.body, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            }
                            TvActionCard(onClick = onStopTestAdhan, containerColor = palette.dangerRed, modifier = Modifier.weight(0.8f)) {
                                Text("⏹ إيقاف", color = Color.White, fontFamily = fonts.body, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            TvActionCard(onClick = onPreviewAdhanScreen, modifier = Modifier.weight(1f)) {
                                Text("👁 معاينة شاشة الأذان", color = palette.ivory, fontFamily = fonts.body, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            }
                            TvActionCard(onClick = onPreviewBlackScreen, modifier = Modifier.weight(1f)) {
                                Text("⬛ معاينة شاشة (أغلق هاتفك)", color = palette.ivory, fontFamily = fonts.body, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            }
                        }
                    }

                    item {
                        SectionHeader("استبدال ملف الأذان بملف صوتي من الجهاز (MP3 / OGG / WAV)")
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            TvActionCard(onClick = onPickCustomAdhanRegular, modifier = Modifier.weight(1f)) {
                                Text(
                                    if (settings.customAdhanRegularPath.isBlank()) "📁 اختيار أذان عادي مخصص" else "✅ أذان عادي مخصص (تغيير)",
                                    color = palette.ivory, fontFamily = fonts.body, fontWeight = FontWeight.Bold, fontSize = 13.sp
                                )
                            }
                            TvActionCard(onClick = onPickCustomAdhanFajr, modifier = Modifier.weight(1f)) {
                                Text(
                                    if (settings.customAdhanFajrPath.isBlank()) "📁 اختيار أذان فجر مخصص" else "✅ أذان فجر مخصص (تغيير)",
                                    color = palette.ivory, fontFamily = fonts.body, fontWeight = FontWeight.Bold, fontSize = 13.sp
                                )
                            }
                            TvActionCard(
                                onClick = { onUpdate(settings.copy(customAdhanRegularPath = "", customAdhanFajrPath = "")) },
                                modifier = Modifier.weight(0.9f)
                            ) {
                                Text("استعادة الأذان المدمج", color = palette.mutedText, fontFamily = fonts.body, fontSize = 13.sp)
                            }
                        }
                    }
                }

                SettingsTab.DESIGN -> {
                    item {
                        SectionHeader("الزخرفة الجزائرية والخلفيات")
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            SelectorRow(
                                label = "نمط الزليج",
                                value = settings.zelligeStyle.arabicLabel,
                                onPrev = {
                                    val list = ZelligeStyle.entries
                                    val idx = (list.indexOf(settings.zelligeStyle) - 1 + list.size) % list.size
                                    onUpdate(settings.copy(zelligeStyle = list[idx]))
                                },
                                onNext = {
                                    val list = ZelligeStyle.entries
                                    val idx = (list.indexOf(settings.zelligeStyle) + 1) % list.size
                                    onUpdate(settings.copy(zelligeStyle = list[idx]))
                                },
                                modifier = Modifier.weight(1f)
                            )
                            SelectorRow(
                                label = "قوة الزخرفة",
                                value = "${(settings.zelligeIntensity * 100).toInt()}%",
                                onPrev = { onUpdate(settings.copy(zelligeIntensity = (settings.zelligeIntensity - 0.1f).coerceIn(0f, 1f))) },
                                onNext = { onUpdate(settings.copy(zelligeIntensity = (settings.zelligeIntensity + 0.1f).coerceIn(0f, 1f))) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            SelectorRow(
                                label = "خلفية الصورة",
                                value = settings.backgroundPhoto.arabicLabel,
                                onPrev = {
                                    val list = BackgroundPhoto.entries
                                    val idx = (list.indexOf(settings.backgroundPhoto) - 1 + list.size) % list.size
                                    onUpdate(settings.copy(backgroundPhoto = list[idx]))
                                },
                                onNext = {
                                    val list = BackgroundPhoto.entries
                                    val idx = (list.indexOf(settings.backgroundPhoto) + 1) % list.size
                                    onUpdate(settings.copy(backgroundPhoto = list[idx]))
                                },
                                modifier = Modifier.weight(1f)
                            )
                            SelectorRow(
                                label = "تعتيم الصورة",
                                value = "${(settings.photoDimming * 100).toInt()}%",
                                onPrev = { onUpdate(settings.copy(photoDimming = (settings.photoDimming - 0.08f).coerceIn(0.25f, 0.9f))) },
                                onNext = { onUpdate(settings.copy(photoDimming = (settings.photoDimming + 0.08f).coerceIn(0.25f, 0.9f))) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    item {
                        SectionHeader("الخطوط والأرقام")
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            ToggleCard(
                                label = if (settings.useArabicIndicDigits) "الأرقام: ٠١٢٣ (شرقية)" else "الأرقام: 0123 (مغاربية)",
                                checked = settings.useArabicIndicDigits,
                                onToggle = { onUpdate(settings.copy(useArabicIndicDigits = !settings.useArabicIndicDigits)) },
                                modifier = Modifier.weight(1f)
                            )
                            TvActionCard(onClick = onPickCustomFont, modifier = Modifier.weight(1f)) {
                                Text(
                                    if (settings.customFontPath.isBlank()) "✍️ استيراد خط قندوسي (TTF)" else "✅ خط قندوسي مخصص (تغيير)",
                                    color = palette.goldBright, fontFamily = fonts.body, fontWeight = FontWeight.Bold, fontSize = 13.sp
                                )
                            }
                            TvActionCard(
                                onClick = { onUpdate(settings.copy(customFontPath = "")) },
                                modifier = Modifier.weight(0.8f)
                            ) {
                                Text("الخط الافتراضي", color = palette.mutedText, fontFamily = fonts.body, fontSize = 13.sp)
                            }
                        }
                    }

                    item {
                        SectionHeader("الشريط السفلي المتحرك وإعلانات المسجد")
                        SettingsTextField(
                            label = "إعلانات المسجد",
                            value = settings.announcements,
                            onValueChange = { onUpdate(settings.copy(announcements = it)) },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            ToggleCard("عرض الأذكار في الشريط", settings.showAdhkar, { onUpdate(settings.copy(showAdhkar = !settings.showAdhkar)) }, Modifier.weight(1f))
                            ToggleCard("عرض الأحاديث النبوية", settings.showHadith, { onUpdate(settings.copy(showHadith = !settings.showHadith)) }, Modifier.weight(1f))
                        }
                    }
                }

                SettingsTab.SECURITY -> {
                    item {
                        SectionHeader("حماية الدخول إلى الإعدادات (محمية دائماً برمز PIN)")
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0x66000000))
                                .border(1.dp, palette.gold.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                                .padding(10.dp)
                        ) {
                            Text(
                                text = "🔒 الحماية برمز PIN مفعّلة دائماً ومحفوظة محلياً داخل الجهاز، ولا تُفتح الإعدادات بأي طريقة دون إدخال PIN حتى بعد مسح رمز QR.",
                                color = palette.goldBright,
                                fontFamily = fonts.body,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                    }

                    item {
                        SectionHeader("إعدادات دخول الإمام برمز QR")
                        val expiryOptions = listOf(2, 5, 10)
                        val curExpIdx = expiryOptions.indexOf(settings.qrExpiryMinutes).let { if (it < 0) 1 else it }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            ToggleCard(
                                label = "تفعيل الدخول برمز QR للإمام",
                                checked = settings.qrLoginEnabled,
                                onToggle = { onUpdate(settings.copy(qrLoginEnabled = !settings.qrLoginEnabled)) },
                                modifier = Modifier.weight(1f)
                            )
                            SelectorRow(
                                label = "مدة صلاحية QR المؤقت",
                                value = "${expiryOptions[curExpIdx]} دقائق",
                                onPrev = {
                                    val next = (curExpIdx - 1 + expiryOptions.size) % expiryOptions.size
                                    onUpdate(settings.copy(qrExpiryMinutes = expiryOptions[next]))
                                },
                                onNext = {
                                    val next = (curExpIdx + 1) % expiryOptions.size
                                    onUpdate(settings.copy(qrExpiryMinutes = expiryOptions[next]))
                                },
                                modifier = Modifier.weight(1f)
                            )
                            ToggleCard(
                                label = "تشغيل تلقائي عند الإقلاع",
                                checked = settings.autoStartOnBoot,
                                onToggle = { onUpdate(settings.copy(autoStartOnBoot = !settings.autoStartOnBoot)) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            TvActionCard(onClick = onOpenPrintableQr, containerColor = palette.cardActiveBg, modifier = Modifier.weight(1f)) {
                                Text("🖨️ رمز QR إداري دائم للطباعة (إدارة / إلغاء / إعادة توليد)", color = palette.goldBright, fontFamily = fonts.body, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            }
                        }
                    }

                    item {
                        SectionHeader("تغيير رمز PIN السري للإمام (4 إلى 6 أرقام)")
                        var newPin by remember { mutableStateOf("") }
                        var pinNote by remember { mutableStateOf("") }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                            SettingsTextField(
                                label = "رمز PIN جديد (4 إلى 6 أرقام غير 1234)",
                                value = newPin,
                                onValueChange = { v ->
                                    newPin = v.filter { it.isDigit() }.take(6)
                                    pinNote = ""
                                },
                                modifier = Modifier.weight(1f)
                            )
                            TvActionCard(
                                onClick = {
                                    when {
                                        newPin.length !in 4..6 -> pinNote = "يجب إدخال 4 إلى 6 أرقام"
                                        newPin == "1234" -> pinNote = "اختر رمزاً غير 1234"
                                        else -> {
                                            onChangePin(newPin)
                                            newPin = ""
                                            pinNote = "تم تحديث رمز PIN بنجاح"
                                        }
                                    }
                                },
                                containerColor = palette.cardActiveBg
                            ) {
                                Text("حفظ PIN الجديد", color = palette.goldBright, fontFamily = fonts.body, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            }
                        }
                        if (pinNote.isNotBlank()) {
                            Text(pinNote, color = palette.goldBright, fontFamily = fonts.body, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    }

                    item {
                        SectionHeader("سجل آخر دخول للإمام")
                        Column(
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0x66000000))
                                .border(1.dp, palette.gold.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                                .padding(12.dp)
                        ) {
                            if (recentLogins.isEmpty()) {
                                Text("لا توجد عمليات دخول مسجلة بعد.", color = palette.mutedText, fontFamily = fonts.body, fontSize = 13.sp)
                            } else {
                                val last = recentLogins.first()
                                Text(
                                    text = "آخر دخول: ${HijriCalendarHelper.formatDigits(last.formattedDateTime, settings.useArabicIndicDigits)}  •  الطريقة: ${last.method.arabicLabel}",
                                    color = palette.goldBright,
                                    fontFamily = fonts.body,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 14.sp
                                )
                                recentLogins.drop(1).take(4).forEach { rec ->
                                    Text(
                                        text = "• ${HijriCalendarHelper.formatDigits(rec.formattedDateTime, settings.useArabicIndicDigits)} — ${rec.method.arabicLabel}",
                                        color = palette.mutedText,
                                        fontFamily = fonts.body,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }
                    }

                    item {
                        SectionHeader("تصدير واستيراد الإعدادات (نسخ احتياطي)")
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            TvActionCard(onClick = onExportSettings, containerColor = palette.cardActiveBg, modifier = Modifier.weight(1f)) {
                                Text("💾 تصدير الإعدادات إلى ملف JSON", color = palette.goldBright, fontFamily = fonts.body, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            }
                            TvActionCard(onClick = onImportSettings, containerColor = palette.cardActiveBg, modifier = Modifier.weight(1f)) {
                                Text("📂 استيراد الإعدادات من ملف JSON", color = palette.goldBright, fontFamily = fonts.body, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            }
                        }
                    }

                    item {
                        SectionHeader("التحديث التلقائي للتطبيق (عند توفر الأنترنت فقط)")
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            ToggleCard(
                                label = "فحص التحديثات تلقائياً",
                                checked = settings.autoCheckUpdates,
                                onToggle = { onUpdate(settings.copy(autoCheckUpdates = !settings.autoCheckUpdates)) },
                                modifier = Modifier.weight(1f)
                            )
                            TvActionCard(
                                onClick = onCheckUpdateNow,
                                containerColor = Color(0xFF145C39),
                                borderColor = palette.goldBright,
                                modifier = Modifier.weight(1.1f)
                            ) {
                                Text(
                                    text = "🔄 التحقق من وجود تحديث الآن ($appVersionLabel)",
                                    color = palette.goldBright,
                                    fontFamily = fonts.body,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 13.sp
                                )
                            }
                        }
                    }

                    item {
                        SectionHeader("حول تطبيق «شاشة مسجدي»")
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(5.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color(0x8807331E))
                                .border(1.5.dp, palette.goldBright, RoundedCornerShape(14.dp))
                                .padding(14.dp)
                        ) {
                            Text(
                                text = "هذا التطبيق مجاني 100% في سبيل الله — صدقة جارية على والدي (رحمه الله)",
                                color = palette.goldBright,
                                fontFamily = fonts.calligraphic,
                                fontWeight = FontWeight.Bold,
                                fontSize = 20.sp,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = "تصميم: حميدي البشير  •  للتواصل والدعم: 0696380965",
                                color = Color.White,
                                fontFamily = fonts.numeric,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 16.sp,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                SettingsTab.RAMADAN -> {
                    item { SectionHeader("📱 التحكم الكامل بشاشة المسجد من جوال الإمام (حساب Google / Gmail)") }
                    item {
                        val syncCode = settings.cloudSyncCode.ifBlank { "MSJ-000000" }
                        val portalUrl = CloudSyncManager.buildImamPortalUrl(syncCode)
                        val portalQr = remember(portalUrl) {
                            QrGenerator.generateQrBitmap(portalUrl, sizePx = 280)
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color(0xCC0A3A22))
                                .border(1.8.dp, palette.goldBright, RoundedCornerShape(16.dp))
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "رمز ربط هذه الشاشة: $syncCode",
                                    color = palette.goldBright,
                                    fontFamily = fonts.numeric,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 20.sp
                                )
                                Text(
                                    text = "1) امسح رمز QR بجوال الإمام (أو اضغط فتح اللوحة أدناه)\n2) سجّل الدخول بحسابك Google / Gmail\n3) عدّل الإعلانات والمواقيت ورمضان وواتساب من جوالك فتتحدث شاشة التلفاز تلقائياً خلال ثوانٍ!",
                                    color = palette.ivory,
                                    fontFamily = fonts.body,
                                    fontSize = 12.sp,
                                    lineHeight = 19.sp
                                )
                                ToggleCard(
                                    label = "تفعيل المزامنة السحابية التلقائية (كل 15 ثانية)",
                                    checked = settings.cloudSyncEnabled,
                                    onToggle = { onUpdate(settings.copy(cloudSyncEnabled = !settings.cloudSyncEnabled)) },
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    TvActionCard(
                                        onClick = onOpenImamRemotePortal,
                                        containerColor = Color(0xFFD4AF37),
                                        modifier = Modifier.weight(1.2f)
                                    ) {
                                        Text(
                                            text = "📱 فتح لوحة تحكم الإمام (Gmail)",
                                            color = Color(0xFF062516),
                                            fontFamily = fonts.body,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 12.sp,
                                            maxLines = 1
                                        )
                                    }
                                    TvActionCard(
                                        onClick = onSyncCloudNow,
                                        containerColor = palette.cardActiveBg,
                                        modifier = Modifier.weight(0.9f)
                                    ) {
                                        Text(
                                            text = "🔄 مزامنة الآن",
                                            color = palette.goldBright,
                                            fontFamily = fonts.body,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp,
                                            maxLines = 1
                                        )
                                    }
                                    TvActionCard(
                                        onClick = {
                                            onUpdate(
                                                settings.copy(
                                                    cloudSyncCode = CloudSyncManager.generateMosqueSyncCode(),
                                                    cloudLastSyncedAt = 0L
                                                )
                                            )
                                        },
                                        containerColor = Color(0x66000000),
                                        modifier = Modifier.weight(0.9f)
                                    ) {
                                        Text(
                                            text = "🔑 رمز جديد",
                                            color = palette.ivory,
                                            fontFamily = fonts.body,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                            if (portalQr != null) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(Color.White)
                                        .padding(8.dp)
                                ) {
                                    Image(
                                        bitmap = portalQr.asImageBitmap(),
                                        contentDescription = "QR ربط جوال الإمام",
                                        modifier = Modifier.size(126.dp)
                                    )
                                    Text(
                                        text = "امسح بجوال الإمام\nللتحكم في الشاشة",
                                        color = Color(0xFF0A3D22),
                                        fontFamily = fonts.body,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.sp,
                                        textAlign = TextAlign.Center,
                                        lineHeight = 13.sp
                                    )
                                }
                            }
                        }
                    }

                    item { SectionHeader("🏛️ القاعدة المركزية لوزارة الشؤون الدينية ومديرية الولاية") }
                    item {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color(0xBB072D1B))
                                .border(1.5.dp, palette.gold.copy(alpha = 0.75f), RoundedCornerShape(14.dp))
                                .padding(12.dp)
                        ) {
                            Text(
                                text = "تتيح هذه الخاصية ربط المسجد بالقاعدة المركزية للوزارة (00) ومديرية الشؤون الدينية لولاية ${settings.wilayaName} (${String.format("%02d", settings.wilayaCode)}) لاستقبال البيانات الرسمية، توحيد قرار لجنة الأهلة، وقيمة زكاة الفطر تلقائياً.",
                                color = palette.ivory,
                                fontFamily = fonts.body,
                                fontSize = 12.sp
                            )
                            if (settings.centralOfficialAnnouncement.isNotBlank()) {
                                Text(
                                    text = "آخر بيان رسمي (${settings.centralDirectorateName.ifBlank { "المديرية" }}): ${settings.centralOfficialAnnouncement}",
                                    color = Color(0xFF9DF5B6),
                                    fontFamily = fonts.body,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
                            ToggleCard(
                                label = "تفعيل الاشتراك في القاعدة المركزية للوزارة ومديرية الولاية",
                                checked = settings.centralDirectorateSyncEnabled,
                                onToggle = {
                                    onUpdate(settings.copy(centralDirectorateSyncEnabled = !settings.centralDirectorateSyncEnabled))
                                },
                                modifier = Modifier.fillMaxWidth()
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                TvActionCard(
                                    onClick = onOpenMinistryCentralPortal,
                                    containerColor = Color(0xFFD4AF37),
                                    modifier = Modifier.weight(1.3f)
                                ) {
                                    Text(
                                        text = "🏛️ إنشاء / فتح القاعدة المركزية (للوزارة والمديرية)",
                                        color = Color(0xFF062516),
                                        fontFamily = fonts.body,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 12.sp,
                                        maxLines = 1
                                    )
                                }
                                TvActionCard(
                                    onClick = onSyncCentralNow,
                                    containerColor = palette.cardActiveBg,
                                    modifier = Modifier.weight(0.9f)
                                ) {
                                    Text(
                                        text = "🔄 تحديث البيانات الرسمية الآن",
                                        color = palette.goldBright,
                                        fontFamily = fonts.body,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }

                    item { SectionHeader("حمائم المسجد والربط الذكي عبر واتساب (مجاني 100%)") }
                    item {
                        SettingsTextField(
                            label = "رابط قناة أو مجموعة المسجد على واتساب (يُولّد لها رمز QR تلقائياً)",
                            value = settings.whatsappChannelUrl,
                            onValueChange = { onUpdate(settings.copy(whatsappChannelUrl = it.trim())) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    item {
                        SettingsTextField(
                            label = "رقم واتساب الإمام أو لجنة المسجد (مثال: 0696380965)",
                            value = settings.imamWhatsappPhone,
                            onValueChange = { onUpdate(settings.copy(imamWhatsappPhone = it.trim())) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    item {
                        SettingsTextField(
                            label = "🌟 لوحة شرف «فرسان القرآن وحمائم المسجد» (افصل الأسماء بفاصلة)",
                            value = settings.honorRollNames,
                            onValueChange = { onUpdate(settings.copy(honorRollNames = it)) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    item { SectionHeader("مسابقة المسجد اليومية (سؤال الإمام)") }
                    item {
                        SettingsTextField(
                            label = "سؤال المسجد اليومي (يظهر في الشريط السفلي وفي قسم المسابقة مع QR واتساب)",
                            value = settings.mosqueQuizQuestion,
                            onValueChange = { onUpdate(settings.copy(mosqueQuizQuestion = it)) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    item {
                        SettingsTextField(
                            label = "ملاحظة أو جائزة المسابقة",
                            value = settings.mosqueQuizHint,
                            onValueChange = { onUpdate(settings.copy(mosqueQuizHint = it)) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    item { SectionHeader("الوضع الرمضاني التلقائي والتراويح وزكاة الفطر") }
                    item {
                        ToggleCard(
                            label = "معاينة شريط الوضع الرمضاني الآن (يعمل تلقائياً طيلة شهر رمضان)",
                            checked = settings.ramadanModePreview,
                            onToggle = { onUpdate(settings.copy(ramadanModePreview = !settings.ramadanModePreview)) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            SettingsTextField(
                                label = "اسم إمام التراويح الليلة",
                                value = settings.taraweehImamName,
                                onValueChange = { onUpdate(settings.copy(taraweehImamName = it)) },
                                modifier = Modifier.weight(1f)
                            )
                            SettingsTextField(
                                label = "ورد التراويح (مثال: الحزب 1 و 2 — البقرة)",
                                value = settings.taraweehWirdLabel,
                                onValueChange = { onUpdate(settings.copy(taraweehWirdLabel = it)) },
                                modifier = Modifier.weight(1.3f)
                            )
                        }
                    }
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            MinuteStepper(
                                label = "صفحة بداية الورد في مصحف ورش",
                                value = settings.taraweehStartPage,
                                range = 1..604,
                                onChange = { onUpdate(settings.copy(taraweehStartPage = it)) },
                                modifier = Modifier.weight(1f)
                            )
                            SettingsTextField(
                                label = "قيمة زكاة الفطر (بيان الوزارة)",
                                value = settings.zakatFitrAmountDzd,
                                onValueChange = { onUpdate(settings.copy(zakatFitrAmountDzd = it)) },
                                modifier = Modifier.weight(1f)
                            )
                            SettingsTextField(
                                label = "وقت التهجد (العشر الأواخر)",
                                value = settings.tahajjudTimeText,
                                onValueChange = { onUpdate(settings.copy(tahajjudTimeText = it)) },
                                modifier = Modifier.weight(0.8f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionHeader(title: String) {
    val palette = LocalMasjidiPalette.current
    val fonts = LocalMasjidiFonts.current
    Text(
        text = "✦ $title",
        color = palette.goldBright,
        fontFamily = fonts.body,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 15.sp,
        modifier = Modifier.padding(top = 4.dp)
    )
}

@Composable
private fun SettingsTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalMasjidiPalette.current
    val fonts = LocalMasjidiFonts.current
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, color = palette.goldBright, fontFamily = fonts.body, fontSize = 12.sp) },
        singleLine = true,
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = Color.White,
            unfocusedTextColor = palette.ivory,
            focusedBorderColor = palette.goldBright,
            unfocusedBorderColor = palette.gold.copy(alpha = 0.5f),
            cursorColor = palette.goldBright
        ),
        modifier = modifier
    )
}

@Composable
private fun SelectorRow(
    label: String,
    value: String,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalMasjidiPalette.current
    val fonts = LocalMasjidiFonts.current
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0x55000000))
            .border(1.dp, palette.gold.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(label, color = palette.mutedText, fontFamily = fonts.body, fontSize = 12.sp)
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            TvActionCard(onClick = onPrev, padding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)) {
                Text("◀", color = palette.goldBright, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
            Text(
                text = value,
                color = Color.White,
                fontFamily = fonts.body,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                textAlign = TextAlign.Center,
                maxLines = 1,
                modifier = Modifier.weight(1f).padding(horizontal = 4.dp)
            )
            TvActionCard(onClick = onNext, padding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)) {
                Text("▶", color = palette.goldBright, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
        }
    }
}

@Composable
private fun MinuteStepper(
    label: String,
    value: Int,
    range: IntRange,
    onChange: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val sign = if (value > 0 && range.first < 0) "+" else ""
    SelectorRow(
        label = label,
        value = "$sign$value",
        onPrev = { onChange((value - 1).coerceIn(range)) },
        onNext = { onChange((value + 1).coerceIn(range)) },
        modifier = modifier
    )
}

@Composable
private fun ToggleCard(
    label: String,
    checked: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalMasjidiPalette.current
    val fonts = LocalMasjidiFonts.current
    TvActionCard(
        onClick = onToggle,
        containerColor = if (checked) palette.cardActiveBg else Color(0x55000000),
        borderColor = if (checked) palette.goldBright else palette.gold.copy(alpha = 0.35f),
        modifier = modifier
    ) {
        Text(
            text = (if (checked) "✅ " else "⬜ ") + label,
            color = if (checked) palette.goldBright else palette.mutedText,
            fontFamily = fonts.body,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            maxLines = 1
        )
    }
}

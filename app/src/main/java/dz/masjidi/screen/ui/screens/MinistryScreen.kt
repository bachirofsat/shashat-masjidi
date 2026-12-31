package dz.masjidi.screen.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dz.masjidi.screen.calc.HijriCalendarHelper
import dz.masjidi.screen.data.*
import dz.masjidi.screen.ui.components.TvActionCard
import dz.masjidi.screen.ui.components.Zellige3DIcon
import dz.masjidi.screen.ui.theme.LocalMasjidiFonts
import dz.masjidi.screen.ui.theme.LocalMasjidiPalette

private enum class MinistryTab(val label: String, val icon: ZelligeIconType) {
    SERVICES("شبكة الخدمات", ZelligeIconType.MOSQUE),
    ZAKAT_CALC("صندوق الزكاة والحاسبة", ZelligeIconType.ZAKAT),
    LAWS("القوانين والآداب", ZelligeIconType.SCALE),
    QANDUSI("الخط القندوسي", ZelligeIconType.MUSHAF)
}

private data class MinistryServiceItem(
    val id: String,
    val title: String,
    val iconType: ZelligeIconType,
    val officialUrl: String,
    val isFinancial: Boolean,
    val summary: String,
    val details: List<String>
)

@Composable
fun MinistryScreen(
    settings: MosqueSettings,
    onOpenCalendar: () -> Unit,
    onOpenExternalUrl: (String) -> Unit,
    onBack: () -> Unit
) {
    val palette = LocalMasjidiPalette.current
    val fonts = LocalMasjidiFonts.current
    val wilaya = remember(settings.wilayaCode) { AlgeriaCommunes.findWilaya(settings.wilayaCode) }
    val arabicDigits = settings.useArabicIndicDigits

    val services = remember(wilaya.name) {
        listOf(
            MinistryServiceItem(
                id = "calendar",
                title = "الرزنامة ومواقيت الصلاة",
                iconType = ZelligeIconType.CALENDAR,
                officialUrl = "https://www.marw.gov.dz",
                isFinancial = false,
                summary = "المواقيت الرسمية والرزنامة الهجرية والمناسبات الدينية الوطنية.",
                details = listOf(
                    "ضبط مواقيت الصلاة وفق المنهج الرسمي لوزارة الشؤون الدينية والأوقاف (الفجر 18°، العشاء 17°، العصر مالكي).",
                    "عرض الرزنامة الشهرية كاملة بالتاريخ الهجري والميلادي والمناسبات الدينية."
                )
            ),
            MinistryServiceItem(
                id = "adhan_dz",
                title = "تطبيق أذان الجزائر",
                iconType = ZelligeIconType.SPEAKER,
                officialUrl = "https://www.marw.gov.dz",
                isFinancial = false,
                summary = "التطبيق الرسمي لمواقيت الصلاة والأذان الصادر عن الوزارة.",
                details = listOf(
                    "المصدر الرسمي للمواقيت المعتمدة عبر 58 ولاية جزائرية.",
                    "يُنصح بمطابقة التعديل اليدوي للدقائق في شاشة المسجد مع رزنامة مديرية الولاية."
                )
            ),
            MinistryServiceItem(
                id = "zakat",
                title = "صندوق الزكاة",
                iconType = ZelligeIconType.ZAKAT,
                officialUrl = "https://www.marw.gov.dz",
                isFinancial = true,
                summary = "جمع وتوزيع الزكاة على مستحقيها وتمويل القرض الحسن عبر القنوات الرسمية.",
                details = listOf(
                    "متوفرة حاسبة زكاة المال (2.5%) مع إمكانية تحديث قيمة النصاب في تبويب «صندوق الزكاة والحاسبة».",
                    "الإيداع عبر الحسابات البريدية والبنكية الرسمية لصندوق الزكاة ولجان المساجد المعتمدة فقط."
                )
            ),
            MinistryServiceItem(
                id = "awqaf",
                title = "الأوقاف",
                iconType = ZelligeIconType.SCALE,
                officialUrl = "https://www.marw.gov.dz",
                isFinancial = true,
                summary = "حماية وتوثيق واستثمار الأملاك الوقفية وفق القانون 91-10.",
                details = listOf(
                    "توجيه عائدات الأوقاف لخدمة بيوت الله والمدارس القرآنية والعمل التضامني.",
                    "توثيق أي وقف يتم حصرياً لدى مصلحة الأوقاف بـ ${wilaya.directorateTitle}."
                )
            ),
            MinistryServiceItem(
                id = "hajj",
                title = "الحج والعمرة والقرعة",
                iconType = ZelligeIconType.CRESCENT,
                officialUrl = "https://onpo.dz",
                isFinancial = true,
                summary = "التسجيل في قرعة الحج ومرافقة الحجاج والمعتمرين مع الديوان الوطني للحج والعمرة.",
                details = listOf(
                    "متابعة مواعيد القرعة والتكوين الإرشادي والفحص الطبي والرحلات الرسمية.",
                    "دفع تكلفة الحج يتم حصرياً عبر الوكالات البنكية الرسمية المعتمدة وبوصل رسمي."
                )
            ),
            MinistryServiceItem(
                id = "fatwa",
                title = "الفتوى",
                iconType = ZelligeIconType.TASBIH,
                officialUrl = "https://www.marw.gov.dz",
                isFinancial = false,
                summary = "المجالس العلمية الولائية واللجنة الوزارية للفتوى.",
                details = listOf(
                    "إرشاد ديني منضبط بالمرجعية الدينية الوطنية الوسطية.",
                    "استقبال الأسئلة الشرعية عبر المجالس العلمية ومكاتب الفتوى بالمديريات الولائية."
                )
            ),
            MinistryServiceItem(
                id = "quranic_schools",
                title = "المدارس القرآنية",
                iconType = ZelligeIconType.MUSHAF,
                officialUrl = "https://www.marw.gov.dz",
                isFinancial = false,
                summary = "تحفيظ القرآن الكريم برواية ورش عن نافع وتعليم العلوم الشرعية.",
                details = listOf(
                    "الكتاتيب المسجدية والمدارس القرآنية والزوايا العلمية عبر كامل التراب الوطني.",
                    "تعليم الصغار والكبار أحكام التلاوة والتجويد وحفظ المتون."
                )
            ),
            MinistryServiceItem(
                id = "mosques_assoc",
                title = "المساجد والجمعيات الدينية",
                iconType = ZelligeIconType.MOSQUE,
                officialUrl = "https://www.marw.gov.dz",
                isFinancial = true,
                summary = "تأطير المساجد واللجان الدينية المسجدية وفق المرسوم 13-377 والقانون 12-06.",
                details = listOf(
                    "إصدار رخص بناء وترميم المساجد ومراقبة عمل الجمعيات الدينية المعتمدة.",
                    "كل تبرع لبناء أو صيانة المسجد يجب أن يكون عبر اللجنة الدينية المعتمدة وبوصل رسمي مرقّم."
                )
            ),
            MinistryServiceItem(
                id = "quran_week",
                title = "مسابقات وأسبوع القرآن",
                iconType = ZelligeIconType.MUSHAF,
                officialUrl = "https://www.marw.gov.dz",
                isFinancial = false,
                summary = "جائزة الجزائر الدولية لحفظ القرآن الكريم والأسبوع الوطني للقرآن الكريم.",
                details = listOf(
                    "المسابقات الولائية والوطنية لصغار الحفظة والكبار في الحفظ والتجويد والتفسير.",
                    "تنظيم الندوات العلمية والأسبوع الوطني للقرآن الكريم كل عام."
                )
            ),
            MinistryServiceItem(
                id = "national_ref",
                title = "المرجعية الدينية الوطنية",
                iconType = ZelligeIconType.QIBLA,
                officialUrl = "https://www.marw.gov.dz",
                isFinancial = false,
                summary = "العقيدة الأشعرية، الفقه المالكي، رواية ورش عن نافع، والتصوف السني.",
                details = listOf(
                    "ثوابت الأمة الجزائرية الجامعة التي تحفظ وحدة الصف والاعتدال.",
                    "إحياء تراث علماء الجزائر ومشايخها وأعلام الخط القندوسي المغاربي."
                )
            ),
            MinistryServiceItem(
                id = "directorates",
                title = "مديريات الولايات (58)",
                iconType = ZelligeIconType.SETTINGS,
                officialUrl = "https://www.marw.gov.dz",
                isFinancial = false,
                summary = "المرجع الرسمي لبيانات المساجد والمواقيت على مستوى كل ولاية.",
                details = listOf(
                    "المديرية الحالية لمسجدك: ${wilaya.directorateTitle}.",
                    "تشمل التغطية كافة الولايات الـ 58 من أدرار (01) إلى المنيعة (58)."
                )
            )
        )
    }

    var activeTab by remember { mutableStateOf(MinistryTab.SERVICES) }
    var selectedServiceId by remember { mutableStateOf(services.first().id) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // TOP MINISTRY BANNER IN QANDUSI CALLIGRAPHY
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(
                    Brush.horizontalGradient(
                        listOf(Color(0xFF07331E), Color(0xFF0E5233), Color(0xFF07331E))
                    )
                )
                .border(1.8.dp, palette.gold, RoundedCornerShape(14.dp))
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Zellige3DIcon(type = ZelligeIconType.MOSQUE, size = 40.dp)
                Column {
                    Text(
                        text = "وِزَارَةُ الشُّؤُونِ الدِّينِيَّةِ وَالأَوْقَافِ",
                        color = palette.goldBright,
                        fontFamily = fonts.calligraphic,
                        fontWeight = FontWeight.Bold,
                        fontSize = 23.sp
                    )
                    Text(
                        text = "${wilaya.directorateTitle} • marw.gov.dz",
                        color = palette.ivory,
                        fontFamily = fonts.body,
                        fontSize = 12.sp
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TvActionCard(onClick = onOpenCalendar, padding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)) {
                    Text("رزنامة الشهر", color = palette.goldBright, fontFamily = fonts.body, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
                TvActionCard(onClick = onBack, padding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)) {
                    Text("رجوع", color = palette.ivory, fontFamily = fonts.body, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }
        }

        // SUB-TABS
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            MinistryTab.entries.forEach { tab ->
                val selected = activeTab == tab
                TvActionCard(
                    onClick = { activeTab = tab },
                    containerColor = if (selected) palette.cardActiveBg else palette.cardBg,
                    borderColor = if (selected) palette.goldBright else palette.gold.copy(alpha = 0.4f),
                    padding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        Zellige3DIcon(type = tab.icon, size = 22.dp)
                        Text(
                            text = tab.label,
                            color = if (selected) palette.goldBright else palette.ivory,
                            fontFamily = fonts.body,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        // TAB BODY
        Box(modifier = Modifier.fillMaxWidth().weight(1f)) {
            when (activeTab) {
                MinistryTab.SERVICES -> {
                    val activeSvc = services.firstOrNull { it.id == selectedServiceId } ?: services.first()
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Services 3D-Icon Grid (11 services)
                        LazyVerticalGrid(
                            columns = GridCells.Adaptive(minSize = 155.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.weight(1.25f).fillMaxHeight()
                        ) {
                            items(services, key = { it.id }) { svc ->
                                val sel = svc.id == activeSvc.id
                                TvActionCard(
                                    onClick = { selectedServiceId = svc.id },
                                    containerColor = if (sel) palette.cardActiveBg else palette.cardBg,
                                    borderColor = if (sel) palette.goldBright else palette.gold.copy(alpha = 0.35f),
                                    padding = PaddingValues(8.dp),
                                    contentAlignment = Alignment.CenterStart
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Zellige3DIcon(type = svc.iconType, size = 34.dp)
                                        Text(
                                            text = svc.title,
                                            color = if (sel) palette.goldBright else palette.ivory,
                                            fontFamily = fonts.body,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp,
                                            maxLines = 2
                                        )
                                    }
                                }
                            }
                        }

                        // Details panel for selected service
                        Column(
                            modifier = Modifier
                                .weight(1.1f)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(16.dp))
                                .background(palette.cardBg)
                                .border(1.5.dp, palette.gold, RoundedCornerShape(16.dp))
                                .padding(14.dp)
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Zellige3DIcon(type = activeSvc.iconType, size = 44.dp)
                                Text(activeSvc.title, color = palette.goldBright, fontFamily = fonts.calligraphic, fontWeight = FontWeight.Bold, fontSize = 24.sp)
                            }
                            Text(activeSvc.summary, color = palette.ivory, fontFamily = fonts.body, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            activeSvc.details.forEach { pt ->
                                Text("✦ $pt", color = palette.mutedText, fontFamily = fonts.body, fontSize = 13.sp, lineHeight = 20.sp)
                            }

                            // Mandatory Financial Warning on every financial service
                            if (activeSvc.isFinancial) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(Color(0xDD8C1D18))
                                        .border(1.5.dp, Color(0xFFFFB3B0), RoundedCornerShape(12.dp))
                                        .padding(10.dp)
                                ) {
                                    Text(
                                        text = "🚨 تنبيه مالي رسمي: الدفع فقط عبر القنوات الرسمية وبوصل رسمي، والمرجع هو ${wilaya.directorateTitle}.",
                                        color = Color.White,
                                        fontFamily = fonts.body,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 12.sp
                                    )
                                }
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (activeSvc.id == "calendar") {
                                    TvActionCard(onClick = onOpenCalendar, containerColor = palette.cardActiveBg) {
                                        Text("فتح الرزنامة الآن", color = palette.goldBright, fontFamily = fonts.body, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    }
                                }
                                if (activeSvc.id == "zakat") {
                                    TvActionCard(onClick = { activeTab = MinistryTab.ZAKAT_CALC }, containerColor = palette.cardActiveBg) {
                                        Text("فتح حاسبة الزكاة 2.5%", color = palette.goldBright, fontFamily = fonts.body, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    }
                                }
                                TvActionCard(onClick = { onOpenExternalUrl(activeSvc.officialUrl) }, containerColor = Color(0xFF0E472C)) {
                                    Text("🌐 الرابط الرسمي", color = palette.ivory, fontFamily = fonts.body, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }

                MinistryTab.ZAKAT_CALC -> {
                    // Interactive Zakat Al-Mal 2.5% Calculator + Editable Nisab + Mandatory Financial Warning
                    var nisabText by remember { mutableStateOf("1105000") } // Editable Algerian Dinar Nisab (updated annually by MARW)
                    var amountText by remember { mutableStateOf("") }

                    val nisabVal = nisabText.toDoubleOrNull() ?: 0.0
                    val amountVal = amountText.toDoubleOrNull() ?: 0.0
                    val isAboveNisab = amountVal >= nisabVal && nisabVal > 0.0
                    val zakatDue = if (isAboveNisab) amountVal * 0.025 else 0.0

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(16.dp))
                            .background(palette.cardBg)
                            .border(1.5.dp, palette.gold, RoundedCornerShape(16.dp))
                            .padding(16.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xDD8C1D18))
                                .border(1.5.dp, Color(0xFFFFB3B0), RoundedCornerShape(12.dp))
                                .padding(10.dp)
                        ) {
                            Text(
                                text = "🚨 تنبيه رسمي: الدفع فقط عبر القنوات الرسمية (صندوق الزكاة / الحسابات الرسمية) وبوصل رسمي، والمرجع هو ${wilaya.directorateTitle}.",
                                color = Color.White,
                                fontFamily = fonts.body,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.sp
                            )
                        }

                        Text("حاسبة زكاة المال (2.5% — ربع العشر)", color = palette.goldBright, fontFamily = fonts.calligraphic, fontWeight = FontWeight.Bold, fontSize = 24.sp)

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            OutlinedTextField(
                                value = amountText,
                                onValueChange = { amountText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                                label = { Text("المبلغ المدّخر (دج) الذي حال عليه الحول", color = palette.goldBright, fontSize = 12.sp) },
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = palette.ivory,
                                    focusedBorderColor = palette.goldBright,
                                    unfocusedBorderColor = palette.gold.copy(alpha = 0.5f)
                                ),
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = nisabText,
                                onValueChange = { nisabText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                                label = { Text("نصاب الزكاة الحالي (دج — قابل للتحديث حسب بيان الوزارة)", color = palette.goldBright, fontSize = 12.sp) },
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = palette.ivory,
                                    focusedBorderColor = palette.goldBright,
                                    unfocusedBorderColor = palette.gold.copy(alpha = 0.5f)
                                ),
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (isAboveNisab) palette.cardActiveBg else Color(0x66000000))
                                .border(1.5.dp, if (isAboveNisab) palette.goldBright else palette.gold.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
                                .padding(14.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                if (amountVal <= 0.0) {
                                    Text("أدخل المبلغ المدّخر لحساب مقدار الزكاة الواجبة (2.5%).", color = palette.mutedText, fontFamily = fonts.body, fontSize = 14.sp)
                                } else if (!isAboveNisab) {
                                    Text("المبلغ أقل من النصاب المحدد حالياً — لا تجب فيه الزكاة.", color = Color(0xFFFFD54F), fontFamily = fonts.body, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                } else {
                                    Text("المبلغ بلغ النصاب — مقدار الزكاة الواجبة (2.5%):", color = palette.ivory, fontFamily = fonts.body, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Text(
                                        text = HijriCalendarHelper.formatDigits(String.format(java.util.Locale.US, "%,.2f دج", zakatDue), arabicDigits),
                                        color = palette.goldBright,
                                        fontFamily = fonts.numeric,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 28.sp
                                    )
                                }
                            }
                        }
                    }
                }

                MinistryTab.LAWS -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0xCC7A4E0B))
                                    .border(1.5.dp, palette.goldBright, RoundedCornerShape(12.dp))
                                    .padding(12.dp)
                            ) {
                                Text(
                                    text = "⚠️ ${IslamicContent.OFFICIAL_GAZETTE_NOTE}",
                                    color = Color.White,
                                    fontFamily = fonts.body,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                            }
                        }
                        items(IslamicContent.lawsList) { law ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(palette.cardBg)
                                    .border(1.2.dp, palette.gold.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(law.title, color = palette.goldBright, fontFamily = fonts.calligraphic, fontWeight = FontWeight.Bold, fontSize = 22.sp)
                                Text(law.reference, color = palette.gold, fontFamily = fonts.body, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                law.points.forEach { pt ->
                                    Text("• $pt", color = palette.ivory, fontFamily = fonts.body, fontSize = 14.sp)
                                }
                            }
                        }
                    }
                }

                MinistryTab.QANDUSI -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(18.dp))
                            .background(palette.cardBg)
                            .border(2.dp, palette.goldBright, RoundedCornerShape(18.dp))
                            .padding(20.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Zellige3DIcon(type = ZelligeIconType.MUSHAF, size = 50.dp)
                            Column {
                                Text(
                                    text = IslamicContent.QANDUSI_TITLE,
                                    color = palette.goldBright,
                                    fontFamily = fonts.calligraphic,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 28.sp
                                )
                                Text(
                                    text = "أبو عبد الله محمد بن القاسم القندوسي — ابن القنادسة بولاية بشار (القرن التاسع عشر)",
                                    color = palette.gold,
                                    fontFamily = fonts.body,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                            }
                        }
                        Text(
                            text = IslamicContent.QANDUSI_BIO,
                            color = palette.ivory,
                            fontFamily = fonts.body,
                            fontSize = 16.sp,
                            lineHeight = 26.sp
                        )
                        Text(
                            text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ — ﴿إِنَّ الصَّلَاةَ كَانَتْ عَلَى المُؤْمِنِينَ كِتَابًا مَوْقُوتًا﴾",
                            color = palette.goldBright,
                            fontFamily = fonts.calligraphic,
                            fontWeight = FontWeight.Bold,
                            fontSize = 24.sp
                        )
                    }
                }
            }
        }
    }
}

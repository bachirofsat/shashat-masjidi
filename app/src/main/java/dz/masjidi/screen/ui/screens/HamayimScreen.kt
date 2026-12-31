package dz.masjidi.screen.ui.screens

import android.graphics.Bitmap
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dz.masjidi.screen.calc.DailyPrayerTimes
import dz.masjidi.screen.calc.HijriCalendarHelper
import dz.masjidi.screen.calc.PrayerType
import dz.masjidi.screen.data.*
import dz.masjidi.screen.ui.components.TvActionCard
import dz.masjidi.screen.ui.components.Zellige3DIcon
import dz.masjidi.screen.ui.theme.LocalMasjidiFonts
import dz.masjidi.screen.ui.theme.LocalMasjidiPalette
import java.util.Calendar

private enum class HamayimTab(val label: String) {
    COMMUNITY("حمائم المسجد"),
    QURAN_CONTEST("مسابقة القرآن"),
    QUIZ("مسابقة الأسئلة"),
    RAMADAN("ركن رمضان")
}

@Composable
fun HamayimScreen(
    settings: MosqueSettings,
    nowCal: Calendar,
    todayPrayers: DailyPrayerTimes,
    hamayimRepo: HamayimRepository,
    onOpenMushafPage: (Int) -> Unit,
    onOpenExternalUrl: (String) -> Unit,
    onBack: () -> Unit
) {
    val palette = LocalMasjidiPalette.current
    val fonts = LocalMasjidiFonts.current
    val arabicDigits = settings.useArabicIndicDigits

    var activeTab by remember { mutableStateOf(HamayimTab.COMMUNITY) }
    var progress by remember { mutableStateOf(hamayimRepo.load()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        // Header bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(palette.topBarGreen)
                .border(1.5.dp, palette.gold, RoundedCornerShape(14.dp))
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Zellige3DIcon(type = ZelligeIconType.CRESCENT, size = 40.dp)
                Column {
                    Text(
                        text = "حمائم المسجد وركن رمضان — ${settings.mosqueName}",
                        color = palette.goldBright,
                        fontFamily = fonts.calligraphic,
                        fontWeight = FontWeight.Bold,
                        fontSize = 21.sp
                    )
                    Text(
                        text = "«ورجلٌ قلبه معلّقٌ في المساجد» — مواظبة، قرآن، مسابقات، وتواصل مع المسجد",
                        color = palette.ivory.copy(alpha = 0.85f),
                        fontFamily = fonts.body,
                        fontSize = 11.sp
                    )
                }
            }
            HamayimCard(onClick = onBack) {
                Text(
                    text = "رجوع",
                    color = palette.ivory,
                    fontFamily = fonts.body,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        // Tabs row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            HamayimTab.entries.forEach { tab ->
                val selected = tab == activeTab
                HamayimCard(
                    onClick = { activeTab = tab },
                    highlighted = selected,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = tab.label,
                        color = if (selected) palette.goldBright else palette.ivory,
                        fontFamily = fonts.body,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    )
                }
            }
        }

        Spacer(Modifier.height(8.dp))

        when (activeTab) {
            HamayimTab.COMMUNITY -> CommunityAndWhatsAppTab(
                settings = settings,
                progress = progress,
                arabicDigits = arabicDigits,
                onTogglePrayer = { prayer -> progress = hamayimRepo.toggleTodayPrayer(prayer) },
                onOpenExternalUrl = onOpenExternalUrl
            )

            HamayimTab.QURAN_CONTEST -> QuranContestTab(
                settings = settings,
                progress = progress,
                arabicDigits = arabicDigits,
                onSelectTrack = { id -> progress = hamayimRepo.selectTrack(id) },
                onAdjustUnits = { id, delta, max -> progress = hamayimRepo.adjustTrackUnits(id, delta, max) },
                onOpenMushafPage = onOpenMushafPage,
                onOpenExternalUrl = onOpenExternalUrl
            )

            HamayimTab.QUIZ -> QuizTab(
                settings = settings,
                progress = progress,
                arabicDigits = arabicDigits,
                onRecordAnswer = { id, correct -> progress = hamayimRepo.recordQuizAnswer(id, correct) },
                onResetQuiz = { progress = hamayimRepo.resetQuiz() },
                onOpenExternalUrl = onOpenExternalUrl
            )

            HamayimTab.RAMADAN -> RamadanCornerTab(
                settings = settings,
                nowCal = nowCal,
                todayPrayers = todayPrayers,
                arabicDigits = arabicDigits,
                onOpenMushafPage = onOpenMushafPage
            )
        }
    }
}

@Composable
private fun CommunityAndWhatsAppTab(
    settings: MosqueSettings,
    progress: HamayimProgress,
    arabicDigits: Boolean,
    onTogglePrayer: (PrayerType) -> Unit,
    onOpenExternalUrl: (String) -> Unit
) {
    val palette = LocalMasjidiPalette.current
    val fonts = LocalMasjidiFonts.current
    val fivePrayers = remember {
        listOf(PrayerType.FAJR, PrayerType.DHUHR, PrayerType.ASR, PrayerType.MAGHRIB, PrayerType.ISHA)
    }

    val channelQr: Bitmap? = remember(settings.whatsappChannelUrl) {
        if (settings.whatsappChannelUrl.isBlank()) null
        else QrGenerator.generateQrBitmap(settings.whatsappChannelUrl.trim(), sizePx = 260)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(bottom = 14.dp)
    ) {
        // 1. Personal Prayer Attendance Card (Private on device)
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(palette.cardBg)
                    .border(1.5.dp, palette.gold.copy(alpha = 0.7f), RoundedCornerShape(16.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "🕊️ دفتر مواظبتي في المسجد (خاص بك وحدك)",
                            color = palette.goldBright,
                            fontFamily = fonts.calligraphic,
                            fontWeight = FontWeight.Bold,
                            fontSize = 19.sp
                        )
                        Text(
                            text = "سجّل صلواتك في الجماعة لتشجيع نفسك — محفوظة محلياً بخصوصية تامة",
                            color = palette.ivory.copy(alpha = 0.8f),
                            fontFamily = fonts.body,
                            fontSize = 12.sp
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = HijriCalendarHelper.formatDigits("${progress.todayPrayers.size}/5", arabicDigits),
                            color = palette.goldBright,
                            fontFamily = fonts.numeric,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 22.sp
                        )
                        Text(
                            text = "صلوات اليوم",
                            color = palette.ivory.copy(alpha = 0.75f),
                            fontFamily = fonts.body,
                            fontSize = 11.sp
                        )
                    }
                }

                // 5 Prayer Check Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    fivePrayers.forEach { prayer ->
                        val checked = prayer in progress.todayPrayers
                        HamayimCard(
                            onClick = { onTogglePrayer(prayer) },
                            highlighted = checked,
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = if (checked) "✅" else "⬜",
                                    fontSize = 18.sp
                                )
                                Text(
                                    text = prayer.arabicName,
                                    color = if (checked) palette.goldBright else palette.ivory,
                                    fontFamily = fonts.calligraphic,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp
                                )
                            }
                        }
                    }
                }

                // Fajr Challenge Progress (7 / 21 / 40 days)
                val targetDays = when {
                    progress.fajrStreakDays < 7 -> 7
                    progress.fajrStreakDays < 21 -> 21
                    else -> 40
                }
                val ratio = (progress.fajrStreakDays.toFloat() / targetDays.toFloat()).coerceIn(0f, 1f)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0x55000000))
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "🌅 تحدي صلاة الفجر في المسجد (هدف $targetDays يوماً)",
                            color = palette.goldBright,
                            fontFamily = fonts.body,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                        Text(
                            text = HijriCalendarHelper.formatDigits(
                                "${progress.fajrStreakDays} يوم متتالٍ • المجموع: ${progress.totalMosquePrayers} صلاة",
                                arabicDigits
                            ),
                            color = palette.ivory,
                            fontFamily = fonts.body,
                            fontSize = 12.sp
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0x44FFFFFF))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(ratio)
                                .background(
                                    Brush.horizontalGradient(listOf(palette.gold, palette.goldBright))
                                )
                        )
                    }
                    if (progress.badges.isNotEmpty()) {
                        Text(
                            text = "الأوسمة المكتسبة: " + progress.badges.joinToString("  •  "),
                            color = Color(0xFF9DF5B6),
                            fontFamily = fonts.body,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }

        // 2. WhatsApp Smart Mosque Connection Card
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(palette.cardBg)
                    .border(1.5.dp, Color(0xFF25D366).copy(alpha = 0.7f), RoundedCornerShape(16.dp))
                    .padding(14.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "💬 التواصل مع «حمائم المسجد» عبر واتساب",
                        color = Color(0xFF8EF5B4),
                        fontFamily = fonts.calligraphic,
                        fontWeight = FontWeight.Bold,
                        fontSize = 19.sp
                    )
                    Text(
                        text = "انضم لقناة المسجد لمتابعة الدروس، حلقات القرآن، الإعلانات والجنائز — أو تواصل مباشرة مع إمام ولجنة المسجد.",
                        color = palette.ivory.copy(alpha = 0.88f),
                        fontFamily = fonts.body,
                        fontSize = 12.sp
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        HamayimCard(
                            onClick = {
                                if (settings.whatsappChannelUrl.isNotBlank()) {
                                    onOpenExternalUrl(settings.whatsappChannelUrl.trim())
                                }
                            },
                            highlighted = settings.whatsappChannelUrl.isNotBlank(),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = if (settings.whatsappChannelUrl.isNotBlank())
                                    "📢 انضم لقناة المسجد (واتساب)"
                                else
                                    "📢 رابط القناة (يُضاف من إعدادات الإمام)",
                                color = palette.ivory,
                                fontFamily = fonts.body,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                            )
                        }

                        HamayimCard(
                            onClick = {
                                val msg = "السلام عليكم ورحمة الله وبركاته، أتواصل معكم من تطبيق شاشة مسجدي (${settings.mosqueName}): "
                                onOpenExternalUrl(
                                    HamayimRepository.buildWhatsAppChatUrl(settings.imamWhatsappPhone, msg)
                                )
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = "✉️ اسأل إمامك / تواصل مع المسجد",
                                color = palette.goldBright,
                                fontFamily = fonts.body,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                            )
                        }
                    }

                    HamayimCard(
                        onClick = {
                            val summary = buildString {
                                appendLine("🕊️ بطاقة «حمائم المسجد» — ${settings.mosqueName}")
                                appendLine("• صلوات اليوم في المسجد: ${progress.todayPrayers.size}/5")
                                appendLine("• سلسلة صلاة الفجر: ${progress.fajrStreakDays} يوم متتالٍ")
                                appendLine("• إجمالي الصلوات المسجلة: ${progress.totalMosquePrayers} صلاة")
                                append("نسأل الله الثبات والقبول 🤲")
                            }
                            onOpenExternalUrl(
                                HamayimRepository.buildWhatsAppChatUrl(settings.imamWhatsappPhone, summary)
                            )
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "🏅 إرسال بطاقة المواظبة للشيخ / الإمام عبر واتساب",
                            color = palette.ivory,
                            fontFamily = fonts.body,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp)
                        )
                    }
                }

                if (channelQr != null) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White)
                            .padding(8.dp)
                    ) {
                        Image(
                            bitmap = channelQr.asImageBitmap(),
                            contentDescription = "QR قناة المسجد واتساب",
                            modifier = Modifier.size(110.dp)
                        )
                        Text(
                            text = "امسح للانضمام\nلقناة المسجد",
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

        // 3. Honor Roll Card (Fursan Al-Quran & Hamayim Al-Masjid)
        if (settings.honorRollNames.isNotBlank()) {
            item {
                val names = settings.honorRollNames
                    .split("\n", "،", ",")
                    .map { it.trim() }
                    .filter { it.isNotEmpty() }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xCC0A3A22))
                        .border(1.5.dp, palette.goldBright, RoundedCornerShape(16.dp))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "🌟 لوحة شرف «فرسان القرآن وحمائم المسجد»",
                        color = palette.goldBright,
                        fontFamily = fonts.calligraphic,
                        fontWeight = FontWeight.Bold,
                        fontSize = 19.sp
                    )
                    Text(
                        text = names.joinToString("   ✦   ") { "🏅 $it" },
                        color = palette.ivory,
                        fontFamily = fonts.body,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        lineHeight = 24.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun QuranContestTab(
    settings: MosqueSettings,
    progress: HamayimProgress,
    arabicDigits: Boolean,
    onSelectTrack: (String) -> Unit,
    onAdjustUnits: (String, Int, Int) -> Unit,
    onOpenMushafPage: (Int) -> Unit,
    onOpenExternalUrl: (String) -> Unit
) {
    val palette = LocalMasjidiPalette.current
    val fonts = LocalMasjidiFonts.current
    val selectedTrack = RamadanQuizBank.quranTracks.firstOrNull { it.id == progress.selectedTrackId }
        ?: RamadanQuizBank.quranTracks.first()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(bottom = 14.dp)
    ) {
        // Tonight's Taraweeh Wird Banner
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xCC093A23))
                    .border(1.5.dp, palette.goldBright, RoundedCornerShape(16.dp))
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "📖 ورد التراويح والمراجعة الليلي",
                        color = palette.goldBright,
                        fontFamily = fonts.calligraphic,
                        fontWeight = FontWeight.Bold,
                        fontSize = 19.sp
                    )
                    Text(
                        text = settings.taraweehWirdLabel.ifBlank { "الحزب 1 و 2 — سورة البقرة" } +
                            if (settings.taraweehImamName.isNotBlank()) "  •  بإمامة: ${settings.taraweehImamName}" else "",
                        color = palette.ivory,
                        fontFamily = fonts.body,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
                HamayimCard(
                    onClick = { onOpenMushafPage(settings.taraweehStartPage) },
                    highlighted = true
                ) {
                    Text(
                        text = "افتح في مصحف ورش ←",
                        color = palette.goldBright,
                        fontFamily = fonts.body,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }
        }

        // Track selector grid
        item {
            Text(
                text = "اختر مسار الحفظ والمراجعة في مسابقة المسجد:",
                color = palette.goldBright,
                fontFamily = fonts.body,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                RamadanQuizBank.quranTracks.forEach { track ->
                    val active = track.id == selectedTrack.id
                    HamayimCard(
                        onClick = { onSelectTrack(track.id) },
                        highlighted = active,
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = track.title,
                                color = if (active) palette.goldBright else palette.ivory,
                                fontFamily = fonts.body,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = track.subtitle,
                                color = palette.ivory.copy(alpha = 0.72f),
                                fontFamily = fonts.body,
                                fontSize = 10.sp,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }

        // Active track progress & actions
        item {
            val done = progress.trackCompletedUnits.coerceIn(0, selectedTrack.totalUnits)
            val pct = ((done * 100f) / selectedTrack.totalUnits.coerceAtLeast(1)).toInt()
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(palette.cardBg)
                    .border(1.5.dp, palette.gold.copy(alpha = 0.7f), RoundedCornerShape(16.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = selectedTrack.title,
                            color = palette.goldBright,
                            fontFamily = fonts.calligraphic,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp
                        )
                        Text(
                            text = HijriCalendarHelper.formatDigits(
                                "أتممت $done من ${selectedTrack.totalUnits} ${selectedTrack.unitLabel} ($pct%)",
                                arabicDigits
                            ),
                            color = palette.ivory,
                            fontFamily = fonts.body,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        HamayimCard(onClick = { onAdjustUnits(selectedTrack.id, -1, selectedTrack.totalUnits) }) {
                            Text(
                                text = "− 1",
                                color = palette.ivory,
                                fontFamily = fonts.numeric,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        HamayimCard(
                            onClick = { onAdjustUnits(selectedTrack.id, +1, selectedTrack.totalUnits) },
                            highlighted = true
                        ) {
                            Text(
                                text = "+ 1 ${selectedTrack.unitLabel}",
                                color = palette.goldBright,
                                fontFamily = fonts.body,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(12.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color(0x44FFFFFF))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth((done.toFloat() / selectedTrack.totalUnits.coerceAtLeast(1)).coerceIn(0f, 1f))
                            .background(Brush.horizontalGradient(listOf(palette.gold, Color(0xFF4ADE80))))
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HamayimCard(
                        onClick = { onOpenMushafPage(selectedTrack.startPageWarsh) },
                        highlighted = true,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "📖 افتح بداية المسار في مصحف ورش (ص ${selectedTrack.startPageWarsh})",
                            color = palette.goldBright,
                            fontFamily = fonts.body,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp)
                        )
                    }

                    HamayimCard(
                        onClick = {
                            val msg = buildString {
                                appendLine("📖 طلب استظهار — مسابقة حفظ القرآن (${settings.mosqueName})")
                                appendLine("• المسار: ${selectedTrack.title}")
                                appendLine("• المنجز حتى الآن: $done / ${selectedTrack.totalUnits} ${selectedTrack.unitLabel}")
                                append("السلام عليكم شيخنا، أنا جاهز للاستظهار والتسميع في الحلقة القادمة بإذن الله.")
                            }
                            onOpenExternalUrl(
                                HamayimRepository.buildWhatsAppChatUrl(settings.imamWhatsappPhone, msg)
                            )
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "🎤 أنا جاهز للاستظهار (إرسال للشيخ واتساب)",
                            color = Color(0xFF8EF5B4),
                            fontFamily = fonts.body,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QuizTab(
    settings: MosqueSettings,
    progress: HamayimProgress,
    arabicDigits: Boolean,
    onRecordAnswer: (Int, Boolean) -> Unit,
    onResetQuiz: () -> Unit,
    onOpenExternalUrl: (String) -> Unit
) {
    val palette = LocalMasjidiPalette.current
    val fonts = LocalMasjidiFonts.current

    var selectedLevel by remember { mutableStateOf(QuizLevel.ADULTS) }
    val levelQuestions = remember(selectedLevel) { RamadanQuizBank.questionsForLevel(selectedLevel) }
    var qIndex by remember(selectedLevel) { mutableIntStateOf(0) }
    var selectedOption by remember(selectedLevel, qIndex) { mutableIntStateOf(-1) }

    // Imam's Mosque Question answer state (for Phone touch)
    var participantName by remember { mutableStateOf("") }
    var participantAnswer by remember { mutableStateOf("") }

    val mosqueQuizWaUrl = remember(settings.mosqueQuizQuestion, settings.imamWhatsappPhone, settings.mosqueName) {
        if (settings.mosqueQuizQuestion.isBlank()) ""
        else HamayimRepository.buildWhatsAppChatUrl(
            settings.imamWhatsappPhone,
            "🕌 مشاركة في مسابقة ${settings.mosqueName}\nالسؤال: ${settings.mosqueQuizQuestion}\nالاسم: \nالإجابة: "
        )
    }
    val mosqueQuizQr: Bitmap? = remember(mosqueQuizWaUrl) {
        if (mosqueQuizWaUrl.isBlank()) null
        else QrGenerator.generateQrBitmap(mosqueQuizWaUrl, sizePx = 220)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(bottom = 14.dp)
    ) {
        // 1. Imam's Custom Mosque Daily Question (if configured)
        if (settings.mosqueQuizQuestion.isNotBlank()) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xCC0D3F26))
                        .border(1.5.dp, palette.goldBright, RoundedCornerShape(16.dp))
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "🏆 سؤال المسجد اليومي (بإشراف الإمام)",
                            color = palette.goldBright,
                            fontFamily = fonts.calligraphic,
                            fontWeight = FontWeight.Bold,
                            fontSize = 19.sp
                        )
                        Text(
                            text = settings.mosqueQuizQuestion,
                            color = palette.ivory,
                            fontFamily = fonts.body,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                        if (settings.mosqueQuizHint.isNotBlank()) {
                            Text(
                                text = "🎁 ${settings.mosqueQuizHint}",
                                color = Color(0xFF9DF5B6),
                                fontFamily = fonts.body,
                                fontSize = 12.sp
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = participantName,
                                onValueChange = { participantName = it },
                                label = { Text("اسمك", fontFamily = fonts.body, fontSize = 11.sp) },
                                singleLine = true,
                                modifier = Modifier.weight(1f),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = palette.ivory,
                                    unfocusedTextColor = palette.ivory,
                                    focusedBorderColor = palette.goldBright,
                                    unfocusedBorderColor = palette.gold.copy(alpha = 0.5f)
                                )
                            )
                            OutlinedTextField(
                                value = participantAnswer,
                                onValueChange = { participantAnswer = it },
                                label = { Text("إجابتك", fontFamily = fonts.body, fontSize = 11.sp) },
                                singleLine = true,
                                modifier = Modifier.weight(1.4f),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = palette.ivory,
                                    unfocusedTextColor = palette.ivory,
                                    focusedBorderColor = palette.goldBright,
                                    unfocusedBorderColor = palette.gold.copy(alpha = 0.5f)
                                )
                            )
                        }
                        HamayimCard(
                            onClick = {
                                val msg = buildString {
                                    appendLine("🕌 مشاركة في مسابقة ${settings.mosqueName}")
                                    appendLine("• السؤال: ${settings.mosqueQuizQuestion}")
                                    appendLine("• الاسم: ${participantName.ifBlank { "(اكتب اسمك)" }}")
                                    append("• الإجابة: ${participantAnswer.ifBlank { "(اكتب إجابتك)" }}")
                                }
                                onOpenExternalUrl(
                                    HamayimRepository.buildWhatsAppChatUrl(settings.imamWhatsappPhone, msg)
                                )
                            },
                            highlighted = true,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "📤 إرسال الإجابة للجنة المسجد عبر واتساب",
                                color = palette.goldBright,
                                fontFamily = fonts.body,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                            )
                        }
                    }

                    if (mosqueQuizQr != null) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.White)
                                .padding(8.dp)
                        ) {
                            Image(
                                bitmap = mosqueQuizQr.asImageBitmap(),
                                contentDescription = "QR إجابة سؤال المسجد",
                                modifier = Modifier.size(105.dp)
                            )
                            Text(
                                text = "امسح بهاتفك\nوأرسل إجابتك",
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
        }

        // 2. Built-in Offline Quiz Bank (Kids + Adults)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    QuizLevel.entries.forEach { lvl ->
                        HamayimCard(
                            onClick = { selectedLevel = lvl },
                            highlighted = selectedLevel == lvl
                        ) {
                            Text(
                                text = "🎯 ${lvl.arabicLabel}",
                                color = if (selectedLevel == lvl) palette.goldBright else palette.ivory,
                                fontFamily = fonts.body,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = HijriCalendarHelper.formatDigits(
                            "النقاط: ${progress.quizScore} • السؤال ${qIndex + 1}/${levelQuestions.size}",
                            arabicDigits
                        ),
                        color = palette.goldBright,
                        fontFamily = fonts.body,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                    HamayimCard(onClick = {
                        onResetQuiz()
                        qIndex = 0
                        selectedOption = -1
                    }) {
                        Text(
                            text = "إعادة",
                            color = palette.ivory,
                            fontFamily = fonts.body,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }
        }

        item {
            val q = levelQuestions[qIndex.coerceIn(0, levelQuestions.lastIndex)]
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(palette.cardBg)
                    .border(1.5.dp, palette.gold.copy(alpha = 0.7f), RoundedCornerShape(16.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "التصنيف: ${q.category} • (${q.level.arabicLabel})",
                    color = palette.gold,
                    fontFamily = fonts.body,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
                Text(
                    text = q.question,
                    color = palette.ivory,
                    fontFamily = fonts.calligraphic,
                    fontWeight = FontWeight.Bold,
                    fontSize = 21.sp,
                    lineHeight = 30.sp
                )

                // 2x2 Options Grid
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    for (row in 0..1) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            for (col in 0..1) {
                                val idx = row * 2 + col
                                if (idx < q.options.size) {
                                    val isChosen = selectedOption == idx
                                    val isCorrect = idx == q.correctIndex
                                    val prefix = when {
                                        selectedOption == -1 -> "${idx + 1}. "
                                        isCorrect -> "✅ "
                                        isChosen -> "❌ "
                                        else -> "${idx + 1}. "
                                    }
                                    HamayimCard(
                                        onClick = {
                                            if (selectedOption == -1) {
                                                selectedOption = idx
                                                onRecordAnswer(q.id, idx == q.correctIndex)
                                            }
                                        },
                                        highlighted = selectedOption != -1 && isCorrect,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(
                                            text = "$prefix${q.options[idx]}",
                                            color = when {
                                                selectedOption != -1 && isCorrect -> Color(0xFF8EF5B4)
                                                selectedOption != -1 && isChosen -> Color(0xFFFF8A80)
                                                else -> palette.ivory
                                            },
                                            fontFamily = fonts.body,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 6.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                if (selectedOption != -1) {
                    val right = selectedOption == q.correctIndex
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (right) Color(0x55166534) else Color(0x557F1D1D))
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = if (right) "🎉 إجابة صحيحة! أحسنت وبارك الله فيك" else "💡 الإجابة الصحيحة: ${q.options[q.correctIndex]}",
                            color = if (right) Color(0xFF9DF5B6) else palette.goldBright,
                            fontFamily = fonts.body,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Text(
                            text = "الفائدة: ${q.explanation}",
                            color = palette.ivory,
                            fontFamily = fonts.body,
                            fontSize = 13.sp
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    HamayimCard(onClick = {
                        qIndex = if (qIndex > 0) qIndex - 1 else levelQuestions.lastIndex
                        selectedOption = -1
                    }) {
                        Text(
                            text = "→ السؤال السابق",
                            color = palette.ivory,
                            fontFamily = fonts.body,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                        )
                    }
                    HamayimCard(
                        onClick = {
                            qIndex = (qIndex + 1) % levelQuestions.size
                            selectedOption = -1
                        },
                        highlighted = true
                    ) {
                        Text(
                            text = "السؤال التالي ←",
                            color = palette.goldBright,
                            fontFamily = fonts.body,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RamadanCornerTab(
    settings: MosqueSettings,
    nowCal: Calendar,
    todayPrayers: DailyPrayerTimes,
    arabicDigits: Boolean,
    onOpenMushafPage: (Int) -> Unit
) {
    val palette = LocalMasjidiPalette.current
    val fonts = LocalMasjidiFonts.current

    val nowSec = nowCal.get(Calendar.HOUR_OF_DAY) * 3600 +
        nowCal.get(Calendar.MINUTE) * 60 +
        nowCal.get(Calendar.SECOND)
    val fajrSec = todayPrayers.fajrMinutes * 60
    val maghribSec = todayPrayers.maghribMinutes * 60

    val isFastingDaytime = nowSec in fajrSec until maghribSec
    val remainingSec = if (isFastingDaytime) {
        maghribSec - nowSec
    } else if (nowSec < fajrSec) {
        fajrSec - nowSec
    } else {
        (24 * 3600 - nowSec) + fajrSec
    }
    val remH = remainingSec / 3600
    val remM = (remainingSec % 3600) / 60
    val remS = remainingSec % 60
    val countdownText = HijriCalendarHelper.formatDigits(
        String.format("%02d:%02d:%02d", remH, remM, remS),
        arabicDigits
    )

    val hijri = remember(nowCal.get(Calendar.DAY_OF_YEAR), settings.hijriDayOffset) {
        HijriCalendarHelper.gregorianToHijri(
            nowCal.get(Calendar.YEAR),
            nowCal.get(Calendar.MONTH) + 1,
            nowCal.get(Calendar.DAY_OF_MONTH),
            settings.hijriDayOffset
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(bottom = 14.dp)
    ) {
        // Iftar / Imsak live countdown
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color(0xDD06341E), Color(0xDD0D5130), Color(0xDD06341E))
                        )
                    )
                    .border(2.dp, palette.goldBright, RoundedCornerShape(18.dp))
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = if (hijri.month == 9)
                        "🌙 رمضان كريم — اليوم ${hijri.day} من شهر رمضان ${hijri.year}هـ"
                    else
                        "🌙 ركن شهر رمضان المبارك (يُفعّل تلقائياً طيلة الشهر الفضيل)",
                    color = palette.goldBright,
                    fontFamily = fonts.calligraphic,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = if (isFastingDaytime) "المتبقي على أذان المغرب (الإفطار)" else "المتبقي على أذان الفجر (الإمساك)",
                    color = palette.ivory,
                    fontFamily = fonts.body,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
                Text(
                    text = countdownText,
                    color = palette.goldBright,
                    fontFamily = fonts.numeric,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 38.sp
                )
                Text(
                    text = HijriCalendarHelper.formatDigits(
                        "الإمساك (الفجر): ${todayPrayers.formatTime(PrayerType.FAJR)}   ✦   الإفطار (المغرب): ${todayPrayers.formatTime(PrayerType.MAGHRIB)}",
                        arabicDigits
                    ),
                    color = palette.ivory.copy(alpha = 0.9f),
                    fontFamily = fonts.body,
                    fontSize = 13.sp
                )
            }
        }

        // Taraweeh + Zakat al-Fitr + Tahajjud cards
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Taraweeh Card
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(palette.cardBg)
                        .border(1.2.dp, palette.gold.copy(alpha = 0.65f), RoundedCornerShape(14.dp))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "🕌 صلاة التراويح الليلة",
                        color = palette.goldBright,
                        fontFamily = fonts.calligraphic,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                    Text(
                        text = "الورد: ${settings.taraweehWirdLabel.ifBlank { "الحزب 1 و 2" }}",
                        color = palette.ivory,
                        fontFamily = fonts.body,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                    if (settings.taraweehImamName.isNotBlank()) {
                        Text(
                            text = "إمام التراويح: ${settings.taraweehImamName}",
                            color = Color(0xFF9DF5B6),
                            fontFamily = fonts.body,
                            fontSize = 13.sp
                        )
                    }
                    HamayimCard(
                        onClick = { onOpenMushafPage(settings.taraweehStartPage) },
                        highlighted = true,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "📖 افتح الورد في مصحف ورش",
                            color = palette.goldBright,
                            fontFamily = fonts.body,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp)
                        )
                    }
                }

                // Zakat al-Fitr Card
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(palette.cardBg)
                        .border(1.2.dp, palette.gold.copy(alpha = 0.65f), RoundedCornerShape(14.dp))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "🤲 زكاة الفطر الرسمية",
                        color = palette.goldBright,
                        fontFamily = fonts.calligraphic,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                    Text(
                        text = settings.zakatFitrAmountDzd.ifBlank { "150 دج" } + " عن كل فرد",
                        color = Color(0xFF9DF5B6),
                        fontFamily = fonts.body,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 18.sp
                    )
                    Text(
                        text = "المرجع الرسمي: بيان وزارة الشؤون الدينية والأوقاف. يُرجى الدفع عبر صندوق الزكاة واللجان الرسمية للمسجد بوصل رسمي.",
                        color = palette.ivory.copy(alpha = 0.8f),
                        fontFamily = fonts.body,
                        fontSize = 11.sp
                    )
                }

                // Tahajjud & Last 10 Nights Card
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(palette.cardBg)
                        .border(1.2.dp, palette.gold.copy(alpha = 0.65f), RoundedCornerShape(14.dp))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "✨ العشر الأواخر والتهجد",
                        color = palette.goldBright,
                        fontFamily = fonts.calligraphic,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                    Text(
                        text = "وقت صلاة التهجد: ${HijriCalendarHelper.formatDigits(settings.tahajjudTimeText.ifBlank { "02:30" }, arabicDigits)}",
                        color = palette.goldBright,
                        fontFamily = fonts.body,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    Text(
                        text = "«اللهم إنك عفو تحب العفو فاعف عني» — تحرّوا ليلة القدر في الوتر من العشر الأواخر.",
                        color = palette.ivory.copy(alpha = 0.85f),
                        fontFamily = fonts.body,
                        fontSize = 11.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun HamayimCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    highlighted: Boolean = false,
    content: @Composable BoxScope.() -> Unit
) {
    val palette = LocalMasjidiPalette.current
    TvActionCard(
        onClick = onClick,
        modifier = modifier,
        containerColor = if (highlighted) palette.cardActiveBg else palette.cardBg,
        borderColor = if (highlighted) palette.goldBright else palette.gold.copy(alpha = 0.45f),
        content = content
    )
}

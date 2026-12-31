package dz.masjidi.screen.ui.screens

import android.graphics.Bitmap
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.key.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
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

data class PrayerCountdownState(
    val nextPrayer: PrayerType,
    val countdownSeconds: Int,
    val isIqamaCountdown: Boolean,
    val activeIqamaPrayer: PrayerType? = null,
    val isPreAdhanWarning: Boolean = false
)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MainPrayerScreen(
    settings: MosqueSettings,
    nowCal: Calendar,
    todayPrayers: DailyPrayerTimes,
    countdownState: PrayerCountdownState,
    onOpenQibla: () -> Unit,
    onOpenQuran: () -> Unit,
    onOpenHamayim: () -> Unit,
    onOpenMinistry: () -> Unit,
    onOpenCalendar: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenImamLogin: () -> Unit
) {
    val palette = LocalMasjidiPalette.current
    val fonts = LocalMasjidiFonts.current
    val arabicDigits = settings.useArabicIndicDigits

    val hijriToday = remember(
        nowCal.get(Calendar.DAY_OF_YEAR),
        nowCal.get(Calendar.YEAR),
        settings.hijriDayOffset
    ) {
        HijriCalendarHelper.gregorianToHijri(
            nowCal.get(Calendar.YEAR),
            nowCal.get(Calendar.MONTH) + 1,
            nowCal.get(Calendar.DAY_OF_MONTH),
            settings.hijriDayOffset
        )
    }
    val isRamadanActive = hijriToday.month == 9 || settings.ramadanModePreview

    val bannerDate = remember(
        nowCal.get(Calendar.DAY_OF_YEAR),
        nowCal.get(Calendar.YEAR),
        settings.hijriDayOffset,
        arabicDigits
    ) {
        HijriCalendarHelper.formatFullBannerDate(nowCal, settings.hijriDayOffset, arabicDigits)
    }

    val hour = nowCal.get(Calendar.HOUR_OF_DAY)
    val minute = nowCal.get(Calendar.MINUTE)
    val second = nowCal.get(Calendar.SECOND)
    val clockHm = HijriCalendarHelper.formatDigits(String.format("%02d:%02d", hour, minute), arabicDigits)
    val clockSec = HijriCalendarHelper.formatDigits(String.format(":%02d", second), arabicDigits)

    // Generate QR bitmap locally whenever download link, landing URL, coordinates, or prayers change
    val qrBitmap: Bitmap? = remember(
        settings.appDownloadUrl,
        settings.landingPageBaseUrl,
        settings.mosqueName,
        settings.latitude,
        settings.longitude,
        settings.showQrCode,
        todayPrayers
    ) {
        if (!settings.showQrCode) null
        else QrGenerator.generateQrBitmap(
            QrGenerator.buildWorshipperQrUrl(settings, todayPrayers),
            sizePx = 320
        )
    }

    // Build ticker string
    val tickerText = remember(
        settings.announcements,
        settings.showAdhkar,
        settings.showHadith,
        settings.mosqueQuizQuestion,
        settings.honorRollNames,
        settings.centralOfficialAnnouncement,
        settings.centralDirectorateName,
        settings.centralRamadanBanner
    ) {
        val parts = mutableListOf<String>()
        if (settings.centralDirectorateSyncEnabled && settings.centralOfficialAnnouncement.isNotBlank()) {
            val issuer = settings.centralDirectorateName.ifBlank { "وزارة الشؤون الدينية والمديرية" }
            parts.add("🏛️ بيان رسمي ($issuer): ${settings.centralOfficialAnnouncement.trim()}")
        }
        if (settings.centralDirectorateSyncEnabled && settings.centralRamadanBanner.isNotBlank()) {
            parts.add("🌙 إشعار رسمي: ${settings.centralRamadanBanner.trim()}")
        }
        if (settings.announcements.isNotBlank()) parts.add("📢 ${settings.announcements.trim()}")
        if (settings.mosqueQuizQuestion.isNotBlank()) parts.add("🏆 سؤال المسجد اليومي: ${settings.mosqueQuizQuestion.trim()}")
        if (settings.honorRollNames.isNotBlank()) {
            val cleanHonor = settings.honorRollNames.replace("\n", " • ").trim()
            parts.add("🌟 لوحة شرف فرسان القرآن وحمائم المسجد: $cleanHonor")
        }
        if (settings.showAdhkar) parts.addAll(IslamicContent.adhkarList.map { "📿 $it" })
        if (settings.showHadith) parts.addAll(IslamicContent.hadithList.map { "📖 $it" })
        if (parts.isEmpty()) "مرحباً بكم في ${settings.mosqueName}"
        else parts.joinToString("   ✦   ")
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isCompact = maxWidth < 760.dp

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = if (isCompact) 8.dp else 18.dp, vertical = if (isCompact) 6.dp else 12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // 1. TOP MINISTRY DARK GREEN BAR
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                palette.topBarGreen,
                                Color(0xFF0B462B),
                                palette.topBarGreen
                            )
                        )
                    )
                    .border(1.5.dp, palette.gold.copy(alpha = 0.7f), RoundedCornerShape(14.dp))
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = bannerDate,
                    color = palette.ivory,
                    fontFamily = fonts.body,
                    fontWeight = FontWeight.Bold,
                    fontSize = if (isCompact) 11.sp else 16.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                Spacer(Modifier.width(6.dp))

                // Quick Navigation Bar (TV Remote D-Pad + Touch)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TopNavButton(
                        label = if (isCompact) "حمائم" else "حمائم ورمضان",
                        iconType = ZelligeIconType.CRESCENT,
                        compact = isCompact,
                        onClick = onOpenHamayim
                    )
                    TopNavButton(
                        label = "المصحف",
                        iconType = ZelligeIconType.MUSHAF,
                        compact = isCompact,
                        onClick = onOpenQuran
                    )
                    TopNavButton(
                        label = "القبلة",
                        iconType = ZelligeIconType.QIBLA,
                        compact = isCompact,
                        onClick = onOpenQibla
                    )
                    TopNavButton(
                        label = if (isCompact) "الوزارة" else "الشؤون الدينية",
                        iconType = ZelligeIconType.MOSQUE,
                        compact = isCompact,
                        onClick = onOpenMinistry
                    )
                    TopNavButton(
                        label = "الرزنامة",
                        iconType = ZelligeIconType.CALENDAR,
                        compact = isCompact,
                        onClick = onOpenCalendar
                    )
                    TopNavButton(
                        label = "الإعدادات",
                        iconType = ZelligeIconType.SETTINGS,
                        compact = isCompact,
                        onClick = onOpenSettings
                    )
                }
            }

            // Automatic Ramadan Mode Strip (Active during Ramadan month 9 or when previewed in Settings)
            if (isRamadanActive) {
                val nowSec = hour * 3600 + minute * 60 + second
                val fajrSec = todayPrayers.fajrMinutes * 60
                val maghribSec = todayPrayers.maghribMinutes * 60
                val isFastingDay = nowSec in fajrSec until maghribSec
                val remSec = if (isFastingDay) maghribSec - nowSec
                else if (nowSec < fajrSec) fajrSec - nowSec
                else (24 * 3600 - nowSec) + fajrSec
                val remStr = HijriCalendarHelper.formatDigits(
                    String.format("%02d:%02d:%02d", remSec / 3600, (remSec % 3600) / 60, remSec % 60),
                    arabicDigits
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xCC5A3C06))
                        .border(1.dp, palette.goldBright, RoundedCornerShape(10.dp))
                        .padding(horizontal = 12.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isFastingDay) "🌙 المتبقي للإفطار: $remStr" else "🌙 المتبقي للإمساك: $remStr",
                        color = palette.goldBright,
                        fontFamily = fonts.body,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = if (isCompact) 11.sp else 14.sp,
                        maxLines = 1
                    )
                    Text(
                        text = "📖 ورد التراويح: ${settings.taraweehWirdLabel.ifBlank { "الحزب 1 و 2" }}" +
                            if (settings.taraweehImamName.isNotBlank()) " (${settings.taraweehImamName})" else "",
                        color = palette.ivory,
                        fontFamily = fonts.body,
                        fontWeight = FontWeight.Bold,
                        fontSize = if (isCompact) 10.sp else 13.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 8.dp).weight(1f, fill = false)
                    )
                    Text(
                        text = "🤲 زكاة الفطر: ${settings.zakatFitrAmountDzd.ifBlank { "150 دج" }}",
                        color = Color(0xFF9DF5B6),
                        fontFamily = fonts.body,
                        fontWeight = FontWeight.Bold,
                        fontSize = if (isCompact) 10.sp else 13.sp,
                        maxLines = 1
                    )
                }
            }

            // 2. CENTER HERO: BASMALA, MOSQUE NAME, BIG CLOCK & COUNTDOWN
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(vertical = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                // Basmala
                Text(
                    text = IslamicContent.BASMALA,
                    color = palette.goldBright,
                    fontFamily = fonts.calligraphic,
                    fontWeight = FontWeight.Bold,
                    fontSize = if (isCompact) 18.sp else 28.sp,
                    textAlign = TextAlign.Center,
                    maxLines = 1
                )

                // Mosque Name in large golden Qandusi/Maghrebi calligraphy (Long-press OK or touch opens Imam Login)
                var mosqueFocused by remember { mutableStateOf(false) }
                var okDownAt by remember { mutableLongStateOf(0L) }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .then(
                            if (mosqueFocused) Modifier.border(1.5.dp, palette.goldBright.copy(alpha = 0.7f), RoundedCornerShape(12.dp))
                            else Modifier
                        )
                        .onFocusChanged { mosqueFocused = it.isFocused }
                        .onKeyEvent { ev ->
                            val isOk = ev.key == Key.DirectionCenter || ev.key == Key.Enter || ev.key == Key.NumPadEnter
                            if (isOk) {
                                when (ev.type) {
                                    KeyEventType.KeyDown -> {
                                        if (okDownAt == 0L) okDownAt = System.currentTimeMillis()
                                        else if (System.currentTimeMillis() - okDownAt >= 650L) {
                                            okDownAt = 0L
                                            onOpenImamLogin()
                                        }
                                        true
                                    }
                                    KeyEventType.KeyUp -> {
                                        val held = if (okDownAt > 0L) System.currentTimeMillis() - okDownAt else 0L
                                        okDownAt = 0L
                                        if (held >= 650L) onOpenImamLogin()
                                        true
                                    }
                                    else -> false
                                }
                            } else false
                        }
                        .focusable()
                        .combinedClickable(
                            onClick = {},
                            onLongClick = onOpenImamLogin
                        )
                        .padding(horizontal = 10.dp)
                ) {
                    Text(
                        text = settings.mosqueName,
                        color = palette.gold,
                        fontFamily = fonts.calligraphic,
                        fontWeight = FontWeight.Bold,
                        fontSize = if (isCompact) 24.sp else 40.sp,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Location subtitle
                Text(
                    text = "${settings.communeName} — ولاية ${settings.wilayaName}",
                    color = palette.mutedText,
                    fontFamily = fonts.body,
                    fontSize = if (isCompact) 11.sp else 15.sp,
                    maxLines = 1
                )

                Spacer(Modifier.height(if (isCompact) 4.dp else 10.dp))

                // Current Large Clock + Countdown side-by-side on TV / stacked nicely
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // Giant Clock
                    Row(
                        verticalAlignment = Alignment.Bottom,
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(palette.cardBg.copy(alpha = 0.85f))
                            .border(2.dp, palette.gold.copy(alpha = 0.75f), RoundedCornerShape(20.dp))
                            .padding(
                                horizontal = if (isCompact) 16.dp else 30.dp,
                                vertical = if (isCompact) 6.dp else 10.dp
                            )
                    ) {
                        Text(
                            text = clockHm,
                            color = palette.ivory,
                            fontFamily = fonts.numeric,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = if (isCompact) 42.sp else 78.sp,
                            lineHeight = if (isCompact) 46.sp else 82.sp
                        )
                        Text(
                            text = clockSec,
                            color = palette.goldBright,
                            fontFamily = fonts.numeric,
                            fontWeight = FontWeight.Bold,
                            fontSize = if (isCompact) 22.sp else 36.sp,
                            modifier = Modifier.padding(bottom = if (isCompact) 6.dp else 12.dp)
                        )
                    }

                    Spacer(Modifier.width(if (isCompact) 10.dp else 22.dp))

                    // Countdown Pill (Adhan or Iqama)
                    val hrs = countdownState.countdownSeconds / 3600
                    val mins = (countdownState.countdownSeconds % 3600) / 60
                    val secs = countdownState.countdownSeconds % 60
                    val formattedCountdown = HijriCalendarHelper.formatDigits(
                        if (hrs > 0) String.format("%02d:%02d:%02d", hrs, mins, secs)
                        else String.format("%02d:%02d", mins, secs),
                        arabicDigits
                    )

                    val countdownTitle = if (countdownState.isIqamaCountdown) {
                        "الإقامة لصلاة ${countdownState.activeIqamaPrayer?.arabicName ?: ""}"
                    } else if (countdownState.isPreAdhanWarning) {
                        "تنبيه: اقترب أذان ${countdownState.nextPrayer.arabicName}"
                    } else {
                        "المتبقي لصلاة ${countdownState.nextPrayer.arabicName}"
                    }

                    val pillBg = when {
                        countdownState.isIqamaCountdown -> Color(0xDD8C5E08)
                        countdownState.isPreAdhanWarning -> Color(0xDD8B251B)
                        else -> palette.cardActiveBg
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clip(RoundedCornerShape(18.dp))
                            .background(pillBg)
                            .border(2.dp, palette.goldBright, RoundedCornerShape(18.dp))
                            .padding(
                                horizontal = if (isCompact) 12.dp else 24.dp,
                                vertical = if (isCompact) 8.dp else 12.dp
                            )
                    ) {
                        Text(
                            text = countdownTitle,
                            color = palette.goldBright,
                            fontFamily = fonts.calligraphic,
                            fontWeight = FontWeight.Bold,
                            fontSize = if (isCompact) 14.sp else 22.sp,
                            maxLines = 1
                        )
                        Text(
                            text = formattedCountdown,
                            color = Color.White,
                            fontFamily = fonts.numeric,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = if (isCompact) 26.sp else 44.sp
                        )
                    }
                }
            }

            // 3. SIX PRAYER TIME CARDS
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = if (isCompact) 4.dp else 8.dp),
                horizontalArrangement = Arrangement.spacedBy(if (isCompact) 5.dp else 10.dp)
            ) {
                PrayerType.entries.forEach { prayer ->
                    val isHighlighted = if (countdownState.isIqamaCountdown) {
                        countdownState.activeIqamaPrayer == prayer
                    } else {
                        countdownState.nextPrayer == prayer
                    }
                    val timeStr = todayPrayers.formatTime(prayer, arabicDigits)
                    val iqamaMin = settings.iqamaMinutes(prayer)
                    val iqamaStr = if (prayer.hasAdhan && iqamaMin > 0) {
                        HijriCalendarHelper.formatDigits("الإقامة +${iqamaMin} د", arabicDigits)
                    } else {
                        "شروق الشمس"
                    }

                    PrayerCard(
                        prayer = prayer,
                        timeText = timeStr,
                        iqamaText = iqamaStr,
                        isNext = isHighlighted,
                        isCompact = isCompact,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // 4. BOTTOM SCROLLING TICKER (ADHKAR + HADITH + ANNOUNCEMENTS)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(palette.topBarGreen.copy(alpha = 0.94f))
                    .border(1.2.dp, palette.gold.copy(alpha = 0.65f), RoundedCornerShape(12.dp))
                    .padding(horizontal = 12.dp, vertical = if (isCompact) 5.dp else 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "✦",
                    color = palette.goldBright,
                    fontSize = if (isCompact) 14.sp else 18.sp,
                    modifier = Modifier.padding(end = 8.dp)
                )
                Text(
                    text = tickerText,
                    color = palette.ivory,
                    fontFamily = fonts.body,
                    fontWeight = FontWeight.Bold,
                    fontSize = if (isCompact) 13.sp else 19.sp,
                    maxLines = 1,
                    modifier = Modifier
                        .weight(1f)
                        .basicMarquee(
                            iterations = Int.MAX_VALUE,
                            velocity = 42.dp
                        )
                )
            }
        }

        // 5. LOCAL QR CODE OVERLAY IN CONFIGURED CORNER
        if (settings.showQrCode && qrBitmap != null) {
            val alignment = when (settings.qrPosition) {
                QrPosition.BOTTOM_LEFT -> Alignment.BottomEnd // In RTL, End = Left visually
                QrPosition.BOTTOM_RIGHT -> Alignment.BottomStart
                QrPosition.TOP_LEFT -> Alignment.TopEnd
                QrPosition.TOP_RIGHT -> Alignment.TopStart
            }
            val topPad = if (settings.qrPosition == QrPosition.TOP_LEFT || settings.qrPosition == QrPosition.TOP_RIGHT) 64.dp else 0.dp
            val bottomPad = if (settings.qrPosition == QrPosition.BOTTOM_LEFT || settings.qrPosition == QrPosition.BOTTOM_RIGHT) 52.dp else 0.dp
            val qrDp = if (isCompact) (settings.qrSize.dp * 0.72f).dp else settings.qrSize.dp.dp

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .align(alignment)
                    .padding(
                        start = 18.dp,
                        end = 18.dp,
                        top = topPad,
                        bottom = bottomPad
                    )
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xEE072B1A))
                    .border(1.5.dp, palette.gold, RoundedCornerShape(12.dp))
                    .padding(6.dp)
            ) {
                Image(
                    bitmap = qrBitmap.asImageBitmap(),
                    contentDescription = "رمز QR لموقع المسجد",
                    modifier = Modifier
                        .size(qrDp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.White)
                        .padding(3.dp)
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    text = "امسح بتيليفونك وحمّل مواقيت مسجدك",
                    color = palette.goldBright,
                    fontFamily = fonts.body,
                    fontWeight = FontWeight.Bold,
                    fontSize = if (isCompact) 8.sp else 10.sp,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    modifier = Modifier.width(qrDp + 8.dp)
                )
            }
        }

        // 6. DISCREET "دخول الإمام" BUTTON WITH KEY ICON IN CORNER (NEVER SHOWS ADMIN QR PERMANENTLY)
        val imamBtnAlignment = if (settings.showQrCode && settings.qrPosition == QrPosition.BOTTOM_RIGHT) {
            Alignment.TopStart
        } else {
            Alignment.BottomStart
        }
        val imamTopPad = if (imamBtnAlignment == Alignment.TopStart) 64.dp else 0.dp
        val imamBottomPad = if (imamBtnAlignment == Alignment.BottomStart) 54.dp else 0.dp

        TvActionCard(
            onClick = onOpenImamLogin,
            shape = RoundedCornerShape(10.dp),
            containerColor = Color(0xAA062617),
            focusedContainerColor = palette.cardActiveBg,
            borderColor = palette.gold.copy(alpha = 0.55f),
            padding = PaddingValues(horizontal = 8.dp, vertical = 5.dp),
            modifier = Modifier
                .align(imamBtnAlignment)
                .padding(start = 18.dp, end = 18.dp, top = imamTopPad, bottom = imamBottomPad)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Zellige3DIcon(type = ZelligeIconType.KEY, size = if (isCompact) 20.dp else 24.dp)
                Text(
                    text = "دخول الإمام",
                    color = palette.goldBright,
                    fontFamily = fonts.body,
                    fontWeight = FontWeight.Bold,
                    fontSize = if (isCompact) 10.sp else 12.sp,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun TopNavButton(
    label: String,
    iconType: ZelligeIconType,
    compact: Boolean,
    onClick: () -> Unit
) {
    val palette = LocalMasjidiPalette.current
    val fonts = LocalMasjidiFonts.current

    TvActionCard(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        containerColor = Color(0x66000000),
        focusedContainerColor = palette.cardActiveBg,
        padding = PaddingValues(horizontal = if (compact) 6.dp else 10.dp, vertical = 4.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Zellige3DIcon(type = iconType, size = if (compact) 22.dp else 28.dp)
            Text(
                text = label,
                color = palette.ivory,
                fontFamily = fonts.body,
                fontWeight = FontWeight.Bold,
                fontSize = if (compact) 11.sp else 14.sp,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun PrayerCard(
    prayer: PrayerType,
    timeText: String,
    iqamaText: String,
    isNext: Boolean,
    isCompact: Boolean,
    modifier: Modifier = Modifier
) {
    val palette = LocalMasjidiPalette.current
    val fonts = LocalMasjidiFonts.current

    val bgBrush = if (isNext) {
        Brush.verticalGradient(
            colors = listOf(
                Color(0xFF1A7247),
                palette.cardActiveBg,
                Color(0xFF0A3D25)
            )
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(
                palette.cardBg,
                palette.bgDeep.copy(alpha = 0.88f)
            )
        )
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween,
        modifier = modifier
            .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp, bottomStart = 14.dp, bottomEnd = 14.dp))
            .background(bgBrush)
            .border(
                BorderStroke(
                    width = if (isNext) 2.5.dp else 1.2.dp,
                    color = if (isNext) palette.goldBright else palette.gold.copy(alpha = 0.45f)
                ),
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp, bottomStart = 14.dp, bottomEnd = 14.dp)
            )
            .padding(vertical = if (isCompact) 8.dp else 14.dp, horizontal = 6.dp)
    ) {
        if (isNext) {
            Text(
                text = "★ القادمة",
                color = Color(0xFF072B1A),
                fontFamily = fonts.body,
                fontWeight = FontWeight.ExtraBold,
                fontSize = if (isCompact) 9.sp else 12.sp,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(palette.goldBright)
                    .padding(horizontal = 8.dp, vertical = 1.dp)
            )
        } else {
            Spacer(Modifier.height(if (isCompact) 14.dp else 18.dp))
        }

        // Prayer name in Qandusi calligraphic font
        Text(
            text = prayer.calligraphicName,
            color = if (isNext) palette.goldBright else palette.gold,
            fontFamily = fonts.calligraphic,
            fontWeight = FontWeight.Bold,
            fontSize = if (isCompact) 16.sp else 26.sp,
            maxLines = 1
        )

        // Prayer time in bold clear numeric font
        Text(
            text = timeText,
            color = Color.White,
            fontFamily = fonts.numeric,
            fontWeight = FontWeight.ExtraBold,
            fontSize = if (isCompact) 22.sp else 38.sp,
            maxLines = 1
        )

        // Iqama duration subtitle
        Text(
            text = iqamaText,
            color = if (isNext) palette.ivory else palette.mutedText,
            fontFamily = fonts.body,
            fontSize = if (isCompact) 9.sp else 13.sp,
            maxLines = 1
        )
    }
}

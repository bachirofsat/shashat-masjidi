package dz.masjidi.screen.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dz.masjidi.screen.calc.HijriCalendarHelper
import dz.masjidi.screen.calc.PrayerTimeCalculator
import dz.masjidi.screen.calc.PrayerType
import dz.masjidi.screen.data.MosqueSettings
import dz.masjidi.screen.data.ZelligeIconType
import dz.masjidi.screen.ui.components.TvActionCard
import dz.masjidi.screen.ui.components.Zellige3DIcon
import dz.masjidi.screen.ui.theme.LocalMasjidiFonts
import dz.masjidi.screen.ui.theme.LocalMasjidiPalette
import java.util.Calendar

@Composable
fun MonthlyCalendarScreen(
    settings: MosqueSettings,
    onBack: () -> Unit
) {
    val palette = LocalMasjidiPalette.current
    val fonts = LocalMasjidiFonts.current
    val today = remember { Calendar.getInstance() }
    var displayYear by remember { mutableIntStateOf(today.get(Calendar.YEAR)) }
    var displayMonth by remember { mutableIntStateOf(today.get(Calendar.MONTH) + 1) }

    val monthSchedule = remember(
        displayYear, displayMonth,
        settings.latitude, settings.longitude,
        settings.fajrOffset, settings.sunriseOffset, settings.dhuhrOffset,
        settings.asrOffset, settings.maghribOffset, settings.ishaOffset
    ) {
        PrayerTimeCalculator.calculateMonth(
            year = displayYear,
            month = displayMonth,
            latitude = settings.latitude,
            longitude = settings.longitude,
            offsets = settings.prayerOffsets()
        )
    }

    val arabicDigits = settings.useArabicIndicDigits

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Header with Month navigation
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Zellige3DIcon(type = ZelligeIconType.CALENDAR, size = 44.dp)
                Column {
                    Text(
                        text = "رزنامة مواقيت الصلاة الشهرية والمناسبات الدينية",
                        color = palette.goldBright,
                        fontFamily = fonts.calligraphic,
                        fontWeight = FontWeight.Bold,
                        fontSize = 24.sp
                    )
                    Text(
                        text = HijriCalendarHelper.formatDigits(
                            "${settings.communeName} (${settings.wilayaName}) — الشهر $displayMonth / $displayYear",
                            arabicDigits
                        ),
                        color = palette.mutedText,
                        fontFamily = fonts.body,
                        fontSize = 13.sp
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TvActionCard(onClick = {
                    if (displayMonth == 1) {
                        displayMonth = 12
                        displayYear -= 1
                    } else displayMonth -= 1
                }) {
                    Text("الشهر السابق", color = palette.ivory, fontFamily = fonts.body, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
                TvActionCard(onClick = {
                    if (displayMonth == 12) {
                        displayMonth = 1
                        displayYear += 1
                    } else displayMonth += 1
                }) {
                    Text("الشهر القادم", color = palette.ivory, fontFamily = fonts.body, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
                TvActionCard(onClick = onBack) {
                    Text("رجوع", color = palette.goldBright, fontFamily = fonts.body, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }
        }

        // Table Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(palette.topBarGreen)
                .border(1.dp, palette.gold, RoundedCornerShape(10.dp))
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CalHeaderCell("الميلادي", Modifier.weight(0.75f))
            CalHeaderCell("الهجري", Modifier.weight(1.35f))
            CalHeaderCell("الفجر", Modifier.weight(0.85f))
            CalHeaderCell("الشروق", Modifier.weight(0.85f))
            CalHeaderCell("الظهر", Modifier.weight(0.85f))
            CalHeaderCell("العصر", Modifier.weight(0.85f))
            CalHeaderCell("المغرب", Modifier.weight(0.85f))
            CalHeaderCell("العشاء", Modifier.weight(0.85f))
            CalHeaderCell("المناسبة الدينية", Modifier.weight(1.4f))
        }

        // Days List
        LazyColumn(
            modifier = Modifier.fillMaxWidth().weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            items(monthSchedule) { item ->
                val hijri = HijriCalendarHelper.gregorianToHijri(item.year, item.month, item.day, settings.hijriDayOffset)
                val isToday = item.year == today.get(Calendar.YEAR) &&
                    item.month == today.get(Calendar.MONTH) + 1 &&
                    item.day == today.get(Calendar.DAY_OF_MONTH)
                val occasion = hijri.occasion

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            when {
                                isToday -> palette.cardActiveBg
                                occasion != null -> Color(0xCC5A3F0B)
                                else -> palette.cardBg.copy(alpha = 0.78f)
                            }
                        )
                        .border(
                            width = if (isToday) 1.8.dp else 0.6.dp,
                            color = if (isToday) palette.goldBright else palette.gold.copy(alpha = 0.25f),
                            shape = RoundedCornerShape(8.dp)
                        )
                        .padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CalCell(HijriCalendarHelper.formatDigits("${item.day}/${item.month}", arabicDigits), Modifier.weight(0.75f), isBold = isToday)
                    CalCell(HijriCalendarHelper.formatDigits("${hijri.day} ${hijri.monthName}", arabicDigits), Modifier.weight(1.35f), color = palette.goldBright)
                    CalCell(item.formatTime(PrayerType.FAJR, arabicDigits), Modifier.weight(0.85f))
                    CalCell(item.formatTime(PrayerType.SUNRISE, arabicDigits), Modifier.weight(0.85f), color = palette.mutedText)
                    CalCell(item.formatTime(PrayerType.DHUHR, arabicDigits), Modifier.weight(0.85f))
                    CalCell(item.formatTime(PrayerType.ASR, arabicDigits), Modifier.weight(0.85f))
                    CalCell(item.formatTime(PrayerType.MAGHRIB, arabicDigits), Modifier.weight(0.85f))
                    CalCell(item.formatTime(PrayerType.ISHA, arabicDigits), Modifier.weight(0.85f))
                    CalCell(
                        occasion ?: "—",
                        Modifier.weight(1.4f),
                        color = if (occasion != null) palette.goldBright else palette.mutedText.copy(alpha = 0.5f),
                        isBold = occasion != null
                    )
                }
            }
        }
    }
}

@Composable
private fun CalHeaderCell(text: String, modifier: Modifier) {
    val palette = LocalMasjidiPalette.current
    val fonts = LocalMasjidiFonts.current
    Text(
        text = text,
        color = palette.goldBright,
        fontFamily = fonts.body,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 13.sp,
        textAlign = TextAlign.Center,
        modifier = modifier
    )
}

@Composable
private fun CalCell(
    text: String,
    modifier: Modifier,
    color: Color = Color.White,
    isBold: Boolean = false
) {
    val fonts = LocalMasjidiFonts.current
    Text(
        text = text,
        color = color,
        fontFamily = fonts.numeric,
        fontWeight = if (isBold) FontWeight.ExtraBold else FontWeight.Bold,
        fontSize = 13.sp,
        textAlign = TextAlign.Center,
        maxLines = 1,
        modifier = modifier
    )
}

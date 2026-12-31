package dz.masjidi.screen.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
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
import dz.masjidi.screen.data.IslamicContent
import dz.masjidi.screen.data.MosqueSettings
import dz.masjidi.screen.data.QrGenerator
import dz.masjidi.screen.data.ZelligeIconType
import dz.masjidi.screen.ui.components.TvActionCard
import dz.masjidi.screen.ui.components.Zellige3DIcon
import dz.masjidi.screen.ui.theme.LocalMasjidiFonts
import dz.masjidi.screen.ui.theme.LocalMasjidiPalette

/**
 * Full-Screen Mosque Door QR Poster designed for displaying or printing at the mosque entrance.
 * Uses the exact same live URL as the main screen QR and updates automatically if the Imam changes the link.
 */
@Composable
fun MosqueDoorPosterScreen(
    settings: MosqueSettings,
    todayPrayers: DailyPrayerTimes,
    onBack: () -> Unit
) {
    val palette = LocalMasjidiPalette.current
    val fonts = LocalMasjidiFonts.current
    val qrUrl = remember(
        settings.appDownloadUrl,
        settings.landingPageBaseUrl,
        settings.mosqueName,
        settings.latitude,
        settings.longitude,
        todayPrayers
    ) {
        QrGenerator.buildWorshipperQrUrl(settings, todayPrayers)
    }
    val qrBitmap = remember(qrUrl) {
        QrGenerator.generateQrBitmap(qrUrl, sizePx = 560)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(26.dp),
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(28.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xEE0B4429), Color(0xF5052215))
                    )
                )
                .border(3.dp, palette.goldBright, RoundedCornerShape(28.dp))
                .padding(horizontal = 32.dp, vertical = 22.dp)
        ) {
            // Right column (in RTL): Mosque identity, slogan, steps & version
            Column(
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.weight(1.15f).fillMaxHeight()
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = IslamicContent.BASMALA,
                        color = palette.goldBright,
                        fontFamily = fonts.calligraphic,
                        fontWeight = FontWeight.Bold,
                        fontSize = 24.sp
                    )
                    Text(
                        text = settings.mosqueName,
                        color = palette.gold,
                        fontFamily = fonts.calligraphic,
                        fontWeight = FontWeight.Bold,
                        fontSize = 42.sp,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "بلدية ${settings.communeName} — ولاية ${settings.wilayaName}",
                        color = palette.mutedText,
                        fontFamily = fonts.body,
                        fontSize = 16.sp
                    )
                }

                // Exact requested Mosque Door Poster Slogan
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color(0xCC07331E))
                        .border(2.dp, palette.goldBright, RoundedCornerShape(18.dp))
                        .padding(horizontal = 18.dp, vertical = 14.dp)
                ) {
                    Text(
                        text = "امسح بتيليفونك، مواقيت مسجدك توصلك وين ما كنت",
                        color = palette.goldBright,
                        fontFamily = fonts.calligraphic,
                        fontWeight = FontWeight.Bold,
                        fontSize = 30.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // Short 4-step guide
                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0x66000000))
                        .padding(horizontal = 18.dp, vertical = 12.dp)
                ) {
                    Text("1. حمّل التطبيق مباشرة في هاتفك", color = Color.White, fontFamily = fonts.body, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text("2. اسمح بالتثبيت إن طلب الهاتف ذلك", color = Color.White, fontFamily = fonts.body, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text("3. افتحه وفعّل تذكير الأذان، وسيكون مضبوطاً على هذا المسجد", color = Color.White, fontFamily = fonts.body, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text(
                        text = "تطبيق شاشة مسجدي • النسخة ${MosqueSettings.APP_VERSION_LABEL} • الحجم ${MosqueSettings.APP_SIZE_LABEL} • بدون أنترنت",
                        color = palette.goldBright,
                        fontFamily = fonts.body,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                    Text(
                        text = "📺 للتثبيت على TV Box عبر تطبيق Downloader — الكود: ${MosqueSettings.DOWNLOADER_CODE}",
                        color = Color(0xFF7BED9F),
                        fontFamily = fonts.numeric,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp
                    )
                    Text(
                        text = "مجاني في سبيل الله (صدقة جارية على والدي) • تصميم: حميدي البشير • هاتف: 0696380965",
                        color = palette.goldBright,
                        fontFamily = fonts.body,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }

                TvActionCard(onClick = onBack, containerColor = Color(0x88000000)) {
                    Text("رجوع للإعدادات", color = palette.ivory, fontFamily = fonts.body, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            }

            // Left column (in RTL): Giant High-Contrast QR Code
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .weight(0.9f)
                    .fillMaxHeight()
            ) {
                if (qrBitmap != null) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(24.dp))
                            .background(Color.White)
                            .border(4.dp, palette.goldBright, RoundedCornerShape(24.dp))
                            .padding(14.dp)
                    ) {
                        Image(
                            bitmap = qrBitmap.asImageBitmap(),
                            contentDescription = "ملصق QR كبير لباب المسجد",
                            modifier = Modifier.size(320.dp)
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "امسح بتيليفونك وحمّل مواقيت مسجدك",
                    color = palette.goldBright,
                    fontFamily = fonts.body,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

/**
 * In-app preview of the Mosque Landing Page + Live QR Code so the Imam can verify
 * the download button, map button, prayer times, version/size, and QR scan behavior.
 */
@Composable
fun MosqueLandingPreviewScreen(
    settings: MosqueSettings,
    todayPrayers: DailyPrayerTimes,
    countdownState: PrayerCountdownState,
    onOpenDownloadLink: (String) -> Unit,
    onOpenMapLink: (String) -> Unit,
    onBack: () -> Unit
) {
    val palette = LocalMasjidiPalette.current
    val fonts = LocalMasjidiFonts.current
    val arabicDigits = settings.useArabicIndicDigits

    val directDlUrl = settings.appDownloadUrl.trim().ifBlank { MosqueSettings.DEFAULT_APK_DOWNLOAD_URL }
    val mapUrl = QrGenerator.buildGoogleMapsUrl(settings.latitude, settings.longitude)
    val qrUrl = remember(settings.appDownloadUrl, settings.landingPageBaseUrl, settings.mosqueName, settings.latitude, settings.longitude, todayPrayers) {
        QrGenerator.buildWorshipperQrUrl(settings, todayPrayers)
    }
    val qrBitmap = remember(qrUrl) { QrGenerator.generateQrBitmap(qrUrl, sizePx = 400) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Zellige3DIcon(type = ZelligeIconType.MOSQUE, size = 40.dp)
                Column {
                    Text(
                        text = "معاينة صفحة الهبوط ورمز QR للمصلين",
                        color = palette.goldBright,
                        fontFamily = fonts.calligraphic,
                        fontWeight = FontWeight.Bold,
                        fontSize = 24.sp
                    )
                    Text(
                        text = "النسخة ${MosqueSettings.APP_VERSION_LABEL} • الحجم ${MosqueSettings.APP_SIZE_LABEL} • تحميل مباشر للـ APK",
                        color = palette.mutedText,
                        fontFamily = fonts.body,
                        fontSize = 12.sp
                    )
                }
            }
            TvActionCard(onClick = onBack, containerColor = palette.cardActiveBg) {
                Text("رجوع للإعدادات", color = palette.goldBright, fontFamily = fonts.body, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().weight(1f),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Landing Page Preview Card
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .weight(1.35f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(18.dp))
                    .background(palette.cardBg)
                    .border(1.8.dp, palette.gold, RoundedCornerShape(18.dp))
                    .padding(16.dp)
            ) {
                Text(
                    text = "${settings.mosqueName} — ${settings.communeName} (${settings.wilayaName})",
                    color = palette.goldBright,
                    fontFamily = fonts.calligraphic,
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp
                )

                val mins = countdownState.countdownSeconds / 60
                val hrs = mins / 60
                val remMin = mins % 60
                Text(
                    text = HijriCalendarHelper.formatDigits(
                        "الصلاة القادمة: ${countdownState.nextPrayer.arabicName} (بعد ${if (hrs > 0) "${hrs} س و " else ""}${remMin} دقيقة)",
                        arabicDigits
                    ),
                    color = Color.White,
                    fontFamily = fonts.body,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )

                // Today's 6 Prayer Times mini-row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    PrayerType.entries.forEach { p ->
                        val isNext = p == countdownState.nextPrayer
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isNext) palette.cardActiveBg else Color(0x66000000))
                                .border(1.dp, if (isNext) palette.goldBright else palette.gold.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
                                .padding(vertical = 6.dp)
                        ) {
                            Text(p.arabicName, color = palette.goldBright, fontFamily = fonts.body, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Text(todayPrayers.formatTime(p, arabicDigits), color = Color.White, fontFamily = fonts.numeric, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                        }
                    }
                }

                // Big Download Button + Map Button
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    TvActionCard(
                        onClick = { onOpenDownloadLink(directDlUrl) },
                        containerColor = Color(0xFFD4AF37),
                        focusedContainerColor = Color(0xFFF6DC7F),
                        modifier = Modifier.weight(1.3f)
                    ) {
                        Text(
                            text = "⬇️ حمّل التطبيق في هاتفك (${MosqueSettings.APP_VERSION_LABEL} • ${MosqueSettings.APP_SIZE_LABEL})",
                            color = Color(0xFF062516),
                            fontFamily = fonts.body,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.sp
                        )
                    }
                    TvActionCard(
                        onClick = { onOpenMapLink(mapUrl) },
                        containerColor = palette.cardActiveBg,
                        modifier = Modifier.weight(0.9f)
                    ) {
                        Text("📍 موقع المسجد في الخريطة", color = palette.goldBright, fontFamily = fonts.body, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }

                // Installation steps
                Column(
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0x55000000))
                        .padding(10.dp)
                ) {
                    Text("خطوات التثبيت على هاتف المصلي:", color = palette.goldBright, fontFamily = fonts.body, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text("1. حمّل التطبيق   2. اسمح بالتثبيت إن طلب الهاتف   3. افتحه وفعّل تذكير الأذان، وسيكون مضبوطاً على هذا المسجد.", color = palette.ivory, fontFamily = fonts.body, fontSize = 12.sp)
                    Text("📺 للتثبيت على TV Box عبر تطبيق Downloader — الكود: ${MosqueSettings.DOWNLOADER_CODE}", color = Color(0xFF7BED9F), fontFamily = fonts.numeric, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }

            // Live QR Code Preview Column
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .weight(0.75f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color(0xEE072B1A))
                    .border(1.8.dp, palette.goldBright, RoundedCornerShape(18.dp))
                    .padding(14.dp)
            ) {
                if (qrBitmap != null) {
                    Image(
                        bitmap = qrBitmap.asImageBitmap(),
                        contentDescription = "معاينة رمز QR للمصلين",
                        modifier = Modifier
                            .size(210.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White)
                            .padding(6.dp)
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "امسح بتيليفونك وحمّل مواقيت مسجدك",
                    color = palette.goldBright,
                    fontFamily = fonts.body,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = qrUrl,
                    color = palette.mutedText,
                    fontSize = 10.sp,
                    maxLines = 3,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

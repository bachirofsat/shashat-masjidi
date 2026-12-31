package dz.masjidi.screen.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dz.masjidi.screen.calc.HijriCalendarHelper
import dz.masjidi.screen.calc.PrayerType
import dz.masjidi.screen.data.IslamicContent
import dz.masjidi.screen.data.ZelligeIconType
import dz.masjidi.screen.ui.components.TvActionCard
import dz.masjidi.screen.ui.components.Zellige3DIcon
import dz.masjidi.screen.ui.theme.LocalMasjidiFonts
import dz.masjidi.screen.ui.theme.LocalMasjidiPalette
import kotlinx.coroutines.delay

@Composable
fun AdhanOverlayScreen(
    prayer: PrayerType,
    mosqueName: String,
    volume: Float,
    useArabicIndic: Boolean,
    onVolumeChange: (Float) -> Unit,
    onStopAdhan: () -> Unit
) {
    val palette = LocalMasjidiPalette.current
    val fonts = LocalMasjidiFonts.current
    val isFajr = prayer == PrayerType.FAJR
    val phrases = if (isFajr) IslamicContent.adhanPhrasesFajr else IslamicContent.adhanPhrasesRegular

    var phraseIndex by remember(prayer) { mutableIntStateOf(0) }
    LaunchedEffect(prayer) {
        while (true) {
            delay(8500L)
            phraseIndex = (phraseIndex + 1) % phrases.size
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(Color(0xF20D4B2E), Color(0xFA041B10)),
                    radius = 1200f
                )
            )
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp),
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .clip(RoundedCornerShape(28.dp))
                .background(Color(0xCC062617))
                .border(2.5.dp, palette.goldBright, RoundedCornerShape(28.dp))
                .padding(horizontal = 28.dp, vertical = 26.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Zellige3DIcon(type = ZelligeIconType.SPEAKER, size = 56.dp)
                Column(horizontalAlignment = Alignment.Start) {
                    Text(
                        text = "حَانَ الآنَ مَوْعِدُ أَذَانِ ${prayer.calligraphicName}",
                        color = palette.goldBright,
                        fontFamily = fonts.calligraphic,
                        fontWeight = FontWeight.Bold,
                        fontSize = 30.sp
                    )
                    Text(
                        text = mosqueName,
                        color = palette.mutedText,
                        fontFamily = fonts.body,
                        fontSize = 16.sp
                    )
                }
            }

            Spacer(Modifier.height(6.dp))

            // Large animated calligraphic Adhan phrase
            AnimatedContent(targetState = phrases[phraseIndex], label = "adhanPhrase") { phrase ->
                val isFajrSpecial = phrase.contains("خَيْرٌ مِنَ النَّوْمِ")
                Text(
                    text = phrase,
                    color = if (isFajrSpecial) palette.goldBright else Color.White,
                    fontFamily = fonts.calligraphic,
                    fontWeight = FontWeight.Bold,
                    fontSize = 52.sp,
                    lineHeight = 68.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (isFajr) {
                Text(
                    text = "✦ الصَّلَاةُ خَيْرٌ مِنَ النَّوْمِ ✦",
                    color = palette.gold,
                    fontFamily = fonts.calligraphic,
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp
                )
            }

            Spacer(Modifier.height(8.dp))

            // Volume & Stop controls (TV Remote & Touch friendly)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                TvActionCard(
                    onClick = { onVolumeChange((volume - 0.1f).coerceIn(0f, 1f)) },
                    containerColor = Color(0xFF0E472C)
                ) {
                    Text("خفض الصوت -", color = Color.White, fontFamily = fonts.body, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }

                Text(
                    text = HijriCalendarHelper.formatDigits("الصوت: ${(volume * 100).toInt()}%", useArabicIndic),
                    color = palette.goldBright,
                    fontFamily = fonts.numeric,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )

                TvActionCard(
                    onClick = { onVolumeChange((volume + 0.1f).coerceIn(0f, 1f)) },
                    containerColor = Color(0xFF0E472C)
                ) {
                    Text("رفع الصوت +", color = Color.White, fontFamily = fonts.body, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }

                TvActionCard(
                    onClick = onStopAdhan,
                    containerColor = palette.dangerRed,
                    focusedContainerColor = Color(0xFFFF5555)
                ) {
                    Text(
                        text = "إيقاف الأذان",
                        color = Color.White,
                        fontFamily = fonts.body,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 18.sp
                    )
                }
            }
        }
    }
}

/**
 * Calm black screen displayed during congregational prayer ("أغلق هاتفك"),
 * automatically returning to the main prayer screen after prayerSilenceMinutes.
 */
@Composable
fun PrayerSilenceScreen(
    prayer: PrayerType,
    remainingSeconds: Int,
    useArabicIndic: Boolean,
    onExitSilence: () -> Unit
) {
    val fonts = LocalMasjidiFonts.current
    val mins = remainingSeconds / 60
    val secs = remainingSeconds % 60
    val timerText = HijriCalendarHelper.formatDigits(String.format("%02d:%02d", mins, secs), useArabicIndic)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(22.dp)
        ) {
            Text(
                text = "أَغْلِقْ هَاتِفَكَ",
                color = Color(0xFFD4AF37),
                fontFamily = fonts.calligraphic,
                fontWeight = FontWeight.Bold,
                fontSize = 68.sp,
                textAlign = TextAlign.Center
            )

            Text(
                text = "أُقِيمَتِ الصَّلَاةُ — سَوُّوا صُفُوفَكُمْ وَحَافِظُوا عَلَى الخُشُوعِ",
                color = Color(0xFFA8A8A8),
                fontFamily = fonts.calligraphic,
                fontSize = 26.sp,
                textAlign = TextAlign.Center
            )

            Text(
                text = "صلاة ${prayer.arabicName} • العودة تلقائياً بعد $timerText",
                color = Color(0xFF666666),
                fontFamily = fonts.numeric,
                fontSize = 18.sp
            )

            Spacer(Modifier.height(16.dp))

            TvActionCard(
                onClick = onExitSilence,
                containerColor = Color(0xFF141414),
                focusedContainerColor = Color(0xFF282828),
                borderColor = Color(0xFF444444)
            ) {
                Text(
                    text = "العودة للشاشة الرئيسية",
                    color = Color(0xFFBBBBBB),
                    fontFamily = fonts.body,
                    fontSize = 14.sp
                )
            }
        }
    }
}

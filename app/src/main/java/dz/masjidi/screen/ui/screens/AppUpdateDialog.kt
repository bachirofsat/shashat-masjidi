package dz.masjidi.screen.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dz.masjidi.screen.data.ZelligeIconType
import dz.masjidi.screen.ui.components.TvActionCard
import dz.masjidi.screen.ui.components.Zellige3DIcon
import dz.masjidi.screen.ui.theme.LocalMasjidiFonts
import dz.masjidi.screen.ui.theme.LocalMasjidiPalette
import dz.masjidi.screen.update.RemoteUpdateInfo

@Composable
fun AppUpdateOverlay(
    updateInfo: RemoteUpdateInfo,
    isDownloading: Boolean,
    downloadPercent: Int,
    updateStatusText: String,
    needsInstallPermission: Boolean,
    onGrantInstallPermission: () -> Unit,
    onStartDownloadAndInstall: () -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalMasjidiPalette.current
    val fonts = LocalMasjidiFonts.current
    val notesScroll = rememberScrollState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xEE041B10))
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .widthIn(min = 320.dp, max = 560.dp)
                .fillMaxHeight(0.94f)
                .wrapContentHeight(Alignment.CenterVertically)
                .clip(RoundedCornerShape(20.dp))
                .background(palette.cardBg)
                .border(2.dp, palette.goldBright, RoundedCornerShape(20.dp))
                .padding(horizontal = 18.dp, vertical = 12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Zellige3DIcon(type = ZelligeIconType.MOSQUE, size = 38.dp)
                Column {
                    Text(
                        text = "تحديث جديد متوفر لتطبيق «شاشة مسجدي»",
                        color = palette.goldBright,
                        fontFamily = fonts.calligraphic,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    )
                    Text(
                        text = "الإصدار الجديد: v${updateInfo.versionName} (Build ${updateInfo.versionCode})",
                        color = Color(0xFF7BED9F),
                        fontFamily = fonts.numeric,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0x66000000))
                    .border(1.dp, palette.gold.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                    .verticalScroll(notesScroll)
                    .padding(10.dp)
            ) {
                Text(
                    text = updateInfo.releaseNotes,
                    color = palette.ivory,
                    fontFamily = fonts.body,
                    fontSize = 13.sp,
                    lineHeight = 20.sp
                )
            }

            if (isDownloading) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    LinearProgressIndicator(
                        progress = { (downloadPercent / 100f).coerceIn(0f, 1f) },
                        color = palette.goldBright,
                        trackColor = Color(0x55FFFFFF),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(6.dp))
                    )
                    Text(
                        text = "جاري تحميل التحديث... $downloadPercent%",
                        color = palette.goldBright,
                        fontFamily = fonts.numeric,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }
            }

            if (updateStatusText.isNotBlank()) {
                Text(
                    text = updateStatusText,
                    color = Color(0xFFFFD54F),
                    fontFamily = fonts.body,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                if (needsInstallPermission) {
                    TvActionCard(
                        onClick = onGrantInstallPermission,
                        containerColor = Color(0xFFD4AF37),
                        modifier = Modifier.weight(1.2f)
                    ) {
                        Text(
                            text = "🔓 السماح بتثبيت التحديثات",
                            color = Color(0xFF062516),
                            fontFamily = fonts.body,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.sp
                        )
                    }
                } else if (!isDownloading) {
                    TvActionCard(
                        onClick = onStartDownloadAndInstall,
                        containerColor = Color(0xFFD4AF37),
                        focusedContainerColor = Color(0xFFF6DC7F),
                        modifier = Modifier.weight(1.3f)
                    ) {
                        Text(
                            text = "⬇️ تحميل وتثبيت التحديث الآن",
                            color = Color(0xFF062516),
                            fontFamily = fonts.body,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.sp
                        )
                    }
                }

                if (!updateInfo.mandatory && !isDownloading) {
                    TvActionCard(
                        onClick = onDismiss,
                        containerColor = Color(0x66000000),
                        modifier = Modifier.weight(0.7f)
                    ) {
                        Text("لاحقاً", color = palette.mutedText, fontFamily = fonts.body, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                }
            }
        }
    }
}

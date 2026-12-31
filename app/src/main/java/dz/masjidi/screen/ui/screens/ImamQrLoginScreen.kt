package dz.masjidi.screen.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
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
import dz.masjidi.screen.data.ImamAuthManager
import dz.masjidi.screen.data.QrGenerator
import dz.masjidi.screen.data.TempQrSession
import dz.masjidi.screen.data.ZelligeIconType
import dz.masjidi.screen.ui.components.TvActionCard
import dz.masjidi.screen.ui.components.Zellige3DIcon
import dz.masjidi.screen.ui.theme.LocalMasjidiFonts
import dz.masjidi.screen.ui.theme.LocalMasjidiPalette
import kotlinx.coroutines.delay

/**
 * Temporary Admin QR Login Modal for the Imam:
 * - Never shown permanently on the main screen
 * - Contains single-use time-limited deep link: masjidi://settings?token=XXXX&exp=TIMESTAMP
 * - Live countdown timer + Cancel button + numbered 4-step guide + direct PIN fallback
 */
@Composable
fun ImamTempQrModal(
    session: TempQrSession,
    qrLoginEnabled: Boolean,
    useArabicIndic: Boolean,
    onRegenerate: () -> Unit,
    onEnterPinDirectly: () -> Unit,
    onCancel: () -> Unit
) {
    val palette = LocalMasjidiPalette.current
    val fonts = LocalMasjidiFonts.current

    var remainingSec by remember(session) {
        mutableIntStateOf(((session.expiresAtEpochSec - System.currentTimeMillis() / 1000L).toInt()).coerceAtLeast(0))
    }

    LaunchedEffect(session) {
        while (remainingSec > 0) {
            delay(1000L)
            remainingSec = ((session.expiresAtEpochSec - System.currentTimeMillis() / 1000L).toInt()).coerceAtLeast(0)
        }
    }

    val qrBitmap = remember(session, qrLoginEnabled) {
        if (!qrLoginEnabled) null
        else QrGenerator.generateQrBitmap(session.buildDeepLink(), sizePx = 380)
    }

    val mins = remainingSec / 60
    val secs = remainingSec % 60
    val timerText = HijriCalendarHelper.formatDigits(String.format("%02d:%02d", mins, secs), useArabicIndic)
    val isExpired = remainingSec <= 0

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xEE041B10))
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(24.dp),
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .clip(RoundedCornerShape(24.dp))
                .background(palette.cardBg)
                .border(2.dp, palette.goldBright, RoundedCornerShape(24.dp))
                .padding(22.dp)
        ) {
            // Right side (in RTL): Title, numbered instructions, countdown & actions
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1.25f)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Zellige3DIcon(type = ZelligeIconType.KEY, size = 44.dp)
                    Column {
                        Text(
                            text = "دخول الإمام إلى الإعدادات",
                            color = palette.goldBright,
                            fontFamily = fonts.calligraphic,
                            fontWeight = FontWeight.Bold,
                            fontSize = 28.sp
                        )
                        Text(
                            text = "رمز إداري مؤقت لمرة واحدة — محمي دائماً برمز PIN",
                            color = palette.mutedText,
                            fontFamily = fonts.body,
                            fontSize = 13.sp
                        )
                    }
                }

                // Numbered steps box
                Column(
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0x66000000))
                        .border(1.dp, palette.gold.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                        .padding(14.dp)
                ) {
                    Text("خطوات الدخول الآمن:", color = palette.goldBright, fontFamily = fonts.body, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                    Text("1. اضغط «دخول الإمام» (أو اضغط مطولاً على اسم المسجد)", color = palette.ivory, fontFamily = fonts.body, fontSize = 14.sp)
                    Text("2. امسح رمز QR المؤقت بهاتفك", color = palette.ivory, fontFamily = fonts.body, fontSize = 14.sp)
                    Text("3. أدخل رمز PIN السري الخاص بالإمام", color = palette.ivory, fontFamily = fonts.body, fontSize = 14.sp)
                    Text("4. عدّل إعدادات المسجد والمواقيت بأمان", color = palette.ivory, fontFamily = fonts.body, fontSize = 14.sp)
                }

                if (qrLoginEnabled) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isExpired) Color(0xCC8C1D18) else Color(0xCC0C472B))
                            .border(1.2.dp, if (isExpired) Color(0xFFFF9B9B) else palette.gold, RoundedCornerShape(12.dp))
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = if (isExpired) "انتهت صلاحية الرمز المؤقت" else "صالح لمدة:",
                            color = Color.White,
                            fontFamily = fonts.body,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                        if (!isExpired) {
                            Text(
                                text = timerText,
                                color = palette.goldBright,
                                fontFamily = fonts.numeric,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 24.sp
                            )
                        }
                    }
                } else {
                    Text(
                        text = "الدخول عبر رمز QR معطّل حالياً من الإعدادات. يمكنك الدخول مباشرة برمز PIN.",
                        color = Color(0xFFFFCC80),
                        fontFamily = fonts.body,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }

                // Action buttons
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    if (qrLoginEnabled && isExpired) {
                        TvActionCard(onClick = onRegenerate, containerColor = palette.cardActiveBg, modifier = Modifier.weight(1f)) {
                            Text("توليد رمز جديد", color = palette.goldBright, fontFamily = fonts.body, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }
                    }
                    TvActionCard(onClick = onEnterPinDirectly, containerColor = palette.cardActiveBg, modifier = Modifier.weight(1f)) {
                        Text("الدخول بـ PIN مباشرة", color = palette.goldBright, fontFamily = fonts.body, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                    TvActionCard(onClick = onCancel, containerColor = Color(0xAA7A1C1C), modifier = Modifier.weight(0.75f)) {
                        Text("إلغاء", color = Color.White, fontFamily = fonts.body, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                    }
                }
            }

            // Left side (in RTL): Temporary QR Code Box
            if (qrLoginEnabled) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color(0xEE072B1A))
                        .border(2.dp, if (isExpired) Color.Gray else palette.goldBright, RoundedCornerShape(18.dp))
                        .padding(14.dp)
                ) {
                    if (!isExpired && qrBitmap != null) {
                        Image(
                            bitmap = qrBitmap.asImageBitmap(),
                            contentDescription = "رمز QR الإداري المؤقت للإمام",
                            modifier = Modifier
                                .size(210.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.White)
                                .padding(6.dp)
                        )
                    } else {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(210.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFF1A1A1A))
                        ) {
                            Text(
                                text = "انتهت الصلاحية\nاضغط توليد رمز جديد",
                                color = Color(0xFFFF8A80),
                                fontFamily = fonts.body,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                fontSize = 15.sp
                            )
                        }
                    }
                    Text(
                        text = "رمز إداري مؤقت — للاستعمال مرة واحدة",
                        color = palette.goldBright,
                        fontFamily = fonts.body,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}

/**
 * Forces changing the default PIN "1234" on first Imam login before Settings can be accessed.
 */
@Composable
fun ForceChangePinScreen(
    onPinChanged: (String) -> Unit,
    onCancel: () -> Unit
) {
    val palette = LocalMasjidiPalette.current
    val fonts = LocalMasjidiFonts.current
    var step by remember { mutableIntStateOf(1) } // 1 = enter new PIN, 2 = confirm new PIN
    var firstPin by remember { mutableStateOf("") }
    var currentInput by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf("") }

    val handleKey: (String) -> Unit = { key ->
        errorMsg = ""
        when (key) {
            "مسح" -> if (currentInput.isNotEmpty()) currentInput = currentInput.dropLast(1)
            "تأكيد" -> {
                if (step == 1) {
                    when {
                        currentInput.length !in 4..6 -> errorMsg = "يجب أن يتكون الرمز من 4 إلى 6 أرقام"
                        currentInput == "1234" -> errorMsg = "لا يمكن استخدام الرمز الافتراضي 1234، اختر رمزاً آخر"
                        else -> {
                            firstPin = currentInput
                            currentInput = ""
                            step = 2
                        }
                    }
                } else {
                    if (currentInput == firstPin) {
                        onPinChanged(firstPin)
                    } else {
                        errorMsg = "الرمزان غير متطابقين، أعد المحاولة"
                        currentInput = ""
                        firstPin = ""
                        step = 1
                    }
                }
            }
            else -> if (currentInput.length < 6) currentInput += key
        }
    }

    val keypadRows = listOf(
        listOf("1", "2", "3"),
        listOf("4", "5", "6"),
        listOf("7", "8", "9"),
        listOf("مسح", "0", "تأكيد")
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
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier
                    .fillMaxWidth(0.94f)
                    .clip(RoundedCornerShape(20.dp))
                    .background(palette.cardBg)
                    .border(2.dp, palette.goldBright, RoundedCornerShape(20.dp))
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Zellige3DIcon(type = ZelligeIconType.KEY, size = 38.dp)
                    Text(
                        text = "تغيير رمز PIN الافتراضي",
                        color = palette.goldBright,
                        fontFamily = fonts.calligraphic,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = if (step == 1)
                            "اختر رمز PIN جديداً (4 إلى 6 أرقام غير 1234)"
                        else
                            "أعد إدخال الرمز الجديد للتأكيد",
                        color = palette.ivory,
                        fontFamily = fonts.body,
                        fontSize = 11.sp,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = if (currentInput.isEmpty()) "○ ○ ○ ○" else "● ".repeat(currentInput.length).trim(),
                        color = palette.goldBright,
                        fontSize = 24.sp,
                        letterSpacing = 5.sp
                    )
                    if (errorMsg.isNotBlank()) {
                        Text(errorMsg, color = Color(0xFFFF7675), fontFamily = fonts.body, fontWeight = FontWeight.Bold, fontSize = 11.sp, textAlign = TextAlign.Center)
                    }
                    TvActionCard(
                        onClick = onCancel,
                        containerColor = Color(0x66000000),
                        padding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.fillMaxWidth(0.85f)
                    ) {
                        Text("إلغاء والعودة", color = palette.mutedText, fontFamily = fonts.body, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }

                Column(
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1.05f)
                ) {
                    keypadRows.forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                            row.forEach { key ->
                                TvActionCard(
                                    onClick = { handleKey(key) },
                                    padding = PaddingValues(horizontal = 8.dp, vertical = 7.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(key, color = Color.White, fontFamily = fonts.numeric, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                                }
                            }
                        }
                    }
                }
            }
        } else {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .widthIn(min = 340.dp, max = 470.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(palette.cardBg)
                    .border(2.dp, palette.goldBright, RoundedCornerShape(22.dp))
                    .padding(22.dp)
            ) {
                Zellige3DIcon(type = ZelligeIconType.KEY, size = 46.dp)
                Text(
                    text = "تغيير رمز PIN الافتراضي إجباري",
                    color = palette.goldBright,
                    fontFamily = fonts.calligraphic,
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp
                )
                Text(
                    text = if (step == 1)
                        "لأول دخول، يجب اختيار رمز PIN جديد (من 4 إلى 6 أرقام غير 1234)"
                    else
                        "أعد إدخال رمز PIN الجديد للتأكيد",
                    color = palette.ivory,
                    fontFamily = fonts.body,
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = if (currentInput.isEmpty()) "○ ○ ○ ○" else "● ".repeat(currentInput.length).trim(),
                    color = palette.goldBright,
                    fontSize = 28.sp,
                    letterSpacing = 6.sp
                )

                if (errorMsg.isNotBlank()) {
                    Text(errorMsg, color = Color(0xFFFF7675), fontFamily = fonts.body, fontWeight = FontWeight.Bold, fontSize = 13.sp, textAlign = TextAlign.Center)
                }

                keypadRows.forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        row.forEach { key ->
                            TvActionCard(onClick = { handleKey(key) }, modifier = Modifier.weight(1f)) {
                                Text(key, color = Color.White, fontFamily = fonts.numeric, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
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

/**
 * Permanent Printable Admin QR Modal inside Settings:
 * Kept strictly by the Imam (never hung in the mosque) with Revoke & Regenerate controls.
 */
@Composable
fun PrintableAdminQrModal(
    deepLink: String,
    mosqueName: String,
    onRegenerate: () -> Unit,
    onRevoke: () -> Unit,
    onClose: () -> Unit
) {
    val palette = LocalMasjidiPalette.current
    val fonts = LocalMasjidiFonts.current
    val qrBitmap = remember(deepLink) {
        if (deepLink.isBlank()) null else QrGenerator.generateQrBitmap(deepLink, sizePx = 420)
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xEE041B10))
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        val isShortPhone = maxHeight < 500.dp
        val qrSize = if (isShortPhone) 135.dp else 210.dp

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(if (isShortPhone) 6.dp else 12.dp),
            modifier = Modifier
                .widthIn(min = 340.dp, max = 560.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(palette.cardBg)
                .border(2.dp, palette.goldBright, RoundedCornerShape(22.dp))
                .padding(if (isShortPhone) 14.dp else 22.dp)
        ) {
            Text(
                text = "رمز QR إداري دائم للطباعة — $mosqueName",
                color = palette.goldBright,
                fontFamily = fonts.calligraphic,
                fontWeight = FontWeight.Bold,
                fontSize = if (isShortPhone) 18.sp else 24.sp,
                textAlign = TextAlign.Center
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xCC8C1D18))
                    .border(1.2.dp, Color(0xFFFFB3B0), RoundedCornerShape(10.dp))
                    .padding(if (isShortPhone) 6.dp else 10.dp)
            ) {
                Text(
                    text = "⚠️ تنبيه أمني: يُحفظ هذا الرمز عند الإمام فقط ولا يُعلّق في المسجد، ويظل الدخول محمياً دائماً برمز PIN.",
                    color = Color.White,
                    fontFamily = fonts.body,
                    fontWeight = FontWeight.Bold,
                    fontSize = if (isShortPhone) 11.sp else 13.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (qrBitmap != null) {
                Image(
                    bitmap = qrBitmap.asImageBitmap(),
                    contentDescription = "QR إداري دائم للطباعة",
                    modifier = Modifier
                        .size(qrSize)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White)
                        .padding(6.dp)
                )
            } else {
                Text(
                    text = "تم إلغاء الرمز الدائم حالياً. اضغط «إعادة توليد» لإنشاء رمز جديد.",
                    color = Color(0xFFFFCC80),
                    fontFamily = fonts.body,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                TvActionCard(onClick = onRegenerate, containerColor = palette.cardActiveBg, modifier = Modifier.weight(1f)) {
                    Text("🔄 إعادة توليد", color = palette.goldBright, fontFamily = fonts.body, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
                TvActionCard(onClick = onRevoke, containerColor = Color(0xAA7A1C1C), modifier = Modifier.weight(0.75f)) {
                    Text("إلغاء الرمز", color = Color.White, fontFamily = fonts.body, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
                TvActionCard(onClick = onClose, modifier = Modifier.weight(0.65f)) {
                    Text("إغلاق", color = palette.ivory, fontFamily = fonts.body, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        }
    }
}

/**
 * Rejection modal when an expired, revoked, or already-used Admin QR is opened.
 */
@Composable
fun QrRejectedOverlay(
    message: String = ImamAuthManager.EXPIRED_OR_USED_ERROR,
    onDismiss: () -> Unit
) {
    val palette = LocalMasjidiPalette.current
    val fonts = LocalMasjidiFonts.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xEE041B10))
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .widthIn(min = 340.dp, max = 500.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(Color(0xEE4A1212))
                .border(2.dp, Color(0xFFFF9B9B), RoundedCornerShape(22.dp))
                .padding(26.dp)
        ) {
            Text("⛔ تعذر الدخول برمز QR", color = Color(0xFFFFB3B0), fontFamily = fonts.calligraphic, fontWeight = FontWeight.Bold, fontSize = 28.sp)
            Text(
                text = message,
                color = Color.White,
                fontFamily = fonts.body,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
                textAlign = TextAlign.Center
            )
            TvActionCard(onClick = onDismiss, containerColor = palette.cardActiveBg) {
                Text("حسناً — العودة للشاشة الرئيسية", color = palette.goldBright, fontFamily = fonts.body, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
            }
        }
    }
}

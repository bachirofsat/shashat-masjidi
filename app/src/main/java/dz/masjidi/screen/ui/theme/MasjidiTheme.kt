package dz.masjidi.screen.ui.theme

import android.graphics.Typeface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import dz.masjidi.screen.R
import dz.masjidi.screen.data.ZelligeStyle
import java.io.File

data class MasjidiPalette(
    val bgDeep: Color,
    val bgMid: Color,
    val topBarGreen: Color,
    val cardBg: Color,
    val cardActiveBg: Color,
    val gold: Color,
    val goldBright: Color,
    val ivory: Color,
    val mutedText: Color,
    val zelligeStroke: Color,
    val zelligeFill: Color,
    val dangerRed: Color
)

fun paletteFor(style: ZelligeStyle): MasjidiPalette = when (style) {
    ZelligeStyle.GREEN -> MasjidiPalette(
        bgDeep = Color(0xFF052215),
        bgMid = Color(0xFF0B3D26),
        topBarGreen = Color(0xFF07331E),
        cardBg = Color(0xCC0A3521),
        cardActiveBg = Color(0xEE115938),
        gold = Color(0xFFD4AF37),
        goldBright = Color(0xFFF6DC7F),
        ivory = Color(0xFFFBF8F1),
        mutedText = Color(0xFFCDE2D6),
        zelligeStroke = Color(0xFFD4AF37),
        zelligeFill = Color(0xFF136841),
        dangerRed = Color(0xFFD94A4A)
    )
    ZelligeStyle.BLUE -> MasjidiPalette(
        bgDeep = Color(0xFF06162E),
        bgMid = Color(0xFF0C2B54),
        topBarGreen = Color(0xFF07331E), // Ministry dark green bar preserved
        cardBg = Color(0xCC0B2547),
        cardActiveBg = Color(0xEE164785),
        gold = Color(0xFFD9B44A),
        goldBright = Color(0xFFF9E08D),
        ivory = Color(0xFFF7FAFF),
        mutedText = Color(0xFFC6D8EE),
        zelligeStroke = Color(0xFFD9B44A),
        zelligeFill = Color(0xFF1A5296),
        dangerRed = Color(0xFFD94A4A)
    )
    ZelligeStyle.DESERT -> MasjidiPalette(
        bgDeep = Color(0xFF24160B),
        bgMid = Color(0xFF3E2714),
        topBarGreen = Color(0xFF07331E), // Ministry dark green bar preserved
        cardBg = Color(0xCC332010),
        cardActiveBg = Color(0xEE5C3B1E),
        gold = Color(0xFFE0B84C),
        goldBright = Color(0xFFFFE594),
        ivory = Color(0xFFFFF8ED),
        mutedText = Color(0xFFE8D5BC),
        zelligeStroke = Color(0xFFE0B84C),
        zelligeFill = Color(0xFF704B28),
        dangerRed = Color(0xFFD94A4A)
    )
}

data class MasjidiFonts(
    val calligraphic: FontFamily,
    val numeric: FontFamily,
    val body: FontFamily
)

val LocalMasjidiPalette = staticCompositionLocalOf { paletteFor(ZelligeStyle.GREEN) }
val LocalMasjidiFonts = staticCompositionLocalOf {
    MasjidiFonts(
        calligraphic = FontFamily.Serif,
        numeric = FontFamily.SansSerif,
        body = FontFamily.SansSerif
    )
}

@Composable
fun ProvideMasjidiTheme(
    zelligeStyle: ZelligeStyle,
    customFontPath: String,
    content: @Composable () -> Unit
) {
    val palette = remember(zelligeStyle) { paletteFor(zelligeStyle) }
    val fonts = remember(customFontPath) {
        val calligraphicFamily = if (customFontPath.isNotBlank() && File(customFontPath).exists()) {
            try {
                FontFamily(Typeface.createFromFile(customFontPath))
            } catch (_: Exception) {
                FontFamily(Font(R.font.qandusi_calligraphy, FontWeight.Bold))
            }
        } else {
            FontFamily(
                Font(R.font.qandusi_calligraphy, FontWeight.Bold),
                Font(R.font.qandusi_calligraphy, FontWeight.Normal)
            )
        }
        val numericFamily = FontFamily(
            Font(R.font.tajawal_bold, FontWeight.Bold),
            Font(R.font.tajawal_extrabold, FontWeight.ExtraBold)
        )
        val bodyFamily = FontFamily(
            Font(R.font.tajawal_bold, FontWeight.Normal),
            Font(R.font.tajawal_bold, FontWeight.Bold)
        )
        MasjidiFonts(
            calligraphic = calligraphicFamily,
            numeric = numericFamily,
            body = bodyFamily
        )
    }

    CompositionLocalProvider(
        LocalMasjidiPalette provides palette,
        LocalMasjidiFonts provides fonts,
        content = content
    )
}

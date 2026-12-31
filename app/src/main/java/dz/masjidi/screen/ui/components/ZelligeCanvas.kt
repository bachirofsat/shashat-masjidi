package dz.masjidi.screen.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import dz.masjidi.screen.R
import dz.masjidi.screen.data.BackgroundPhoto
import dz.masjidi.screen.ui.theme.LocalMasjidiPalette
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Full-screen Algerian Zellige background featuring:
 * - Deep gradient in emerald green, Andalusian blue, or Saharan desert tones
 * - Optional background photo (Djamaa El Djazair, Green Zellige Mihrab, Mushaf on Kursi) with dimming scrim
 * - Procedural 8-pointed stars (نجمة ثمانية) and lozenges (معينات) with adjustable intensity
 * - Subtle golden Mihrab arch ornamental border
 */
@Composable
fun ZelligeBackground(
    backgroundPhoto: BackgroundPhoto,
    photoDimming: Float,
    zelligeIntensity: Float,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val palette = LocalMasjidiPalette.current

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(palette.bgMid, palette.bgDeep),
                    radius = 1400f
                )
            )
    ) {
        // Optional photo background
        val photoRes = when (backgroundPhoto) {
            BackgroundPhoto.NONE -> null
            BackgroundPhoto.DJAMAA -> R.drawable.bg_djamaa_el_djazair
            BackgroundPhoto.MIHRAB -> R.drawable.bg_mihrab_zellige
            BackgroundPhoto.MUSHAF -> R.drawable.bg_mushaf_kursi
        }
        if (photoRes != null) {
            Image(
                painter = painterResource(id = photoRes),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            // Dimming overlay for high readability
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                palette.bgDeep.copy(alpha = (photoDimming + 0.12f).coerceIn(0.3f, 0.95f)),
                                palette.bgDeep.copy(alpha = photoDimming.coerceIn(0.25f, 0.92f)),
                                palette.bgDeep.copy(alpha = (photoDimming + 0.15f).coerceIn(0.35f, 0.96f))
                            )
                        )
                    )
            )
        }

        // Procedural Algerian Zellige geometric pattern
        if (zelligeIntensity > 0.01f) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val cellSize = 116f
                val cols = (size.width / cellSize).toInt() + 2
                val rows = (size.height / cellSize).toInt() + 2
                val strokeAlpha = (0.28f * zelligeIntensity).coerceIn(0f, 0.45f)
                val fillAlpha = (0.22f * zelligeIntensity).coerceIn(0f, 0.35f)
                val whiteAlpha = (0.12f * zelligeIntensity).coerceIn(0f, 0.22f)

                val starOuter = cellSize * 0.36f
                val starInner = cellSize * 0.17f

                for (r in 0..rows) {
                    for (c in 0..cols) {
                        val cx = c * cellSize
                        val cy = r * cellSize

                        // 8-pointed Maghrebi Khatam star (two overlapping squares / 16-vertex star)
                        val starPath = Path()
                        for (i in 0 until 16) {
                            val angle = (i * PI / 8.0)
                            val rad = if (i % 2 == 0) starOuter else starInner
                            val x = cx + (rad * cos(angle)).toFloat()
                            val y = cy + (rad * sin(angle)).toFloat()
                            if (i == 0) starPath.moveTo(x, y) else starPath.lineTo(x, y)
                        }
                        starPath.close()

                        drawPath(starPath, color = palette.zelligeFill.copy(alpha = fillAlpha))
                        drawPath(
                            starPath,
                            color = palette.zelligeStroke.copy(alpha = strokeAlpha),
                            style = Stroke(width = 1.4f)
                        )

                        // Center jewel octagon
                        drawCircle(
                            color = Color.White.copy(alpha = whiteAlpha),
                            radius = cellSize * 0.07f,
                            center = Offset(cx, cy),
                            style = Stroke(width = 1.1f)
                        )

                        // Interlocking lozenges (معينات) at half-cell offsets
                        val lx = cx + cellSize * 0.5f
                        val ly = cy + cellSize * 0.5f
                        val lHalf = cellSize * 0.22f
                        val lozenge = Path().apply {
                            moveTo(lx, ly - lHalf)
                            lineTo(lx + lHalf, ly)
                            lineTo(lx, ly + lHalf)
                            lineTo(lx - lHalf, ly)
                            close()
                        }
                        drawPath(lozenge, color = Color.White.copy(alpha = whiteAlpha * 0.5f))
                        drawPath(
                            lozenge,
                            color = palette.zelligeStroke.copy(alpha = strokeAlpha * 0.85f),
                            style = Stroke(width = 1.1f)
                        )
                    }
                }

                // Ornamental Mihrab arch golden corner accents
                val margin = 12f
                val cornerLen = 46f
                val borderColor = palette.gold.copy(alpha = 0.45f)
                // Outer frame
                drawRect(
                    color = borderColor,
                    topLeft = Offset(margin, margin),
                    size = androidx.compose.ui.geometry.Size(size.width - margin * 2, size.height - margin * 2),
                    style = Stroke(width = 1.5f)
                )
                // Corner brackets
                val corners = listOf(
                    Offset(margin, margin) to Offset(1f, 1f),
                    Offset(size.width - margin, margin) to Offset(-1f, 1f),
                    Offset(margin, size.height - margin) to Offset(1f, -1f),
                    Offset(size.width - margin, size.height - margin) to Offset(-1f, -1f)
                )
                corners.forEach { (pt, dir) ->
                    drawLine(
                        color = palette.goldBright.copy(alpha = 0.65f),
                        start = pt,
                        end = Offset(pt.x + dir.x * cornerLen, pt.y),
                        strokeWidth = 3f
                    )
                    drawLine(
                        color = palette.goldBright.copy(alpha = 0.65f),
                        start = pt,
                        end = Offset(pt.x, pt.y + dir.y * cornerLen),
                        strokeWidth = 3f
                    )
                }
            }
        }

        content()
    }
}

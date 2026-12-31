package dz.masjidi.screen.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dz.masjidi.screen.data.ZelligeIconType
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * 3D Layered Icons inside Algerian Zellige Tiles with shadows, depth bevels, and golden sheen.
 * Supports all 10 required icons:
 * Mosque, Crescent, Mushaf, Tasbih, Qibla Compass, Balance Scale, Calendar, Zakat Box, Adhan Speaker, Settings.
 */
@Composable
fun Zellige3DIcon(
    type: ZelligeIconType,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val cx = w / 2f
        val cy = h / 2f
        val r = minOf(w, h) * 0.46f

        // 1. Drop shadow for 3D elevation
        drawRoundRect(
            color = Color(0x88000000),
            topLeft = Offset(w * 0.08f, h * 0.12f),
            size = Size(w * 0.86f, h * 0.86f),
            cornerRadius = CornerRadius(w * 0.22f, h * 0.22f)
        )

        // 2. Zellige tile base with emerald-gold 3D bevel gradient
        drawRoundRect(
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFF1A7A4E), Color(0xFF0A3D25), Color(0xFF062516)),
                start = Offset(0f, 0f),
                end = Offset(w, h)
            ),
            topLeft = Offset(w * 0.06f, h * 0.06f),
            size = Size(w * 0.86f, h * 0.86f),
            cornerRadius = CornerRadius(w * 0.22f, h * 0.22f)
        )

        // 3. Subtle inner 8-pointed star watermark inside tile
        val star = Path()
        for (i in 0 until 16) {
            val ang = i * PI / 8.0
            val rad = if (i % 2 == 0) r * 0.82f else r * 0.56f
            val px = cx + (rad * cos(ang)).toFloat()
            val py = cy + (rad * sin(ang)).toFloat()
            if (i == 0) star.moveTo(px, py) else star.lineTo(px, py)
        }
        star.close()
        drawPath(star, color = Color(0x22F6DC7F))

        // 4. Golden 3D border bevel
        drawRoundRect(
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFFFFF0A8), Color(0xFFD4AF37), Color(0xFF8A6B16)),
                start = Offset(0f, 0f),
                end = Offset(w, h)
            ),
            topLeft = Offset(w * 0.06f, h * 0.06f),
            size = Size(w * 0.86f, h * 0.86f),
            cornerRadius = CornerRadius(w * 0.22f, h * 0.22f),
            style = Stroke(width = w * 0.045f)
        )

        // 5. Top-left glossy sheen highlight
        drawRoundRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color(0x44FFFFFF), Color.Transparent),
                startY = h * 0.07f,
                endY = h * 0.45f
            ),
            topLeft = Offset(w * 0.10f, h * 0.08f),
            size = Size(w * 0.78f, h * 0.36f),
            cornerRadius = CornerRadius(w * 0.18f, h * 0.18f)
        )

        val goldBrush = Brush.linearGradient(
            colors = listOf(Color(0xFFFFF2B2), Color(0xFFE5BD47), Color(0xFFA67C1E)),
            start = Offset(w * 0.2f, h * 0.2f),
            end = Offset(w * 0.8f, h * 0.8f)
        )
        val shadowOffset = Offset(w * 0.025f, h * 0.03f)

        // 6. Specific 3D icon foreground
        when (type) {
            ZelligeIconType.MOSQUE -> {
                val dome = Path().apply {
                    moveTo(cx, h * 0.24f)
                    cubicTo(w * 0.30f, h * 0.34f, w * 0.26f, h * 0.48f, w * 0.26f, h * 0.56f)
                    lineTo(w * 0.74f, h * 0.56f)
                    cubicTo(w * 0.74f, h * 0.48f, w * 0.70f, h * 0.34f, cx, h * 0.24f)
                    close()
                }
                drawPath(dome, brush = goldBrush)
                drawRect(brush = goldBrush, topLeft = Offset(w * 0.24f, h * 0.56f), size = Size(w * 0.52f, h * 0.20f))
                // Mihrab door cutout
                drawRoundRect(
                    color = Color(0xFF072B1A),
                    topLeft = Offset(w * 0.42f, h * 0.60f),
                    size = Size(w * 0.16f, h * 0.16f),
                    cornerRadius = CornerRadius(w * 0.08f, h * 0.08f)
                )
                // Finial
                drawLine(color = Color(0xFFFFF0A8), start = Offset(cx, h * 0.17f), end = Offset(cx, h * 0.25f), strokeWidth = w * 0.04f, cap = StrokeCap.Round)
            }

            ZelligeIconType.CRESCENT -> {
                drawCircle(color = Color(0x55000000), radius = r * 0.55f, center = Offset(cx, cy) + shadowOffset)
                drawCircle(brush = goldBrush, radius = r * 0.55f, center = Offset(cx, cy))
                drawCircle(color = Color(0xFF0B4128), radius = r * 0.46f, center = Offset(cx + r * 0.22f, cy - r * 0.10f))
                // Star
                drawCircle(color = Color(0xFFFFF2B2), radius = r * 0.13f, center = Offset(cx + r * 0.34f, cy - r * 0.16f))
            }

            ZelligeIconType.MUSHAF -> {
                // Open book pages
                val leftPage = Path().apply {
                    moveTo(cx, h * 0.34f)
                    lineTo(w * 0.22f, h * 0.28f)
                    lineTo(w * 0.22f, h * 0.64f)
                    lineTo(cx, h * 0.70f)
                    close()
                }
                val rightPage = Path().apply {
                    moveTo(cx, h * 0.34f)
                    lineTo(w * 0.78f, h * 0.28f)
                    lineTo(w * 0.78f, h * 0.64f)
                    lineTo(cx, h * 0.70f)
                    close()
                }
                drawPath(leftPage, color = Color(0xFFFBF5E6))
                drawPath(rightPage, color = Color(0xFFEEDFB8))
                drawPath(leftPage, brush = goldBrush, style = Stroke(width = w * 0.035f))
                drawPath(rightPage, brush = goldBrush, style = Stroke(width = w * 0.035f))
                // Wooden Kursi stand X
                drawLine(brush = goldBrush, start = Offset(w * 0.32f, h * 0.68f), end = Offset(w * 0.64f, h * 0.80f), strokeWidth = w * 0.05f, cap = StrokeCap.Round)
                drawLine(brush = goldBrush, start = Offset(w * 0.68f, h * 0.68f), end = Offset(w * 0.36f, h * 0.80f), strokeWidth = w * 0.05f, cap = StrokeCap.Round)
            }

            ZelligeIconType.TASBIH -> {
                // Loop of golden beads
                val beadCount = 10
                for (i in 0 until beadCount) {
                    val ang = (i * 2.0 * PI / beadCount) - PI / 2
                    val bx = cx + (r * 0.52f * cos(ang)).toFloat()
                    val by = cy - h * 0.04f + (r * 0.48f * sin(ang)).toFloat()
                    drawCircle(brush = goldBrush, radius = w * 0.06f, center = Offset(bx, by))
                }
                // Tassel at bottom
                drawLine(brush = goldBrush, start = Offset(cx, h * 0.68f), end = Offset(cx, h * 0.82f), strokeWidth = w * 0.06f, cap = StrokeCap.Round)
            }

            ZelligeIconType.QIBLA -> {
                drawCircle(brush = goldBrush, radius = r * 0.62f, center = Offset(cx, cy), style = Stroke(width = w * 0.05f))
                // Compass needle pointing NE
                val needle = Path().apply {
                    moveTo(cx + r * 0.38f, cy - r * 0.38f)
                    lineTo(cx + r * 0.08f, cy + r * 0.08f)
                    lineTo(cx - r * 0.30f, cy + r * 0.30f)
                    lineTo(cx - r * 0.08f, cy - r * 0.08f)
                    close()
                }
                drawPath(needle, brush = goldBrush)
                drawCircle(color = Color(0xFF0A3D25), radius = w * 0.05f, center = Offset(cx, cy))
            }

            ZelligeIconType.SCALE -> {
                // Pillar & beam
                drawLine(brush = goldBrush, start = Offset(cx, h * 0.24f), end = Offset(cx, h * 0.76f), strokeWidth = w * 0.055f, cap = StrokeCap.Round)
                drawLine(brush = goldBrush, start = Offset(w * 0.24f, h * 0.34f), end = Offset(w * 0.76f, h * 0.34f), strokeWidth = w * 0.05f, cap = StrokeCap.Round)
                drawLine(brush = goldBrush, start = Offset(w * 0.34f, h * 0.76f), end = Offset(w * 0.66f, h * 0.76f), strokeWidth = w * 0.06f, cap = StrokeCap.Round)
                // Left & right pans
                drawArc(brush = goldBrush, startAngle = 0f, sweepAngle = 180f, useCenter = true, topLeft = Offset(w * 0.16f, h * 0.46f), size = Size(w * 0.22f, h * 0.18f))
                drawArc(brush = goldBrush, startAngle = 0f, sweepAngle = 180f, useCenter = true, topLeft = Offset(w * 0.62f, h * 0.46f), size = Size(w * 0.22f, h * 0.18f))
            }

            ZelligeIconType.CALENDAR -> {
                drawRoundRect(
                    color = Color(0xFFFBF5E6),
                    topLeft = Offset(w * 0.22f, h * 0.26f),
                    size = Size(w * 0.56f, h * 0.52f),
                    cornerRadius = CornerRadius(w * 0.08f, h * 0.08f)
                )
                drawRoundRect(
                    brush = goldBrush,
                    topLeft = Offset(w * 0.22f, h * 0.26f),
                    size = Size(w * 0.56f, h * 0.16f),
                    cornerRadius = CornerRadius(w * 0.06f, h * 0.06f)
                )
                // Grid dots
                for (row in 0..1) {
                    for (col in 0..2) {
                        drawCircle(
                            color = Color(0xFF0B3D26),
                            radius = w * 0.035f,
                            center = Offset(w * (0.33f + col * 0.17f), h * (0.53f + row * 0.14f))
                        )
                    }
                }
            }

            ZelligeIconType.ZAKAT -> {
                // Treasury / Zakat box
                drawRoundRect(
                    brush = goldBrush,
                    topLeft = Offset(w * 0.22f, h * 0.36f),
                    size = Size(w * 0.56f, h * 0.42f),
                    cornerRadius = CornerRadius(w * 0.08f, h * 0.08f)
                )
                // Coin slot & coin above
                drawLine(color = Color(0xFF072B1A), start = Offset(w * 0.36f, h * 0.46f), end = Offset(w * 0.64f, h * 0.46f), strokeWidth = w * 0.05f, cap = StrokeCap.Round)
                drawCircle(color = Color(0xFFFFF4BD), radius = w * 0.09f, center = Offset(cx, h * 0.26f))
            }

            ZelligeIconType.SPEAKER -> {
                // Minaret megaphone / Adhan speaker
                val horn = Path().apply {
                    moveTo(w * 0.24f, h * 0.44f)
                    lineTo(w * 0.42f, h * 0.44f)
                    lineTo(w * 0.62f, h * 0.26f)
                    lineTo(w * 0.62f, h * 0.74f)
                    lineTo(w * 0.42f, h * 0.56f)
                    lineTo(w * 0.24f, h * 0.56f)
                    close()
                }
                drawPath(horn, brush = goldBrush)
                // Sound waves
                drawArc(color = Color(0xFFFFF0A8), startAngle = -45f, sweepAngle = 90f, useCenter = false, topLeft = Offset(w * 0.56f, h * 0.34f), size = Size(w * 0.18f, h * 0.32f), style = Stroke(width = w * 0.04f, cap = StrokeCap.Round))
                drawArc(color = Color(0xFFFFF0A8), startAngle = -45f, sweepAngle = 90f, useCenter = false, topLeft = Offset(w * 0.62f, h * 0.26f), size = Size(w * 0.22f, h * 0.48f), style = Stroke(width = w * 0.035f, cap = StrokeCap.Round))
            }

            ZelligeIconType.SETTINGS -> {
                // Gear
                val teeth = 8
                for (i in 0 until teeth) {
                    val ang = i * 2.0 * PI / teeth
                    val x1 = cx + (r * 0.35f * cos(ang)).toFloat()
                    val y1 = cy + (r * 0.35f * sin(ang)).toFloat()
                    val x2 = cx + (r * 0.62f * cos(ang)).toFloat()
                    val y2 = cy + (r * 0.62f * sin(ang)).toFloat()
                    drawLine(brush = goldBrush, start = Offset(x1, y1), end = Offset(x2, y2), strokeWidth = w * 0.09f, cap = StrokeCap.Round)
                }
                drawCircle(brush = goldBrush, radius = r * 0.44f, center = Offset(cx, cy))
                drawCircle(color = Color(0xFF0A3D25), radius = r * 0.20f, center = Offset(cx, cy))
            }

            ZelligeIconType.KEY -> {
                // Golden Key bow (ring) on right, shaft & teeth to left
                drawCircle(
                    brush = goldBrush,
                    radius = r * 0.34f,
                    center = Offset(w * 0.64f, h * 0.44f),
                    style = Stroke(width = w * 0.08f)
                )
                drawLine(
                    brush = goldBrush,
                    start = Offset(w * 0.50f, h * 0.48f),
                    end = Offset(w * 0.22f, h * 0.72f),
                    strokeWidth = w * 0.08f,
                    cap = StrokeCap.Round
                )
                drawLine(
                    brush = goldBrush,
                    start = Offset(w * 0.32f, h * 0.63f),
                    end = Offset(w * 0.40f, h * 0.73f),
                    strokeWidth = w * 0.07f,
                    cap = StrokeCap.Round
                )
                drawLine(
                    brush = goldBrush,
                    start = Offset(w * 0.24f, h * 0.70f),
                    end = Offset(w * 0.31f, h * 0.79f),
                    strokeWidth = w * 0.07f,
                    cap = StrokeCap.Round
                )
            }
        }
    }
}

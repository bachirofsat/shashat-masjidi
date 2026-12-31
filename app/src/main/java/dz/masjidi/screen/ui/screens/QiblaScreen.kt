package dz.masjidi.screen.ui.screens

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dz.masjidi.screen.calc.HijriCalendarHelper
import dz.masjidi.screen.calc.PrayerTimeCalculator
import dz.masjidi.screen.data.MosqueSettings
import dz.masjidi.screen.data.ZelligeIconType
import dz.masjidi.screen.ui.components.TvActionCard
import dz.masjidi.screen.ui.components.Zellige3DIcon
import dz.masjidi.screen.ui.theme.LocalMasjidiFonts
import dz.masjidi.screen.ui.theme.LocalMasjidiPalette
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun QiblaScreen(
    settings: MosqueSettings,
    onBack: () -> Unit
) {
    val palette = LocalMasjidiPalette.current
    val fonts = LocalMasjidiFonts.current
    val context = LocalContext.current

    val qiblaAngle = remember(settings.latitude, settings.longitude) {
        PrayerTimeCalculator.calculateQiblaAngle(settings.latitude, settings.longitude)
    }
    val distanceKm = remember(settings.latitude, settings.longitude) {
        PrayerTimeCalculator.calculateDistanceToMakkahKm(settings.latitude, settings.longitude)
    }

    var deviceAzimuth by remember { mutableFloatStateOf(0f) }
    var hasCompassSensor by remember { mutableStateOf(false) }

    DisposableEffect(context) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val rotationSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
        val accelSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val magSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)

        var gravity: FloatArray? = null
        var geomagnetic: FloatArray? = null

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                when (event.sensor.type) {
                    Sensor.TYPE_ROTATION_VECTOR -> {
                        val rotMatrix = FloatArray(9)
                        val orientation = FloatArray(3)
                        SensorManager.getRotationMatrixFromVector(rotMatrix, event.values)
                        SensorManager.getOrientation(rotMatrix, orientation)
                        val deg = ((Math.toDegrees(orientation[0].toDouble()) + 360.0) % 360.0).toFloat()
                        deviceAzimuth = deg
                    }
                    Sensor.TYPE_ACCELEROMETER -> {
                        gravity = event.values.clone()
                    }
                    Sensor.TYPE_MAGNETIC_FIELD -> {
                        geomagnetic = event.values.clone()
                    }
                }
                if (rotationSensor == null && gravity != null && geomagnetic != null) {
                    val r = FloatArray(9)
                    val i = FloatArray(9)
                    if (SensorManager.getRotationMatrix(r, i, gravity, geomagnetic)) {
                        val orientation = FloatArray(3)
                        SensorManager.getOrientation(r, orientation)
                        val deg = ((Math.toDegrees(orientation[0].toDouble()) + 360.0) % 360.0).toFloat()
                        deviceAzimuth = deg
                    }
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }

        if (sensorManager != null) {
            if (rotationSensor != null) {
                hasCompassSensor = true
                sensorManager.registerListener(listener, rotationSensor, SensorManager.SENSOR_DELAY_UI)
            } else if (accelSensor != null && magSensor != null) {
                hasCompassSensor = true
                sensorManager.registerListener(listener, accelSensor, SensorManager.SENSOR_DELAY_UI)
                sensorManager.registerListener(listener, magSensor, SensorManager.SENSOR_DELAY_UI)
            }
        }

        onDispose {
            sensorManager?.unregisterListener(listener)
        }
    }

    val animatedDialRotation by animateFloatAsState(
        targetValue = if (hasCompassSensor) -deviceAzimuth else 0f,
        label = "compassDial"
    )
    val qiblaPointerAngle = qiblaAngle.toFloat() + animatedDialRotation

    val angleFormatted = HijriCalendarHelper.formatDigits(
        String.format(java.util.Locale.US, "%.1f°", qiblaAngle),
        settings.useArabicIndicDigits
    )
    val distFormatted = HijriCalendarHelper.formatDigits(
        "${distanceKm.roundToInt()} كم",
        settings.useArabicIndicDigits
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(18.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Zellige3DIcon(type = ZelligeIconType.QIBLA, size = 44.dp)
                Column {
                    Text(
                        text = "اتجاه القبلة المشرفة",
                        color = palette.goldBright,
                        fontFamily = fonts.calligraphic,
                        fontWeight = FontWeight.Bold,
                        fontSize = 28.sp
                    )
                    Text(
                        text = "${settings.mosqueName} — ${settings.communeName}، ${settings.wilayaName}",
                        color = palette.mutedText,
                        fontFamily = fonts.body,
                        fontSize = 14.sp
                    )
                }
            }

            TvActionCard(onClick = onBack) {
                Text("رجوع للشاشة الرئيسية", color = palette.ivory, fontFamily = fonts.body, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            }
        }

        // Main Content: Large Golden Compass + Info Cards
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            // Giant Golden Compass with Kaaba Icon
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(320.dp)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val radius = size.minDimension * 0.45f

                    // Outer dark emerald circle with golden bezel
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0xFF135E3A), Color(0xFF062516)),
                            center = Offset(cx, cy),
                            radius = radius
                        ),
                        radius = radius,
                        center = Offset(cx, cy)
                    )
                    drawCircle(
                        brush = Brush.linearGradient(
                            colors = listOf(Color(0xFFFFF0A8), Color(0xFFD4AF37), Color(0xFF8A6B16))
                        ),
                        radius = radius,
                        center = Offset(cx, cy),
                        style = Stroke(width = 6f)
                    )

                    // Degree ticks rotated with North
                    rotate(degrees = animatedDialRotation, pivot = Offset(cx, cy)) {
                        for (deg in 0 until 360 step 10) {
                            val isMajor = deg % 90 == 0
                            val rad = Math.toRadians((deg - 90).toDouble())
                            val inner = if (isMajor) radius * 0.78f else radius * 0.88f
                            val outer = radius * 0.96f
                            drawLine(
                                color = if (deg == 0) Color(0xFFE74C3C) else Color(0xFFD4AF37),
                                start = Offset(cx + (inner * cos(rad)).toFloat(), cy + (inner * sin(rad)).toFloat()),
                                end = Offset(cx + (outer * cos(rad)).toFloat(), cy + (outer * sin(rad)).toFloat()),
                                strokeWidth = if (isMajor) 4f else 1.8f,
                                cap = StrokeCap.Round
                            )
                        }
                    }

                    // Golden Qibla Arrow + Kaaba Icon at tip
                    rotate(degrees = qiblaPointerAngle, pivot = Offset(cx, cy)) {
                        val arrowPath = Path().apply {
                            moveTo(cx, cy - radius * 0.74f)
                            lineTo(cx + 20f, cy - radius * 0.12f)
                            lineTo(cx, cy - radius * 0.24f)
                            lineTo(cx - 20f, cy - radius * 0.12f)
                            close()
                        }
                        drawPath(
                            arrowPath,
                            brush = Brush.verticalGradient(
                                colors = listOf(Color(0xFFFFF5B8), Color(0xFFD4AF37))
                            )
                        )
                        // Tail line
                        drawLine(
                            color = Color(0xAAFFFFFF),
                            start = Offset(cx, cy),
                            end = Offset(cx, cy + radius * 0.45f),
                            strokeWidth = 4f,
                            cap = StrokeCap.Round
                        )

                        // Kaaba cube icon at the tip of Qibla arrow
                        val kSize = 30f
                        val kx = cx - kSize / 2f
                        val ky = cy - radius * 0.92f
                        drawRect(
                            color = Color(0xFF121212),
                            topLeft = Offset(kx, ky),
                            size = Size(kSize, kSize)
                        )
                        drawRect(
                            color = Color(0xFFD4AF37),
                            topLeft = Offset(kx, ky + kSize * 0.22f),
                            size = Size(kSize, kSize * 0.16f)
                        )
                        drawRect(
                            color = Color(0xFFF6DC7F),
                            topLeft = Offset(kx, ky),
                            size = Size(kSize, kSize),
                            style = Stroke(width = 2f)
                        )
                    }

                    // Center hub
                    drawCircle(color = Color(0xFFF6DC7F), radius = 10f, center = Offset(cx, cy))
                    drawCircle(color = Color(0xFF062516), radius = 4f, center = Offset(cx, cy))
                }

                // Cardinal Arabic labels around compass
                Text("ش", color = Color(0xFFFF7675), fontFamily = fonts.body, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, modifier = Modifier.align(Alignment.TopCenter).padding(top = 2.dp))
                Text("ج", color = palette.goldBright, fontFamily = fonts.body, fontWeight = FontWeight.Bold, fontSize = 16.sp, modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 2.dp))
                Text("ق", color = palette.goldBright, fontFamily = fonts.body, fontWeight = FontWeight.Bold, fontSize = 16.sp, modifier = Modifier.align(Alignment.CenterStart).padding(start = 2.dp))
                Text("غ", color = palette.goldBright, fontFamily = fonts.body, fontWeight = FontWeight.Bold, fontSize = 16.sp, modifier = Modifier.align(Alignment.CenterEnd).padding(end = 2.dp))
            }

            // Right/Left Info Metrics Panel
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.widthIn(min = 260.dp, max = 380.dp)
            ) {
                QiblaStatCard("زاوية القبلة من الشمال الحقيقي", angleFormatted)
                QiblaStatCard("المسافة إلى مكة المكرمة", distFormatted)
                QiblaStatCard(
                    "إحداثيات المسجد",
                    HijriCalendarHelper.formatDigits(
                        String.format(java.util.Locale.US, "%.4f° N , %.4f° E", settings.latitude, settings.longitude),
                        settings.useArabicIndicDigits
                    )
                )
                QiblaStatCard(
                    "حالة حساس البوصلة",
                    if (hasCompassSensor) "متصل — البوصلة الحية مفعّلة" else "شاشة ثابتة (بدون حساس بوصلة — الشمال للأعلى)"
                )
            }
        }
    }
}

@Composable
private fun QiblaStatCard(label: String, value: String) {
    val palette = LocalMasjidiPalette.current
    val fonts = LocalMasjidiFonts.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(palette.cardBg)
            .border(1.2.dp, palette.gold.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Text(label, color = palette.mutedText, fontFamily = fonts.body, fontSize = 13.sp)
        Spacer(Modifier.height(2.dp))
        Text(value, color = palette.goldBright, fontFamily = fonts.numeric, fontWeight = FontWeight.ExtraBold, fontSize = 22.sp)
    }
}

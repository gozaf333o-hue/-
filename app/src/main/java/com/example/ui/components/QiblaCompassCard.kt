package com.example.ui.components

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Mosque
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CityCoordinate
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.SanctuaryBorder
import com.example.ui.theme.SanctuaryCard
import com.example.ui.theme.SanctuaryDeep
import com.example.ui.theme.SanctuaryElevated
import com.example.ui.theme.SanctuaryEmerald
import com.example.ui.theme.SanctuaryGold
import com.example.ui.theme.SanctuaryGoldBright
import com.example.ui.theme.SanctuaryIvory
import com.example.ui.theme.SanctuarySage
import com.example.util.PrayerTimeCalculator
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun QiblaCompassCard(
    activeCity: CityCoordinate,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val qiblaBearing = remember(activeCity.latitude, activeCity.longitude) {
        PrayerTimeCalculator.calculateQiblaBearingDegrees(
            activeCity.latitude,
            activeCity.longitude
        )
    }
    val distanceKm = remember(activeCity.latitude, activeCity.longitude) {
        PrayerTimeCalculator.calculateDistanceToMakkahKm(
            activeCity.latitude,
            activeCity.longitude
        )
    }

    var hasLiveSensor by remember { mutableStateOf(false) }
    var sensorAzimuthDeg by remember { mutableFloatStateOf(0f) }
    var manualHeadingDeg by remember { mutableFloatStateOf(0f) }
    var accuracyLabel by remember { mutableStateOf("جاري معايرة المستشعر...") }

    DisposableEffect(context) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val rotationVector = sensorManager?.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
        val accelerometer = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val magnetometer = sensorManager?.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)

        if (sensorManager == null || (rotationVector == null && (accelerometer == null || magnetometer == null))) {
            hasLiveSensor = false
            accuracyLabel = "وضع البوصلة اليدوي (لا يوجد مستشعر مغناطيسي متاح)"
            return@DisposableEffect onDispose {}
        }

        hasLiveSensor = true
        accuracyLabel = "يعمل بالمستشعر الحي — وجّه أعلى الهاتف نحو القبلة"

        val gravity = FloatArray(3)
        val geomagnetic = FloatArray(3)
        var hasGravity = false
        var hasMagnetic = false
        val rotationMatrix = FloatArray(9)
        val orientation = FloatArray(3)
        var smoothedAzimuth = 0f
        var initialized = false

        fun updateAzimuth(rawDeg: Float) {
            val normalized = ((rawDeg % 360f) + 360f) % 360f
            if (!initialized) {
                smoothedAzimuth = normalized
                initialized = true
            } else {
                var delta = normalized - smoothedAzimuth
                if (delta > 180f) delta -= 360f
                if (delta < -180f) delta += 360f
                smoothedAzimuth = ((smoothedAzimuth + delta * 0.22f) % 360f + 360f) % 360f
            }
            sensorAzimuthDeg = smoothedAzimuth
        }

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                when (event.sensor.type) {
                    Sensor.TYPE_ROTATION_VECTOR -> {
                        SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
                        SensorManager.getOrientation(rotationMatrix, orientation)
                        val deg = Math.toDegrees(orientation[0].toDouble()).toFloat()
                        updateAzimuth(deg)
                    }
                    Sensor.TYPE_ACCELEROMETER -> {
                        System.arraycopy(event.values, 0, gravity, 0, minOf(3, event.values.size))
                        hasGravity = true
                    }
                    Sensor.TYPE_MAGNETIC_FIELD -> {
                        System.arraycopy(event.values, 0, geomagnetic, 0, minOf(3, event.values.size))
                        hasMagnetic = true
                    }
                }
                if (rotationVector == null && hasGravity && hasMagnetic) {
                    if (SensorManager.getRotationMatrix(rotationMatrix, null, gravity, geomagnetic)) {
                        SensorManager.getOrientation(rotationMatrix, orientation)
                        val deg = Math.toDegrees(orientation[0].toDouble()).toFloat()
                        updateAzimuth(deg)
                    }
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
                accuracyLabel = when (accuracy) {
                    SensorManager.SENSOR_STATUS_ACCURACY_HIGH -> "دقة البوصلة عالية ✓"
                    SensorManager.SENSOR_STATUS_ACCURACY_MEDIUM -> "دقة متوسطة — حرّك الهاتف على شكل ∞"
                    else -> "حرّك الهاتف بشكل رقم ٨ لمعايرة البوصلة"
                }
            }
        }

        if (rotationVector != null) {
            sensorManager.registerListener(listener, rotationVector, SensorManager.SENSOR_DELAY_UI)
        } else {
            if (accelerometer != null) {
                sensorManager.registerListener(listener, accelerometer, SensorManager.SENSOR_DELAY_UI)
            }
            if (magnetometer != null) {
                sensorManager.registerListener(listener, magnetometer, SensorManager.SENSOR_DELAY_UI)
            }
        }

        onDispose {
            sensorManager.unregisterListener(listener)
        }
    }

    val activeHeading = if (hasLiveSensor) sensorAzimuthDeg.toDouble() else manualHeadingDeg.toDouble()
    val relativeQiblaDeg = PrayerTimeCalculator.qiblaArrowAngleDegrees(qiblaBearing, activeHeading)
    val aligned = PrayerTimeCalculator.isFacingQibla(qiblaBearing, activeHeading, toleranceDeg = 8.0)

    val alignedColor = Color(0xFF2ECC71)
    val borderColor = if (aligned) alignedColor else SanctuaryGold.copy(alpha = 0.55f)

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = SanctuaryCard,
        border = BorderStroke(1.5.dp, borderColor),
        modifier = modifier
            .fillMaxWidth()
            .testTag("qibla_compass_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(
                        imageVector = Icons.Rounded.Explore,
                        contentDescription = null,
                        tint = if (aligned) alignedColor else SanctuaryGoldBright
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "بوصلة اتجاه القبلة المشرفة",
                            style = MaterialTheme.typography.titleMedium,
                            color = SanctuaryGoldBright,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = accuracyLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (aligned) alignedColor else SanctuarySage
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (aligned) alignedColor.copy(alpha = 0.22f) else SanctuaryElevated
                ) {
                    Text(
                        text = "${qiblaBearing.roundToInt()}°",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = if (aligned) alignedColor else SanctuaryGoldBright,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            // Live Architectural Compass Dial
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(230.dp)
                    .padding(4.dp)
            ) {
                Canvas(modifier = Modifier.size(220.dp)) {
                    val center = Offset(size.width / 2f, size.height / 2f)
                    val outerRadius = size.minDimension / 2f - 8.dp.toPx()

                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0xFF173D30), SanctuaryDeep),
                            center = center,
                            radius = outerRadius
                        ),
                        radius = outerRadius,
                        center = center
                    )

                    // Alignment Ring
                    drawCircle(
                        color = if (aligned) alignedColor else SanctuaryGold.copy(alpha = 0.7f),
                        radius = outerRadius,
                        center = center,
                        style = Stroke(width = if (aligned) 4.dp.toPx() else 2.5.dp.toPx())
                    )

                    // Fixed top phone-heading reference marker
                    drawLine(
                        color = SanctuaryIvory.copy(alpha = 0.85f),
                        start = Offset(center.x, center.y - outerRadius - 6.dp.toPx()),
                        end = Offset(center.x, center.y - outerRadius + 8.dp.toPx()),
                        strokeWidth = 3.dp.toPx(),
                        cap = StrokeCap.Round
                    )

                    // Rotating Compass Rose (-activeHeading)
                    rotate(degrees = (-activeHeading).toFloat(), pivot = center) {
                        for (deg in 0 until 360 step 10) {
                            val rad = Math.toRadians((deg - 90).toDouble())
                            val isMajor = deg % 90 == 0
                            val isMedium = deg % 30 == 0
                            val tickLen = when {
                                isMajor -> 14.dp.toPx()
                                isMedium -> 9.dp.toPx()
                                else -> 5.dp.toPx()
                            }
                            val startR = outerRadius - tickLen
                            val tickColor = when {
                                deg == 0 -> Color(0xFFE74C3C) // True North
                                isMajor -> SanctuaryGoldBright
                                else -> SanctuarySage.copy(alpha = 0.55f)
                            }
                            drawLine(
                                color = tickColor,
                                start = Offset(
                                    center.x + (startR * cos(rad)).toFloat(),
                                    center.y + (startR * sin(rad)).toFloat()
                                ),
                                end = Offset(
                                    center.x + (outerRadius * cos(rad)).toFloat(),
                                    center.y + (outerRadius * sin(rad)).toFloat()
                                ),
                                strokeWidth = if (isMajor) 2.5.dp.toPx() else 1.2.dp.toPx(),
                                cap = StrokeCap.Round
                            )
                        }
                    }

                    // Inner Sacred Circle
                    drawCircle(
                        color = SanctuaryGold.copy(alpha = 0.25f),
                        radius = outerRadius * 0.62f,
                        center = center,
                        style = Stroke(width = 1.2.dp.toPx())
                    )

                    // Qibla Kaaba Pointer Needle rotated to relativeQiblaDeg
                    rotate(degrees = relativeQiblaDeg.toFloat(), pivot = center) {
                        val needleTipY = center.y - outerRadius * 0.72f
                        val needleTailY = center.y + outerRadius * 0.35f

                        val pointerColor = if (aligned) alignedColor else SanctuaryGoldBright

                        val needlePath = Path().apply {
                            moveTo(center.x, needleTipY)
                            lineTo(center.x - 10.dp.toPx(), center.y)
                            lineTo(center.x, needleTailY)
                            lineTo(center.x + 10.dp.toPx(), center.y)
                            close()
                        }
                        drawPath(path = needlePath, color = pointerColor.copy(alpha = 0.85f))

                        // Kaaba icon emblem at tip of Qibla arrow
                        val kSize = 18.dp.toPx()
                        val kTop = needleTipY - kSize * 0.75f
                        drawRoundRect(
                            color = Color(0xFF111214),
                            topLeft = Offset(center.x - kSize / 2f, kTop),
                            size = Size(kSize, kSize),
                            cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
                        )
                        drawRoundRect(
                            color = pointerColor,
                            topLeft = Offset(center.x - kSize / 2f, kTop),
                            size = Size(kSize, kSize),
                            cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx()),
                            style = Stroke(width = 2.dp.toPx())
                        )
                        // Gold Kiswah band inside miniature Kaaba
                        drawLine(
                            color = SanctuaryGoldBright,
                            start = Offset(center.x - kSize / 2f + 2.dp.toPx(), kTop + kSize * 0.35f),
                            end = Offset(center.x + kSize / 2f - 2.dp.toPx(), kTop + kSize * 0.35f),
                            strokeWidth = 2.dp.toPx()
                        )
                    }

                    // Center pivot dot
                    drawCircle(
                        color = SanctuaryIvory,
                        radius = 5.dp.toPx(),
                        center = center
                    )
                }

                // Cardinal overlay badge centered inside bottom half
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 8.dp)
                        .clip(RoundedCornerShape(50))
                        .background(SanctuaryDeep.copy(alpha = 0.88f))
                        .padding(horizontal = 10.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = if (aligned) "مكة المكرمة أمامك ✓" else "الكعبة • ${qiblaBearing.roundToInt()}°",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (aligned) alignedColor else SanctuaryGoldBright,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            if (aligned) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = alignedColor.copy(alpha = 0.18f),
                    border = BorderStroke(1.dp, alignedColor),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = alignedColor,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "أنت الآن متجه نحو القبلة المشرفة ✓",
                            style = MaterialTheme.typography.labelLarge,
                            color = alignedColor,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Readouts Row
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = SanctuaryElevated,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("زاوية القبلة", style = MaterialTheme.typography.labelSmall, color = SanctuarySage)
                        Text(
                            text = "${qiblaBearing.roundToInt()}° من الشمال",
                            style = MaterialTheme.typography.labelMedium,
                            color = SanctuaryGoldBright,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("اتجاه الهاتف", style = MaterialTheme.typography.labelSmall, color = SanctuarySage)
                        Text(
                            text = "${activeHeading.roundToInt()}°",
                            style = MaterialTheme.typography.labelMedium,
                            color = SanctuaryIvory,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("البعد عن مكة", style = MaterialTheme.typography.labelSmall, color = SanctuarySage)
                        Text(
                            text = "$distanceKm كم",
                            style = MaterialTheme.typography.labelMedium,
                            color = SanctuaryGoldBright,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            if (!hasLiveSensor) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "حرّك المؤشر لتجربة اتجاه الشمال وتدوير البوصلة يدوياً:",
                        style = MaterialTheme.typography.labelSmall,
                        color = SanctuarySage,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Slider(
                        value = manualHeadingDeg,
                        onValueChange = { manualHeadingDeg = it },
                        valueRange = 0f..359f,
                        colors = SliderDefaults.colors(
                            thumbColor = SanctuaryGoldBright,
                            activeTrackColor = SanctuaryGold
                        ),
                        modifier = Modifier.testTag("qibla_manual_heading_slider")
                    )
                }
            }
        }
    }
}

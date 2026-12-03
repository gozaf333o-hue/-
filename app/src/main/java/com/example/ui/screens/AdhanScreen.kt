package com.example.ui.screens

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.LocationCity
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Mosque
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.QuranCatalog
import com.example.localization.LocalAppStrings
import com.example.model.AdhanPlaybackPhase
import com.example.model.CityCoordinate
import com.example.model.PrayerTimeEntry
import com.example.model.PreAdhanSettings
import com.example.ui.components.QiblaCompassCard
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.SanctuaryAmber
import com.example.ui.theme.SanctuaryBorder
import com.example.ui.theme.SanctuaryCard
import com.example.ui.theme.SanctuaryDeep
import com.example.ui.theme.SanctuaryElevated
import com.example.ui.theme.SanctuaryEmerald
import com.example.ui.theme.SanctuaryError
import com.example.ui.theme.SanctuaryGold
import com.example.ui.theme.SanctuaryGoldBright
import com.example.ui.theme.SanctuaryIvory
import com.example.ui.theme.SanctuarySage
import com.example.util.LocationRegionHelper
import com.example.util.PrayerTimeCalculator
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun AdhanScreen(
    activeCity: CityCoordinate,
    isDetectingLocation: Boolean,
    locationStatusMessage: String?,
    adhanMasterEnabled: Boolean,
    prayerTimes: List<PrayerTimeEntry>,
    nextPrayerCountdown: String,
    adhanPhase: AdhanPlaybackPhase,
    currentHadith: String,
    preAdhanSettings: PreAdhanSettings,
    onSelectCity: (String) -> Unit,
    onDetectGpsLocation: () -> Unit,
    onSetMasterEnabled: (Boolean) -> Unit,
    onTogglePrayerAlarm: (String) -> Unit,
    onTestHadithThenAdhan: () -> Unit,
    onStopAdhan: () -> Unit,
    onSetPreAdhanEnabled: (Boolean) -> Unit,
    onSetPreAdhanMinutes: (Int) -> Unit,
    onTestPreAdhanWuduAlert: () -> Unit,
    modifier: Modifier = Modifier,
    topContent: (@Composable () -> Unit)? = null
) {
    val context = LocalContext.current
    val strings = LocalAppStrings.current
    val nextPrayer = prayerTimes.firstOrNull { it.isNext }
    var locationPermissionDenied by remember { mutableStateOf(false) }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            locationPermissionDenied = false
            onDetectGpsLocation()
        } else {
            locationPermissionDenied = true
        }
    }

    fun requestLocationAndDetect() {
        if (LocationRegionHelper.hasLocationPermission(context)) {
            locationPermissionDenied = false
            onDetectGpsLocation()
        } else {
            locationPermissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        topContent?.invoke()

        // Next Prayer Countdown Hero
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = SanctuaryEmerald,
            border = BorderStroke(1.2.dp, SanctuaryGold.copy(alpha = 0.6f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Mosque,
                            contentDescription = null,
                            tint = SanctuaryGoldBright
                        )
                        Spacer(modifier = Modifier.size(8.dp))
                        Text(
                            text = "${strings.nextPrayerLabel}: ${nextPrayer?.arabicName ?: "الفجر"}",
                            style = MaterialTheme.typography.titleMedium,
                            color = SanctuaryIvory,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Switch(
                        checked = adhanMasterEnabled,
                        onCheckedChange = onSetMasterEnabled,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = SanctuaryDeep,
                            checkedTrackColor = SanctuaryGold
                        ),
                        modifier = Modifier.testTag("adhan_master_switch")
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = nextPrayerCountdown,
                    style = MaterialTheme.typography.displayLarge,
                    fontSize = 38.sp,
                    color = SanctuaryGoldBright,
                    letterSpacing = 2.sp
                )
                Text(
                    text = "المتبقي على أذان ${nextPrayer?.arabicName ?: ""} (${nextPrayer?.timeFormatted ?: ""}) • ${activeCity.name}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = SanctuarySage,
                    textAlign = TextAlign.Center
                )
            }
        }

        // Live Sensor-Driven Qibla Compass Card
        QiblaCompassCard(activeCity = activeCity)

        // Google Maps & GPS Region Card
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = SanctuaryCard,
            border = BorderStroke(
                1.dp,
                if (activeCity.isGpsDetected) SanctuaryGold else SanctuaryBorder
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(
                            imageVector = Icons.Rounded.Map,
                            contentDescription = null,
                            tint = SanctuaryGoldBright
                        )
                        Spacer(modifier = Modifier.size(8.dp))
                        Column {
                            Text(
                                text = "الأذان حسب منطقتك وخرائط جوجل",
                                style = MaterialTheme.typography.titleMedium,
                                color = SanctuaryGoldBright,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (activeCity.isGpsDetected) {
                                    "منطقة محددة تلقائياً بالموقع: ${activeCity.name}"
                                } else {
                                    "المدينة المختارة: ${activeCity.name}"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = SanctuarySage
                            )
                        }
                    }

                    // Mini Qibla Compass / Map Visual Badge
                    val qiblaBearing = remember(activeCity) {
                        PrayerTimeCalculator.calculateQiblaBearingDegrees(
                            activeCity.latitude,
                            activeCity.longitude
                        )
                    }
                    QiblaMapDial(bearingDegrees = qiblaBearing)
                }

                val qiblaDeg = PrayerTimeCalculator.calculateQiblaBearingDegrees(
                    activeCity.latitude,
                    activeCity.longitude
                ).toInt()
                val distanceKm = PrayerTimeCalculator.calculateDistanceToMakkahKm(
                    activeCity.latitude,
                    activeCity.longitude
                )

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SanctuaryElevated,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = String.format(
                                Locale.US,
                                "%.3f°, %.3f°",
                                activeCity.latitude,
                                activeCity.longitude
                            ),
                            style = MaterialTheme.typography.labelMedium,
                            color = SanctuaryIvory
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Explore,
                                contentDescription = null,
                                tint = SanctuaryGoldBright,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.size(4.dp))
                            Text(
                                text = "القبلة $qiblaDeg° • $distanceKm كم لمكة",
                                style = MaterialTheme.typography.labelMedium,
                                color = SanctuaryGoldBright
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { requestLocationAndDetect() },
                        enabled = !isDetectingLocation,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SanctuaryGold,
                            contentColor = SanctuaryDeep
                        ),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("detect_gps_region_button")
                    ) {
                        if (isDetectingLocation) {
                            CircularProgressIndicator(
                                color = SanctuaryDeep,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(18.dp)
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.MyLocation,
                                contentDescription = "تحديد منطقتي الحالية",
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(modifier = Modifier.size(6.dp))
                        Text(
                            text = strings.detectGpsButton,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    OutlinedButton(
                        onClick = { LocationRegionHelper.openRegionInGoogleMaps(context, activeCity) },
                        border = BorderStroke(1.dp, SanctuaryGold.copy(alpha = 0.7f)),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("open_google_maps_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Map,
                            contentDescription = strings.openGoogleMapsButton,
                            tint = SanctuaryGoldBright,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.size(6.dp))
                        Text(
                            text = strings.openGoogleMapsButton,
                            style = MaterialTheme.typography.labelMedium,
                            color = SanctuaryGoldBright,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                if (locationPermissionDenied) {
                    Text(
                        text = "يرجى السماح بإذن الموقع (ACCESS_COARSE_LOCATION) لضبط الأذان حسب منطقتك الحالية.",
                        style = MaterialTheme.typography.labelMedium,
                        color = SanctuaryAmber
                    )
                }
                if (!locationStatusMessage.isNullOrBlank()) {
                    Text(
                        text = locationStatusMessage,
                        style = MaterialTheme.typography.labelMedium,
                        color = SanctuaryGoldBright
                    )
                }

                // Preset Cities Quick Selector
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.LocationCity,
                        contentDescription = null,
                        tint = SanctuaryGold,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.size(6.dp))
                    Text(
                        text = "أو اختر مدينة يدوياً:",
                        style = MaterialTheme.typography.labelMedium,
                        color = SanctuarySage
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    QuranCatalog.cities.forEach { city ->
                        val selected = !activeCity.isGpsDetected && city.name == activeCity.name
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectCity(city.name) },
                            label = { Text(city.name) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = SanctuaryGold,
                                selectedLabelColor = SanctuaryDeep,
                                containerColor = SanctuaryElevated,
                                labelColor = SanctuaryIvory
                            ),
                            modifier = Modifier.testTag("city_${city.name}")
                        )
                    }
                }
            }
        }

        // Pre-Adhan Wudu Readiness Card (2 or 3 minutes before Adhan)
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = SanctuaryCard,
            border = BorderStroke(
                1.dp,
                if (preAdhanSettings.enabled) SanctuaryGold.copy(alpha = 0.55f) else SanctuaryBorder
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(
                            imageVector = Icons.Rounded.WaterDrop,
                            contentDescription = null,
                            tint = SanctuaryGoldBright
                        )
                        Spacer(modifier = Modifier.size(8.dp))
                        Column {
                            Text(
                                text = strings.preAdhanWuduTitle,
                                style = MaterialTheme.typography.titleMedium,
                                color = SanctuaryGoldBright,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "ينبهك قبل الأذان بـ ٢ أو ٣ دقائق: «هل أنت على وضوء؟»",
                                style = MaterialTheme.typography.labelMedium,
                                color = SanctuarySage
                            )
                        }
                    }
                    Switch(
                        checked = preAdhanSettings.enabled,
                        onCheckedChange = onSetPreAdhanEnabled,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = SanctuaryDeep,
                            checkedTrackColor = SanctuaryGold
                        ),
                        modifier = Modifier.testTag("pre_adhan_switch")
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(2 to strings.preAdhan2Min, 3 to strings.preAdhan3Min).forEach { (mins, label) ->
                        FilterChip(
                            selected = preAdhanSettings.minutesBefore == mins,
                            onClick = { onSetPreAdhanMinutes(mins) },
                            label = { Text(label, fontWeight = FontWeight.Bold) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = SanctuaryGold,
                                selectedLabelColor = SanctuaryDeep,
                                containerColor = SanctuaryElevated,
                                labelColor = SanctuaryIvory
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("pre_adhan_min_$mins")
                        )
                    }
                }

                val timeWord = if (preAdhanSettings.minutesBefore <= 2) "دقيقتين" else "ثلاث دقائق"
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SanctuaryEmerald.copy(alpha = 0.6f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "نص التنبيه: «حان الآن وقت الاستعداد لدخول الأذان، هل أنت على وضوء؟ بعد $timeWord يتم أذان ${nextPrayer?.arabicName ?: "الصلاة"}.»",
                        fontFamily = AmiriFontFamily,
                        fontSize = 18.sp,
                        lineHeight = 28.sp,
                        color = SanctuaryIvory,
                        modifier = Modifier.padding(12.dp)
                    )
                }

                OutlinedButton(
                    onClick = onTestPreAdhanWuduAlert,
                    border = BorderStroke(1.dp, SanctuaryGold.copy(alpha = 0.65f)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("test_pre_adhan_wudu_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.WaterDrop,
                        contentDescription = null,
                        tint = SanctuaryGoldBright,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.size(8.dp))
                    Text(
                        text = strings.testPreAdhanButton,
                        color = SanctuaryGoldBright,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Hadith Before Adhan Interactive Sequence Card
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = SanctuaryCard,
            border = BorderStroke(
                1.dp,
                if (adhanPhase != AdhanPlaybackPhase.IDLE) SanctuaryGold else SanctuaryBorder
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Campaign,
                        contentDescription = null,
                        tint = SanctuaryGoldBright
                    )
                    Spacer(modifier = Modifier.size(8.dp))
                    Text(
                        text = "تنبيه الأذان بحديث نبوي ثم الأذان",
                        style = MaterialTheme.typography.titleMedium,
                        color = SanctuaryGoldBright,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "عند دخول وقت الأذان يبدأ التطبيق بقراءة حديث شريف عن النبي ﷺ ثم يرفع الأذان مباشرة.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = SanctuarySage
                )

                Spacer(modifier = Modifier.height(12.dp))

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = SanctuaryElevated,
                    border = BorderStroke(1.dp, SanctuaryGold.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = adhanPhase.statusLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = SanctuaryGoldBright,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = currentHadith,
                            fontFamily = AmiriFontFamily,
                            fontSize = 19.sp,
                            lineHeight = 30.sp,
                            color = SanctuaryIvory,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                val isPlayingSequence = adhanPhase != AdhanPlaybackPhase.IDLE
                Button(
                    onClick = {
                        if (isPlayingSequence) onStopAdhan() else onTestHadithThenAdhan()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isPlayingSequence) SanctuaryError else SanctuaryGold,
                        contentColor = SanctuaryDeep
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("test_adhan_sequence_button")
                ) {
                    Icon(
                        imageVector = if (isPlayingSequence) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                        contentDescription = null
                    )
                    Spacer(modifier = Modifier.size(8.dp))
                    Text(
                        text = if (isPlayingSequence) "إيقاف التنبيه والأذان" else strings.testHadithAdhanButton,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // 5 Daily Prayer Times List
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "مواقيت الصلوات الخمس اليوم (${activeCity.name})",
                style = MaterialTheme.typography.titleMedium,
                color = SanctuaryIvory,
                fontWeight = FontWeight.Bold
            )
            prayerTimes.forEach { entry ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (entry.isNext) SanctuaryEmerald.copy(alpha = 0.7f) else SanctuaryCard,
                    border = BorderStroke(
                        1.dp,
                        if (entry.isNext) SanctuaryGold else SanctuaryBorder
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onTogglePrayerAlarm(entry.id) }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (entry.isNext) SanctuaryGoldBright else SanctuarySage
                                    )
                            )
                            Spacer(modifier = Modifier.size(12.dp))
                            Text(
                                text = entry.arabicName,
                                fontFamily = AmiriFontFamily,
                                fontSize = 21.sp,
                                fontWeight = FontWeight.Bold,
                                color = SanctuaryIvory
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = entry.timeFormatted,
                                style = MaterialTheme.typography.titleMedium,
                                color = if (entry.isNext) SanctuaryGoldBright else SanctuaryIvory,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.size(8.dp))
                            IconButton(
                                onClick = { onTogglePrayerAlarm(entry.id) },
                                modifier = Modifier.testTag("toggle_prayer_${entry.id}")
                            ) {
                                Icon(
                                    imageVector = if (entry.alarmEnabled && adhanMasterEnabled) {
                                        Icons.Rounded.Notifications
                                    } else {
                                        Icons.Rounded.NotificationsOff
                                    },
                                    contentDescription = "تبديل تنبيه ${entry.arabicName}",
                                    tint = if (entry.alarmEnabled && adhanMasterEnabled) SanctuaryGoldBright else SanctuarySage
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
private fun QiblaMapDial(bearingDegrees: Double) {
    Canvas(modifier = Modifier.size(52.dp)) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val radius = size.minDimension / 2f - 3.dp.toPx()

        drawCircle(
            color = SanctuaryElevated,
            radius = radius,
            center = center
        )
        drawCircle(
            color = SanctuaryGold,
            radius = radius,
            center = center,
            style = Stroke(width = 2.dp.toPx())
        )

        val rad = Math.toRadians(bearingDegrees - 90.0)
        val tip = Offset(
            x = center.x + (radius * 0.72f * cos(rad)).toFloat(),
            y = center.y + (radius * 0.72f * sin(rad)).toFloat()
        )
        drawLine(
            color = SanctuaryGoldBright,
            start = center,
            end = tip,
            strokeWidth = 3.dp.toPx(),
            cap = StrokeCap.Round
        )
        drawCircle(
            color = SanctuaryGoldBright,
            radius = 3.5.dp.toPx(),
            center = tip
        )
        drawCircle(
            color = SanctuaryIvory,
            radius = 2.5.dp.toPx(),
            center = center
        )
    }
}

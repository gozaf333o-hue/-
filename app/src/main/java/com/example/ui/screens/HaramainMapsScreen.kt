package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CompassCalibration
import androidx.compose.material.icons.rounded.DoorFront
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Mosque
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.HaramainMapsCatalog
import com.example.model.HaramMapPin
import com.example.model.HaramMosque
import com.example.model.MapPointCategory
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
import kotlin.math.roundToInt

enum class HaramainViewMode(val label: String) {
    MASJID_NABAWI("المسجد النبوي الشريف"),
    MASJID_HARAM("المسجد الحرام"),
    ZAMZAM_WELL("بئر زمزم المبارك"),
    SAUDI_KINGS("توسعات ملوك السعودية")
}

@Composable
fun HaramainMapsScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var viewMode by remember { mutableStateOf(HaramainViewMode.MASJID_NABAWI) }
    val selectedMosque = if (viewMode == HaramainViewMode.MASJID_HARAM) {
        HaramMosque.MASJID_HARAM
    } else {
        HaramMosque.MASJID_NABAWI
    }
    var selectedCategory by remember { mutableStateOf(MapPointCategory.ALL) }
    var searchQuery by remember { mutableStateOf("") }

    val allPins = remember(selectedMosque) { HaramainMapsCatalog.pinsFor(selectedMosque) }
    var selectedPin by remember(selectedMosque) { mutableStateOf(allPins.first()) }

    val filteredPins = remember(allPins, selectedCategory, searchQuery) {
        val q = searchQuery.trim()
        allPins.filter { pin ->
            val catOk = selectedCategory == MapPointCategory.ALL || pin.category == selectedCategory
            val queryOk = q.isBlank() ||
                pin.name.contains(q) ||
                pin.gateOrZoneCode.contains(q) ||
                pin.directionLabel.contains(q) ||
                pin.summary.contains(q)
            catOk && queryOk
        }
    }

    var mapScale by remember(selectedMosque) { mutableFloatStateOf(1f) }
    var offsetX by remember(selectedMosque) { mutableFloatStateOf(0f) }
    var offsetY by remember(selectedMosque) { mutableFloatStateOf(0f) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            // Haramain Maps + Zamzam + Saudi Kings Switcher Header
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = SanctuaryEmerald,
                border = BorderStroke(1.dp, SanctuaryGold.copy(alpha = 0.55f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = when (viewMode) {
                            HaramainViewMode.MASJID_NABAWI,
                            HaramainViewMode.MASJID_HARAM -> "خرائط الحرمين الشريفين التفاعلية"
                            HaramainViewMode.ZAMZAM_WELL -> "بئر زمزم المباركة"
                            HaramainViewMode.SAUDI_KINGS -> "عمارة الحرمين في عهد ملوك السعودية"
                        },
                        fontFamily = AmiriFontFamily,
                        fontSize = 23.sp,
                        fontWeight = FontWeight.Bold,
                        color = SanctuaryGoldBright
                    )
                    Text(
                        text = when (viewMode) {
                            HaramainViewMode.MASJID_NABAWI,
                            HaramainViewMode.MASJID_HARAM -> selectedMosque.citySubtitle
                            HaramainViewMode.ZAMZAM_WELL -> "تاريخها، فضائلها النبوية، موقعها تحت المطاف، والسقيا الحديثة"
                            HaramainViewMode.SAUDI_KINGS -> "أعمال جميع ملوك المملكة العربية السعودية في توسعة مكة والمدينة"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = SanctuaryIvory
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        HaramainViewMode.entries.forEach { mode ->
                            val isSelected = viewMode == mode
                            val modeIcon = when (mode) {
                                HaramainViewMode.MASJID_NABAWI,
                                HaramainViewMode.MASJID_HARAM -> Icons.Rounded.Mosque
                                HaramainViewMode.ZAMZAM_WELL -> Icons.Rounded.WaterDrop
                                HaramainViewMode.SAUDI_KINGS -> Icons.Rounded.AccountBalance
                            }
                            FilterChip(
                                selected = isSelected,
                                onClick = { viewMode = mode },
                                leadingIcon = {
                                    Icon(
                                        imageVector = modeIcon,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                label = {
                                    Text(
                                        text = mode.label,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = SanctuaryGold,
                                    selectedLabelColor = SanctuaryDeep,
                                    selectedLeadingIconColor = SanctuaryDeep,
                                    containerColor = SanctuaryCard,
                                    labelColor = SanctuaryIvory,
                                    iconColor = SanctuaryGoldBright
                                ),
                                modifier = Modifier.testTag("map_mosque_${mode.name.lowercase()}")
                            )
                        }
                    }
                }
            }
        }

        when (viewMode) {
            HaramainViewMode.ZAMZAM_WELL -> {
                zamzamWellItems(context = context)
            }
            HaramainViewMode.SAUDI_KINGS -> {
                saudiKingsExpansionItems(context = context)
            }
            HaramainViewMode.MASJID_NABAWI,
            HaramainViewMode.MASJID_HARAM -> {

        item {
            // Interactive Blueprint Canvas Card
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = SanctuaryCard,
                border = BorderStroke(1.dp, SanctuaryGold.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "اضغط على أي بوابة أو معلم لمعرفة التفاصيل (اسحب وكبّر الخريطة)",
                            style = MaterialTheme.typography.labelMedium,
                            color = SanctuarySage,
                            modifier = Modifier.weight(1f)
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                            IconButton(
                                onClick = { mapScale = (mapScale + 0.35f).coerceAtMost(2.5f) },
                                modifier = Modifier.size(40.dp)
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = "تكبير الخريطة", tint = SanctuaryGoldBright)
                            }
                            IconButton(
                                onClick = {
                                    mapScale = (mapScale - 0.35f).coerceAtLeast(1f)
                                    if (mapScale == 1f) {
                                        offsetX = 0f
                                        offsetY = 0f
                                    }
                                },
                                modifier = Modifier.size(40.dp)
                            ) {
                                Icon(Icons.Rounded.Remove, contentDescription = "تصغير الخريطة", tint = SanctuaryGoldBright)
                            }
                            IconButton(
                                onClick = {
                                    mapScale = 1f
                                    offsetX = 0f
                                    offsetY = 0f
                                },
                                modifier = Modifier.size(40.dp)
                            ) {
                                Icon(Icons.Rounded.Refresh, contentDescription = "إعادة ضبط الخريطة", tint = SanctuaryGoldBright)
                            }
                        }
                    }

                    // Keep LTR inside architectural map canvas so West=left and East=right consistently
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        BoxWithConstraints(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(330.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .clipToBounds()
                                .background(
                                    Brush.radialGradient(
                                        colors = listOf(Color(0xFF102B22), SanctuaryDeep)
                                    )
                                )
                                .border(1.dp, SanctuaryGold.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
                                .pointerInput(selectedMosque) {
                                    detectTransformGestures { _, pan, zoom, _ ->
                                        val nextScale = (mapScale * zoom).coerceIn(1f, 2.6f)
                                        mapScale = nextScale
                                        if (nextScale > 1.02f) {
                                            val maxPanX = size.width * (nextScale - 1f) * 0.5f
                                            val maxPanY = size.height * (nextScale - 1f) * 0.5f
                                            offsetX = (offsetX + pan.x).coerceIn(-maxPanX, maxPanX)
                                            offsetY = (offsetY + pan.y).coerceIn(-maxPanY, maxPanY)
                                        } else {
                                            offsetX = 0f
                                            offsetY = 0f
                                        }
                                    }
                                }
                        ) {
                            val widthPx = with(LocalDensity.current) { maxWidth.toPx() }
                            val heightPx = with(LocalDensity.current) { maxHeight.toPx() }

                            Canvas(modifier = Modifier.fillMaxSize()) {
                                fun tx(nx: Float): Float =
                                    ((nx - 0.5f) * mapScale + 0.5f) * size.width + offsetX

                                fun ty(ny: Float): Float =
                                    ((ny - 0.5f) * mapScale + 0.5f) * size.height + offsetY

                                fun tw(nw: Float): Float = nw * size.width * mapScale
                                fun th(nh: Float): Float = nh * size.height * mapScale

                                if (selectedMosque == HaramMosque.MASJID_NABAWI) {
                                    // Outer shaded courtyard (الساحات والمظلات)
                                    drawRoundRect(
                                        color = Color(0xFF17382D),
                                        topLeft = Offset(tx(0.11f), ty(0.08f)),
                                        size = Size(tw(0.70f), th(0.82f)),
                                        cornerRadius = CornerRadius(24f, 24f)
                                    )
                                    drawRoundRect(
                                        color = SanctuaryGold.copy(alpha = 0.32f),
                                        topLeft = Offset(tx(0.11f), ty(0.08f)),
                                        size = Size(tw(0.70f), th(0.82f)),
                                        cornerRadius = CornerRadius(24f, 24f),
                                        style = Stroke(width = 2f)
                                    )

                                    // Main Masjid Expansion Building
                                    drawRoundRect(
                                        color = Color(0xFF1C4738),
                                        topLeft = Offset(tx(0.17f), ty(0.14f)),
                                        size = Size(tw(0.60f), th(0.71f)),
                                        cornerRadius = CornerRadius(14f, 14f)
                                    )
                                    drawRoundRect(
                                        color = SanctuaryGold.copy(alpha = 0.65f),
                                        topLeft = Offset(tx(0.17f), ty(0.14f)),
                                        size = Size(tw(0.60f), th(0.71f)),
                                        cornerRadius = CornerRadius(14f, 14f),
                                        style = Stroke(width = 3f)
                                    )

                                    // Old Ottoman/Prophet Mosque Zone
                                    drawRect(
                                        color = Color(0xFF235644),
                                        topLeft = Offset(tx(0.42f), ty(0.61f)),
                                        size = Size(tw(0.32f), th(0.22f))
                                    )

                                    // Rawdah al-Sharifah (Distinctive Glowing Green Carpet)
                                    drawRoundRect(
                                        color = Color(0xFF1E8449),
                                        topLeft = Offset(tx(0.49f), ty(0.68f)),
                                        size = Size(tw(0.13f), th(0.13f)),
                                        cornerRadius = CornerRadius(8f, 8f)
                                    )
                                    drawRoundRect(
                                        color = SanctuaryGoldBright,
                                        topLeft = Offset(tx(0.49f), ty(0.68f)),
                                        size = Size(tw(0.13f), th(0.13f)),
                                        cornerRadius = CornerRadius(8f, 8f),
                                        style = Stroke(width = 3f)
                                    )

                                    // Hujrah al-Nabawiyyah (Green Dome)
                                    drawRoundRect(
                                        color = SanctuaryGold.copy(alpha = 0.25f),
                                        topLeft = Offset(tx(0.625f), ty(0.72f)),
                                        size = Size(tw(0.085f), th(0.085f)),
                                        cornerRadius = CornerRadius(8f, 8f)
                                    )
                                    drawCircle(
                                        color = Color(0xFF2ECC71),
                                        radius = tw(0.032f),
                                        center = Offset(tx(0.665f), ty(0.762f))
                                    )
                                    drawCircle(
                                        color = SanctuaryGoldBright,
                                        radius = tw(0.032f),
                                        center = Offset(tx(0.665f), ty(0.762f)),
                                        style = Stroke(width = 2.5f)
                                    )

                                    // Al-Baqi Cemetery (East)
                                    drawRoundRect(
                                        color = Color(0xFF2A261E),
                                        topLeft = Offset(tx(0.84f), ty(0.46f)),
                                        size = Size(tw(0.13f), th(0.38f)),
                                        cornerRadius = CornerRadius(12f, 12f)
                                    )
                                    drawRoundRect(
                                        color = SanctuaryGold.copy(alpha = 0.45f),
                                        topLeft = Offset(tx(0.84f), ty(0.46f)),
                                        size = Size(tw(0.13f), th(0.38f)),
                                        cornerRadius = CornerRadius(12f, 12f),
                                        style = Stroke(width = 2f)
                                    )
                                } else {
                                    // Masjid al-Haram Architectural Blueprint
                                    // King Abdullah North Expansion
                                    drawRoundRect(
                                        color = Color(0xFF193C30),
                                        topLeft = Offset(tx(0.18f), ty(0.10f)),
                                        size = Size(tw(0.50f), th(0.24f)),
                                        cornerRadius = CornerRadius(18f, 18f)
                                    )
                                    drawRoundRect(
                                        color = SanctuaryGold.copy(alpha = 0.5f),
                                        topLeft = Offset(tx(0.18f), ty(0.10f)),
                                        size = Size(tw(0.50f), th(0.24f)),
                                        cornerRadius = CornerRadius(18f, 18f),
                                        style = Stroke(width = 2.5f)
                                    )

                                    // King Fahd West Expansion
                                    drawRoundRect(
                                        color = Color(0xFF193C30),
                                        topLeft = Offset(tx(0.09f), ty(0.32f)),
                                        size = Size(tw(0.20f), th(0.47f)),
                                        cornerRadius = CornerRadius(16f, 16f)
                                    )
                                    drawRoundRect(
                                        color = SanctuaryGold.copy(alpha = 0.5f),
                                        topLeft = Offset(tx(0.09f), ty(0.32f)),
                                        size = Size(tw(0.20f), th(0.47f)),
                                        cornerRadius = CornerRadius(16f, 16f),
                                        style = Stroke(width = 2.5f)
                                    )

                                    // Outer Riwaq + Mataf Circle
                                    val matafCenter = Offset(tx(0.43f), ty(0.54f))
                                    val outerRadius = tw(0.245f)
                                    drawCircle(
                                        color = Color(0xFF1E4C3C),
                                        radius = outerRadius,
                                        center = matafCenter
                                    )
                                    drawCircle(
                                        color = SanctuaryGold.copy(alpha = 0.7f),
                                        radius = outerRadius,
                                        center = matafCenter,
                                        style = Stroke(width = 3f)
                                    )
                                    // Inner White-Marble Mataf Floor
                                    drawCircle(
                                        color = Color(0xFF285948),
                                        radius = tw(0.16f),
                                        center = matafCenter
                                    )
                                    drawCircle(
                                        color = SanctuaryGoldBright.copy(alpha = 0.4f),
                                        radius = tw(0.16f),
                                        center = matafCenter,
                                        style = Stroke(width = 2f)
                                    )

                                    // Hijr Ismail crescent arc (NW of Kaaba)
                                    drawArc(
                                        color = SanctuaryIvory,
                                        startAngle = 155f,
                                        sweepAngle = 160f,
                                        useCenter = false,
                                        topLeft = Offset(tx(0.37f), ty(0.43f)),
                                        size = Size(tw(0.085f), tw(0.085f)),
                                        style = Stroke(width = 3.5f)
                                    )

                                    // Holy Kaaba (center)
                                    rotate(degrees = 12f, pivot = matafCenter) {
                                        val kSize = tw(0.055f)
                                        drawRect(
                                            color = Color(0xFF111214),
                                            topLeft = Offset(matafCenter.x - kSize / 2f, matafCenter.y - kSize / 2f),
                                            size = Size(kSize, kSize)
                                        )
                                        drawRect(
                                            color = SanctuaryGoldBright,
                                            topLeft = Offset(matafCenter.x - kSize / 2f, matafCenter.y - kSize / 2f),
                                            size = Size(kSize, kSize),
                                            style = Stroke(width = 3f)
                                        )
                                    }

                                    // Masa'a (Safa - Marwa Gallery on the East)
                                    drawRoundRect(
                                        color = Color(0xFF205240),
                                        topLeft = Offset(tx(0.71f), ty(0.25f)),
                                        size = Size(tw(0.12f), th(0.58f)),
                                        cornerRadius = CornerRadius(14f, 14f)
                                    )
                                    drawRoundRect(
                                        color = SanctuaryGold.copy(alpha = 0.7f),
                                        topLeft = Offset(tx(0.71f), ty(0.25f)),
                                        size = Size(tw(0.12f), th(0.58f)),
                                        cornerRadius = CornerRadius(14f, 14f),
                                        style = Stroke(width = 2.5f)
                                    )
                                    // Green Lights zone (الميلين الأخضرين) inside Masa'a
                                    drawRect(
                                        color = Color(0xFF2ECC71).copy(alpha = 0.45f),
                                        topLeft = Offset(tx(0.715f), ty(0.49f)),
                                        size = Size(tw(0.11f), th(0.10f))
                                    )

                                    // South Entrance Connector (King Abdulaziz Side)
                                    drawRoundRect(
                                        color = Color(0xFF193C30),
                                        topLeft = Offset(tx(0.28f), ty(0.77f)),
                                        size = Size(tw(0.36f), th(0.12f)),
                                        cornerRadius = CornerRadius(14f, 14f)
                                    )
                                }
                            }

                            // Compass directional pills
                            CompassTag("شمال", Modifier.align(Alignment.TopCenter).padding(top = 6.dp))
                            CompassTag(
                                if (selectedMosque == HaramMosque.MASJID_NABAWI) "جنوب • القبلة ↓" else "جنوب",
                                Modifier.align(Alignment.BottomCenter).padding(bottom = 6.dp)
                            )
                            CompassTag("غرب", Modifier.align(Alignment.CenterStart).padding(start = 6.dp))
                            CompassTag("شرق", Modifier.align(Alignment.CenterEnd).padding(end = 6.dp))

                            // Interactive Map Pins
                            filteredPins.forEach { pin ->
                                val isPinSelected = selectedPin.id == pin.id
                                val px = ((pin.normX - 0.5f) * mapScale + 0.5f) * widthPx + offsetX
                                val py = ((pin.normY - 0.5f) * mapScale + 0.5f) * heightPx + offsetY

                                val pinColor = when {
                                    isPinSelected -> SanctuaryGoldBright
                                    pin.category == MapPointCategory.SACRED -> Color(0xFF2ECC71)
                                    pin.category == MapPointCategory.GATE -> SanctuaryGold
                                    else -> Color(0xFF64B5F6)
                                }
                                val markerSizeDp = if (isPinSelected) 28.dp else 20.dp
                                val halfTouchPx = with(LocalDensity.current) { 24.dp.toPx() }

                                Box(
                                    modifier = Modifier
                                        .offset {
                                            IntOffset(
                                                (px - halfTouchPx).roundToInt(),
                                                (py - halfTouchPx).roundToInt()
                                            )
                                        }
                                        .size(48.dp)
                                        .clickable { selectedPin = pin }
                                        .testTag("map_pin_${pin.id}"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(markerSizeDp)
                                            .clip(CircleShape)
                                            .background(pinColor)
                                            .border(
                                                width = if (isPinSelected) 3.dp else 1.5.dp,
                                                color = SanctuaryDeep,
                                                shape = CircleShape
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        val icon = when (pin.category) {
                                            MapPointCategory.SACRED -> Icons.Rounded.Star
                                            MapPointCategory.GATE -> Icons.Rounded.DoorFront
                                            else -> Icons.Rounded.Layers
                                        }
                                        Icon(
                                            imageVector = icon,
                                            contentDescription = pin.name,
                                            tint = SanctuaryDeep,
                                            modifier = Modifier.size(if (isPinSelected) 16.dp else 12.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Legend Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        MapLegendDot(color = Color(0xFF2ECC71), label = "الروضة والمعالم")
                        MapLegendDot(color = SanctuaryGold, label = "الأبواب والمداخل")
                        MapLegendDot(color = Color(0xFF64B5F6), label = "الأقسام والخدمات")
                    }
                }
            }
        }

        // Selected Landmark / Gate Details Card
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = SanctuaryEmerald.copy(alpha = 0.92f),
                border = BorderStroke(1.5.dp, SanctuaryGoldBright.copy(alpha = 0.7f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("selected_map_pin_card")
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = selectedPin.name,
                            fontFamily = AmiriFontFamily,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = SanctuaryGoldBright,
                            modifier = Modifier.weight(1f)
                        )
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = SanctuaryGold
                        ) {
                            Text(
                                text = selectedPin.gateOrZoneCode,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = SanctuaryDeep,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(
                            imageVector = Icons.Rounded.CompassCalibration,
                            contentDescription = null,
                            tint = SanctuaryGoldBright,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "${selectedPin.category.label} • ${selectedPin.directionLabel}",
                            style = MaterialTheme.typography.labelMedium,
                            color = SanctuarySage
                        )
                    }
                    HorizontalDivider(color = SanctuaryGold.copy(alpha = 0.25f))
                    Text(
                        text = selectedPin.summary,
                        fontFamily = AmiriFontFamily,
                        fontSize = 18.sp,
                        lineHeight = 29.sp,
                        color = SanctuaryIvory
                    )
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = SanctuaryDeep.copy(alpha = 0.65f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "إرشاد الزائر: ${selectedPin.guidanceNote}",
                            style = MaterialTheme.typography.bodySmall,
                            lineHeight = 21.sp,
                            color = SanctuaryGoldBright,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            }
        }

        // Category Filters + Search Bar
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MapPointCategory.entries.forEach { category ->
                        FilterChip(
                            selected = selectedCategory == category,
                            onClick = { selectedCategory = category },
                            label = { Text(category.label, fontWeight = FontWeight.Bold) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = SanctuaryGold,
                                selectedLabelColor = SanctuaryDeep,
                                containerColor = SanctuaryCard,
                                labelColor = SanctuaryIvory
                            )
                        )
                    }
                }

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("ابحث باسم الباب أو الرقم أو القسم (الروضة، السلام، الملك فهد، زمزم...)") },
                    leadingIcon = {
                        Icon(Icons.Rounded.Search, contentDescription = "بحث في الخريطة", tint = SanctuaryGold)
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SanctuaryGold,
                        unfocusedBorderColor = SanctuaryBorder,
                        focusedTextColor = SanctuaryIvory,
                        unfocusedTextColor = SanctuaryIvory,
                        focusedContainerColor = SanctuaryCard,
                        unfocusedContainerColor = SanctuaryCard
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("haramain_map_search_input")
                )
            }
        }

        items(filteredPins, key = { it.id }) { pin ->
            val isSelected = pin.id == selectedPin.id
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = if (isSelected) SanctuaryEmerald else SanctuaryCard,
                border = BorderStroke(
                    width = if (isSelected) 1.5.dp else 1.dp,
                    color = if (isSelected) SanctuaryGoldBright else SanctuaryBorder
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { selectedPin = pin }
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(
                                when (pin.category) {
                                    MapPointCategory.SACRED -> Color(0xFF2ECC71).copy(alpha = 0.22f)
                                    MapPointCategory.GATE -> SanctuaryGold.copy(alpha = 0.2f)
                                    else -> Color(0xFF64B5F6).copy(alpha = 0.2f)
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = when (pin.category) {
                                MapPointCategory.SACRED -> Icons.Rounded.Star
                                MapPointCategory.GATE -> Icons.Rounded.DoorFront
                                else -> Icons.Rounded.Layers
                            },
                            contentDescription = null,
                            tint = SanctuaryGoldBright,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = pin.name,
                            fontFamily = AmiriFontFamily,
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold,
                            color = SanctuaryGoldBright
                        )
                        Text(
                            text = "${pin.gateOrZoneCode} • ${pin.directionLabel}",
                            style = MaterialTheme.typography.labelMedium,
                            color = SanctuarySage
                        )
                    }
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = SanctuaryElevated,
                border = BorderStroke(1.3.dp, SanctuaryGold.copy(alpha = 0.7f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("haramain_sanctity_notice_card")
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WarningAmber,
                            contentDescription = null,
                            tint = SanctuaryGoldBright,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = "تنبيه شرعي هام لزوار مكة والمدينة: تحريم الانتحار وحفظ النفس",
                            fontFamily = AmiriFontFamily,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = SanctuaryGoldBright
                        )
                    }
                    Text(
                        text = "﴿وَلَا تَقْتُلُوا أَنفُسَكُمْ ۚ إِنَّ اللَّهَ كَانَ بِكُمْ رَحِيمًا﴾ • «مَنْ تَرَدَّى مِنْ جَبَلٍ فَقَتَلَ نَفْسَهُ فَهُوَ فِي نَارِ جَهَنَّمَ...»",
                        fontFamily = AmiriFontFamily,
                        fontSize = 18.sp,
                        lineHeight = 28.sp,
                        color = SanctuaryGoldBright
                    )
                    Text(
                        text = "يحذّر العلماء من وساوس الشيطان التي توهِمُ بعض الزوار أن إلقاء النفس من شبابيك الفنادق أو الأماكن المرتفعة في مكة المكرمة أو المدينة المنورة يدخلهم الجنة! هذا وهمٌ خطير ومحرمٌ قطعاً؛ فالانتحار كبيرةٌ عظيمة حتى في الحرمين الشريفين. حافظ على نفسك فهي أمانة الله، وإذا شعرت بضيقٍ أو وسواسٍ فتحدّث فوراً مع أهلك أو مرشد الحملة أو الأطباء والجهات المختصة طلباً للعون والنجدة.",
                        style = MaterialTheme.typography.bodyMedium,
                        lineHeight = 23.sp,
                        color = SanctuaryIvory
                    )
                }
            }
        }
            }
        }
    }
}

@Composable
private fun CompassTag(label: String, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(50),
        color = SanctuaryDeep.copy(alpha = 0.85f),
        border = BorderStroke(1.dp, SanctuaryGold.copy(alpha = 0.35f)),
        modifier = modifier
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = SanctuaryGoldBright,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
        )
    }
}

@Composable
private fun MapLegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = SanctuaryIvory)
    }
}

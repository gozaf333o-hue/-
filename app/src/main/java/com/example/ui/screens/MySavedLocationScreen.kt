package com.example.ui.screens

import android.Manifest
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.AddAPhoto
import androidx.compose.material.icons.rounded.AddLocationAlt
import androidx.compose.material.icons.rounded.BookmarkAdded
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Hotel
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.core.content.FileProvider
import com.example.model.SavedPilgrimSpot
import com.example.ui.theme.AmiriFontFamily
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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.Locale
import kotlin.math.roundToInt

private val spotCategories = listOf(
    "فندق / سكن",
    "باب الحرم",
    "موقف حافلة / قطار",
    "مخيم منى / عرفة",
    "مكان خاص"
)

@Composable
fun MySavedLocationScreen(
    savedSpots: List<SavedPilgrimSpot>,
    onSaveSpot: (name: String, categoryLabel: String, notes: String, latitude: Double, longitude: Double, photoFileName: String?) -> Unit,
    onDeleteSpot: (spotId: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var spotName by remember { mutableStateOf("") }
    var spotNotes by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(spotCategories.first()) }
    var draftPhotoFileName by remember { mutableStateOf<String?>(null) }
    var pendingCameraFileName by remember { mutableStateOf<String?>(null) }

    var currentCoords by remember { mutableStateOf<Pair<Double, Double>?>(null) }
    var isFetchingGps by remember { mutableStateOf(false) }
    var gpsStatusMessage by remember { mutableStateOf<String?>(null) }
    var fullScreenPhotoFileName by remember { mutableStateOf<String?>(null) }

    fun fetchLiveGps() {
        if (isFetchingGps) return
        isFetchingGps = true
        gpsStatusMessage = "جارٍ التقاط إحداثيات موقعك الحالي بدقة..."
        scope.launch {
            val result = LocationRegionHelper.captureRawCoordinates(context)
            isFetchingGps = false
            result.onSuccess { coords ->
                currentCoords = coords
                gpsStatusMessage = String.format(
                    Locale.US,
                    "تم تحديد الموقع بنجاح (%.5f, %.5f) ✓",
                    coords.first,
                    coords.second
                )
            }.onFailure { err ->
                gpsStatusMessage = err.message ?: "تعذر التقاط الموقع حالياً."
            }
        }
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            fetchLiveGps()
        } else {
            gpsStatusMessage = "لم يتم منح إذن الموقع؛ فعّله من إعدادات التطبيق لحفظ مكانك وحساب طريق العودة."
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val savedName = saveResizedSpotImageFromUri(context, uri)
                if (savedName != null) {
                    draftPhotoFileName = savedName
                    Toast.makeText(context, "تم إرفاق صورة المبنى أو الفندق بنجاح", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(context, "تعذر قراءة الصورة المختارة", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val pendingName = pendingCameraFileName
        pendingCameraFileName = null
        if (success && pendingName != null) {
            scope.launch {
                val cacheFile = File(File(context.cacheDir, "camera_captures"), pendingName)
                val savedName = saveResizedSpotImageFromFile(context, cacheFile)
                runCatching { cacheFile.delete() }
                if (savedName != null) {
                    draftPhotoFileName = savedName
                    Toast.makeText(context, "تم التقاط وحفظ صورة المبنى ✓", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    fun launchSystemCamera() {
        runCatching {
            val cacheDir = File(context.cacheDir, "camera_captures").apply { mkdirs() }
            val fileName = "cam_${System.currentTimeMillis()}.jpg"
            val tempFile = File(cacheDir, fileName)
            pendingCameraFileName = fileName
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                tempFile
            )
            cameraLauncher.launch(uri)
        }.onFailure {
            Toast.makeText(context, "تعذر فتح الكاميرا على هذا الجهاز؛ يمكنك اختيار صورة من المعرض.", Toast.LENGTH_SHORT).show()
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = SanctuaryEmerald,
                border = BorderStroke(1.dp, SanctuaryGold.copy(alpha = 0.6f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Hotel,
                            contentDescription = "حفظ موقع الفندق والمبنى",
                            tint = SanctuaryGoldBright,
                            modifier = Modifier.size(28.dp)
                        )
                        Column {
                            Text(
                                text = "موقعي وحفظ الفندق والمبنى (الذهاب والعودة)",
                                fontFamily = AmiriFontFamily,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = SanctuaryGoldBright
                            )
                            Text(
                                text = "احفظ إحداثيات فندقك أو باب الحرم مع صورة الواجهة للعودة إليه بسهولة من أي مكان بالعالم.",
                                style = MaterialTheme.typography.bodySmall,
                                color = SanctuaryIvory
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                if (LocationRegionHelper.hasLocationPermission(context)) {
                                    fetchLiveGps()
                                } else {
                                    locationPermissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = SanctuaryGold,
                                contentColor = SanctuaryDeep
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("capture_spot_gps_button")
                        ) {
                            if (isFetchingGps) {
                                CircularProgressIndicator(
                                    color = SanctuaryDeep,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(18.dp)
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.MyLocation,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.size(6.dp))
                            Text(
                                text = if (currentCoords == null) "تحديد موقعي الآن" else "تحديث موقعي",
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    gpsStatusMessage?.let { msg ->
                        Text(
                            text = msg,
                            style = MaterialTheme.typography.labelMedium,
                            color = SanctuaryGoldBright
                        )
                    }
                }
            }
        }

        // Form Card: Save New Hotel / Building / Spot
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = SanctuaryCard,
                border = BorderStroke(1.dp, SanctuaryBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "تسجيل موقع جديد مع صورة المبنى",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = SanctuaryGoldBright
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        spotCategories.forEach { cat ->
                            FilterChip(
                                selected = selectedCategory == cat,
                                onClick = { selectedCategory = cat },
                                label = { Text(cat, fontWeight = FontWeight.Bold) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = SanctuaryGold,
                                    selectedLabelColor = SanctuaryDeep,
                                    containerColor = SanctuaryElevated,
                                    labelColor = SanctuaryIvory
                                ),
                                modifier = Modifier.testTag("spot_category_chip")
                            )
                        }
                    }

                    OutlinedTextField(
                        value = spotName,
                        onValueChange = { spotName = it },
                        label = { Text("اسم الفندق أو المبنى أو الباب") },
                        placeholder = { Text("مثال: فندق دار التوحيد / باب السلام / موقف كدي") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = SanctuaryGold,
                            unfocusedBorderColor = SanctuaryBorder,
                            focusedTextColor = SanctuaryIvory,
                            unfocusedTextColor = SanctuaryIvory,
                            focusedContainerColor = SanctuaryElevated,
                            unfocusedContainerColor = SanctuaryElevated,
                            focusedLabelColor = SanctuaryGoldBright,
                            unfocusedLabelColor = SanctuarySage
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("spot_name_input")
                    )

                    OutlinedTextField(
                        value = spotNotes,
                        onValueChange = { spotNotes = it },
                        label = { Text("ملاحظات إضافية (اختياري)") },
                        placeholder = { Text("رقم الغرفة، الدور، المعلم القريب، رقم الحافلة...") },
                        maxLines = 3,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = SanctuaryGold,
                            unfocusedBorderColor = SanctuaryBorder,
                            focusedTextColor = SanctuaryIvory,
                            unfocusedTextColor = SanctuaryIvory,
                            focusedContainerColor = SanctuaryElevated,
                            unfocusedContainerColor = SanctuaryElevated,
                            focusedLabelColor = SanctuaryGoldBright,
                            unfocusedLabelColor = SanctuarySage
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("spot_notes_input")
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { launchSystemCamera() },
                            border = BorderStroke(1.dp, SanctuaryGold),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = SanctuaryElevated,
                                contentColor = SanctuaryGoldBright
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("spot_take_photo_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AddAPhoto,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.size(6.dp))
                            Text("تصوير المبنى", fontWeight = FontWeight.Bold)
                        }

                        OutlinedButton(
                            onClick = {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            border = BorderStroke(1.dp, SanctuaryGold.copy(alpha = 0.7f)),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = SanctuaryElevated,
                                contentColor = SanctuaryIvory
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("spot_pick_photo_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PhotoLibrary,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.size(6.dp))
                            Text("من الاستوديو", fontWeight = FontWeight.Bold)
                        }
                    }

                    draftPhotoFileName?.let { fileName ->
                        SpotImageThumbnail(
                            photoFileName = fileName,
                            contentDescription = "معاينة صورة المبنى الملتقطة",
                            onClick = { fullScreenPhotoFileName = fileName },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp)
                        )
                    }

                    Button(
                        onClick = {
                            val coords = currentCoords
                            if (coords == null) {
                                Toast.makeText(
                                    context,
                                    "اضغط «تحديد موقعي الآن» أولاً لالتقاط إحداثيات المبنى بدقة.",
                                    Toast.LENGTH_LONG
                                ).show()
                                if (LocationRegionHelper.hasLocationPermission(context)) {
                                    fetchLiveGps()
                                } else {
                                    locationPermissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                                }
                                return@Button
                            }
                            val finalName = spotName.trim().ifBlank { "$selectedCategory (موقع محفوظ)" }
                            onSaveSpot(
                                finalName,
                                selectedCategory,
                                spotNotes.trim(),
                                coords.first,
                                coords.second,
                                draftPhotoFileName
                            )
                            spotName = ""
                            spotNotes = ""
                            draftPhotoFileName = null
                            Toast.makeText(context, "تم حفظ الموقع وصورة المبنى للرجوع إليه في أي وقت ✓", Toast.LENGTH_SHORT).show()
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SanctuaryGold,
                            contentColor = SanctuaryDeep
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("save_pilgrim_spot_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AddLocationAlt,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.size(8.dp))
                        Text("حفظ هذا الموقع وصورته", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }
                }
            }
        }

        // Saved Spots Section Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.BookmarkAdded,
                        contentDescription = null,
                        tint = SanctuaryGoldBright
                    )
                    Text(
                        text = "المواقع المحفوظة للعودة (${savedSpots.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = SanctuaryGoldBright
                    )
                }

                if (savedSpots.isNotEmpty()) {
                    OutlinedButton(
                        onClick = {
                            if (LocationRegionHelper.hasLocationPermission(context)) {
                                fetchLiveGps()
                            } else {
                                locationPermissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                            }
                        },
                        border = BorderStroke(1.dp, SanctuaryBorder),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("refresh_distances_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = null,
                            tint = SanctuaryGoldBright,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.size(4.dp))
                        Text("حساب المسافة الآن", color = SanctuaryIvory, style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }

        if (savedSpots.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = SanctuaryCard,
                    border = BorderStroke(1.dp, SanctuaryBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Explore,
                            contentDescription = null,
                            tint = SanctuarySage,
                            modifier = Modifier.size(34.dp)
                        )
                        Text(
                            text = "لا توجد مواقع محفوظة بعد",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = SanctuaryGoldBright
                        )
                        Text(
                            text = "عند وصولك للفندق أو عند أي باب بالحرم، التقط صورة المبنى واحفظ الموقع هنا لتعود إليه بسهولة تامة.",
                            style = MaterialTheme.typography.bodySmall,
                            color = SanctuarySage
                        )
                    }
                }
            }
        } else {
            items(savedSpots, key = { it.id }) { spot ->
                SavedSpotCard(
                    spot = spot,
                    liveCoords = currentCoords,
                    onPhotoClick = { fileName -> fullScreenPhotoFileName = fileName },
                    onNavigateWalk = {
                        LocationRegionHelper.openWalkingDirectionsInGoogleMaps(
                            context = context,
                            latitude = spot.latitude,
                            longitude = spot.longitude,
                            label = spot.name
                        )
                    },
                    onShareSpot = {
                        val mapUrl = String.format(Locale.US, "https://maps.google.com/?q=%.6f,%.6f", spot.latitude, spot.longitude)
                        val shareMsg = buildString {
                            appendLine("${spot.categoryLabel}: ${spot.name}")
                            if (spot.notes.isNotBlank()) appendLine("ملاحظات: ${spot.notes}")
                            append("رابط الموقع على الخريطة: $mapUrl")
                        }
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, shareMsg)
                        }
                        context.startActivity(Intent.createChooser(intent, "مشاركة موقعي المحفوظ"))
                    },
                    onDelete = {
                        spot.photoFileName?.let { deleteStoredSpotImage(context, it) }
                        onDeleteSpot(spot.id)
                    }
                )
            }
        }
    }

    fullScreenPhotoFileName?.let { fileName ->
        Dialog(onDismissRequest = { fullScreenPhotoFileName = null }) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = SanctuaryCard,
                border = BorderStroke(1.5.dp, SanctuaryGold),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "صورة المبنى / الفندق",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = SanctuaryGoldBright
                        )
                        IconButton(onClick = { fullScreenPhotoFileName = null }) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "إغلاق الصورة",
                                tint = SanctuaryIvory
                            )
                        }
                    }
                    SpotImageThumbnail(
                        photoFileName = fileName,
                        contentDescription = "صورة مكبرة للمبنى المحفوظ",
                        onClick = {},
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(340.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun SavedSpotCard(
    spot: SavedPilgrimSpot,
    liveCoords: Pair<Double, Double>?,
    onPhotoClick: (String) -> Unit,
    onNavigateWalk: () -> Unit,
    onShareSpot: () -> Unit,
    onDelete: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = SanctuaryCard,
        border = BorderStroke(1.dp, SanctuaryGold.copy(alpha = 0.45f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("saved_spot_card_${spot.id}")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = SanctuaryGold.copy(alpha = 0.16f)
                ) {
                    Text(
                        text = spot.categoryLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = SanctuaryGoldBright,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }

                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.testTag("delete_spot_button_${spot.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "حذف الموقع المحفوظ",
                        tint = SanctuaryError
                    )
                }
            }

            Text(
                text = spot.name,
                fontFamily = AmiriFontFamily,
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold,
                color = SanctuaryGoldBright
            )

            if (spot.notes.isNotBlank()) {
                Text(
                    text = spot.notes,
                    style = MaterialTheme.typography.bodyMedium,
                    color = SanctuaryIvory
                )
            }

            spot.photoFileName?.let { fileName ->
                SpotImageThumbnail(
                    photoFileName = fileName,
                    contentDescription = "صورة ${spot.name}",
                    onClick = { onPhotoClick(fileName) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(175.dp)
                )
            }

            if (liveCoords != null) {
                val distMeters = LocationRegionHelper.calculateDistanceMeters(
                    liveCoords.first,
                    liveCoords.second,
                    spot.latitude,
                    spot.longitude
                )
                val bearing = LocationRegionHelper.calculateBearingDegrees(
                    liveCoords.first,
                    liveCoords.second,
                    spot.latitude,
                    spot.longitude
                )
                val compassText = LocationRegionHelper.arabicCompassDirection(bearing)
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SanctuaryEmerald.copy(alpha = 0.75f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "يبعد عن موقعك الآن: ${LocationRegionHelper.formatDistanceArabic(distMeters)} • اتجاه العودة: $compassText (${bearing.roundToInt()}°)",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = SanctuaryGoldBright,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            } else {
                Text(
                    text = String.format(Locale.US, "الإحداثيات المحفوظة: %.5f, %.5f", spot.latitude, spot.longitude),
                    style = MaterialTheme.typography.labelMedium,
                    color = SanctuarySage
                )
            }

            HorizontalDivider(color = SanctuaryBorder)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onNavigateWalk,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SanctuaryGold,
                        contentColor = SanctuaryDeep
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("navigate_to_spot_button_${spot.id}")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.DirectionsWalk,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.size(6.dp))
                    Text("العودة للموقع (مشي)", fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = onShareSpot,
                    border = BorderStroke(1.dp, SanctuaryGold.copy(alpha = 0.65f)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = SanctuaryElevated,
                        contentColor = SanctuaryIvory
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("share_spot_button_${spot.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Share,
                        contentDescription = "مشاركة الإحداثيات",
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun SpotImageThumbnail(
    photoFileName: String,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val bitmap by produceState<ImageBitmap?>(initialValue = null, photoFileName) {
        value = loadSpotBitmap(context, photoFileName)?.asImageBitmap()
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(SanctuaryElevated)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        val loaded = bitmap
        if (loaded != null) {
            Image(
                bitmap = loaded,
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Text(
                text = "جاري تحميل الصورة...",
                style = MaterialTheme.typography.labelMedium,
                color = SanctuarySage
            )
        }
    }
}

private suspend fun saveResizedSpotImageFromUri(context: Context, uri: Uri): String? =
    withContext(Dispatchers.IO) {
        runCatching {
            val tempFile = File(context.cacheDir, "tmp_pick_${System.currentTimeMillis()}.jpg")
            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(tempFile).use { output -> input.copyTo(output) }
            } ?: return@runCatching null
            val result = saveResizedSpotImageFromFile(context, tempFile)
            runCatching { tempFile.delete() }
            result
        }.getOrNull()
    }

private suspend fun saveResizedSpotImageFromFile(context: Context, sourceFile: File): String? =
    withContext(Dispatchers.IO) {
        if (!sourceFile.exists()) return@withContext null
        runCatching {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(sourceFile.absolutePath, bounds)
            val maxDim = 1280
            var sample = 1
            while (bounds.outWidth / sample > maxDim || bounds.outHeight / sample > maxDim) {
                sample *= 2
            }
            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sample }
            var bitmap = BitmapFactory.decodeFile(sourceFile.absolutePath, decodeOpts)
                ?: return@runCatching null

            val exif = runCatching { ExifInterface(sourceFile.absolutePath) }.getOrNull()
            val orientation = exif?.getAttributeInt(
                ExifInterface.TAG_ORIENTATION,
                ExifInterface.ORIENTATION_NORMAL
            ) ?: ExifInterface.ORIENTATION_NORMAL
            val rotationDegrees = when (orientation) {
                ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                else -> 0f
            }
            if (rotationDegrees != 0f) {
                val matrix = Matrix().apply { postRotate(rotationDegrees) }
                val rotated = Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
                if (rotated != bitmap) bitmap.recycle()
                bitmap = rotated
            }

            val targetDir = File(context.filesDir, "pilgrim_spots").apply { mkdirs() }
            val outName = "spot_${System.currentTimeMillis()}.jpg"
            val outFile = File(targetDir, outName)
            FileOutputStream(outFile).use { out ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 85, out)
            }
            bitmap.recycle()
            outName
        }.getOrNull()
    }

private suspend fun loadSpotBitmap(context: Context, fileName: String): Bitmap? =
    withContext(Dispatchers.IO) {
        val file = File(File(context.filesDir, "pilgrim_spots"), fileName)
        if (!file.exists()) return@withContext null
        runCatching {
            val opts = BitmapFactory.Options().apply { inPreferredConfig = Bitmap.Config.RGB_565 }
            BitmapFactory.decodeFile(file.absolutePath, opts)
        }.getOrNull()
    }

private fun deleteStoredSpotImage(context: Context, fileName: String) {
    runCatching {
        val file = File(File(context.filesDir, "pilgrim_spots"), fileName)
        if (file.exists()) file.delete()
    }
}

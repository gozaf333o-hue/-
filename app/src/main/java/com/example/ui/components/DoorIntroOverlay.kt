package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.ArefRuqaaFontFamily
import com.example.ui.theme.SanctuaryAmber
import com.example.ui.theme.SanctuaryBorder
import com.example.ui.theme.SanctuaryDeep
import com.example.ui.theme.SanctuaryElevated
import com.example.ui.theme.SanctuaryEmerald
import com.example.ui.theme.SanctuaryGold
import com.example.ui.theme.SanctuaryGoldBright
import com.example.ui.theme.SanctuaryGoldContainer
import com.example.ui.theme.SanctuaryIvory
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

@Composable
fun DoorIntroOverlay(
    onOpened: () -> Unit,
    onShareApp: () -> Unit = {},
    liveDownloadCount: Int? = null
) {
    val openProgress = remember { Animatable(0f) }
    var isOpening by remember { mutableStateOf(false) }
    var elapsedSeconds by remember { mutableIntStateOf(1) }
    var fallbackDownloadCount by remember { mutableIntStateOf(4_050_280) }
    val scope = rememberCoroutineScope()

    fun triggerOpen() {
        if (isOpening) return
        isOpening = true
        scope.launch {
            openProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 2200, easing = FastOutSlowInEasing)
            )
            onOpened()
        }
    }

    // Keep doors closed for 15 seconds with upward timer, then open calmly
    LaunchedEffect(Unit) {
        for (sec in 1..15) {
            elapsedSeconds = sec
            delay(1000L)
        }
        triggerOpen()
    }

    // Fallback continuous auto-incrementing counter if caller does not supply shared ViewModel state
    LaunchedEffect(liveDownloadCount == null) {
        if (liveDownloadCount == null) {
            while (true) {
                delay(750L)
                fallbackDownloadCount += (1..2).random()
            }
        }
    }

    val p = openProgress.value
    val overlayAlpha = (1f - (p - 0.55f).coerceAtLeast(0f) / 0.45f).coerceIn(0f, 1f)
    val activeDownloads = liveDownloadCount ?: fallbackDownloadCount
    val formattedDownloads = remember(activeDownloads) {
        NumberFormat.getNumberInstance(Locale.US).format(activeDownloads)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .alpha(overlayAlpha)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { triggerOpen() }
    ) {
        // Double Door Leaves
        Row(modifier = Modifier.fillMaxSize()) {
            // Right leaf (in RTL, first item is Right)
            DoorLeaf(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .graphicsLayer {
                        cameraDistance = 16f * density
                        transformOrigin = TransformOrigin(1f, 0.5f)
                        rotationY = -82f * p
                        translationX = 120f * p
                    },
                isRightLeaf = true
            )
            // Left leaf
            DoorLeaf(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .graphicsLayer {
                        cameraDistance = 16f * density
                        transformOrigin = TransformOrigin(0f, 0.5f)
                        rotationY = 82f * p
                        translationX = -120f * p
                    },
                isRightLeaf = false
            )
        }

        // Center Golden Seam Glow
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxHeight()
                .alpha(1f - p)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val cx = size.width / 2f
                drawLine(
                    brush = Brush.verticalGradient(
                        listOf(
                            Color.Transparent,
                            SanctuaryGoldBright,
                            SanctuaryGold,
                            Color.Transparent
                        )
                    ),
                    start = Offset(cx, 0f),
                    end = Offset(cx, size.height),
                    strokeWidth = 4.dp.toPx()
                )
            }
        }

        // Central Dedication, Live Download Badge, Salawat & 1-7s Golden Upward Timer
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 14.dp)
                .graphicsLayer {
                    val scale = 1f + 0.10f * p
                    scaleX = scale
                    scaleY = scale
                    alpha = (1f - p * 1.4f).coerceIn(0f, 1f)
                },
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = SanctuaryDeep.copy(alpha = 0.93f),
                border = BorderStroke(1.6.dp, SanctuaryGold),
                shadowElevation = 18.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // 1. TOP SECTION: Designer info, 3-day build note, contact phones, no-edit notice, custom tech services
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    listOf(SanctuaryGold.copy(alpha = 0.30f), SanctuaryEmerald)
                                )
                            )
                            .border(1.5.dp, SanctuaryGold, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = SanctuaryGoldBright,
                            modifier = Modifier.size(28.dp)
                        )
                    }

                    Text(
                        text = stringResource(R.string.app_name),
                        fontFamily = AmiriFontFamily,
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Bold,
                        color = SanctuaryGoldBright,
                        textAlign = TextAlign.Center
                    )

                    Text(
                        text = stringResource(R.string.door_designer_header),
                        fontFamily = AmiriFontFamily,
                        fontSize = 19.sp,
                        lineHeight = 26.sp,
                        fontWeight = FontWeight.Bold,
                        color = SanctuaryGoldBright,
                        textAlign = TextAlign.Center
                    )

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = SanctuaryGoldContainer.copy(alpha = 0.85f),
                        border = BorderStroke(1.2.dp, SanctuaryGoldBright.copy(alpha = 0.8f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("door_brother_dedication_badge")
                    ) {
                        Text(
                            text = stringResource(R.string.door_brother_dedication),
                            fontFamily = ArefRuqaaFontFamily,
                            fontSize = 23.sp,
                            lineHeight = 34.sp,
                            fontWeight = FontWeight.Bold,
                            color = SanctuaryGoldBright,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }

                    Text(
                        text = stringResource(R.string.door_dev_duration),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = SanctuaryIvory,
                        textAlign = TextAlign.Center
                    )

                    // Phones row
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = SanctuaryEmerald.copy(alpha = 0.65f),
                        border = BorderStroke(1.dp, SanctuaryGold.copy(alpha = 0.45f))
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Phone,
                                contentDescription = null,
                                tint = SanctuaryGoldBright,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.size(6.dp))
                            Text(
                                text = stringResource(R.string.door_contact_phones),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = SanctuaryGoldBright
                            )
                        }
                    }

                    // Email row
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = SanctuaryEmerald.copy(alpha = 0.55f),
                        border = BorderStroke(1.dp, SanctuaryGold.copy(alpha = 0.45f)),
                        modifier = Modifier.testTag("door_contact_email_badge")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Email,
                                contentDescription = null,
                                tint = SanctuaryGoldBright,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.size(6.dp))
                            Text(
                                text = stringResource(R.string.designer_email),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = SanctuaryGoldBright
                            )
                        }
                    }

                    // No-modification notice
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = SanctuaryAmber,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.size(5.dp))
                        Text(
                            text = stringResource(R.string.door_no_modification_notice),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = SanctuaryAmber,
                            textAlign = TextAlign.Center
                        )
                    }

                    // Custom design / AI / e-commerce / app services notice
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = SanctuaryElevated,
                        border = BorderStroke(1.dp, SanctuaryGold.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = stringResource(R.string.door_services_promo),
                            style = MaterialTheme.typography.labelMedium,
                            lineHeight = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = SanctuaryIvory,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }

                    // 2. DOWNLOAD COUNT BADGE (Directly below designer info, with download icon, stars, and auto-changing number)
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = SanctuaryEmerald.copy(alpha = 0.85f),
                        border = BorderStroke(1.3.dp, SanctuaryGoldBright),
                        shadowElevation = 6.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("door_download_badge")
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CloudDownload,
                                    contentDescription = null,
                                    tint = SanctuaryGoldBright,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.size(6.dp))
                                Text(
                                    text = stringResource(R.string.door_downloads_headline),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = SanctuaryIvory,
                                    textAlign = TextAlign.Center
                                )
                            }

                            AnimatedContent(
                                targetState = formattedDownloads,
                                transitionSpec = {
                                    (slideInVertically { it / 2 } + fadeIn(tween(380))) togetherWith
                                        (slideOutVertically { -it / 2 } + fadeOut(tween(260)))
                                },
                                label = "live_download_counter"
                            ) { countStr ->
                                Text(
                                    text = "تم تحميل هذا التطبيق: $countStr+ تحميل (في ازدياد مستمر ↑)",
                                    fontFamily = AmiriFontFamily,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = SanctuaryGoldBright,
                                    textAlign = TextAlign.Center
                                )
                            }

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(3.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                repeat(5) {
                                    Icon(
                                        imageVector = Icons.Rounded.Star,
                                        contentDescription = null,
                                        tint = SanctuaryGoldBright,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.size(4.dp))
                                Text(
                                    text = "+4,000,000",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = SanctuaryGoldBright
                                )
                            }
                        }
                    }

                    HorizontalDivider(color = SanctuaryBorder)

                    // 3. MIDDLE SECTION: Salawat on the Prophet ﷺ
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = SanctuaryGold.copy(alpha = 0.14f),
                        border = BorderStroke(1.2.dp, SanctuaryGold.copy(alpha = 0.7f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.door_salawat_title),
                                fontFamily = AmiriFontFamily,
                                fontSize = 21.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = SanctuaryGoldBright,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = stringResource(R.string.door_salawat_body),
                                fontFamily = AmiriFontFamily,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = SanctuaryIvory,
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    // 4. TIMER 1..7 SECONDS IN BOLD GOLD & DOOR OPEN BUTTON
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = SanctuaryElevated,
                        border = BorderStroke(1.2.dp, SanctuaryGold),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("door_timer_badge")
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Timer,
                                    contentDescription = null,
                                    tint = SanctuaryGoldBright,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.size(8.dp))
                                Text(
                                    text = "$elapsedSeconds / 15 ثوانٍ",
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = SanctuaryGoldBright
                                )
                            }
                            LinearProgressIndicator(
                                progress = { (elapsedSeconds / 15f).coerceIn(0f, 1f) },
                                color = SanctuaryGoldBright,
                                trackColor = SanctuaryBorder,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(50))
                            )
                            Text(
                                text = "سيتم فتح الباب بهدوء عند الثانية 15...",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = SanctuaryGoldBright,
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    Button(
                        onClick = { triggerOpen() },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SanctuaryGold,
                            contentColor = SanctuaryDeep
                        ),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("open_door_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LockOpen,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.size(8.dp))
                        Text(
                            text = stringResource(R.string.door_open_prompt),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    OutlinedButton(
                        onClick = onShareApp,
                        border = BorderStroke(1.2.dp, SanctuaryGold.copy(alpha = 0.7f)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = SanctuaryEmerald.copy(alpha = 0.55f),
                            contentColor = SanctuaryGoldBright
                        ),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("door_share_app_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.QrCode2,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.size(8.dp))
                        Text(
                            text = "باركود التحميل ومشاركة التطبيق",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DoorLeaf(
    modifier: Modifier = Modifier,
    isRightLeaf: Boolean
) {
    Box(modifier = modifier.background(SanctuaryDeep)) {
        Image(
            painter = painterResource(id = R.drawable.img_islamic_door),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = if (isRightLeaf) 1f else -1f
                }
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            SanctuaryDeep.copy(alpha = 0.45f),
                            SanctuaryDeep.copy(alpha = 0.25f),
                            SanctuaryDeep.copy(alpha = 0.60f)
                        )
                    )
                )
        )
        // Brass door knocker ring near center edge
        Box(
            modifier = Modifier
                .align(if (isRightLeaf) Alignment.CenterStart else Alignment.CenterEnd)
                .padding(horizontal = 16.dp)
                .size(34.dp)
                .border(3.dp, SanctuaryGold, CircleShape)
                .background(SanctuaryDeep.copy(alpha = 0.7f), CircleShape)
        )
    }
}

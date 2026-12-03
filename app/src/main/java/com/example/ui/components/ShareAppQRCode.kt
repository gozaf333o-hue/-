package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.theme.SanctuaryEmerald
import com.example.ui.theme.SanctuaryGold
import com.example.ui.theme.SanctuaryGoldBright
import com.example.ui.theme.SanctuarySage
import com.example.util.QrCodeGenerator
import kotlinx.coroutines.delay

/**
 * Dynamic ZXing-powered QR Code component for scanning and downloading the application
 * across Android and Apple devices.
 */
@Composable
fun ShareAppQRCode(
    downloadUrl: String,
    subtitle: String? = null,
    showCopyButton: Boolean = true,
    copyButtonLabel: String = "نسخ رابط هذا الباركود",
    onCopyUrl: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    var copiedFeedback by remember { mutableStateOf(false) }

    val qrMatrix = remember(downloadUrl) {
        QrCodeGenerator.encode(content = downloadUrl, marginModules = 2)
    }

    LaunchedEffect(copiedFeedback) {
        if (copiedFeedback) {
            delay(2200L)
            copiedFeedback = false
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("share_app_qr_code"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // High-contrast crisp White Quiet-Zone QR Box for reliable scanning on Android & Apple Camera
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = Color.White,
            border = BorderStroke(2.5.dp, SanctuaryGoldBright),
            shadowElevation = 8.dp,
            modifier = Modifier
                .widthIn(max = 224.dp)
                .fillMaxWidth()
                .aspectRatio(1f)
                .testTag("app_download_qr_code")
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.White)
                    .padding(14.dp),
                contentAlignment = Alignment.Center
            ) {
                if (qrMatrix != null) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val cellSize = size.width / qrMatrix.size.toFloat()
                        val moduleColor = Color.Black
                        for (y in 0 until qrMatrix.size) {
                            for (x in 0 until qrMatrix.size) {
                                if (qrMatrix.isDark(x, y)) {
                                    drawRect(
                                        color = moduleColor,
                                        topLeft = Offset(
                                            x = x * cellSize,
                                            y = y * cellSize
                                        ),
                                        size = Size(
                                            width = cellSize + 0.6f,
                                            height = cellSize + 0.6f
                                        )
                                    )
                                }
                            }
                        }
                    }
                } else {
                    Text(
                        text = "تعذر توليد الباركود للرابط الحالي",
                        color = Color.Black,
                        style = MaterialTheme.typography.bodySmall,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        if (!subtitle.isNullOrBlank()) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = SanctuaryEmerald.copy(alpha = 0.7f),
                border = BorderStroke(1.dp, SanctuaryGold.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelMedium,
                    color = SanctuaryGoldBright,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
        }

        Text(
            text = downloadUrl,
            style = MaterialTheme.typography.labelMedium,
            color = SanctuarySage,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )

        if (showCopyButton) {
            OutlinedButton(
                onClick = {
                    onCopyUrl(downloadUrl)
                    copiedFeedback = true
                },
                border = BorderStroke(1.dp, SanctuaryGold.copy(alpha = 0.65f)),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = SanctuaryEmerald.copy(alpha = 0.45f),
                    contentColor = SanctuaryGoldBright
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("copy_qr_target_url_button")
            ) {
                Icon(
                    imageVector = if (copiedFeedback) Icons.Rounded.Check else Icons.Rounded.ContentCopy,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.size(6.dp))
                Text(
                    text = if (copiedFeedback) "تم نسخ رابط الباركود" else copyButtonLabel,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

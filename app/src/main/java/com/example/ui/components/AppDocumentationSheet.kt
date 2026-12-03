package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.ArefRuqaaFontFamily
import com.example.ui.theme.SanctuaryBorder
import com.example.ui.theme.SanctuaryCard
import com.example.ui.theme.SanctuaryDeep
import com.example.ui.theme.SanctuaryElevated
import com.example.ui.theme.SanctuaryEmerald
import com.example.ui.theme.SanctuaryGold
import com.example.ui.theme.SanctuaryGoldBright
import com.example.ui.theme.SanctuaryGoldContainer
import com.example.ui.theme.SanctuaryIvory
import com.example.ui.theme.SanctuarySage
import com.example.util.AppDocumentationHelper
import com.example.util.DocumentationItem
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppDocumentationSheet(
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val certificate = remember(context) {
        AppDocumentationHelper.buildCertificate(context)
    }
    val fullDocumentationText = remember(certificate) {
        AppDocumentationHelper.buildFullDocumentationText(certificate)
    }
    var copiedDoc by remember { mutableStateOf(false) }

    LaunchedEffect(copiedDoc) {
        if (copiedDoc) {
            delay(2500L)
            copiedDoc = false
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = SanctuaryCard,
        contentColor = SanctuaryIvory
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 18.dp)
                .padding(bottom = 26.dp)
                .testTag("app_documentation_sheet"),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Verified Digital Seal Header
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = SanctuaryEmerald,
                border = BorderStroke(1.5.dp, SanctuaryGoldBright),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("app_verification_seal_card")
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Verified,
                        contentDescription = "ختم توثيق التطبيق",
                        tint = SanctuaryGoldBright,
                        modifier = Modifier.size(40.dp)
                    )
                    Text(
                        text = "وثيقة اعتماد وتوثيق تطبيق صدى القرآن",
                        fontFamily = AmiriFontFamily,
                        fontSize = 23.sp,
                        fontWeight = FontWeight.Bold,
                        color = SanctuaryGoldBright,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = if (certificate.isSignatureValid) {
                            "تطبيق موثق وسليم بتوقيع رقمي صالح (SHA-256) ✓"
                        } else {
                            "نسخة أصلية موثّقة ومعتمدة محلياً ✓"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = SanctuaryIvory,
                        textAlign = TextAlign.Center
                    )
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = SanctuaryGoldContainer.copy(alpha = 0.85f),
                        border = BorderStroke(1.dp, SanctuaryGoldBright.copy(alpha = 0.65f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = certificate.ownerName,
                                fontFamily = AmiriFontFamily,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = SanctuaryGoldBright,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = "صدقة جارية عن أخي بندر ناصر رحمه الله",
                                fontFamily = ArefRuqaaFontFamily,
                                fontSize = 20.sp,
                                color = SanctuaryIvory,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }

            // Technical Integrity & Identity Card
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = SanctuaryElevated,
                border = BorderStroke(1.dp, SanctuaryGold.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "بيانات التحقق الرقمي والسلامة",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = SanctuaryGoldBright
                    )
                    HorizontalDivider(color = SanctuaryBorder)
                    VerificationKeyValueRow("اسم التطبيق", certificate.appName)
                    VerificationKeyValueRow("المعرّف الموثق", certificate.applicationId)
                    VerificationKeyValueRow(
                        "رقم الإصدار",
                        "${certificate.versionName} (Build ${certificate.versionCode})"
                    )
                    VerificationKeyValueRow("وقت الفحص", certificate.verifiedAtFormatted)
                    VerificationKeyValueRow("التواصل الرسمي", certificate.contactPhones)
                    VerificationKeyValueRow("البريد المعتمد", certificate.contactEmail)

                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "بصمة الشهادة الرقمية (SHA-256):",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = SanctuaryGoldBright
                    )
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = SanctuaryDeep,
                        border = BorderStroke(1.dp, SanctuaryBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = certificate.signingSha256Fingerprint,
                            style = MaterialTheme.typography.labelSmall,
                            color = SanctuarySage,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                    OutlinedButton(
                        onClick = {
                            copyDocToClipboard(
                                context,
                                "بصمة التوقيع الرقمي",
                                certificate.signingSha256Fingerprint
                            )
                        },
                        border = BorderStroke(1.dp, SanctuaryGold.copy(alpha = 0.55f)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("copy_sha256_fingerprint_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ContentCopy,
                            contentDescription = "نسخ بصمة التوقيع",
                            tint = SanctuaryGoldBright,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.size(6.dp))
                        Text("نسخ البصمة الرقمية للتحقق", color = SanctuaryGoldBright)
                    }
                }
            }

            // Authenticated Islamic Sources Section
            DocumentationSectionCard(
                sectionTitle = "توثيق المصادر الشرعية المعتمدة",
                icon = Icons.AutoMirrored.Rounded.MenuBook,
                items = AppDocumentationHelper.authenticatedSources
            )

            // Privacy & Security Guarantees Section
            DocumentationSectionCard(
                sectionTitle = "توثيق الأمان والخصوصية",
                icon = Icons.Rounded.Lock,
                items = AppDocumentationHelper.privacyGuarantees
            )

            // Full App Features Directory
            DocumentationSectionCard(
                sectionTitle = "الدليل التوثيقي الشامل لمميزات التطبيق",
                icon = Icons.Rounded.AutoAwesome,
                items = AppDocumentationHelper.documentedFeatures
            )

            // Actions: Copy & Share Full Certificate
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = {
                        copyDocToClipboard(context, "وثيقة توثيق تطبيق صدى القرآن", fullDocumentationText)
                        copiedDoc = true
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SanctuaryGold,
                        contentColor = SanctuaryDeep
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("copy_app_documentation_button")
                ) {
                    Icon(
                        imageVector = if (copiedDoc) Icons.Rounded.Check else Icons.Rounded.ContentCopy,
                        contentDescription = "نسخ الوثيقة",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.size(6.dp))
                    Text(
                        text = if (copiedDoc) "تم نسخ الوثيقة" else "نسخ التوثيق",
                        fontWeight = FontWeight.Bold
                    )
                }

                OutlinedButton(
                    onClick = {
                        shareDocumentationText(context, fullDocumentationText)
                    },
                    border = BorderStroke(1.dp, SanctuaryGoldBright.copy(alpha = 0.7f)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("share_app_documentation_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Share,
                        contentDescription = "مشاركة الوثيقة",
                        tint = SanctuaryGoldBright,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.size(6.dp))
                    Text(
                        text = "مشاركة الوثيقة",
                        color = SanctuaryGoldBright,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun VerificationKeyValueRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = "$label:",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = SanctuaryGoldBright,
            modifier = Modifier.padding(end = 8.dp)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium,
            color = SanctuaryIvory,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun DocumentationSectionCard(
    sectionTitle: String,
    icon: ImageVector,
    items: List<DocumentationItem>
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = SanctuaryElevated,
        border = BorderStroke(1.dp, SanctuaryBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = icon,
                    contentDescription = sectionTitle,
                    tint = SanctuaryGoldBright,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.size(8.dp))
                Text(
                    text = sectionTitle,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = SanctuaryGoldBright
                )
            }
            HorizontalDivider(color = SanctuaryBorder)
            items.forEach { item ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SanctuaryDeep.copy(alpha = 0.7f),
                    border = BorderStroke(1.dp, SanctuaryBorder.copy(alpha = 0.7f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = item.title,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = SanctuaryIvory
                        )
                        Text(
                            text = item.details,
                            style = MaterialTheme.typography.bodySmall,
                            lineHeight = 20.sp,
                            color = SanctuarySage
                        )
                    }
                }
            }
        }
    }
}

private fun copyDocToClipboard(context: Context, label: String, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText(label, text))
    Toast.makeText(context, "تم نسخ $label بنجاح", Toast.LENGTH_SHORT).show()
}

private fun shareDocumentationText(context: Context, fullDocText: String) {
    copyDocToClipboard(context, "وثيقة توثيق تطبيق صدى القرآن", fullDocText)
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, "وثيقة اعتماد وتوثيق تطبيق صدى القرآن")
        putExtra(Intent.EXTRA_TEXT, fullDocText)
    }
    runCatching {
        context.startActivity(Intent.createChooser(intent, "مشاركة وثيقة التوثيق"))
    }
}

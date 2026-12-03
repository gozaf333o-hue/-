package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.APP_DOWNLOAD_URL
import com.example.R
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
import com.example.util.AppDeepLinkRouter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DedicationAndShareSheet(
    shareUrl: String = APP_DOWNLOAD_URL,
    focusShareSection: Boolean = false,
    liveDownloadCount: Int = 4_050_280,
    onSaveShareUrl: (String) -> Unit = {},
    onOpenDocumentation: () -> Unit = {},
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val phoneNumber = stringResource(R.string.designer_phone)
    val emailAddress = stringResource(R.string.designer_email)
    val designerFullCredit = stringResource(R.string.designer_credit)

    val resolvedRealUrl = remember(shareUrl) {
        AppDeepLinkRouter.resolveRealShareUrl(shareUrl)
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
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            LiveDownloadCounterPill(liveDownloadCount = liveDownloadCount)
            Spacer(modifier = Modifier.height(14.dp))

            if (focusShareSection) {
                ShareRealLinkCard(
                    context = context,
                    realShareUrl = resolvedRealUrl,
                    onSaveShareUrl = onSaveShareUrl
                )

                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider(color = SanctuaryBorder)
                Spacer(modifier = Modifier.height(16.dp))

                DedicationCreditCard(
                    context = context,
                    designerFullCredit = designerFullCredit,
                    phoneNumber = phoneNumber,
                    emailAddress = emailAddress,
                    onOpenDocumentation = onOpenDocumentation
                )
            } else {
                DedicationCreditCard(
                    context = context,
                    designerFullCredit = designerFullCredit,
                    phoneNumber = phoneNumber,
                    emailAddress = emailAddress,
                    onOpenDocumentation = onOpenDocumentation
                )

                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider(color = SanctuaryBorder)
                Spacer(modifier = Modifier.height(16.dp))

                ShareRealLinkCard(
                    context = context,
                    realShareUrl = resolvedRealUrl,
                    onSaveShareUrl = onSaveShareUrl
                )
            }
        }
    }
}

@Composable
private fun LiveDownloadCounterPill(liveDownloadCount: Int) {
    val formatted = remember(liveDownloadCount) {
        java.text.NumberFormat.getNumberInstance(java.util.Locale.US).format(liveDownloadCount)
    }
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = SanctuaryEmerald,
        border = BorderStroke(1.2.dp, SanctuaryGoldBright),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("sheet_live_download_counter")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.CloudDownload,
                contentDescription = null,
                tint = SanctuaryGoldBright,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.size(8.dp))
            Text(
                text = "تم تحميل هذا التطبيق: ",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = SanctuaryIvory
            )
            AnimatedContent(
                targetState = formatted,
                transitionSpec = {
                    (slideInVertically { it / 2 } + fadeIn(tween(350))) togetherWith
                        (slideOutVertically { -it / 2 } + fadeOut(tween(240)))
                },
                label = "sheet_download_counter"
            ) { value ->
                Text(
                    text = "$value+ ↑",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = SanctuaryGoldBright
                )
            }
        }
    }
}

@Composable
private fun DedicationCreditCard(
    context: Context,
    designerFullCredit: String,
    phoneNumber: String,
    emailAddress: String,
    onOpenDocumentation: () -> Unit = {}
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = SanctuaryElevated,
        border = BorderStroke(1.dp, SanctuaryGold.copy(alpha = 0.6f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Rounded.AutoAwesome,
                contentDescription = null,
                tint = SanctuaryGoldBright,
                modifier = Modifier.size(30.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = stringResource(R.string.dedication_title),
                fontFamily = AmiriFontFamily,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = SanctuaryGoldBright
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = designerFullCredit,
                fontFamily = AmiriFontFamily,
                fontSize = 19.sp,
                lineHeight = 28.sp,
                fontWeight = FontWeight.Bold,
                color = SanctuaryIvory,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(10.dp))
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = SanctuaryGoldContainer.copy(alpha = 0.85f),
                border = BorderStroke(1.dp, SanctuaryGoldBright.copy(alpha = 0.75f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("sheet_brother_dedication_badge")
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
            Spacer(modifier = Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = { copyToClipboard(context, "رقم التواصل", phoneNumber) },
                    border = BorderStroke(1.dp, SanctuaryGold.copy(alpha = 0.6f)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("copy_phone_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ContentCopy,
                        contentDescription = null,
                        tint = SanctuaryGold,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.size(6.dp))
                    Text(phoneNumber, color = SanctuaryGoldBright)
                }

                Button(
                    onClick = {
                        val dialIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phoneNumber"))
                        runCatching { context.startActivity(dialIntent) }
                            .onFailure { copyToClipboard(context, "رقم التواصل", phoneNumber) }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SanctuaryGold,
                        contentColor = SanctuaryDeep
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("call_designer_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Call,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.size(6.dp))
                    Text("اتصال", fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedButton(
                onClick = { copyToClipboard(context, "البريد الإلكتروني", emailAddress) },
                border = BorderStroke(1.dp, SanctuaryGold.copy(alpha = 0.6f)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("copy_email_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Email,
                    contentDescription = null,
                    tint = SanctuaryGoldBright,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.size(8.dp))
                Text(
                    text = emailAddress,
                    color = SanctuaryGoldBright,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Button(
                onClick = onOpenDocumentation,
                colors = ButtonDefaults.buttonColors(
                    containerColor = SanctuaryEmerald,
                    contentColor = SanctuaryGoldBright
                ),
                border = BorderStroke(1.dp, SanctuaryGoldBright.copy(alpha = 0.75f)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("open_documentation_from_sheet_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Verified,
                    contentDescription = "توثيق التطبيق وشهادة المصداقية",
                    tint = SanctuaryGoldBright,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.size(8.dp))
                Text(
                    text = "توثيق التطبيق وشهادة المصداقية ✓",
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun ShareRealLinkCard(
    context: Context,
    realShareUrl: String,
    onSaveShareUrl: (String) -> Unit
) {
    var isEditingUrl by remember { mutableStateOf(false) }
    var urlInput by remember(realShareUrl) { mutableStateOf(realShareUrl) }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = SanctuaryElevated,
        border = BorderStroke(1.2.dp, SanctuaryGold.copy(alpha = 0.65f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("in_app_share_card")
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Share,
                        contentDescription = null,
                        tint = SanctuaryGoldBright,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.size(8.dp))
                    Text(
                        text = "مشاركة الرابط الحقيقي للتطبيق",
                        style = MaterialTheme.typography.titleMedium,
                        color = SanctuaryIvory,
                        fontWeight = FontWeight.Bold
                    )
                }
                IconButton(
                    onClick = { isEditingUrl = !isEditingUrl },
                    modifier = Modifier.testTag("edit_real_share_url_button")
                ) {
                    Icon(
                        imageVector = if (isEditingUrl) Icons.Rounded.Check else Icons.Rounded.Edit,
                        contentDescription = "تعديل الرابط الحقيقي",
                        tint = SanctuaryGoldBright
                    )
                }
            }

            if (isEditingUrl) {
                OutlinedTextField(
                    value = urlInput,
                    onValueChange = { urlInput = it },
                    label = { Text("الرابط الحقيقي للتطبيق") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SanctuaryGold,
                        unfocusedBorderColor = SanctuaryBorder,
                        focusedTextColor = SanctuaryIvory,
                        unfocusedTextColor = SanctuaryIvory,
                        focusedContainerColor = SanctuaryDeep,
                        unfocusedContainerColor = SanctuaryDeep
                    ),
                    trailingIcon = {
                        IconButton(
                            onClick = {
                                val resolved = AppDeepLinkRouter.resolveRealShareUrl(urlInput)
                                urlInput = resolved
                                onSaveShareUrl(resolved)
                                isEditingUrl = false
                                Toast.makeText(context, "تم تحديث الرابط الحقيقي", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier.testTag("save_real_share_url_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = "حفظ الرابط",
                                tint = SanctuaryGoldBright
                            )
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("edit_real_share_url_input")
                )
            }

            AppDownloadQrCard(shareUrl = realShareUrl)

            Button(
                onClick = {
                    shareAppLink(context = context, appUrl = realShareUrl)
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = SanctuaryGold,
                    contentColor = SanctuaryDeep
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("share_app_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Share,
                    contentDescription = "مشاركة الرابط الحقيقي للتطبيق",
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.size(8.dp))
                Text(
                    text = "مشاركة الرابط الحقيقي للتطبيق",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }
        }
    }
}

fun copyDirectAppDownloadLink(
    context: Context,
    appUrl: String = APP_DOWNLOAD_URL
): String {
    val realUrl = AppDeepLinkRouter.resolveRealShareUrl(appUrl)
    copyToClipboardQuiet(context, "رابط تطبيق صدى القرآن", realUrl)
    Toast.makeText(
        context,
        "تم نسخ رابط التطبيق الحقيقي",
        Toast.LENGTH_SHORT
    ).show()
    return realUrl
}

fun shareAppLink(
    context: Context,
    appUrl: String = APP_DOWNLOAD_URL
) {
    val realUrl = AppDeepLinkRouter.resolveRealShareUrl(appUrl)
    val message = AppDeepLinkRouter.buildDirectShareMessage(appUrl = realUrl)
    copyToClipboardQuiet(context, "رابط تطبيق صدى القرآن", realUrl)

    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, "تطبيق صدى القرآن الكريم")
        putExtra(Intent.EXTRA_TEXT, message)
    }
    runCatching {
        context.startActivity(Intent.createChooser(intent, "مشاركة رابط التطبيق"))
    }.onFailure {
        Toast.makeText(
            context,
            "تم نسخ رابط التطبيق الحقيقي في الحافظة",
            Toast.LENGTH_SHORT
        ).show()
    }
}

private fun copyToClipboardQuiet(context: Context, label: String, value: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText(label, value))
}

private fun copyToClipboard(context: Context, label: String, value: String) {
    copyToClipboardQuiet(context, label, value)
    Toast.makeText(context, "تم نسخ $label", Toast.LENGTH_SHORT).show()
}

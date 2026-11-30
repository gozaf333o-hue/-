package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Share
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
import com.example.ui.theme.SanctuaryGold
import com.example.ui.theme.SanctuaryGoldBright
import com.example.ui.theme.SanctuaryGoldContainer
import com.example.ui.theme.SanctuaryIvory
import com.example.ui.theme.SanctuarySage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DedicationAndShareSheet(
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val phoneNumber = stringResource(R.string.designer_phone)
    val emailAddress = stringResource(R.string.designer_email)
    val designerFullCredit = stringResource(R.string.designer_credit)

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
                            onClick = {
                                copyToClipboard(context, "رقم التواصل", phoneNumber)
                            },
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
                                context.startActivity(dialIntent)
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
                        onClick = {
                            copyToClipboard(context, "البريد الإلكتروني", emailAddress)
                        },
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
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = SanctuaryBorder)
            Spacer(modifier = Modifier.height(16.dp))

            // Share App Card using APP_DOWNLOAD_URL
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = SanctuaryElevated,
                border = BorderStroke(1.dp, SanctuaryBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Devices,
                            contentDescription = null,
                            tint = SanctuaryGoldBright,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.size(8.dp))
                        Text(
                            text = stringResource(R.string.share_app_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = SanctuaryIvory,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "شارك التطبيق عبر واتساب وتطبيقات التواصل (صدقة جارية):",
                        style = MaterialTheme.typography.bodyMedium,
                        color = SanctuarySage
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = SanctuaryDeep,
                        border = BorderStroke(1.dp, SanctuaryBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = APP_DOWNLOAD_URL,
                            style = MaterialTheme.typography.labelMedium,
                            color = SanctuaryGoldBright,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                copyToClipboard(context, "رابط التحميل", APP_DOWNLOAD_URL)
                            },
                            border = BorderStroke(1.dp, SanctuaryGold.copy(alpha = 0.6f)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("copy_share_url_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ContentCopy,
                                contentDescription = null,
                                tint = SanctuaryGold,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.size(6.dp))
                            Text("نسخ الرابط", color = SanctuaryGoldBright)
                        }

                        Button(
                            onClick = { shareAppLink(context) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = SanctuaryGold,
                                contentColor = SanctuaryDeep
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("share_app_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Share,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.size(6.dp))
                            Text("مشاركة التطبيق", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

fun shareAppLink(context: Context) {
    val text = """
        تطبيق القرآن الكريم وصدى الصوت 🕌📖
        اقرأ القرآن بصوتك واستمع لصدى تلاوتك، مع تلاوات لكبار القراء، وفتاوى ودروس الشيخين ابن باز وابن عثيمين رحمهما الله، وتنبيهات الأذكار والأذان.

        تصميم: يوسف ناصر حمدان الأحمدي (صدقة جارية)
        وصدقة جارية عن أخي بندر ناصر
        للتواصل: 0565911517
        البريد الإلكتروني: uuuo333@gmail.com

        حمل التطبيق الآن من هنا:
        $APP_DOWNLOAD_URL
    """.trimIndent()

    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, "تطبيق القرآن الكريم وصدى الصوت")
        putExtra(Intent.EXTRA_TEXT, text)
    }
    context.startActivity(Intent.createChooser(intent, "مشاركة التطبيق"))
}

private fun copyToClipboard(context: Context, label: String, value: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText(label, value))
    Toast.makeText(context, "تم نسخ $label", Toast.LENGTH_SHORT).show()
}

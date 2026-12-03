package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Mosque
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.HaramainMapsCatalog
import com.example.data.QuranCatalog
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

fun LazyListScope.zamzamWellItems(context: Context) {
    item(key = "zamzam_hero") {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = SanctuaryEmerald,
            border = BorderStroke(1.2.dp, SanctuaryGold.copy(alpha = 0.65f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("zamzam_hero_card")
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
                        imageVector = Icons.Rounded.WaterDrop,
                        contentDescription = null,
                        tint = SanctuaryGoldBright,
                        modifier = Modifier.size(24.dp)
                    )
                    Text(
                        text = "بئر زمزم المباركة — سقيا الله في قلب مكة",
                        fontFamily = AmiriFontFamily,
                        fontSize = 23.sp,
                        fontWeight = FontWeight.Bold,
                        color = SanctuaryGoldBright
                    )
                }
                Text(
                    text = "قصة نبوعها المبارك لهاجر وإسماعيل عليهما السلام، موقعها وعمقها وعيونها تحت صحن المطاف، فضائلها النبوية، آداب شربها، والعناية السعودية الحديثة بنقائها وسقياها للحرمين الشريفين.",
                    style = MaterialTheme.typography.bodyMedium,
                    lineHeight = 23.sp,
                    color = SanctuaryIvory
                )
            }
        }
    }

    itemsIndexed(
        items = HaramainMapsCatalog.zamzamWellDetails,
        key = { _, item -> item.id }
    ) { index, entry ->
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = SanctuaryCard,
            border = BorderStroke(1.dp, SanctuaryGold.copy(alpha = 0.4f)),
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
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(SanctuaryGold.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = QuranCatalog.toArabicDigits(index + 1),
                            color = SanctuaryGoldBright,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = SanctuaryGold.copy(alpha = 0.16f)
                    ) {
                        Text(
                            text = entry.badge,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = SanctuaryGoldBright,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                Text(
                    text = entry.title,
                    fontFamily = AmiriFontFamily,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold,
                    color = SanctuaryGoldBright
                )

                Text(
                    text = entry.detail,
                    style = MaterialTheme.typography.bodyMedium,
                    lineHeight = 24.sp,
                    color = SanctuaryIvory
                )

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SanctuaryEmerald.copy(alpha = 0.65f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = entry.evidence,
                        fontFamily = AmiriFontFamily,
                        fontSize = 17.sp,
                        lineHeight = 27.sp,
                        color = SanctuaryGoldBright,
                        modifier = Modifier.padding(10.dp)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    OutlinedButton(
                        onClick = {
                            copyInfoToClipboard(
                                context = context,
                                label = entry.title,
                                text = "${entry.title}\n${entry.detail}\n${entry.evidence}"
                            )
                        },
                        border = BorderStroke(1.dp, SanctuaryGold.copy(alpha = 0.5f))
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ContentCopy,
                            contentDescription = "نسخ المعلومة",
                            tint = SanctuaryGoldBright,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = "نسخ", color = SanctuaryGoldBright)
                    }
                }
            }
        }
    }
}

fun LazyListScope.saudiKingsExpansionItems(context: Context) {
    item(key = "saudi_expansions_hero") {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = SanctuaryEmerald,
            border = BorderStroke(1.2.dp, SanctuaryGold.copy(alpha = 0.65f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("saudi_expansions_hero_card")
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
                        imageVector = Icons.Rounded.AccountBalance,
                        contentDescription = null,
                        tint = SanctuaryGoldBright,
                        modifier = Modifier.size(24.dp)
                    )
                    Text(
                        text = "جهود ملوك المملكة العربية السعودية في عمارة وتوسعة مكة والمدينة",
                        fontFamily = AmiriFontFamily,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = SanctuaryGoldBright
                    )
                }
                Text(
                    text = "سجل تاريخي شامل للتوسعات السعودية الأولى والثانية والثالثة في المسجد الحرام بمكة المكرمة والمسجد النبوي بالمدينة المنورة منذ عهد المؤسس الملك عبد العزيز حتى عهد خادم الحرمين الشريفين الملك سلمان بن عبد العزيز وولي عهده حفظهما الله.",
                    style = MaterialTheme.typography.bodyMedium,
                    lineHeight = 23.sp,
                    color = SanctuaryIvory
                )
            }
        }
    }

    itemsIndexed(
        items = HaramainMapsCatalog.saudiKingsExpansions,
        key = { _, king -> king.id }
    ) { index, king ->
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = SanctuaryCard,
            border = BorderStroke(1.dp, SanctuaryGold.copy(alpha = 0.42f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(SanctuaryGold.copy(alpha = 0.22f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = QuranCatalog.toArabicDigits(index + 1),
                            color = SanctuaryGoldBright,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = king.kingName,
                            fontFamily = AmiriFontFamily,
                            fontSize = 21.sp,
                            fontWeight = FontWeight.Bold,
                            color = SanctuaryGoldBright
                        )
                        Text(
                            text = "${king.reignPeriod} • ${king.expansionTitle}",
                            style = MaterialTheme.typography.labelMedium,
                            color = SanctuarySage
                        )
                    }
                }

                HorizontalDivider(color = SanctuaryBorder)

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = SanctuaryElevated,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Mosque,
                                contentDescription = null,
                                tint = SanctuaryGoldBright,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "أبرز أعماله في مكة المكرمة والمسجد الحرام:",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = SanctuaryGoldBright
                            )
                        }
                        king.makkahAchievements.forEach { achievement ->
                            Text(
                                text = "• $achievement",
                                style = MaterialTheme.typography.bodyMedium,
                                lineHeight = 23.sp,
                                color = SanctuaryIvory
                            )
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = SanctuaryElevated,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = SanctuaryGoldBright,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "أبرز أعماله في المدينة المنورة والمسجد النبوي:",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = SanctuaryGoldBright
                            )
                        }
                        king.madinahAchievements.forEach { achievement ->
                            Text(
                                text = "• $achievement",
                                style = MaterialTheme.typography.bodyMedium,
                                lineHeight = 23.sp,
                                color = SanctuaryIvory
                            )
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SanctuaryEmerald.copy(alpha = 0.72f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "البصمة التاريخية: ${king.notableLegacy}",
                        fontFamily = AmiriFontFamily,
                        fontSize = 17.sp,
                        lineHeight = 27.sp,
                        color = SanctuaryGoldBright,
                        modifier = Modifier.padding(10.dp)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    OutlinedButton(
                        onClick = {
                            val summaryText = buildString {
                                appendLine(king.kingName)
                                appendLine("${king.reignPeriod} — ${king.expansionTitle}")
                                appendLine("في مكة المكرمة:")
                                king.makkahAchievements.forEach { appendLine("- $it") }
                                appendLine("في المدينة المنورة:")
                                king.madinahAchievements.forEach { appendLine("- $it") }
                                append("الأثر الخالد: ${king.notableLegacy}")
                            }
                            copyInfoToClipboard(context, king.kingName, summaryText)
                        },
                        border = BorderStroke(1.dp, SanctuaryGold.copy(alpha = 0.5f))
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ContentCopy,
                            contentDescription = "نسخ سجل الأعمال",
                            tint = SanctuaryGoldBright,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = "نسخ الإنجازات", color = SanctuaryGoldBright)
                    }
                }
            }
        }
    }
}

private fun copyInfoToClipboard(context: Context, label: String, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText(label, text))
    Toast.makeText(context, "تم نسخ المعلومات بنجاح", Toast.LENGTH_SHORT).show()
}

package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Landscape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AngelsAndNationsCatalog
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.SanctuaryAmber
import com.example.ui.theme.SanctuaryBorder
import com.example.ui.theme.SanctuaryCard
import com.example.ui.theme.SanctuaryDeep
import com.example.ui.theme.SanctuaryElevated
import com.example.ui.theme.SanctuaryEmerald
import com.example.ui.theme.SanctuaryGold
import com.example.ui.theme.SanctuaryGoldBright
import com.example.ui.theme.SanctuaryIvory
import com.example.ui.theme.SanctuarySage

private enum class AngelsNationsTab(val label: String) {
    ANGELS("الملائكة وأسماؤهم"),
    NATIONS("الأقوام السابقة وهلاكهم")
}

@Composable
fun AngelsAndNationsScreen(modifier: Modifier = Modifier) {
    var activeTab by remember { mutableStateOf(AngelsNationsTab.ANGELS) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .testTag("angels_and_nations_screen")
    ) {
        Surface(
            color = SanctuaryCard,
            tonalElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AngelsNationsTab.entries.forEach { tab ->
                    val selected = activeTab == tab
                    val icon = if (tab == AngelsNationsTab.ANGELS) {
                        Icons.Rounded.AutoAwesome
                    } else {
                        Icons.Rounded.Landscape
                    }
                    FilterChip(
                        selected = selected,
                        onClick = { activeTab = tab },
                        leadingIcon = {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        label = { Text(tab.label, fontWeight = FontWeight.Bold) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = SanctuaryGold,
                            selectedLabelColor = SanctuaryDeep,
                            selectedLeadingIconColor = SanctuaryDeep,
                            containerColor = SanctuaryElevated,
                            labelColor = SanctuaryIvory,
                            iconColor = SanctuaryGoldBright
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("angels_nations_tab_${tab.name.lowercase()}")
                    )
                }
            }
        }

        if (activeTab == AngelsNationsTab.ANGELS) {
            LazyColumn(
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
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "الملائكة الكرام — أسماؤهم ومهامهم في القرآن والسنة",
                                fontFamily = AmiriFontFamily,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = SanctuaryGoldBright
                            )
                            Text(
                                text = "جبريل، ميكائيل، إسرافيل، مَلَك الموت، مالك، رضوان، الكرام الكاتبون، منكر ونكير، وحملة العرش عليهم السلام.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = SanctuaryIvory
                            )
                        }
                    }
                }

                items(AngelsAndNationsCatalog.angels, key = { it.id }) { angel ->
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = SanctuaryCard,
                        border = BorderStroke(1.dp, SanctuaryBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = angel.name,
                                fontFamily = AmiriFontFamily,
                                fontSize = 21.sp,
                                fontWeight = FontWeight.Bold,
                                color = SanctuaryGoldBright
                            )
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = SanctuaryGold.copy(alpha = 0.16f)
                            ) {
                                Text(
                                    text = angel.title,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = SanctuaryGoldBright,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            HorizontalDivider(color = SanctuaryBorder)
                            Text(
                                text = angel.assignedDuty,
                                fontFamily = AmiriFontFamily,
                                fontSize = 18.sp,
                                lineHeight = 29.sp,
                                color = SanctuaryIvory
                            )
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = SanctuaryEmerald.copy(alpha = 0.55f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = angel.evidenceNote,
                                    style = MaterialTheme.typography.labelMedium,
                                    lineHeight = 20.sp,
                                    color = SanctuaryGoldBright,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }
                    }
                }
            }
        } else {
            LazyColumn(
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
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "الأقوام السابقة ونحت الجبال وبماذا أهلكهم الله",
                                fontFamily = AmiriFontFamily,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = SanctuaryGoldBright
                            )
                            Text(
                                text = "قصص الأمم البائدة كقوم صالح (ثمود) الذين نحتوا الجبال بيوتاً، وقوم هود (عاد)، وقوم لوط ونوح وشعيب وفرعون — عبرة وموعظة لأولي الألباب.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = SanctuaryIvory
                            )
                        }
                    }
                }

                items(AngelsAndNationsCatalog.ancientNations, key = { it.id }) { nation ->
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = SanctuaryCard,
                        border = BorderStroke(1.dp, SanctuaryBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = nation.nationName,
                                fontFamily = AmiriFontFamily,
                                fontSize = 21.sp,
                                fontWeight = FontWeight.Bold,
                                color = SanctuaryGoldBright
                            )
                            Text(
                                text = "الرسول المرسل إليهم: ${nation.prophetSent}",
                                style = MaterialTheme.typography.labelLarge,
                                color = SanctuaryAmber,
                                fontWeight = FontWeight.Bold
                            )
                            HorizontalDivider(color = SanctuaryBorder)
                            Text(
                                text = "مساكنهم وحضارتهم: ${nation.civilizationAndHomes}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = SanctuaryIvory
                            )
                            Text(
                                text = "سبب العقوبة: ${nation.sinAndRejection}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = SanctuarySage
                            )
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = SanctuaryElevated,
                                border = BorderStroke(1.dp, SanctuaryGold.copy(alpha = 0.45f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = "بماذا أهلكهم الله:",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = SanctuaryGoldBright,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = nation.punishmentSentByAllah,
                                        fontFamily = AmiriFontFamily,
                                        fontSize = 18.sp,
                                        lineHeight = 29.sp,
                                        color = SanctuaryIvory
                                    )
                                }
                            }
                            Text(
                                text = nation.quranReference,
                                style = MaterialTheme.typography.labelMedium,
                                color = SanctuaryGoldBright
                            )
                        }
                    }
                }
            }
        }
    }
}

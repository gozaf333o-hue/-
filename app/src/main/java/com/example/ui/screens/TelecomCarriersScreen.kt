package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.CellTower
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SimCard
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.TelecomCarriersCatalog
import com.example.model.TelecomCarrierEntry
import com.example.model.TelecomCarrierRegion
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

@Composable
fun TelecomCarriersScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var selectedRegion by remember { mutableStateOf(TelecomCarrierRegion.ALL) }
    var searchQuery by remember { mutableStateOf("") }

    val filteredCarriers = remember(selectedRegion, searchQuery) {
        val q = searchQuery.trim()
        TelecomCarriersCatalog.entries.filter { entry ->
            val regionOk = selectedRegion == TelecomCarrierRegion.ALL || entry.region == selectedRegion
            val queryOk = q.isBlank() ||
                entry.name.contains(q, ignoreCase = true) ||
                entry.countryName.contains(q, ignoreCase = true) ||
                entry.description.contains(q, ignoreCase = true) ||
                entry.customerCareShortCode.contains(q, ignoreCase = true)
            regionOk && queryOk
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
                            imageVector = Icons.Rounded.CellTower,
                            contentDescription = "شركات الاتصالات والشرائح",
                            tint = SanctuaryGoldBright,
                            modifier = Modifier.size(28.dp)
                        )
                        Column {
                            Text(
                                text = "مواقع شركات الاتصالات والشرائح (SIM / eSIM)",
                                fontFamily = AmiriFontFamily,
                                fontSize = 21.sp,
                                fontWeight = FontWeight.Bold,
                                color = SanctuaryGoldBright
                            )
                            Text(
                                text = "إذا معك شريحة سوا أو موبايلي أو زين أو أي شركة عالمية، اضغط على رابط الشركة لفتح موقعها الرسمي أو باقاتها مباشرة.",
                                style = MaterialTheme.typography.bodySmall,
                                color = SanctuaryIvory
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = SanctuaryDeep.copy(alpha = 0.5f),
                        border = BorderStroke(1.dp, SanctuaryGold.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Public,
                                contentDescription = null,
                                tint = SanctuaryGoldBright,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "التطبيق يعمل في كل دول العالم: مواقيت الصلاة بـ GPS والمدن العالمية، القبلة، المترجم، حفظ موقعك، والقرآن بدون نت.",
                                style = MaterialTheme.typography.labelMedium,
                                color = SanctuaryGoldBright
                            )
                        }
                    }
                }
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("ابحث عن شركة: سوا، موبايلي، زين، جوي، أوريدو، Airalo...") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = "بحث في شركات الاتصالات",
                            tint = SanctuaryGold
                        )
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
                        .testTag("telecom_search_input")
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TelecomCarrierRegion.entries.forEach { region ->
                        FilterChip(
                            selected = selectedRegion == region,
                            onClick = { selectedRegion = region },
                            label = { Text(region.label, fontWeight = FontWeight.Bold) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = SanctuaryGold,
                                selectedLabelColor = SanctuaryDeep,
                                containerColor = SanctuaryElevated,
                                labelColor = SanctuaryIvory
                            ),
                            modifier = Modifier.testTag("telecom_region_${region.name.lowercase()}")
                        )
                    }
                }
            }
        }

        items(filteredCarriers, key = { it.id }) { carrier ->
            TelecomCarrierCard(
                carrier = carrier,
                onOpenUrl = { url -> openExternalCarrierUrl(context, url) },
                onCopyCode = { code ->
                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    clipboard.setPrimaryClip(ClipData.newPlainText("Carrier Code", code))
                    Toast.makeText(context, "تم نسخ رمز الخدمة: $code", Toast.LENGTH_SHORT).show()
                }
            )
        }
    }
}

@Composable
private fun TelecomCarrierCard(
    carrier: TelecomCarrierEntry,
    onOpenUrl: (String) -> Unit,
    onCopyCode: (String) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = SanctuaryCard,
        border = BorderStroke(1.dp, SanctuaryGold.copy(alpha = 0.4f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("telecom_card_${carrier.id}")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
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
                        text = carrier.badge,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = SanctuaryGoldBright,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }

                Text(
                    text = carrier.countryName,
                    style = MaterialTheme.typography.labelSmall,
                    color = SanctuarySage
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.SimCard,
                    contentDescription = null,
                    tint = SanctuaryGoldBright,
                    modifier = Modifier.size(22.dp)
                )
                Text(
                    text = carrier.name,
                    fontFamily = AmiriFontFamily,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold,
                    color = SanctuaryGoldBright
                )
            }

            Text(
                text = carrier.description,
                style = MaterialTheme.typography.bodyMedium,
                color = SanctuaryIvory
            )

            Surface(
                onClick = { onCopyCode(carrier.customerCareShortCode) },
                shape = RoundedCornerShape(10.dp),
                color = SanctuaryElevated,
                border = BorderStroke(1.dp, SanctuaryBorder)
            ) {
                Text(
                    text = "خدمة العملاء والأكواد: ${carrier.customerCareShortCode} (اضغط للنسخ)",
                    style = MaterialTheme.typography.labelMedium,
                    color = SanctuaryGoldBright,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }

            HorizontalDivider(color = SanctuaryBorder)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { onOpenUrl(carrier.officialWebsiteUrl) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SanctuaryGold,
                        contentColor = SanctuaryDeep
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("carrier_official_btn_${carrier.id}")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.size(6.dp))
                    Text("الموقع الرسمي", fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = { onOpenUrl(carrier.simPackagesOrEsimUrl) },
                    border = BorderStroke(1.dp, SanctuaryGold.copy(alpha = 0.7f)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = SanctuaryEmerald.copy(alpha = 0.5f),
                        contentColor = SanctuaryGoldBright
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("carrier_packages_btn_${carrier.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SimCard,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.size(6.dp))
                    Text("باقات الشرائح", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

private fun openExternalCarrierUrl(context: Context, url: String) {
    runCatching {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }.onFailure {
        Toast.makeText(context, "تعذر فتح رابط الشركة، تحقق من المتصفح.", Toast.LENGTH_SHORT).show()
    }
}

package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.localization.LocalAppStrings
import com.example.model.AppLanguage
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LanguagePickerSheet(
    currentLanguage: AppLanguage,
    onSelectLanguage: (AppLanguage) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalAppStrings.current
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = SanctuaryCard,
        contentColor = SanctuaryIvory
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(
                        imageVector = Icons.Rounded.Language,
                        contentDescription = null,
                        tint = SanctuaryGoldBright
                    )
                    Spacer(modifier = Modifier.size(10.dp))
                    Column {
                        Text(
                            text = strings.chooseLanguage,
                            style = MaterialTheme.typography.titleMedium,
                            color = SanctuaryGoldBright,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = strings.chooseLanguageSubtitle,
                            style = MaterialTheme.typography.labelMedium,
                            color = SanctuarySage
                        )
                    }
                }
                TextButton(onClick = onDismiss) {
                    Text(strings.closeLabel, color = SanctuarySage)
                }
            }

            HorizontalDivider(color = SanctuaryBorder)

            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.height(480.dp)
            ) {
                items(AppLanguage.entries, key = { it.code }) { language ->
                    val selected = language == currentLanguage
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (selected) SanctuaryEmerald else SanctuaryElevated,
                        border = BorderStroke(
                            1.2.dp,
                            if (selected) SanctuaryGold else SanctuaryBorder
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onSelectLanguage(language)
                                onDismiss()
                            }
                            .testTag("language_option_${language.code}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (selected) SanctuaryGold else SanctuaryCard
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = language.code.uppercase(),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (selected) SanctuaryDeep else SanctuaryGoldBright
                                    )
                                }
                                Spacer(modifier = Modifier.size(12.dp))
                                Column {
                                    Text(
                                        text = "${language.nativeName} • ${language.arabicName}",
                                        fontFamily = AmiriFontFamily,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (selected) SanctuaryGoldBright else SanctuaryIvory
                                    )
                                    Text(
                                        text = "${language.regionLabel} • ${if (language.isRtl) "RTL" else "LTR"}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = SanctuarySage
                                    )
                                }
                            }

                            if (selected) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = language.nativeName,
                                    tint = SanctuaryGoldBright
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

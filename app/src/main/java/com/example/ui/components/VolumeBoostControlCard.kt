package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeDown
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.audio.AppVolumeBoostController
import com.example.ui.theme.SanctuaryBorder
import com.example.ui.theme.SanctuaryDeep
import com.example.ui.theme.SanctuaryElevated
import com.example.ui.theme.SanctuaryEmerald
import com.example.ui.theme.SanctuaryGold
import com.example.ui.theme.SanctuaryGoldBright
import com.example.ui.theme.SanctuaryIvory
import com.example.ui.theme.SanctuarySage
import kotlin.math.roundToInt

@Composable
fun VolumeBoostControlCard(
    volumeBoostPercent: Int,
    onChangeVolumeBoost: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var systemVolumePercent by remember {
        mutableIntStateOf(AppVolumeBoostController.getSystemMediaVolumePercent(context))
    }

    val boostLabel = when {
        volumeBoostPercent >= 180 -> "تضخيم مضاعف (${volumeBoostPercent}٪)"
        volumeBoostPercent > 100 -> "صوت مرتفع (+${volumeBoostPercent - 100}٪)"
        volumeBoostPercent == 100 -> "الوضع القياسي (١٠٠٪)"
        else -> "صوت هادئ (${volumeBoostPercent}٪)"
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = SanctuaryElevated,
        border = BorderStroke(
            width = if (volumeBoostPercent > 100) 1.4.dp else 1.dp,
            color = if (volumeBoostPercent > 100) SanctuaryGoldBright else SanctuaryGold.copy(alpha = 0.55f)
        ),
        modifier = modifier
            .fillMaxWidth()
            .testTag("volume_boost_card")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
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
                        imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = "مضخم ورافع الصوت",
                        tint = SanctuaryGoldBright,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.size(8.dp))
                    Text(
                        text = "رفع وتقوية صوت التطبيق",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = SanctuaryGoldBright
                    )
                }

                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = SanctuaryEmerald,
                    border = BorderStroke(1.dp, SanctuaryGold.copy(alpha = 0.65f))
                ) {
                    Text(
                        text = boostLabel,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = SanctuaryGoldBright,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Slider(
                value = volumeBoostPercent.toFloat().coerceIn(
                    AppVolumeBoostController.MIN_BOOST_PERCENT.toFloat(),
                    AppVolumeBoostController.MAX_BOOST_PERCENT.toFloat()
                ),
                onValueChange = { value ->
                    onChangeVolumeBoost(value.roundToInt())
                },
                valueRange = AppVolumeBoostController.MIN_BOOST_PERCENT.toFloat()..
                    AppVolumeBoostController.MAX_BOOST_PERCENT.toFloat(),
                steps = 14,
                colors = SliderDefaults.colors(
                    thumbColor = SanctuaryGoldBright,
                    activeTrackColor = SanctuaryGold,
                    inactiveTrackColor = SanctuaryBorder
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("volume_boost_slider")
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val presets = listOf(
                    100 to "١٠٠٪ عادي",
                    150 to "١٥٠٪ عالي",
                    200 to "٢٠٠٪ تضخيم"
                )
                presets.forEach { (value, label) ->
                    FilterChip(
                        selected = volumeBoostPercent == value,
                        onClick = { onChangeVolumeBoost(value) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.GraphicEq,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        label = { Text(label, fontWeight = FontWeight.Bold) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = SanctuaryGold,
                            selectedLabelColor = SanctuaryDeep,
                            selectedLeadingIconColor = SanctuaryDeep,
                            containerColor = SanctuaryDeep,
                            labelColor = SanctuaryIvory,
                            iconColor = SanctuaryGoldBright
                        ),
                        modifier = Modifier.testTag("volume_preset_$value")
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = {
                        systemVolumePercent = AppVolumeBoostController.lowerSystemMediaVolume(context)
                    },
                    border = BorderStroke(1.dp, SanctuaryBorder),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("system_volume_down_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.VolumeDown,
                        contentDescription = "خفض صوت الجهاز",
                        tint = SanctuarySage,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.size(4.dp))
                    Text("خفض", color = SanctuaryIvory)
                }

                Button(
                    onClick = {
                        systemVolumePercent = AppVolumeBoostController.raiseSystemMediaVolume(context)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SanctuaryGold,
                        contentColor = SanctuaryDeep
                    ),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("system_volume_up_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = "رفع صوت الهاتف",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.size(6.dp))
                    Text(
                        text = "رفع صوت الهاتف ($systemVolumePercent٪)",
                        fontWeight = FontWeight.Bold
                    )
                }

                OutlinedButton(
                    onClick = {
                        systemVolumePercent = AppVolumeBoostController.maximizeSystemMediaVolume(context)
                        onChangeVolumeBoost(200)
                    },
                    border = BorderStroke(1.dp, SanctuaryGoldBright.copy(alpha = 0.7f)),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("system_volume_max_button")
                ) {
                    Text(
                        text = "أقصى صوت",
                        color = SanctuaryGoldBright,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

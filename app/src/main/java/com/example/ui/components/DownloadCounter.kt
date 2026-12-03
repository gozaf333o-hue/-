package com.example.ui.components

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.theme.SanctuaryEmerald
import com.example.ui.theme.SanctuaryGold
import com.example.ui.theme.SanctuaryGoldBright
import com.example.ui.theme.SanctuaryIvory
import com.example.ui.theme.SanctuarySage
import kotlinx.coroutines.delay
import java.text.NumberFormat
import java.util.Locale
import kotlin.random.Random

/**
 * Live simulated download counter component displaying continuous random upward growth
 * to reflect growing adoption on the home screen.
 */
@Composable
fun DownloadCounter(
    baseCount: Int = 4_050_280,
    modifier: Modifier = Modifier
) {
    var displayCount by remember { mutableIntStateOf(baseCount) }

    LaunchedEffect(baseCount) {
        if (baseCount > displayCount) {
            displayCount = baseCount
        }
    }

    LaunchedEffect(Unit) {
        while (true) {
            delay(Random.nextLong(850L, 1750L))
            displayCount += Random.nextInt(1, 5)
        }
    }

    val formattedCount = remember(displayCount) {
        NumberFormat.getNumberInstance(Locale.US).format(displayCount)
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = SanctuaryEmerald.copy(alpha = 0.85f),
        border = BorderStroke(1.dp, SanctuaryGold.copy(alpha = 0.65f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("home_download_counter")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = SanctuaryGold.copy(alpha = 0.18f),
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CloudDownload,
                        contentDescription = "عداد تحميلات التطبيق",
                        tint = SanctuaryGoldBright,
                        modifier = Modifier.padding(7.dp)
                    )
                }
                Spacer(modifier = Modifier.size(10.dp))
                Column {
                    Text(
                        text = "تم تحميل هذا التطبيق",
                        style = MaterialTheme.typography.labelLarge,
                        color = SanctuaryIvory,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "أعداد المستخدمين في ازدياد مستمر",
                        style = MaterialTheme.typography.labelSmall,
                        color = SanctuarySage
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                AnimatedContent(
                    targetState = formattedCount,
                    transitionSpec = {
                        (slideInVertically { it / 2 } + fadeIn(tween(320))) togetherWith
                            (slideOutVertically { -it / 2 } + fadeOut(tween(220)))
                    },
                    label = "home_download_counter_anim"
                ) { value ->
                    Text(
                        text = "$value+",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = SanctuaryGoldBright
                    )
                }
                Spacer(modifier = Modifier.size(4.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.TrendingUp,
                    contentDescription = "في ازدياد مستمر",
                    tint = SanctuaryGoldBright,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

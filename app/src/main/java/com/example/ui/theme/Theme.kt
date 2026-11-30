package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection

private val SanctuaryColorScheme = darkColorScheme(
    primary = SanctuaryGold,
    onPrimary = SanctuaryDeep,
    primaryContainer = SanctuaryGoldContainer,
    onPrimaryContainer = SanctuaryGoldBright,
    secondary = SanctuaryEmerald,
    onSecondary = SanctuaryIvory,
    secondaryContainer = SanctuaryElevated,
    onSecondaryContainer = SanctuaryIvory,
    tertiary = SanctuaryAmber,
    onTertiary = SanctuaryDeep,
    background = SanctuaryDeep,
    onBackground = SanctuaryIvory,
    surface = SanctuaryCard,
    onSurface = SanctuaryIvory,
    surfaceVariant = SanctuaryElevated,
    onSurfaceVariant = SanctuarySage,
    outline = SanctuaryBorder,
    error = SanctuaryError,
    onError = SanctuaryDeep
)

@Composable
fun SadaQuranTheme(
    layoutDirection: LayoutDirection = LayoutDirection.Rtl,
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
        MaterialTheme(
            colorScheme = SanctuaryColorScheme,
            typography = Typography,
            content = content
        )
    }
}

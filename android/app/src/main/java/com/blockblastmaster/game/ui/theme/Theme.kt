package com.blockblastmaster.game.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

object GamePalette {
    val DeepNavy = Color(0xFF0B1120)
    val CardNavy = Color(0xFF131D35)
    val BoardBezel = Color(0xFF162038)
    val EmptyCell = Color(0xFF0C1324)
    val CellBorder = Color(0xFF1E293B)
    val SlateBorder = Color(0xFF334155)
    val TextPrimary = Color(0xFFF8FAFC)
    val TextMuted = Color(0xFF94A3B8)
    val AccentAmber = Color(0xFFFBBF24)
    val AccentEmerald = Color(0xFF10B981)
    val AccentCyan = Color(0xFF22D3EE)
}

private val DarkColorScheme = darkColorScheme(
    primary = GamePalette.AccentAmber,
    secondary = GamePalette.AccentEmerald,
    tertiary = GamePalette.AccentCyan,
    background = GamePalette.DeepNavy,
    surface = GamePalette.CardNavy,
    onPrimary = GamePalette.DeepNavy,
    onSecondary = GamePalette.DeepNavy,
    onBackground = GamePalette.TextPrimary,
    onSurface = GamePalette.TextPrimary
)

@Composable
fun BlockBlastMasterTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        content = content
    )
}

package com.blockblastmaster.game.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.MusicOff
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.blockblastmaster.game.engine.BlockColor
import com.blockblastmaster.game.ui.theme.GamePalette
import java.text.NumberFormat
import kotlin.math.min

@Composable
fun ScoreHeader(
    score: Int,
    highScore: Int,
    combo: Int,
    soundEnabled: Boolean,
    musicEnabled: Boolean,
    onToggleSound: () -> Unit,
    onToggleMusic: () -> Unit,
    onRestart: () -> Unit,
    onPause: () -> Unit,
    modifier: Modifier = Modifier
) {
    val formatter = NumberFormat.getIntegerInstance()
    val multiplier = if (combo > 1) min(combo, 8) else 0

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Top Utility Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Mini 2x2 Emblem
                Column(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(GamePalette.CardNavy)
                        .border(1.dp, GamePalette.SlateBorder, RoundedCornerShape(6.dp))
                        .padding(3.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(9.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(BlockColor.CORAL.fill)
                        )
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(9.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(BlockColor.AMBER.fill)
                        )
                    }
                    Row(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(9.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(BlockColor.CYAN.fill)
                        )
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(9.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(BlockColor.EMERALD.fill)
                        )
                    }
                }

                Text(
                    text = "BLOCK BLAST MASTER",
                    color = GamePalette.TextPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                HeaderActionButton(onClick = onToggleSound) {
                    Icon(
                        imageVector = if (soundEnabled) Icons.Rounded.VolumeUp else Icons.Rounded.VolumeOff,
                        contentDescription = "Toggle Sound FX",
                        tint = if (soundEnabled) GamePalette.AccentCyan else GamePalette.TextMuted,
                        modifier = Modifier.size(19.dp)
                    )
                }
                HeaderActionButton(onClick = onToggleMusic) {
                    Icon(
                        imageVector = if (musicEnabled) Icons.Rounded.MusicNote else Icons.Rounded.MusicOff,
                        contentDescription = "Toggle Music",
                        tint = if (musicEnabled) GamePalette.AccentAmber else GamePalette.TextMuted,
                        modifier = Modifier.size(19.dp)
                    )
                }
                HeaderActionButton(onClick = onRestart) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "Restart Game",
                        tint = GamePalette.TextPrimary,
                        modifier = Modifier.size(19.dp)
                    )
                }
                HeaderActionButton(onClick = onPause) {
                    Icon(
                        imageVector = Icons.Rounded.Pause,
                        contentDescription = "Pause Game",
                        tint = GamePalette.TextPrimary,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }
        }

        // Score & High Score Card
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(GamePalette.CardNavy.copy(alpha = 0.92f))
                .border(1.dp, GamePalette.CellBorder, RoundedCornerShape(18.dp))
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Score",
                    color = GamePalette.TextMuted,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = formatter.format(score),
                        color = GamePalette.TextPrimary,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    if (multiplier >= 2) {
                        Text(
                            text = "${multiplier}x Combo",
                            color = GamePalette.AccentAmber,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(bottom = 3.dp)
                        )
                    }
                }
            }

            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(38.dp)
                    .background(GamePalette.CellBorder)
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 14.dp),
                horizontalAlignment = Alignment.End
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.EmojiEvents,
                        contentDescription = null,
                        tint = GamePalette.AccentAmber,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = "Best",
                        color = GamePalette.TextMuted,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
                Spacer(modifier = Modifier.height(1.dp))
                Text(
                    text = formatter.format(highScore),
                    color = GamePalette.AccentAmber,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
    }
}

@Composable
private fun HeaderActionButton(
    onClick: () -> Unit,
    content: @Composable () -> Unit
) {
    IconButton(
        onClick = onClick,
        modifier = Modifier
            .size(44.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(GamePalette.CardNavy)
            .border(1.dp, GamePalette.SlateBorder.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
    ) {
        content()
    }
}

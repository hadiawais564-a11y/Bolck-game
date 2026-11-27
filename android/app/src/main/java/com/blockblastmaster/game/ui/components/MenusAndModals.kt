package com.blockblastmaster.game.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.MusicOff
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.blockblastmaster.game.engine.BlockColor
import com.blockblastmaster.game.ui.theme.GamePalette
import kotlinx.coroutines.delay
import java.text.NumberFormat
import kotlin.math.min

@Composable
fun SplashScreen(onComplete: () -> Unit) {
    var targetProgress by remember { mutableFloatStateOf(0.2f) }
    val progress by animateFloatAsState(
        targetValue = targetProgress,
        animationSpec = tween(durationMillis = 450),
        label = "splashProgress"
    )

    LaunchedEffect(Unit) {
        delay(120)
        targetProgress = 0.68f
        delay(280)
        targetProgress = 1f
        delay(360)
        onComplete()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(GamePalette.DeepNavy)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        BrandEmblem(tileSize = 36)
        Spacer(modifier = Modifier.height(22.dp))
        Text(
            text = "BLOCK BLAST",
            color = GamePalette.TextPrimary,
            fontSize = 30.sp,
            fontWeight = FontWeight.ExtraBold
        )
        Text(
            text = "MASTER",
            color = GamePalette.AccentAmber,
            fontSize = 30.sp,
            fontWeight = FontWeight.ExtraBold
        )
        Spacer(modifier = Modifier.height(26.dp))
        Box(
            modifier = Modifier
                .width(210.dp)
                .height(8.dp)
                .clip(RoundedCornerShape(99.dp))
                .background(Color(0xFF1E293B))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(progress)
                    .height(8.dp)
                    .clip(RoundedCornerShape(99.dp))
                    .background(GamePalette.AccentAmber)
            )
        }
        Spacer(modifier = Modifier.height(14.dp))
        TextButton(onClick = onComplete) {
            Text(
                text = "Tap to continue",
                color = GamePalette.TextMuted,
                fontSize = 13.sp
            )
        }
    }
}

@Composable
fun MainMenu(
    highScore: Int,
    hasSavedSession: Boolean,
    savedScore: Int,
    soundEnabled: Boolean,
    musicEnabled: Boolean,
    onStartNewGame: () -> Unit,
    onResumeSavedGame: () -> Unit,
    onToggleSound: () -> Unit,
    onToggleMusic: () -> Unit
) {
    val formatter = NumberFormat.getIntegerInstance()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(GamePalette.DeepNavy)
            .padding(horizontal = 20.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        BrandEmblem(tileSize = 32)
        Spacer(modifier = Modifier.height(18.dp))

        Text(
            text = "BLOCK BLAST",
            color = GamePalette.TextPrimary,
            fontSize = 34.sp,
            fontWeight = FontWeight.ExtraBold,
            textAlign = TextAlign.Center
        )
        Text(
            text = "MASTER",
            color = GamePalette.AccentAmber,
            fontSize = 34.sp,
            fontWeight = FontWeight.ExtraBold,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = "Drag blocks onto the 8x8 board, clear lines, and build up to 8x combos.",
            color = GamePalette.TextMuted,
            fontSize = 14.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 12.dp)
        )

        Spacer(modifier = Modifier.height(18.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.EmojiEvents,
                contentDescription = null,
                tint = GamePalette.AccentAmber,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = "Highest Score",
                color = GamePalette.TextMuted,
                fontSize = 14.sp
            )
            Text(
                text = formatter.format(highScore),
                color = GamePalette.AccentAmber,
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(GamePalette.CardNavy)
                .border(1.dp, GamePalette.CellBorder, RoundedCornerShape(24.dp))
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (hasSavedSession) {
                Button(
                    onClick = onResumeSavedGame,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GamePalette.AccentAmber,
                        contentColor = GamePalette.DeepNavy
                    )
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Resume Game (${formatter.format(savedScore)})",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }

            Button(
                onClick = onStartNewGame,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (hasSavedSession) GamePalette.AccentEmerald else GamePalette.AccentAmber,
                    contentColor = GamePalette.DeepNavy
                )
            ) {
                Icon(
                    imageVector = if (hasSavedSession) Icons.Rounded.Refresh else Icons.Rounded.PlayArrow,
                    contentDescription = null
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (hasSavedSession) "New Game" else "Start Game",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AudioToggleTile(
                    label = if (soundEnabled) "Sound On" else "Sound Off",
                    active = soundEnabled,
                    icon = if (soundEnabled) Icons.Rounded.VolumeUp else Icons.Rounded.VolumeOff,
                    activeTint = GamePalette.AccentCyan,
                    onClick = onToggleSound,
                    modifier = Modifier.weight(1f)
                )
                AudioToggleTile(
                    label = if (musicEnabled) "Music On" else "Music Off",
                    active = musicEnabled,
                    icon = if (musicEnabled) Icons.Rounded.MusicNote else Icons.Rounded.MusicOff,
                    activeTint = GamePalette.AccentAmber,
                    onClick = onToggleMusic,
                    modifier = Modifier.weight(1f)
                )
            }

            HorizontalDivider(color = GamePalette.CellBorder, modifier = Modifier.padding(top = 4.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("1 / 2 / 3 / 4 Lines", color = GamePalette.TextMuted, fontSize = 12.sp)
                Text("10 / 40 / 90 / 160 pts", color = GamePalette.TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Consecutive Clears", color = GamePalette.TextMuted, fontSize = 12.sp)
                Text("Up to 8x Combo Bonus", color = GamePalette.AccentAmber, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
fun PauseModal(
    score: Int,
    highScore: Int,
    soundEnabled: Boolean,
    musicEnabled: Boolean,
    onResume: () -> Unit,
    onRestart: () -> Unit,
    onMainMenu: () -> Unit,
    onToggleSound: () -> Unit,
    onToggleMusic: () -> Unit
) {
    val formatter = NumberFormat.getIntegerInstance()

    Dialog(onDismissRequest = onResume) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(GamePalette.CardNavy)
                .border(1.dp, GamePalette.SlateBorder, RoundedCornerShape(24.dp))
                .padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "BLOCK BLAST MASTER",
                color = GamePalette.TextMuted,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Game Paused",
                color = GamePalette.TextPrimary,
                fontSize = 24.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Score ${formatter.format(score)}  ·  Best ${formatter.format(highScore)}",
                color = GamePalette.TextMuted,
                fontSize = 13.sp
            )

            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AudioToggleTile(
                    label = if (soundEnabled) "SFX On" else "SFX Off",
                    active = soundEnabled,
                    icon = if (soundEnabled) Icons.Rounded.VolumeUp else Icons.Rounded.VolumeOff,
                    activeTint = GamePalette.AccentCyan,
                    onClick = onToggleSound,
                    modifier = Modifier.weight(1f)
                )
                AudioToggleTile(
                    label = if (musicEnabled) "Music On" else "Music Off",
                    active = musicEnabled,
                    icon = if (musicEnabled) Icons.Rounded.MusicNote else Icons.Rounded.MusicOff,
                    activeTint = GamePalette.AccentAmber,
                    onClick = onToggleMusic,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(18.dp))
            Button(
                onClick = onResume,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = GamePalette.AccentAmber,
                    contentColor = GamePalette.DeepNavy
                )
            ) {
                Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Resume Game", fontWeight = FontWeight.ExtraBold)
            }

            Spacer(modifier = Modifier.height(10.dp))
            Button(
                onClick = onRestart,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF1E293B),
                    contentColor = GamePalette.TextPrimary
                )
            ) {
                Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("New Game", fontWeight = FontWeight.SemiBold)
            }

            Spacer(modifier = Modifier.height(6.dp))
            TextButton(
                onClick = onMainMenu,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
            ) {
                Icon(Icons.Rounded.Home, contentDescription = null, tint = GamePalette.TextMuted, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Main Menu", color = GamePalette.TextMuted, fontWeight = FontWeight.Medium)
            }
        }
    }
}

@Composable
fun GameOverModal(
    score: Int,
    highScore: Int,
    isNewBest: Boolean,
    linesClearedTotal: Int,
    bestCombo: Int,
    onPlayAgain: () -> Unit,
    onMainMenu: () -> Unit
) {
    val formatter = NumberFormat.getIntegerInstance()

    Dialog(onDismissRequest = {}) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(GamePalette.CardNavy)
                .border(1.dp, GamePalette.SlateBorder, RoundedCornerShape(24.dp))
                .padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFF1E293B))
                    .border(1.dp, GamePalette.SlateBorder, RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.EmojiEvents,
                    contentDescription = null,
                    tint = GamePalette.AccentAmber,
                    modifier = Modifier.size(28.dp)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "BLOCK BLAST MASTER",
                color = GamePalette.TextMuted,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "No Moves Left",
                color = GamePalette.TextPrimary,
                fontSize = 26.sp,
                fontWeight = FontWeight.ExtraBold
            )
            if (isNewBest) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "New High Score!",
                    color = GamePalette.AccentAmber,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(GamePalette.DeepNavy)
                    .border(1.dp, GamePalette.CellBorder, RoundedCornerShape(16.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Final Score", color = GamePalette.TextMuted, fontSize = 14.sp)
                    Text(
                        text = formatter.format(score),
                        color = GamePalette.TextPrimary,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
                HorizontalDivider(color = GamePalette.CellBorder)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Highest Score", color = GamePalette.TextMuted, fontSize = 14.sp)
                    Text(
                        text = formatter.format(highScore),
                        color = GamePalette.AccentAmber,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "$linesClearedTotal lines cleared  ·  Best combo ${if (bestCombo > 1) "${min(bestCombo, 8)}x" else "1x"}",
                color = GamePalette.TextMuted,
                fontSize = 12.sp
            )

            Spacer(modifier = Modifier.height(18.dp))
            Button(
                onClick = onPlayAgain,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = GamePalette.AccentEmerald,
                    contentColor = GamePalette.DeepNavy
                )
            ) {
                Icon(Icons.Rounded.Refresh, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Play Again", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
            }

            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = onMainMenu,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF1E293B),
                    contentColor = GamePalette.TextPrimary
                )
            ) {
                Icon(Icons.Rounded.Home, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Main Menu", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun BrandEmblem(tileSize: Int) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(18.dp))
            .background(GamePalette.CardNavy)
            .border(1.dp, GamePalette.SlateBorder, RoundedCornerShape(18.dp))
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            Box(modifier = Modifier.size(tileSize.dp)) { BlockTile(color = BlockColor.CORAL) }
            Box(modifier = Modifier.size(tileSize.dp)) { BlockTile(color = BlockColor.AMBER) }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            Box(modifier = Modifier.size(tileSize.dp)) { BlockTile(color = BlockColor.CYAN) }
            Box(modifier = Modifier.size(tileSize.dp)) { BlockTile(color = BlockColor.EMERALD) }
        }
    }
}

@Composable
private fun AudioToggleTile(
    label: String,
    active: Boolean,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    activeTint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .height(44.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(GamePalette.DeepNavy)
            .border(1.dp, GamePalette.CellBorder, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (active) activeTint else GamePalette.TextMuted,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            color = GamePalette.TextPrimary,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

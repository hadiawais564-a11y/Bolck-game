package com.blockblastmaster.game.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import com.blockblastmaster.game.engine.BlockColor

@Composable
fun BlockTile(
    color: BlockColor,
    modifier: Modifier = Modifier,
    isGhost: Boolean = false,
    isClearing: Boolean = false,
    isJustPlaced: Boolean = false,
    isWillClearHighlight: Boolean = false
) {
    val scale = remember { Animatable(1f) }
    val alpha = remember { Animatable(1f) }

    LaunchedEffect(isJustPlaced) {
        if (isJustPlaced) {
            scale.snapTo(0.84f)
            scale.animateTo(
                targetValue = 1.07f,
                animationSpec = tween(durationMillis = 110, easing = FastOutSlowInEasing)
            )
            scale.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 90, easing = FastOutSlowInEasing)
            )
        }
    }

    LaunchedEffect(isClearing) {
        if (isClearing) {
            scale.snapTo(1f)
            alpha.snapTo(1f)
            scale.animateTo(
                targetValue = 1.12f,
                animationSpec = tween(durationMillis = 100)
            )
            scale.animateTo(
                targetValue = 0.25f,
                animationSpec = tween(durationMillis = 140)
            )
        } else {
            scale.snapTo(1f)
            alpha.snapTo(1f)
        }
    }

    LaunchedEffect(isClearing) {
        if (isClearing) {
            alpha.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = 230)
            )
        }
    }

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .graphicsLayer {
                scaleX = scale.value
                scaleY = scale.value
                this.alpha = alpha.value
            }
    ) {
        val corner = CornerRadius(size.minDimension * 0.18f, size.minDimension * 0.18f)

        if (isGhost) {
            drawRoundRect(
                color = color.ghostFill,
                cornerRadius = corner
            )
            drawRoundRect(
                color = color.ghostBorder,
                cornerRadius = corner,
                style = Stroke(width = size.minDimension * 0.08f)
            )
            return@Canvas
        }

        // Bottom/right bevel shadow base
        drawRoundRect(
            color = color.shadow,
            cornerRadius = corner
        )

        // Main jewel face inset slightly from bottom-right for 3D depth
        val inset = size.minDimension * 0.07f
        drawRoundRect(
            color = if (isWillClearHighlight) color.highlight else color.fill,
            topLeft = Offset(0f, 0f),
            size = Size(size.width - inset * 0.6f, size.height - inset),
            cornerRadius = corner
        )

        // Top specular gloss strip
        drawRoundRect(
            color = color.highlight.copy(alpha = 0.52f),
            topLeft = Offset(size.width * 0.12f, size.height * 0.09f),
            size = Size(size.width * 0.72f, size.height * 0.17f),
            cornerRadius = CornerRadius(size.minDimension * 0.09f, size.minDimension * 0.09f)
        )

        // Subtle inner facet
        drawRoundRect(
            color = Color.White.copy(alpha = 0.10f),
            topLeft = Offset(size.width * 0.24f, size.height * 0.28f),
            size = Size(size.width * 0.48f, size.height * 0.44f),
            cornerRadius = CornerRadius(size.minDimension * 0.08f, size.minDimension * 0.08f)
        )
    }
}

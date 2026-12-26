package com.justgivemetherecipe.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.justgivemetherecipe.app.ui.theme.SatinStyle
import com.justgivemetherecipe.app.ui.theme.SkinColors
import com.justgivemetherecipe.app.ui.theme.StagePattern
import com.justgivemetherecipe.app.ui.theme.ThemeSkin

private val RingColor = Color(0x800A0F1A)

/** Raised satin surface: dark ring, drop shadow, sheen and edge. [pressed] flattens it. */
fun Modifier.satin(style: SatinStyle, corner: Dp = 9.dp, pressed: Boolean = false): Modifier {
    val shape = RoundedCornerShape(corner)
    return this
        .drawBehind {
            fun outline(spread: Float, dy: Float, color: Color) = drawRoundRect(
                color = color,
                topLeft = Offset(-spread, dy - spread),
                size = Size(size.width + spread * 2, size.height + spread * 2),
                cornerRadius = CornerRadius(corner.toPx() + spread)
            )
            // Stacked outlines stand in for a blurred shadow, which API 26 and 27 cannot draw in hardware.
            if (!pressed) {
                outline(2.dp.toPx(), 4.dp.toPx(), Color(0x26000000))
                outline(1.dp.toPx(), 4.dp.toPx(), Color(0x33000000))
                outline(0f, 3.dp.toPx(), Color(0x40000000))
            }
            outline(2.dp.toPx(), 0f, RingColor)
        }
        .clip(shape)
        .background(Brush.verticalGradient(listOf(style.top, style.bottom)))
        .drawBehind {
            val line = 1.dp.toPx()
            val inset = Size(size.width, line)
            drawRect(if (pressed) Color(0x44000000) else Color(0xA0FFFFFF), Offset(0f, line), inset)
            drawRect(Color(0x33000000), Offset(0f, size.height - line * 2), inset)
        }
        .border(1.dp, style.edge, shape)
}

@Composable
fun SatinButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: SatinStyle = SatinStyle.CREAM,
    corner: Dp = 9.dp,
    enabled: Boolean = true,
    flatWhenDisabled: Boolean = true,
    contentPadding: PaddingValues = PaddingValues(horizontal = 12.dp),
    horizontalArrangement: Arrangement.Horizontal = Arrangement.Center,
    content: @Composable RowScope.() -> Unit
) {
    val interactions = remember { MutableInteractionSource() }
    val pressed by interactions.collectIsPressedAsState()
    val focused by interactions.collectIsFocusedAsState()
    val shape = RoundedCornerShape(corner)
    val flat = !enabled && flatWhenDisabled
    val surface = if (flat) {
        Modifier
            .clip(shape)
            .background(SkinColors.DisabledFill)
            .border(1.dp, SkinColors.DisabledEdge, shape)
    } else {
        Modifier.satin(style, corner, pressed)
    }

    Row(
        modifier = modifier
            .graphicsLayer { translationY = if (pressed) 2.dp.toPx() else 0f }
            .drawBehind {
                if (focused) {
                    val gap = 5.dp.toPx()
                    drawRoundRect(
                        color = SkinColors.FocusRing,
                        topLeft = Offset(-gap, -gap),
                        size = Size(size.width + gap * 2, size.height + gap * 2),
                        cornerRadius = CornerRadius(corner.toPx() + gap)
                    )
                }
            }
            .then(surface)
            .clickable(
                interactionSource = interactions,
                indication = null,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick
            )
            .padding(contentPadding),
        horizontalArrangement = horizontalArrangement,
        verticalAlignment = Alignment.CenterVertically
    ) {
        CompositionLocalProvider(
            LocalContentColor provides if (flat) SkinColors.DisabledText else style.content
        ) { content() }
    }
}

/** The counter behind the recipe card: a photo, a drawn pattern, or both. */
@Composable
fun StageBackground(
    skin: ThemeSkin,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(modifier = modifier.clipToBounds()) {
        if (skin.backgroundRes != null) {
            Image(
                painter = painterResource(skin.backgroundRes),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
        if (skin.pattern != StagePattern.NONE) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val gingham = skin.pattern == StagePattern.GINGHAM_CHECK
                val color = if (gingham) SkinColors.GinghamCheck else SkinColors.LemonStripe
                val band = if (gingham) 32.dp.toPx() else 46.dp.toPx()
                if (gingham) drawRect(SkinColors.GinghamBase)
                var x = 0f
                while (x < size.width) {
                    drawRect(color, Offset(x, 0f), Size(band, size.height))
                    x += band * 2
                }
                var y = 0f
                while (gingham && y < size.height) {
                    drawRect(color, Offset(0f, y), Size(size.width, band))
                    y += band * 2
                }
            }
        }
        content()
    }
}

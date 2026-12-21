package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Circular metallic crystal ORBX coin:
 * Tactical crimson red outer rim + radiant electric blue fusion core.
 */
@Composable
fun OrbxCoinIcon(
    modifier: Modifier = Modifier,
    size: Dp = 26.dp,
) {
    Canvas(modifier = modifier.size(size)) {
        val cx = this.size.width / 2f
        val cy = this.size.height / 2f
        val r = minOf(this.size.width, this.size.height) / 2f

        // Soft outer glow
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0x66EF4444), Color(0x00EF4444)),
                center = Offset(cx, cy),
                radius = r * 1.15f,
            ),
            radius = r,
            center = Offset(cx, cy),
        )

        // Tactical crimson outer rim
        drawCircle(
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFFFF4D4D), Color(0xFFB91C1C), Color(0xFF7F1D1D)),
                start = Offset(0f, 0f),
                end = Offset(this.size.width, this.size.height),
            ),
            radius = r * 0.94f,
            center = Offset(cx, cy),
        )

        // Metallic inner bevel ring
        drawCircle(
            color = Color(0xFF0F172A),
            radius = r * 0.72f,
            center = Offset(cx, cy),
        )
        drawCircle(
            color = Color(0xFFFCA5A5).copy(alpha = 0.65f),
            radius = r * 0.76f,
            center = Offset(cx, cy),
            style = Stroke(width = r * 0.08f),
        )

        // 4 tactical notches on crimson rim
        for (i in 0 until 4) {
            val a = i * (Math.PI / 2.0)
            val x1 = cx + kotlin.math.cos(a).toFloat() * r * 0.76f
            val y1 = cy + kotlin.math.sin(a).toFloat() * r * 0.76f
            val x2 = cx + kotlin.math.cos(a).toFloat() * r * 0.96f
            val y2 = cy + kotlin.math.sin(a).toFloat() * r * 0.96f
            drawLine(
                color = Color(0xFF38BDF8),
                start = Offset(x1, y1),
                end = Offset(x2, y2),
                strokeWidth = r * 0.12f,
            )
        }

        // Radiant electric blue fusion core
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFE0F2FE), Color(0xFF38BDF8), Color(0xFF0284C7), Color(0xFF0C4A6E)),
                center = Offset(cx - r * 0.12f, cy - r * 0.12f),
                radius = r * 0.66f,
            ),
            radius = r * 0.60f,
            center = Offset(cx, cy),
        )

        // Crystal diamond facet in the center
        val d = r * 0.34f
        val diamond = Path().apply {
            moveTo(cx, cy - d)
            lineTo(cx + d * 0.78f, cy)
            lineTo(cx, cy + d)
            lineTo(cx - d * 0.78f, cy)
            close()
        }
        drawPath(
            path = diamond,
            color = Color(0xFFFFFFFF).copy(alpha = 0.85f),
        )
        drawPath(
            path = diamond,
            color = Color(0xFF0284C7),
            style = Stroke(width = r * 0.05f),
        )
    }
}

@Composable
fun OrbxBadgePill(
    balance: Int,
    modifier: Modifier = Modifier,
    label: String? = null,
    onClick: (() -> Unit)? = null,
) {
    val clickableMod = if (onClick != null) {
        Modifier
            .heightIn(min = 48.dp)
            .clickable(onClick = onClick)
    } else {
        Modifier
    }
    Row(
        modifier = modifier
            .testTag("orbx_badge_pill")
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.horizontalGradient(
                    listOf(Color(0xE62A0A14), Color(0xE6082F49)),
                ),
            )
            .border(
                width = 1.5.dp,
                brush = Brush.horizontalGradient(listOf(Color(0xFFEF4444), Color(0xFF38BDF8))),
                shape = RoundedCornerShape(24.dp),
            )
            .then(clickableMod)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        OrbxCoinIcon(size = 24.dp)
        Text(
            text = if (label != null) "$balance $label" else "$balance ORBX",
            color = Color(0xFFE0F2FE),
            fontSize = 13.sp,
            fontWeight = FontWeight.Black,
        )
    }
}

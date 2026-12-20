package com.example.ui.components

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.model.BackAccessory
import com.example.ui.theme.KaosElectricCyan
import com.example.ui.theme.KaosGold
import com.example.ui.theme.KaosGoldBright
import kotlin.math.cos
import kotlin.math.sin

/**
 * Draws a live animated back accessory (flowing cloth cape, pulsing energy wings,
 * fluttering war banner, or jetpack flames) behind a character so movement & wind
 * ALWAYS look fluid and alive instead of frozen.
 */
fun DrawScope.drawAnimatedBackAccessory(
    accessory: BackAccessory,
    anchorX: Float,
    anchorY: Float,
    scale: Float,
    facingDirX: Float, // -1 left .. +1 right (cape trails opposite!)
    speedFraction: Float, // 0 idle .. 1 sprinting
    worldTime: Float,
    phaseOffset: Float,
    primaryColor: Color,
    isGolden: Boolean,
    alpha: Float = 1f,
) {
    val capeCol = if (isGolden) KaosGoldBright else primaryColor
    val trimCol = if (isGolden) Color.White else KaosGoldBright
    val trailSign = if (facingDirX >= 0f) -1f else 1f
    val wind = 0.6f + speedFraction * 1.4f
    val t = worldTime * (4.2f + speedFraction * 6.5f) + phaseOffset

    when (accessory) {
        BackAccessory.ROYAL_CAPE -> {
            // Multi-segment billowing cloth cape with golden border trim!
            val topW = 24f * scale
            val length = (52f + speedFraction * 26f) * scale
            val driftX = trailSign * (18f + speedFraction * 34f) * scale
            val wave1 = sin(t) * (7f + speedFraction * 9f) * scale
            val wave2 = sin(t - 1.3f) * (12f + speedFraction * 14f) * scale

            val path = Path().apply {
                moveTo(anchorX - topW * 0.48f, anchorY - 8f * scale)
                quadraticTo(
                    anchorX + driftX * 0.45f - topW * 0.55f,
                    anchorY + length * 0.45f + wave1 * 0.4f,
                    anchorX + driftX - topW * 0.85f + wave2,
                    anchorY + length + wave1,
                )
                quadraticTo(
                    anchorX + driftX * 1.05f + wave1 * 0.5f,
                    anchorY + length + 10f * scale + wave2 * 0.7f,
                    anchorX + driftX + topW * 0.85f + wave2,
                    anchorY + length - 4f * scale + wave1 * 0.8f,
                )
                quadraticTo(
                    anchorX + driftX * 0.45f + topW * 0.55f,
                    anchorY + length * 0.45f - wave1 * 0.3f,
                    anchorX + topW * 0.48f,
                    anchorY - 8f * scale,
                )
                close()
            }
            drawPath(
                path = path,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        capeCol.copy(alpha = 0.96f * alpha),
                        capeCol.copy(alpha = 0.72f * alpha),
                        trimCol.copy(alpha = 0.88f * alpha),
                    ),
                    startY = anchorY - 8f * scale,
                    endY = anchorY + length + 10f * scale,
                ),
            )
            drawPath(
                path = path,
                color = trimCol.copy(alpha = 0.82f * alpha),
                style = Stroke(width = 2.4f * scale),
            )
            // Inner silk fold sheen so cloth ripples visually!
            drawLine(
                color = Color.White.copy(alpha = 0.32f * alpha),
                start = Offset(anchorX, anchorY),
                end = Offset(anchorX + driftX * 0.92f + wave2 * 0.7f, anchorY + length * 0.9f + wave1 * 0.5f),
                strokeWidth = 3f * scale,
                cap = StrokeCap.Round,
            )
        }

        BackAccessory.ENERGY_WINGS -> {
            // Pair of pulsing holographic energy wings that flap with movement!
            val flap = sin(t * 1.15f) * (10f + speedFraction * 12f) * scale
            val span = (48f + speedFraction * 14f) * scale
            listOf(-1f, 1f).forEach { side ->
                val wingPath = Path().apply {
                    moveTo(anchorX + side * 6f * scale, anchorY - 2f * scale)
                    quadraticTo(
                        anchorX + side * span * 0.65f,
                        anchorY - 30f * scale - flap,
                        anchorX + side * span,
                        anchorY - 12f * scale - flap * 1.2f,
                    )
                    quadraticTo(
                        anchorX + side * span * 0.72f,
                        anchorY + 12f * scale - flap * 0.4f,
                        anchorX + side * span * 0.38f,
                        anchorY + 22f * scale,
                    )
                    close()
                }
                drawPath(
                    path = wingPath,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.8f * alpha),
                            capeCol.copy(alpha = 0.78f * alpha),
                            KaosElectricCyan.copy(alpha = 0.35f * alpha),
                        ),
                        start = Offset(anchorX, anchorY - 20f * scale),
                        end = Offset(anchorX + side * span, anchorY + 20f * scale),
                    ),
                )
                drawPath(
                    path = wingPath,
                    color = Color.White.copy(alpha = 0.85f * alpha),
                    style = Stroke(width = 2f * scale),
                )
            }
        }

        BackAccessory.WAR_BANNER -> {
            // Vertical pole + animated fluttering ribbon pennant!
            val poleBaseX = anchorX + trailSign * 14f * scale
            val poleTopY = anchorY - 46f * scale
            drawLine(
                color = KaosGold.copy(alpha = alpha),
                start = Offset(poleBaseX, anchorY + 12f * scale),
                end = Offset(poleBaseX, poleTopY),
                strokeWidth = 3.6f * scale,
                cap = StrokeCap.Round,
            )
            drawCircle(
                color = KaosGoldBright.copy(alpha = alpha),
                radius = 5f * scale,
                center = Offset(poleBaseX, poleTopY),
            )
            val flagLen = (36f + speedFraction * 18f) * scale
            val w1 = sin(t * 1.3f) * (6f + wind * 4f) * scale
            val w2 = cos(t * 1.3f) * (8f + wind * 4f) * scale
            val flag = Path().apply {
                moveTo(poleBaseX, poleTopY + 3f * scale)
                quadraticTo(
                    poleBaseX + trailSign * flagLen * 0.5f,
                    poleTopY + 2f * scale + w1,
                    poleBaseX + trailSign * flagLen,
                    poleTopY + 12f * scale + w2,
                )
                lineTo(poleBaseX + trailSign * flagLen * 0.78f, poleTopY + 19f * scale + w2 * 0.6f)
                lineTo(poleBaseX + trailSign * flagLen, poleTopY + 27f * scale + w2)
                quadraticTo(
                    poleBaseX + trailSign * flagLen * 0.5f,
                    poleTopY + 26f * scale + w1,
                    poleBaseX,
                    poleTopY + 26f * scale,
                )
                close()
            }
            drawPath(flag, capeCol.copy(alpha = 0.94f * alpha))
            drawPath(flag, trimCol.copy(alpha = 0.9f * alpha), style = Stroke(width = 1.8f * scale))
        }

        BackAccessory.JET_THRUSTERS -> {
            // Dual sleek backpack thrusters with flickering live plasma flames!
            val packW = 28f * scale
            val packH = 26f * scale
            drawRoundRect(
                color = Color(0xFF1E293B).copy(alpha = alpha),
                topLeft = Offset(anchorX - packW / 2f, anchorY - packH * 0.45f),
                size = Size(packW, packH),
                cornerRadius = CornerRadius(6f * scale, 6f * scale),
            )
            drawRoundRect(
                color = KaosElectricCyan.copy(alpha = 0.85f * alpha),
                topLeft = Offset(anchorX - packW / 2f, anchorY - packH * 0.45f),
                size = Size(packW, packH),
                cornerRadius = CornerRadius(6f * scale, 6f * scale),
                style = Stroke(width = 1.8f * scale),
            )
            val flicker = 0.75f + 0.35f * sin(t * 2.8f)
            val flameH = (16f + speedFraction * 28f) * scale * flicker
            listOf(-8f, 8f).forEach { dx ->
                val fx = anchorX + dx * scale
                val fy = anchorY + packH * 0.5f
                val flame = Path().apply {
                    moveTo(fx - 5f * scale, fy)
                    lineTo(fx + trailSign * speedFraction * 10f * scale, fy + flameH)
                    lineTo(fx + 5f * scale, fy)
                    close()
                }
                drawPath(flame, Color(0xFF38BDF8).copy(alpha = 0.85f * alpha))
                drawCircle(Color.White.copy(alpha = 0.9f * alpha), 3.6f * scale, Offset(fx, fy + 2f * scale))
            }
        }
    }
}

package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Construction
import androidx.compose.material.icons.rounded.FlightLand
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.ContrailStyle
import com.example.model.GliderStyle
import com.example.model.PickaxeStyle
import com.example.ui.theme.KaosElectricCyan
import com.example.ui.theme.KaosGold
import com.example.ui.theme.KaosGoldBright
import com.example.ui.theme.KaosNavy
import com.example.ui.theme.KaosNavyDeep
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Draws a distinct animated Pickaxe / Stone Breaker (مكسر أحجار) visual.
 */
fun DrawScope.drawPickaxeVisual(
    style: PickaxeStyle,
    pivot: Offset,
    sizePx: Float,
    swingAngleDeg: Float = 0f,
    worldTime: Float = 0f,
) {
    val handleLen = sizePx * 0.92f
    val headW = sizePx * 0.72f
    val headH = sizePx * 0.28f

    rotate(degrees = swingAngleDeg, pivot = pivot) {
        val handleTop = Offset(pivot.x, pivot.y - handleLen)
        // Grip / Shaft
        drawLine(
            color = when (style) {
                PickaxeStyle.DEFAULT_STEEL -> Color(0xFF78350F)
                PickaxeStyle.CANDY_STAR -> Color(0xFFE0F2FE)
                PickaxeStyle.GALAXY_SCYTHE -> Color(0xFF1E1B4B)
                PickaxeStyle.GOLDEN_BLADE -> Color(0xFF92400E)
            },
            start = pivot,
            end = handleTop,
            strokeWidth = sizePx * 0.105f,
            cap = StrokeCap.Round,
        )
        // Striped candy grip accent
        if (style == PickaxeStyle.CANDY_STAR) {
            for (i in 1..4) {
                val t = i * 0.18f
                val y = pivot.y - handleLen * t
                drawLine(
                    color = Color(0xFFF472B6),
                    start = Offset(pivot.x - sizePx * 0.055f, y),
                    end = Offset(pivot.x + sizePx * 0.055f, y - sizePx * 0.05f),
                    strokeWidth = sizePx * 0.04f,
                    cap = StrokeCap.Round,
                )
            }
        } else {
            // Grip wrap near bottom
            drawLine(
                color = style.accentColor.copy(alpha = 0.75f),
                start = Offset(pivot.x, pivot.y - handleLen * 0.05f),
                end = Offset(pivot.x, pivot.y - handleLen * 0.28f),
                strokeWidth = sizePx * 0.125f,
                cap = StrokeCap.Round,
            )
        }

        // Distinct Pickaxe Head per style
        when (style) {
            PickaxeStyle.DEFAULT_STEEL -> {
                val blade = Path().apply {
                    moveTo(handleTop.x - headW * 0.52f, handleTop.y + headH * 0.55f)
                    quadraticTo(handleTop.x, handleTop.y - headH * 0.95f, handleTop.x + headW * 0.56f, handleTop.y + headH * 0.55f)
                    lineTo(handleTop.x + headW * 0.22f, handleTop.y + headH * 0.18f)
                    lineTo(handleTop.x - headW * 0.22f, handleTop.y + headH * 0.18f)
                    close()
                }
                drawPath(
                    path = blade,
                    brush = Brush.verticalGradient(listOf(Color(0xFFE2E8F0), Color(0xFF64748B))),
                )
                drawPath(blade, Color(0xFF1E293B), style = Stroke(width = sizePx * 0.032f, join = StrokeJoin.Round))
                drawCircle(style.accentColor, sizePx * 0.075f, handleTop)
            }

            PickaxeStyle.CANDY_STAR -> {
                // Rounded playful candy mallet with glowing stars
                drawRoundRect(
                    brush = Brush.horizontalGradient(listOf(Color(0xFFF472B6), Color(0xFF38BDF8), Color(0xFFF472B6))),
                    topLeft = Offset(handleTop.x - headW * 0.44f, handleTop.y - headH * 0.55f),
                    size = Size(headW * 0.88f, headH * 1.15f),
                    cornerRadius = CornerRadius(headH * 0.5f, headH * 0.5f),
                )
                drawRoundRect(
                    color = Color.White,
                    topLeft = Offset(handleTop.x - headW * 0.44f, handleTop.y - headH * 0.55f),
                    size = Size(headW * 0.88f, headH * 1.15f),
                    cornerRadius = CornerRadius(headH * 0.5f, headH * 0.5f),
                    style = Stroke(width = sizePx * 0.035f),
                )
                // Glowing star badge on head
                drawStarShape(handleTop, sizePx * 0.16f, Color(0xFFFDE047))
                drawStarShape(Offset(handleTop.x - headW * 0.30f, handleTop.y), sizePx * 0.075f, Color.White)
                drawStarShape(Offset(handleTop.x + headW * 0.30f, handleTop.y), sizePx * 0.075f, Color.White)
            }

            PickaxeStyle.GALAXY_SCYTHE -> {
                // Sweeping glowing cosmic crescent blade
                val pulse = 0.78f + 0.22f * sin(worldTime * 6f)
                val scythe = Path().apply {
                    moveTo(handleTop.x - headW * 0.20f, handleTop.y - headH * 0.22f)
                    quadraticTo(handleTop.x + headW * 0.42f, handleTop.y - headH * 1.05f, handleTop.x + headW * 0.72f, handleTop.y + headH * 0.92f)
                    quadraticTo(handleTop.x + headW * 0.28f, handleTop.y - headH * 0.05f, handleTop.x - headW * 0.20f, handleTop.y + headH * 0.22f)
                    close()
                }
                drawPath(
                    path = scythe,
                    brush = Brush.linearGradient(listOf(Color(0xFFA855F7), Color(0xFF22D3EE), Color(0xFF6366F1))),
                )
                drawPath(scythe, Color(0xFF22D3EE).copy(alpha = pulse), style = Stroke(width = sizePx * 0.036f, join = StrokeJoin.Round))
                drawCircle(Color(0xFFE0F2FE), sizePx * 0.085f, handleTop)
                drawCircle(Color(0xFFA855F7).copy(alpha = 0.4f * pulse), sizePx * 0.18f, handleTop)
                drawStarShape(Offset(handleTop.x + headW * 0.22f, handleTop.y - headH * 0.12f), sizePx * 0.06f, Color.White)
            }

            PickaxeStyle.GOLDEN_BLADE -> {
                // Royal twin-winged golden pickaxe
                val crownBlade = Path().apply {
                    moveTo(handleTop.x - headW * 0.56f, handleTop.y + headH * 0.65f)
                    lineTo(handleTop.x - headW * 0.34f, handleTop.y - headH * 0.52f)
                    lineTo(handleTop.x, handleTop.y - headH * 0.95f)
                    lineTo(handleTop.x + headW * 0.34f, handleTop.y - headH * 0.52f)
                    lineTo(handleTop.x + headW * 0.56f, handleTop.y + headH * 0.65f)
                    lineTo(handleTop.x + headW * 0.20f, handleTop.y + headH * 0.10f)
                    lineTo(handleTop.x, handleTop.y + headH * 0.36f)
                    lineTo(handleTop.x - headW * 0.20f, handleTop.y + headH * 0.10f)
                    close()
                }
                drawPath(
                    path = crownBlade,
                    brush = Brush.verticalGradient(listOf(Color(0xFFFEF08A), Color(0xFFFACC15), Color(0xFFB45309))),
                )
                drawPath(crownBlade, Color.White.copy(alpha = 0.9f), style = Stroke(width = sizePx * 0.032f, join = StrokeJoin.Round))
                drawCircle(Color(0xFF38BDF8), sizePx * 0.075f, handleTop)
                drawCircle(Color.White, sizePx * 0.032f, Offset(handleTop.x - sizePx * 0.02f, handleTop.y - sizePx * 0.02f))
            }
        }
    }
}

/**
 * Draws a distinct animated Glider / Parachute canopy (مظلة) for skydiving and Locker previews.
 */
fun DrawScope.drawGliderCanopy(
    style: GliderStyle,
    cx: Float,
    topY: Float,
    width: Float,
    height: Float,
    worldTime: Float = 0f,
) {
    val hw = width * 0.5f
    val shimmer = 0.78f + 0.22f * sin(worldTime * 5.5f)
    when (style) {
        GliderStyle.CLASSIC_BLUE -> {
            val canopy = Path().apply {
                moveTo(cx - hw, topY + height * 0.78f)
                quadraticTo(cx, topY - height * 0.28f, cx + hw, topY + height * 0.78f)
                quadraticTo(cx, topY + height * 0.45f, cx - hw, topY + height * 0.78f)
                close()
            }
            drawPath(
                path = canopy,
                brush = Brush.verticalGradient(listOf(Color(0xFFE0F2FE), Color(0xFF0EA5E9), Color(0xFF0369A1))),
            )
            // Classic ribs
            for (i in -2..2) {
                val xOff = i * hw * 0.34f
                drawLine(
                    color = Color.White.copy(alpha = 0.65f),
                    start = Offset(cx + xOff * 0.45f, topY + height * 0.16f),
                    end = Offset(cx + xOff, topY + height * 0.66f),
                    strokeWidth = (width * 0.018f).coerceAtLeast(1.8f),
                )
            }
            drawPath(canopy, Color.White, style = Stroke(width = (width * 0.024f).coerceAtLeast(2f), join = StrokeJoin.Round))
        }

        GliderStyle.DRAGON_FIRE -> {
            // Swept jagged flame dragon wings
            val wing = Path().apply {
                moveTo(cx, topY + height * 0.08f)
                lineTo(cx - hw * 0.55f, topY + height * 0.02f)
                lineTo(cx - hw, topY + height * 0.68f)
                lineTo(cx - hw * 0.62f, topY + height * 0.52f)
                lineTo(cx - hw * 0.32f, topY + height * 0.85f)
                lineTo(cx, topY + height * 0.55f)
                lineTo(cx + hw * 0.32f, topY + height * 0.85f)
                lineTo(cx + hw * 0.62f, topY + height * 0.52f)
                lineTo(cx + hw, topY + height * 0.68f)
                lineTo(cx + hw * 0.55f, topY + height * 0.02f)
                close()
            }
            drawPath(
                path = wing,
                brush = Brush.verticalGradient(listOf(Color(0xFFFDE047), Color(0xFFF97316), Color(0xFF991B1B))),
            )
            drawPath(wing, Color(0xFFFACC15).copy(alpha = shimmer), style = Stroke(width = (width * 0.025f).coerceAtLeast(2f), join = StrokeJoin.Round))
            // Glowing embers
            drawCircle(Color(0xFFFDE047).copy(alpha = shimmer), width * 0.045f, Offset(cx, topY + height * 0.34f))
        }

        GliderStyle.RAINBOW_CLOUD -> {
            val bands = listOf(Color(0xFFEF4444), Color(0xFFF59E0B), Color(0xFFFACC15), Color(0xFF22C55E), Color(0xFF38BDF8), Color(0xFFA855F7))
            bands.forEachIndexed { idx, col ->
                val inset = idx * height * 0.095f
                drawArc(
                    color = col,
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = false,
                    topLeft = Offset(cx - hw + inset, topY + inset * 0.7f),
                    size = Size((width - inset * 2f).coerceAtLeast(10f), (height * 1.1f - inset).coerceAtLeast(10f)),
                    style = Stroke(width = (height * 0.13f).coerceAtLeast(3f), cap = StrokeCap.Round),
                )
            }
            // Fluffy white cloud puffs at both tips
            drawCircle(Color.White, height * 0.22f, Offset(cx - hw * 0.85f, topY + height * 0.62f))
            drawCircle(Color.White, height * 0.18f, Offset(cx - hw * 0.68f, topY + height * 0.56f))
            drawCircle(Color.White, height * 0.22f, Offset(cx + hw * 0.85f, topY + height * 0.62f))
            drawCircle(Color.White, height * 0.18f, Offset(cx + hw * 0.68f, topY + height * 0.56f))
        }

        GliderStyle.CYBER_JET -> {
            // Angular stealth neon cyber glider with glowing thrusters
            val jet = Path().apply {
                moveTo(cx, topY)
                lineTo(cx + hw * 0.42f, topY + height * 0.24f)
                lineTo(cx + hw, topY + height * 0.65f)
                lineTo(cx + hw * 0.48f, topY + height * 0.78f)
                lineTo(cx, topY + height * 0.48f)
                lineTo(cx - hw * 0.48f, topY + height * 0.78f)
                lineTo(cx - hw, topY + height * 0.65f)
                lineTo(cx - hw * 0.42f, topY + height * 0.24f)
                close()
            }
            drawPath(
                path = jet,
                brush = Brush.verticalGradient(listOf(Color(0xFF1E293B), Color(0xFF0F172A))),
            )
            drawPath(jet, Color(0xFF22D3EE).copy(alpha = shimmer), style = Stroke(width = (width * 0.025f).coerceAtLeast(2f), join = StrokeJoin.Round))
            // Dual neon thruster cores
            drawCircle(Color(0xFFA855F7).copy(alpha = 0.85f), height * 0.13f, Offset(cx - hw * 0.34f, topY + height * 0.56f))
            drawCircle(Color(0xFF22D3EE), height * 0.075f, Offset(cx - hw * 0.34f, topY + height * 0.56f))
            drawCircle(Color(0xFFA855F7).copy(alpha = 0.85f), height * 0.13f, Offset(cx + hw * 0.34f, topY + height * 0.56f))
            drawCircle(Color(0xFF22D3EE), height * 0.075f, Offset(cx + hw * 0.34f, topY + height * 0.56f))
        }
    }
}

/**
 * Draws energetic hand-contrail streams (آثار اليدين أثناء الهبوط) shooting from BOTH hands!
 */
fun DrawScope.drawHandContrails(
    style: ContrailStyle,
    leftHand: Offset,
    rightHand: Offset,
    worldTime: Float,
    scale: Float = 1f,
) {
    val hands = listOf(leftHand to -1f, rightHand to 1f)
    hands.forEach { (hand, dirX) ->
        val trailLen = 110f * scale
        when (style) {
            ContrailStyle.LIGHTNING_TRAIL -> {
                val path = Path().apply {
                    moveTo(hand.x, hand.y)
                    for (step in 1..6) {
                        val t = step / 6f
                        val zig = sin(worldTime * 36f + step * 2.1f + dirX) * 14f * scale
                        lineTo(hand.x + dirX * t * trailLen * 0.32f + zig, hand.y - t * trailLen)
                    }
                }
                drawPath(path, Color(0xFF22D3EE).copy(alpha = 0.65f), style = Stroke(width = 10f * scale, cap = StrokeCap.Round))
                drawPath(path, Color.White, style = Stroke(width = 3.5f * scale, cap = StrokeCap.Round))
                drawCircle(Color(0xFF22D3EE).copy(alpha = 0.5f), 16f * scale, hand)
                drawCircle(Color.White, 6f * scale, hand)
            }

            ContrailStyle.FIRE_COMET -> {
                for (i in 0..5) {
                    val phase = ((worldTime * 5.2f + i * 0.18f) % 1f)
                    val cx = hand.x + dirX * phase * trailLen * 0.28f + sin(worldTime * 18f + i) * 6f * scale
                    val cy = hand.y - phase * trailLen
                    val r = (18f * (1f - phase * 0.65f)) * scale
                    val col = if (phase < 0.35f) Color(0xFFFDE047) else if (phase < 0.7f) Color(0xFFF97316) else Color(0xFFEF4444)
                    drawCircle(col.copy(alpha = (1f - phase) * 0.88f), r, Offset(cx, cy))
                }
                drawCircle(Color(0xFFFEF08A), 9f * scale, hand)
            }

            ContrailStyle.GALAXY_STARS -> {
                val glowPath = Path().apply {
                    moveTo(hand.x, hand.y)
                    quadraticTo(
                        hand.x + dirX * trailLen * 0.22f,
                        hand.y - trailLen * 0.55f,
                        hand.x + dirX * trailLen * 0.38f,
                        hand.y - trailLen,
                    )
                }
                drawPath(glowPath, Color(0xFFA855F7).copy(alpha = 0.48f), style = Stroke(width = 16f * scale, cap = StrokeCap.Round))
                drawPath(glowPath, Color(0xFF22D3EE).copy(alpha = 0.7f), style = Stroke(width = 5f * scale, cap = StrokeCap.Round))
                for (i in 0..4) {
                    val phase = ((worldTime * 2.8f + i * 0.2f) % 1f)
                    val sx = hand.x + dirX * phase * trailLen * 0.36f + cos(worldTime * 9f + i * 1.7f) * 14f * scale
                    val sy = hand.y - phase * trailLen
                    drawStarShape(Offset(sx, sy), (9f + (i % 2) * 3f) * scale * (1f - phase * 0.45f), if (i % 2 == 0) Color.White else Color(0xFFE0F2FE))
                }
            }

            ContrailStyle.RAINBOW_RIBBONS -> {
                val colors = listOf(Color(0xFFEF4444), Color(0xFFFACC15), Color(0xFF22C55E), Color(0xFF38BDF8), Color(0xFFEC4899))
                colors.forEachIndexed { idx, col ->
                    val offsetX = (idx - 2) * 5.2f * scale
                    val path = Path().apply {
                        moveTo(hand.x + offsetX, hand.y)
                        for (step in 1..6) {
                            val t = step / 6f
                            val wave = sin(worldTime * 16f - t * 6.5f + idx * 0.4f) * 11f * scale
                            lineTo(hand.x + offsetX + dirX * t * trailLen * 0.25f + wave, hand.y - t * trailLen)
                        }
                    }
                    drawPath(path, col.copy(alpha = 0.85f), style = Stroke(width = 4.6f * scale, cap = StrokeCap.Round))
                }
            }
        }
    }
}

private fun DrawScope.drawStarShape(center: Offset, radius: Float, color: Color) {
    val path = Path()
    for (i in 0 until 8) {
        val r = if (i % 2 == 0) radius else radius * 0.42f
        val a = i * (PI / 4.0) - PI / 2.0
        val x = center.x + (cos(a) * r).toFloat()
        val y = center.y + (sin(a) * r).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    drawPath(path, color)
}

@Composable
fun LockerModal(
    selectedPickaxe: PickaxeStyle,
    selectedGlider: GliderStyle,
    selectedContrail: ContrailStyle,
    onSelectPickaxe: (PickaxeStyle) -> Unit,
    onSelectGlider: (GliderStyle) -> Unit,
    onSelectContrail: (ContrailStyle) -> Unit,
    onDismiss: () -> Unit,
) {
    var activeTab by remember { mutableIntStateOf(0) }
    val infinite = rememberInfiniteTransition(label = "locker_preview")
    val animTime by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 6.28318f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "locker_time",
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xAA040B16))
                .padding(horizontal = 24.dp, vertical = 14.dp),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 780.dp)
                    .fillMaxHeight(0.95f)
                    .clip(RoundedCornerShape(22.dp))
                    .background(
                        Brush.verticalGradient(listOf(Color(0xFF0F2544), KaosNavyDeep))
                    )
                    .border(2.dp, KaosElectricCyan.copy(alpha = 0.7f), RoundedCornerShape(22.dp))
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(
                            text = "الخزانة — التخصيص والأشكال",
                            style = MaterialTheme.typography.titleLarge,
                            color = KaosGoldBright,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "اختر شكل مكسر الأحجار (البيكاكس)، المظلة، وآثار اليدين أثناء الهبوط من الطائرة",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.78f),
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(KaosNavy)
                            .border(1.dp, Color.White.copy(alpha = 0.3f), CircleShape)
                            .testTag("close_locker_button"),
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = "إغلاق", tint = Color.White)
                    }
                }

                // Category Tabs
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    LockerTabButton(
                        label = "مكسر الأحجار (بيكاكس)",
                        icon = Icons.Rounded.Construction,
                        selected = activeTab == 0,
                        accent = KaosGoldBright,
                        testTag = "locker_tab_pickaxe",
                        onClick = { activeTab = 0 },
                        modifier = Modifier.weight(1f),
                    )
                    LockerTabButton(
                        label = "المظلات (4 أشكال)",
                        icon = Icons.Rounded.FlightLand,
                        selected = activeTab == 1,
                        accent = KaosElectricCyan,
                        testTag = "locker_tab_glider",
                        onClick = { activeTab = 1 },
                        modifier = Modifier.weight(1f),
                    )
                    LockerTabButton(
                        label = "آثار اليدين (4 أشكال)",
                        icon = Icons.Rounded.AutoAwesome,
                        selected = activeTab == 2,
                        accent = Color(0xFFEC4899),
                        testTag = "locker_tab_contrail",
                        onClick = { activeTab = 2 },
                        modifier = Modifier.weight(1f),
                    )
                }

                // 4 Live Animated Preview Cards
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    when (activeTab) {
                        0 -> PickaxeStyle.entries.forEach { style ->
                            val isSelected = style == selectedPickaxe
                            LockerCosmeticCard(
                                title = style.labelAr,
                                desc = style.descAr,
                                accent = style.primaryColor,
                                selected = isSelected,
                                testTag = "pickaxe_style_${style.id}",
                                onClick = { onSelectPickaxe(style) },
                                modifier = Modifier.weight(1f),
                            ) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    val swing = sin(animTime * 2f) * 14f - 18f
                                    drawPickaxeVisual(
                                        style = style,
                                        pivot = Offset(size.width * 0.56f, size.height * 0.86f),
                                        sizePx = size.minDimension * 0.82f,
                                        swingAngleDeg = swing,
                                        worldTime = animTime,
                                    )
                                }
                            }
                        }

                        1 -> GliderStyle.entries.forEach { style ->
                            val isSelected = style == selectedGlider
                            LockerCosmeticCard(
                                title = style.labelAr,
                                desc = style.descAr,
                                accent = style.primaryColor,
                                selected = isSelected,
                                testTag = "glider_style_${style.id}",
                                onClick = { onSelectGlider(style) },
                                modifier = Modifier.weight(1f),
                            ) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    val bob = sin(animTime * 2f) * 5f
                                    drawGliderCanopy(
                                        style = style,
                                        cx = size.width * 0.5f,
                                        topY = size.height * 0.22f + bob,
                                        width = size.width * 0.82f,
                                        height = size.height * 0.55f,
                                        worldTime = animTime,
                                    )
                                }
                            }
                        }

                        else -> ContrailStyle.entries.forEach { style ->
                            val isSelected = style == selectedContrail
                            LockerCosmeticCard(
                                title = style.labelAr,
                                desc = style.descAr,
                                accent = style.primaryColor,
                                selected = isSelected,
                                testTag = "contrail_style_${style.id}",
                                onClick = { onSelectContrail(style) },
                                modifier = Modifier.weight(1f),
                            ) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    val lh = Offset(size.width * 0.28f, size.height * 0.84f)
                                    val rh = Offset(size.width * 0.72f, size.height * 0.84f)
                                    drawHandContrails(
                                        style = style,
                                        leftHand = lh,
                                        rightHand = rh,
                                        worldTime = animTime,
                                        scale = (size.minDimension / 140f).coerceIn(0.45f, 1.1f),
                                    )
                                    // Simple stylized skydiver silhouette between the hands
                                    drawCircle(Color(0xFF0F172A), size.minDimension * 0.10f, Offset(size.width * 0.5f, size.height * 0.78f))
                                    drawCircle(style.accentColor, size.minDimension * 0.10f, Offset(size.width * 0.5f, size.height * 0.78f), style = Stroke(2.2f))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LockerTabButton(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    accent: Color,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(if (selected) accent.copy(alpha = 0.22f) else KaosNavy.copy(alpha = 0.85f))
            .border(if (selected) 2.dp else 1.dp, if (selected) accent else Color(0x33FFFFFF), RoundedCornerShape(14.dp))
            .clickable { onClick() }
            .padding(horizontal = 10.dp)
            .testTag(testTag),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = label, tint = if (selected) accent else Color.White.copy(alpha = 0.7f), modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.size(6.dp))
        Text(
            text = label,
            color = if (selected) Color.White else Color.White.copy(alpha = 0.72f),
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun LockerCosmeticCard(
    title: String,
    desc: String,
    accent: Color,
    selected: Boolean,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    previewContent: @Composable () -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxHeight()
            .clip(RoundedCornerShape(18.dp))
            .background(
                Brush.verticalGradient(
                    listOf(
                        if (selected) accent.copy(alpha = 0.25f) else Color(0xFF0A192F),
                        KaosNavyDeep,
                    )
                )
            )
            .border(
                width = if (selected) 2.5.dp else 1.dp,
                color = if (selected) accent else Color(0x33FFFFFF),
                shape = RoundedCornerShape(18.dp),
            )
            .clickable { onClick() }
            .padding(10.dp)
            .testTag(testTag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(14.dp))
                .background(Color(0x55040B16)),
        ) {
            previewContent()
            if (selected) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = "مجهز",
                    tint = accent,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                        .size(22.dp),
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = title,
            color = if (selected) accent else Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = desc,
            color = Color.White.copy(alpha = 0.72f),
            fontSize = 10.sp,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            lineHeight = 13.sp,
        )
    }
}

package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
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
import com.example.model.WeaponType
import com.example.ui.theme.KaosElectricCyan
import com.example.ui.theme.KaosGoldBright
import kotlin.math.sin

fun WeaponType.isLegendaryGlowingWeapon(): Boolean =
    this == WeaponType.FAST_SMG ||
        this == WeaponType.ELECTRIC_AR ||
        this == WeaponType.CLOSE_SHOTGUN ||
        this == WeaponType.LEGENDARY_MINIGUN ||
        this == WeaponType.LASER_BOW ||
        this == WeaponType.PLASMA_CANNON

@Composable
fun LegendaryWeaponIcon(
    type: WeaponType,
    modifier: Modifier = Modifier,
    glowPhase: Float = 0f,
) {
    Canvas(modifier = modifier) {
        val cx = size.width * 0.5f
        val cy = size.height * 0.5f
        val scale = size.minDimension / 96f
        when (type) {
            WeaponType.FAST_SMG -> drawFastSmgVector(cx, cy, scale, glowPhase)
            WeaponType.ELECTRIC_AR -> drawElectricArVector(cx, cy, scale, glowPhase)
            WeaponType.CLOSE_SHOTGUN -> drawCloseShotgunVector(cx, cy, scale, glowPhase)
            WeaponType.LEGENDARY_MINIGUN -> drawMinigunVector(cx, cy, scale, glowPhase)
            WeaponType.LASER_BOW -> drawLaserBowVector(cx, cy, scale, glowPhase)
            WeaponType.PLASMA_CANNON -> drawPlasmaCannonVector(cx, cy, scale, glowPhase)
            else -> Unit
        }
    }
}

fun DrawScope.drawCustomWeaponVector(
    type: WeaponType,
    cx: Float,
    cy: Float,
    scale: Float,
    worldTime: Float = 0f,
    rotationDeg: Float = 0f,
) {
    when (type) {
        WeaponType.FAST_SMG -> drawFastSmgVector(cx, cy, scale, worldTime, rotationDeg)
        WeaponType.ELECTRIC_AR -> drawElectricArVector(cx, cy, scale, worldTime, rotationDeg)
        WeaponType.CLOSE_SHOTGUN -> drawCloseShotgunVector(cx, cy, scale, worldTime, rotationDeg)
        WeaponType.LEGENDARY_MINIGUN -> drawMinigunVector(cx, cy, scale, worldTime, rotationDeg)
        WeaponType.LASER_BOW -> drawLaserBowVector(cx, cy, scale, worldTime, rotationDeg)
        WeaponType.PLASMA_CANNON -> drawPlasmaCannonVector(cx, cy, scale, worldTime, rotationDeg)
        else -> Unit
    }
}

/**
 * Sleek high-RPM tactical SMG with cyan energy trims and extended magazine.
 */
fun DrawScope.drawFastSmgVector(
    cx: Float,
    cy: Float,
    scale: Float,
    worldTime: Float = 0f,
    rotationDeg: Float = -8f,
) {
    val pulse = 0.85f + 0.15f * sin(worldTime * 14f)
    rotate(degrees = rotationDeg, pivot = Offset(cx, cy)) {
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(KaosElectricCyan.copy(alpha = 0.38f * pulse), Color.Transparent),
                center = Offset(cx + 8f * scale, cy),
                radius = 44f * scale,
            ),
            radius = 44f * scale,
            center = Offset(cx + 8f * scale, cy),
        )
        // Folding wire stock
        drawLine(Color(0xFF64748B), Offset(cx - 42f * scale, cy - 6f * scale), Offset(cx - 20f * scale, cy - 8f * scale), 4.5f * scale, cap = StrokeCap.Round)
        drawLine(Color(0xFF475569), Offset(cx - 42f * scale, cy - 6f * scale), Offset(cx - 42f * scale, cy + 5f * scale), 5.5f * scale, cap = StrokeCap.Round)
        // Extended curved mag
        val mag = Path().apply {
            moveTo(cx + 4f * scale, cy + 4f * scale)
            lineTo(cx + 12f * scale, cy + 4f * scale)
            lineTo(cx + 17f * scale, cy + 28f * scale)
            lineTo(cx + 7f * scale, cy + 28f * scale)
            close()
        }
        drawPath(mag, Color(0xFF1E293B))
        drawPath(mag, KaosElectricCyan.copy(alpha = 0.85f), style = Stroke(width = 1.6f * scale))
        // Pistol grip
        drawRoundRect(Color(0xFF0F172A), Offset(cx - 18f * scale, cy + 4f * scale), Size(10f * scale, 18f * scale), CornerRadius(3f * scale, 3f * scale))
        // Compact upper receiver
        drawRoundRect(Color(0xFF0F172A), Offset(cx - 24f * scale, cy - 13f * scale), Size(46f * scale, 19f * scale), CornerRadius(4f * scale, 4f * scale))
        drawRoundRect(KaosElectricCyan, Offset(cx - 24f * scale, cy - 13f * scale), Size(46f * scale, 19f * scale), CornerRadius(4f * scale, 4f * scale), style = Stroke(width = 1.8f * scale))
        // Neon cooling vent strip
        drawLine(KaosElectricCyan, Offset(cx - 14f * scale, cy - 4f * scale), Offset(cx + 16f * scale, cy - 4f * scale), 2.8f * scale, cap = StrokeCap.Round)
        // Micro red-dot sight
        drawRoundRect(Color(0xFF334155), Offset(cx - 8f * scale, cy - 21f * scale), Size(14f * scale, 8f * scale), CornerRadius(2f * scale, 2f * scale))
        drawCircle(Color(0xFF22D3EE), 2.8f * scale, Offset(cx - 1f * scale, cy - 17f * scale))
        // Suppressor / muzzle barrel
        drawRoundRect(Color(0xFF334155), Offset(cx + 21f * scale, cy - 8f * scale), Size(22f * scale, 9f * scale), CornerRadius(3f * scale, 3f * scale))
        drawCircle(Color.White.copy(alpha = 0.85f * pulse), 3.6f * scale, Offset(cx + 43f * scale, cy - 3.5f * scale))
    }
}

/**
 * High-voltage Assault Rifle with glowing lightning rail coils and holographic optic.
 */
fun DrawScope.drawElectricArVector(
    cx: Float,
    cy: Float,
    scale: Float,
    worldTime: Float = 0f,
    rotationDeg: Float = -6f,
) {
    val pulse = 0.8f + 0.2f * sin(worldTime * 16f)
    rotate(degrees = rotationDeg, pivot = Offset(cx, cy)) {
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0x8838BDF8), Color(0x440EA5E9), Color.Transparent),
                center = Offset(cx + 10f * scale, cy),
                radius = 50f * scale,
            ),
            radius = 50f * scale,
            center = Offset(cx + 10f * scale, cy),
        )
        // Tactical stock
        val stock = Path().apply {
            moveTo(cx - 46f * scale, cy - 12f * scale)
            lineTo(cx - 24f * scale, cy - 10f * scale)
            lineTo(cx - 24f * scale, cy + 4f * scale)
            lineTo(cx - 46f * scale, cy + 9f * scale)
            close()
        }
        drawPath(stock, Color(0xFF1E293B))
        drawPath(stock, Color(0xFF38BDF8), style = Stroke(width = 1.6f * scale))
        // Grip & angled mag
        drawRoundRect(Color(0xFF0F172A), Offset(cx - 20f * scale, cy + 4f * scale), Size(10f * scale, 18f * scale), CornerRadius(3f * scale, 3f * scale))
        val mag = Path().apply {
            moveTo(cx - 2f * scale, cy + 5f * scale)
            lineTo(cx + 9f * scale, cy + 5f * scale)
            lineTo(cx + 14f * scale, cy + 25f * scale)
            lineTo(cx + 2f * scale, cy + 25f * scale)
            close()
        }
        drawPath(mag, Color(0xFF0C4A6E))
        drawPath(mag, KaosElectricCyan, style = Stroke(width = 1.6f * scale))
        // Main body
        drawRoundRect(Color(0xFF0F172A), Offset(cx - 25f * scale, cy - 13f * scale), Size(54f * scale, 19f * scale), CornerRadius(4f * scale, 4f * scale))
        drawRoundRect(Color(0xFF38BDF8), Offset(cx - 25f * scale, cy - 13f * scale), Size(54f * scale, 19f * scale), CornerRadius(4f * scale, 4f * scale), style = Stroke(width = 2.0f * scale))
        // Holo optic
        drawRoundRect(Color(0xFF1E293B), Offset(cx - 10f * scale, cy - 23f * scale), Size(18f * scale, 10f * scale), CornerRadius(2.5f * scale, 2.5f * scale))
        drawCircle(KaosElectricCyan, 3.2f * scale, Offset(cx - 1f * scale, cy - 18f * scale))
        // Electric accelerator barrel & glowing coils
        drawRoundRect(Color(0xFF334155), Offset(cx + 28f * scale, cy - 8.5f * scale), Size(20f * scale, 10f * scale), CornerRadius(2f * scale, 2f * scale))
        for (i in 0..2) {
            val rx = cx + (12f + i * 10f) * scale
            drawLine(KaosElectricCyan, Offset(rx, cy - 13f * scale), Offset(rx, cy + 5f * scale), 3.0f * scale, cap = StrokeCap.Round)
        }
        // Crackling lightning arc across barrel
        val bolt = Path().apply {
            val jit = sin(worldTime * 32f) * 3f * scale
            moveTo(cx + 6f * scale, cy - 3.5f * scale)
            lineTo(cx + 20f * scale, cy - 8f * scale + jit)
            lineTo(cx + 34f * scale, cy + 1f * scale - jit)
            lineTo(cx + 48f * scale, cy - 3.5f * scale)
        }
        drawPath(bolt, Color.White.copy(alpha = 0.92f * pulse), style = Stroke(width = 2.2f * scale, cap = StrokeCap.Round))
    }
}

/**
 * Heavy Close-Range Combat Shotgun with wide perforated barrel & amber buckshot glow.
 */
fun DrawScope.drawCloseShotgunVector(
    cx: Float,
    cy: Float,
    scale: Float,
    worldTime: Float = 0f,
    rotationDeg: Float = -5f,
) {
    val pulse = 0.85f + 0.15f * sin(worldTime * 10f)
    rotate(degrees = rotationDeg, pivot = Offset(cx, cy)) {
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0x66F97316), Color(0x22FBBF24), Color.Transparent),
                center = Offset(cx + 12f * scale, cy),
                radius = 46f * scale,
            ),
            radius = 46f * scale,
            center = Offset(cx + 12f * scale, cy),
        )
        // Heavy wooden/amber stock
        val stock = Path().apply {
            moveTo(cx - 46f * scale, cy - 8f * scale)
            lineTo(cx - 20f * scale, cy - 9f * scale)
            lineTo(cx - 18f * scale, cy + 8f * scale)
            lineTo(cx - 46f * scale, cy + 16f * scale)
            close()
        }
        drawPath(stock, Color(0xFF78350F))
        drawPath(stock, Color(0xFFF59E0B), style = Stroke(width = 1.8f * scale))
        // Chunky receiver
        drawRoundRect(Color(0xFF1F2937), Offset(cx - 22f * scale, cy - 13f * scale), Size(38f * scale, 21f * scale), CornerRadius(4f * scale, 4f * scale))
        drawRoundRect(Color(0xFFF97316), Offset(cx - 22f * scale, cy - 13f * scale), Size(38f * scale, 21f * scale), CornerRadius(4f * scale, 4f * scale), style = Stroke(width = 1.8f * scale))
        // Wide twin barrel & pump tube
        drawRoundRect(Color(0xFF334155), Offset(cx + 15f * scale, cy - 11f * scale), Size(32f * scale, 10f * scale), CornerRadius(2f * scale, 2f * scale))
        drawRoundRect(Color(0xFF475569), Offset(cx + 15f * scale, cy - 1f * scale), Size(28f * scale, 7f * scale), CornerRadius(2f * scale, 2f * scale))
        // Ribbed pump foregrip
        drawRoundRect(Color(0xFFB45309), Offset(cx + 18f * scale, cy + 1f * scale), Size(18f * scale, 10f * scale), CornerRadius(3f * scale, 3f * scale))
        for (i in 0..3) {
            val gx = cx + (21f + i * 4f) * scale
            drawLine(Color(0xFFFDE68A), Offset(gx, cy + 2f * scale), Offset(gx, cy + 10f * scale), 1.4f * scale)
        }
        // Fiery shell glint & muzzle bore
        drawRoundRect(Color(0xFFEF4444), Offset(cx - 6f * scale, cy - 7f * scale), Size(9f * scale, 6f * scale), CornerRadius(1.5f * scale, 1.5f * scale))
        drawCircle(Color(0xFFFBBF24).copy(alpha = 0.85f * pulse), 5.0f * scale, Offset(cx + 47f * scale, cy - 6f * scale))
        drawCircle(Color.White, 2.2f * scale, Offset(cx + 47f * scale, cy - 6f * scale))
    }
}

/**
 * Massive Legendary 6-barrel Rotary Minigun with glowing golden-cyan cooling rings & ammo drum!
 */
fun DrawScope.drawMinigunVector(
    cx: Float,
    cy: Float,
    scale: Float,
    worldTime: Float = 0f,
    rotationDeg: Float = -4f,
) {
    val pulse = 0.82f + 0.18f * sin(worldTime * 15f)
    val spinOffset = sin(worldTime * 30f) * 2.2f * scale
    rotate(degrees = rotationDeg, pivot = Offset(cx, cy)) {
        // Epic golden-cyan aura
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(KaosGoldBright.copy(alpha = 0.55f * pulse), KaosElectricCyan.copy(alpha = 0.35f), Color.Transparent),
                center = Offset(cx + 8f * scale, cy),
                radius = 54f * scale,
            ),
            radius = 54f * scale,
            center = Offset(cx + 8f * scale, cy),
        )
        // Heavy Ammo Drum underneath
        drawRoundRect(Color(0xFF1E293B), Offset(cx - 26f * scale, cy + 7f * scale), Size(30f * scale, 22f * scale), CornerRadius(8f * scale, 8f * scale))
        drawRoundRect(KaosGoldBright, Offset(cx - 26f * scale, cy + 7f * scale), Size(30f * scale, 22f * scale), CornerRadius(8f * scale, 8f * scale), style = Stroke(width = 2.0f * scale))
        // Golden bullet belt feeding upward
        for (b in 0..2) {
            drawCircle(KaosGoldBright, 3.0f * scale, Offset(cx - (16f - b * 6f) * scale, cy + 16f * scale))
        }
        // Top carry handle
        drawLine(Color(0xFF334155), Offset(cx - 28f * scale, cy - 15f * scale), Offset(cx + 2f * scale, cy - 15f * scale), 5.0f * scale, cap = StrokeCap.Round)
        drawLine(KaosGoldBright, Offset(cx - 28f * scale, cy - 15f * scale), Offset(cx - 28f * scale, cy - 5f * scale), 4.0f * scale, cap = StrokeCap.Round)
        drawLine(KaosGoldBright, Offset(cx + 2f * scale, cy - 15f * scale), Offset(cx + 2f * scale, cy - 5f * scale), 4.0f * scale, cap = StrokeCap.Round)
        // Massive armored turbine chassis
        drawRoundRect(Color(0xFF0F172A), Offset(cx - 42f * scale, cy - 11f * scale), Size(48f * scale, 22f * scale), CornerRadius(6f * scale, 6f * scale))
        drawRoundRect(KaosGoldBright, Offset(cx - 42f * scale, cy - 11f * scale), Size(48f * scale, 22f * scale), CornerRadius(6f * scale, 6f * scale), style = Stroke(width = 2.2f * scale))
        drawCircle(KaosElectricCyan, 6.5f * scale * pulse, Offset(cx - 18f * scale, cy))
        drawCircle(Color.White, 2.8f * scale, Offset(cx - 18f * scale, cy))
        // Rotary multi-barrel cluster (4 visible horizontal barrels shifting rapidly!)
        for (i in -2..2) {
            val by = cy + i * 4.5f * scale + (if (i % 2 == 0) spinOffset * 0.4f else -spinOffset * 0.4f)
            drawRoundRect(
                color = if (i % 2 == 0) Color(0xFF475569) else Color(0xFF334155),
                topLeft = Offset(cx + 6f * scale, by - 1.8f * scale),
                size = Size(42f * scale, 3.6f * scale),
                cornerRadius = CornerRadius(1.5f * scale, 1.5f * scale),
            )
        }
        // Golden stabilizer rings clamping the rotary barrels
        for (rx in listOf(18f, 34f, 45f)) {
            drawRoundRect(KaosGoldBright, Offset(cx + rx * scale, cy - 11.5f * scale), Size(4.2f * scale, 23f * scale), CornerRadius(2f * scale, 2f * scale))
        }
        // Hot blazing muzzle tip
        drawCircle(KaosGoldBright.copy(alpha = 0.85f * pulse), 7.5f * scale, Offset(cx + 49f * scale, cy))
        drawCircle(Color.White, 3.2f * scale, Offset(cx + 49f * scale, cy))
    }
}

fun DrawScope.drawLaserBowVector(
    cx: Float,
    cy: Float,
    scale: Float,
    worldTime: Float = 0f,
    rotationDeg: Float = -20f,
) {
    val pulse = 0.82f + 0.18f * sin(worldTime * 11f)
    rotate(degrees = rotationDeg, pivot = Offset(cx, cy)) {
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0x5538BDF8), Color(0x33FBBF24), Color.Transparent),
                center = Offset(cx + 4f * scale, cy),
                radius = 44f * scale,
            ),
            radius = 44f * scale,
            center = Offset(cx + 4f * scale, cy),
        )
        drawLine(KaosElectricCyan.copy(alpha = 0.9f), Offset(cx - 10f * scale, cy - 34f * scale), Offset(cx - 22f * scale, cy), 2.2f * scale, cap = StrokeCap.Round)
        drawLine(KaosElectricCyan.copy(alpha = 0.9f), Offset(cx - 22f * scale, cy), Offset(cx - 10f * scale, cy + 34f * scale), 2.2f * scale, cap = StrokeCap.Round)
        val limbPath = Path().apply {
            moveTo(cx - 10f * scale, cy - 34f * scale)
            quadraticTo(cx + 22f * scale, cy - 22f * scale, cx + 10f * scale, cy)
            quadraticTo(cx + 22f * scale, cy + 22f * scale, cx - 10f * scale, cy + 34f * scale)
        }
        drawPath(limbPath, Color(0xFF0F172A), style = Stroke(width = 8.5f * scale, cap = StrokeCap.Round, join = StrokeJoin.Round))
        drawPath(limbPath, KaosGoldBright, style = Stroke(width = 3.2f * scale, cap = StrokeCap.Round, join = StrokeJoin.Round))
        drawLine(KaosElectricCyan.copy(alpha = 0.65f * pulse), Offset(cx - 22f * scale, cy), Offset(cx + 40f * scale, cy), 6.5f * scale, cap = StrokeCap.Round)
        drawLine(Color.White, Offset(cx - 20f * scale, cy), Offset(cx + 38f * scale, cy), 2.4f * scale, cap = StrokeCap.Round)
        val arrowTip = Path().apply {
            moveTo(cx + 46f * scale, cy)
            lineTo(cx + 32f * scale, cy - 7f * scale)
            lineTo(cx + 32f * scale, cy + 7f * scale)
            close()
        }
        drawPath(arrowTip, KaosElectricCyan)
        drawCircle(Color.White, 3.2f * scale, Offset(cx + 36f * scale, cy))
    }
}

fun DrawScope.drawPlasmaCannonVector(
    cx: Float,
    cy: Float,
    scale: Float,
    worldTime: Float = 0f,
    rotationDeg: Float = -6f,
) {
    val pulse = 0.8f + 0.2f * sin(worldTime * 10f)
    rotate(degrees = rotationDeg, pivot = Offset(cx, cy)) {
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0x99A855F7), KaosElectricCyan.copy(alpha = 0.45f * pulse), Color.Transparent),
                center = Offset(cx + 12f * scale, cy),
                radius = 48f * scale,
            ),
            radius = 48f * scale,
            center = Offset(cx + 12f * scale, cy),
        )
        drawRoundRect(Color(0xFF1E1B4B), Offset(cx - 38f * scale, cy - 16f * scale), Size(50f * scale, 26f * scale), CornerRadius(7f * scale, 7f * scale))
        drawRoundRect(Color(0xFFA855F7), Offset(cx - 38f * scale, cy - 16f * scale), Size(50f * scale, 26f * scale), CornerRadius(7f * scale, 7f * scale), style = Stroke(width = 2.2f * scale))
        drawRoundRect(Color(0xFF0F172A), Offset(cx - 24f * scale, cy + 8f * scale), Size(12f * scale, 18f * scale), CornerRadius(3f * scale, 3f * scale))
        drawCircle(Color(0xFF7C3AED), 10f * scale, Offset(cx - 6f * scale, cy - 3f * scale))
        drawCircle(KaosElectricCyan, 6.2f * scale * pulse, Offset(cx - 6f * scale, cy - 3f * scale))
        drawCircle(Color.White, 3.0f * scale, Offset(cx - 6f * scale, cy - 3f * scale))
        drawRoundRect(Color(0xFF334155), Offset(cx + 10f * scale, cy - 14f * scale), Size(32f * scale, 7f * scale), CornerRadius(3f * scale, 3f * scale))
        drawRoundRect(Color(0xFF334155), Offset(cx + 10f * scale, cy + 1f * scale), Size(32f * scale, 7f * scale), CornerRadius(3f * scale, 3f * scale))
        drawCircle(Color(0xFFC084FC).copy(alpha = 0.85f * pulse), 9.5f * scale, Offset(cx + 38f * scale, cy - 3f * scale))
        drawCircle(KaosElectricCyan, 5.5f * scale, Offset(cx + 38f * scale, cy - 3f * scale))
        drawCircle(Color.White, 2.8f * scale, Offset(cx + 38f * scale, cy - 3f * scale))
    }
}

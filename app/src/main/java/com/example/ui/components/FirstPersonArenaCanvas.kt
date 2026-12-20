package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.example.R
import com.example.engine.GameEngine
import com.example.model.Combatant
import com.example.model.EntityKind
import com.example.model.MapZone
import com.example.model.WallRect
import com.example.model.WeaponType
import com.example.ui.theme.KaosDangerRed
import com.example.ui.theme.KaosElectricCyan
import com.example.ui.theme.KaosGold
import com.example.ui.theme.KaosGoldBright
import com.example.ui.theme.KaosShieldBlue
import com.example.ui.theme.KaosTigerYellow
import com.example.ui.weaponDrawableRes
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.tan
import kotlin.random.Random

private const val FPV_RAY_COUNT = 88
private const val FPV_FOV = 1.08f // ~62 degrees horizontal FOV (ideal for mobile landscape)
private const val FPV_MAX_DIST = 1900f
private const val FPV_WALL_HEIGHT = 175f

private data class FpvSprites(
    val chestClosed: ImageBitmap,
    val chestOpened: ImageBitmap,
    val hammerBlue: ImageBitmap,
    val hammerBlack: ImageBitmap,
    val hammerFused: ImageBitmap,
    val botsRed: List<ImageBitmap>,
    val bossTiger: ImageBitmap,
    val weapons: Map<Int, ImageBitmap>,
)

private data class FpvBillboard(
    val perpDist: Float,
    val screenX: Float,
    val drawHeight: Float,
    val drawWidth: Float,
    val footY: Float,
    val sprite: ImageBitmap? = null,
    val combatant: Combatant? = null,
    val label: String? = null,
    val glowColor: Color? = null,
    val isProjectile: Boolean = false,
    val isBench: Boolean = false,
    val isChest: Boolean = false,
)

@Composable
fun FirstPersonArenaCanvas(
    engine: GameEngine,
    frameTick: Long,
    onLookDelta: (Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val sprites = remember(context) {
        val r = context.resources
        val weaponBitmaps = mutableMapOf<Int, ImageBitmap>()
        WeaponType.entries.forEach { wt ->
            weaponDrawableRes(wt)?.let { resId ->
                weaponBitmaps.getOrPut(resId) { ImageBitmap.imageResource(r, resId) }
            }
        }
        FpvSprites(
            chestClosed = ImageBitmap.imageResource(r, R.drawable.sprite_chest_closed),
            chestOpened = ImageBitmap.imageResource(r, R.drawable.sprite_chest_opened),
            hammerBlue = ImageBitmap.imageResource(r, R.drawable.sprite_hammer_blue),
            hammerBlack = ImageBitmap.imageResource(r, R.drawable.sprite_hammer_black),
            hammerFused = ImageBitmap.imageResource(r, R.drawable.sprite_hammer_fused),
            botsRed = listOf(
                ImageBitmap.imageResource(r, R.drawable.sprite_bot_red_1),
                ImageBitmap.imageResource(r, R.drawable.sprite_bot_red_2),
                ImageBitmap.imageResource(r, R.drawable.sprite_bot_red_3),
            ),
            bossTiger = ImageBitmap.imageResource(r, R.drawable.sprite_boss_tiger),
            weapons = weaponBitmaps,
        )
    }

    val zBuffer = remember { FloatArray(FPV_RAY_COUNT) }
    val version = frameTick

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectHorizontalDragGestures { change, dragAmount ->
                    change.consume()
                    onLookDelta(dragAmount * 0.0046f)
                }
            },
    ) {
        if (version < 0L) return@Canvas
        val p = engine.player ?: return@Canvas
        val w = size.width
        val h = size.height
        if (w <= 1f || h <= 1f) return@Canvas
        val speed = hypot(p.vx, p.vy)
        val movingFrac = (speed / 280f).coerceIn(0f, 1.4f)
        val walkBob = if (movingFrac > 0.08f && p.jumpTimer <= 0f) {
            sin(engine.worldTime * (if (p.isCrouching) 9f else 13.5f)) * (if (p.isCrouching) 5f else 9f) * movingFrac.coerceAtMost(1f)
        } else 0f
        val shakeX = if (engine.screenShake > 0.2f) (Random.nextFloat() - 0.5f) * engine.screenShake * 1.1f else 0f
        val shakeY = if (engine.screenShake > 0.2f) (Random.nextFloat() - 0.5f) * engine.screenShake * 1.1f else 0f
        val crouchShift = if (p.isCrouching) h * 0.065f else 0f
        val jumpShift = -p.jumpHeight * h * 0.14f
        val horizonY = (h * 0.48f - crouchShift + jumpShift + walkBob + shakeY).coerceIn(h * 0.2f, h * 0.72f)

        val zone = engine.getZoneAt(p.x, p.y)
        val inStorm = hypot(p.x - engine.stormCenterX, p.y - engine.stormCenterY) > engine.stormRadius
        val xrayActive = p.xrayTimer > 0f

        val (skyTop, skyMid, groundNear, groundFar, fogCol) = zonePalette(zone, inStorm)

        // 1. Dynamic scrolling Sky & drifting clouds + Sun
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(skyTop, skyMid, fogCol),
                startY = 0f,
                endY = horizonY + 12f,
            ),
            size = Size(w, horizonY + 12f),
        )
        drawScrollingSky(p.angle, engine.worldTime, horizonY, inStorm)

        // 2. Perspective Ground Plane with scrolling depth bands (unmistakable movement feedback!)
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(fogCol, groundFar, groundNear),
                startY = horizonY,
                endY = h,
            ),
            topLeft = Offset(0f, horizonY),
            size = Size(w, h - horizonY),
        )
        drawPerspectiveFloorStripes(p.x, p.y, p.angle, horizonY, groundFar, groundNear)

        // 3. Analytical Raycasting Walls with directional shading, seams, distance fog & X-Ray mode!
        val colWidth = w / FPV_RAY_COUNT.toFloat() + 1.2f
        val focalDist = (w * 0.5f) / tan(FPV_FOV * 0.5f)
        val walls = engine.walls
        val halfFov = FPV_FOV * 0.5f

        for (i in 0 until FPV_RAY_COUNT) {
            val screenNorm = (i + 0.5f) / FPV_RAY_COUNT.toFloat() - 0.5f
            val rayOffset = atan2(screenNorm * 2f * tan(halfFov), 1f)
            val rayAngle = p.angle + rayOffset
            val rdx = cos(rayAngle)
            val rdy = sin(rayAngle)

            var closestT = FPV_MAX_DIST
            var hitSideNS = false
            var hitColor = Color(0xFF334155)
            var hitBorder = Color(0xFF94A3B8)
            var hitU = 0f

            // Test every arena wall rect
            for (wi in walls.indices) {
                val wall = walls[wi]
                val hit = rayIntersectRect(p.x, p.y, rdx, rdy, wall.left, wall.top, wall.right, wall.bottom, closestT)
                if (hit >= 0f && hit < closestT) {
                    closestT = hit
                    val hx = p.x + rdx * hit
                    val hy = p.y + rdy * hit
                    val distLR = min(abs(hx - wall.left), abs(hx - wall.right))
                    val distTB = min(abs(hy - wall.top), abs(hy - wall.bottom))
                    hitSideNS = distTB < distLR
                    hitU = if (hitSideNS) (hx - wall.left) else (hy - wall.top)
                    hitColor = wall.color
                    hitBorder = wall.borderColor
                }
            }

            // Outer island boundary wall so the arena feels enclosed
            val outerHit = rayIntersectBoundary(p.x, p.y, rdx, rdy, 120f, GameEngine.WORLD_SIZE - 120f, closestT)
            if (outerHit >= 0f && outerHit < closestT) {
                closestT = outerHit
                val hx = p.x + rdx * outerHit
                val hy = p.y + rdy * outerHit
                hitSideNS = min(abs(hy - 120f), abs(hy - (GameEngine.WORLD_SIZE - 120f))) <
                    min(abs(hx - 120f), abs(hx - (GameEngine.WORLD_SIZE - 120f)))
                hitU = if (hitSideNS) hx else hy
                hitColor = if (inStorm) Color(0xFF0E7490) else Color(0xFF1E3A5F)
                hitBorder = KaosElectricCyan
            }

            val perpDist = max(24f, closestT * cos(rayOffset))
            zBuffer[i] = perpDist

            if (closestT < FPV_MAX_DIST - 5f) {
                val sliceH = (FPV_WALL_HEIGHT * focalDist) / perpDist
                val topY = horizonY - sliceH * (if (p.isCrouching) 0.62f else 0.52f)
                val x = i * (w / FPV_RAY_COUNT.toFloat()) + shakeX
                val fogAmt = ((perpDist - 200f) / 1350f).coerceIn(0f, 0.85f)
                val shade = if (hitSideNS) 1.0f else 0.72f
                val seam = ((hitU % 80f) < 5f)
                val base = if (xrayActive) {
                    if (seam) KaosElectricCyan.copy(alpha = 0.72f) else KaosElectricCyan.copy(alpha = 0.18f)
                } else {
                    val lit = Color(
                        red = (hitColor.red * shade).coerceIn(0f, 1f),
                        green = (hitColor.green * shade).coerceIn(0f, 1f),
                        blue = (hitColor.blue * shade).coerceIn(0f, 1f),
                        alpha = 1f,
                    )
                    val trimmed = if (seam) lerp(lit, hitBorder, 0.35f) else lit
                    lerp(trimmed, fogCol, fogAmt)
                }
                drawRect(
                    color = base,
                    topLeft = Offset(x, topY),
                    size = Size(colWidth, sliceH),
                )
                // Top glowing cornice cap for crisp readability
                val capCol = if (xrayActive) KaosElectricCyan else lerp(hitBorder, fogCol, fogAmt * 0.75f)
                drawRect(
                    color = capCol,
                    topLeft = Offset(x, topY),
                    size = Size(colWidth, max(2f, sliceH * 0.055f)),
                )
            }
        }

        // 4. Collect & Depth-Sort 3D Billboard Sprites (back to front!)
        val billboards = mutableListOf<FpvBillboard>()
        val fwdX = cos(p.angle)
        val fwdY = sin(p.angle)
        val rightX = -fwdY
        val rightY = fwdX

        fun project(wx: Float, wy: Float, worldHeight: Float, widthRatio: Float): Triple<Float, Float, Float>? {
            val dx = wx - p.x
            val dy = wy - p.y
            val depth = dx * fwdX + dy * fwdY
            if (depth < 34f || depth > FPV_MAX_DIST) return null
            val side = dx * rightX + dy * rightY
            val sx = w * 0.5f + (side / depth) * focalDist + shakeX
            val drawH = (worldHeight * focalDist) / depth
            if (sx + drawH < -120f || sx - drawH > w + 120f) return null
            return Triple(depth, sx, drawH * widthRatio)
        }

        // Combatants (Bots + Black Tiger Boss)
        engine.combatants.forEach { c ->
            if (!c.alive || c.id == p.id) return@forEach
            val spr = when (c.kind) {
                EntityKind.TIGER_BOSS -> sprites.bossTiger
                EntityKind.BOT -> {
                    val idx = (c.id.hashCode() and 0x7fffffff) % sprites.botsRed.size
                    sprites.botsRed[idx]
                }
                EntityKind.PLAYER -> return@forEach
            }
            val worldH = if (c.kind == EntityKind.TIGER_BOSS) 168f else 118f
            val aspect = spr.width.toFloat() / spr.height.toFloat()
            val proj = project(c.x, c.y, worldH, aspect) ?: return@forEach
            val (depth, sx, drawW) = proj
            val drawH = drawW / aspect
            val footY = horizonY + (88f * focalDist) / depth - c.jumpHeight * drawH * 0.65f
            billboards += FpvBillboard(
                perpDist = depth,
                screenX = sx,
                drawHeight = drawH,
                drawWidth = drawW,
                footY = footY,
                sprite = spr,
                combatant = c,
                label = c.name,
            )
        }

        // Quiz Chests
        engine.chests.forEach { ch ->
            val spr = if (ch.opened) sprites.chestOpened else sprites.chestClosed
            val aspect = spr.width.toFloat() / spr.height.toFloat()
            val proj = project(ch.x, ch.y, if (ch.opened) 72f else 62f, aspect) ?: return@forEach
            val (depth, sx, drawW) = proj
            val drawH = drawW / aspect
            val footY = horizonY + (88f * focalDist) / depth
            billboards += FpvBillboard(
                perpDist = depth,
                screenX = sx,
                drawHeight = drawH,
                drawWidth = drawW,
                footY = footY,
                sprite = spr,
                glowColor = if (!ch.opened) KaosGoldBright else null,
                isChest = true,
            )
        }

        // Dropped Mythic Hammers
        engine.droppedHammers.forEach { hm ->
            if (!hm.available) return@forEach
            val spr = if (hm.isBlue) sprites.hammerBlue else sprites.hammerBlack
            val proj = project(hm.x, hm.y, 76f, 1f) ?: return@forEach
            val (depth, sx, drawW) = proj
            val bob = sin(engine.worldTime * 4f) * (drawW * 0.12f)
            val footY = horizonY + (74f * focalDist) / depth + bob
            billboards += FpvBillboard(
                perpDist = depth,
                screenX = sx,
                drawHeight = drawW,
                drawWidth = drawW,
                footY = footY,
                sprite = spr,
                glowColor = if (hm.isBlue) KaosElectricCyan else KaosTigerYellow,
            )
        }

        // Upgrade Benches
        engine.benches.forEach { b ->
            val proj = project(b.x, b.y, 58f, 1.25f) ?: return@forEach
            val (depth, sx, drawW) = proj
            val footY = horizonY + (88f * focalDist) / depth
            billboards += FpvBillboard(
                perpDist = depth,
                screenX = sx,
                drawHeight = drawW * 0.65f,
                drawWidth = drawW,
                footY = footY,
                glowColor = if (b.cooldownTimer <= 0f) KaosElectricCyan else Color.Gray,
                isBench = true,
            )
        }

        // Projectiles
        engine.projectiles.forEach { pr ->
            val proj = project(pr.x, pr.y, pr.radius * 3.8f, 1f) ?: return@forEach
            val (depth, sx, sz) = proj
            val centerY = horizonY + (20f * focalDist) / depth
            billboards += FpvBillboard(
                perpDist = depth,
                screenX = sx,
                drawHeight = sz,
                drawWidth = sz,
                footY = centerY,
                glowColor = pr.color,
                isProjectile = true,
            )
        }

        billboards.sortByDescending { it.perpDist }

        // Render each billboard respecting Z-buffer occlusion (except X-Ray enemy tracking!)
        billboards.forEach { bb ->
            val rayIdx = ((bb.screenX / w) * FPV_RAY_COUNT).toInt().coerceIn(0, FPV_RAY_COUNT - 1)
            val occluded = bb.perpDist > zBuffer[rayIdx] + 22f

            if (occluded) {
                if (xrayActive && bb.combatant != null) {
                    val topY = bb.footY - bb.drawHeight
                    drawRoundRect(
                        color = Color(0x44EF4444),
                        topLeft = Offset(bb.screenX - bb.drawWidth * 0.45f, topY),
                        size = Size(bb.drawWidth * 0.9f, bb.drawHeight),
                        cornerRadius = CornerRadius(10f, 10f),
                    )
                    drawRoundRect(
                        color = Color(0xFFFF3B30),
                        topLeft = Offset(bb.screenX - bb.drawWidth * 0.45f, topY),
                        size = Size(bb.drawWidth * 0.9f, bb.drawHeight),
                        cornerRadius = CornerRadius(10f, 10f),
                        style = Stroke(width = 3.5f),
                    )
                }
                return@forEach
            }

            if (bb.isProjectile && bb.glowColor != null) {
                val r = max(4f, bb.drawWidth * 0.45f)
                drawCircle(bb.glowColor.copy(alpha = 0.45f), r * 2.1f, Offset(bb.screenX, bb.footY))
                drawCircle(Color.White, r * 0.72f, Offset(bb.screenX, bb.footY))
                return@forEach
            }

            if (bb.isBench && bb.glowColor != null) {
                val topY = bb.footY - bb.drawHeight
                drawRoundRect(Color(0xCC0F172A), Offset(bb.screenX - bb.drawWidth / 2f, topY), Size(bb.drawWidth, bb.drawHeight), CornerRadius(8f, 8f))
                drawRoundRect(bb.glowColor, Offset(bb.screenX - bb.drawWidth / 2f, topY), Size(bb.drawWidth, bb.drawHeight), CornerRadius(8f, 8f), style = Stroke(width = 3f))
                drawCircle(KaosGoldBright, max(3f, bb.drawWidth * 0.14f), Offset(bb.screenX, topY + bb.drawHeight * 0.45f))
                return@forEach
            }

            val topY = bb.footY - bb.drawHeight
            bb.glowColor?.let { gc ->
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(gc.copy(alpha = 0.55f), Color.Transparent),
                        center = Offset(bb.screenX, bb.footY - bb.drawHeight * 0.45f),
                        radius = bb.drawHeight * 0.8f,
                    ),
                    radius = bb.drawHeight * 0.8f,
                    center = Offset(bb.screenX, bb.footY - bb.drawHeight * 0.45f),
                )
            }

            // Ground contact shadow
            drawOval(
                color = Color(0x55000000),
                topLeft = Offset(bb.screenX - bb.drawWidth * 0.36f, bb.footY - 6f),
                size = Size(bb.drawWidth * 0.72f, max(6f, bb.drawWidth * 0.14f)),
            )

            // Animated flowing cape / back accessory BEHIND moving enemies in 3D view!
            bb.combatant?.let { enemy ->
                val eSpeed = (hypot(enemy.vx, enemy.vy) / 220f).coerceIn(0f, 1.3f)
                val eRelSide = enemy.vx * rightX + enemy.vy * rightY
                val capeScale = (bb.drawHeight / 118f).coerceIn(0.35f, 2.2f)
                drawAnimatedBackAccessory(
                    accessory = enemy.backAccessory,
                    anchorX = bb.screenX,
                    anchorY = topY + bb.drawHeight * 0.38f,
                    scale = capeScale,
                    facingDirX = if (eRelSide >= -10f) 1f else -1f,
                    speedFraction = eSpeed,
                    worldTime = engine.worldTime,
                    phaseOffset = enemy.id.hashCode() * 0.31f,
                    primaryColor = if (enemy.kind == EntityKind.TIGER_BOSS) KaosTigerYellow else enemy.heroClass.primaryColor,
                    isGolden = enemy.hasGoldenSkin,
                    alpha = if (enemy.stealthTimer > 0f) 0.35f else 1f,
                )
            }

            bb.sprite?.let { spr ->
                val alpha = if ((bb.combatant?.stealthTimer ?: 0f) > 0f) 0.35f else 1f
                drawImage(
                    image = spr,
                    srcOffset = IntOffset.Zero,
                    srcSize = IntSize(spr.width, spr.height),
                    dstOffset = IntOffset((bb.screenX - bb.drawWidth / 2f).toInt(), topY.toInt()),
                    dstSize = IntSize(max(4, bb.drawWidth.toInt()), max(4, bb.drawHeight.toInt())),
                    alpha = alpha,
                )
            }

            // Overhead HP/Shield bar & name for combatants
            bb.combatant?.let { enemy ->
                val barW = max(36f, bb.drawWidth * 0.85f)
                val barY = topY - 12f
                drawRoundRect(Color(0xCC000000), Offset(bb.screenX - barW / 2f, barY), Size(barW, 7f), CornerRadius(3f, 3f))
                val hpFrac = (enemy.hp / enemy.maxHp).coerceIn(0f, 1f)
                drawRoundRect(
                    color = if (enemy.kind == EntityKind.TIGER_BOSS) KaosTigerYellow else KaosDangerRed,
                    topLeft = Offset(bb.screenX - barW / 2f, barY),
                    size = Size(barW * hpFrac, 7f),
                    cornerRadius = CornerRadius(3f, 3f),
                )
                if (enemy.shield > 0f) {
                    val shFrac = (enemy.shield / enemy.maxShield).coerceIn(0f, 1f)
                    drawRoundRect(KaosShieldBlue, Offset(bb.screenX - barW / 2f, barY - 4f), Size(barW * shFrac, 3.5f), CornerRadius(2f, 2f))
                }
                if (bb.perpDist < 950f && bb.label != null) {
                    val np = android.graphics.Paint().apply {
                        isAntiAlias = true
                        textAlign = android.graphics.Paint.Align.CENTER
                        textSize = (22f * (520f / bb.perpDist).coerceIn(0.65f, 1.1f))
                        isFakeBoldText = true
                        setShadowLayer(4f, 0f, 1f, android.graphics.Color.BLACK)
                        color = if (enemy.kind == EntityKind.TIGER_BOSS) android.graphics.Color.YELLOW else android.graphics.Color.WHITE
                    }
                    drawContext.canvas.nativeCanvas.drawText(bb.label, bb.screenX, barY - 8f, np)
                }
            }
        }

        // 5. Speed / wind edge streaks when moving fast so FPS motion feels silky!
        if (movingFrac > 0.35f || p.doubleFireTimer > 0f || p.mythicPowerTimer > 0f) {
            drawSpeedLines(engine.worldTime, movingFrac, if (p.mythicPowerTimer > 0f) KaosElectricCyan else Color.White)
        }

        // 6. Center First-Person ADS Reticle (matches equipped weapon!)
        drawFpvReticle(p, engine, w * 0.5f, h * 0.48f)

        // 7. Foreground First-Person Held Weapon Viewmodel with Bob, Sway, Recoil & Muzzle Flash!
        drawFpvWeaponViewmodel(
            player = p,
            engine = engine,
            sprites = sprites,
            movingFrac = movingFrac,
            viewportW = w,
            viewportH = h,
        )

        // 8. Soft floating Storm vignette & Fusion Sky Flash
        if (inStorm) {
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(Color.Transparent, Color(0x552CE6FF)),
                    center = Offset(w * 0.5f, h * 0.5f),
                    radius = size.maxDimension * 0.7f,
                ),
            )
        }
        if (engine.skyBeamFlash > 0f) {
            drawRect(Color.White.copy(alpha = (engine.skyBeamFlash / 1.6f).coerceIn(0f, 0.75f)))
        }
    }
}

private data class ZonePalette(
    val skyTop: Color,
    val skyMid: Color,
    val groundNear: Color,
    val groundFar: Color,
    val fog: Color,
)

private fun zonePalette(zone: MapZone, inStorm: Boolean): ZonePalette {
    if (inStorm) {
        return ZonePalette(Color(0xFF07192E), Color(0xFF0E3A5C), Color(0xFF0C2338), Color(0xFF0F3B5E), Color(0xFF1D4E7A))
    }
    return when (zone) {
        MapZone.BLUE_WAVE_CASTLE -> ZonePalette(Color(0xFF0B2545), Color(0xFF1E5F9E), Color(0xFF1E3A5F), Color(0xFF3A6EA5), Color(0xFF5FA8D3))
        MapZone.WAVE_STADIUM -> ZonePalette(Color(0xFF0C4A6E), Color(0xFF38BDF8), Color(0xFF14532D), Color(0xFF16A34A), Color(0xFF7DD3FC))
        MapZone.BLUE_ENERGY_STATIONS -> ZonePalette(Color(0xFF042F2E), Color(0xFF0F766E), Color(0xFF134E4A), Color(0xFF0D9488), Color(0xFF5EEAD4))
        MapZone.TIGER_STRONGHOLD -> ZonePalette(Color(0xFF271405), Color(0xFF78350F), Color(0xFF451A03), Color(0xFFB45309), Color(0xFFF59E0B))
    }
}

private fun DrawScope.drawScrollingSky(angle: Float, worldTime: Float, horizonY: Float, inStorm: Boolean) {
    val wrap = size.width * 2f
    val sunX = (((-angle / (2f * PI.toFloat())) * wrap + size.width * 0.5f) % wrap + wrap) % wrap - size.width * 0.5f
    if (sunX > -100f && sunX < size.width + 100f) {
        val sunColor = if (inStorm) KaosElectricCyan else KaosGoldBright
        drawCircle(
            brush = Brush.radialGradient(listOf(sunColor.copy(alpha = 0.65f), Color.Transparent), Offset(sunX, horizonY * 0.34f), 96f),
            radius = 96f,
            center = Offset(sunX, horizonY * 0.34f),
        )
        drawCircle(Color.White, 24f, Offset(sunX, horizonY * 0.34f))
    }

    // Parallax drifting clouds so the world always feels alive!
    for (i in 0 until 5) {
        val rawX = ((i * 340f + worldTime * (14f + i * 3f) - angle * 260f) % (size.width + 260f) + (size.width + 260f)) % (size.width + 260f) - 130f
        val cy = horizonY * (0.22f + (i % 3) * 0.16f)
        drawOval(Color.White.copy(alpha = 0.20f), Offset(rawX, cy), Size(140f + i * 18f, 34f))
        drawOval(Color.White.copy(alpha = 0.14f), Offset(rawX + 35f, cy - 12f), Size(90f, 28f))
    }
}

private fun DrawScope.drawPerspectiveFloorStripes(
    px: Float,
    py: Float,
    angle: Float,
    horizonY: Float,
    groundFar: Color,
    groundNear: Color,
) {
    val floorH = size.height - horizonY
    if (floorH <= 1f) return
    val phase = ((px * cos(angle) + py * sin(angle)) / 140f) % 1f
    val stripeColor = lerp(groundFar, groundNear, 0.3f).copy(alpha = 0.32f)
    for (i in 1..8) {
        val t = (i + (1f - phase)) / 9f
        val y = horizonY + floorH * (t * t)
        drawLine(stripeColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 2f + t * 3f)
    }
    // Subtle converging ground rays
    val panShift = ((angle * 160f) % 120f)
    for (i in -4..4) {
        val bottomX = size.width * 0.5f + i * 240f - panShift
        drawLine(
            color = stripeColor.copy(alpha = 0.18f),
            start = Offset(size.width * 0.5f, horizonY),
            end = Offset(bottomX, size.height),
            strokeWidth = 2f,
        )
    }
}

private fun DrawScope.drawSpeedLines(worldTime: Float, intensity: Float, color: Color) {
    val alpha = ((intensity - 0.3f) * 0.28f).coerceIn(0.06f, 0.24f)
    for (i in 0 until 6) {
        val y = ((i * 117f + worldTime * 190f) % size.height)
        val len = 52f + (i % 3) * 28f
        drawLine(color.copy(alpha = alpha), Offset(0f, y), Offset(len, y + 8f), 2.4f, cap = StrokeCap.Round)
        drawLine(color.copy(alpha = alpha), Offset(size.width, y + 20f), Offset(size.width - len, y + 28f), 2.4f, cap = StrokeCap.Round)
    }
}

private fun DrawScope.drawFpvReticle(p: Combatant, engine: GameEngine, cx: Float, cy: Float) {
    val type = p.activeWeapon.type
    when {
        p.hasMythicHammer -> {
            drawArc(KaosElectricCyan, 150f, 240f, false, Offset(cx - 26f, cy - 26f), Size(52f, 52f), style = Stroke(3.5f))
            drawCircle(KaosGoldBright, 5f, Offset(cx, cy))
        }
        type == WeaponType.LAST_BREATH_PISTOL -> {
            drawCircle(Color(0xFFFF3B30), 17f, Offset(cx, cy), style = Stroke(2.6f))
            drawCircle(KaosGoldBright, 4.5f, Offset(cx, cy))
            drawLine(Color(0xFFFF3B30), Offset(cx - 26f, cy), Offset(cx - 9f, cy), 2.2f)
            drawLine(Color(0xFFFF3B30), Offset(cx + 9f, cy), Offset(cx + 26f, cy), 2.2f)
            drawLine(Color(0xFFFF3B30), Offset(cx, cy - 26f), Offset(cx, cy - 9f), 2.2f)
            drawLine(Color(0xFFFF3B30), Offset(cx, cy + 9f), Offset(cx, cy + 26f), 2.2f)
        }
        type == WeaponType.BURST_AR || type == WeaponType.SILENT_SNIPER -> {
            drawCircle(Color(0x55000000), 28f, Offset(cx, cy), style = Stroke(4f))
            drawCircle(Color.White.copy(alpha = 0.85f), 26f, Offset(cx, cy), style = Stroke(1.8f))
            drawLine(Color(0xFFEF4444), Offset(cx - 24f, cy), Offset(cx + 24f, cy), 1.8f)
            drawLine(Color(0xFFEF4444), Offset(cx, cy - 24f), Offset(cx, cy + 24f), 1.8f)
            drawCircle(Color(0xFFEF4444), 3.8f, Offset(cx, cy))
            if (type.burstCount > 1) {
                for (i in 0 until type.burstCount) {
                    drawCircle(KaosGoldBright, 3f, Offset(cx + (i - 1) * 10f, cy + 36f))
                }
            }
        }
        type == WeaponType.PUMP_SHOTGUN || type == WeaponType.TACTICAL_SHOTGUN -> {
            drawCircle(Color(0xFFF59E0B).copy(alpha = 0.82f), 30f, Offset(cx, cy), style = Stroke(2.8f))
            for (i in 0 until 6) {
                val a = i * (PI / 3.0).toFloat()
                drawCircle(Color(0xFFFBBF24), 2.8f, Offset(cx + cos(a) * 14f, cy + sin(a) * 14f))
            }
            drawCircle(Color(0xFFF59E0B), 3.4f, Offset(cx, cy))
        }
        else -> {
            val bloom = if (engine.isFiring) 6f + 4f * sin(engine.worldTime * 24f) else 0f
            val r = 20f + bloom
            drawCircle(KaosElectricCyan.copy(alpha = 0.82f), r, Offset(cx, cy), style = Stroke(2.4f))
            drawCircle(Color.White, 3.2f, Offset(cx, cy))
        }
    }
}

private fun DrawScope.drawFpvWeaponViewmodel(
    player: Combatant,
    engine: GameEngine,
    sprites: FpvSprites,
    movingFrac: Float,
    viewportW: Float,
    viewportH: Float,
) {
    val activeW = player.activeWeapon
    val bmp = if (player.hasMythicHammer) sprites.hammerFused
    else weaponDrawableRes(activeW.type, activeW.rarity)?.let { sprites.weapons[it] }
    if (bmp == null) return

    val bobX = sin(engine.worldTime * 7f) * 12f * movingFrac.coerceAtMost(1f)
    val bobY = abs(cos(engine.worldTime * 7f)) * 10f * movingFrac.coerceAtMost(1f)
    val swayX = -engine.fpvTurnVelocity * 28f
    val kick = engine.fpvRecoilKick
    val kickY = kick * 32f
    val kickX = kick * 20f
    val kickRot = kick * 13f

    val drawW = if (player.hasMythicHammer) viewportH * 0.62f else if (activeW.type.isConsumable) viewportH * 0.34f else viewportH * 0.64f
    val drawH = drawW * (bmp.height.toFloat() / bmp.width.toFloat())
    val baseX = viewportW * 0.68f + bobX + swayX + kickX
    val baseY = viewportH * 0.72f + bobY + kickY

    // Clutch pistol laser beam projecting straight to center crosshair!
    if (activeW.type == WeaponType.LAST_BREATH_PISTOL && !player.hasMythicHammer) {
        val muzzle = Offset(baseX - drawW * 0.25f, baseY - drawH * 0.16f)
        val target = Offset(viewportW * 0.5f, viewportH * 0.48f)
        drawLine(Color(0x88FF3B30), muzzle, target, 8f, cap = StrokeCap.Round)
        drawLine(KaosGoldBright, muzzle, target, 2.5f, cap = StrokeCap.Round)
    }

    // Muzzle flash star on fire!
    if (engine.fpvMuzzleFlashTimer > 0f && !activeW.type.isMelee && !activeW.type.isConsumable) {
        val fx = baseX - drawW * 0.30f
        val fy = baseY - drawH * 0.14f
        drawCircle(KaosGoldBright.copy(alpha = 0.75f), 46f, Offset(fx, fy))
        drawCircle(Color.White, 22f, Offset(fx, fy))
    }

    // Charging / Mythic / Golden aura behind held weapon
    if (player.hasMythicHammer || player.hasGoldenSkin || player.isChargingFocus || player.doubleFireTimer > 0f) {
        val glow = when {
            player.hasMythicHammer -> KaosElectricCyan
            player.isChargingFocus -> KaosGoldBright
            player.doubleFireTimer > 0f -> Color(0xFFFF9F1C)
            else -> KaosGoldBright
        }
        drawCircle(
            brush = Brush.radialGradient(listOf(glow.copy(alpha = 0.5f), Color.Transparent), Offset(baseX, baseY), drawW * 0.55f),
            radius = drawW * 0.55f,
            center = Offset(baseX, baseY),
        )
    }

    // Flip weapon horizontally so barrel points inward toward center crosshair like a real FPS!
    val angleDeg = if (player.hasMythicHammer) -18f + kickRot * 2f else -10f + kickRot
    rotate(degrees = angleDeg, pivot = Offset(baseX, baseY)) {
        drawContext.canvas.save()
        drawContext.canvas.scale(-1f, 1f)
        drawImage(
            image = bmp,
            srcOffset = IntOffset.Zero,
            srcSize = IntSize(bmp.width, bmp.height),
            dstOffset = IntOffset((-baseX - drawW / 2f).toInt(), (baseY - drawH / 2f).toInt()),
            dstSize = IntSize(drawW.toInt(), drawH.toInt()),
        )
        drawContext.canvas.restore()
    }
}

private fun rayIntersectRect(
    ox: Float,
    oy: Float,
    dx: Float,
    dy: Float,
    minX: Float,
    minY: Float,
    maxX: Float,
    maxY: Float,
    maxT: Float,
): Float {
    val invX = if (abs(dx) > 1e-6f) 1f / dx else 1e9f
    val invY = if (abs(dy) > 1e-6f) 1f / dy else 1e9f
    val t1 = (minX - ox) * invX
    val t2 = (maxX - ox) * invX
    val t3 = (minY - oy) * invY
    val t4 = (maxY - oy) * invY
    val tMin = max(min(t1, t2), min(t3, t4))
    val tMax = min(max(t1, t2), max(t3, t4))
    if (tMax < 0f || tMin > tMax || tMin > maxT) return -1f
    return if (tMin >= 0f) tMin else -1f
}

private fun rayIntersectBoundary(
    ox: Float,
    oy: Float,
    dx: Float,
    dy: Float,
    minB: Float,
    maxB: Float,
    maxT: Float,
): Float {
    var best = maxT
    if (dx > 1e-5f) best = min(best, (maxB - ox) / dx)
    if (dx < -1e-5f) best = min(best, (minB - ox) / dx)
    if (dy > 1e-5f) best = min(best, (maxB - oy) / dy)
    if (dy < -1e-5f) best = min(best, (minB - oy) / dy)
    return if (best >= 0f && best < maxT) best else -1f
}

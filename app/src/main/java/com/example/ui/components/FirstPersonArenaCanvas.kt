package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.example.R
import com.example.engine.GameEngine
import com.example.model.CameraMode
import com.example.model.Combatant
import com.example.model.EntityKind
import com.example.model.GameMode
import com.example.model.MapPropKind
import com.example.model.MapZone
import com.example.model.MatchPhase
import com.example.model.TeamId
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

private const val FPV_RAY_COUNT = 128
private const val FPV_FOV = 1.08f // ~62 degrees horizontal FOV (ideal for mobile landscape)
private const val FPV_MAX_DIST = 1950f
private const val FPV_WALL_HEIGHT = 178f

private data class FpvSprites(
    val groundMap: ImageBitmap,
    val playerBlue: ImageBitmap,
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
    val isSupplyDrop: Boolean = false,
    val isMinigunPickup: Boolean = false,
    val isPlasma: Boolean = false,
    val isLaserArrow: Boolean = false,
    val isElectricBullet: Boolean = false,
    val isMinigunBullet: Boolean = false,
    val isShotgunPellet: Boolean = false,
    val isSmgBullet: Boolean = false,
    val propKind: MapPropKind? = null,
)

@Composable
fun FirstPersonArenaCanvas(
    engine: GameEngine,
    frameTick: Long,
    onLookDelta: (Float, Float) -> Unit,
    isThirdPerson: Boolean = false,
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
            groundMap = ImageBitmap.imageResource(r, R.drawable.img_arena_ground_1797733704385),
            playerBlue = ImageBitmap.imageResource(r, R.drawable.sprite_player_blue),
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
                detectDragGestures { change, dragAmount ->
                    change.consume()
                    onLookDelta(dragAmount.x * 0.0046f, dragAmount.y * 0.0032f)
                }
            },
    ) {
        if (version < 0L) return@Canvas
        val p = engine.player ?: return@Canvas
        val w = size.width
        val h = size.height
        if (w <= 1f || h <= 1f) return@Canvas
        val isDropping = engine.matchPhase == MatchPhase.AIRCRAFT_DROP || engine.matchPhase == MatchPhase.SKYDIVING
        if (isDropping && engine.isSkydivingTopView) {
            drawAerialDescentView(engine, sprites, p)
            return@Canvas
        }
        val speed = hypot(p.vx, p.vy)
        val movingFrac = (speed / 280f).coerceIn(0f, 1.4f)
        val walkBob = if (!isDropping && movingFrac > 0.08f && p.jumpTimer <= 0f) {
            sin(engine.worldTime * (if (p.isCrouching) 9f else 13.5f)) * (if (p.isCrouching) 5f else 9f) * movingFrac.coerceAtMost(1f)
        } else 0f
        val shakeX = if (engine.screenShake > 0.2f) (Random.nextFloat() - 0.5f) * engine.screenShake * 1.1f else 0f
        val shakeY = if (engine.screenShake > 0.2f) (Random.nextFloat() - 0.5f) * engine.screenShake * 1.1f else 0f
        val crouchShift = if (p.isCrouching) h * 0.065f else 0f
        val jumpShift = -p.jumpHeight * h * 0.14f
        val pitchShift = -engine.cameraPitch * h * 0.42f
        val diveShift = if (isDropping) -h * (0.14f + (engine.altitudeMeters / 180f).coerceIn(0f, 1f) * 0.14f) else 0f
        val tppShift = if (isThirdPerson) -h * 0.03f else 0f
        val horizonY = (h * 0.48f - crouchShift + jumpShift + pitchShift + diveShift + tppShift + walkBob + shakeY).coerceIn(h * 0.12f, h * 0.78f)

        val zone = engine.getZoneAt(p.x, p.y)
        val isIndoor = engine.gameMode == GameMode.TEAM_ARENA
        val inStorm = !isIndoor && hypot(p.x - engine.stormCenterX, p.y - engine.stormCenterY) > engine.stormRadius
        val xrayActive = p.xrayTimer > 0f

        val (skyTop, skyMid, groundNear, groundFar, fogCol) = if (isIndoor) {
            ZonePalette(Color(0xFF060C18), Color(0xFF0F1E36), Color(0xFF1E293B), Color(0xFF334155), Color(0xFF0B1424))
        } else {
            zonePalette(zone, inStorm)
        }

        // 1. Dynamic scrolling Sky OR Enclosed Indoor Arena Ceiling with glowing light strips!
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(skyTop, skyMid, fogCol),
                startY = 0f,
                endY = horizonY + 12f,
            ),
            size = Size(w, horizonY + 12f),
        )
        if (isIndoor) {
            drawIndoorArenaCeiling(p.x, p.angle, engine.worldTime, horizonY, engine.arenaMap)
        } else {
            drawScrollingSky(p.angle, engine.worldTime, horizonY, inStorm)
        }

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
                    if (seam) KaosElectricCyan.copy(alpha = 0.85f) else Color(0xFF062C43).copy(alpha = 0.34f)
                } else {
                    val lit = Color(
                        red = (hitColor.red * shade).coerceIn(0f, 1f),
                        green = (hitColor.green * shade).coerceIn(0f, 1f),
                        blue = (hitColor.blue * shade).coerceIn(0f, 1f),
                        alpha = 1f,
                    )
                    val trimmed = if (seam) lerp(lit, hitBorder, 0.38f) else lit
                    lerp(trimmed, fogCol, fogAmt)
                }
                drawRect(
                    color = base,
                    topLeft = Offset(x, topY),
                    size = Size(colWidth, sliceH),
                )
                if (xrayActive) {
                    // Horizontal glowing X-Ray scan grid lines across walls
                    for (g in 1..4) {
                        val gy = topY + sliceH * (g / 5f)
                        drawLine(
                            color = KaosElectricCyan.copy(alpha = 0.45f),
                            start = Offset(x, gy),
                            end = Offset(x + colWidth, gy),
                            strokeWidth = 1.6f,
                        )
                    }
                } else if (perpDist < 980f) {
                    // Subtle architectural masonry courses + base ambient occlusion for crisp 3D depth
                    val courseAlpha = ((1f - fogAmt) * 0.20f).coerceIn(0.04f, 0.22f)
                    val courseColor = Color.Black.copy(alpha = courseAlpha)
                    for (c in 1..3) {
                        val cy = topY + sliceH * (c * 0.25f)
                        drawLine(courseColor, Offset(x, cy), Offset(x + colWidth, cy), strokeWidth = 1.2f)
                    }
                    // Top rim highlight beneath cornice
                    drawRect(
                        color = Color.White.copy(alpha = ((1f - fogAmt) * 0.14f).coerceIn(0f, 0.14f)),
                        topLeft = Offset(x, topY + max(2f, sliceH * 0.055f)),
                        size = Size(colWidth, max(1.5f, sliceH * 0.04f)),
                    )
                    // Ambient occlusion base shadow where walls meet the floor
                    val baseShadowH = max(3f, sliceH * 0.11f)
                    drawRect(
                        color = Color.Black.copy(alpha = ((1f - fogAmt) * 0.32f).coerceIn(0.06f, 0.32f)),
                        topLeft = Offset(x, topY + sliceH - baseShadowH),
                        size = Size(colWidth, baseShadowH),
                    )
                }
                // Top glowing cornice cap for crisp readability
                val capCol = if (xrayActive) KaosElectricCyan else lerp(hitBorder, fogCol, fogAmt * 0.65f)
                drawRect(
                    color = capCol,
                    topLeft = Offset(x, topY),
                    size = Size(colWidth, max(2.2f, sliceH * 0.058f)),
                )
                if (xrayActive) {
                    drawRect(
                        color = KaosElectricCyan.copy(alpha = 0.9f),
                        topLeft = Offset(x, topY + sliceH - max(2f, sliceH * 0.04f)),
                        size = Size(colWidth, max(2f, sliceH * 0.04f)),
                    )
                }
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
                    if (engine.gameMode == GameMode.TEAM_ARENA && c.teamId == TeamId.BLUE) {
                        sprites.playerBlue
                    } else {
                        val idx = (c.id.hashCode() and 0x7fffffff) % sprites.botsRed.size
                        sprites.botsRed[idx]
                    }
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

        // Quiz Chests & Random Science Supply Drops
        engine.chests.forEach { ch ->
            val spr = if (ch.opened) sprites.chestOpened else sprites.chestClosed
            val aspect = spr.width.toFloat() / spr.height.toFloat()
            val proj = project(ch.x, ch.y, if (ch.opened) 72f else if (ch.isSupplyDrop) 78f else 62f, aspect) ?: return@forEach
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
                glowColor = if (!ch.opened) (if (ch.isSupplyDrop) KaosElectricCyan else KaosGoldBright) else null,
                isChest = true,
                isSupplyDrop = ch.isSupplyDrop && !ch.opened,
            )
        }

        // Biome Props (Forest Trees, Desert Dunes, Oasis Pools, Ancient Ruin Pillars)
        engine.mapProps.forEach { prop ->
            val dx = prop.x - p.x
            val dy = prop.y - p.y
            val depth = dx * fwdX + dy * fwdY
            if (depth < 40f || depth > 1750f) return@forEach
            val worldH = when (prop.kind) {
                MapPropKind.FOREST_TREE -> 215f + (prop.variant % 3) * 32f
                MapPropKind.PINE_TREE -> 245f + (prop.variant % 3) * 28f
                MapPropKind.BOULDER_ROCK -> 72f + (prop.variant % 2) * 18f
                MapPropKind.RUIN_PILLAR -> 195f
                MapPropKind.DESERT_DUNE -> 68f
                MapPropKind.OASIS_POOL -> 26f
                MapPropKind.WATER_LAKE -> 28f
                MapPropKind.WOOD_BRIDGE_H, MapPropKind.WOOD_BRIDGE_V -> 42f
            }
            val widthRatio = when (prop.kind) {
                MapPropKind.FOREST_TREE -> 0.72f
                MapPropKind.PINE_TREE -> 0.54f
                MapPropKind.BOULDER_ROCK -> 1.35f
                MapPropKind.RUIN_PILLAR -> 0.36f
                MapPropKind.DESERT_DUNE -> 2.8f
                MapPropKind.OASIS_POOL -> 4.2f
                MapPropKind.WATER_LAKE -> 6.5f
                MapPropKind.WOOD_BRIDGE_H, MapPropKind.WOOD_BRIDGE_V -> 3.6f
            }
            val proj = project(prop.x, prop.y, worldH, widthRatio) ?: return@forEach
            val (_, sx, drawW) = proj
            val drawH = drawW / widthRatio
            val footY = horizonY + (88f * focalDist) / depth
            billboards += FpvBillboard(
                perpDist = depth,
                screenX = sx,
                drawHeight = drawH,
                drawWidth = drawW,
                footY = footY,
                propKind = prop.kind,
            )
        }

        // Legendary Center Minigun Pedestal!
        if (engine.centerMinigun.available) {
            val proj = project(engine.centerMinigun.x, engine.centerMinigun.y, 92f, 1.35f)
            if (proj != null) {
                val (depth, sx, drawW) = proj
                val bob = sin(engine.worldTime * 3.8f) * (drawW * 0.08f)
                val footY = horizonY + (74f * focalDist) / depth + bob
                billboards += FpvBillboard(
                    perpDist = depth,
                    screenX = sx,
                    drawHeight = drawW * 0.72f,
                    drawWidth = drawW,
                    footY = footY,
                    glowColor = KaosGoldBright,
                    isMinigunPickup = true,
                    isSupplyDrop = true,
                )
            }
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

        // Projectiles (distinctive VFX for Plasma, Laser Arrow, Electric AR, Minigun, Shotgun, SMG!)
        engine.projectiles.forEach { pr ->
            val projH = when {
                pr.isPlasma -> pr.radius * 5.2f
                pr.isMinigunBullet -> pr.radius * 4.8f
                pr.isLaserArrow || pr.isElectricBullet -> pr.radius * 4.4f
                else -> pr.radius * 3.8f
            }
            val proj = project(pr.x, pr.y, projH, 1f) ?: return@forEach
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
                isPlasma = pr.isPlasma,
                isLaserArrow = pr.isLaserArrow,
                isElectricBullet = pr.isElectricBullet,
                isMinigunBullet = pr.isMinigunBullet,
                isShotgunPellet = pr.isShotgunPellet,
                isSmgBullet = pr.isSmgBullet,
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
                    val leftX = bb.screenX - bb.drawWidth * 0.48f
                    val boxW = bb.drawWidth * 0.96f
                    val bracketLen = max(8f, boxW * 0.24f)
                    val xrayCol = if (bb.combatant.kind == EntityKind.TIGER_BOSS) KaosTigerYellow else Color(0xFFFF2D55)

                    // Draw translucent glowing enemy silhouette behind the wall!
                    bb.sprite?.let { spr ->
                        drawImage(
                            image = spr,
                            srcOffset = IntOffset.Zero,
                            srcSize = IntSize(spr.width, spr.height),
                            dstOffset = IntOffset((bb.screenX - bb.drawWidth / 2f).toInt(), topY.toInt()),
                            dstSize = IntSize(max(4, bb.drawWidth.toInt()), max(4, bb.drawHeight.toInt())),
                            alpha = 0.72f,
                            colorFilter = ColorFilter.tint(xrayCol, BlendMode.SrcIn),
                        )
                    }
                    // Tactical X-Ray corner brackets
                    drawLine(xrayCol, Offset(leftX, topY), Offset(leftX + bracketLen, topY), 3.5f)
                    drawLine(xrayCol, Offset(leftX, topY), Offset(leftX, topY + bracketLen), 3.5f)
                    drawLine(xrayCol, Offset(leftX + boxW, topY), Offset(leftX + boxW - bracketLen, topY), 3.5f)
                    drawLine(xrayCol, Offset(leftX + boxW, topY), Offset(leftX + boxW, topY + bracketLen), 3.5f)
                    drawLine(xrayCol, Offset(leftX, bb.footY), Offset(leftX + bracketLen, bb.footY), 3.5f)
                    drawLine(xrayCol, Offset(leftX, bb.footY), Offset(leftX, bb.footY - bracketLen), 3.5f)
                    drawLine(xrayCol, Offset(leftX + boxW, bb.footY), Offset(leftX + boxW - bracketLen, bb.footY), 3.5f)
                    drawLine(xrayCol, Offset(leftX + boxW, bb.footY), Offset(leftX + boxW, bb.footY - bracketLen), 3.5f)

                    val meters = (bb.perpDist / 38f).toInt().coerceAtLeast(1)
                    val dp = android.graphics.Paint().apply {
                        isAntiAlias = true
                        textAlign = android.graphics.Paint.Align.CENTER
                        textSize = 20f
                        isFakeBoldText = true
                        setShadowLayer(4f, 0f, 1f, android.graphics.Color.BLACK)
                        color = if (bb.combatant.kind == EntityKind.TIGER_BOSS) android.graphics.Color.YELLOW else android.graphics.Color.rgb(255, 80, 96)
                    }
                    drawContext.canvas.nativeCanvas.drawText("${meters}m", bb.screenX, topY - 8f, dp)
                }
                return@forEach
            }

            if (bb.isMinigunPickup) {
                val topY = bb.footY - bb.drawHeight
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color.Transparent, KaosGoldBright.copy(alpha = 0.45f), Color.White.copy(alpha = 0.8f)),
                        startY = 0f,
                        endY = bb.footY,
                    ),
                    topLeft = Offset(bb.screenX - max(16f, bb.drawWidth * 0.35f), 0f),
                    size = Size(max(32f, bb.drawWidth * 0.7f), bb.footY.coerceAtLeast(10f)),
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(KaosGoldBright.copy(alpha = 0.7f), Color.Transparent),
                        center = Offset(bb.screenX, topY + bb.drawHeight * 0.5f),
                        radius = bb.drawWidth * 0.85f,
                    ),
                    radius = bb.drawWidth * 0.85f,
                    center = Offset(bb.screenX, topY + bb.drawHeight * 0.5f),
                )
                drawMinigunVector(bb.screenX, topY + bb.drawHeight * 0.5f, (bb.drawWidth / 96f).coerceIn(0.45f, 2.6f), engine.worldTime, rotationDeg = -10f)
                return@forEach
            }

            if (bb.isProjectile && bb.glowColor != null) {
                val r = max(4f, bb.drawWidth * 0.45f)
                when {
                    bb.isPlasma -> {
                        drawCircle(Color(0xFFC084FC).copy(alpha = 0.52f), r * 3.1f, Offset(bb.screenX, bb.footY))
                        drawCircle(Color(0xFFA855F7), r * 1.65f, Offset(bb.screenX, bb.footY))
                        drawCircle(KaosElectricCyan, r * 1.05f, Offset(bb.screenX, bb.footY))
                        drawCircle(Color.White, r * 0.55f, Offset(bb.screenX, bb.footY))
                    }
                    bb.isElectricBullet -> {
                        drawCircle(KaosElectricCyan.copy(alpha = 0.58f), r * 2.5f, Offset(bb.screenX, bb.footY))
                        drawCircle(KaosElectricCyan, r * 1.3f, Offset(bb.screenX, bb.footY), style = Stroke(width = 2.5f))
                        drawCircle(Color.White, r * 0.85f, Offset(bb.screenX, bb.footY))
                    }
                    bb.isMinigunBullet -> {
                        drawCircle(Color(0xFFF59E0B).copy(alpha = 0.62f), r * 2.6f, Offset(bb.screenX, bb.footY))
                        drawCircle(KaosGoldBright, r * 1.35f, Offset(bb.screenX, bb.footY))
                        drawCircle(Color.White, r * 0.7f, Offset(bb.screenX, bb.footY))
                    }
                    bb.isShotgunPellet -> {
                        drawCircle(Color(0xFFF97316).copy(alpha = 0.55f), r * 2.0f, Offset(bb.screenX, bb.footY))
                        drawCircle(Color(0xFFEF4444), r * 1.15f, Offset(bb.screenX, bb.footY))
                        drawCircle(KaosGoldBright, r * 0.55f, Offset(bb.screenX, bb.footY))
                    }
                    bb.isSmgBullet -> {
                        drawCircle(Color(0xFF22D3EE).copy(alpha = 0.55f), r * 1.9f, Offset(bb.screenX, bb.footY))
                        drawCircle(Color.White, r * 0.72f, Offset(bb.screenX, bb.footY))
                    }
                    bb.isLaserArrow -> {
                        drawOval(KaosElectricCyan.copy(alpha = 0.55f), Offset(bb.screenX - r * 2.4f, bb.footY - r * 0.7f), Size(r * 4.8f, r * 1.4f))
                        drawCircle(Color.White, r * 0.85f, Offset(bb.screenX, bb.footY))
                    }
                    else -> {
                        drawCircle(bb.glowColor.copy(alpha = 0.45f), r * 2.1f, Offset(bb.screenX, bb.footY))
                        drawCircle(Color.White, r * 0.72f, Offset(bb.screenX, bb.footY))
                    }
                }
                return@forEach
            }

            if (bb.propKind != null) {
                val topY = bb.footY - bb.drawHeight
                val fogAmt = ((bb.perpDist - 350f) / 1450f).coerceIn(0f, 0.72f)
                when (bb.propKind) {
                    MapPropKind.FOREST_TREE -> {
                        val trunkW = max(5f, bb.drawWidth * 0.22f)
                        val trunkH = bb.drawHeight * 0.40f
                        drawRect(
                            color = lerp(Color(0xFF78350F), fogCol, fogAmt),
                            topLeft = Offset(bb.screenX - trunkW * 0.5f, bb.footY - trunkH),
                            size = Size(trunkW, trunkH),
                        )
                        drawCircle(lerp(Color(0xFF15803D), fogCol, fogAmt), bb.drawWidth * 0.55f, Offset(bb.screenX, topY + bb.drawHeight * 0.42f))
                        drawCircle(lerp(Color(0xFF22C55E), fogCol, fogAmt), bb.drawWidth * 0.44f, Offset(bb.screenX - bb.drawWidth * 0.1f, topY + bb.drawHeight * 0.28f))
                        drawCircle(lerp(Color(0xFF86EFAC), fogCol, fogAmt), bb.drawWidth * 0.24f, Offset(bb.screenX - bb.drawWidth * 0.16f, topY + bb.drawHeight * 0.18f))
                    }
                    MapPropKind.PINE_TREE -> {
                        val trunkW = max(4f, bb.drawWidth * 0.18f)
                        val trunkH = bb.drawHeight * 0.26f
                        drawRect(
                            color = lerp(Color(0xFF5C3A21), fogCol, fogAmt),
                            topLeft = Offset(bb.screenX - trunkW * 0.5f, bb.footY - trunkH),
                            size = Size(trunkW, trunkH),
                        )
                        val tiers = listOf(
                            Triple(0.76f, 0.56f, Color(0xFF065F46)),
                            Triple(0.56f, 0.44f, Color(0xFF059669)),
                            Triple(0.32f, 0.34f, Color(0xFF10B981)),
                        )
                        tiers.forEach { (baseFrac, halfWidthFrac, col) ->
                            val tri = Path().apply {
                                moveTo(bb.screenX, topY + bb.drawHeight * (baseFrac - 0.38f))
                                lineTo(bb.screenX - bb.drawWidth * halfWidthFrac, topY + bb.drawHeight * baseFrac)
                                lineTo(bb.screenX + bb.drawWidth * halfWidthFrac, topY + bb.drawHeight * baseFrac)
                                close()
                            }
                            drawPath(tri, lerp(col, fogCol, fogAmt))
                        }
                    }
                    MapPropKind.BOULDER_ROCK -> {
                        drawOval(
                            color = lerp(Color(0xFF475569), fogCol, fogAmt),
                            topLeft = Offset(bb.screenX - bb.drawWidth * 0.5f, bb.footY - bb.drawHeight * 0.92f),
                            size = Size(bb.drawWidth, max(8f, bb.drawHeight * 0.92f)),
                        )
                        drawOval(
                            color = lerp(Color(0xFF94A3B8), fogCol, fogAmt),
                            topLeft = Offset(bb.screenX - bb.drawWidth * 0.38f, bb.footY - bb.drawHeight * 0.84f),
                            size = Size(bb.drawWidth * 0.65f, max(6f, bb.drawHeight * 0.58f)),
                        )
                    }
                    MapPropKind.RUIN_PILLAR -> {
                        val pw = max(8f, bb.drawWidth)
                        drawRect(
                            color = lerp(Color(0xFF334155), fogCol, fogAmt),
                            topLeft = Offset(bb.screenX - pw * 0.5f, topY),
                            size = Size(pw, bb.drawHeight),
                        )
                        drawRect(
                            color = lerp(Color(0xFF64748B), fogCol, fogAmt),
                            topLeft = Offset(bb.screenX - pw * 0.58f, topY),
                            size = Size(pw * 1.16f, max(4f, bb.drawHeight * 0.08f)),
                        )
                        drawLine(
                            color = KaosElectricCyan.copy(alpha = 0.78f * (1f - fogAmt * 0.6f)),
                            start = Offset(bb.screenX, topY + bb.drawHeight * 0.18f),
                            end = Offset(bb.screenX, bb.footY - bb.drawHeight * 0.14f),
                            strokeWidth = max(2f, pw * 0.12f),
                        )
                    }
                    MapPropKind.DESERT_DUNE -> {
                        val path = Path().apply {
                            moveTo(bb.screenX - bb.drawWidth * 0.5f, bb.footY)
                            quadraticTo(bb.screenX, topY, bb.screenX + bb.drawWidth * 0.5f, bb.footY)
                            close()
                        }
                        drawPath(path, lerp(Color(0xFFF59E0B), fogCol, fogAmt))
                    }
                    MapPropKind.OASIS_POOL, MapPropKind.WATER_LAKE -> {
                        val shimmer = 0.5f + 0.5f * sin(engine.worldTime * 3.0f)
                        drawOval(
                            color = lerp(Color(0xFF38BDF8), fogCol, fogAmt).copy(alpha = 0.85f),
                            topLeft = Offset(bb.screenX - bb.drawWidth * 0.5f, bb.footY - bb.drawHeight * 0.65f),
                            size = Size(bb.drawWidth, max(8f, bb.drawHeight)),
                        )
                        drawOval(
                            color = Color.White.copy(alpha = (0.35f + shimmer * 0.25f) * (1f - fogAmt * 0.7f)),
                            topLeft = Offset(bb.screenX - bb.drawWidth * 0.28f, bb.footY - bb.drawHeight * 0.42f),
                            size = Size(bb.drawWidth * 0.56f, max(4f, bb.drawHeight * 0.45f)),
                            style = Stroke(width = 2f),
                        )
                    }
                    MapPropKind.WOOD_BRIDGE_H, MapPropKind.WOOD_BRIDGE_V -> {
                        val deckH = max(7f, bb.drawHeight * 0.55f)
                        drawRoundRect(
                            color = lerp(Color(0xFFA16207), fogCol, fogAmt),
                            topLeft = Offset(bb.screenX - bb.drawWidth * 0.5f, bb.footY - deckH),
                            size = Size(bb.drawWidth, deckH),
                            cornerRadius = CornerRadius(4f, 4f),
                        )
                        drawRect(
                            color = lerp(Color(0xFF451A03), fogCol, fogAmt),
                            topLeft = Offset(bb.screenX - bb.drawWidth * 0.5f, bb.footY - deckH * 1.45f),
                            size = Size(bb.drawWidth, max(2f, deckH * 0.18f)),
                        )
                    }
                }
                return@forEach
            }

            if (bb.isBench && bb.glowColor != null) {
                val topY = bb.footY - bb.drawHeight
                drawRoundRect(Color(0xCC0F172A), Offset(bb.screenX - bb.drawWidth / 2f, topY), Size(bb.drawWidth, bb.drawHeight), CornerRadius(8f, 8f))
                drawRoundRect(bb.glowColor, Offset(bb.screenX - bb.drawWidth / 2f, topY), Size(bb.drawWidth, bb.drawHeight), CornerRadius(8f, 8f), style = Stroke(width = 3f))
                drawCircle(KaosGoldBright, max(3f, bb.drawWidth * 0.14f), Offset(bb.screenX, topY + bb.drawHeight * 0.45f))
                return@forEach
            }

            // Glowing vertical sky beacon on random Science Supply Drop chests!
            if (bb.isSupplyDrop) {
                val beamW = max(14f, bb.drawWidth * 0.46f)
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color.Transparent, KaosElectricCyan.copy(alpha = 0.46f), Color.White.copy(alpha = 0.75f)),
                        startY = 0f,
                        endY = bb.footY - bb.drawHeight * 0.4f,
                    ),
                    topLeft = Offset(bb.screenX - beamW * 0.5f, 0f),
                    size = Size(beamW, (bb.footY - bb.drawHeight * 0.4f).coerceAtLeast(10f)),
                )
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
                val barCol = when {
                    enemy.kind == EntityKind.TIGER_BOSS -> KaosTigerYellow
                    enemy.teamId == TeamId.BLUE -> KaosElectricCyan
                    enemy.teamId == TeamId.RED -> KaosDangerRed
                    else -> KaosDangerRed
                }
                drawRoundRect(
                    color = barCol,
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
                        color = when {
                            enemy.kind == EntityKind.TIGER_BOSS -> android.graphics.Color.YELLOW
                            enemy.teamId == TeamId.BLUE -> android.graphics.Color.CYAN
                            else -> android.graphics.Color.WHITE
                        }
                    }
                    drawContext.canvas.nativeCanvas.drawText(bb.label, bb.screenX, barY - 8f, np)
                }
            }
        }

        // 4b. Projected Shockwave Rings, Lightning Bolts & Floating Damage Numbers in 3D space!
        engine.shockwaves.forEach { sw ->
            val proj = project(sw.x, sw.y, sw.radius * 2f, 1f) ?: return@forEach
            val (depth, sx, radW) = proj
            val groundY = horizonY + (88f * focalDist) / depth
            val alpha = (sw.life / sw.maxLife).coerceIn(0f, 1f)
            val rx = (radW * 0.9f).coerceAtLeast(18f)
            val ry = (rx * 0.24f).coerceAtLeast(8f)
            drawOval(
                color = sw.color.copy(alpha = alpha * 0.9f),
                topLeft = Offset(sx - rx, groundY - ry),
                size = Size(rx * 2f, ry * 2f),
                style = Stroke(width = 6f * alpha + 2f),
            )
            drawOval(
                color = Color.White.copy(alpha = alpha * 0.55f),
                topLeft = Offset(sx - rx * 0.85f, groundY - ry * 0.85f),
                size = Size(rx * 1.7f, ry * 1.7f),
                style = Stroke(width = 2.5f),
            )
        }

        engine.lightningBolts.forEach { bolt ->
            val alpha = (bolt.life / bolt.maxLife).coerceIn(0f, 1f)
            if (bolt.points.size < 2) return@forEach
            val path = Path()
            var started = false
            bolt.points.forEach { (lx, ly) ->
                val proj = project(lx, ly, 40f, 1f) ?: return@forEach
                val (depth, sx, _) = proj
                val sy = horizonY + (12f * focalDist) / depth
                if (!started) {
                    path.moveTo(sx, sy)
                    started = true
                } else {
                    path.lineTo(sx, sy)
                }
            }
            if (started) {
                drawPath(path, bolt.color.copy(alpha = alpha), style = Stroke(width = bolt.width + 2f, cap = StrokeCap.Round))
                drawPath(path, Color.White.copy(alpha = alpha * 0.85f), style = Stroke(width = bolt.width * 0.45f, cap = StrokeCap.Round))
            }
        }

        engine.floatingTexts.forEach { ft ->
            val proj = project(ft.x, ft.y, 80f, 1f) ?: return@forEach
            val (depth, sx, _) = proj
            val rise = (1f - (ft.life / ft.maxLife).coerceIn(0f, 1f)) * 56f
            val sy = horizonY - (36f * focalDist) / depth - rise
            val alpha = (ft.life / ft.maxLife).coerceIn(0f, 1f)
            val ftp = android.graphics.Paint().apply {
                isAntiAlias = true
                textAlign = android.graphics.Paint.Align.CENTER
                textSize = (24f * ft.scale * (480f / depth).coerceIn(0.75f, 1.35f))
                isFakeBoldText = true
                setShadowLayer(4f, 0f, 2f, android.graphics.Color.BLACK)
                color = android.graphics.Color.argb(
                    (alpha * 255).toInt(),
                    (ft.color.red * 255).toInt(),
                    (ft.color.green * 255).toInt(),
                    (ft.color.blue * 255).toInt(),
                )
            }
            drawContext.canvas.nativeCanvas.drawText(ft.text, sx, sy, ftp)
        }

        // 5. Speed / wind edge streaks when moving fast so FPS motion feels silky!
        if (movingFrac > 0.35f || p.doubleFireTimer > 0f || p.mythicPowerTimer > 0f) {
            drawSpeedLines(engine.worldTime, movingFrac, if (p.doubleFireTimer > 0f) KaosGoldBright else if (p.mythicPowerTimer > 0f) KaosElectricCyan else Color.White)
        }

        // 6. Center ADS Reticle (matches equipped weapon!)
        drawFpvReticle(p, engine, w * 0.5f, h * 0.48f)

        // 7. Either Third-Person Hero Avatar OR First-Person Held Weapon Viewmodel!
        if (isThirdPerson) {
            val heroX = w * 0.5f + sin(engine.worldTime * 8f) * 3f * movingFrac.coerceAtMost(1f)
            val heroFootY = h * 0.90f - p.jumpHeight * 42f + walkBob * 0.5f
            val skin = p.equippedSkin
            // Ground contact shadow
            drawOval(
                color = Color(0x66000000),
                topLeft = Offset(heroX - 44f, heroFootY - 12f),
                size = Size(88f, 22f),
            )
            // Back accessory behind the hero in Third-Person!
            drawAnimatedBackAccessory(
                accessory = p.backAccessory,
                anchorX = heroX,
                anchorY = heroFootY - 102f,
                scale = 1.45f,
                facingDirX = 0f,
                speedFraction = movingFrac,
                worldTime = engine.worldTime,
                phaseOffset = 0f,
                primaryColor = skin.accentColor,
                isGolden = p.hasGoldenSkin,
                alpha = if (p.stealthTimer > 0f) 0.4f else 1f,
            )
            // Torso armored jacket tinted by equipped Skin
            drawRoundRect(
                color = skin.bodyTint,
                topLeft = Offset(heroX - 30f, heroFootY - 118f),
                size = Size(60f, 76f),
                cornerRadius = CornerRadius(18f, 18f),
            )
            drawRoundRect(
                color = skin.accentColor,
                topLeft = Offset(heroX - 30f, heroFootY - 118f),
                size = Size(60f, 76f),
                cornerRadius = CornerRadius(18f, 18f),
                style = Stroke(width = 3.5f),
            )
            // Glowing shoulder armor pads & back energy core
            drawCircle(skin.accentColor, radius = 10f, center = Offset(heroX, heroFootY - 82f))
            // Helmet / Head
            drawCircle(Color(0xFF0F172A), radius = 24f, center = Offset(heroX, heroFootY - 140f))
            drawCircle(skin.accentColor, radius = 24f, center = Offset(heroX, heroFootY - 140f), style = Stroke(width = 3f))
            // Custom Glider canopy when skydiving with held parachute!
            if (engine.matchPhase == com.example.model.MatchPhase.SKYDIVING) {
                // Streams radiating from BOTH hands while falling!
                drawHandContrails(
                    style = engine.contrailStyle,
                    leftHand = Offset(heroX - 42f, heroFootY - 98f),
                    rightHand = Offset(heroX + 42f, heroFootY - 98f),
                    worldTime = engine.worldTime,
                    scale = 0.85f,
                )
                if (engine.parachuteDeployed && engine.parachuteHeld) {
                    drawGliderCanopy(
                        style = engine.gliderStyle,
                        cx = heroX,
                        topY = heroFootY - 298f,
                        width = 240f,
                        height = 104f,
                        worldTime = engine.worldTime,
                    )
                    drawLine(Color.White, Offset(heroX - 95f, heroFootY - 238f), Offset(heroX - 24f, heroFootY - 118f), 2.5f)
                    drawLine(Color.White, Offset(heroX + 95f, heroFootY - 238f), Offset(heroX + 24f, heroFootY - 118f), 2.5f)
                }
            }
            // Show swinging pickaxe in third person
            if (engine.pickaxeSwingTimer > 0f) {
                val pFrac = 1f - (engine.pickaxeSwingTimer / 0.32f).coerceIn(0f, 1f)
                drawPickaxeVisual(
                    style = engine.pickaxeStyle,
                    pivot = Offset(heroX + 32f, heroFootY - 82f),
                    sizePx = 92f,
                    swingAngleDeg = -55f + pFrac * 125f,
                    worldTime = engine.worldTime,
                )
            }
        } else if (engine.pickaxeSwingTimer > 0f || (p.activeWeapon.type == WeaponType.UNARMED && !p.hasMythicHammer && engine.matchPhase == MatchPhase.PLAYING)) {
            val swingFrac = if (engine.pickaxeSwingTimer > 0f) 1f - (engine.pickaxeSwingTimer / 0.32f).coerceIn(0f, 1f) else 0f
            val bobY = abs(cos(engine.worldTime * 7f)) * 10f * movingFrac.coerceAtMost(1f)
            val swingRot = if (engine.pickaxeSwingTimer > 0f) -32f - sin(swingFrac * PI.toFloat()) * 68f else -24f + sin(engine.worldTime * 3.5f) * 4f
            drawPickaxeVisual(
                style = engine.pickaxeStyle,
                pivot = Offset(w * 0.78f, h * 0.96f + bobY),
                sizePx = (h * 0.44f).coerceIn(130f, 240f),
                swingAngleDeg = swingRot,
                worldTime = engine.worldTime,
            )
        } else if (p.activeWeapon.type != WeaponType.UNARMED || p.hasMythicHammer) {
            drawFpvWeaponViewmodel(
                player = p,
                engine = engine,
                sprites = sprites,
                movingFrac = movingFrac,
                viewportW = w,
                viewportH = h,
            )
        }

        // 8. Soft floating Storm, X-Ray, Focus Charge & Fusion Sky vignettes
        if (xrayActive) {
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(Color.Transparent, KaosElectricCyan.copy(alpha = 0.24f)),
                    center = Offset(w * 0.5f, h * 0.5f),
                    radius = size.maxDimension * 0.68f,
                ),
            )
        } else if (p.isChargingFocus) {
            val pulse = 0.14f + 0.10f * sin(engine.worldTime * 18f)
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(Color.Transparent, KaosGoldBright.copy(alpha = pulse)),
                    center = Offset(w * 0.5f, h * 0.5f),
                    radius = size.maxDimension * 0.66f,
                ),
            )
        }
        if (inStorm) {
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(Color.Transparent, Color(0x552CE6FF)),
                    center = Offset(w * 0.5f, h * 0.5f),
                    radius = size.maxDimension * 0.7f,
                ),
            )
        }
        if (isDropping) {
            if (!isThirdPerson && engine.matchPhase == MatchPhase.SKYDIVING) {
                // First-person skydiving: contrail streams rushing straight from BOTH hands!
                drawHandContrails(
                    style = engine.contrailStyle,
                    leftHand = Offset(w * 0.14f, h * 0.90f),
                    rightHand = Offset(w * 0.86f, h * 0.90f),
                    worldTime = engine.worldTime,
                    scale = 1.65f,
                )
            }
            drawSpeedLines(
                engine.worldTime,
                1.35f,
                if (engine.parachuteDeployed && !engine.parachuteHeld) KaosDangerRed else engine.contrailStyle.primaryColor,
            )
        }
        if (engine.skyBeamFlash > 0f) {
            drawRect(Color.White.copy(alpha = (engine.skyBeamFlash / 1.6f).coerceIn(0f, 0.75f)))
        }
    }
}

private fun DrawScope.drawIndoorArenaCeiling(
    px: Float,
    angle: Float,
    worldTime: Float,
    horizonY: Float,
    arenaMap: com.example.model.ArenaMap,
) {
    val w = size.width
    val sideRatio = ((px - GameEngine.ARENA_LEFT) / (GameEngine.ARENA_RIGHT - GameEngine.ARENA_LEFT)).coerceIn(0f, 1f)
    val glowColor = lerp(arenaMap.ceilingGlowA, arenaMap.ceilingGlowB, sideRatio)
    // Structural ceiling trusses radiating toward vanishing point
    val cx = w * 0.5f
    val beamCount = 7
    for (i in 0..beamCount) {
        val frac = i / beamCount.toFloat()
        val topX = (frac * w + ((-angle * 220f) % (w / beamCount)))
        drawLine(
            color = Color(0xFF1E293B),
            start = Offset(topX, 0f),
            end = Offset(cx + (topX - cx) * 0.25f, horizonY),
            strokeWidth = 6f,
        )
    }
    // Horizontal glowing roof light ribs
    for (r in 1..4) {
        val ry = (r * r / 16f) * horizonY * 0.88f
        val pulse = 0.55f + 0.35f * sin(worldTime * 3.0f + r)
        drawLine(
            color = glowColor.copy(alpha = 0.28f * pulse),
            start = Offset(w * 0.12f, ry),
            end = Offset(w * 0.88f, ry),
            strokeWidth = 3f + r * 1.4f,
        )
        drawLine(
            color = Color.White.copy(alpha = 0.35f * pulse),
            start = Offset(w * 0.22f, ry),
            end = Offset(w * 0.78f, ry),
            strokeWidth = 1.5f,
        )
    }
}

private fun DrawScope.drawAerialDescentView(
    engine: GameEngine,
    sprites: FpvSprites,
    p: Combatant,
) {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    val cy = h * 0.5f
    val altFrac = (engine.altitudeMeters / 180f).coerceIn(0f, 1f)
    // Zoom smoothly from high above (0.34x) right down to ground level (1.02x)!
    val zoom = 0.34f + (1f - altFrac) * 0.68f
    val camX = if (engine.matchPhase == MatchPhase.AIRCRAFT_DROP) engine.aircraftX else p.x
    val camY = if (engine.matchPhase == MatchPhase.AIRCRAFT_DROP) engine.aircraftY else p.y

    // Deep sky/ocean backdrop beyond island
    drawRect(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFF0E7490), Color(0xFF082F49)),
            center = Offset(cx, cy),
            radius = size.maxDimension * 0.9f,
        )
    )

    translate(left = cx, top = cy) {
        scale(scale = zoom, pivot = Offset.Zero) {
            translate(left = -camX, top = -camY) {
                // Lush green island base + central painted map below!
                drawRect(
                    color = Color(0xFF15803D),
                    topLeft = Offset(GameEngine.ISLAND_MARGIN, GameEngine.ISLAND_MARGIN),
                    size = Size(GameEngine.WORLD_SIZE - GameEngine.ISLAND_MARGIN * 2f, GameEngine.WORLD_SIZE - GameEngine.ISLAND_MARGIN * 2f),
                )
                drawImage(
                    image = sprites.groundMap,
                    srcOffset = IntOffset.Zero,
                    srcSize = IntSize(sprites.groundMap.width, sprites.groundMap.height),
                    dstOffset = IntOffset(GameEngine.CORE_MAP_OFFSET.toInt(), GameEngine.CORE_MAP_OFFSET.toInt()),
                    dstSize = IntSize(GameEngine.CORE_MAP_SIZE.toInt(), GameEngine.CORE_MAP_SIZE.toInt()),
                )

                // Draw blue lakes, bridges & landmarks clearly visible from above
                engine.mapProps.forEach { prop ->
                    when (prop.kind) {
                        MapPropKind.WATER_LAKE, MapPropKind.OASIS_POOL -> {
                            drawOval(
                                color = Color(0xFF0EA5E9),
                                topLeft = Offset(prop.x - prop.radius, prop.y - prop.radius * 0.72f),
                                size = Size(prop.radius * 2f, prop.radius * 1.44f),
                            )
                        }
                        MapPropKind.WOOD_BRIDGE_H -> {
                            drawRect(Color(0xFFB45309), Offset(prop.x - prop.radius, prop.y - 44f), Size(prop.radius * 2f, 88f))
                        }
                        MapPropKind.WOOD_BRIDGE_V -> {
                            drawRect(Color(0xFFB45309), Offset(prop.x - 44f, prop.y - prop.radius), Size(88f, prop.radius * 2f))
                        }
                        MapPropKind.FOREST_TREE, MapPropKind.PINE_TREE -> {
                            drawCircle(Color(0xFF166534), prop.radius * 0.9f, Offset(prop.x, prop.y))
                            drawCircle(Color(0xFF22C55E), prop.radius * 0.62f, Offset(prop.x - 8f, prop.y - 8f))
                        }
                        else -> Unit
                    }
                }

                // Glowing chests below so players can steer directly toward loot!
                engine.chests.filter { !it.opened }.forEach { ch ->
                    val pulse = 0.6f + 0.4f * sin(engine.worldTime * 5f + ch.glowPhase)
                    drawCircle(KaosGoldBright.copy(alpha = 0.45f * pulse), 48f, Offset(ch.x, ch.y))
                    drawCircle(KaosGoldBright, 20f, Offset(ch.x, ch.y))
                }

                // Storm safe ring
                drawCircle(KaosElectricCyan.copy(alpha = 0.45f), engine.stormRadius, Offset(engine.stormCenterX, engine.stormCenterY), style = Stroke(width = 24f))

                // Other bots falling from above with shadows & parachutes!
                engine.combatants.forEach { bot ->
                    if (!bot.alive || bot.kind != EntityKind.BOT || bot.dropAltitude <= 0f) return@forEach
                    val bAlt = (bot.dropAltitude / 180f).coerceIn(0f, 1f)
                    val bScale = 1f + bAlt * 0.9f
                    val shadowOff = bAlt * 110f
                    drawCircle(Color(0x55000000), 22f, Offset(bot.x + shadowOff * 0.5f, bot.y + shadowOff))
                    val idx = (bot.id.hashCode() and 0x7fffffff) % sprites.botsRed.size
                    val spr = sprites.botsRed[idx]
                    val drawSz = 62f * bScale
                    drawImage(
                        image = spr,
                        srcOffset = IntOffset.Zero,
                        srcSize = IntSize(spr.width, spr.height),
                        dstOffset = IntOffset((bot.x - drawSz / 2f).toInt(), (bot.y - drawSz / 2f - bAlt * 65f).toInt()),
                        dstSize = IntSize(drawSz.toInt(), drawSz.toInt()),
                    )
                    if (bot.dropParachuteOpen) {
                        drawOval(
                            color = KaosDangerRed.copy(alpha = 0.9f),
                            topLeft = Offset(bot.x - 42f * bScale, bot.y - 54f * bScale - bAlt * 65f),
                            size = Size(84f * bScale, 44f * bScale),
                        )
                    }
                }

                // Ground drop shadow & glowing landing crosshair right under player
                if (engine.matchPhase == MatchPhase.SKYDIVING) {
                    val pulse = 0.7f + 0.3f * sin(engine.worldTime * 8f)
                    val targetR = 72f + altFrac * 90f
                    drawCircle(Color(0x45000000), 34f, Offset(p.x + altFrac * 60f, p.y + altFrac * 95f))
                    drawCircle(KaosElectricCyan.copy(alpha = 0.65f * pulse), targetR, Offset(p.x, p.y), style = Stroke(width = 8f))
                    drawCircle(KaosGoldBright, 16f, Offset(p.x, p.y))
                } else {
                    // Flight path dashed line for Sibertron plane!
                    drawLine(
                        color = KaosGoldBright.copy(alpha = 0.7f),
                        start = Offset(engine.aircraftStartX, engine.aircraftStartY),
                        end = Offset(engine.aircraftEndX, engine.aircraftEndY),
                        strokeWidth = 10f,
                    )
                }
            }
        }
    }

    // Center hovering skydiver OR Sibertron aircraft viewed from high above!
    if (engine.matchPhase == MatchPhase.AIRCRAFT_DROP) {
        val deg = (engine.aircraftAngle * 180.0 / PI).toFloat()
        rotate(degrees = deg, pivot = Offset(cx, cy)) {
            val wings = Path().apply {
                moveTo(cx + 24f, cy)
                lineTo(cx - 42f, cy - 108f)
                lineTo(cx - 72f, cy - 100f)
                lineTo(cx - 26f, cy)
                lineTo(cx - 72f, cy + 100f)
                lineTo(cx - 42f, cy + 108f)
                close()
            }
            drawPath(wings, Color(0xFF0284C7))
            drawPath(wings, KaosElectricCyan, style = Stroke(width = 4f))
            drawRoundRect(Color(0xFFE2E8F0), Offset(cx - 84f, cy - 28f), Size(168f, 56f), CornerRadius(28f, 28f))
            drawRoundRect(Color(0xFF0F172A), Offset(cx + 28f, cy - 18f), Size(32f, 36f), CornerRadius(8f, 8f))
            drawCircle(KaosDangerRed, 5.5f, Offset(cx + 44f, cy - 7f))
            drawCircle(KaosDangerRed, 5.5f, Offset(cx + 44f, cy + 7f))
            drawCircle(Color(0xFFF59E0B), 20f, Offset(cx - 90f, cy))
        }
    } else {
        // Steering tilt shows player clearly gliding in any direction!
        val tiltDeg = (engine.moveInputX * 22f).coerceIn(-24f, 24f)
        val bobY = sin(engine.worldTime * 11f) * 6f
        val heroScale = 1.0f + altFrac * 0.45f
        val heroSz = 86f * heroScale
        rotate(degrees = tiltDeg, pivot = Offset(cx, cy + bobY)) {
            // Energetic hand-contrail streams shooting from BOTH hands while skydiving from the plane!
            drawHandContrails(
                style = engine.contrailStyle,
                leftHand = Offset(cx - heroSz * 0.44f, cy - heroSz * 0.04f + bobY),
                rightHand = Offset(cx + heroSz * 0.44f, cy - heroSz * 0.04f + bobY),
                worldTime = engine.worldTime,
                scale = heroScale,
            )
            // Player diving sprite
            drawImage(
                image = sprites.playerBlue,
                srcOffset = IntOffset.Zero,
                srcSize = IntSize(sprites.playerBlue.width, sprites.playerBlue.height),
                dstOffset = IntOffset((cx - heroSz / 2f).toInt(), (cy - heroSz / 2f + bobY).toInt()),
                dstSize = IntSize(heroSz.toInt(), heroSz.toInt()),
            )
            // Custom selected Glider canopy directly above the skydiver
            if (engine.parachuteDeployed && engine.parachuteHeld) {
                drawGliderCanopy(
                    style = engine.gliderStyle,
                    cx = cx,
                    topY = cy - 92f * heroScale + bobY,
                    width = 166f * heroScale,
                    height = 82f * heroScale,
                    worldTime = engine.worldTime,
                )
            }
        }
        // Rush of high-altitude wind lines radiating outward from the falling player!
        val lineCol = if (engine.parachuteDeployed && !engine.parachuteHeld) KaosDangerRed else Color.White
        for (i in 0 until 16) {
            val a = i * (2f * PI.toFloat() / 16f) + sin(engine.worldTime * 2f + i) * 0.08f
            val r1 = ((engine.worldTime * 480f + i * 73f) % (size.maxDimension * 0.48f)) + 80f
            val r2 = r1 + (if (engine.parachuteHeld) 48f else 95f)
            drawLine(
                color = lineCol.copy(alpha = 0.28f),
                start = Offset(cx + cos(a) * r1, cy + sin(a) * r1),
                end = Offset(cx + cos(a) * r2, cy + sin(a) * r2),
                strokeWidth = if (engine.parachuteHeld) 2.5f else 4f,
                cap = StrokeCap.Round,
            )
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
        MapZone.BLUE_WAVE_CASTLE -> ZonePalette(Color(0xFF0284C7), Color(0xFF38BDF8), Color(0xFF16A34A), Color(0xFF4ADE80), Color(0xFFBAE6FD))
        MapZone.WAVE_STADIUM -> ZonePalette(Color(0xFF0284C7), Color(0xFF7DD3FC), Color(0xFF16A34A), Color(0xFF4ADE80), Color(0xFFBAE6FD))
        MapZone.BLUE_ENERGY_STATIONS -> ZonePalette(Color(0xFF0E7490), Color(0xFF22D3EE), Color(0xFF10B981), Color(0xFF34D399), Color(0xFF99F6E4))
        MapZone.TIGER_STRONGHOLD -> ZonePalette(Color(0xFF78350F), Color(0xFFF59E0B), Color(0xFF15803D), Color(0xFFD97706), Color(0xFFFDE68A))
        MapZone.GREEN_FOREST -> ZonePalette(Color(0xFF0EA5E9), Color(0xFF7DD3FC), Color(0xFF16A34A), Color(0xFF4ADE80), Color(0xFFBBF7D0))
        MapZone.DESERT_DUNES -> ZonePalette(Color(0xFF0284C7), Color(0xFFFBBF24), Color(0xFFD97706), Color(0xFFFCD34D), Color(0xFFFEF3C7))
        MapZone.ANCIENT_RUINS -> ZonePalette(Color(0xFF0E7490), Color(0xFF38BDF8), Color(0xFF1E3A5F), Color(0xFF14B8A6), Color(0xFFBAE6FD))
    }
}

private fun DrawScope.drawScrollingSky(angle: Float, worldTime: Float, horizonY: Float, inStorm: Boolean) {
    val wrap = size.width * 2f
    val sunX = (((-angle / (2f * PI.toFloat())) * wrap + size.width * 0.5f) % wrap + wrap) % wrap - size.width * 0.5f
    val sunY = horizonY * 0.32f
    if (sunX > -160f && sunX < size.width + 160f) {
        val sunColor = if (inStorm) KaosElectricCyan else KaosGoldBright
        // Volumetric diagonal sun rays
        if (!inStorm) {
            for (r in -2..2) {
                val raySpread = r * 88f + sin(worldTime * 0.5f + r) * 14f
                drawLine(
                    color = sunColor.copy(alpha = 0.08f),
                    start = Offset(sunX, sunY),
                    end = Offset(sunX + raySpread * 2.2f, horizonY + 12f),
                    strokeWidth = 28f - abs(r) * 3f,
                )
            }
        }
        drawCircle(
            brush = Brush.radialGradient(listOf(sunColor.copy(alpha = 0.72f), sunColor.copy(alpha = 0.16f), Color.Transparent), Offset(sunX, sunY), 135f),
            radius = 135f,
            center = Offset(sunX, sunY),
        )
        drawCircle(Color.White.copy(alpha = 0.95f), 26f, Offset(sunX, sunY))
    }

    // Soft distant mountain silhouette along the horizon for richer parallax depth
    val mountainColor = if (inStorm) Color(0xFF0A2A43).copy(alpha = 0.55f) else Color(0xFF0F3D5E).copy(alpha = 0.24f)
    val mtSpan = 220f
    val mtOffset = ((-angle * 210f) % mtSpan + mtSpan) % mtSpan
    var mx = -mtSpan + mtOffset
    var idx = 0
    while (mx < size.width + mtSpan) {
        val peakH = 26f + ((idx * 37) % 34)
        drawOval(
            color = mountainColor,
            topLeft = Offset(mx, horizonY - peakH * 0.68f),
            size = Size(mtSpan * 1.15f, peakH * 1.5f),
        )
        mx += mtSpan * 0.78f
        idx++
    }

    // Layered sunlit drifting clouds
    val cloudTint = if (inStorm) Color(0xFF38BDF8).copy(alpha = 0.15f) else Color.White.copy(alpha = 0.26f)
    for (i in 0 until 7) {
        val rawX = ((i * 290f + worldTime * (12f + (i % 4) * 3.5f) - angle * (220f + (i % 2) * 55f)) % (size.width + 320f) + (size.width + 320f)) % (size.width + 320f) - 160f
        val cy = horizonY * (0.16f + (i % 3) * 0.16f)
        val cw = 130f + (i % 4) * 26f
        // Warm shadow belly
        drawOval(Color(0xFF0F172A).copy(alpha = if (inStorm) 0.16f else 0.06f), Offset(rawX + 6f, cy + 8f), Size(cw, 28f))
        drawOval(cloudTint, Offset(rawX, cy), Size(cw, 34f))
        drawOval(cloudTint.copy(alpha = cloudTint.alpha * 0.78f), Offset(rawX + cw * 0.2f, cy - 13f), Size(cw * 0.64f, 28f))
    }

    // Crisp luminous horizon atmospheric band
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(Color.Transparent, (if (inStorm) KaosElectricCyan else Color.White).copy(alpha = 0.18f)),
            startY = (horizonY - 34f).coerceAtLeast(0f),
            endY = horizonY + 8f,
        ),
        topLeft = Offset(0f, (horizonY - 34f).coerceAtLeast(0f)),
        size = Size(size.width, 42f),
    )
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
    val phase = ((px * cos(angle) + py * sin(angle)) / 120f) % 1f
    val stripeColor = lerp(groundFar, groundNear, 0.35f).copy(alpha = 0.28f)
    val bandTint = lerp(groundNear, Color.Black, 0.22f).copy(alpha = 0.09f)
    for (i in 0..9) {
        val t0 = (i + (1f - phase)) / 10f
        val t1 = (i + 0.5f + (1f - phase)) / 10f
        val y0 = horizonY + floorH * (t0 * t0)
        val y1 = (horizonY + floorH * (t1 * t1)).coerceAtMost(size.height)
        if (i % 2 == 0 && y1 > y0) {
            drawRect(color = bandTint, topLeft = Offset(0f, y0), size = Size(size.width, y1 - y0))
        }
        drawLine(stripeColor, Offset(0f, y0), Offset(size.width, y0), strokeWidth = 1.6f + t0 * 2.8f)
    }
    // Subtle converging ground rays
    val panShift = ((angle * 160f) % 120f)
    for (i in -5..5) {
        val bottomX = size.width * 0.5f + i * 220f - panShift
        drawLine(
            color = stripeColor.copy(alpha = 0.16f),
            start = Offset(size.width * 0.5f, horizonY),
            end = Offset(bottomX, size.height),
            strokeWidth = 1.8f,
        )
    }
    // Soft sun-lit floor sheen near horizon
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(Color.White.copy(alpha = 0.12f), Color.Transparent),
            startY = horizonY,
            endY = (horizonY + floorH * 0.25f).coerceAtMost(size.height),
        ),
        topLeft = Offset(0f, horizonY),
        size = Size(size.width, (floorH * 0.25f).coerceAtLeast(1f)),
    )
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
    val inClutch = p.hp <= p.maxHp * 0.45f || engine.combatants.count { it.alive } <= 3
    when {
        p.hasMythicHammer -> {
            val spin = engine.worldTime * 110f
            drawArc(KaosElectricCyan, spin, 110f, false, Offset(cx - 28f, cy - 28f), Size(56f, 56f), style = Stroke(3.6f, cap = StrokeCap.Round))
            drawArc(KaosGoldBright, spin + 180f, 110f, false, Offset(cx - 28f, cy - 28f), Size(56f, 56f), style = Stroke(3.6f, cap = StrokeCap.Round))
            drawCircle(KaosGoldBright, 5.5f, Offset(cx, cy))
        }
        type == WeaponType.LEGENDARY_MINIGUN -> {
            val spin = engine.worldTime * 190f
            for (k in 0 until 6) {
                drawArc(
                    if (k % 2 == 0) KaosGoldBright else KaosElectricCyan,
                    spin + k * 60f,
                    36f,
                    false,
                    Offset(cx - 38f, cy - 38f),
                    Size(76f, 76f),
                    style = Stroke(4.2f, cap = StrokeCap.Round),
                )
            }
            drawCircle(KaosGoldBright, 5.2f, Offset(cx, cy))
        }
        type == WeaponType.ELECTRIC_AR -> {
            val pulse = 0.85f + 0.15f * sin(engine.worldTime * 16f)
            val r = 28f * pulse
            rotate(degrees = 45f, pivot = Offset(cx, cy)) {
                drawRect(KaosElectricCyan, Offset(cx - r, cy - r), Size(r * 2f, r * 2f), style = Stroke(2.6f))
            }
            drawLine(Color.White, Offset(cx - 40f, cy), Offset(cx - 10f, cy), 2f)
            drawLine(Color.White, Offset(cx + 10f, cy), Offset(cx + 40f, cy), 2f)
            drawLine(Color.White, Offset(cx, cy - 40f), Offset(cx, cy - 10f), 2f)
            drawLine(Color.White, Offset(cx, cy + 10f), Offset(cx, cy + 40f), 2f)
            drawCircle(KaosElectricCyan, 4.2f, Offset(cx, cy))
        }
        type == WeaponType.LASER_BOW -> {
            val r = 24f
            rotate(degrees = 45f, pivot = Offset(cx, cy)) {
                drawRect(KaosElectricCyan, Offset(cx - r, cy - r), Size(r * 2f, r * 2f), style = Stroke(2.4f))
            }
            drawLine(KaosElectricCyan.copy(alpha = 0.85f), Offset(cx - 38f, cy), Offset(cx - 10f, cy), 2f)
            drawLine(KaosElectricCyan.copy(alpha = 0.85f), Offset(cx + 10f, cy), Offset(cx + 38f, cy), 2f)
            drawCircle(Color.White, 4f, Offset(cx, cy))
        }
        type == WeaponType.PLASMA_CANNON -> {
            val pulse = 0.85f + 0.15f * sin(engine.worldTime * 11f)
            val r = 32f * pulse
            drawCircle(Color(0x28A855F7), r, Offset(cx, cy))
            drawCircle(Color(0xFFC084FC), r, Offset(cx, cy), style = Stroke(3.4f))
            drawCircle(KaosElectricCyan, r * 0.56f, Offset(cx, cy), style = Stroke(2.2f))
            drawCircle(Color.White, 4.5f, Offset(cx, cy))
        }
        type == WeaponType.LAST_BREATH_PISTOL -> {
            val pulse = if (inClutch) 4f * sin(engine.worldTime * 14f) else 0f
            val r = 18f + pulse
            drawCircle(Color(0x55FFB703), r + 8f, Offset(cx, cy))
            drawCircle(Color(0xFFFF3B30), r, Offset(cx, cy), style = Stroke(2.8f))
            drawCircle(KaosGoldBright, 4.8f, Offset(cx, cy))
            drawLine(Color(0xFFFF3B30), Offset(cx - r - 12f, cy), Offset(cx - 8f, cy), 2.4f, cap = StrokeCap.Round)
            drawLine(Color(0xFFFF3B30), Offset(cx + 8f, cy), Offset(cx + r + 12f, cy), 2.4f, cap = StrokeCap.Round)
            drawLine(Color(0xFFFF3B30), Offset(cx, cy - r - 12f), Offset(cx, cy - 8f), 2.4f, cap = StrokeCap.Round)
            drawLine(Color(0xFFFF3B30), Offset(cx, cy + 8f), Offset(cx, cy + r + 12f), 2.4f, cap = StrokeCap.Round)
        }
        type == WeaponType.BURST_AR || type == WeaponType.SILENT_SNIPER -> {
            // Optical Rifle Scope with fine ticks & 3-round burst dots
            drawCircle(Color(0x33071120), 42f, Offset(cx, cy))
            drawCircle(Color(0xBB071120), 42f, Offset(cx, cy), style = Stroke(6.5f))
            drawCircle(Color.White.copy(alpha = 0.88f), 39f, Offset(cx, cy), style = Stroke(1.6f))
            drawLine(Color(0xFFEF4444).copy(alpha = 0.9f), Offset(cx - 38f, cy), Offset(cx - 8f, cy), 1.8f)
            drawLine(Color(0xFFEF4444).copy(alpha = 0.9f), Offset(cx + 8f, cy), Offset(cx + 38f, cy), 1.8f)
            drawLine(Color(0xFFEF4444).copy(alpha = 0.9f), Offset(cx, cy - 38f), Offset(cx, cy - 8f), 1.8f)
            drawLine(Color(0xFFEF4444).copy(alpha = 0.9f), Offset(cx, cy + 8f), Offset(cx, cy + 38f), 1.8f)
            for (tick in listOf(-22f, -14f, 14f, 22f)) {
                drawLine(Color.White.copy(alpha = 0.7f), Offset(cx + tick, cy - 4f), Offset(cx + tick, cy + 4f), 1.3f)
                drawLine(Color.White.copy(alpha = 0.7f), Offset(cx - 4f, cy + tick), Offset(cx + 4f, cy + tick), 1.3f)
            }
            drawCircle(Color(0xFFFF3B30), 3.6f, Offset(cx, cy))
            if (type.burstCount > 1) {
                for (i in 0 until type.burstCount) {
                    drawCircle(KaosGoldBright, 3.6f, Offset(cx + (i - 1) * 12f, cy + 52f))
                }
            }
        }
        type == WeaponType.PUMP_SHOTGUN || type == WeaponType.TACTICAL_SHOTGUN -> {
            // Wide Orange Buckshot Spread Zone with 8 pellet indicators
            val r = 34f
            drawCircle(Color(0x22F59E0B), r, Offset(cx, cy))
            drawCircle(Color(0xFFF59E0B).copy(alpha = 0.92f), r, Offset(cx, cy), style = Stroke(2.8f))
            for (i in 0 until 8) {
                val a = i * (PI / 4.0).toFloat()
                drawCircle(Color(0xFFFBBF24), 2.8f, Offset(cx + cos(a) * 17f, cy + sin(a) * 17f))
            }
            for (i in 0 until 4) {
                val a = i * (PI / 2.0).toFloat()
                drawLine(Color(0xFFF59E0B), Offset(cx + cos(a) * (r - 5f), cy + sin(a) * (r - 5f)), Offset(cx + cos(a) * (r + 8f), cy + sin(a) * (r + 8f)), 2.4f, cap = StrokeCap.Round)
            }
            drawCircle(Color(0xFFF59E0B), 3.8f, Offset(cx, cy))
        }
        else -> {
            // Dual Cyan SMG Tracking Reticle with dynamic rapid-fire bloom
            val bloom = if (engine.isFiring) 7f + 4f * sin(engine.worldTime * 26f) else 0f
            val r = 21f + bloom
            drawCircle(KaosElectricCyan.copy(alpha = 0.9f), r, Offset(cx, cy), style = Stroke(2.4f))
            drawCircle(KaosElectricCyan.copy(alpha = 0.45f), r + 7f, Offset(cx, cy), style = Stroke(1.3f))
            for (i in 0 until 4) {
                val a = i * (PI / 2.0).toFloat()
                drawLine(KaosElectricCyan, Offset(cx + cos(a) * 9f, cy + sin(a) * 9f), Offset(cx + cos(a) * (r + 11f), cy + sin(a) * (r + 11f)), 2.0f, cap = StrokeCap.Round)
            }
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
    val isGlowingVec = !player.hasMythicHammer && activeW.type.isLegendaryGlowingWeapon()
    val bobX = sin(engine.worldTime * 7f) * 12f * movingFrac.coerceAtMost(1f)
    val bobY = abs(cos(engine.worldTime * 7f)) * 10f * movingFrac.coerceAtMost(1f)
    val swayX = -engine.fpvTurnVelocity * 28f
    val kick = engine.fpvRecoilKick
    val kickY = kick * 32f
    val kickX = kick * 20f
    val kickRot = kick * 13f

    if (isGlowingVec) {
        val baseX = viewportW * 0.72f + bobX + swayX + kickX
        val baseY = viewportH * 0.72f + bobY + kickY
        val vecScale = (viewportH / (if (activeW.type == WeaponType.LEGENDARY_MINIGUN) 175f else 205f)).coerceIn(1.5f, 3.6f)

        if (activeW.type == WeaponType.LASER_BOW) {
            drawLine(KaosElectricCyan.copy(alpha = 0.55f), Offset(baseX - 30f * vecScale, baseY - 12f * vecScale), Offset(viewportW * 0.5f, viewportH * 0.48f), 6f, cap = StrokeCap.Round)
            drawLine(Color.White, Offset(baseX - 30f * vecScale, baseY - 12f * vecScale), Offset(viewportW * 0.5f, viewportH * 0.48f), 2f, cap = StrokeCap.Round)
        }
        if (engine.fpvMuzzleFlashTimer > 0f) {
            val fCol = when (activeW.type) {
                WeaponType.PLASMA_CANNON -> Color(0xFFC084FC)
                WeaponType.LEGENDARY_MINIGUN -> KaosGoldBright
                WeaponType.CLOSE_SHOTGUN -> Color(0xFFF97316)
                else -> KaosElectricCyan
            }
            val fRad = if (activeW.type == WeaponType.CLOSE_SHOTGUN || activeW.type == WeaponType.LEGENDARY_MINIGUN) 64f else 48f
            drawCircle(fCol.copy(alpha = 0.78f), fRad, Offset(baseX - 42f * vecScale, baseY - 12f * vecScale))
            drawCircle(Color.White, fRad * 0.42f, Offset(baseX - 42f * vecScale, baseY - 12f * vecScale))
        }
        rotate(degrees = -12f + kickRot, pivot = Offset(baseX, baseY)) {
            drawContext.canvas.save()
            drawContext.canvas.scale(-1f, 1f)
            val rot = when (activeW.type) {
                WeaponType.LEGENDARY_MINIGUN -> -4f
                WeaponType.LASER_BOW -> -14f
                else -> -8f
            }
            drawCustomWeaponVector(activeW.type, -baseX, baseY, vecScale, engine.worldTime, rotationDeg = rot)
            drawContext.canvas.restore()
        }
        return
    }

    val bmp = if (player.hasMythicHammer) sprites.hammerFused
    else weaponDrawableRes(activeW.type, activeW.rarity)?.let { sprites.weapons[it] }
    if (bmp == null) return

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

    // Muzzle flash star (twin flash when Double Fire 2x is active!)
    if (engine.fpvMuzzleFlashTimer > 0f && !activeW.type.isConsumable) {
        val fx = baseX - drawW * 0.30f
        val fy = baseY - drawH * 0.14f
        if (player.doubleFireTimer > 0f) {
            drawCircle(Color(0xFFFF9F1C).copy(alpha = 0.78f), 42f, Offset(fx - 12f, fy - 10f))
            drawCircle(KaosGoldBright.copy(alpha = 0.85f), 42f, Offset(fx + 14f, fy + 10f))
            drawCircle(Color.White, 19f, Offset(fx - 12f, fy - 10f))
            drawCircle(Color.White, 19f, Offset(fx + 14f, fy + 10f))
        } else {
            drawCircle(KaosGoldBright.copy(alpha = 0.75f), 46f, Offset(fx, fy))
            drawCircle(Color.White, 22f, Offset(fx, fy))
        }
    }

    // Charging / Mythic / Golden aura + crackling lightning arcs behind held weapon
    if (player.hasMythicHammer || player.hasGoldenSkin || player.isChargingFocus || player.doubleFireTimer > 0f || player.focusEnergy >= 100f) {
        val glow = when {
            player.hasMythicHammer -> KaosElectricCyan
            player.isChargingFocus || player.focusEnergy >= 100f -> KaosGoldBright
            player.doubleFireTimer > 0f -> Color(0xFFFF9F1C)
            else -> KaosGoldBright
        }
        drawCircle(
            brush = Brush.radialGradient(listOf(glow.copy(alpha = 0.56f), Color.Transparent), Offset(baseX, baseY), drawW * 0.62f),
            radius = drawW * 0.62f,
            center = Offset(baseX, baseY),
        )
        if (player.isChargingFocus || player.hasMythicHammer || player.focusEnergy >= 100f) {
            val arcCol = if (player.hasMythicHammer) KaosElectricCyan else KaosGoldBright
            for (k in 0 until 4) {
                val baseA = engine.worldTime * 8f + k * (PI.toFloat() / 2f)
                val r1 = drawW * 0.24f
                val r2 = drawW * 0.44f
                val midA = baseA + 0.28f * sin(engine.worldTime * 22f + k)
                val path = Path().apply {
                    moveTo(baseX + cos(baseA) * r1, baseY + sin(baseA) * r1)
                    lineTo(baseX + cos(midA) * ((r1 + r2) * 0.5f), baseY + sin(midA) * ((r1 + r2) * 0.5f))
                    lineTo(baseX + cos(baseA + 0.22f) * r2, baseY + sin(baseA + 0.22f) * r2)
                }
                drawPath(path, arcCol.copy(alpha = 0.9f), style = Stroke(width = 3.5f, cap = StrokeCap.Round))
                drawPath(path, Color.White.copy(alpha = 0.8f), style = Stroke(width = 1.4f, cap = StrokeCap.Round))
            }
        }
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

package com.example.ui.components

import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.example.R
import com.example.engine.GameEngine
import com.example.model.Combatant
import com.example.model.EntityKind
import com.example.model.GameMode
import com.example.model.MapPropKind
import com.example.model.MatchPhase
import com.example.model.TeamId
import com.example.model.WeaponType
import com.example.ui.theme.KaosDangerRed
import com.example.ui.theme.KaosElectricCyan
import com.example.ui.theme.KaosGold
import com.example.ui.theme.KaosGoldBright
import com.example.ui.theme.KaosShieldBlue
import com.example.ui.theme.KaosTigerYellow
import com.example.ui.weaponDrawableRes
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun ArenaCanvas(
    engine: GameEngine,
    frameTick: Long,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    // Load the hand-painted island ground AND every transparent custom sprite provided by the user!
    val sprites = remember(context) {
        val r = context.resources
        val weaponBitmaps = mutableMapOf<Int, ImageBitmap>()
        WeaponType.entries.forEach { wt ->
            weaponDrawableRes(wt)?.let { resId ->
                weaponBitmaps.getOrPut(resId) { ImageBitmap.imageResource(r, resId) }
            }
        }
        ArenaSprites(
            groundMap = ImageBitmap.imageResource(r, R.drawable.img_arena_ground_1797733704385),
            chestClosed = ImageBitmap.imageResource(r, R.drawable.sprite_chest_closed),
            chestOpened = ImageBitmap.imageResource(r, R.drawable.sprite_chest_opened),
            hammerBlue = ImageBitmap.imageResource(r, R.drawable.sprite_hammer_blue),
            hammerBlack = ImageBitmap.imageResource(r, R.drawable.sprite_hammer_black),
            hammerFused = ImageBitmap.imageResource(r, R.drawable.sprite_hammer_fused),
            playerBlue = ImageBitmap.imageResource(r, R.drawable.sprite_player_blue),
            botsRed = listOf(
                ImageBitmap.imageResource(r, R.drawable.sprite_bot_red_1),
                ImageBitmap.imageResource(r, R.drawable.sprite_bot_red_2),
                ImageBitmap.imageResource(r, R.drawable.sprite_bot_red_3),
            ),
            bossTiger = ImageBitmap.imageResource(r, R.drawable.sprite_boss_tiger),
            weapons = weaponBitmaps,
        )
    }

    val version = frameTick

    Canvas(modifier = modifier.fillMaxSize()) {
        if (version < 0L) return@Canvas

        val shakeX = if (engine.screenShake > 0.2f) (Random.nextFloat() - 0.5f) * engine.screenShake else 0f
        val shakeY = if (engine.screenShake > 0.2f) (Random.nextFloat() - 0.5f) * engine.screenShake else 0f

        val isDropping = engine.matchPhase == MatchPhase.AIRCRAFT_DROP || engine.matchPhase == MatchPhase.SKYDIVING
        val altFrac = if (isDropping) (engine.altitudeMeters / 180f).coerceIn(0f, 1f) else 0f
        val zoom = if (isDropping) (0.36f + (1f - altFrac) * 0.64f) else 1f
        val offsetX = size.width / 2f - engine.cameraX + shakeX
        val offsetY = size.height / 2f - engine.cameraY + shakeY
        val isIndoor = engine.gameMode == GameMode.TEAM_ARENA

        // Deep turquoise ocean fill (or enclosed dark arena backdrop)
        drawRect(
            brush = Brush.radialGradient(
                colors = if (isIndoor) listOf(Color(0xFF0F172A), Color(0xFF020617)) else listOf(Color(0xFF0E7490), Color(0xFF082F49)),
                center = center,
                radius = size.maxDimension * 0.9f,
            )
        )

        scale(scale = zoom, pivot = center) {
        translate(left = offsetX, top = offsetY) {
            if (isIndoor) {
                drawIndoorTeamArenaFloor(engine.worldTime, engine.arenaMap)
            } else {
                // 1. Massive 5x Biome World Terrain (Green Forest / Ancient Ruins / Desert Dunes) + Central Painted Arena!
                drawOuterBiomeTerrain(engine.worldTime)

                drawImage(
                    image = sprites.groundMap,
                    srcOffset = IntOffset.Zero,
                    srcSize = IntSize(sprites.groundMap.width, sprites.groundMap.height),
                    dstOffset = IntOffset(GameEngine.CORE_MAP_OFFSET.toInt(), GameEngine.CORE_MAP_OFFSET.toInt()),
                    dstSize = IntSize(GameEngine.CORE_MAP_SIZE.toInt(), GameEngine.CORE_MAP_SIZE.toInt()),
                )
                // Soft feathered border frame around the central painted island so it blends into the 3 outer biomes
                drawRoundRect(
                    color = Color(0x552CE6FF),
                    topLeft = Offset(GameEngine.CORE_MAP_OFFSET - 8f, GameEngine.CORE_MAP_OFFSET - 8f),
                    size = Size(GameEngine.CORE_MAP_SIZE + 16f, GameEngine.CORE_MAP_SIZE + 16f),
                    cornerRadius = CornerRadius(48f, 48f),
                    style = Stroke(width = 16f),
                )
            }

            // 1b. Culled Biome Props — Layer A: Ground-level Water Lakes, Oases & Wooden Bridges (drawn beneath characters!)
            val viewLeft = engine.cameraX - size.width * 0.65f - 320f
            val viewRight = engine.cameraX + size.width * 0.65f + 320f
            val viewTop = engine.cameraY - size.height * 0.65f - 320f
            val viewBottom = engine.cameraY + size.height * 0.65f + 320f

            // First pass: Shimmering Blue Water Lakes & Desert Oases
            engine.mapProps.forEach { prop ->
                if (prop.x < viewLeft || prop.x > viewRight || prop.y < viewTop || prop.y > viewBottom) return@forEach
                when (prop.kind) {
                    MapPropKind.WATER_LAKE -> drawAnimatedWaterLake(prop.x, prop.y, prop.radius, engine.worldTime, prop.variant)
                    MapPropKind.OASIS_POOL -> drawAnimatedOasisPool(prop.x, prop.y, prop.radius, engine.worldTime, prop.variant)
                    else -> {}
                }
            }

            // Second pass: Wooden Plank Bridges crossing OVER the blue lakes!
            engine.mapProps.forEach { prop ->
                if (prop.x < viewLeft || prop.x > viewRight || prop.y < viewTop || prop.y > viewBottom) return@forEach
                when (prop.kind) {
                    MapPropKind.WOOD_BRIDGE_H -> drawWoodenBridge(prop.x, prop.y, prop.radius, horizontal = true)
                    MapPropKind.WOOD_BRIDGE_V -> drawWoodenBridge(prop.x, prop.y, prop.radius, horizontal = false)
                    else -> {}
                }
            }

            // Third pass: Elevated Nature Props (Oak Trees, Pine Trees, Boulders, Dunes, Ruin Pillars)
            engine.mapProps.forEach { prop ->
                if (prop.x < viewLeft || prop.x > viewRight || prop.y < viewTop || prop.y > viewBottom) return@forEach
                when (prop.kind) {
                    MapPropKind.FOREST_TREE -> {
                        val sway = sin(engine.worldTime * 1.8f + prop.variant * 1.3f) * 3.5f
                        drawOval(
                            color = Color(0x45000000),
                            topLeft = Offset(prop.x - prop.radius * 0.96f + 12f, prop.y - prop.radius * 0.64f + 16f),
                            size = Size(prop.radius * 1.92f, prop.radius * 1.38f),
                        )
                        drawCircle(Color(0xFF14532D), prop.radius * 1.02f, Offset(prop.x + sway * 0.3f, prop.y + 2f))
                        drawCircle(Color(0xFF15803D), prop.radius * 0.96f, Offset(prop.x + sway * 0.4f, prop.y))
                        drawCircle(Color(0xFF22C55E), prop.radius * 0.76f, Offset(prop.x - prop.radius * 0.14f + sway, prop.y - prop.radius * 0.14f))
                        drawCircle(Color(0xFF86EFAC), prop.radius * 0.38f, Offset(prop.x - prop.radius * 0.25f + sway, prop.y - prop.radius * 0.24f))
                        drawCircle(Color(0xFFFEF08A).copy(alpha = 0.22f), prop.radius * 0.22f, Offset(prop.x - prop.radius * 0.32f + sway, prop.y - prop.radius * 0.32f))
                    }
                    MapPropKind.PINE_TREE -> {
                        val sway = sin(engine.worldTime * 1.6f + prop.variant * 1.7f) * 2.8f
                        drawOval(
                            color = Color(0x42000000),
                            topLeft = Offset(prop.x - prop.radius * 0.82f + 12f, prop.y - prop.radius * 0.54f + 16f),
                            size = Size(prop.radius * 1.64f, prop.radius * 1.16f),
                        )
                        drawCircle(Color(0xFF064E3B), prop.radius * 0.92f, Offset(prop.x + sway * 0.2f, prop.y + 2f))
                        drawCircle(Color(0xFF065F46), prop.radius * 0.86f, Offset(prop.x + sway * 0.3f, prop.y))
                        drawCircle(Color(0xFF059669), prop.radius * 0.64f, Offset(prop.x + sway * 0.6f, prop.y - prop.radius * 0.08f))
                        drawCircle(Color(0xFF10B981), prop.radius * 0.42f, Offset(prop.x - prop.radius * 0.08f + sway, prop.y - prop.radius * 0.14f))
                        drawCircle(Color(0xFF6EE7B7), prop.radius * 0.20f, Offset(prop.x - prop.radius * 0.13f + sway, prop.y - prop.radius * 0.19f))
                        drawCircle(Color(0xFFECFDF5).copy(alpha = 0.55f), prop.radius * 0.09f, Offset(prop.x - prop.radius * 0.18f + sway, prop.y - prop.radius * 0.22f))
                    }
                    MapPropKind.BOULDER_ROCK -> {
                        drawOval(
                            color = Color(0x40000000),
                            topLeft = Offset(prop.x - prop.radius * 1.02f + 8f, prop.y - prop.radius * 0.65f + 10f),
                            size = Size(prop.radius * 2.04f, prop.radius * 1.4f),
                        )
                        drawOval(
                            color = Color(0xFF475569),
                            topLeft = Offset(prop.x - prop.radius * 0.96f, prop.y - prop.radius * 0.72f),
                            size = Size(prop.radius * 1.92f, prop.radius * 1.44f),
                        )
                        drawOval(
                            color = Color(0xFF94A3B8),
                            topLeft = Offset(prop.x - prop.radius * 0.72f, prop.y - prop.radius * 0.62f),
                            size = Size(prop.radius * 1.25f, prop.radius * 0.86f),
                        )
                        drawOval(
                            color = Color(0xFFCBD5E1).copy(alpha = 0.7f),
                            topLeft = Offset(prop.x - prop.radius * 0.5f, prop.y - prop.radius * 0.5f),
                            size = Size(prop.radius * 0.56f, prop.radius * 0.34f),
                        )
                    }
                    MapPropKind.DESERT_DUNE -> {
                        drawOval(
                            color = Color(0x55B45309),
                            topLeft = Offset(prop.x - prop.radius * 1.25f, prop.y - prop.radius * 0.55f + 8f),
                            size = Size(prop.radius * 2.5f, prop.radius * 1.1f),
                        )
                        drawOval(
                            brush = Brush.linearGradient(
                                colors = listOf(Color(0xFFFEF08A), Color(0xFFF59E0B)),
                                start = Offset(prop.x - prop.radius, prop.y - prop.radius * 0.4f),
                                end = Offset(prop.x + prop.radius, prop.y + prop.radius * 0.4f),
                            ),
                            topLeft = Offset(prop.x - prop.radius * 1.2f, prop.y - prop.radius * 0.5f),
                            size = Size(prop.radius * 2.4f, prop.radius),
                        )
                    }
                    MapPropKind.RUIN_PILLAR -> {
                        val glowPulse = 0.55f + 0.45f * sin(engine.worldTime * 3.8f + prop.variant)
                        drawCircle(Color(0x332CE6FF).copy(alpha = 0.25f * glowPulse), prop.radius * 1.55f, Offset(prop.x, prop.y))
                        drawCircle(Color(0x66000000), prop.radius * 1.05f, Offset(prop.x + 6f, prop.y + 8f))
                        drawCircle(Color(0xFF334155), prop.radius, Offset(prop.x, prop.y))
                        drawCircle(Color(0xFF64748B), prop.radius * 0.78f, Offset(prop.x, prop.y), style = Stroke(width = 3f))
                        drawCircle(KaosElectricCyan.copy(alpha = 0.85f * glowPulse), prop.radius * 0.32f, Offset(prop.x, prop.y))
                    }
                    MapPropKind.WATER_LAKE, MapPropKind.OASIS_POOL, MapPropKind.WOOD_BRIDGE_H, MapPropKind.WOOD_BRIDGE_V -> {}
                }
            }

            // Subtle drifting island wind streaks across the huge 5x world
            for (i in 0 until 14) {
                val wx = ((i * 440f + engine.worldTime * 95f) % GameEngine.WORLD_SIZE)
                val wy = ((i * 390f + sin(engine.worldTime * 0.7f + i) * 55f) % GameEngine.WORLD_SIZE)
                drawLine(
                    color = Color.White.copy(alpha = 0.16f),
                    start = Offset(wx, wy),
                    end = Offset(wx + 78f, wy + 12f),
                    strokeWidth = 3f,
                    cap = StrokeCap.Round,
                )
            }

            // 2. Dynamic zone lighting overlays matching painted landmarks
            drawDynamicPitBarrier(engine)
            drawEnergyTowerGlows(engine)
            drawTigerBraziers(engine.worldTime)

            // 3. Upgrade Benches (sleek glowing anvil beacons)
            engine.benches.forEach { bench ->
                val ready = bench.cooldownTimer <= 0f
                val glow = if (ready) KaosElectricCyan else Color.Gray
                val pulse = 0.5f + 0.5f * sin(engine.worldTime * 4f)
                drawCircle(glow.copy(alpha = if (ready) 0.28f + pulse * 0.14f else 0.1f), 46f, Offset(bench.x, bench.y))
                drawRoundRect(Color(0x77000000), Offset(bench.x - 24f + 4f, bench.y - 18f + 6f), Size(48f, 36f), CornerRadius(9f, 9f))
                drawRoundRect(
                    brush = Brush.linearGradient(listOf(Color(0xFF1E3A8A), Color(0xFF0F172A)), Offset(bench.x - 24f, bench.y - 18f), Offset(bench.x + 24f, bench.y + 18f)),
                    topLeft = Offset(bench.x - 24f, bench.y - 18f),
                    size = Size(48f, 36f),
                    cornerRadius = CornerRadius(9f, 9f),
                )
                drawRoundRect(glow, Offset(bench.x - 24f, bench.y - 18f), Size(48f, 36f), CornerRadius(9f, 9f), style = Stroke(width = 3f))
                drawCircle(KaosGoldBright, 9f, Offset(bench.x, bench.y))
                drawCircle(Color.White, 4f, Offset(bench.x, bench.y))
            }

            // 4. User-provided QUIZ CHESTS (Closed / Opened transparent PNG sprites!)
            val scientistRadar = engine.player?.heroClass?.chestRadar == true
            engine.chests.forEach { chest ->
                val pulse = 0.5f + 0.5f * sin(chest.glowPhase)
                if (!chest.opened) {
                    val glowMain = if (chest.isSupplyDrop) KaosElectricCyan else KaosGoldBright
                    if (chest.isSupplyDrop) {
                        // Tall sky beacon beam so players instantly spot random Science Supply Drops!
                        drawRect(
                            brush = Brush.verticalGradient(
                                colors = listOf(Color.Transparent, KaosElectricCyan.copy(alpha = 0.36f + pulse * 0.2f), Color.White.copy(alpha = 0.65f)),
                                startY = chest.y - 260f,
                                endY = chest.y,
                            ),
                            topLeft = Offset(chest.x - 18f, chest.y - 260f),
                            size = Size(36f, 260f),
                        )
                        drawCircle(
                            color = KaosElectricCyan.copy(alpha = 0.85f),
                            radius = 58f + pulse * 26f,
                            center = Offset(chest.x, chest.y),
                            style = Stroke(width = 3.5f),
                        )
                    }
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(glowMain.copy(alpha = 0.7f), Color.Transparent),
                            center = Offset(chest.x, chest.y),
                            radius = 50f + pulse * 14f,
                        ),
                        radius = 50f + pulse * 14f,
                        center = Offset(chest.x, chest.y),
                    )
                    if (scientistRadar && !chest.isSupplyDrop) {
                        drawCircle(KaosElectricCyan.copy(alpha = 0.72f), 42f + pulse * 18f, Offset(chest.x, chest.y), style = Stroke(width = 2.6f))
                    }
                }
                val img = if (chest.opened) sprites.chestOpened else sprites.chestClosed
                val drawW = if (chest.opened) 74f else 66f
                val drawH = drawW * (img.height.toFloat() / img.width.toFloat())
                // Soft contact shadow
                drawOval(
                    color = Color(0x55000000),
                    topLeft = Offset(chest.x - drawW * 0.42f, chest.y + drawH * 0.24f),
                    size = Size(drawW * 0.84f, 18f),
                )
                drawImage(
                    image = img,
                    srcOffset = IntOffset.Zero,
                    srcSize = IntSize(img.width, img.height),
                    dstOffset = IntOffset((chest.x - drawW / 2f).toInt(), (chest.y - drawH / 2f - 4f).toInt()),
                    dstSize = IntSize(drawW.toInt(), drawH.toInt()),
                )
            }

            // 4b. Legendary Heavy MINIGUN Pedestal in the exact center of the map!
            if (engine.centerMinigun.available) {
                val mx = engine.centerMinigun.x
                val my = engine.centerMinigun.y
                val mPulse = 0.7f + 0.3f * sin(engine.worldTime * 5.5f)
                // Tall golden-cyan beacon pillar
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color.Transparent, KaosGoldBright.copy(alpha = 0.32f * mPulse), KaosElectricCyan.copy(alpha = 0.5f)),
                        startY = my - 280f,
                        endY = my,
                    ),
                    topLeft = Offset(mx - 22f, my - 280f),
                    size = Size(44f, 280f),
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(KaosGoldBright.copy(alpha = 0.75f * mPulse), KaosElectricCyan.copy(alpha = 0.3f), Color.Transparent),
                        center = Offset(mx, my),
                        radius = 86f,
                    ),
                    radius = 86f,
                    center = Offset(mx, my),
                )
                rotate(degrees = engine.worldTime * 48f, pivot = Offset(mx, my)) {
                    drawCircle(KaosGoldBright, 58f, Offset(mx, my), style = Stroke(width = 4f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(18f, 12f))))
                }
                drawMinigunVector(mx, my + sin(engine.worldTime * 3.5f) * 6f, 0.96f, engine.worldTime, rotationDeg = -10f)
            }

            // 5. User-provided Dropped Mythic Hammers (Blue & Black!)
            engine.droppedHammers.forEach { hammer ->
                if (!hammer.available) return@forEach
                val glowCol = if (hammer.isBlue) KaosElectricCyan else KaosTigerYellow
                val img = if (hammer.isBlue) sprites.hammerBlue else sprites.hammerBlack
                val pulse = 0.6f + 0.4f * sin(engine.worldTime * 5f)
                drawCircle(
                    brush = Brush.radialGradient(listOf(glowCol.copy(alpha = 0.8f * pulse), Color.Transparent), Offset(hammer.x, hammer.y), 74f),
                    radius = 74f,
                    center = Offset(hammer.x, hammer.y),
                )
                val sizePx = 78f
                rotate(degrees = sin(engine.worldTime * 3.5f) * 14f, pivot = Offset(hammer.x, hammer.y)) {
                    drawImage(
                        image = img,
                        srcOffset = IntOffset.Zero,
                        srcSize = IntSize(img.width, img.height),
                        dstOffset = IntOffset((hammer.x - sizePx / 2f).toInt(), (hammer.y - sizePx / 2f).toInt()),
                        dstSize = IntSize(sizePx.toInt(), sizePx.toInt()),
                    )
                }
            }

            // 6. Placed Mines
            engine.mines.forEach { m ->
                val blink = sin(engine.worldTime * 12f) > 0f
                drawCircle(Color(0xFF1F2937), 11f, Offset(m.x, m.y))
                drawCircle(if (blink) KaosDangerRed else Color(0xFF7F1D1D), 5f, Offset(m.x, m.y))
            }

            // 7. Combatants: Bots (Red Armored Soldiers), Tiger Boss (Black & Yellow), Player (Blue Hero)
            val aliveSorted = engine.combatants
                .filter { it.alive }
                .sortedWith(compareBy<Combatant> { it.kind == EntityKind.PLAYER }.thenBy { it.y })

            aliveSorted.forEach { c ->
                val sprite = when (c.kind) {
                    EntityKind.PLAYER -> sprites.playerBlue
                    EntityKind.TIGER_BOSS -> sprites.bossTiger
                    EntityKind.BOT -> {
                        if (isIndoor && c.teamId == TeamId.BLUE) {
                            sprites.playerBlue
                        } else {
                            val idx = (c.id.hashCode().let { if (it < 0) -it else it }) % sprites.botsRed.size
                            sprites.botsRed[idx]
                        }
                    }
                }
                drawSpriteCombatant(
                    c = c,
                    sprite = sprite,
                    fusedHammerSprite = sprites.hammerFused,
                    weaponSprites = sprites.weapons,
                    worldTime = engine.worldTime,
                )
            }

            // 8. Glowing Projectiles (distinctive VFX for EVERY firearm!)
            engine.projectiles.forEach { p ->
                val aDeg = (atan2(p.vy, p.vx) * 180.0 / PI).toFloat()
                when {
                    p.isLaserArrow -> {
                        rotate(degrees = aDeg, pivot = Offset(p.x, p.y)) {
                            drawLine(KaosElectricCyan.copy(alpha = 0.45f), Offset(p.x - 38f, p.y), Offset(p.x + 14f, p.y), 11f, cap = StrokeCap.Round)
                            drawLine(Color.White, Offset(p.x - 28f, p.y), Offset(p.x + 12f, p.y), 3.6f, cap = StrokeCap.Round)
                            val tip = Path().apply {
                                moveTo(p.x + 20f, p.y)
                                lineTo(p.x + 6f, p.y - 7f)
                                lineTo(p.x + 6f, p.y + 7f)
                                close()
                            }
                            drawPath(tip, KaosElectricCyan)
                        }
                    }
                    p.isElectricBullet -> {
                        rotate(degrees = aDeg, pivot = Offset(p.x, p.y)) {
                            val zig = sin(engine.worldTime * 50f + p.id) * 4.5f
                            val arc = Path().apply {
                                moveTo(p.x - 30f, p.y)
                                lineTo(p.x - 16f, p.y + zig)
                                lineTo(p.x - 4f, p.y - zig)
                                lineTo(p.x + 10f, p.y)
                            }
                            drawPath(arc, KaosElectricCyan.copy(alpha = 0.65f), style = Stroke(width = 7f, cap = StrokeCap.Round))
                            drawPath(arc, Color.White, style = Stroke(width = 2.6f, cap = StrokeCap.Round))
                            drawCircle(KaosElectricCyan, p.radius * 1.4f, Offset(p.x + 8f, p.y))
                        }
                    }
                    p.isMinigunBullet -> {
                        rotate(degrees = aDeg, pivot = Offset(p.x, p.y)) {
                            drawLine(Color(0xFFF59E0B).copy(alpha = 0.65f), Offset(p.x - 32f, p.y), Offset(p.x + 12f, p.y), 9.5f, cap = StrokeCap.Round)
                            drawLine(KaosGoldBright, Offset(p.x - 22f, p.y), Offset(p.x + 12f, p.y), 5.0f, cap = StrokeCap.Round)
                            drawLine(Color.White, Offset(p.x - 8f, p.y), Offset(p.x + 12f, p.y), 2.5f, cap = StrokeCap.Round)
                        }
                    }
                    p.isShotgunPellet -> {
                        rotate(degrees = aDeg, pivot = Offset(p.x, p.y)) {
                            drawLine(Color(0xFFF97316).copy(alpha = 0.55f), Offset(p.x - 18f, p.y), Offset(p.x + 6f, p.y), 7f, cap = StrokeCap.Round)
                            drawCircle(Color(0xFFEF4444), p.radius * 1.3f, Offset(p.x, p.y))
                            drawCircle(KaosGoldBright, p.radius * 0.72f, Offset(p.x + 2f, p.y))
                        }
                    }
                    p.isSmgBullet -> {
                        rotate(degrees = aDeg, pivot = Offset(p.x, p.y)) {
                            drawLine(Color(0xFF22D3EE).copy(alpha = 0.55f), Offset(p.x - 24f, p.y), Offset(p.x + 8f, p.y), 5.8f, cap = StrokeCap.Round)
                            drawLine(Color.White, Offset(p.x - 12f, p.y), Offset(p.x + 8f, p.y), 2.2f, cap = StrokeCap.Round)
                        }
                    }
                    p.isPlasma -> {
                        val pulse = 0.85f + 0.25f * sin(engine.worldTime * 22f + p.id)
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(Color(0xFFC084FC).copy(alpha = 0.72f), KaosElectricCyan.copy(alpha = 0.35f), Color.Transparent),
                                center = Offset(p.x, p.y),
                                radius = p.radius * 3.8f * pulse,
                            ),
                            radius = p.radius * 3.8f * pulse,
                            center = Offset(p.x, p.y),
                        )
                        drawCircle(Color(0xFFA855F7), p.radius * 1.45f * pulse, Offset(p.x, p.y))
                        drawCircle(KaosElectricCyan, p.radius * 0.9f, Offset(p.x, p.y))
                        drawCircle(Color.White, p.radius * 0.45f, Offset(p.x, p.y))
                    }
                    else -> {
                        drawCircle(p.color.copy(alpha = 0.5f), p.radius * 2.5f, Offset(p.x, p.y))
                        drawCircle(if (p.isGolden || p.isMythicLightning) Color.White else p.color, p.radius, Offset(p.x, p.y))
                    }
                }
            }

            // 9. Lightning Bolts
            engine.lightningBolts.forEach { bolt ->
                val alpha = (bolt.life / bolt.maxLife).coerceIn(0f, 1f)
                val path = Path()
                bolt.points.forEachIndexed { idx, (px, py) ->
                    if (idx == 0) path.moveTo(px, py) else path.lineTo(px, py)
                }
                drawPath(path, bolt.color.copy(alpha = alpha * 0.45f), style = Stroke(width = bolt.width * 2.8f, cap = StrokeCap.Round))
                drawPath(path, Color.White.copy(alpha = alpha), style = Stroke(width = bolt.width * 0.8f, cap = StrokeCap.Round))
            }

            // 10. Stadium Fireworks (Blue & White)
            engine.fireworks.forEach { fw ->
                val progress = 1f - (fw.life / fw.maxLife)
                val alpha = (fw.life / fw.maxLife).coerceIn(0f, 1f)
                val r = fw.radius * progress
                for (i in 0 until 12) {
                    val a = i * (PI / 6.0).toFloat()
                    drawLine(
                        color = fw.color.copy(alpha = alpha),
                        start = Offset(fw.x + cos(a) * r * 0.35f, fw.y + sin(a) * r * 0.35f),
                        end = Offset(fw.x + cos(a) * r, fw.y + sin(a) * r),
                        strokeWidth = 4f,
                        cap = StrokeCap.Round,
                    )
                }
            }

            // 11. Glowing Particles
            engine.particles.forEach { pt ->
                val alpha = (pt.life / pt.maxLife).coerceIn(0f, 1f)
                if (pt.glow) {
                    drawCircle(pt.color.copy(alpha = alpha * 0.38f), pt.size * 2.0f, Offset(pt.x, pt.y))
                }
                drawCircle(pt.color.copy(alpha = alpha), pt.size * alpha, Offset(pt.x, pt.y))
            }

            // 11b. Charged Hammer / Focus Shockwave Rings!
            engine.shockwaves.forEach { sw ->
                val alpha = (sw.life / sw.maxLife).coerceIn(0f, 1f)
                drawCircle(
                    color = sw.color.copy(alpha = alpha * 0.32f),
                    radius = sw.radius,
                    center = Offset(sw.x, sw.y),
                    style = Stroke(width = 24f * alpha),
                )
                drawCircle(
                    color = Color.White.copy(alpha = alpha * 0.9f),
                    radius = sw.radius,
                    center = Offset(sw.x, sw.y),
                    style = Stroke(width = 5f * alpha),
                )
            }

            // 11c. Sibertron cartoon robot plane flying straight across the arena!
            if (engine.matchPhase == com.example.model.MatchPhase.AIRCRAFT_DROP) {
                val px = engine.aircraftX
                val py = engine.aircraftY
                val deg = (engine.aircraftAngle * 180.0 / PI).toFloat()
                rotate(degrees = deg, pivot = Offset(px, py)) {
                    // Shadow on terrain
                    drawOval(
                        color = Color(0x44000000),
                        topLeft = Offset(px - 70f, py + 58f),
                        size = Size(140f, 38f),
                    )
                    // Swept wings
                    val wings = Path().apply {
                        moveTo(px + 20f, py)
                        lineTo(px - 36f, py - 92f)
                        lineTo(px - 62f, py - 86f)
                        lineTo(px - 22f, py)
                        lineTo(px - 62f, py + 86f)
                        lineTo(px - 36f, py + 92f)
                        close()
                    }
                    drawPath(wings, Color(0xFF0284C7))
                    drawPath(wings, KaosElectricCyan, style = Stroke(width = 3f))
                    // Fuselage
                    drawRoundRect(
                        color = Color(0xFFE2E8F0),
                        topLeft = Offset(px - 72f, py - 24f),
                        size = Size(144f, 48f),
                        cornerRadius = CornerRadius(24f, 24f),
                    )
                    // Cartoon robot face visor
                    drawRoundRect(
                        color = Color(0xFF0F172A),
                        topLeft = Offset(px + 22f, py - 15f),
                        size = Size(28f, 30f),
                        cornerRadius = CornerRadius(8f, 8f),
                    )
                    drawCircle(KaosDangerRed, 4.5f, Offset(px + 36f, py - 6f))
                    drawCircle(KaosDangerRed, 4.5f, Offset(px + 36f, py + 6f))
                    // Flame thruster
                    drawCircle(Color(0xFFF59E0B), 16f, Offset(px - 78f, py))
                }
            }

            // 11d. Parachute canopies & landing ring when skydiving!
            if (engine.matchPhase == MatchPhase.SKYDIVING) {
                engine.combatants.forEach { bot ->
                    if (!bot.alive || bot.kind != EntityKind.BOT || !bot.dropParachuteOpen) return@forEach
                    drawOval(
                        color = KaosDangerRed.copy(alpha = 0.85f),
                        topLeft = Offset(bot.x - 42f, bot.y - 34f - bot.dropAltitude * 0.4f),
                        size = Size(84f, 52f),
                    )
                }
                engine.player?.let { p ->
                    drawCircle(KaosElectricCyan.copy(alpha = 0.5f), 58f + altFrac * 68f, Offset(p.x, p.y), style = Stroke(width = 6f))
                    drawHandContrails(
                        style = engine.contrailStyle,
                        leftHand = Offset(p.x - 28f, p.y + 4f),
                        rightHand = Offset(p.x + 28f, p.y + 4f),
                        worldTime = engine.worldTime,
                        scale = 0.9f + altFrac * 0.4f,
                    )
                    if (engine.parachuteDeployed && engine.parachuteHeld) {
                        drawGliderCanopy(
                            style = engine.gliderStyle,
                            cx = p.x,
                            topY = p.y - 52f,
                            width = 136f,
                            height = 72f,
                            worldTime = engine.worldTime,
                        )
                    }
                }
            }

            // 11c. Weapon-Specific ADS Reticles, Clutch Pistol Laser Beam & Pickaxe Swing!
            engine.player?.takeIf { it.alive }?.let { p ->
                drawWeaponAimingVisuals(p, engine)
                if (engine.pickaxeSwingTimer > 0f) {
                    val pFrac = 1f - (engine.pickaxeSwingTimer / 0.32f).coerceIn(0f, 1f)
                    val baseDeg = (p.angle * 180.0 / PI).toFloat()
                    drawPickaxeVisual(
                        style = engine.pickaxeStyle,
                        pivot = Offset(p.x + cos(p.angle) * 20f, p.y + sin(p.angle) * 20f),
                        sizePx = 68f,
                        swingAngleDeg = baseDeg - 55f + pFrac * 135f,
                        worldTime = engine.worldTime,
                    )
                }
            }

            // 11d. X-RAY VISION: Holographic grid on walls + glowing neon-red outlines on ALL enemies!
            engine.player?.takeIf { it.alive && it.xrayTimer > 0f }?.let { p ->
                drawXRayVision(p, engine)
            }

            // 12. Shrinking Lightning Storm Circle (Battle Royale only)
            if (!isIndoor) {
                drawCircle(KaosElectricCyan.copy(alpha = 0.28f), engine.stormRadius, Offset(engine.stormCenterX, engine.stormCenterY), style = Stroke(width = 22f))
                drawCircle(Color.White.copy(alpha = 0.92f), engine.stormRadius, Offset(engine.stormCenterX, engine.stormCenterY), style = Stroke(width = 4.5f))
            } else {
                // Draw solid enclosed walls of the indoor Team Arena clearly!
                engine.walls.forEach { w ->
                    drawRect(w.color, Offset(w.left, w.top), Size(w.right - w.left, w.bottom - w.top))
                    drawRect(w.borderColor, Offset(w.left, w.top), Size(w.right - w.left, w.bottom - w.top), style = Stroke(width = 3.5f))
                }
            }

            // 13. Floating Texts
            val textPaint = android.graphics.Paint().apply {
                isAntiAlias = true
                textAlign = android.graphics.Paint.Align.CENTER
                isFakeBoldText = true
            }
            engine.floatingTexts.forEach { ft ->
                val alpha = ((ft.life / ft.maxLife) * 255).toInt().coerceIn(0, 255)
                textPaint.textSize = 24f * ft.scale
                textPaint.color = android.graphics.Color.argb(alpha, 0, 0, 0)
                drawContext.canvas.nativeCanvas.drawText(ft.text, ft.x + 2f, ft.y + 2f, textPaint)
                textPaint.color = android.graphics.Color.argb(
                    alpha,
                    (ft.color.red * 255).toInt(),
                    (ft.color.green * 255).toInt(),
                    (ft.color.blue * 255).toInt(),
                )
                drawContext.canvas.nativeCanvas.drawText(ft.text, ft.x, ft.y, textPaint)
            }
        }
        } // close scale block

        // 14. Blinding Sky Light Pillar on Mythic Hammer Fusion!
        if (engine.skyBeamFlash > 0f) {
            val alpha = (engine.skyBeamFlash / 1.6f).coerceIn(0f, 0.8f)
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color.White.copy(alpha = alpha), KaosElectricCyan.copy(alpha = alpha * 0.5f), Color.Transparent)
                )
            )
            drawRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(Color.Transparent, KaosGoldBright.copy(alpha = alpha * 0.9f), Color.White.copy(alpha = alpha), KaosElectricCyan.copy(alpha = alpha * 0.9f), Color.Transparent),
                    startX = size.width * 0.3f,
                    endX = size.width * 0.7f,
                )
            )
        }
    }
}

private fun DrawScope.drawIndoorTeamArenaFloor(
    worldTime: Float,
    arenaMap: com.example.model.ArenaMap,
) {
    val l = GameEngine.ARENA_LEFT
    val r = GameEngine.ARENA_RIGHT
    val t = GameEngine.ARENA_TOP
    val b = GameEngine.ARENA_BOTTOM
    val cx = GameEngine.ARENA_CENTER_X
    val cy = GameEngine.ARENA_CENTER_Y
    val width = r - l
    val height = b - t

    // Sealed floor base gradient themed by the chosen arena map
    drawRect(
        brush = Brush.horizontalGradient(
            colors = listOf(arenaMap.floorWestColor, arenaMap.floorMidColor, arenaMap.floorEastColor),
            startX = l,
            endX = r,
        ),
        topLeft = Offset(l, t),
        size = Size(width, height),
    )

    // Tactical grid floor lines
    val step = 100f
    var gx = l
    while (gx <= r) {
        drawLine(Color(0x1FFFFFFF), Offset(gx, t), Offset(gx, b), strokeWidth = 1.5f)
        gx += step
    }
    var gy = t
    while (gy <= b) {
        drawLine(Color(0x1FFFFFFF), Offset(l, gy), Offset(r, gy), strokeWidth = 1.5f)
        gy += step
    }

    when (arenaMap) {
        com.example.model.ArenaMap.SYMMETRIC_TOWN -> {
            // Central asphalt road with dashed yellow stripes between mirrored houses
            drawRect(Color(0xFF1E293B), Offset(cx - 320f, t + 16f), Size(640f, height - 32f))
            var dy = t + 40f
            while (dy < b - 60f) {
                drawRect(Color(0xFFFACC15), Offset(cx - 6f, dy), Size(12f, 44f))
                dy += 88f
            }
            // House porch pads
            drawRect(Color(0xFF0EA5E9).copy(alpha = 0.2f), Offset(l + 40f, cy - 260f), Size(320f, 520f))
            drawRect(Color(0xFFF97316).copy(alpha = 0.2f), Offset(r - 360f, cy - 260f), Size(320f, 520f))
        }
        com.example.model.ArenaMap.CARGO_YARD -> {
            // Industrial dock lanes & amber hazard border stripes
            drawRect(Color(0xFF020617).copy(alpha = 0.35f), Offset(l + 80f, t + 80f), Size(width - 160f, height - 160f))
            var hx = l + 30f
            while (hx < r - 60f) {
                drawRect(Color(0xFFFACC15).copy(alpha = 0.55f), Offset(hx, t + 12f), Size(42f, 16f))
                drawRect(Color(0xFFFACC15).copy(alpha = 0.55f), Offset(hx, b - 28f), Size(42f, 16f))
                hx += 90f
            }
            drawCircle(Color(0xFFEF4444).copy(alpha = 0.28f), 190f, Offset(cx, cy), style = Stroke(width = 8f))
        }
        com.example.model.ArenaMap.DESERT_TOWER -> {
            // Dusty oil refinery yard & dark oil ring under central tower
            drawCircle(Color(0xFF1C1917).copy(alpha = 0.52f), 260f, Offset(cx, cy))
            drawCircle(Color(0xFFF59E0B).copy(alpha = 0.72f), 260f, Offset(cx, cy), style = Stroke(width = 7f))
            drawLine(Color(0xFFD97706).copy(alpha = 0.45f), Offset(l, cy), Offset(r, cy), strokeWidth = 10f)
            drawLine(Color(0xFFD97706).copy(alpha = 0.45f), Offset(cx, t), Offset(cx, b), strokeWidth = 10f)
        }
        com.example.model.ArenaMap.TRAINING_HOUSE -> {
            // Clean 3-lane shooting range stripes
            val lane1Y = t + height * 0.33f
            val lane2Y = t + height * 0.67f
            drawLine(Color.White.copy(alpha = 0.5f), Offset(l + 30f, lane1Y), Offset(r - 30f, lane1Y), strokeWidth = 5f)
            drawLine(Color.White.copy(alpha = 0.5f), Offset(l + 30f, lane2Y), Offset(r - 30f, lane2Y), strokeWidth = 5f)
            drawRect(Color(0xFF22C55E).copy(alpha = 0.16f), Offset(cx - 260f, lane1Y + 8f), Size(520f, lane2Y - lane1Y - 16f))
        }
    }

    // Blue & Red spawn zone overlays
    drawRect(KaosElectricCyan.copy(alpha = 0.14f), Offset(l + 16f, t + 16f), Size(320f, height - 32f))
    drawRect(KaosDangerRed.copy(alpha = 0.14f), Offset(r - 336f, t + 16f), Size(320f, height - 32f))

    // Center pulsing beacon
    val pulse = 0.7f + 0.3f * sin(worldTime * 3.5f)
    drawCircle(arenaMap.accentColor.copy(alpha = 0.16f * pulse), 160f, Offset(cx, cy))
    drawCircle(arenaMap.accentColor.copy(alpha = 0.6f), 160f, Offset(cx, cy), style = Stroke(width = 5f))

    // Enclosed arena outer steel frame
    drawRect(arenaMap.accentColor.copy(alpha = 0.75f), Offset(l, t), Size(width, height), style = Stroke(width = 12f))
}

private data class ArenaSprites(
    val groundMap: ImageBitmap,
    val chestClosed: ImageBitmap,
    val chestOpened: ImageBitmap,
    val hammerBlue: ImageBitmap,
    val hammerBlack: ImageBitmap,
    val hammerFused: ImageBitmap,
    val playerBlue: ImageBitmap,
    val botsRed: List<ImageBitmap>,
    val bossTiger: ImageBitmap,
    val weapons: Map<Int, ImageBitmap>,
)

private fun DrawScope.drawSpriteCombatant(
    c: Combatant,
    sprite: ImageBitmap,
    fusedHammerSprite: ImageBitmap,
    weaponSprites: Map<Int, ImageBitmap>,
    worldTime: Float,
) {
    val alpha = if (c.stealthTimer > 0f) 0.35f else 1f
    val moving = kotlin.math.hypot(c.vx, c.vy) > 15f
    val bobSpeed = if (c.isCrouching) 9f else 14f
    val bobAmp = if (c.isCrouching) 2.5f else 3.5f
    val bob = if (moving && c.jumpTimer <= 0f) sin(worldTime * bobSpeed) * bobAmp else 0f
    val jumpLiftY = -c.jumpHeight * 46f
    val groundPos = Offset(c.x, c.y)
    val bodyPos = Offset(c.x, c.y + jumpLiftY)

    // Scale height cleanly keeping original transparent sprite aspect ratio + crouch squash!
    val baseH = if (c.kind == EntityKind.TIGER_BOSS) 128f else if (c.kind == EntityKind.PLAYER) 88f else 78f
    val crouchScaleY = if (c.isCrouching) 0.76f else 1f
    val drawH = baseH * crouchScaleY
    val drawW = baseH * (sprite.width.toFloat() / sprite.height.toFloat()) * (if (c.isCrouching) 1.08f else 1f)

    // Ground oval shadow shrinks & softens when jumping into the air!
    val shadowScale = (1f - c.jumpHeight * 0.38f).coerceIn(0.55f, 1f)
    drawOval(
        color = Color(0x66000000).copy(alpha = 0.40f * shadowScale),
        topLeft = Offset(c.x - drawW * 0.38f * shadowScale, c.y + baseH * 0.24f),
        size = Size(drawW * 0.76f * shadowScale, 18f * shadowScale),
    )

    // Subtle Player ring indicator so you instantly stand out (yellow stealth ring when crouching!)
    if (c.kind == EntityKind.PLAYER) {
        drawOval(
            color = when {
                c.isCrouching -> KaosTigerYellow
                c.hasGoldenSkin -> KaosGoldBright
                else -> KaosElectricCyan
            },
            topLeft = Offset(c.x - drawW * 0.44f, c.y + baseH * 0.20f),
            size = Size(drawW * 0.88f, 22f),
            style = Stroke(width = if (c.isCrouching) 4f else 3.5f),
        )
    }

    // Golden Mythic Skin / Lightning Superpower / Focus Charging / Double Fire aura
    if (c.hasGoldenSkin || c.mythicPowerTimer > 0f || c.isChargingFocus || c.doubleFireTimer > 0f) {
        val pulse = 0.55f + 0.45f * sin(worldTime * (if (c.isChargingFocus) 18f else 8f))
        val auraColor = when {
            c.mythicPowerTimer > 0f -> KaosElectricCyan
            c.isChargingFocus -> KaosGoldBright
            c.doubleFireTimer > 0f -> Color(0xFFFF9F1C)
            else -> KaosGoldBright
        }
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(auraColor.copy(alpha = 0.72f * pulse), Color.Transparent),
                center = bodyPos,
                radius = baseH * (if (c.isChargingFocus) 1.05f else 0.85f),
            ),
            radius = baseH * (if (c.isChargingFocus) 1.05f else 0.85f),
            center = bodyPos,
        )
        if (c.isChargingFocus) {
            // Circular energy charging progress arc around player!
            val sweep = 360f * (c.focusEnergy / 100f).coerceIn(0f, 1f)
            drawArc(
                color = KaosElectricCyan,
                startAngle = -90f,
                sweepAngle = sweep,
                useCenter = false,
                topLeft = Offset(bodyPos.x - 58f, bodyPos.y - 58f),
                size = Size(116f, 116f),
                style = Stroke(width = 7f, cap = StrokeCap.Round),
            )
        }
    }

    // Active Shield domes (Energy Shield 100% / Reduction Shield 75%)
    if (c.energyShieldTimer > 0f) {
        drawCircle(KaosElectricCyan.copy(alpha = 0.22f), baseH * 0.62f, bodyPos)
        drawCircle(KaosElectricCyan, baseH * 0.62f, bodyPos, style = Stroke(width = 4f))
    } else if (c.reductionShieldTimer > 0f) {
        drawCircle(KaosGold.copy(alpha = 0.20f), baseH * 0.58f, bodyPos)
        drawCircle(KaosGold, baseH * 0.58f, bodyPos, style = Stroke(width = 3.5f))
    }

    // Freeze ice shell
    if (c.freezeTimer > 0f) {
        drawCircle(Color(0x6638BDF8), baseH * 0.58f, bodyPos)
        drawCircle(Color.White, baseH * 0.58f, bodyPos, style = Stroke(width = 3f))
    }

    // Animated flowing cape / energy wings / war banner / jetpack behind EVERY character!
    val speedFrac = (kotlin.math.hypot(c.vx, c.vy) / 240f).coerceIn(0f, 1.35f)
    val accessoryScale = if (c.kind == EntityKind.TIGER_BOSS) 1.35f else 0.96f
    drawAnimatedBackAccessory(
        accessory = c.backAccessory,
        anchorX = c.x,
        anchorY = c.y + jumpLiftY - drawH * 0.14f + bob,
        scale = accessoryScale,
        facingDirX = cos(c.angle),
        speedFraction = speedFrac,
        worldTime = worldTime,
        phaseOffset = c.id.hashCode() * 0.27f,
        primaryColor = if (c.kind == EntityKind.TIGER_BOSS) KaosTigerYellow else c.heroClass.primaryColor,
        isGolden = c.hasGoldenSkin,
        alpha = alpha,
    )

    // Draw the crisp transparent character sprite facing movement/aim left-right!
    val mirror = if (cos(c.angle) < -0.15f) -1f else 1f
    val topY = (c.y + jumpLiftY + (baseH - drawH) * 0.35f - baseH * 0.60f + bob).toInt()
    if (mirror < 0f) {
        drawContext.canvas.save()
        drawContext.canvas.scale(-1f, 1f)
        drawImage(
            image = sprite,
            srcOffset = IntOffset.Zero,
            srcSize = IntSize(sprite.width, sprite.height),
            dstOffset = IntOffset((-c.x - drawW / 2f).toInt(), topY),
            dstSize = IntSize(drawW.toInt(), drawH.toInt()),
            alpha = alpha,
        )
        drawContext.canvas.restore()
    } else {
        drawImage(
            image = sprite,
            srcOffset = IntOffset.Zero,
            srcSize = IntSize(sprite.width, sprite.height),
            dstOffset = IntOffset((c.x - drawW / 2f).toInt(), topY),
            dstSize = IntSize(drawW.toInt(), drawH.toInt()),
            alpha = alpha,
        )
    }

    // Draw Fused Ultimate Hammer OR the player's actual equipped weapon sprite!
    if (c.hasMythicHammer) {
        val hSize = 72f
        val deg = (c.angle * 180.0 / PI).toFloat()
        rotate(degrees = deg - 35f, pivot = bodyPos) {
            drawImage(
                image = fusedHammerSprite,
                srcOffset = IntOffset.Zero,
                srcSize = IntSize(fusedHammerSprite.width, fusedHammerSprite.height),
                dstOffset = IntOffset((bodyPos.x + 18f).toInt(), (bodyPos.y - hSize / 2f).toInt()),
                dstSize = IntSize(hSize.toInt(), hSize.toInt()),
            )
        }
    } else if (c.kind == EntityKind.PLAYER) {
        val activeW = c.activeWeapon
        val wResId = weaponDrawableRes(activeW.type, activeW.rarity)
        val wBitmap = wResId?.let { weaponSprites[it] }
        val deg = (c.angle * 180.0 / PI).toFloat()
        val weaponCol = if (c.hasGoldenSkin) KaosGoldBright else activeW.rarity.color
        if (activeW.type.isLegendaryGlowingWeapon()) {
            rotate(degrees = deg, pivot = bodyPos) {
                val wx = bodyPos.x + 34f
                val wy = bodyPos.y + 4f
                val sc = if (activeW.type == WeaponType.LEGENDARY_MINIGUN) 0.94f else 0.82f
                drawCustomWeaponVector(activeW.type, wx, wy, sc, worldTime, rotationDeg = 0f)
            }
        } else if (wBitmap != null && !activeW.type.isConsumable) {
            val wDrawW = 62f
            val wDrawH = wDrawW * (wBitmap.height.toFloat() / wBitmap.width.toFloat())
            val aimLeft = cos(c.angle) < -0.05f
            rotate(degrees = deg, pivot = bodyPos) {
                // Soft rarity/gold aura under held gun
                drawCircle(
                    color = weaponCol.copy(alpha = 0.25f),
                    radius = 22f,
                    center = Offset(bodyPos.x + 30f, bodyPos.y + 4f),
                )
                if (aimLeft) {
                    drawContext.canvas.save()
                    drawContext.canvas.scale(1f, -1f)
                    drawImage(
                        image = wBitmap,
                        srcOffset = IntOffset.Zero,
                        srcSize = IntSize(wBitmap.width, wBitmap.height),
                        dstOffset = IntOffset((bodyPos.x + 6f).toInt(), (-(bodyPos.y + 4f) - wDrawH / 2f).toInt()),
                        dstSize = IntSize(wDrawW.toInt(), wDrawH.toInt()),
                        alpha = alpha,
                    )
                    drawContext.canvas.restore()
                } else {
                    drawImage(
                        image = wBitmap,
                        srcOffset = IntOffset.Zero,
                        srcSize = IntSize(wBitmap.width, wBitmap.height),
                        dstOffset = IntOffset((bodyPos.x + 6f).toInt(), (bodyPos.y + 4f - wDrawH / 2f).toInt()),
                        dstSize = IntSize(wDrawW.toInt(), wDrawH.toInt()),
                        alpha = alpha,
                    )
                }
            }
        } else {
            rotate(degrees = deg, pivot = bodyPos) {
                drawRoundRect(
                    color = weaponCol.copy(alpha = 0.9f),
                    topLeft = Offset(bodyPos.x + 28f, bodyPos.y - 4f),
                    size = Size(20f, 8f),
                    cornerRadius = CornerRadius(4f, 4f),
                )
            }
        }
    }

    // Overhead HP & Shield bar follows body smoothly when jumping/crouching
    val barW = if (c.kind == EntityKind.TIGER_BOSS) 96f else 56f
    val barY = c.y + jumpLiftY - drawH * 0.66f - (if (c.isCrouching) 4f else 0f)
    if (groundPos.x >= 0f) {
        drawRoundRect(Color(0xCC000000), Offset(c.x - barW / 2f, barY), Size(barW, 8f), CornerRadius(4f, 4f))
    }
    val hpFrac = (c.hp / c.maxHp).coerceIn(0f, 1f)
    drawRoundRect(
        color = if (c.kind == EntityKind.TIGER_BOSS) KaosTigerYellow else if (c.kind == EntityKind.PLAYER) Color(0xFF22C55E) else KaosDangerRed,
        topLeft = Offset(c.x - barW / 2f, barY),
        size = Size(barW * hpFrac, 8f),
        cornerRadius = CornerRadius(4f, 4f),
    )
    if (c.shield > 0f) {
        val shFrac = (c.shield / c.maxShield).coerceIn(0f, 1f)
        drawRoundRect(KaosShieldBlue, Offset(c.x - barW / 2f, barY - 5f), Size(barW * shFrac, 4f), CornerRadius(2f, 2f))
    }

    val namePaint = android.graphics.Paint().apply {
        isAntiAlias = true
        textAlign = android.graphics.Paint.Align.CENTER
        textSize = if (c.kind == EntityKind.TIGER_BOSS) 22f else 18f
        isFakeBoldText = true
        setShadowLayer(5f, 0f, 2f, android.graphics.Color.BLACK)
        color = if (c.kind == EntityKind.TIGER_BOSS) android.graphics.Color.YELLOW else if (c.kind == EntityKind.PLAYER) android.graphics.Color.CYAN else android.graphics.Color.WHITE
    }
    drawContext.canvas.nativeCanvas.drawText(c.name, c.x, barY - 10f, namePaint)
}

private fun DrawScope.drawDynamicPitBarrier(engine: GameEngine) {
    val pulse = 0.5f + 0.5f * sin(engine.worldTime * 4f)
    if (!engine.pitBarrierOpen) {
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(KaosElectricCyan.copy(alpha = 0.35f + pulse * 0.16f), Color(0x002CE6FF)),
                center = Offset(GameEngine.PIT_CENTER_X, GameEngine.PIT_CENTER_Y),
                radius = GameEngine.PIT_RADIUS + 20f,
            ),
            radius = GameEngine.PIT_RADIUS + 20f,
            center = Offset(GameEngine.PIT_CENTER_X, GameEngine.PIT_CENTER_Y),
        )
        drawCircle(
            color = KaosElectricCyan.copy(alpha = 0.78f),
            radius = GameEngine.PIT_RADIUS,
            center = Offset(GameEngine.PIT_CENTER_X, GameEngine.PIT_CENTER_Y),
            style = Stroke(width = 6f),
        )
        rotate(degrees = engine.worldTime * 36f, pivot = Offset(GameEngine.PIT_CENTER_X, GameEngine.PIT_CENTER_Y)) {
            drawCircle(
                color = Color.White.copy(alpha = 0.65f),
                radius = GameEngine.PIT_RADIUS * 0.62f,
                center = Offset(GameEngine.PIT_CENTER_X, GameEngine.PIT_CENTER_Y),
                style = Stroke(width = 3.5f),
            )
        }
    } else {
        drawCircle(
            color = KaosGoldBright.copy(alpha = 0.7f + pulse * 0.25f),
            radius = GameEngine.PIT_RADIUS + 8f,
            center = Offset(GameEngine.PIT_CENTER_X, GameEngine.PIT_CENTER_Y),
            style = Stroke(width = 6f),
        )
    }
}

private fun DrawScope.drawEnergyTowerGlows(engine: GameEngine) {
    val pulse = 0.5f + 0.5f * sin(engine.worldTime * 4.5f)
    engine.energyTowers.forEach { tower ->
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0x552CE6FF), Color(0x002CE6FF)),
                center = Offset(tower.x, tower.y),
                radius = 128f,
            ),
            radius = 128f,
            center = Offset(tower.x, tower.y),
        )
        drawCircle(
            color = KaosElectricCyan.copy(alpha = 0.35f + pulse * 0.35f),
            radius = 65f + pulse * 30f,
            center = Offset(tower.x, tower.y),
            style = Stroke(width = 3.5f),
        )
    }
}

private fun DrawScope.drawTigerBraziers(worldTime: Float) {
    val flicker = 0.65f + 0.35f * sin(worldTime * 9f)
    val cx = GameEngine.TIGER_CENTER_X
    val cy = GameEngine.TIGER_CENTER_Y
    listOf(
        Offset(cx - 210f, cy - 220f), Offset(cx + 210f, cy - 220f),
        Offset(cx - 210f, cy + 220f), Offset(cx + 210f, cy + 220f),
    ).forEach { c ->
        drawCircle(KaosTigerYellow.copy(alpha = 0.45f * flicker), 38f, c)
        drawCircle(KaosGoldBright, 11f, c)
    }
}

private fun DrawScope.drawAnimatedWaterLake(x: Float, y: Float, radius: Float, worldTime: Float, variant: Int) {
    val ripple1 = 0.5f + 0.5f * sin(worldTime * 2.4f + variant * 1.1f)
    val ripple2 = 0.5f + 0.5f * sin(worldTime * 2.4f + variant * 1.1f + 2.1f)
    // Lush sandy/pebble shoreline ring + wet sand darkening
    drawOval(
        color = Color(0xFFFEF08A).copy(alpha = 0.62f),
        topLeft = Offset(x - radius * 1.18f, y - radius * 0.88f),
        size = Size(radius * 2.36f, radius * 1.76f),
    )
    drawOval(
        color = Color(0xFFD97706).copy(alpha = 0.25f),
        topLeft = Offset(x - radius * 1.10f, y - radius * 0.81f),
        size = Size(radius * 2.20f, radius * 1.62f),
    )
    // Bright shallow turquoise rim
    drawOval(
        color = Color(0xFF38BDF8).copy(alpha = 0.88f),
        topLeft = Offset(x - radius * 1.05f, y - radius * 0.77f),
        size = Size(radius * 2.10f, radius * 1.54f),
    )
    // Animated shoreline white foam ring
    drawOval(
        color = Color.White.copy(alpha = 0.28f + ripple1 * 0.22f),
        topLeft = Offset(x - radius * (1.02f - ripple1 * 0.03f), y - radius * (0.74f - ripple1 * 0.02f)),
        size = Size(radius * (2.04f - ripple1 * 0.06f), radius * (1.48f - ripple1 * 0.04f)),
        style = Stroke(width = 3.2f),
    )
    // Deep shimmering azure water center
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFF0EA5E9), Color(0xFF0284C7), Color(0xFF0369A1), Color(0xFF0C4A6E)),
            center = Offset(x - radius * 0.14f, y - radius * 0.12f),
            radius = radius * 1.06f,
        ),
        topLeft = Offset(x - radius * 0.96f, y - radius * 0.7f),
        size = Size(radius * 1.92f, radius * 1.4f),
    )
    // Sunlit glossy reflection band across upper left water surface
    drawOval(
        color = Color(0xFFE0F2FE).copy(alpha = 0.22f),
        topLeft = Offset(x - radius * 0.62f, y - radius * 0.46f),
        size = Size(radius * 0.86f, radius * 0.34f),
    )
    // Gentle moving concentric ripples
    drawOval(
        color = Color.White.copy(alpha = 0.30f + ripple1 * 0.22f),
        topLeft = Offset(x - radius * (0.38f + ripple1 * 0.24f), y - radius * (0.26f + ripple1 * 0.16f)),
        size = Size(radius * (0.76f + ripple1 * 0.48f), radius * (0.52f + ripple1 * 0.32f)),
        style = Stroke(width = 3f),
    )
    drawOval(
        color = Color(0xFFE0F2FE).copy(alpha = 0.24f + ripple2 * 0.22f),
        topLeft = Offset(x - radius * (0.24f + ripple2 * 0.2f), y - radius * (0.16f + ripple2 * 0.14f)),
        size = Size(radius * (0.48f + ripple2 * 0.4f), radius * (0.32f + ripple2 * 0.28f)),
        style = Stroke(width = 2.5f),
    )
    // Sunlit sparkle glints dancing across water surface
    for (i in 0 until 6) {
        val sx = x + sin(worldTime * 1.9f + variant + i * 1.7f) * radius * 0.58f
        val sy = y + cos(worldTime * 1.5f + variant + i * 1.4f) * radius * 0.38f
        val a = (0.32f + 0.58f * sin(worldTime * 3.8f + i * 1.9f)).coerceIn(0f, 1f)
        drawCircle(Color.White.copy(alpha = a), 4.2f, Offset(sx, sy))
    }
}

private fun DrawScope.drawAnimatedOasisPool(x: Float, y: Float, radius: Float, worldTime: Float, variant: Int) {
    val ripple = 0.5f + 0.5f * sin(worldTime * 3.2f + variant)
    drawOval(Color(0xFFFCD34D).copy(alpha = 0.55f), Offset(x - radius * 1.2f, y - radius * 0.9f), Size(radius * 2.4f, radius * 1.8f))
    drawOval(
        color = Color.White.copy(alpha = 0.25f + ripple * 0.22f),
        topLeft = Offset(x - radius * 1.04f, y - radius * 0.76f),
        size = Size(radius * 2.08f, radius * 1.52f),
        style = Stroke(width = 2.8f),
    )
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFF67E8F9), Color(0xFF22D3EE), Color(0xFF0284C7)),
            center = Offset(x - radius * 0.1f, y - radius * 0.1f),
            radius = radius,
        ),
        topLeft = Offset(x - radius, y - radius * 0.72f),
        size = Size(radius * 2f, radius * 1.44f),
    )
    drawOval(
        color = Color.White.copy(alpha = 0.36f + ripple * 0.25f),
        topLeft = Offset(x - radius * (0.45f + ripple * 0.16f), y - radius * (0.28f + ripple * 0.1f)),
        size = Size(radius * (0.9f + ripple * 0.32f), radius * (0.56f + ripple * 0.2f)),
        style = Stroke(width = 2.5f),
    )
    for (i in 0 until 3) {
        val sx = x + sin(worldTime * 2.2f + variant + i * 2.3f) * radius * 0.5f
        val sy = y + cos(worldTime * 1.8f + variant + i * 1.9f) * radius * 0.32f
        drawCircle(Color.White.copy(alpha = 0.55f), 3.6f, Offset(sx, sy))
    }
}

private fun DrawScope.drawWoodenBridge(x: Float, y: Float, spanRadius: Float, horizontal: Boolean) {
    val halfLen = spanRadius * 1.02f
    val halfWidth = 52f
    val plankCount = 15
    val woodShadow = Color(0x550C4A6E)
    val plankDark = Color(0xFF78350F)
    val plankMain = Color(0xFFA16207)
    val plankLight = Color(0xFFD97706)
    val railColor = Color(0xFF451A03)

    if (horizontal) {
        val left = x - halfLen
        val top = y - halfWidth
        val length = halfLen * 2f
        val width = halfWidth * 2f
        // Drop shadow on shimmering water
        drawRoundRect(woodShadow, Offset(left + 6f, top + 14f), Size(length, width), CornerRadius(10f, 10f))
        // Solid base deck
        drawRoundRect(plankDark, Offset(left, top), Size(length, width), CornerRadius(8f, 8f))
        // Individual wooden planks with warm sunlit highlights
        val step = length / plankCount
        for (i in 0 until plankCount) {
            val px = left + i * step + 3f
            drawRoundRect(
                color = if (i % 2 == 0) plankMain else plankLight,
                topLeft = Offset(px, top + 5f),
                size = Size(step - 6f, width - 10f),
                cornerRadius = CornerRadius(4f, 4f),
            )
            // Subtle nail dots near rails
            drawCircle(railColor, 2.5f, Offset(px + (step - 6f) * 0.5f, top + 14f))
            drawCircle(railColor, 2.5f, Offset(px + (step - 6f) * 0.5f, top + width - 14f))
        }
        // Wooden side handrails & corner posts
        drawRect(railColor, Offset(left - 6f, top - 6f), Size(length + 12f, 10f))
        drawRect(railColor, Offset(left - 6f, top + width - 4f), Size(length + 12f, 10f))
        for (p in 0..4) {
            val postX = left + (length / 4f) * p
            drawCircle(Color(0xFFFDE68A), 7f, Offset(postX, top - 1f))
            drawCircle(railColor, 7f, Offset(postX, top - 1f), style = Stroke(width = 2.5f))
            drawCircle(Color(0xFFFDE68A), 7f, Offset(postX, top + width + 1f))
            drawCircle(railColor, 7f, Offset(postX, top + width + 1f), style = Stroke(width = 2.5f))
        }
    } else {
        val left = x - halfWidth
        val top = y - halfLen
        val width = halfWidth * 2f
        val length = halfLen * 2f
        drawRoundRect(woodShadow, Offset(left + 14f, top + 6f), Size(width, length), CornerRadius(10f, 10f))
        drawRoundRect(plankDark, Offset(left, top), Size(width, length), CornerRadius(8f, 8f))
        val step = length / plankCount
        for (i in 0 until plankCount) {
            val py = top + i * step + 3f
            drawRoundRect(
                color = if (i % 2 == 0) plankMain else plankLight,
                topLeft = Offset(left + 5f, py),
                size = Size(width - 10f, step - 6f),
                cornerRadius = CornerRadius(4f, 4f),
            )
            drawCircle(railColor, 2.5f, Offset(left + 14f, py + (step - 6f) * 0.5f))
            drawCircle(railColor, 2.5f, Offset(left + width - 14f, py + (step - 6f) * 0.5f))
        }
        drawRect(railColor, Offset(left - 6f, top - 6f), Size(10f, length + 12f))
        drawRect(railColor, Offset(left + width - 4f, top - 6f), Size(10f, length + 12f))
        for (p in 0..4) {
            val postY = top + (length / 4f) * p
            drawCircle(Color(0xFFFDE68A), 7f, Offset(left - 1f, postY))
            drawCircle(railColor, 7f, Offset(left - 1f, postY), style = Stroke(width = 2.5f))
            drawCircle(Color(0xFFFDE68A), 7f, Offset(left + width + 1f, postY))
            drawCircle(railColor, 7f, Offset(left + width + 1f, postY), style = Stroke(width = 2.5f))
        }
    }
}

private fun DrawScope.drawOuterBiomeTerrain(worldTime: Float) {
    val ws = GameEngine.WORLD_SIZE
    val half = ws * 0.5f

    // Base: BRIGHT LUSH SUNNY GRASS MEADOW spanning the whole island!
    drawRect(
        brush = Brush.linearGradient(
            colors = listOf(Color(0xFF4ADE80), Color(0xFF22C55E), Color(0xFF16A34A)),
            start = Offset(0f, 0f),
            end = Offset(ws, ws),
        ),
        topLeft = Offset(0f, 0f),
        size = Size(ws, ws),
    )

    // Soft alternating sunny lawn bands for crisp speed perception & joyful park look
    for (row in 0 until 15) {
        if (row % 2 == 0) {
            drawRect(
                color = Color(0x18FEF9C3),
                topLeft = Offset(0f, row * 400f),
                size = Size(ws, 200f),
            )
        }
    }

    // Subtle biome accents so every region stays scenic and distinct while keeping the map bright & green!
    // North-East: Ancient teal-stone ruins courtyard accent
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(Color(0x991E3A5F), Color(0x440D9488), Color.Transparent),
            center = Offset(4450f, 1280f),
            radius = 1280f,
        ),
        topLeft = Offset(3170f, 0f),
        size = Size(2560f, 2560f),
    )

    // South-East: Warm sunlit golden sand dunes pocket
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xCCF59E0B), Color(0x66FBBF24), Color.Transparent),
            center = Offset(4250f, 4780f),
            radius = 1480f,
        ),
        topLeft = Offset(2770f, 3300f),
        size = Size(2960f, 2960f),
    )

    // Scattered cheerful meadow wildflowers & soft grass tufts across the island
    val flowerColors = listOf(Color(0xFFFFFFFF), Color(0xFFFEF08A), Color(0xFFFBCFE8), Color(0xFFBAE6FD))
    for (i in 0 until 85) {
        val fx = 280f + ((i * 631) % 5240).toFloat()
        val fy = 280f + ((i * 487 + 190) % 5240).toFloat()
        val sway = sin(worldTime * 2.2f + i) * 2f
        drawCircle(flowerColors[i % flowerColors.size].copy(alpha = 0.72f), 5.5f, Offset(fx + sway, fy))
    }

    // Sunlit cobblestone/sand pathways radiating smoothly from center toward bridges & biomes
    val cx = GameEngine.PIT_CENTER_X
    val cy = GameEngine.PIT_CENTER_Y
    drawLine(Color(0x66FEF3C7), Offset(cx, cy), Offset(420f, cy), strokeWidth = 84f, cap = StrokeCap.Round)
    drawLine(Color(0x55FEF3C7), Offset(cx, cy), Offset(ws - 480f, cy), strokeWidth = 80f, cap = StrokeCap.Round)
    drawLine(Color(0x55BAE6FD), Offset(cx, cy), Offset(ws - 520f, 520f), strokeWidth = 72f, cap = StrokeCap.Round)
    drawLine(Color(0x55FEF08A), Offset(cx, cy), Offset(ws - 520f, ws - 520f), strokeWidth = 78f, cap = StrokeCap.Round)
    drawLine(Color(0x55FEF3C7), Offset(cx, cy), Offset(cx, 5020f), strokeWidth = 80f, cap = StrokeCap.Round)

    // Subtle glowing ancient runes grid in NE ruins
    val runeAlpha = 0.12f + 0.06f * sin(worldTime * 2f)
    for (gx in 3600..5200 step 420) {
        drawLine(KaosElectricCyan.copy(alpha = runeAlpha), Offset(gx.toFloat(), 320f), Offset(gx.toFloat(), half - 700f), 2.5f)
    }

    // Bright turquoise sandy coastline perimeter border
    drawRoundRect(
        color = Color(0xFFFDE68A).copy(alpha = 0.8f),
        topLeft = Offset(132f, 132f),
        size = Size(ws - 264f, ws - 264f),
        cornerRadius = CornerRadius(120f, 120f),
        style = Stroke(width = 28f),
    )
    drawRoundRect(
        color = Color(0xFF06B6D4),
        topLeft = Offset(104f, 104f),
        size = Size(ws - 208f, ws - 208f),
        cornerRadius = CornerRadius(132f, 132f),
        style = Stroke(width = 36f),
    )
    drawRoundRect(
        color = KaosElectricCyan.copy(alpha = 0.7f),
        topLeft = Offset(130f, 130f),
        size = Size(ws - 260f, ws - 260f),
        cornerRadius = CornerRadius(110f, 110f),
        style = Stroke(width = 5f),
    )
}

private fun DrawScope.drawWeaponAimingVisuals(p: Combatant, engine: GameEngine) {
    val weapon = p.activeWeapon
    val type = weapon.type
    if (type.isConsumable) return

    val aimX = cos(p.angle)
    val aimY = sin(p.angle)
    val muzzle = Offset(p.x + aimX * 38f, p.y - p.jumpHeight * 46f + aimY * 38f)

    when {
        // 0. Custom Drawn Firearms (Minigun, Electric AR, Laser Bow, Plasma Cannon, Fast SMG, Close Shotgun)
        type == WeaponType.LEGENDARY_MINIGUN -> {
            val retPos = Offset(muzzle.x + aimX * 230f, muzzle.y + aimY * 230f)
            rotate(degrees = engine.worldTime * 140f, pivot = retPos) {
                drawCircle(KaosGoldBright, 36f, retPos, style = Stroke(width = 4f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f))))
            }
            drawCircle(KaosElectricCyan, 16f, retPos, style = Stroke(width = 2.2f))
            drawCircle(Color.White, 4.5f, retPos)
        }
        type == WeaponType.ELECTRIC_AR -> {
            val retPos = Offset(muzzle.x + aimX * 250f, muzzle.y + aimY * 250f)
            drawLine(KaosElectricCyan.copy(alpha = 0.45f), muzzle, retPos, 2.5f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f)))
            rotate(degrees = 45f, pivot = retPos) {
                drawRect(KaosElectricCyan, Offset(retPos.x - 18f, retPos.y - 18f), Size(36f, 36f), style = Stroke(width = 2.8f))
            }
            drawCircle(Color.White, 4f, retPos)
        }
        type == WeaponType.CLOSE_SHOTGUN -> {
            val coneLen = 240f
            val halfSpread = (type.spreadDeg * 0.5f * PI / 180.0).toFloat()
            val conePath = Path().apply {
                moveTo(muzzle.x, muzzle.y)
                lineTo(muzzle.x + cos(p.angle - halfSpread) * coneLen, muzzle.y + sin(p.angle - halfSpread) * coneLen)
                lineTo(muzzle.x + cos(p.angle + halfSpread) * coneLen, muzzle.y + sin(p.angle + halfSpread) * coneLen)
                close()
            }
            drawPath(conePath, Color(0x28F97316))
            val retPos = Offset(muzzle.x + aimX * 165f, muzzle.y + aimY * 165f)
            drawCircle(Color(0xFFF97316), 36f, retPos, style = Stroke(width = 3f))
            for (i in 0 until 8) {
                val a = i * (PI / 4.0).toFloat()
                drawCircle(KaosGoldBright, 3.0f, Offset(retPos.x + cos(a) * 18f, retPos.y + sin(a) * 18f))
            }
        }
        type == WeaponType.LASER_BOW -> {
            val len = if (engine.isFiring || engine.manualAimActive) 620f else 380f
            val end = Offset(muzzle.x + aimX * len, muzzle.y + aimY * len)
            drawLine(KaosElectricCyan.copy(alpha = 0.45f), muzzle, end, 6f, cap = StrokeCap.Round)
            drawLine(Color.White.copy(alpha = 0.92f), muzzle, end, 2f, cap = StrokeCap.Round)
            val targetPt = Offset(muzzle.x + aimX * 290f, muzzle.y + aimY * 290f)
            rotate(degrees = 45f, pivot = targetPt) {
                drawRect(KaosElectricCyan, Offset(targetPt.x - 14f, targetPt.y - 14f), Size(28f, 28f), style = Stroke(width = 2.8f))
            }
            drawCircle(Color.White, 4f, targetPt)
        }
        type == WeaponType.PLASMA_CANNON -> {
            val pulse = 0.8f + 0.2f * sin(engine.worldTime * 10f)
            val retPos = Offset(muzzle.x + aimX * 260f, muzzle.y + aimY * 260f)
            drawLine(Color(0x66A855F7), muzzle, retPos, 4f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f)))
            drawCircle(Color(0x22A855F7), 44f * pulse, retPos)
            drawCircle(Color(0xFFC084FC), 44f * pulse, retPos, style = Stroke(width = 3f))
            drawCircle(KaosElectricCyan, 20f, retPos, style = Stroke(width = 2f))
            drawCircle(Color.White, 4.5f, retPos)
        }

        // 1. THE CLUTCH PISTOL: Razor-sharp pinpoint laser beam + crimson target ring!
        type == WeaponType.LAST_BREATH_PISTOL -> {
            val laserLen = if (engine.isFiring || engine.manualAimActive) 560f else 320f
            val end = Offset(muzzle.x + aimX * laserLen, muzzle.y + aimY * laserLen)
            drawLine(
                color = Color(0x88FF3B30),
                start = muzzle,
                end = end,
                strokeWidth = 7f,
                cap = StrokeCap.Round,
            )
            drawLine(
                color = KaosGoldBright,
                start = muzzle,
                end = end,
                strokeWidth = 2.5f,
                cap = StrokeCap.Round,
            )
            // Pinpoint target reticle
            val targetPt = Offset(muzzle.x + aimX * 260f, muzzle.y + aimY * 260f)
            drawCircle(Color(0xFFFF3B30), 20f, targetPt, style = Stroke(width = 2.8f))
            drawCircle(Color.White, 5f, targetPt)
            drawLine(Color(0xFFFF3B30), Offset(targetPt.x - 28f, targetPt.y), Offset(targetPt.x + 28f, targetPt.y), 2f)
            drawLine(Color(0xFFFF3B30), Offset(targetPt.x, targetPt.y - 28f), Offset(targetPt.x, targetPt.y + 28f), 2f)
        }

        // 2. RIFLE SCOPE (Burst AR / Sniper): Optical crosshair + 3-round burst pips!
        type == WeaponType.BURST_AR || type == WeaponType.SILENT_SNIPER -> {
            val dist = if (engine.isFiring || engine.manualAimActive) 290f else 200f
            val scopePos = Offset(p.x + aimX * dist, p.y - p.jumpHeight * 46f + aimY * dist)
            drawLine(
                color = Color(0x4438BDF8),
                start = muzzle,
                end = scopePos,
                strokeWidth = 2f,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f)),
            )
            drawCircle(Color(0x33000000), 34f, scopePos)
            drawCircle(Color(0xFF0F172A), 34f, scopePos, style = Stroke(width = 5f))
            drawCircle(Color.White.copy(alpha = 0.85f), 31f, scopePos, style = Stroke(width = 1.8f))
            drawLine(Color(0xFFEF4444), Offset(scopePos.x - 30f, scopePos.y), Offset(scopePos.x + 30f, scopePos.y), 1.8f)
            drawLine(Color(0xFFEF4444), Offset(scopePos.x, scopePos.y - 30f), Offset(scopePos.x, scopePos.y + 30f), 1.8f)
            drawCircle(Color(0xFFEF4444), 4.5f, scopePos)
            // 3-round burst indicator dots underneath scope
            if (type.burstCount > 1) {
                for (i in 0 until type.burstCount) {
                    val dotX = scopePos.x + (i - 1) * 11f
                    drawCircle(KaosGoldBright, 3.5f, Offset(dotX, scopePos.y + 42f))
                }
            }
        }

        // 3. SHOTGUN SPREAD (Pump / Tactical): Wide orange buckshot cone + pellet dots!
        type == WeaponType.PUMP_SHOTGUN || type == WeaponType.TACTICAL_SHOTGUN -> {
            val coneLen = 220f
            val halfSpread = (type.spreadDeg * 0.5f * PI / 180.0).toFloat()
            val leftEnd = Offset(muzzle.x + cos(p.angle - halfSpread) * coneLen, muzzle.y + sin(p.angle - halfSpread) * coneLen)
            val rightEnd = Offset(muzzle.x + cos(p.angle + halfSpread) * coneLen, muzzle.y + sin(p.angle + halfSpread) * coneLen)
            val conePath = Path().apply {
                moveTo(muzzle.x, muzzle.y)
                lineTo(leftEnd.x, leftEnd.y)
                lineTo(rightEnd.x, rightEnd.y)
                close()
            }
            drawPath(conePath, Color(0x1FF59E0B))
            val retPos = Offset(muzzle.x + aimX * 165f, muzzle.y + aimY * 165f)
            drawCircle(Color(0xFFF59E0B).copy(alpha = 0.78f), 32f, retPos, style = Stroke(width = 2.6f))
            // Pellet cluster dots
            for (i in 0 until 6) {
                val a = i * (PI / 3.0).toFloat()
                drawCircle(Color(0xFFFBBF24), 3.2f, Offset(retPos.x + cos(a) * 16f, retPos.y + sin(a) * 16f))
            }
            drawCircle(Color(0xFFF59E0B), 3.8f, retPos)
        }

        // 4. SMG RETICLE: Fast cyan tracking circle with subtle bloom expansion!
        else -> {
            val bloom = if (engine.isFiring) 6f + 4f * sin(engine.worldTime * 22f) else 0f
            val r = 24f + bloom
            val retPos = Offset(muzzle.x + aimX * 185f, muzzle.y + aimY * 185f)
            drawCircle(KaosElectricCyan.copy(alpha = 0.75f), r, retPos, style = Stroke(width = 2.2f))
            drawCircle(Color.White.copy(alpha = 0.9f), 3.2f, retPos)
            drawLine(KaosElectricCyan, Offset(retPos.x - r - 8f, retPos.y), Offset(retPos.x - r + 5f, retPos.y), 2.5f)
            drawLine(KaosElectricCyan, Offset(retPos.x + r - 5f, retPos.y), Offset(retPos.x + r + 8f, retPos.y), 2.5f)
            drawLine(KaosElectricCyan, Offset(retPos.x, retPos.y - r - 8f), Offset(retPos.x, retPos.y - r + 5f), 2.5f)
            drawLine(KaosElectricCyan, Offset(retPos.x, retPos.y + r - 5f), Offset(retPos.x, retPos.y + r + 8f), 2.5f)
        }
    }
}

private fun DrawScope.drawXRayVision(player: Combatant, engine: GameEngine) {
    val pulse = 0.5f + 0.5f * sin(engine.worldTime * 7f)
    // Translucent cyan holographic grid tint over every wall!
    engine.walls.forEach { w ->
        val sz = Size(w.right - w.left, w.bottom - w.top)
        drawRect(Color(0x442CE6FF), Offset(w.left, w.top), sz)
        drawRect(KaosElectricCyan.copy(alpha = 0.8f), Offset(w.left, w.top), sz, style = Stroke(width = 2.5f))
    }

    // Glowing neon-red tracking outlines & laser pointers to EVERY enemy through walls!
    engine.combatants.filter { it.alive && it.id != player.id }.forEach { enemy ->
        val ePos = Offset(enemy.x, enemy.y)
        drawLine(
            color = Color(0x66EF4444),
            start = Offset(player.x, player.y),
            end = ePos,
            strokeWidth = 2f,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f)),
        )
        val boxHalf = if (enemy.kind == EntityKind.TIGER_BOSS) 58f else 38f
        drawRoundRect(
            color = Color(0x33EF4444),
            topLeft = Offset(enemy.x - boxHalf, enemy.y - boxHalf - 10f),
            size = Size(boxHalf * 2f, boxHalf * 2f),
            cornerRadius = CornerRadius(10f, 10f),
        )
        drawRoundRect(
            color = Color(0xFFFF3B30).copy(alpha = 0.7f + 0.3f * pulse),
            topLeft = Offset(enemy.x - boxHalf, enemy.y - boxHalf - 10f),
            size = Size(boxHalf * 2f, boxHalf * 2f),
            cornerRadius = CornerRadius(10f, 10f),
            style = Stroke(width = 4f),
        )
    }
}

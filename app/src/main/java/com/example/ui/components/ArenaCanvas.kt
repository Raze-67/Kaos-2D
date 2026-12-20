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
import com.example.model.WeaponType
import com.example.ui.theme.KaosDangerRed
import com.example.ui.theme.KaosElectricCyan
import com.example.ui.theme.KaosGold
import com.example.ui.theme.KaosGoldBright
import com.example.ui.theme.KaosShieldBlue
import com.example.ui.theme.KaosTigerYellow
import com.example.ui.weaponDrawableRes
import kotlin.math.PI
import kotlin.math.cos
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

        val offsetX = size.width / 2f - engine.cameraX + shakeX
        val offsetY = size.height / 2f - engine.cameraY + shakeY

        // Deep turquoise ocean fill beyond map edges
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFF0E7490), Color(0xFF082F49)),
                center = center,
                radius = size.maxDimension * 0.9f,
            )
        )

        translate(left = offsetX, top = offsetY) {
            // 1. Hand-painted stylized 2D Battle Royale Island Map!
            drawImage(
                image = sprites.groundMap,
                srcOffset = IntOffset.Zero,
                srcSize = IntSize(sprites.groundMap.width, sprites.groundMap.height),
                dstOffset = IntOffset.Zero,
                dstSize = IntSize(GameEngine.WORLD_SIZE.toInt(), GameEngine.WORLD_SIZE.toInt()),
            )
            // Subtle drifting island wind streaks so the scene feels alive even when standing still!
            for (i in 0 until 8) {
                val wx = ((i * 390f + engine.worldTime * 85f) % GameEngine.WORLD_SIZE)
                val wy = ((i * 310f + sin(engine.worldTime * 0.7f + i) * 45f) % GameEngine.WORLD_SIZE)
                drawLine(
                    color = Color.White.copy(alpha = 0.18f),
                    start = Offset(wx, wy),
                    end = Offset(wx + 68f, wy + 12f),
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
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(KaosGoldBright.copy(alpha = 0.65f), Color.Transparent),
                            center = Offset(chest.x, chest.y),
                            radius = 48f + pulse * 14f,
                        ),
                        radius = 48f + pulse * 14f,
                        center = Offset(chest.x, chest.y),
                    )
                    if (scientistRadar) {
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
                        val idx = (c.id.hashCode().let { if (it < 0) -it else it }) % sprites.botsRed.size
                        sprites.botsRed[idx]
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

            // 8. Glowing Projectiles
            engine.projectiles.forEach { p ->
                drawCircle(p.color.copy(alpha = 0.5f), p.radius * 2.5f, Offset(p.x, p.y))
                drawCircle(if (p.isGolden || p.isMythicLightning) Color.White else p.color, p.radius, Offset(p.x, p.y))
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

            // 11c. Weapon-Specific ADS Reticles & Clutch Pistol Laser Beam!
            engine.player?.takeIf { it.alive }?.let { p ->
                drawWeaponAimingVisuals(p, engine)
            }

            // 11d. X-RAY VISION: Holographic grid on walls + glowing neon-red outlines on ALL enemies!
            engine.player?.takeIf { it.alive && it.xrayTimer > 0f }?.let { p ->
                drawXRayVision(p, engine)
            }

            // 12. Shrinking Lightning Storm Circle
            drawCircle(KaosElectricCyan.copy(alpha = 0.28f), engine.stormRadius, Offset(engine.stormCenterX, engine.stormCenterY), style = Stroke(width = 22f))
            drawCircle(Color.White.copy(alpha = 0.92f), engine.stormRadius, Offset(engine.stormCenterX, engine.stormCenterY), style = Stroke(width = 4.5f))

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
        if (wBitmap != null && !activeW.type.isConsumable) {
            val wDrawW = if (activeW.type.isMelee) 52f else 62f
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
    listOf(
        Offset(1880f, 1080f), Offset(2300f, 1080f),
        Offset(1880f, 1520f), Offset(2300f, 1520f),
    ).forEach { c ->
        drawCircle(KaosTigerYellow.copy(alpha = 0.45f * flicker), 36f, c)
        drawCircle(KaosGoldBright, 10f, c)
    }
}

private fun DrawScope.drawWeaponAimingVisuals(p: Combatant, engine: GameEngine) {
    val weapon = p.activeWeapon
    val type = weapon.type
    if (type.isConsumable) return

    val aimX = cos(p.angle)
    val aimY = sin(p.angle)
    val muzzle = Offset(p.x + aimX * 38f, p.y - p.jumpHeight * 46f + aimY * 38f)

    when {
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

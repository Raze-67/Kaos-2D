package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Construction
import androidx.compose.material.icons.rounded.FlashOn
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.KeyboardDoubleArrowUp
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.GameHudState
import com.example.model.MatchPhase
import com.example.model.SupportCardType
import com.example.ui.theme.KaosDangerRed
import com.example.ui.theme.KaosElectricCyan
import com.example.ui.theme.KaosGold
import com.example.ui.theme.KaosGoldBright
import com.example.ui.theme.KaosIceWhite
import com.example.ui.theme.KaosNavyDeep
import com.example.ui.theme.KaosRoyalBlue
import kotlin.math.hypot

@Composable
fun TouchControlsOverlay(
    hud: GameHudState,
    onMoveChange: (Float, Float) -> Unit,
    onAimFireChange: (Float, Float, Boolean, Boolean) -> Unit,
    onOpenChest: () -> Unit,
    onUseBench: () -> Unit,
    onPickupHammer: () -> Unit,
    onPickupMinigun: () -> Unit,
    onStartFusion: () -> Unit,
    onCycleWeapon: () -> Unit,
    onReload: () -> Unit,
    onJump: () -> Unit,
    onDash: () -> Unit,
    onToggleFocusCharge: () -> Unit,
    onUseCard: (SupportCardType) -> Unit,
    onSwingPickaxe: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 14.dp),
    ) {
        // === LEFT: Virtual Movement Joystick ===
        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(bottom = 6.dp),
        ) {
            VirtualJoystick(
                sizeDp = 114,
                accentColor = KaosElectricCyan,
                label = "حركة",
                testTag = "move_joystick",
                onVectorChange = { x, y, _ -> onMoveChange(x, y) },
            )
        }

        // Hide movement joystick while riding Sibertron aircraft
        if (hud.matchPhase == MatchPhase.AIRCRAFT_DROP) return@Box

        // === RIGHT: Aim & Fire Joystick + Contextual Action Buttons ===
        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(bottom = 4.dp),
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (hud.matchPhase != MatchPhase.PLAYING) {
                return@Column
            }
            // Contextual interactive buttons (appear only when near object / ready)
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (hud.canStartFusion) {
                    ActionPillButton(
                        text = "الدمج الأسطوري!",
                        icon = Icons.Rounded.AutoAwesome,
                        color = KaosGold,
                        contentColor = KaosNavyDeep,
                        testTag = "mythic_fusion_button",
                        onClick = onStartFusion,
                    )
                }
                if (hud.canPickupMinigun) {
                    ActionPillButton(
                        text = "التقاط الميني جن الأسطوري!",
                        icon = Icons.Rounded.FlashOn,
                        color = KaosGoldBright,
                        contentColor = KaosNavyDeep,
                        testTag = "pickup_minigun_button",
                        onClick = onPickupMinigun,
                    )
                }
                if (hud.canPickupHammer) {
                    ActionPillButton(
                        text = "التقاط المطرقة",
                        icon = Icons.Rounded.FlashOn,
                        color = KaosElectricCyan,
                        contentColor = KaosNavyDeep,
                        testTag = "pickup_hammer_button",
                        onClick = onPickupHammer,
                    )
                }
                if (hud.canOpenChest) {
                    ActionPillButton(
                        text = "فتح صندوق",
                        icon = Icons.Rounded.Inventory2,
                        color = KaosGoldBright,
                        contentColor = KaosNavyDeep,
                        testTag = "open_chest_button",
                        onClick = onOpenChest,
                    )
                }
                if (hud.canUseUpgradeBench) {
                    ActionPillButton(
                        text = "تطوير السلاح",
                        icon = Icons.Rounded.Build,
                        color = KaosRoyalBlue,
                        contentColor = KaosIceWhite,
                        testTag = "upgrade_bench_button",
                        onClick = onUseBench,
                    )
                }
            }

            // Focus Charge Ring + Support Cards (بطاقات الفزعة) quick row
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // Circular 0% -> 100% Focus / Charged Hammer Ring Button!
                val energyFrac = (hud.focusEnergy / 100f).coerceIn(0f, 1f)
                val ready = energyFrac >= 1f
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(
                            when {
                                ready -> KaosGold
                                hud.isChargingFocus -> Color(0xEE0D3B5E)
                                else -> Color(0xCC071120)
                            },
                        )
                        .clickable { onToggleFocusCharge() }
                        .testTag("focus_charge_button"),
                    contentAlignment = Alignment.Center,
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawCircle(
                            color = Color(0x44FFFFFF),
                            radius = size.minDimension / 2f - 2f,
                            style = Stroke(width = 2.8f),
                        )
                        drawArc(
                            color = if (ready) Color.White else if (hud.isChargingFocus) KaosGoldBright else KaosElectricCyan,
                            startAngle = -90f,
                            sweepAngle = 360f * energyFrac,
                            useCenter = false,
                            style = Stroke(width = 4.2f),
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Rounded.FlashOn,
                            contentDescription = "شحن الطاقة",
                            tint = if (ready) KaosNavyDeep else if (hud.isChargingFocus) KaosGoldBright else KaosElectricCyan,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = if (ready) "تفعيل" else "${hud.focusEnergy.toInt()}%",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (ready) KaosNavyDeep else Color.White,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }

                SupportCardType.entries.forEach { card ->
                    val count = hud.cards[card] ?: 0
                    val enabled = count > 0 && when (card) {
                        SupportCardType.ELIMINATE_TWO -> hud.activeQuiz != null
                        SupportCardType.FREEZE_ENEMY -> hud.activeQuiz == null && hud.hasNearbyEnemyForFreeze
                        SupportCardType.DOUBLE_REWARD -> true
                    }
                    Box(
                        modifier = Modifier
                            .size(width = 58.dp, height = 48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (enabled) card.color.copy(alpha = 0.28f) else Color(0x550F172A))
                            .border(
                                width = 1.5.dp,
                                color = if (enabled) card.color else Color(0x44FFFFFF),
                                shape = RoundedCornerShape(12.dp),
                            )
                            .clickable(enabled = enabled) { onUseCard(card) }
                            .testTag("card_${card.name.lowercase()}"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = card.shortAr,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (enabled) Color.White else Color.White.copy(alpha = 0.4f),
                                fontSize = 10.sp,
                                maxLines = 1,
                            )
                            Text(
                                text = "x$count",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (enabled) card.color else Color.White.copy(alpha = 0.4f),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }

            // Fast Dash + Jump + Reload + Weapon Swap + Big Aim/Fire Control
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                // Dedicated Pickaxe (بيكاكس) Stone Breaker button — works anytime, even when unarmed!
                Box(
                    modifier = Modifier
                        .size(50.dp)
                        .clip(CircleShape)
                        .background(
                            if (hud.isSwingingPickaxe) hud.pickaxeStyle.primaryColor else Color(0xCC0B1C36)
                        )
                        .border(2.dp, hud.pickaxeStyle.primaryColor, CircleShape)
                        .clickable { onSwingPickaxe() }
                        .testTag("swing_pickaxe_button"),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Rounded.Construction,
                            contentDescription = "مكسر أحجار (بيكاكس)",
                            tint = if (hud.isSwingingPickaxe) KaosNavyDeep else hud.pickaxeStyle.accentColor,
                            modifier = Modifier.size(19.dp),
                        )
                        Text(
                            text = "بيكاكس",
                            color = if (hud.isSwingingPickaxe) KaosNavyDeep else Color.White,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }

                val jumpReady = !hud.isJumping && hud.jumpCooldownFraction <= 0f
                Box(
                    modifier = Modifier
                        .size(50.dp)
                        .clip(CircleShape)
                        .background(if (hud.isJumping) KaosElectricCyan else Color(0xCC0B2C4D))
                        .border(1.8.dp, if (jumpReady || hud.isJumping) KaosElectricCyan else Color(0x44FFFFFF), CircleShape)
                        .clickable(enabled = jumpReady) { onJump() }
                        .testTag("touch_jump_button"),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Rounded.KeyboardDoubleArrowUp,
                            contentDescription = "قفز",
                            tint = if (hud.isJumping) KaosNavyDeep else KaosElectricCyan,
                            modifier = Modifier.size(20.dp),
                        )
                        Text(
                            text = "قفز",
                            color = if (hud.isJumping) KaosNavyDeep else Color.White,
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }

                // Dedicated Reload button with circular progress ring
                val canReload = !hud.isUnarmed && !hud.isReloading && hud.activeAmmoMax > 0 && hud.activeWeaponAmmo < hud.activeAmmoMax
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(if (hud.isReloading) Color(0xEE1E3A8A) else Color(0xCC0B1C36))
                        .clickable(enabled = canReload) { onReload() }
                        .testTag("reload_weapon_button"),
                    contentAlignment = Alignment.Center,
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawCircle(
                            color = Color(0x44FFFFFF),
                            radius = size.minDimension / 2f - 2f,
                            style = Stroke(width = 2.8f),
                        )
                        if (hud.isReloading) {
                            drawArc(
                                color = KaosGoldBright,
                                startAngle = -90f,
                                sweepAngle = 360f * hud.reloadProgress.coerceIn(0f, 1f),
                                useCenter = false,
                                style = Stroke(width = 4.2f),
                            )
                        }
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "إعادة تلقيم",
                            tint = if (hud.isReloading) KaosGoldBright else if (canReload) KaosElectricCyan else Color.White.copy(alpha = 0.4f),
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = if (hud.isReloading) "تلقيم" else if (hud.activeAmmoMax > 0) "${hud.activeWeaponAmmo}" else "∞",
                            color = if (hud.isReloading) KaosGoldBright else Color.White,
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }

                val dashReady = !hud.isDashing && hud.dashCooldownFraction <= 0f
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(
                            when {
                                hud.isDashing -> KaosGoldBright
                                dashReady -> Color(0xEE0B2C4D)
                                else -> Color(0x88071120)
                            },
                        )
                        .clickable(enabled = dashReady) { onDash() }
                        .testTag("dash_button"),
                    contentAlignment = Alignment.Center,
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawCircle(
                            color = Color(0x44FFFFFF),
                            radius = size.minDimension / 2f - 2f,
                            style = Stroke(width = 3f),
                        )
                        val readyFrac = 1f - hud.dashCooldownFraction.coerceIn(0f, 1f)
                        drawArc(
                            color = if (hud.isDashing) Color.White else if (dashReady) KaosElectricCyan else KaosGoldBright,
                            startAngle = -90f,
                            sweepAngle = 360f * readyFrac,
                            useCenter = false,
                            style = Stroke(width = 4.6f),
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Rounded.FlashOn,
                            contentDescription = "اندفاع سريع",
                            tint = if (hud.isDashing) KaosNavyDeep else if (dashReady) KaosElectricCyan else Color.White.copy(alpha = 0.55f),
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = if (hud.isDashing) "تفادي!" else "اندفاع",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (hud.isDashing) KaosNavyDeep else if (dashReady) Color.White else Color.White.copy(alpha = 0.5f),
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .size(50.dp)
                        .clip(CircleShape)
                        .background(Color(0xCC0B1C36))
                        .border(2.dp, hud.activeWeaponRarity.color, CircleShape)
                        .clickable { onCycleWeapon() }
                        .testTag("cycle_weapon_button"),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SwapHoriz,
                        contentDescription = "تبديل السلاح",
                        tint = hud.activeWeaponRarity.color,
                        modifier = Modifier.size(22.dp),
                    )
                }

                // Dual Aim + Auto-Fire pad (press & hold fires with auto-aim; drag aims manually!)
                VirtualJoystick(
                    sizeDp = 108,
                    accentColor = when {
                        hud.isUnarmed -> Color(0xFF64748B)
                        hud.mythicPowerRemaining > 0f -> KaosElectricCyan
                        else -> KaosDangerRed
                    },
                    label = when {
                        hud.isUnarmed -> "صندوق!"
                        hud.mythicPowerRemaining > 0f -> "صاعقة"
                        else -> "إطلاق"
                    },
                    showCrosshair = !hud.isUnarmed,
                    testTag = "fire_aim_joystick",
                    onVectorChange = { x, y, active ->
                        onAimFireChange(x, y, active, active && hypot(x, y) > 0.14f)
                    },
                )
            }
        }
    }
}

@Composable
private fun VirtualJoystick(
    sizeDp: Int,
    accentColor: Color,
    label: String,
    testTag: String,
    showCrosshair: Boolean = false,
    onVectorChange: (Float, Float, Boolean) -> Unit,
) {
    var knobOffset by remember { mutableStateOf(Offset.Zero) }
    var isActive by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .size(sizeDp.dp)
            .testTag(testTag)
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    down.consume()
                    val center = Offset(size.width / 2f, size.height / 2f)
                    val maxRadius = size.width * 0.36f
                    isActive = true

                    fun update(pos: Offset) {
                        val raw = pos - center
                        val dist = hypot(raw.x, raw.y)
                        val clamped = if (dist > maxRadius) {
                            Offset(raw.x / dist * maxRadius, raw.y / dist * maxRadius)
                        } else {
                            raw
                        }
                        knobOffset = clamped
                        onVectorChange(clamped.x / maxRadius, clamped.y / maxRadius, true)
                    }

                    update(down.position)
                    while (true) {
                        val event = awaitPointerEvent()
                        val pointer = event.changes.firstOrNull { it.id == down.id } ?: break
                        if (!pointer.pressed) {
                            pointer.consume()
                            break
                        }
                        pointer.consume()
                        update(pointer.position)
                    }

                    isActive = false
                    knobOffset = Offset.Zero
                    onVectorChange(0f, 0f, false)
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val r = size.minDimension / 2f
            drawCircle(
                color = Color(0x88071120),
                radius = r,
            )
            drawCircle(
                color = accentColor.copy(alpha = if (isActive) 0.9f else 0.55f),
                radius = r - 2f,
                style = Stroke(width = if (isActive) 4f else 2.5f),
            )
            val knobPos = Offset(center.x + knobOffset.x, center.y + knobOffset.y)
            drawCircle(
                color = accentColor.copy(alpha = if (isActive) 0.72f else 0.42f),
                radius = r * 0.40f,
                center = knobPos,
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.85f),
                radius = r * 0.40f,
                center = knobPos,
                style = Stroke(width = 2.5f),
            )
        }
        if (showCrosshair) {
            Icon(
                imageVector = Icons.Rounded.MyLocation,
                contentDescription = label,
                tint = Color.White,
                modifier = Modifier.size(28.dp),
            )
        } else {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.9f),
            )
        }
    }
}

@Composable
private fun ActionPillButton(
    text: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    contentColor: Color,
    testTag: String,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(color)
            .border(1.5.dp, Color.White.copy(alpha = 0.85f), RoundedCornerShape(50))
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 12.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = text,
            tint = contentColor,
            modifier = Modifier.size(18.dp),
        )
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = contentColor,
            fontWeight = FontWeight.Bold,
        )
    }
}

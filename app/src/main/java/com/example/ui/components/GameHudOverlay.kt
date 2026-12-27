package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GpsFixed
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.KeyboardDoubleArrowDown
import androidx.compose.material.icons.rounded.KeyboardDoubleArrowUp
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.engine.GameEngine
import com.example.model.EntityKind
import com.example.model.GameHudState
import com.example.model.GameMode
import com.example.model.TeamId
import com.example.ui.theme.KaosDangerRed
import com.example.ui.theme.KaosElectricCyan
import com.example.ui.theme.KaosEmerald
import com.example.ui.theme.KaosGold
import com.example.ui.theme.KaosGoldBright
import com.example.ui.theme.KaosIceWhite
import com.example.ui.theme.KaosNavyDeep
import com.example.ui.theme.KaosRoyalBlue
import com.example.ui.theme.KaosShieldBlue
import com.example.ui.theme.KaosTigerYellow
import com.example.ui.weaponDrawableRes

@Composable
fun GameHudOverlay(
    engine: GameEngine,
    hud: GameHudState,
    frameTick: Long,
    onSelectWeapon: (Int) -> Unit,
    onJump: () -> Unit,
    onToggleCrouch: () -> Unit,
    onToggleCamera: () -> Unit,
    onOpenSettings: () -> Unit = {},
    onOpenOrbxShop: () -> Unit = {},
    onStartTeamQuiz: () -> Unit = {},
    onExitToLobby: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 14.dp, vertical = 6.dp),
    ) {
        // === TOP LEFT: Zone, Alive, Kills, Exit ===
        Row(
            modifier = Modifier.align(Alignment.TopStart),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            IconButton(
                onClick = onExitToLobby,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(Color(0xBB071120))
                    .testTag("exit_match_button"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "خروج للوبي",
                    tint = KaosIceWhite,
                    modifier = Modifier.size(20.dp),
                )
            }

            HudBadge(
                icon = Icons.Rounded.Groups,
                value = "${hud.aliveCount}",
                label = "باقي",
                accent = KaosElectricCyan,
            )
            HudBadge(
                icon = Icons.Rounded.GpsFixed,
                value = "${hud.kills}",
                label = "إقصاء",
                accent = KaosGold,
            )
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xBB071120))
                    .border(1.dp, hud.currentZone.color.copy(alpha = 0.7f), RoundedCornerShape(12.dp))
                    .padding(horizontal = 10.dp, vertical = 6.dp),
            ) {
                Text(
                    text = hud.currentZone.labelAr,
                    style = MaterialTheme.typography.labelSmall,
                    color = hud.currentZone.color,
                )
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(hud.difficulty.accentColor.copy(alpha = 0.22f))
                    .border(1.dp, hud.difficulty.accentColor, RoundedCornerShape(12.dp))
                    .padding(horizontal = 8.dp, vertical = 6.dp),
            ) {
                Text(
                    text = hud.difficulty.labelAr,
                    style = MaterialTheme.typography.labelSmall,
                    color = hud.difficulty.accentColor,
                    fontWeight = FontWeight.Bold,
                )
            }
            Row(
                modifier = Modifier
                    .height(48.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Color(0xDD071120))
                    .border(1.5.dp, KaosGoldBright, RoundedCornerShape(50))
                    .clickable { onToggleCamera() }
                    .padding(horizontal = 12.dp)
                    .testTag("toggle_camera_button"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Visibility,
                    contentDescription = "تبديل المنظور",
                    tint = KaosGoldBright,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = hud.cameraMode.labelAr,
                    style = MaterialTheme.typography.labelSmall,
                    color = KaosGoldBright,
                    fontWeight = FontWeight.Bold,
                )
            }
            OrbxBadgePill(
                balance = hud.orbxBalance,
                onClick = onOpenOrbxShop,
            )
            IconButton(
                onClick = onOpenSettings,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(Color(0xCC071120))
                    .border(1.dp, KaosElectricCyan.copy(alpha = 0.6f), CircleShape)
                    .testTag("hud_settings_button"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Tune,
                    contentDescription = "إعدادات التحكم",
                    tint = KaosElectricCyan,
                    modifier = Modifier.size(20.dp),
                )
            }
        }

        // === TOP CENTER: Team Arena Scoreboard + Global Announcements ===
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 2.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            if (hud.gameMode == GameMode.TEAM_ARENA) {
                val totalSec = hud.teamMatchTimeRemaining.toInt().coerceAtLeast(0)
                val mm = totalSec / 60
                val ss = (totalSec % 60).toString().padStart(2, '0')
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color(0xEE071120))
                        .border(2.dp, KaosElectricCyan.copy(alpha = 0.85f), RoundedCornerShape(50))
                        .padding(horizontal = 16.dp, vertical = 5.dp)
                        .testTag("team_scoreboard_pill"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = "الأزرق ${hud.blueScore}",
                        color = Color(0xFF38BDF8),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Black,
                    )
                    Text(
                        text = ":",
                        color = KaosIceWhite,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Black,
                    )
                    Text(
                        text = "${hud.redScore} الأحمر",
                        color = Color(0xFFF87171),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Black,
                    )
                    Text(
                        text = "• $mm:$ss • الهدف ${hud.teamTargetScore}",
                        color = KaosGoldBright,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
                if (hud.activeQuiz == null && hud.playerRespawnRemaining <= 0f) {
                    Row(
                        modifier = Modifier
                            .height(48.dp)
                            .clip(RoundedCornerShape(50))
                            .background(
                                androidx.compose.ui.graphics.Brush.horizontalGradient(
                                    if (hud.isUnarmed) {
                                        listOf(Color(0xFFF59E0B), Color(0xFF0EA5E9))
                                    } else {
                                        listOf(Color(0xEE0F172A), Color(0xEE0369A1))
                                    },
                                ),
                            )
                            .border(
                                width = if (hud.isUnarmed) 2.2.dp else 1.5.dp,
                                color = if (hud.isUnarmed) Color.White else KaosGoldBright,
                                shape = RoundedCornerShape(50),
                            )
                            .clickable { onStartTeamQuiz() }
                            .padding(horizontal = 16.dp)
                            .testTag("team_arena_quiz_button"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        OrbxCoinIcon(size = 20.dp)
                        Text(
                            text = if (hud.isUnarmed) "أجب للسلاح الأول (+20 ORBX)" else "سؤال (+20 ORBX وسلاح)",
                            color = if (hud.isUnarmed) Color(0xFF041221) else KaosGoldBright,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Black,
                        )
                    }
                }
            }
            AnimatedVisibility(
                visible = hud.banner != null,
                enter = fadeIn(),
                exit = fadeOut(),
            ) {
                hud.banner?.let { b ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(Color(0xDD071120))
                            .border(2.dp, b.accentColor, RoundedCornerShape(50))
                            .padding(horizontal = 18.dp, vertical = 6.dp),
                    ) {
                        Text(
                            text = b.text,
                            style = MaterialTheme.typography.labelLarge,
                            color = b.accentColor,
                        )
                    }
                }
            }

            if (hud.isFusing) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(KaosGold)
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                ) {
                    Text(
                        text = "الدمج الأسطوري: ${hud.fusionTimeRemaining.toInt()}ث",
                        style = MaterialTheme.typography.labelLarge,
                        color = KaosNavyDeep,
                        fontWeight = FontWeight.Bold,
                    )
                }
            } else if (hud.mythicPowerRemaining > 0f) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(KaosElectricCyan)
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                ) {
                    Text(
                        text = "قوة الصواعق الأسطورية: ${hud.mythicPowerRemaining.toInt()}ث",
                        style = MaterialTheme.typography.labelLarge,
                        color = KaosNavyDeep,
                        fontWeight = FontWeight.Bold,
                    )
                }
            } else if (hud.inStorm && hud.gameMode != GameMode.TEAM_ARENA) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(KaosDangerRed)
                        .padding(horizontal = 14.dp, vertical = 3.dp),
                ) {
                    Text(
                        text = "خارج المنطقة الآمنة! عد للقلعة!",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                    )
                }
            }

            hud.orbxFlashText?.let { orbxMsg ->
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(
                            androidx.compose.ui.graphics.Brush.horizontalGradient(
                                listOf(Color(0xEE7F1D1D), Color(0xEE0369A1)),
                            ),
                        )
                        .border(2.dp, Color(0xFF38BDF8), RoundedCornerShape(50))
                        .padding(horizontal = 16.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    OrbxCoinIcon(size = 20.dp)
                    Text(
                        text = orbxMsg,
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Black,
                    )
                }
            }

            hud.feedbackFlashText?.let { msg ->
                Text(
                    text = msg,
                    style = MaterialTheme.typography.labelLarge,
                    color = KaosGoldBright,
                )
            }
        }

        // === TOP RIGHT: Compact Live MiniMap + Hammer Indicators ===
        Column(
            modifier = Modifier.align(Alignment.TopEnd),
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            MiniMap(
                engine = engine,
                frameTick = frameTick,
                modifier = Modifier.size(96.dp),
            )
            // Hammer collection icons (Battle Royale only)
            if (hud.gameMode != GameMode.TEAM_ARENA) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    StatusChip(
                        label = "الزرقاء",
                        active = hud.hasBlueHammer || hud.hasMythicHammer,
                        color = KaosElectricCyan,
                    )
                    StatusChip(
                        label = "السوداء",
                        active = hud.hasBlackHammer || hud.hasMythicHammer,
                        color = KaosTigerYellow,
                    )
                }
            }
            if (hud.hasGoldenSkinActive) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(KaosGold.copy(alpha = 0.25f))
                        .border(1.dp, KaosGoldBright, RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = KaosGoldBright, modifier = Modifier.size(12.dp))
                    Text("السكن الذهبي", style = MaterialTheme.typography.labelSmall, color = KaosGoldBright, fontSize = 10.sp)
                }
            }
        }

        // === BOTTOM CENTER: HP / Shield + Visual 5-Slot Weapon Hotbar + Jump & Crouch Right Underneath ===
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 2.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            // Active status pills
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                if (hud.xrayActive) {
                    EffectChip("X-Ray ${hud.xrayRemaining.toInt()}ث", Icons.Rounded.Visibility, KaosElectricCyan)
                }
                if (hud.doubleFireActive) {
                    EffectChip("دبل طلق ×2 ${hud.doubleFireRemaining.toInt()}ث", Icons.Rounded.Speed, KaosGoldBright)
                }
                if (hud.clutchModeActive) {
                    EffectChip("إيم تاريخي!", Icons.Rounded.GpsFixed, Color(0xFFFFB703))
                }
                if (hud.energyShieldActive) {
                    EffectChip("درع طاقة 100%", Icons.Rounded.Shield, KaosElectricCyan)
                } else if (hud.reductionShieldActive) {
                    EffectChip("درع 75%", Icons.Rounded.Shield, KaosGold)
                }
                if (hud.stealthRemaining > 0f) {
                    EffectChip("اختفاء ${hud.stealthRemaining.toInt()}ث", Icons.Rounded.VisibilityOff, Color(0xFF818CF8))
                }
                if (hud.speedBoostRemaining > 0f) {
                    EffectChip("سرعة!", Icons.Rounded.Bolt, KaosElectricCyan)
                }
                if (hud.isCrouching) {
                    EffectChip("منحني", Icons.Rounded.KeyboardDoubleArrowDown, KaosTigerYellow)
                }
            }

            // Shield & HP Bars
            Column(
                modifier = Modifier
                    .width(248.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xCC071120))
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                BarMeter(
                    label = "الدرع",
                    value = hud.shield,
                    max = hud.maxShield,
                    fillColor = KaosShieldBlue,
                )
                BarMeter(
                    label = "الصحة",
                    value = hud.hp,
                    max = hud.maxHp,
                    fillColor = if (hud.hp > 35f) KaosEmerald else KaosDangerRed,
                )
            }

            // 5 Visual Weapon & Item Slots (real transparent PNG sprites!)
            Row(
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                for (index in 0 until GameEngine.MAX_WEAPON_SLOTS) {
                    val weapon = hud.weaponSlots.getOrNull(index)
                    if (weapon != null) {
                        val isConsumable = weapon.type.isConsumable
                        val selected = !isConsumable && index == hud.activeWeaponIndex
                        val borderCol = when {
                            isConsumable -> weapon.rarity.color.takeIf { weapon.type.grantsEnergyShieldSec > 0f }
                                ?: if (weapon.type.hpRestore > 0f) KaosEmerald else KaosShieldBlue
                            hud.hasGoldenSkinActive -> KaosGoldBright
                            else -> weapon.rarity.color
                        }
                        val spriteRes = weaponDrawableRes(weapon.type, weapon.rarity)
                        Box(
                            modifier = Modifier
                                .width(62.dp)
                                .height(54.dp)
                                .clip(RoundedCornerShape(11.dp))
                                .background(
                                    if (selected) Color(0xEE1A3C6E)
                                    else if (isConsumable) Color(0xCC091D2E)
                                    else Color(0xBB071120),
                                )
                                .border(
                                    width = if (selected) 2.5.dp else 1.3.dp,
                                    color = if (selected) borderCol else borderCol.copy(alpha = 0.6f),
                                    shape = RoundedCornerShape(11.dp),
                                )
                                .clickable { onSelectWeapon(index) }
                                .testTag("weapon_slot_$index"),
                        ) {
                            // Weapon / Item image or custom glowing vector centered cleanly
                            if (spriteRes != null) {
                                Image(
                                    painter = painterResource(id = spriteRes),
                                    contentDescription = weapon.type.labelAr,
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier
                                        .align(Alignment.Center)
                                        .padding(top = 6.dp, bottom = 14.dp, start = 4.dp, end = 4.dp)
                                        .fillMaxSize(),
                                )
                            } else if (weapon.type.isLegendaryGlowingWeapon()) {
                                LegendaryWeaponIcon(
                                    type = weapon.type,
                                    modifier = Modifier
                                        .align(Alignment.Center)
                                        .padding(top = 6.dp, bottom = 14.dp, start = 4.dp, end = 4.dp)
                                        .fillMaxSize(),
                                )
                            }
                            // Slot number pill (top-start)
                            Text(
                                text = "${index + 1}",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (selected) KaosGoldBright else Color.White.copy(alpha = 0.65f),
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(horizontal = 4.dp, vertical = 1.dp),
                            )
                            // Ammo / stack badge (top-end)
                            Text(
                                text = if (weapon.type.maxAmmo == -1) "∞" else if (isConsumable) "×${weapon.ammo}" else "${weapon.ammo}",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isConsumable) Color.White else borderCol,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(horizontal = 4.dp, vertical = 1.dp),
                            )
                            // Short Arabic label strip at bottom
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .fillMaxWidth()
                                    .background(if (selected) borderCol.copy(alpha = 0.30f) else Color(0x66000000))
                                    .padding(vertical = 1.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = weapon.type.shortLabelAr,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (selected) Color.White else Color.White.copy(alpha = 0.86f),
                                    fontSize = 8.5.sp,
                                    maxLines = 1,
                                )
                            }
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .width(56.dp)
                                .height(54.dp)
                                .clip(RoundedCornerShape(11.dp))
                                .background(Color(0x55071120))
                                .border(1.dp, Color(0x33FFFFFF), RoundedCornerShape(11.dp)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "${index + 1}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0x55FFFFFF),
                                fontSize = 11.sp,
                            )
                        }
                    }
                }
            }

            // Directly underneath the weapon slots: JUMP & CROUCH (Walk-Crouched) buttons!
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val jumpReady = !hud.isJumping && hud.jumpCooldownFraction <= 0f
                Row(
                    modifier = Modifier
                        .width(116.dp)
                        .height(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            when {
                                hud.isJumping -> KaosElectricCyan
                                jumpReady -> Color(0xDD0C3B5E)
                                else -> Color(0x880B1C36)
                            },
                        )
                        .border(
                            width = if (jumpReady || hud.isJumping) 2.dp else 1.dp,
                            color = if (jumpReady || hud.isJumping) KaosElectricCyan else Color(0x44FFFFFF),
                            shape = RoundedCornerShape(14.dp),
                        )
                        .clickable(enabled = jumpReady) { onJump() }
                        .testTag("jump_button"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.KeyboardDoubleArrowUp,
                        contentDescription = "قفز",
                        tint = if (hud.isJumping) KaosNavyDeep else KaosElectricCyan,
                        modifier = Modifier.size(22.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (hud.isJumping) "في الهواء" else "قفز",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (hud.isJumping) KaosNavyDeep else Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                    )
                }

                Row(
                    modifier = Modifier
                        .width(122.dp)
                        .height(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            if (hud.isCrouching) KaosTigerYellow else Color(0xDD1A2438),
                        )
                        .border(
                            width = if (hud.isCrouching) 2.2.dp else 1.4.dp,
                            color = if (hud.isCrouching) Color.White else KaosTigerYellow.copy(alpha = 0.72f),
                            shape = RoundedCornerShape(14.dp),
                        )
                        .clickable { onToggleCrouch() }
                        .testTag("crouch_button"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.KeyboardDoubleArrowDown,
                        contentDescription = if (hud.isCrouching) "وقوف" else "مشي منحني",
                        tint = if (hud.isCrouching) KaosNavyDeep else KaosTigerYellow,
                        modifier = Modifier.size(22.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (hud.isCrouching) "منحني (قف)" else "انحناء",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (hud.isCrouching) KaosNavyDeep else Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                    )
                }
            }
        }

        // === CENTER: Respawn Countdown Overlay in Team Arena ===
        if (hud.gameMode == GameMode.TEAM_ARENA && hud.playerRespawnRemaining > 0f) {
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color(0xE8071120))
                    .border(2.dp, Color(0xFF38BDF8), RoundedCornerShape(20.dp))
                    .padding(horizontal = 24.dp, vertical = 14.dp)
                    .testTag("team_respawn_overlay"),
            ) {
                Text(
                    text = "عودة للمعركة خلال ${kotlin.math.ceil(hud.playerRespawnRemaining.toDouble()).toInt().coerceAtLeast(1)} ث...",
                    color = KaosGoldBright,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black,
                )
            }
        }
    }
}

@Composable
private fun MiniMap(
    engine: GameEngine,
    frameTick: Long,
    modifier: Modifier = Modifier,
) {
    val tick = frameTick
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xDD071120))
            .border(1.5.dp, KaosElectricCyan.copy(alpha = 0.7f), RoundedCornerShape(14.dp)),
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(4.dp)) {
            if (tick < 0L) return@Canvas
            if (engine.gameMode == GameMode.TEAM_ARENA) {
                val arenaW = GameEngine.ARENA_RIGHT - GameEngine.ARENA_LEFT
                val arenaH = GameEngine.ARENA_BOTTOM - GameEngine.ARENA_TOP
                val scale = minOf(size.width / arenaW, size.height / arenaH)
                val ox = (size.width - arenaW * scale) * 0.5f
                val oy = (size.height - arenaH * scale) * 0.5f
                fun mx(wx: Float) = ox + (wx - GameEngine.ARENA_LEFT) * scale
                fun my(wy: Float) = oy + (wy - GameEngine.ARENA_TOP) * scale

                // Sealed indoor arena floor themed by chosen ArenaMap
                val mapTheme = engine.arenaMap
                drawRect(
                    color = mapTheme.floorWestColor,
                    topLeft = Offset(ox, oy),
                    size = androidx.compose.ui.geometry.Size(arenaW * scale * 0.5f, arenaH * scale),
                )
                drawRect(
                    color = mapTheme.floorEastColor,
                    topLeft = Offset(ox + arenaW * scale * 0.5f, oy),
                    size = androidx.compose.ui.geometry.Size(arenaW * scale * 0.5f, arenaH * scale),
                )
                // Steel enclosing wall outline
                drawRect(
                    color = mapTheme.accentColor.copy(alpha = 0.95f),
                    topLeft = Offset(ox, oy),
                    size = androidx.compose.ui.geometry.Size(arenaW * scale, arenaH * scale),
                    style = Stroke(width = 2.2f),
                )
                // Center line & circle
                val midX = ox + arenaW * scale * 0.5f
                val midY = oy + arenaH * scale * 0.5f
                drawLine(Color.White.copy(alpha = 0.45f), Offset(midX, oy), Offset(midX, oy + arenaH * scale), strokeWidth = 1.2f)
                drawCircle(Color.White.copy(alpha = 0.45f), radius = arenaH * scale * 0.14f, center = Offset(midX, midY), style = Stroke(width = 1.2f))

                // Tactical cover walls
                engine.walls.forEach { w ->
                    drawRect(
                        color = Color(0xFF334155),
                        topLeft = Offset(mx(w.left), my(w.top)),
                        size = androidx.compose.ui.geometry.Size((w.right - w.left) * scale, (w.bottom - w.top) * scale),
                    )
                }

                // Indoor quiz chests
                engine.chests.filter { !it.opened }.forEach { ch ->
                    drawCircle(KaosGoldBright, 2.2f, Offset(mx(ch.x), my(ch.y)))
                }

                // Center Minigun
                if (engine.centerMinigun.available) {
                    drawCircle(KaosGoldBright.copy(alpha = 0.45f), 5.5f, Offset(mx(engine.centerMinigun.x), my(engine.centerMinigun.y)))
                    drawCircle(KaosGoldBright, 3.0f, Offset(mx(engine.centerMinigun.x), my(engine.centerMinigun.y)))
                }

                // Teammates (Blue) & Enemies (Red)
                engine.combatants.filter { it.alive && it.kind == EntityKind.BOT }.forEach { bot ->
                    val dotColor = if (bot.teamId == TeamId.BLUE) Color(0xFF38BDF8) else Color(0xFFF87171)
                    drawCircle(dotColor, 2.8f, Offset(mx(bot.x), my(bot.y)))
                }

                // Player arrow
                engine.player?.takeIf { it.alive }?.let { p ->
                    val px = mx(p.x)
                    val py = my(p.y)
                    val cosA = kotlin.math.cos(p.angle)
                    val sinA = kotlin.math.sin(p.angle)
                    val tip = Offset(px + cosA * 6.5f, py + sinA * 6.5f)
                    val left = Offset(px - cosA * 3.5f - sinA * 4f, py - sinA * 3.5f + cosA * 4f)
                    val right = Offset(px - cosA * 3.5f + sinA * 4f, py - sinA * 3.5f - cosA * 4f)
                    val arrow = androidx.compose.ui.graphics.Path().apply {
                        moveTo(tip.x, tip.y)
                        lineTo(left.x, left.y)
                        lineTo(right.x, right.y)
                        close()
                    }
                    drawPath(arrow, KaosElectricCyan)
                    drawCircle(Color.White, 2.4f, Offset(px, py))
                }
                return@Canvas
            }

            val s = size.width / GameEngine.WORLD_SIZE

            // Lush bright grassy island base
            drawRect(Color(0xFF22C55E).copy(alpha = 0.78f), Offset(0f, 0f), androidx.compose.ui.geometry.Size(GameEngine.WORLD_SIZE * s, GameEngine.WORLD_SIZE * s))
            // Subtle biome accents (Ancient Ruins NE & Desert Dunes SE)
            drawRect(Color(0xFF1E3A5F).copy(alpha = 0.55f), Offset(3200f * s, 0f), androidx.compose.ui.geometry.Size(2600f * s, 2100f * s))
            drawRect(Color(0xFFF59E0B).copy(alpha = 0.65f), Offset(2800f * s, 4200f * s), androidx.compose.ui.geometry.Size(3000f * s, 1600f * s))

            // Blue water lakes & wooden plank bridges on MiniMap!
            engine.mapProps.forEach { prop ->
                when (prop.kind) {
                    com.example.model.MapPropKind.WATER_LAKE,
                    com.example.model.MapPropKind.OASIS_POOL -> {
                        drawOval(
                            color = Color(0xFF0EA5E9),
                            topLeft = Offset((prop.x - prop.radius) * s, (prop.y - prop.radius * 0.72f) * s),
                            size = androidx.compose.ui.geometry.Size(prop.radius * 2f * s, prop.radius * 1.44f * s),
                        )
                    }
                    com.example.model.MapPropKind.WOOD_BRIDGE_H -> {
                        drawRect(
                            color = Color(0xFFB45309),
                            topLeft = Offset((prop.x - prop.radius) * s, (prop.y - 52f) * s),
                            size = androidx.compose.ui.geometry.Size(prop.radius * 2f * s, 104f * s),
                        )
                    }
                    com.example.model.MapPropKind.WOOD_BRIDGE_V -> {
                        drawRect(
                            color = Color(0xFFB45309),
                            topLeft = Offset((prop.x - 52f) * s, (prop.y - prop.radius) * s),
                            size = androidx.compose.ui.geometry.Size(104f * s, prop.radius * 2f * s),
                        )
                    }
                    else -> {}
                }
            }

            // Central 4 iconic landmarks
            drawRect(KaosRoyalBlue.copy(alpha = 0.75f), Offset(2610f * s, 2610f * s), androidx.compose.ui.geometry.Size(580f * s, 580f * s))
            drawRect(Color(0xFF16A34A).copy(alpha = 0.75f), Offset(2580f * s, 3860f * s), androidx.compose.ui.geometry.Size(640f * s, 466f * s))
            drawRect(KaosElectricCyan.copy(alpha = 0.65f), Offset(2580f * s, 1520f * s), androidx.compose.ui.geometry.Size(640f * s, 420f * s))
            drawRect(KaosTigerYellow.copy(alpha = 0.75f), Offset(3920f * s, 2640f * s), androidx.compose.ui.geometry.Size(520f * s, 520f * s))

            // Storm circle
            drawCircle(
                color = Color.White.copy(alpha = 0.75f),
                radius = engine.stormRadius * s,
                center = Offset(engine.stormCenterX * s, engine.stormCenterY * s),
                style = Stroke(width = 1.6f),
            )

            // Science loot chests (supply drops glow cyan, Scientist sees all clearly!)
            val radar = engine.player?.heroClass?.chestRadar == true
            engine.chests.filter { !it.opened && (radar || it.isSupplyDrop) }.forEach { ch ->
                drawCircle(
                    color = if (ch.isSupplyDrop) KaosElectricCyan else KaosGoldBright,
                    radius = if (ch.isSupplyDrop) 3.1f else 2.0f,
                    center = Offset(ch.x * s, ch.y * s),
                )
            }

            // Center Legendary Minigun glowing marker!
            if (engine.centerMinigun.available) {
                val mx = engine.centerMinigun.x * s
                val my = engine.centerMinigun.y * s
                drawCircle(KaosGoldBright.copy(alpha = 0.45f), 6.2f, Offset(mx, my))
                drawCircle(KaosGoldBright, 3.6f, Offset(mx, my))
            }

            // Boss dot
            engine.boss?.takeIf { it.alive }?.let { b ->
                drawCircle(KaosTigerYellow, 4.2f, Offset(b.x * s, b.y * s))
            }

            // Enemy bots
            engine.combatants.filter { it.alive && it.kind == EntityKind.BOT && it.stealthTimer <= 0f }.forEach { bot ->
                drawCircle(KaosDangerRed, 2.5f, Offset(bot.x * s, bot.y * s))
            }

            // Player directional marker arrow
            engine.player?.takeIf { it.alive }?.let { p ->
                val px = p.x * s
                val py = p.y * s
                val cosA = kotlin.math.cos(p.angle)
                val sinA = kotlin.math.sin(p.angle)
                val tip = Offset(px + cosA * 6.5f, py + sinA * 6.5f)
                val left = Offset(px - cosA * 3.5f - sinA * 4f, py - sinA * 3.5f + cosA * 4f)
                val right = Offset(px - cosA * 3.5f + sinA * 4f, py - sinA * 3.5f - cosA * 4f)
                val arrow = androidx.compose.ui.graphics.Path().apply {
                    moveTo(tip.x, tip.y)
                    lineTo(left.x, left.y)
                    lineTo(right.x, right.y)
                    close()
                }
                drawPath(arrow, KaosElectricCyan)
                drawCircle(Color.White, 2.4f, Offset(px, py))
            }
        }
    }
}

@Composable
private fun HudBadge(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    value: String,
    label: String,
    accent: Color,
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xCC071120))
            .border(1.dp, accent.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Icon(icon, contentDescription = label, tint = accent, modifier = Modifier.size(16.dp))
        Text(value, style = MaterialTheme.typography.labelLarge, color = Color.White, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.labelSmall, color = accent, fontSize = 10.sp)
    }
}

@Composable
private fun StatusChip(label: String, active: Boolean, color: Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(if (active) color else Color(0x88071120))
            .border(1.dp, if (active) Color.White else color.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
            .padding(horizontal = 8.dp, vertical = 3.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (active) KaosNavyDeep else Color.White.copy(alpha = 0.55f),
            fontSize = 10.sp,
        )
    }
}

@Composable
private fun EffectChip(text: String, icon: androidx.compose.ui.graphics.vector.ImageVector, color: Color) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(color.copy(alpha = 0.25f))
            .border(1.dp, color, RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(13.dp))
        Text(text, style = MaterialTheme.typography.labelSmall, color = color, fontSize = 10.sp)
    }
}

@Composable
private fun BarMeter(label: String, value: Float, max: Float, fillColor: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(
            text = value.toInt().toString(),
            style = MaterialTheme.typography.labelSmall,
            color = Color.White,
            modifier = Modifier.width(26.dp),
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .height(8.dp)
                .clip(RoundedCornerShape(50))
                .background(Color(0x55FFFFFF)),
        ) {
            val frac = (value / max.coerceAtLeast(1f)).coerceIn(0f, 1f)
            Box(
                modifier = Modifier
                    .fillMaxWidth(frac)
                    .height(8.dp)
                    .clip(RoundedCornerShape(50))
                    .background(fillColor),
            )
        }
        Spacer(modifier = Modifier.width(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = fillColor,
            fontSize = 10.sp,
        )
    }
}

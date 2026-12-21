package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.KaosSkin
import com.example.model.OrbxEconomyState
import com.example.ui.theme.KaosElectricCyan
import com.example.ui.theme.KaosGoldBright
import com.example.ui.theme.KaosIceWhite

@Composable
fun OrbxShopModal(
    economy: OrbxEconomyState,
    onBuyLuckBoost: () -> Unit,
    onBuyOrEquipSkin: (KaosSkin) -> Unit,
    onUpgradeXray: () -> Unit,
    onUpgradeDoubleFire: () -> Unit,
    onDismiss: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xC8020617))
            .padding(12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(
                    Brush.verticalGradient(listOf(Color(0xF80F172A), Color(0xF80A192F))),
                )
                .border(
                    width = 1.8.dp,
                    brush = Brush.horizontalGradient(listOf(Color(0xFFEF4444), Color(0xFF38BDF8))),
                    shape = RoundedCornerShape(22.dp),
                )
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    OrbxCoinIcon(size = 34.dp)
                    Column {
                        Text(
                            text = "متجر أوربيكس - ORBX",
                            color = KaosIceWhite,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Black,
                        )
                        Text(
                            text = "USE ORBX TO BOOST YOUR WEAPON LUCK! 🍀",
                            color = KaosGoldBright,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                        )
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OrbxBadgePill(balance = economy.balance)
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("orbx_shop_close_button"),
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = "إغلاق المتجر", tint = KaosIceWhite)
                    }
                }
            }

            // Luck Booster card
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        Brush.horizontalGradient(listOf(Color(0xFF3B0A16), Color(0xFF0B3B5E))),
                    )
                    .border(1.2.dp, KaosGoldBright.copy(alpha = 0.7f), RoundedCornerShape(16.dp))
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = KaosGoldBright, modifier = Modifier.size(28.dp))
                    Column {
                        Text(
                            text = "معزز الحظ للصندوق القادم (${economy.luckBoostCharges} شحنة)",
                            color = KaosIceWhite,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Black,
                        )
                        Text(
                            text = "يرفع فرصة الحصول على الأسلحة الأسطورية (الميني جن، سلاح الـ3 طلقات، البلازما)",
                            color = Color(0xFFBAE6FD),
                            fontSize = 11.sp,
                        )
                    }
                }
                Button(
                    onClick = onBuyLuckBoost,
                    enabled = economy.balance >= 3,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("buy_luck_boost_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = KaosGoldBright),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Text("3 ORBX", color = Color(0xFF1F1600), fontWeight = FontWeight.Black)
                }
            }

            // Focus Upgrades row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                FocusUpgradeCard(
                    title = "رؤية X-Ray",
                    subtitle = "الزيادة الحالية: +${economy.xrayBonusSeconds.toInt()}ث",
                    cost = 5,
                    enabled = economy.balance >= 5,
                    accent = KaosElectricCyan,
                    icon = { Icon(Icons.Rounded.Visibility, contentDescription = null, tint = KaosElectricCyan) },
                    testTag = "upgrade_xray_button",
                    onClick = onUpgradeXray,
                    modifier = Modifier.weight(1f),
                )
                FocusUpgradeCard(
                    title = "مضاعفة الطلقات ×2",
                    subtitle = "الزيادة الحالية: +${economy.doubleFireBonusSeconds.toInt()}ث",
                    cost = 6,
                    enabled = economy.balance >= 6,
                    accent = Color(0xFFEF4444),
                    icon = { Icon(Icons.Rounded.Bolt, contentDescription = null, tint = Color(0xFFEF4444)) },
                    testTag = "upgrade_double_fire_button",
                    onClick = onUpgradeDoubleFire,
                    modifier = Modifier.weight(1f),
                )
            }

            // Skins Shop
            Text(
                text = "السكنات الحصرية",
                color = KaosIceWhite,
                fontSize = 14.sp,
                fontWeight = FontWeight.Black,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                KaosSkin.entries.forEach { skin ->
                    val owned = skin.id in economy.ownedSkinIds
                    val equipped = economy.equippedSkin == skin
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (equipped) Color(0xFF132F4C) else Color(0xFF111D30))
                            .border(
                                width = if (equipped) 2.dp else 1.dp,
                                color = if (equipped) skin.accentColor else Color(0xFF334155),
                                shape = RoundedCornerShape(14.dp),
                            )
                            .clickable(enabled = owned || economy.balance >= skin.costOrbx) {
                                onBuyOrEquipSkin(skin)
                            }
                            .padding(10.dp)
                            .testTag("skin_card_${skin.id}"),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(skin.bodyTint)
                                .border(2.5.dp, skin.accentColor, CircleShape),
                        )
                        Text(
                            text = skin.labelAr,
                            color = KaosIceWhite,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = when {
                                equipped -> "مُرتدى"
                                owned -> "ارتداء"
                                else -> "${skin.costOrbx} ORBX"
                            },
                            color = when {
                                equipped -> KaosElectricCyan
                                owned -> Color(0xFF4ADE80)
                                economy.balance >= skin.costOrbx -> KaosGoldBright
                                else -> Color(0xFF64748B)
                            },
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FocusUpgradeCard(
    title: String,
    subtitle: String,
    cost: Int,
    enabled: Boolean,
    accent: Color,
    icon: @Composable () -> Unit,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFF111D30))
            .border(1.dp, accent.copy(alpha = 0.6f), RoundedCornerShape(14.dp))
            .padding(10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f),
        ) {
            icon()
            Column {
                Text(title, color = KaosIceWhite, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Text(subtitle, color = Color(0xFF94A3B8), fontSize = 10.sp)
            }
        }
        Button(
            onClick = onClick,
            enabled = enabled,
            modifier = Modifier
                .heightIn(min = 48.dp)
                .testTag(testTag),
            colors = ButtonDefaults.buttonColors(containerColor = accent),
            shape = RoundedCornerShape(10.dp),
        ) {
            Text("+4ث ($cost)", color = Color(0xFF041221), fontWeight = FontWeight.Black, fontSize = 11.sp)
        }
    }
}

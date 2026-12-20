package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.WeaponInstance
import com.example.ui.theme.KaosEmerald
import com.example.ui.theme.KaosGoldBright
import com.example.ui.theme.KaosIceWhite
import com.example.ui.theme.KaosNavy
import com.example.ui.theme.KaosNavyDeep
import com.example.ui.weaponDrawableRes

@Composable
fun WeaponSwapOverlay(
    incomingWeapon: WeaponInstance,
    currentSlots: List<WeaponInstance>,
    onSwapSlot: (Int) -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0x88040B16)),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxWidth(0.92f)
                .clip(RoundedCornerShape(22.dp))
                .background(KaosNavy.copy(alpha = 0.97f))
                .border(2.dp, incomingWeapon.rarity.color, RoundedCornerShape(22.dp))
                .padding(horizontal = 18.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // Header clearly stating what weapon you're swapping in and its tier!
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SwapHoriz,
                        contentDescription = null,
                        tint = incomingWeapon.rarity.color,
                    )
                    Text(
                        text = "الحقيبة ممتلئة (5/5) — تبدل السلاح: ${incomingWeapon.type.labelAr} (${incomingWeapon.rarity.labelAr}) بـ أيش؟",
                        style = MaterialTheme.typography.titleMedium,
                        color = KaosIceWhite,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }

            // Highlight incoming weapon stats
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(incomingWeapon.rarity.color.copy(alpha = 0.22f))
                    .border(1.5.dp, incomingWeapon.rarity.color, RoundedCornerShape(50))
                    .padding(horizontal = 14.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val incomingSprite = weaponDrawableRes(incomingWeapon.type, incomingWeapon.rarity)
                if (incomingSprite != null) {
                    Image(
                        painter = painterResource(id = incomingSprite),
                        contentDescription = incomingWeapon.type.labelAr,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(width = 58.dp, height = 34.dp),
                    )
                } else if (incomingWeapon.type.isLegendaryGlowingWeapon()) {
                    LegendaryWeaponIcon(
                        type = incomingWeapon.type,
                        modifier = Modifier.size(width = 58.dp, height = 34.dp),
                    )
                }
                Text(
                    text = incomingWeapon.type.labelAr,
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White,
                )
                Text(
                    text = if (incomingWeapon.type.isConsumable) "×${incomingWeapon.ammo}" else "تطوير: ${incomingWeapon.rarity.labelAr}",
                    style = MaterialTheme.typography.labelLarge,
                    color = incomingWeapon.rarity.color,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = if (incomingWeapon.type.isConsumable) "أداة دعم" else "الضرر: ${incomingWeapon.effectiveDamage.toInt()}",
                    style = MaterialTheme.typography.labelLarge,
                    color = KaosGoldBright,
                )
            }

            // 5 Weapon Slots Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                currentSlots.forEachIndexed { index, slotWeapon ->
                    val isUpgrade = incomingWeapon.rarity.level > slotWeapon.rarity.level ||
                        (incomingWeapon.type == slotWeapon.type && incomingWeapon.rarity.level > slotWeapon.rarity.level)
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(KaosNavyDeep)
                            .border(
                                width = 2.dp,
                                color = slotWeapon.rarity.color,
                                shape = RoundedCornerShape(14.dp),
                            )
                            .clickable { onSwapSlot(index) }
                            .padding(horizontal = 8.dp, vertical = 10.dp)
                            .testTag("swap_slot_$index"),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = "خانة ${index + 1}",
                            style = MaterialTheme.typography.labelSmall,
                            color = KaosIceWhite.copy(alpha = 0.6f),
                            fontSize = 10.sp,
                        )
                        val slotSprite = weaponDrawableRes(slotWeapon.type, slotWeapon.rarity)
                        if (slotSprite != null) {
                            Image(
                                painter = painterResource(id = slotSprite),
                                contentDescription = slotWeapon.type.labelAr,
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(34.dp),
                            )
                        } else if (slotWeapon.type.isLegendaryGlowingWeapon()) {
                            LegendaryWeaponIcon(
                                type = slotWeapon.type,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(34.dp),
                            )
                        }
                        Text(
                            text = slotWeapon.type.shortLabelAr,
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            fontSize = 11.sp,
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(slotWeapon.rarity.color.copy(alpha = 0.25f))
                                .padding(horizontal = 8.dp, vertical = 2.dp),
                        ) {
                            Text(
                                text = if (slotWeapon.type.isConsumable) "×${slotWeapon.ammo}" else slotWeapon.rarity.labelAr,
                                style = MaterialTheme.typography.labelSmall,
                                color = slotWeapon.rarity.color,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        Text(
                            text = if (slotWeapon.type.isConsumable) "علاج/درع" else "ضرر ${slotWeapon.effectiveDamage.toInt()}",
                            style = MaterialTheme.typography.labelSmall,
                            color = KaosIceWhite.copy(alpha = 0.8f),
                            fontSize = 10.sp,
                        )
                        if (isUpgrade) {
                            Text(
                                text = "ترقية ↑",
                                style = MaterialTheme.typography.labelSmall,
                                color = KaosEmerald,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp,
                            )
                        }
                    }
                }
            }

            // Skip / Keep current weapons button
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(Color(0x33FFFFFF))
                    .border(1.dp, Color(0x66FFFFFF), RoundedCornerShape(50))
                    .clickable { onCancel() }
                    .padding(horizontal = 18.dp, vertical = 8.dp)
                    .testTag("cancel_weapon_swap_button"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(Icons.Rounded.Close, contentDescription = null, tint = Color.White)
                Text(
                    text = "ترك السلاح والاحتفاظ بحقيبتي",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White,
                )
            }
        }
    }
}

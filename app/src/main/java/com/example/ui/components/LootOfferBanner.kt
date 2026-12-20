package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Inventory2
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.WeaponInstance
import com.example.ui.theme.KaosDangerRed
import com.example.ui.theme.KaosEmerald
import com.example.ui.theme.KaosGoldBright
import com.example.ui.theme.KaosNavyDeep
import com.example.ui.weaponDrawableRes

/**
 * Non-blocking floating pickup prompt positioned near the top so players can keep walking,
 * aiming, and fighting freely while deciding whether to pick up the weapon!
 */
@Composable
fun LootOfferBanner(
    offer: WeaponInstance,
    slotsUsed: Int,
    maxSlots: Int,
    onAccept: () -> Unit,
    onDecline: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(top = 48.dp, start = 20.dp, end = 20.dp),
        contentAlignment = Alignment.TopCenter,
    ) {
        Row(
            modifier = Modifier
                .widthIn(max = 580.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(KaosNavyDeep.copy(alpha = 0.94f))
                .border(2.dp, offer.rarity.color, RoundedCornerShape(18.dp))
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            val spriteRes = weaponDrawableRes(offer.type, offer.rarity)
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(offer.rarity.color.copy(alpha = 0.20f))
                    .border(1.5.dp, offer.rarity.color, RoundedCornerShape(12.dp))
                    .padding(4.dp),
                contentAlignment = Alignment.Center,
            ) {
                if (spriteRes != null) {
                    Image(
                        painter = painterResource(id = spriteRes),
                        contentDescription = offer.type.labelAr,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(40.dp),
                    )
                } else if (offer.type.isLegendaryGlowingWeapon()) {
                    LegendaryWeaponIcon(
                        type = offer.type,
                        modifier = Modifier.size(40.dp),
                    )
                } else {
                    Icon(
                        imageVector = Icons.Rounded.Inventory2,
                        contentDescription = null,
                        tint = offer.rarity.color,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = "تبغى تاخذ: ${offer.type.labelAr}؟",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = if (offer.type.isConsumable) "الكمية: ×${offer.ammo}" else "التطوير: ${offer.rarity.labelAr}",
                        style = MaterialTheme.typography.labelSmall,
                        color = offer.rarity.color,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = when {
                            offer.type.grantsEnergyShieldSec > 0f -> "درع كامل + مناعة ${offer.type.grantsEnergyShieldSec.toInt()}ث"
                            offer.type.hpRestore > 0f -> "شفاء +${offer.type.hpRestore.toInt()}"
                            offer.type.shieldRestore > 0f -> "درع +${offer.type.shieldRestore.toInt()}"
                            else -> "الضرر: ${offer.effectiveDamage.toInt()}"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = KaosGoldBright,
                    )
                    Text(
                        text = if (slotsUsed >= maxSlots) "الحقيبة ممتلئة ($slotsUsed/$maxSlots)" else "الحقيبة ($slotsUsed/$maxSlots)",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.72f),
                        fontSize = 10.sp,
                    )
                }
            }

            // Yes ("أيوه") button
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(KaosEmerald)
                    .clickable { onAccept() }
                    .padding(horizontal = 14.dp, vertical = 12.dp)
                    .testTag("loot_offer_yes_button"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Icon(Icons.Rounded.Check, contentDescription = "أيوه", tint = KaosNavyDeep, modifier = Modifier.size(18.dp))
                Text(
                    text = "أيوه",
                    style = MaterialTheme.typography.labelLarge,
                    color = KaosNavyDeep,
                    fontWeight = FontWeight.Bold,
                )
            }

            // No ("لا") button
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(KaosDangerRed.copy(alpha = 0.25f))
                    .border(1.dp, KaosDangerRed, RoundedCornerShape(12.dp))
                    .clickable { onDecline() }
                    .padding(horizontal = 12.dp, vertical = 12.dp)
                    .testTag("loot_offer_no_button"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Icon(Icons.Rounded.Close, contentDescription = "لا", tint = Color.White, modifier = Modifier.size(18.dp))
                Text(
                    text = "لا",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White,
                )
            }
        }
    }
}

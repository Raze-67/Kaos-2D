package com.example.ui

import androidx.annotation.DrawableRes
import com.example.R
import com.example.model.WeaponRarity
import com.example.model.WeaponType

@DrawableRes
fun weaponDrawableRes(type: WeaponType, rarity: WeaponRarity = WeaponRarity.COMMON): Int? {
    return when (type) {
        WeaponType.PUMP_SHOTGUN -> R.drawable.sprite_weapon_pump_shotgun
        WeaponType.TACTICAL_SHOTGUN -> R.drawable.sprite_weapon_tactical_shotgun
        WeaponType.BURST_AR -> R.drawable.sprite_weapon_burst_ar
        WeaponType.STRIKER_AR -> R.drawable.sprite_weapon_heavy_ar
        WeaponType.TACTICAL_SMG -> R.drawable.sprite_weapon_tactical_smg
        WeaponType.DRUM_GUN -> if (rarity == WeaponRarity.LEGENDARY) R.drawable.sprite_weapon_mythic_smg else R.drawable.sprite_weapon_drum_gun
        WeaponType.MYTHIC_SMG -> R.drawable.sprite_weapon_mythic_smg
        WeaponType.LAST_BREATH_PISTOL -> R.drawable.sprite_weapon_clutch_pistol
        WeaponType.MINI_SHIELD -> R.drawable.sprite_item_mini_shield
        WeaponType.BIG_SHIELD -> R.drawable.sprite_item_big_shield
        WeaponType.INFINITY_SHIELD -> R.drawable.sprite_item_infinity_shield
        WeaponType.MEDKIT -> R.drawable.sprite_item_medkit
        WeaponType.GRENADE_LAUNCHER -> R.drawable.sprite_weapon_heavy_ar
        WeaponType.SILENT_SNIPER -> R.drawable.sprite_weapon_burst_ar
        WeaponType.MINES -> R.drawable.sprite_item_hammer_2
        WeaponType.FAST_SMG,
        WeaponType.ELECTRIC_AR,
        WeaponType.CLOSE_SHOTGUN,
        WeaponType.LEGENDARY_MINIGUN,
        WeaponType.LASER_BOW,
        WeaponType.PLASMA_CANNON,
        WeaponType.UNARMED -> null
    }
}

package com.example.ui

import androidx.annotation.DrawableRes
import com.example.R
import com.example.model.HeroClass

@DrawableRes
fun HeroClass.portraitRes(): Int = when (this) {
    HeroClass.SCIENTIST -> R.drawable.img_hero_scientist_1797732744414
    HeroClass.DESERT_KNIGHT -> R.drawable.img_hero_knight_1797732745220
    HeroClass.FORTRESS_GUARD -> R.drawable.img_hero_guard_1797732760907
    HeroClass.SHADOW_NINJA -> R.drawable.img_hero_ninja_1797732762606
    HeroClass.LEGEND_TEACHER -> R.drawable.img_hero_teacher_1797732763430
    HeroClass.PHANTOM_GHOST -> R.drawable.img_hero_phantom_ghost_1798374890793
    HeroClass.CAPTAIN_FALCON -> R.drawable.img_hero_captain_falcon_1798374892540
    HeroClass.BANANA_HERO -> R.drawable.img_hero_banana_hero_1798374892760
    HeroClass.AGENT_RAMI -> R.drawable.img_hero_agent_rami_1798374892248
}

@DrawableRes
fun bossTigerPortraitRes(): Int = R.drawable.img_boss_tiger_1797732745378

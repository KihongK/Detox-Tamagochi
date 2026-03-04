package com.detox.tamagotchi.domain.model

import androidx.annotation.DrawableRes
import com.detox.tamagotchi.R

object SpriteResolver {

    @DrawableRes
    fun resolve(stage: EvolutionStage, category: ActivityCategory): Int {
        return when (stage) {
            EvolutionStage.EGG -> when (category) {
                ActivityCategory.SLEEPING -> R.drawable.ic_sprite_egg_sleeping
                ActivityCategory.PEACEFUL -> R.drawable.ic_sprite_egg_peaceful
                ActivityCategory.SNS -> R.drawable.ic_sprite_egg_sns
                ActivityCategory.VIDEO -> R.drawable.ic_sprite_egg_video
                ActivityCategory.GAME -> R.drawable.ic_sprite_egg_game
                ActivityCategory.DANGER -> R.drawable.ic_sprite_egg_danger
            }
            EvolutionStage.BABY -> when (category) {
                ActivityCategory.SLEEPING -> R.drawable.ic_sprite_baby_sleeping
                ActivityCategory.PEACEFUL -> R.drawable.ic_sprite_baby_peaceful
                ActivityCategory.SNS -> R.drawable.ic_sprite_baby_sns
                ActivityCategory.VIDEO -> R.drawable.ic_sprite_baby_video
                ActivityCategory.GAME -> R.drawable.ic_sprite_baby_game
                ActivityCategory.DANGER -> R.drawable.ic_sprite_baby_danger
            }
            EvolutionStage.ADULT -> when (category) {
                ActivityCategory.SLEEPING -> R.drawable.ic_sprite_adult_sleeping
                ActivityCategory.PEACEFUL -> R.drawable.ic_sprite_adult_peaceful
                ActivityCategory.SNS -> R.drawable.ic_sprite_adult_sns
                ActivityCategory.VIDEO -> R.drawable.ic_sprite_adult_video
                ActivityCategory.GAME -> R.drawable.ic_sprite_adult_game
                ActivityCategory.DANGER -> R.drawable.ic_sprite_adult_danger
            }
        }
    }
}

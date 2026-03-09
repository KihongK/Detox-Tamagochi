package com.detox.tamagotchi.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.detox.tamagotchi.R
import com.detox.tamagotchi.domain.model.EvolutionStage
import com.detox.tamagotchi.ui.theme.SoftMint
import com.detox.tamagotchi.ui.theme.SoftPink
import com.detox.tamagotchi.ui.theme.SoftYellow

@Composable
fun TamagotchiDisplay(
    evolutionStage: EvolutionStage,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "tamagotchi_bounce")
    val scale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )

    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.55f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow_alpha"
    )

    val drawableRes = when (evolutionStage) {
        EvolutionStage.EGG -> R.drawable.ic_egg
        EvolutionStage.BABY -> R.drawable.ic_baby
        EvolutionStage.ADULT -> R.drawable.ic_adult
    }

    val glowColor = when (evolutionStage) {
        EvolutionStage.EGG -> SoftYellow
        EvolutionStage.BABY -> SoftPink
        EvolutionStage.ADULT -> SoftMint
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .drawBehind {
                val glowRadius = size.minDimension * 0.75f
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            glowColor.copy(alpha = glowAlpha),
                            glowColor.copy(alpha = glowAlpha * 0.4f),
                            Color.Transparent
                        ),
                        radius = glowRadius
                    ),
                    radius = glowRadius
                )
            }
    ) {
        Image(
            painter = painterResource(id = drawableRes),
            contentDescription = evolutionStage.name,
            modifier = Modifier
                .size(200.dp)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }
        )
    }
}

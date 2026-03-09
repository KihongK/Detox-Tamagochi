package com.detox.tamagotchi.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import com.detox.tamagotchi.domain.GameBalanceConfig
import com.detox.tamagotchi.ui.theme.CriticalRed
import com.detox.tamagotchi.ui.theme.GradientGreen
import com.detox.tamagotchi.ui.theme.GradientRed
import com.detox.tamagotchi.ui.theme.GradientYellow
import com.detox.tamagotchi.ui.theme.HealthyGreen
import com.detox.tamagotchi.ui.theme.WarningYellow

@Composable
fun HpBar(
    hp: Int,
    modifier: Modifier = Modifier
) {
    val progress by animateFloatAsState(
        targetValue = hp.toFloat() / GameBalanceConfig.MAX_HP,
        animationSpec = tween(durationMillis = 500),
        label = "hp_progress"
    )

    val labelColor by animateColorAsState(
        targetValue = when {
            hp > 60 -> HealthyGreen
            hp > 20 -> WarningYellow
            else -> CriticalRed
        },
        animationSpec = tween(durationMillis = 300),
        label = "hp_color"
    )

    val barStartColor by animateColorAsState(
        targetValue = when {
            hp > 60 -> GradientGreen.copy(alpha = 0.7f)
            hp > 20 -> GradientGreen
            else -> GradientYellow
        },
        animationSpec = tween(durationMillis = 500),
        label = "hp_start_color"
    )

    val barEndColor by animateColorAsState(
        targetValue = when {
            hp > 60 -> GradientGreen
            hp > 20 -> GradientYellow
            else -> GradientRed
        },
        animationSpec = tween(durationMillis = 500),
        label = "hp_end_color"
    )

    Column(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "❤️ HP",
                style = MaterialTheme.typography.labelMedium,
                color = labelColor
            )
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = "$hp / ${GameBalanceConfig.MAX_HP}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(14.dp)
                .clip(RoundedCornerShape(50))
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(progress.coerceIn(0f, 1f))
                    .background(
                        brush = Brush.horizontalGradient(
                            colors = listOf(barStartColor, barEndColor)
                        )
                    )
            )
        }
    }
}

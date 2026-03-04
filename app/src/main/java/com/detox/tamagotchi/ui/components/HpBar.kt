package com.detox.tamagotchi.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.detox.tamagotchi.domain.GameBalanceConfig
import com.detox.tamagotchi.ui.theme.CriticalRed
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

    val color by animateColorAsState(
        targetValue = when {
            hp > 60 -> HealthyGreen
            hp > 20 -> WarningYellow
            else -> CriticalRed
        },
        animationSpec = tween(durationMillis = 300),
        label = "hp_color"
    )

    Column(modifier = modifier) {
        Text(
            text = "HP: $hp/${GameBalanceConfig.MAX_HP}",
            style = MaterialTheme.typography.labelMedium,
            color = color
        )
        Spacer(modifier = Modifier.height(4.dp))
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier.fillMaxWidth(),
            color = color,
            trackColor = MaterialTheme.colorScheme.surfaceVariant
        )
    }
}

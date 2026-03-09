package com.detox.tamagotchi.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PhonelinkOff
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.detox.tamagotchi.R
import com.detox.tamagotchi.domain.model.UsageSummary
import com.detox.tamagotchi.ui.theme.CriticalRed
import com.detox.tamagotchi.ui.theme.HealthyGreen
import com.detox.tamagotchi.ui.theme.SoftBlue
import com.detox.tamagotchi.ui.theme.SoftMint
import com.detox.tamagotchi.ui.theme.WarningYellow

@Composable
fun StatsCard(
    usageSummary: UsageSummary,
    modifier: Modifier = Modifier
) {
    ElevatedCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            SoftMint.copy(alpha = 0.25f),
                            SoftBlue.copy(alpha = 0.18f)
                        )
                    )
                )
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = stringResource(R.string.today_stats),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            StatRow(
                icon = Icons.Default.PhonelinkOff,
                iconTint = HealthyGreen,
                iconBg = HealthyGreen,
                label = stringResource(R.string.screen_off_time),
                value = formatMinutes(usageSummary.screenOffMinutes)
            )

            StatRow(
                icon = Icons.Default.Warning,
                iconTint = WarningYellow,
                iconBg = WarningYellow,
                label = stringResource(R.string.stimulating_app_time),
                value = formatMinutes(usageSummary.negativeAppMinutes)
            )

            val pointsColor = if (usageSummary.netPoints >= 0) HealthyGreen else CriticalRed
            StatRow(
                icon = Icons.Default.Star,
                iconTint = pointsColor,
                iconBg = pointsColor,
                label = stringResource(R.string.net_points),
                value = "${if (usageSummary.netPoints >= 0) "+" else ""}${usageSummary.netPoints}"
            )
        }
    }
}

@Composable
private fun StatRow(
    icon: ImageVector,
    iconTint: Color,
    iconBg: Color,
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .background(color = iconBg.copy(alpha = 0.15f), shape = CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.primary
        )
    }
}

private fun formatMinutes(minutes: Long): String {
    return if (minutes >= 60) {
        val h = minutes / 60
        val m = minutes % 60
        "${h}h ${m}m"
    } else {
        "${minutes}min"
    }
}

package com.detox.tamagotchi.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.detox.tamagotchi.R
import com.detox.tamagotchi.domain.model.UsageSummary
import com.detox.tamagotchi.ui.theme.CriticalRed
import com.detox.tamagotchi.ui.theme.HealthyGreen
import com.detox.tamagotchi.ui.theme.WarningYellow

@Composable
fun StatsCard(
    usageSummary: UsageSummary,
    modifier: Modifier = Modifier
) {
    ElevatedCard(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = stringResource(R.string.today_stats),
                style = MaterialTheme.typography.titleMedium
            )

            StatRow(
                icon = {
                    Icon(
                        imageVector = Icons.Default.PhonelinkOff,
                        contentDescription = null,
                        tint = HealthyGreen,
                        modifier = Modifier.size(20.dp)
                    )
                },
                label = stringResource(R.string.screen_off_time),
                value = formatMinutes(usageSummary.screenOffMinutes)
            )

            StatRow(
                icon = {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = null,
                        tint = WarningYellow,
                        modifier = Modifier.size(20.dp)
                    )
                },
                label = stringResource(R.string.stimulating_app_time),
                value = formatMinutes(usageSummary.negativeAppMinutes)
            )

            StatRow(
                icon = {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = null,
                        tint = if (usageSummary.netPoints >= 0) HealthyGreen else CriticalRed,
                        modifier = Modifier.size(20.dp)
                    )
                },
                label = stringResource(R.string.net_points),
                value = "${if (usageSummary.netPoints >= 0) "+" else ""}${usageSummary.netPoints}"
            )
        }
    }
}

@Composable
private fun StatRow(
    icon: @Composable () -> Unit,
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        icon()
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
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

package com.detox.tamagotchi.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.detox.tamagotchi.R
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameBalanceSettingsScreen(
    onNavigateBack: () -> Unit,
    viewModel: GameBalanceViewModel = hiltViewModel()
) {
    val screenOffPoints by viewModel.screenOffPoints.collectAsState()
    val negativePenalty by viewModel.negativePenalty.collectAsState()
    val hpRegenThreshold by viewModel.hpRegenThreshold.collectAsState()
    val hpDamageThreshold by viewModel.hpDamageThreshold.collectAsState()
    val continuousAlert by viewModel.continuousAlert.collectAsState()
    val cumulativeAlert by viewModel.cumulativeAlert.collectAsState()
    val saved by viewModel.saved.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }
    val savedMessage = stringResource(R.string.balance_saved)

    LaunchedEffect(saved) {
        if (saved) {
            snackbarHostState.showSnackbar(savedMessage)
            viewModel.clearSaved()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.game_balance)) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(modifier = Modifier.height(4.dp))

            // Points section
            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    // Screen Off Points/min (1-10)
                    BalanceSliderRow(
                        label = stringResource(R.string.screen_off_points),
                        value = screenOffPoints,
                        valueRange = 1f..10f,
                        onValueChange = { viewModel.updateScreenOffPoints(it) }
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    // Negative App Penalty/min (1-10)
                    BalanceSliderRow(
                        label = stringResource(R.string.negative_app_penalty),
                        value = negativePenalty,
                        valueRange = 1f..10f,
                        onValueChange = { viewModel.updateNegativePenalty(it) }
                    )
                }
            }

            // HP section
            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    // HP Regen per X positive pts (5-50)
                    BalanceSliderRow(
                        label = stringResource(R.string.hp_regen_threshold),
                        value = hpRegenThreshold,
                        valueRange = 5f..50f,
                        onValueChange = { viewModel.updateHpRegenThreshold(it) }
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    // HP Damage per X negative pts (2-20)
                    BalanceSliderRow(
                        label = stringResource(R.string.hp_damage_threshold),
                        value = hpDamageThreshold,
                        valueRange = 2f..20f,
                        onValueChange = { viewModel.updateHpDamageThreshold(it) }
                    )
                }
            }

            // Alerts section
            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    // Continuous Alert (5-60 min)
                    BalanceSliderRow(
                        label = stringResource(R.string.continuous_alert_min),
                        value = continuousAlert,
                        valueRange = 5f..60f,
                        onValueChange = { viewModel.updateContinuousAlert(it) }
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    // Cumulative Alert (10-120 min)
                    BalanceSliderRow(
                        label = stringResource(R.string.cumulative_alert_min),
                        value = cumulativeAlert,
                        valueRange = 10f..120f,
                        onValueChange = { viewModel.updateCumulativeAlert(it) }
                    )
                }
            }

            // Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = { viewModel.resetToDefaults() },
                    modifier = Modifier.weight(1f)
                ) {
                    Text(stringResource(R.string.reset_defaults))
                }
                Button(
                    onClick = { viewModel.saveSettings() },
                    modifier = Modifier.weight(1f)
                ) {
                    Text(stringResource(R.string.save))
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun BalanceSliderRow(
    label: String,
    value: Int,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChange: (Int) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = value.toString(),
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(start = 8.dp)
        )
    }
    Slider(
        value = value.toFloat(),
        onValueChange = { onValueChange(it.roundToInt()) },
        valueRange = valueRange,
        steps = (valueRange.endInclusive - valueRange.start).toInt() - 1,
        modifier = Modifier.fillMaxWidth()
    )
}

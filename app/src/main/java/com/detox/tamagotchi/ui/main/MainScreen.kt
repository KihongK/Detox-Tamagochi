package com.detox.tamagotchi.ui.main

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.detox.tamagotchi.R
import com.detox.tamagotchi.ui.components.ExpBar
import com.detox.tamagotchi.ui.components.HpBar
import com.detox.tamagotchi.ui.components.StatsCard
import com.detox.tamagotchi.ui.components.TamagotchiDisplay
import com.detox.tamagotchi.ui.theme.CriticalRed
import com.detox.tamagotchi.ui.theme.HealthyGreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    onNavigateToSettings: () -> Unit,
    viewModel: MainViewModel = hiltViewModel()
) {
    val tamagotchiState by viewModel.tamagotchiState.collectAsState()
    val todayStats by viewModel.todayStats.collectAsState()
    val serviceRunning by viewModel.serviceRunning.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.refreshTodayStats()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = tamagotchiState?.name ?: stringResource(R.string.app_name),
                        style = MaterialTheme.typography.titleLarge
                    )
                },
                actions = {
                    IconButton(onClick = onNavigateToSettings) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = stringResource(R.string.settings)
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            tamagotchiState?.let { state ->
                TamagotchiDisplay(
                    evolutionStage = state.evolutionStage,
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    text = stringResource(R.string.stage_label, state.evolutionStage.name),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                HpBar(
                    hp = state.hp,
                    modifier = Modifier.fillMaxWidth()
                )

                ExpBar(
                    exp = state.exp,
                    level = state.level,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            StatsCard(
                usageSummary = todayStats,
                modifier = Modifier.fillMaxWidth()
            )

            if (serviceRunning) {
                OutlinedButton(
                    onClick = { viewModel.stopService() },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = CriticalRed
                    )
                ) {
                    Text(text = stringResource(R.string.stop_service))
                }
            } else {
                Button(
                    onClick = { viewModel.startService() },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = HealthyGreen
                    )
                ) {
                    Text(text = stringResource(R.string.start_service))
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

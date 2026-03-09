package com.detox.tamagotchi.ui.main

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.detox.tamagotchi.R
import com.detox.tamagotchi.ui.components.ExpBar
import com.detox.tamagotchi.ui.components.HpBar
import com.detox.tamagotchi.ui.components.StatsCard
import com.detox.tamagotchi.ui.components.TamagotchiDisplay
import com.detox.tamagotchi.ui.theme.BgGradientBottomDark
import com.detox.tamagotchi.ui.theme.BgGradientBottomLight
import com.detox.tamagotchi.ui.theme.BgGradientTopDark
import com.detox.tamagotchi.ui.theme.BgGradientTopLight

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    onNavigateToSettings: () -> Unit,
    viewModel: MainViewModel = hiltViewModel()
) {
    val tamagotchiState by viewModel.tamagotchiState.collectAsState()
    val todayStats by viewModel.todayStats.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.refreshTodayStats()
    }

    val isDark = isSystemInDarkTheme()
    val gradientColors = if (isDark) {
        listOf(BgGradientTopDark, BgGradientBottomDark)
    } else {
        listOf(BgGradientTopLight, BgGradientBottomLight)
    }

    val statusEmoji = tamagotchiState?.let { s ->
        when {
            s.hp > 60 -> "😊"
            s.hp > 20 -> "😐"
            else -> "😢"
        }
    } ?: "🥚"

    val titleText = tamagotchiState?.let { "$statusEmoji ${it.name}" }
        ?: stringResource(R.string.app_name)

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = titleText,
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
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent
                )
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(brush = Brush.verticalGradient(colors = gradientColors))
        ) {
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

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

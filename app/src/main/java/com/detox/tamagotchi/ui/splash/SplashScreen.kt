package com.detox.tamagotchi.ui.splash

import android.Manifest
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Accessibility
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.QueryStats
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.repeatOnLifecycle
import com.detox.tamagotchi.R
import com.detox.tamagotchi.ui.theme.BgGradientBottomDark
import com.detox.tamagotchi.ui.theme.BgGradientTopDark
import com.detox.tamagotchi.ui.theme.HealthyGreen
import com.detox.tamagotchi.ui.theme.SoftMint

@Composable
fun SplashScreen(
    onReady: () -> Unit,
    viewModel: SplashViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    // Pulsing animation for the egg
    val pulseAlpha = remember { Animatable(0.6f) }
    LaunchedEffect(Unit) {
        pulseAlpha.animateTo(
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(1000, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            )
        )
    }

    // Start loading on first composition
    LaunchedEffect(Unit) {
        viewModel.startLoading()
    }

    // Re-check permissions when returning from settings
    LaunchedEffect(lifecycleOwner) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            viewModel.checkPermissions()
        }
    }

    // Navigate when ready
    LaunchedEffect(uiState.isReady) {
        if (uiState.isReady) {
            onReady()
        }
    }

    // Notification permission launcher
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) {
        viewModel.checkPermissions()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(BgGradientTopDark, BgGradientBottomDark)
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // App icon / Egg sprite
            Image(
                painter = painterResource(id = R.drawable.ic_egg),
                contentDescription = "Tamagotchi Egg",
                modifier = Modifier
                    .size(120.dp)
                    .alpha(pulseAlpha.value)
            )

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Detox Tamagotchi",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = SoftMint
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "건강한 디지털 습관을 만들어요",
                style = MaterialTheme.typography.bodyMedium,
                color = SoftMint.copy(alpha = 0.7f)
            )

            Spacer(modifier = Modifier.height(48.dp))

            if (uiState.isLoading) {
                // Loading state
                LinearProgressIndicator(
                    progress = { uiState.progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp),
                    color = HealthyGreen,
                    trackColor = HealthyGreen.copy(alpha = 0.2f),
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = uiState.loadingMessage,
                    style = MaterialTheme.typography.bodySmall,
                    color = SoftMint.copy(alpha = 0.6f)
                )
            }

            // Permission request state
            AnimatedVisibility(
                visible = uiState.needsPermissions,
                enter = fadeIn() + slideInVertically { it / 2 }
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "앱 사용을 위해 아래 권한이 필요합니다",
                        style = MaterialTheme.typography.titleSmall,
                        color = SoftMint,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Usage Stats Permission
                    PermissionItem(
                        icon = Icons.Default.QueryStats,
                        title = "사용 정보 접근",
                        description = "화면 사용 시간을 추적합니다",
                        isGranted = uiState.hasUsageStatsPermission,
                        onRequest = {
                            context.startActivity(
                                Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS).apply {
                                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                }
                            )
                        }
                    )

                    // Notification Permission
                    PermissionItem(
                        icon = Icons.Default.Notifications,
                        title = "알림",
                        description = "타마고치 상태와 경고를 알려줍니다",
                        isGranted = uiState.hasNotificationPermission,
                        onRequest = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                notificationPermissionLauncher.launch(
                                    Manifest.permission.POST_NOTIFICATIONS
                                )
                            }
                        }
                    )

                    // Accessibility Permission
                    PermissionItem(
                        icon = Icons.Default.Accessibility,
                        title = "접근성 서비스",
                        description = "자극 앱 실행을 감지합니다",
                        isGranted = uiState.hasAccessibilityPermission,
                        onRequest = {
                            context.startActivity(
                                Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).apply {
                                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                }
                            )
                        }
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    if (uiState.allPermissionsGranted) {
                        Button(
                            onClick = { viewModel.onAllPermissionsGranted() },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = HealthyGreen),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = "시작하기",
                                modifier = Modifier.padding(vertical = 4.dp),
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    } else {
                        OutlinedButton(
                            onClick = { viewModel.onAllPermissionsGranted() },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = "권한 없이 계속하기",
                                modifier = Modifier.padding(vertical = 4.dp),
                                color = SoftMint.copy(alpha = 0.6f),
                                fontSize = 14.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PermissionItem(
    icon: ImageVector,
    title: String,
    description: String,
    isGranted: Boolean,
    onRequest: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = if (isGranted) HealthyGreen.copy(alpha = 0.1f)
                else MaterialTheme.colorScheme.surface.copy(alpha = 0.1f),
                shape = RoundedCornerShape(12.dp)
            )
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = if (isGranted) Icons.Default.CheckCircle else icon,
            contentDescription = null,
            tint = if (isGranted) HealthyGreen else SoftMint.copy(alpha = 0.7f),
            modifier = Modifier.size(28.dp)
        )

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = SoftMint
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = SoftMint.copy(alpha = 0.5f)
            )
        }

        if (!isGranted) {
            Button(
                onClick = onRequest,
                colors = ButtonDefaults.buttonColors(
                    containerColor = SoftMint.copy(alpha = 0.15f)
                ),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = "허용",
                    color = SoftMint,
                    fontSize = 13.sp
                )
            }
        }
    }
}

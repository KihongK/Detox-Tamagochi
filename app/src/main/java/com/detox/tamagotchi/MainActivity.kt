package com.detox.tamagotchi

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.detox.tamagotchi.service.ServiceController
import com.detox.tamagotchi.ui.navigation.NavGraph
import com.detox.tamagotchi.ui.theme.DetoxTamagotchiTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var serviceController: ServiceController

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            DetoxTamagotchiTheme {
                NavGraph()
            }
        }
        serviceController.start(this)
    }
}

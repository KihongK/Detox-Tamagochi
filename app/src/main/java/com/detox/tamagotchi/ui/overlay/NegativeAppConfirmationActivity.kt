package com.detox.tamagotchi.ui.overlay

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.compose.setContent
import androidx.lifecycle.lifecycleScope
import com.detox.tamagotchi.R
import com.detox.tamagotchi.domain.model.ActivityCategory
import com.detox.tamagotchi.domain.model.EvolutionStage
import com.detox.tamagotchi.domain.model.SpriteResolver
import com.detox.tamagotchi.domain.usecase.RewardNegativeAppAvoidanceUseCase
import com.detox.tamagotchi.service.tracker.GracePeriodManager
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class NegativeAppConfirmationActivity : ComponentActivity() {

    companion object {
        const val EXTRA_PACKAGE_NAME = "extra_package_name"
        const val EXTRA_EVOLUTION_STAGE = "extra_evolution_stage"
        const val EXTRA_APP_LABEL = "extra_app_label"
    }

    @Inject lateinit var gracePeriodManager: GracePeriodManager
    @Inject lateinit var rewardUseCase: RewardNegativeAppAvoidanceUseCase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val packageName = intent.getStringExtra(EXTRA_PACKAGE_NAME) ?: run {
            finish()
            return
        }
        val evolutionStageName = intent.getStringExtra(EXTRA_EVOLUTION_STAGE) ?: EvolutionStage.EGG.name
        val appLabel = intent.getStringExtra(EXTRA_APP_LABEL) ?: packageName

        val evolutionStage = try {
            EvolutionStage.valueOf(evolutionStageName)
        } catch (e: IllegalArgumentException) {
            EvolutionStage.EGG
        }

        val spriteResId = SpriteResolver.resolve(evolutionStage, ActivityCategory.DANGER)
        val tamagotchiName = getString(R.string.app_name)

        // Back gesture/button behaves as "No" (API 33+ compatible)
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                handleNo()
            }
        })

        setContent {
            ConfirmationOverlayScreen(
                spriteResId = spriteResId,
                tamagotchiName = tamagotchiName,
                appLabel = appLabel,
                onYes = { handleYes(packageName) },
                onNo = { handleNo() }
            )
        }
    }

    private fun handleYes(packageName: String) {
        gracePeriodManager.startGracePeriod(packageName)
        finish()
    }

    private fun handleNo() {
        lifecycleScope.launch {
            rewardUseCase()
        }
        Toast.makeText(applicationContext, getString(R.string.overlay_reward_toast), Toast.LENGTH_SHORT).show()

        val homeIntent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_HOME)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        startActivity(homeIntent)
        finish()
    }
}

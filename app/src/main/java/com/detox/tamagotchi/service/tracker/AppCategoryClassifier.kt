package com.detox.tamagotchi.service.tracker

import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.os.Build
import com.detox.tamagotchi.data.repository.NegativeAppRepository
import com.detox.tamagotchi.domain.model.ActivityCategory
import kotlinx.coroutines.runBlocking
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AppCategoryClassifier @Inject constructor(
    private val packageManager: PackageManager,
    private val negativeAppRepository: NegativeAppRepository
) {

    private val cache = mutableMapOf<String, ActivityCategory>()

    // Hardcoded fallbacks for well-known apps
    private val knownApps = mapOf(
        "com.google.android.youtube" to ActivityCategory.VIDEO,
        "com.youtube.music" to ActivityCategory.VIDEO,
        "com.netflix.mediaclient" to ActivityCategory.VIDEO,
        "com.disney.disneyplus" to ActivityCategory.VIDEO,
        "com.amazon.avod.thirdpartyclient" to ActivityCategory.VIDEO,
        "com.twitch.android.app" to ActivityCategory.VIDEO,
        "com.instagram.android" to ActivityCategory.SNS,
        "com.facebook.katana" to ActivityCategory.SNS,
        "com.twitter.android" to ActivityCategory.SNS,
        "com.zhiliaoapp.musically" to ActivityCategory.SNS, // TikTok
        "com.snapchat.android" to ActivityCategory.SNS,
        "com.reddit.frontpage" to ActivityCategory.SNS,
        "com.pinterest" to ActivityCategory.SNS,
        "com.kakao.talk" to ActivityCategory.SNS,
        "com.nhn.android.band" to ActivityCategory.SNS,
        "com.supercell.clashofclans" to ActivityCategory.GAME,
        "com.supercell.clashroyale" to ActivityCategory.GAME,
        "com.riotgames.league.wildrift" to ActivityCategory.GAME,
        "com.pubg.krmobile" to ActivityCategory.GAME,
        "com.netmarble.mherosgb" to ActivityCategory.GAME,
        "com.nexon.bluearchive" to ActivityCategory.GAME,
    )

    fun classify(packageName: String): ActivityCategory {
        cache[packageName]?.let { return it }

        val category = resolveCategory(packageName)
        cache[packageName] = category
        return category
    }

    private fun resolveCategory(packageName: String): ActivityCategory {
        // Priority 1: Check if it's a negative app
        val isNegative = runBlocking {
            negativeAppRepository.isNegativeApp(packageName)
        }
        if (isNegative) return ActivityCategory.DANGER

        // Priority 2: Check hardcoded known apps
        knownApps[packageName]?.let { return it }

        // Priority 3: Use ApplicationInfo.category (API 26+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            getAppInfoCategory(packageName)?.let { return it }
        }

        // Priority 4: Keyword-based fallback (covers modded/ReVanced variants)
        classifyByKeyword(packageName)?.let { return it }

        return ActivityCategory.PEACEFUL
    }

    private fun getAppInfoCategory(packageName: String): ActivityCategory? {
        return try {
            val appInfo = packageManager.getApplicationInfo(packageName, 0)
            when (appInfo.category) {
                ApplicationInfo.CATEGORY_GAME -> ActivityCategory.GAME
                ApplicationInfo.CATEGORY_SOCIAL -> ActivityCategory.SNS
                ApplicationInfo.CATEGORY_VIDEO -> ActivityCategory.VIDEO
                ApplicationInfo.CATEGORY_AUDIO -> ActivityCategory.VIDEO
                else -> null
            }
        } catch (e: PackageManager.NameNotFoundException) {
            null
        }
    }

    private fun classifyByKeyword(packageName: String): ActivityCategory? {
        val lower = packageName.lowercase()
        return when {
            lower.contains("youtube") || lower.contains("netflix") ||
            lower.contains("twitch") || lower.contains("disney") ||
            lower.contains("tving") || lower.contains("wavve") ||
            lower.contains("watcha") -> ActivityCategory.VIDEO

            lower.contains("instagram") || lower.contains("facebook") ||
            lower.contains("twitter") || lower.contains("tiktok") ||
            lower.contains("musically") || lower.contains("snapchat") ||
            lower.contains("reddit") || lower.contains("kakaotalk") ||
            lower.contains("band") || lower.contains("threads") -> ActivityCategory.SNS

            lower.contains("game") || lower.contains("clash") ||
            lower.contains("pubg") || lower.contains("craft") -> ActivityCategory.GAME

            else -> null
        }
    }

    fun invalidateCache(packageName: String) {
        cache.remove(packageName)
    }

    fun clearCache() {
        cache.clear()
    }
}

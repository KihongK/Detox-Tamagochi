package com.detox.tamagotchi.data.repository

import android.content.Context
import android.util.Log
import com.detox.tamagotchi.data.dao.NegativeAppDao
import com.detox.tamagotchi.data.entity.NegativeAppEntity
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.runBlocking
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NegativeAppRepositoryImpl @Inject constructor(
    private val negativeAppDao: NegativeAppDao,
    @ApplicationContext private val context: Context
) : NegativeAppRepository {

    private val ownPackage = context.packageName

    init {
        // One-time migration: clear old exclusion-model data when switching to inclusion model
        val prefs = context.getSharedPreferences("negative_app_prefs", Context.MODE_PRIVATE)
        if (!prefs.getBoolean("inclusion_model_migrated", false)) {
            runBlocking {
                negativeAppDao.clearAll()
            }
            prefs.edit().putBoolean("inclusion_model_migrated", true).apply()
        }
    }

    /** Returns all negative apps (stored in DB) as a Flow. */
    override fun getAll(): Flow<List<NegativeAppEntity>> =
        negativeAppDao.getAll()

    /** Returns all negative apps (stored in DB) synchronously. */
    override suspend fun getAllSync(): List<NegativeAppEntity> =
        negativeAppDao.getAllSync()

    /** Mark an app as negative (add to negative list). */
    override suspend fun insert(app: NegativeAppEntity) =
        negativeAppDao.insert(app)

    /** Remove an app from the negative list. */
    override suspend fun delete(packageName: String) =
        negativeAppDao.delete(packageName)

    /**
     * Returns true if the given package is a negative (stimulating) app.
     * An app is negative only if the user explicitly added it to the negative list.
     */
    override suspend fun isNegativeApp(packageName: String): Boolean {
        if (packageName == ownPackage) return false
        val isNegative = negativeAppDao.isNegativeApp(packageName)
        Log.d(TAG, "isNegativeApp: $packageName -> $isNegative")
        return isNegative
    }

    /**
     * Returns the set of all negative (stimulating) package names.
     * = only apps explicitly added by the user.
     */
    override suspend fun getAllNegativePackages(): Set<String> {
        return negativeAppDao.getAllSync().map { it.packageName }.toSet()
    }

    override suspend fun clearAll() = negativeAppDao.clearAll()

    companion object {
        private const val TAG = "NegativeAppRepo"
    }
}

package com.detox.tamagotchi.data.repository

import com.detox.tamagotchi.data.dao.NegativeAppDao
import com.detox.tamagotchi.data.entity.NegativeAppEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NegativeAppRepositoryImpl @Inject constructor(
    private val negativeAppDao: NegativeAppDao
) : NegativeAppRepository {

    override fun getAll(): Flow<List<NegativeAppEntity>> =
        negativeAppDao.getAll()

    override suspend fun getAllSync(): List<NegativeAppEntity> =
        negativeAppDao.getAllSync()

    override suspend fun insert(app: NegativeAppEntity) =
        negativeAppDao.insert(app)

    override suspend fun delete(packageName: String) =
        negativeAppDao.delete(packageName)

    override suspend fun isNegativeApp(packageName: String): Boolean =
        negativeAppDao.isNegativeApp(packageName)
}

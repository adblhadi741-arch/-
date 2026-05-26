package com.example.data.repository

import com.example.data.database.AppDao
import com.example.data.database.SavedAvatarEntity
import com.example.data.database.VideoProjectEntity
import com.example.data.model.AvatarConfig
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class AppRepository(private val appDao: AppDao) {
    private val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
    private val avatarAdapter = moshi.adapter(AvatarConfig::class.java)

    fun getAllAvatars(): Flow<List<AvatarConfig>> {
        return appDao.getAllSavedAvatars().map { entities ->
            entities.mapNotNull { entity ->
                try {
                    avatarAdapter.fromJson(entity.avatarJson)?.copy(id = entity.id)
                } catch (e: Exception) {
                    null
                }
            }
        }
    }

    suspend fun saveAvatar(avatar: AvatarConfig): Long = withContext(Dispatchers.IO) {
        val json = avatarAdapter.toJson(avatar)
        val entity = SavedAvatarEntity(
            id = if (avatar.id == 0L) 0L else avatar.id,
            name = avatar.name,
            avatarJson = json,
            lastUpdated = System.currentTimeMillis()
        )
        appDao.insertAvatar(entity)
    }

    suspend fun deleteAvatar(avatarId: Long) = withContext(Dispatchers.IO) {
        appDao.deleteAvatar(avatarId)
    }

    fun getAllVideoProjects(): Flow<List<VideoProject>> {
        return appDao.getAllVideoProjects().map { entities ->
            entities.mapNotNull { entity ->
                try {
                    val avatar = avatarAdapter.fromJson(entity.avatarJson) ?: AvatarConfig()
                    VideoProject(
                        id = entity.id,
                        title = entity.title,
                        arabicText = entity.arabicText,
                        durationSeconds = entity.durationSeconds,
                        avatarConfig = avatar,
                        backgroundMusicName = entity.backgroundMusicName,
                        timestamp = entity.timestamp
                    )
                } catch (e: Exception) {
                    null
                }
            }
        }
    }

    suspend fun saveVideoProject(
        title: String,
        arabicText: String,
        durationSeconds: Int,
        avatarConfig: AvatarConfig,
        musicName: String
    ): Long = withContext(Dispatchers.IO) {
        val avatarJson = avatarAdapter.toJson(avatarConfig)
        val entity = VideoProjectEntity(
            title = title,
            arabicText = arabicText,
            durationSeconds = durationSeconds,
            avatarJson = avatarJson,
            backgroundMusicName = musicName,
            timestamp = System.currentTimeMillis()
        )
        appDao.insertVideoProject(entity)
    }

    suspend fun deleteVideoProject(id: Long) = withContext(Dispatchers.IO) {
        appDao.deleteVideoProject(id)
    }
}

data class VideoProject(
    val id: Long = 0,
    val title: String,
    val arabicText: String,
    val durationSeconds: Int,
    val avatarConfig: AvatarConfig,
    val backgroundMusicName: String,
    val timestamp: Long
)
